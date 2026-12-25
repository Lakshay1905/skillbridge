<script setup lang="ts">
import Card from 'primevue/card'
import Button from 'primevue/button'
import Tag from 'primevue/tag'
import { useRouter } from 'vue-router'
import StatusTag from '@/components/StatusTag.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import { formatDate } from '@/utils/format'
import type { ExchangeRequest } from '@/types'

const props = defineProps<{ request: ExchangeRequest; mode: 'inbox' | 'outbox' }>()
defineEmits<{ accept: []; reject: []; withdraw: [] }>()
const router = useRouter()

const inbox = () => props.mode === 'inbox'
const person = () => (inbox() ? props.request.sender : props.request.receiver)
const iTeach = () => (inbox() ? props.request.wantedSkill : props.request.offeredSkill)
const iLearn = () => (inbox() ? props.request.offeredSkill : props.request.wantedSkill)
</script>

<template>
  <Card>
    <template #content>
      <div class="flex items-center gap-2">
        <RouterLink :to="`/users/${person().id}`" class="flex items-center gap-2 font-medium text-surface-700">
          <UserAvatar :name="person().name" />
          <span>{{ person().name }}</span>
        </RouterLink>
        <span class="text-sm text-surface-500">{{ inbox() ? 'sent you a request' : 'received your request' }}</span>
        <StatusTag :status="request.status" class="ml-auto" />
      </div>

      <div class="mt-4 flex flex-wrap items-center gap-2 text-sm">
        <span class="text-surface-500">You teach</span>
        <Tag :value="iTeach().name" severity="secondary" />
        <i class="pi pi-arrow-right-arrow-left text-surface-400" />
        <span class="text-surface-500">You learn</span>
        <Tag :value="iLearn().name" severity="secondary" />
      </div>

      <p v-if="request.message" class="mt-4 mb-0 border-l-4 border-surface-200 pl-3 text-surface-600">
        {{ request.message }}
      </p>

      <div class="mt-4 flex flex-wrap items-center gap-2">
        <span class="text-sm text-surface-500">Sent {{ formatDate(request.createdAt) }}</span>
        <div class="ml-auto flex flex-wrap items-center gap-2">
          <template v-if="inbox() && request.status === 'PENDING'">
            <Button label="Accept" icon="pi pi-check" size="small" @click="$emit('accept')" />
            <Button label="Reject" icon="pi pi-times" severity="danger" size="small" text @click="$emit('reject')" />
          </template>
          <Button
            v-else-if="!inbox() && request.status === 'PENDING'"
            label="Withdraw"
            icon="pi pi-undo"
            severity="danger"
            size="small"
            text
            @click="$emit('withdraw')"
          />
          <Button
            v-else-if="request.status === 'ACCEPTED' && request.exchangeId"
            label="Open exchange"
            icon="pi pi-arrow-right"
            severity="secondary"
            size="small"
            @click="router.push(`/exchanges/${request.exchangeId}`)"
          />
        </div>
      </div>
    </template>
  </Card>
</template>
