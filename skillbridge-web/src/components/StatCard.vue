<script setup lang="ts">
import Card from 'primevue/card'

defineProps<{ title: string; value: string; note?: string; to: string; linkLabel: string; icon?: string }>()
</script>

<template>
  <Card>
    <template #content>
      <div class="flex items-start justify-between gap-3">
        <div>
          <div class="text-sm text-surface-500">{{ title }}</div>
          <div class="mt-1 text-3xl font-semibold">{{ value }}</div>
        </div>
        <span
          v-if="icon"
          class="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-primary-50 text-primary"
        >
          <i :class="['pi', icon, 'text-lg']" />
        </span>
      </div>
      <div class="mt-1 min-h-5 text-sm text-surface-500">{{ note }}</div>
      <RouterLink :to="to" class="mt-3 inline-block text-primary">{{ linkLabel }}</RouterLink>
    </template>
  </Card>
</template>
