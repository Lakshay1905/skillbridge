<script setup lang="ts">
import Rating from 'primevue/rating'
import EmptyState from '@/components/EmptyState.vue'
import { formatDate } from '@/utils/format'
import type { Review } from '@/types'

defineProps<{ reviews: Review[]; empty: string }>()
</script>

<template>
  <EmptyState v-if="reviews.length === 0" icon="pi-star" title="No reviews yet" :message="empty" compact />
  <ul v-else class="m-0 p-0 list-none">
    <li v-for="r in reviews" :key="r.id" class="py-3 border-b border-surface-200 last:border-b-0">
      <div class="flex flex-wrap items-center gap-3">
        <RouterLink :to="`/users/${r.reviewer.id}`" class="font-medium text-primary">{{ r.reviewer.name }}</RouterLink>
        <Rating :model-value="r.rating" readonly :cancel="false" />
        <span class="text-sm text-surface-500">{{ formatDate(r.createdAt) }}</span>
      </div>
      <p v-if="r.feedback" class="mt-2 mb-0">{{ r.feedback }}</p>
    </li>
  </ul>
</template>
