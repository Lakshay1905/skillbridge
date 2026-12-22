<script setup lang="ts">
defineProps<{ title: string; subtitle?: string }>()
</script>

<template>
  <div class="mb-6">
    <h1 class="m-0 text-2xl font-bold text-surface-900">{{ title }}</h1>
    <p v-if="subtitle" class="mt-1 mb-0 text-surface-500">{{ subtitle }}</p>
  </div>
</template>
