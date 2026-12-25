<script setup lang="ts">
import { computed } from 'vue'
import Button from 'primevue/button'
import StatusTag from '@/components/StatusTag.vue'
import { taughtBy } from '@/utils/format'
import type { Skill, Status, UserSummary } from '@/types'

interface SessionLike {
  topic: string
  description?: string | null
  scheduledAt: string
  durationMinutes: number
  meetingLink: string | null
  status?: Status
  skill: Skill | null
  teacher: UserSummary | null
}

const props = defineProps<{
  session: SessionLike
  meId?: number
  partner?: UserSummary
  exchangeId?: number
  editable?: boolean
}>()
defineEmits<{ done: []; edit: []; cancel: [] }>()

const when = computed(() => new Date(props.session.scheduledAt))
const month = computed(() => when.value.toLocaleDateString([], { month: 'short' }))
const day = computed(() => when.value.getDate())
const weekdayAndTime = computed(
  () => `${when.value.toLocaleDateString([], { weekday: 'short' })} · ${when.value.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' })}`,
)
const scheduled = computed(() => !props.session.status || props.session.status === 'SCHEDULED')
</script>

<template>
  <div class="flex gap-3 rounded-lg border border-surface-200 p-3 sm:gap-4 sm:p-4">
    <div
      :class="[
        'flex h-14 w-14 shrink-0 flex-col items-center justify-center rounded-lg sm:h-16 sm:w-16',
        scheduled ? 'bg-primary-50 text-primary' : 'bg-surface-100 text-surface-500',
      ]"
    >
      <span class="text-xs font-semibold uppercase">{{ month }}</span>
      <span class="text-xl font-bold leading-none sm:text-2xl">{{ day }}</span>
    </div>

    <div class="min-w-0 flex-1">
      <div class="flex flex-wrap items-start gap-2">
        <div class="min-w-[10rem] flex-1">
          <div class="font-semibold">{{ session.topic }}</div>
          <div class="text-sm text-surface-500">{{ weekdayAndTime }} · {{ session.durationMinutes }} min</div>
        </div>
        <StatusTag v-if="session.status" :status="session.status" />
      </div>

      <p v-if="session.description" class="mt-2 mb-0 text-sm text-surface-600">{{ session.description }}</p>
      <p v-if="session.skill" class="mt-2 mb-0 text-sm text-surface-600">
        {{ session.skill.name }}
        <template v-if="session.teacher"> · taught by {{ taughtBy(session.teacher, meId) }}</template>
      </p>
      <p v-if="partner" class="mt-2 mb-0 text-sm text-surface-600">
        with <RouterLink :to="`/users/${partner.id}`" class="text-primary">{{ partner.name }}</RouterLink>
      </p>

      <div class="mt-3 flex flex-wrap items-center gap-2">
        <Button
          v-if="session.meetingLink && scheduled"
          as="a"
          :href="session.meetingLink"
          target="_blank"
          rel="noopener noreferrer"
          label="Join meeting"
          icon="pi pi-video"
          size="small"
        />
        <span v-else-if="!session.meetingLink" class="text-sm text-surface-500">No meeting link</span>
        <Button
          v-if="exchangeId"
          label="Open exchange"
          icon="pi pi-arrow-right"
          severity="secondary"
          size="small"
          @click="$router.push(`/exchanges/${exchangeId}`)"
        />
        <template v-if="editable">
          <Button label="Done" icon="pi pi-check" severity="secondary" size="small" @click="$emit('done')" />
          <Button label="Edit" icon="pi pi-pencil" severity="secondary" size="small" text @click="$emit('edit')" />
          <Button label="Cancel" icon="pi pi-ban" severity="danger" size="small" text @click="$emit('cancel')" />
        </template>
      </div>
    </div>
  </div>
</template>
