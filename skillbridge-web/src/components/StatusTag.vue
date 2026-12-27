<script setup lang="ts">
import { computed } from 'vue'
import Tag from 'primevue/tag'
import type { Status } from '@/types'

const severityMap: Record<Status, 'success' | 'info' | 'warn' | 'danger' | 'secondary'> = {
  PENDING: 'warn',
  ACCEPTED: 'success',
  REJECTED: 'danger',
  ACTIVE: 'info',
  COMPLETED: 'success',
  SCHEDULED: 'info',
  DONE: 'success',
  CANCELLED: 'secondary',
  ANSWERED: 'success',
}

const props = defineProps<{ status: Status }>()
const severity = computed(() => severityMap[props.status])
</script>

<template>
  <Tag :value="status" :severity="severity" />
</template>
