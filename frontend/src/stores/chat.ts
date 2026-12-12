import { reactive } from 'vue'
import { ApiError, sendMessage } from '../services/api'
import type { ChatMessage } from '../types'

const SESSION_KEY = 'altinvest.sessionId'

interface ChatState {
  sessionId: string | null
  messages: ChatMessage[]
  loading: boolean
  error: string
}

export const chatStore = reactive<ChatState>({
  sessionId: localStorage.getItem(SESSION_KEY),
  messages: [],
  loading: false,
  error: '',
})

export async function ask(message: string): Promise<void> {
  const trimmed = message.trim()
  if (!trimmed || chatStore.loading) {
    return
  }

  chatStore.error = ''
  chatStore.messages.push({ role: 'USER', content: trimmed })
  chatStore.loading = true

  try {
    const reply = await sendMessage(trimmed, chatStore.sessionId ?? undefined)
    chatStore.sessionId = reply.sessionId
    localStorage.setItem(SESSION_KEY, reply.sessionId)
    chatStore.messages.push({
      role: 'ASSISTANT',
      content: reply.response,
      toolsUsed: reply.toolsUsed,
    })
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      chatStore.messages.pop()
      resetSession()
      chatStore.error = 'That conversation has expired. Please ask your question again.'
    } else {
      chatStore.error = error instanceof Error ? error.message : 'Something went wrong.'
    }
  } finally {
    chatStore.loading = false
  }
}

export function resetSession(): void {
  chatStore.sessionId = null
  localStorage.removeItem(SESSION_KEY)
}

export function clearChat(): void {
  resetSession()
  chatStore.messages = []
  chatStore.error = ''
}
