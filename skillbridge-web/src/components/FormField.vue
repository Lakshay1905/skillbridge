<script setup lang="ts">
defineProps<{ label: string; forId: string; error?: string }>();
</script>

<template>
  <div class="mb-4 flex flex-col gap-2">
    <label :for="forId" class="font-medium text-surface-700">{{ label }}</label>
    <slot />
    <small
      v-if="error"
      role="alert"
      class="flex items-center gap-1 text-red-600"
    >
      <i class="pi pi-exclamation-circle text-xs" />
      {{ error }}
    </small>
  </div>
</template>
