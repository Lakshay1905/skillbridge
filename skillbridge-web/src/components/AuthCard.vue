<script setup lang="ts">
import Card from 'primevue/card'

defineProps<{ title: string }>()
</script>

<template>
  <div class="mx-auto mt-10 max-w-md">
    <p class="mb-4 text-center text-3xl font-bold text-primary">SkillBridge</p>
    <Card>
      <template #title>{{ title }}</template>
      <template #content>
        <slot />
      </template>
    </Card>
  </div>
</template>
