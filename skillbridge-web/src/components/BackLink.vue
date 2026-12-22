<script setup lang="ts">
defineProps<{ to: string; label: string }>();
</script>

<template>
  <RouterLink :to="to" class="mb-3 inline-block text-sm text-primary"
    >&larr; {{ label }}</RouterLink
  >
</template>
