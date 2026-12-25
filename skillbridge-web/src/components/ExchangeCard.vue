<script setup lang="ts">
import Card from 'primevue/card'
import Button from 'primevue/button'
import Tag from 'primevue/tag'
import { useRouter } from 'vue-router'
import StatusTag from '@/components/StatusTag.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import ExchangeProgress from '@/components/ExchangeProgress.vue'
import { formatDate } from '@/utils/format'
import type { ExchangeSummary } from '@/types'

const props = defineProps<{ exchange: ExchangeSummary }>()
const router = useRouter()
const open = () => router.push(`/exchanges/${props.exchange.id}`)
</script>

<template>
  <Card>
    <template #content>
      <div class="flex items-center gap-2">
        <RouterLink :to="`/users/${exchange.partner.id}`" class="flex items-center gap-2 font-medium text-surface-700">
          <UserAvatar :name="exchange.partner.name" />
          <span>{{ exchange.partner.name }}</span>
        </RouterLink>
        <StatusTag :status="exchange.status" class="ml-auto" />
      </div>

      <div class="mt-4 flex flex-wrap items-center gap-2 text-sm">
        <span class="text-surface-500">You teach</span>
        <Tag :value="exchange.iTeach.name" severity="secondary" />
        <i class="pi pi-arrow-right-arrow-left text-surface-400" />
        <span class="text-surface-500">You learn</span>
        <Tag :value="exchange.iLearn.name" severity="secondary" />
      </div>

      <div class="mt-4"><ExchangeProgress :progress="exchange.progress" /></div>

      <div class="mt-4 flex flex-wrap items-center gap-3">
        <span class="text-sm text-surface-500">
          Started {{ formatDate(exchange.startDate) }}
          <template v-if="exchange.endDate"> · Completed {{ formatDate(exchange.endDate) }}</template>
        </span>
        <Button label="Open exchange" icon="pi pi-arrow-right" size="small" class="ml-auto" @click="open" />
      </div>
    </template>
  </Card>
</template>
