package com.altinvest.altinvestai.agent;

import com.altinvest.altinvestai.dto.ChatResponse;
import com.altinvest.altinvestai.entity.ChatMessage;
import com.altinvest.altinvestai.entity.ChatSession;
import com.altinvest.altinvestai.entity.MessageRole;
import com.altinvest.altinvestai.exception.AgentUnavailableException;
import com.altinvest.altinvestai.service.ConversationService;
import com.altinvest.altinvestai.tools.OpportunityTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    private final ChatClient chatClient;
    private final OpportunityTools tools;
    private final ToolCallRecorder recorder;
    private final ConversationService conversations;

    public AgentService(ChatClient chatClient, OpportunityTools tools,
                        ToolCallRecorder recorder, ConversationService conversations) {
        this.chatClient = chatClient;
        this.tools = tools;
        this.recorder = recorder;
        this.conversations = conversations;
    }

    public ChatResponse chat(UUID sessionId, String message) {
        ChatSession session = conversations.findOrCreate(sessionId);
        List<Message> prompt = new ArrayList<>();
        conversations.history(session.getId()).stream()
                .map(this::toMessage)
                .forEach(prompt::add);
        prompt.add(new UserMessage(message));

        conversations.append(session.getId(), MessageRole.USER, message);

        recorder.clear();
        try {
            String answer = chatClient.prompt()
                    .messages(prompt)
                    .tools(tools)
                    .call()
                    .content();
            if (answer == null) {
                throw new IllegalStateException("Model returned no content");
            }
            conversations.append(session.getId(), MessageRole.ASSISTANT, answer);
            return new ChatResponse(session.getId(), answer, recorder.drain());
        } catch (RuntimeException exception) {
            recorder.clear();
            log.error("Investment assistant call failed", exception);
            throw new AgentUnavailableException(
                    "The investment assistant is temporarily unavailable. Please try again.", exception);
        }
    }

    private Message toMessage(ChatMessage message) {
        return switch (message.getRole()) {
            case USER -> new UserMessage(message.getContent());
            case ASSISTANT -> new AssistantMessage(message.getContent());
        };
    }
}
