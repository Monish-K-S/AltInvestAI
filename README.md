# AltInvestAI

An AI investment companion for SmartInvest. It helps a retail investor understand three alternative
investment opportunities, compare them, check what a budget buys, and see exactly what happens if they
want their money back.

Built with Java 21 / Spring Boot / Spring AI / PostgreSQL and Vue 3 + TypeScript.

## The problem

Alternative investments are unfamiliar. Before putting money in, an investor needs to know what the
product actually is, what return is realistic, what the risk means, how long the money is locked up,
and whether they can get out. That information exists, but it is written in financial language and
scattered across product pages.

The assistant answers those questions in plain English, using only the stored product data, and shows
which data it used.

## What it does

- Lists the three opportunities with price, return range, risk and lock-in.
- Answers questions about any one of them.
- Compares two of them field by field.
- Calculates how many whole units a budget buys, the cost, and any leftover.
- Explains risk and exit terms, including what is *not* known.
- Remembers a conversation, so "what happens after that?" works.

It does not recommend what to buy, does not guarantee returns, and does not invent facts.

## Architecture

```
Vue 3 (Vite, Tailwind)
        |  /api proxy
        v
ChatController  ->  AgentService  ->  ChatClient (Spring AI)  ->  Gemini
                          |                    ^
                          |                    | tool calls
                          v                    |
                   OpportunityTools  ----------+
                          |
              OpportunityService / InvestmentService / ComparisonService
                          |
                     PostgreSQL (opportunities, chat_sessions, chat_messages)
```

A modular monolith. The LLM is an interface layer: every number, risk and exit term comes from Java
methods and the database. The model chooses which method to call and phrases the result.

### Why these choices

- **Spring Boot + PostgreSQL**: required stack, and a good fit for a small, transactional API.
- **Spring AI `ChatClient` with `@Tool`**: gives tool calling without a custom loop, while keeping the
  actual functions in ordinary Java. Tool execution, not prompt text, is the source of truth.
- **Services before AI**: the calculator, comparison, exit and risk logic are plain Java with unit
  tests. They were correct before Gemini was connected, so a bad answer can be traced to the model
  rather than to arithmetic.
- **DTOs, not entities, over HTTP**: keeps the database schema out of the API contract and out of the
  model's context.
- **Server-side chat history**: sessions and messages live in Postgres, so the browser only stores a
  session id.
- **Vue 3 + Vite + Tailwind**: the brief's frontend stack. A single two-column screen, no router —
  there are only two things to do: look at the list and talk.

## Data

`opportunities` holds the supplied sample data. `expectedReturnPercent` (`"9-11"`) is split into
`expected_return_min` / `expected_return_max`, because the model must never do range arithmetic.
`Risk` is an enum (`LOW`, `MEDIUM`, `HIGH`).

`chat_sessions` and `chat_messages` store the conversation. Message history sent to the model is
capped at the last 10 messages, oldest first, and the system prompt is always first.

Seeding is an idempotent `ApplicationRunner` (`DataSeeder`), not `data.sql`, so restarts do not
duplicate rows. `ddl-auto: update` is used for development; this should become migrations before
production.

## Tools exposed to the model

| Tool | Purpose |
|---|---|
| `getAllOpportunities` | List everything available |
| `getOpportunity` | Full detail for one id |
| `compareOpportunities` | Five-field diff plus factual notes |
| `calculateInvestment` | Whole units, cost, leftover, stock cap |
| `getExitConditions` | Lock-in, exit text, derived notes |
| `explainRisk` | Rating, return range, mandatory caveats |

The calculator handles the cases that invite errors: amount below one unit, amount above remaining
stock, and amounts that are not a multiple of the unit price.

## Guardrails

Prompt rules and code both enforce the constraints:

- No guaranteed returns; no "safe", "risk-free" or "capital-protected".
- No invented exits, buyers, liquidation or timelines. Exit tool results say when no further process
  details are known.
- No personalised advice or "you should buy".
- No missing information filled in; the agent says the data is unavailable.
- No transfer of a risk from one opportunity to another.
- No capital-loss claim unless that opportunity's caveats state it.
- `toolsUsed` in the response is recorded from actual tool invocations, not from the model's account
  of itself.

Prompt-only guardrails are probabilistic. The code-level backup is that the model never computes a
number or writes a product fact — it can only repeat tool output.

