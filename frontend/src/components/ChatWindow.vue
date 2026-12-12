<script setup lang="ts">
import { nextTick, ref, watch } from 'vue'
import { ask, chatStore, clearChat } from '../stores/chat'
import ChatInput from './ChatInput.vue'
import ChatMessage from './ChatMessage.vue'

const scroller = ref<HTMLElement | null>(null)

const suggestions = [
  'Compare OPP-101 and OPP-102',
  'What are the risks of the film fund?',
  'I have ₹50,000. What can I afford?',
]

watch(
  () => [chatStore.messages.length, chatStore.loading],
  async () => {
    await nextTick()
    scroller.value?.scrollTo({ top: scroller.value.scrollHeight, behavior: 'smooth' })
  },
)
</script>

<template>
  <main class="flex min-h-[calc(100vh-1px)] flex-1 flex-col">
    <header class="flex items-center justify-between border-b border-slate-800 px-6 py-4">
      <div>
        <h1 class="text-sm font-semibold text-slate-100">Investment Assistant</h1>
        <p class="text-xs text-slate-500">Ask anything about these opportunities.</p>
      </div>
      <button
        v-if="chatStore.messages.length"
        type="button"
        class="rounded-lg border border-slate-800 px-3 py-1.5 text-xs text-slate-400 transition hover:border-slate-600 hover:text-slate-200"
        @click="clearChat"
      >
        New conversation
      </button>
    </header>

    <div ref="scroller" class="flex-1 space-y-4 overflow-y-auto px-6 py-6">
      <div v-if="chatStore.messages.length === 0" class="mx-auto max-w-xl text-center">
        <p class="text-sm text-slate-400">
          Ask about returns, risks, lock-ins or exits. The assistant only uses the opportunity data
          shown on the left.
        </p>
        <div class="mt-6 flex flex-wrap justify-center gap-2">
          <button
            v-for="suggestion in suggestions"
            :key="suggestion"
            type="button"
            class="rounded-full border border-slate-800 bg-slate-900 px-3 py-1.5 text-xs text-slate-300 transition hover:border-slate-600 hover:text-white"
            @click="ask(suggestion)"
          >
            {{ suggestion }}
          </button>
        </div>
      </div>

      <ChatMessage v-for="(message, index) in chatStore.messages" :key="index" :message="message" />

      <div v-if="chatStore.loading" class="flex justify-start">
        <div class="rounded-2xl border border-slate-800 bg-slate-900 px-4 py-3 text-sm text-slate-400">
          Checking the data…
        </div>
      </div>

      <p
        v-if="chatStore.error"
        class="rounded-lg border border-rose-500/30 bg-rose-500/10 px-4 py-3 text-xs text-rose-300"
      >
        {{ chatStore.error }}
      </p>
    </div>

    <footer class="border-t border-slate-800 px-6 py-4">
      <ChatInput :disabled="chatStore.loading" @send="ask" />
      <p class="mt-2 text-[11px] text-slate-600">
        Facts only from the listed opportunities. Not personalised financial advice.
      </p>
    </footer>
  </main>
</template>
