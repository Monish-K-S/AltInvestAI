<script setup lang="ts">
import type { ChatMessage } from '../types'

defineProps<{ message: ChatMessage }>()
</script>

<template>
  <div :class="['flex', message.role === 'USER' ? 'justify-end' : 'justify-start']">
    <div
      :class="[
        'max-w-[85%] rounded-2xl px-4 py-3 text-sm leading-relaxed',
        message.role === 'USER'
          ? 'bg-sky-600 text-white'
          : 'border border-slate-800 bg-slate-900 text-slate-200',
      ]"
    >
      <p class="whitespace-pre-wrap">{{ message.content }}</p>

      <p
        v-if="message.role === 'ASSISTANT' && message.toolsUsed?.length"
        class="mt-2 text-[11px] text-slate-500"
      >
        Data from: {{ message.toolsUsed.join(', ') }}
      </p>
    </div>
  </div>
</template>
