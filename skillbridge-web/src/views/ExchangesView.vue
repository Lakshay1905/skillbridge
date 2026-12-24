<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import Card from 'primevue/card'
import Tabs from 'primevue/tabs'
import TabList from 'primevue/tablist'
import Tab from 'primevue/tab'
import PageTitle from '@/components/PageTitle.vue'
import EmptyState from '@/components/EmptyState.vue'
import ExchangeCard from '@/components/ExchangeCard.vue'
import { useExchangesStore } from '@/stores/exchanges'
import { useNotify } from '@/composables/useNotify'

const store = useExchangesStore()
const notify = useNotify()

onMounted(async () => {
  try {
    await store.load()
  } catch (e) {
    notify.error(e)
  }
})

const tab = ref<'active' | 'completed'>('active')
const active = computed(() => store.exchanges.filter((e) => e.status === 'ACTIVE'))
const completed = computed(() => store.exchanges.filter((e) => e.status === 'COMPLETED'))
const shown = computed(() => (tab.value === 'active' ? active.value : completed.value))

const empty = computed(() => {
  if (tab.value === 'completed') {
    return { title: 'No completed exchanges yet', message: 'When you complete an exchange and review your partner, it moves here.', action: false }
  }
  return store.exchanges.length === 0
    ? { title: 'No exchanges yet', message: 'An exchange starts when a request is accepted. Send one from Discover or check your inbox.', action: true }
    : { title: 'No active exchanges', message: 'Everything is completed. Find someone new to exchange skills with.', action: true }
})
</script>

<template>
  <PageTitle title="My Exchanges" subtitle="Skill exchanges you take part in" />

  <Card class="mb-4">
    <template #content>
      <Tabs v-model:value="tab">
        <TabList>
          <Tab value="active">Active ({{ active.length }})</Tab>
          <Tab value="completed">Completed ({{ completed.length }})</Tab>
        </TabList>
      </Tabs>
    </template>
  </Card>

  <Card v-if="shown.length === 0">
    <template #content>
      <EmptyState
        icon="pi-arrow-right-arrow-left"
        :title="empty.title"
        :message="empty.message"
        to="/discover"
        :action-label="empty.action ? 'Find a match' : undefined"
        action-icon="pi-search"
      />
    </template>
  </Card>
  <div v-else class="grid gap-4 md:grid-cols-2">
    <ExchangeCard v-for="e in shown" :key="e.id" :exchange="e" />
  </div>
</template>
