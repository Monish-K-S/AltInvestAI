<script setup lang="ts">
import { onMounted, ref } from 'vue'
import ChatWindow from './components/ChatWindow.vue'
import Sidebar from './components/Sidebar.vue'
import { getOpportunities } from './services/api'
import { ask } from './stores/chat'
import type { Opportunity } from './types'

const opportunities = ref<Opportunity[]>([])
const loadError = ref('')

onMounted(async () => {
  try {
    opportunities.value = await getOpportunities()
  } catch (error) {
    loadError.value = error instanceof Error ? error.message : 'Could not load opportunities.'
  }
})

function explore(opportunity: Opportunity): void {
  ask(`Tell me about ${opportunity.name} (${opportunity.id}).`)
}
</script>

<template>
  <div class="min-h-screen bg-slate-950 text-slate-100 lg:flex">
    <Sidebar :opportunities="opportunities" :error="loadError" @select="explore" />
    <ChatWindow />
  </div>
</template>
