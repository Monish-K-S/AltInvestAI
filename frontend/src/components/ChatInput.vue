<script setup lang="ts">
import { ref } from 'vue'

defineProps<{ disabled?: boolean }>()
const emit = defineEmits<{ send: [message: string] }>()

const text = ref('')

function submit(): void {
  const trimmed = text.value.trim()
  if (!trimmed) {
    return
  }
  emit('send', trimmed)
  text.value = ''
}

function onKeydown(event: KeyboardEvent): void {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    submit()
  }
}
</script>

<template>
  <form class="flex items-end gap-3" @submit.prevent="submit">
    <textarea
      v-model="text"
      rows="2"
      placeholder="Ask about an investment… (Enter to send, Shift+Enter for a new line)"
      class="min-h-12 flex-1 resize-none rounded-xl border border-slate-800 bg-slate-900 px-4 py-3 text-sm text-slate-100 placeholder:text-slate-500 focus:border-sky-500 focus:outline-none"
      :disabled="disabled"
      @keydown="onKeydown"
    />
    <button
      type="submit"
      class="rounded-xl bg-sky-600 px-4 py-3 text-sm font-medium text-white transition hover:bg-sky-500 disabled:cursor-not-allowed disabled:opacity-40"
      :disabled="disabled || text.trim().length === 0"
    >
      Send
    </button>
  </form>
</template>
