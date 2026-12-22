<script setup lang="ts">
defineProps<{ message?: string }>();
</script>

<template>
  <small
    v-if="message"
    role="alert"
    class="mb-3 flex items-center gap-1 text-red-600"
  >
    <i class="pi pi-exclamation-circle text-xs" />
    {{ message }}
  </small>
</template>
