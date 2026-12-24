<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Card from 'primevue/card'
import Tabs from 'primevue/tabs'
import TabList from 'primevue/tablist'
import Tab from 'primevue/tab'
import PageTitle from '@/components/PageTitle.vue'
import RequestList from '@/components/RequestList.vue'
import { useRequestsStore } from '@/stores/requests'
import { useNotify } from '@/composables/useNotify'

const requests = useRequestsStore()
const notify = useNotify()
const tab = ref<'inbox' | 'outbox'>('inbox')

async function load() {
  try {
    await requests.load()
  } catch (e) {
    notify.error(e)
  }
}

async function accept(id: number) {
  try {
    await requests.accept(id)
    notify.success('Request accepted. Your exchange has started.')
  } catch (e) {
    notify.error(e)
    await load()
  }
}

async function reject(id: number) {
  try {
    await requests.reject(id)
    notify.success('Request rejected')
  } catch (e) {
    notify.error(e)
    await load()
  }
}

async function withdraw(id: number) {
  try {
    await requests.withdraw(id)
    notify.success('Request withdrawn')
  } catch (e) {
    notify.error(e)
    await load()
  }
}

onMounted(load)
</script>

<template>
  <PageTitle title="Requests" subtitle="Exchange requests you received and sent" />
  <Card class="mb-4">
    <template #content>
      <Tabs v-model:value="tab">
        <TabList>
          <Tab value="inbox">Inbox ({{ requests.inbox.length }})</Tab>
          <Tab value="outbox">Outbox ({{ requests.outbox.length }})</Tab>
        </TabList>
      </Tabs>
    </template>
  </Card>

  <RequestList v-if="tab === 'inbox'" mode="inbox" :rows="requests.inbox" @accept="accept" @reject="reject" />
  <RequestList v-else mode="outbox" :rows="requests.outbox" @withdraw="withdraw" />
</template>
