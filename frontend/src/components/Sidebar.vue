<script setup lang="ts">
import type { Opportunity } from '../types'
import OpportunityCard from './OpportunityCard.vue'

defineProps<{
  opportunities: Opportunity[]
  error: string
}>()

const emit = defineEmits<{ select: [opportunity: Opportunity] }>()
</script>

<template>
  <aside class="border-b border-slate-800 bg-slate-950/80 p-6 lg:h-screen lg:w-80 lg:shrink-0 lg:overflow-y-auto lg:border-b-0 lg:border-r">
    <header>
      <p class="text-lg font-semibold tracking-tight text-white">SmartInvest</p>
      <p class="text-xs text-slate-400">AI Investment Companion</p>
    </header>

    <section class="mt-8">
      <h2 class="text-[11px] font-semibold uppercase tracking-widest text-slate-500">Explore</h2>

      <p v-if="error" class="mt-3 rounded-lg bg-rose-500/10 p-3 text-xs text-rose-300">{{ error }}</p>

      <div v-else-if="opportunities.length === 0" class="mt-3 text-xs text-slate-500">
        Loading opportunities…
      </div>

      <div class="mt-3 space-y-3">
        <OpportunityCard
          v-for="opportunity in opportunities"
          :key="opportunity.id"
          :opportunity="opportunity"
          @select="emit('select', $event)"
        />
      </div>
    </section>

    <p class="mt-8 text-[11px] leading-relaxed text-slate-600">
      Illustrative data. Not investment advice.
    </p>
  </aside>
</template>
