<script setup lang="ts">
import type { Opportunity } from '../types'

const props = defineProps<{ opportunity: Opportunity }>()
const emit = defineEmits<{ select: [opportunity: Opportunity] }>()

const riskStyles: Record<string, string> = {
  LOW: 'bg-emerald-500/15 text-emerald-300 ring-emerald-500/30',
  MEDIUM: 'bg-amber-500/15 text-amber-300 ring-amber-500/30',
  HIGH: 'bg-rose-500/15 text-rose-300 ring-rose-500/30',
}

function formatMoney(value: number): string {
  return `₹${value.toLocaleString('en-IN')}`
}
</script>

<template>
  <button
    type="button"
    class="w-full rounded-xl border border-slate-800 bg-slate-900/60 p-4 text-left transition hover:border-slate-600 hover:bg-slate-900"
    @click="emit('select', props.opportunity)"
  >
    <div class="flex items-start justify-between gap-2">
      <div>
        <p class="text-[11px] font-medium uppercase tracking-wide text-slate-500">{{ opportunity.id }}</p>
        <p class="mt-1 text-sm font-semibold text-slate-100">{{ opportunity.name }}</p>
      </div>
      <span
        :class="[
          'shrink-0 rounded-full px-2 py-0.5 text-[11px] font-medium ring-1 ring-inset',
          riskStyles[opportunity.risk],
        ]"
      >
        {{ opportunity.risk }}
      </span>
    </div>
    <div class="mt-3 flex flex-wrap gap-x-4 gap-y-1 text-xs text-slate-400">
      <span class="font-medium text-slate-200">{{ opportunity.returnRange }}</span>
      <span>{{ opportunity.lockInMonths }}-month lock-in</span>
      <span>{{ formatMoney(opportunity.unitPrice) }}/unit</span>
    </div>
  </button>
</template>
