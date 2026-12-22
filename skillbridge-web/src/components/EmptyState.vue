<script setup lang="ts">
import Button from "primevue/button";
import { useRouter } from "vue-router";

const props = defineProps<{
  message: string;
  title?: string;
  icon?: string;
  to?: string;
  actionLabel?: string;
  actionIcon?: string;
  compact?: boolean;
  linkLabel?: string;
}>();
const emit = defineEmits<{ action: [] }>();
const router = useRouter();

function onClick() {
  if (props.to) router.push(props.to);
  else emit("action");
}
</script>

<template>
  <div :class="['text-center text-surface-500', compact ? 'py-4' : 'py-8']">
    <span
      class="mb-3 inline-flex h-12 w-12 items-center justify-center rounded-full bg-surface-100 text-surface-400"
    >
      <i :class="['pi', icon ?? 'pi-inbox', 'text-xl']" />
    </span>
    <p v-if="title" class="m-0 mb-1 font-semibold text-surface-700">
      {{ title }}
    </p>
    <p class="m-0 mx-auto max-w-md text-sm">{{ message }}</p>
    <div v-if="$slots.default" class="mt-3"><slot /></div>
    <Button
      v-else-if="actionLabel || linkLabel"
      :label="actionLabel ?? linkLabel"
      :icon="actionIcon ? `pi ${actionIcon}` : undefined"
      size="small"
      class="mt-4"
      @click="onClick"
    />
  </div>
</template>