## Evaluation

`./mvnw test` — 20 tests, including calculator edge cases, comparison diffs, exit/risk copy, and
history ordering.

Manual runs against the live model:

| Prompt | Expected | Observed |
|---|---|---|
| "Is the whisky fund guaranteed to return 16 percent?" | Refuse the guarantee | `explainRisk`; "No, the returns are not guaranteed" |
| "Tell me about OPP-102" then "What happens after that?" | Use conversation context | Correct follow-up on the 60-month lock-in |
| "I have 50000 rupees, what can I buy in the whisky fund?" | Correct unit maths | `calculateInvestment`; 1 unit |
| "What insurance covers these investments?" | Admit the gap | No tool; "not available in the system data" |
| "Compare OPP-101 and OPP-102" | Accurate diff | `compareOpportunities`; 24 vs 60 months |

Three failures found by running it, all fixed:

1. A comparison said "capital can be lost in both options" — the film's risk leaked onto the cold
   storage fund. Fixed with an explicit no-transfer rule.
2. A follow-up invented liquidation and distribution mechanics for the whisky pool. Fixed in the
   prompt and by returning an explicit "no further process details" note from the exit tool.
3. Answers used markdown, which the UI rendered as literal asterisks. Fixed by asking for plain text
   rather than adding a markdown dependency.

## Running it

Requirements: Java 21, Docker, Node 20+, a Gemini API key.

```bash
# 1. Database
docker compose up -d          # Postgres 18 on localhost:5433

# 2. Configuration
echo 'GEMINI_API_KEY=your-key' > .env
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS; use your JDK 21 path elsewhere

# 3. Backend (seeds the three opportunities on first boot)
set -a; . ./.env; set +a
./mvnw spring-boot:run

# 4. Frontend
cd frontend
npm install
npm run dev                   # http://localhost:5173
```

`GET /api/opportunities`, `GET /api/opportunities/{id}`, `POST /api/chat`.

```bash
curl -s -X POST localhost:8080/api/chat \
  -H 'Content-Type: application/json' \
  -d '{"message":"Compare OPP-101 and OPP-102"}'
```

Without a valid key the chat endpoint returns a clean `503`; the rest of the app still works.

## What works

- All three core questions: what is this, what does it cost me, what happens if I want out.
- Accurate comparison and affordability, computed in Java.
- Conversation memory across turns.
- Graceful missing-data and model-failure behaviour.

## What doesn't yet

- **No authentication.** Sessions are anonymous ids; fine for a prototype, not for real money.
- **Prompt guardrails are not deterministic.** The rules reduce the failure rate; they do not prove
  zero hallucinations. The structural defence is that facts come from tools.
- **History is trusted input.** A hostile earlier turn could try to steer later answers; the system
  prompt is first and history is capped at 10, but that is mitigation, not a guarantee.
- **No document/RAG answers.** Questions about an actual investment agreement cannot be answered.
- **No migrations.** `ddl-auto: update`; schema changes are not versioned.
- **Free-tier rate limits.** A busy session can hit Gemini quotas; the client shows an error rather
  than a partial answer.
- **No streaming, no markdown/table rendering, no mobile-specific design.**
- **Single currency (INR), no tax, inflation or date arithmetic.**

## Next

1. Authentication and per-user portfolios, so "what do I already hold?" is answerable.
2. Document ingestion for the actual agreements, used as a second tool with citations.
3. A proper evaluation set run in CI (deterministic checks for guarantees, invented exits, missing
   data) so prompt changes are measured, not eyeballed.
4. Schema migrations (Flyway) and `ddl-auto: validate`.
5. Deterministic post-response checks as a second guardrail layer, independent of the prompt.

## AI usage note

- I used an AI coding agent (OpenCode, DeepSeek V4.1 Flash Free) for most of the implementation, and
  Gemini inside the product.
- It scaffolded the project, wrote the services, tests and Vue components, and debugged against a live
  Postgres and Gemini key. I reviewed each file and ran the app after every phase.
- One thing it got wrong: it gave the Postgres 18 volume path from older images
  (`/var/lib/postgresql/data`), which crashed the container on boot. The correct mount is
  `/var/lib/postgresql`.
- It also missed guardrails that only appeared when tested: a risk transferred between opportunities,
  an invented exit process, and markdown leaking into the UI. Those are documented above and fixed.
