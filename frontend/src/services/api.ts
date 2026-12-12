import type { ChatResponse, Opportunity } from '../types'

export class ApiError extends Error {
  readonly status: number

  constructor(message: string, status: number) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response
  try {
    response = await fetch(`/api${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...init,
    })
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running?', 0)
  }

  if (!response.ok) {
    let detail = `Request failed with status ${response.status}`
    try {
      const problem = await response.json()
      if (typeof problem?.detail === 'string') {
        detail = problem.detail
      }
    } catch {
      // Non-JSON error body; keep the generic message.
    }
    throw new ApiError(detail, response.status)
  }

  return response.json() as Promise<T>
}

export function getOpportunities(): Promise<Opportunity[]> {
  return request<Opportunity[]>('/opportunities')
}

export function sendMessage(message: string, sessionId?: string): Promise<ChatResponse> {
  return request<ChatResponse>('/chat', {
    method: 'POST',
    body: JSON.stringify({ message, sessionId: sessionId ?? null }),
  })
}
