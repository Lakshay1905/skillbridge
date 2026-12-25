<script setup lang="ts">
import { computed } from 'vue'
import ProgressBar from 'primevue/progressbar'
import { percent } from '@/utils/format'
import type { Progress } from '@/types'

const props = defineProps<{ progress: Progress; showSessions?: boolean }>()
const value = computed(() => percent(props.progress.goalsDone, props.progress.goalsTotal))
</script>

<template>
  <div>
    <ProgressBar :value="value" :show-value="false" style="height: 0.75rem" />
    <p class="mt-2 mb-0 text-sm text-surface-600">
      <template v-if="progress.goalsTotal === 0">No goals yet</template>
      <template v-else>{{ progress.goalsDone }} of {{ progress.goalsTotal }} goals done ({{ value }}%)</template>
      <template v-if="showSessions">
        · {{ progress.sessionsDone }} of {{ progress.sessionsTotal }} sessions done
      </template>
    </p>
  </div>
</template>
