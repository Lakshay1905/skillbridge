<script setup lang="ts">
import Card from 'primevue/card'
import { useConfirm } from 'primevue/useconfirm'
import EmptyState from '@/components/EmptyState.vue'
import RequestCard from '@/components/RequestCard.vue'
import type { ExchangeRequest } from '@/types'

const props = defineProps<{ mode: 'inbox' | 'outbox'; rows: ExchangeRequest[] }>()
const emit = defineEmits<{ accept: [id: number]; reject: [id: number]; withdraw: [id: number] }>()

const confirm = useConfirm()
const isInbox = () => props.mode === 'inbox'

function askReject(r: ExchangeRequest) {
  confirm.require({
    header: 'Reject request',
    message: `Reject the request from ${r.sender.name}?`,
    rejectProps: { label: 'Cancel', severity: 'secondary' },
    acceptProps: { label: 'Reject', severity: 'danger' },
    accept: () => emit('reject', r.id),
  })
}

function askWithdraw(r: ExchangeRequest) {
  confirm.require({
    header: 'Withdraw request',
    message: `Withdraw your request to ${r.receiver.name}? It will be removed.`,
    rejectProps: { label: 'Keep it', severity: 'secondary' },
    acceptProps: { label: 'Withdraw', severity: 'danger' },
    accept: () => emit('withdraw', r.id),
  })
}
</script>

<template>
  <Card v-if="rows.length === 0">
    <template #content>
      <EmptyState
        :icon="isInbox() ? 'pi-inbox' : 'pi-send'"
        :title="isInbox() ? 'No requests received yet' : 'You have not sent any requests'"
        :message="
          isInbox()
            ? 'When someone asks to exchange skills with you, the request shows up here.'
            : 'Find someone on Discover whose skills match yours and send them a request.'
        "
        :to="isInbox() ? undefined : '/discover'"
        :action-label="isInbox() ? undefined : 'Find people'"
        action-icon="pi-search"
      />
    </template>
  </Card>
  <div v-else class="grid gap-4">
    <RequestCard
      v-for="r in rows"
      :key="r.id"
      :request="r"
      :mode="mode"
      @accept="emit('accept', r.id)"
      @reject="askReject(r)"
      @withdraw="askWithdraw(r)"
    />
  </div>
</template>
