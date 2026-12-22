<script setup lang="ts">
import { computed } from "vue";
import Avatar from "primevue/avatar";

const props = defineProps<{
  name: string;
  size?: "normal" | "large" | "xlarge";
}>();
const initial = computed(
  () => props.name.trim().charAt(0).toUpperCase() || "?",
);
</script>

<template>
  <Avatar
    :label="initial"
    shape="circle"
    :size="size ?? 'normal'"
    :style="{
      backgroundColor: 'var(--p-primary-100)',
      color: 'var(--p-primary-700)',
    }"
  />
</template>
