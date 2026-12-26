<script setup lang="ts">
import Card from 'primevue/card'
import Tag from 'primevue/tag'
import ProgressBar from 'primevue/progressbar'
import Button from 'primevue/button'
import UserAvatar from '@/components/UserAvatar.vue'
import { proficiencyLabel } from '@/constants'
import { useRouter } from 'vue-router'
import type { Match } from '@/types'

const props = defineProps<{ match: Match }>()
const emit = defineEmits<{ request: [match: Match] }>()
const router = useRouter()

function viewProfile() {
  router.push(`/users/${props.match.userId}`)
}
</script>

<template>
  <Card>
    <template #title>
      <div class="flex items-center justify-between gap-2">
        <RouterLink :to="`/users/${match.userId}`" class="flex items-center gap-3 hover:text-primary">
          <UserAvatar :name="match.name" />
          <span>{{ match.name }}</span>
        </RouterLink>
        <Tag :value="`${match.score}% match`" severity="success" />
      </div>
    </template>
    <template #subtitle>
      {{ match.city ?? 'Location not set' }}
      <template v-if="match.reviewCount > 0">
        · {{ match.averageRating.toFixed(1) }} / 5 ({{ match.reviewCount }})
      </template>
    </template>
    <template #content>
      <ProgressBar :value="match.score" :show-value="false" class="mb-4" style="height: 0.5rem" />

      <p class="mt-0 mb-1 text-sm font-medium text-surface-500">They can teach you (their level)</p>
      <div class="mb-3 flex flex-wrap gap-2">
        <Tag
          v-for="s in match.theyCanTeachMe"
          :key="s.id"
          :value="s.level ? `${s.name} · ${proficiencyLabel(s.level)}` : s.name"
          severity="secondary"
        />
      </div>

      <p class="mt-0 mb-1 text-sm font-medium text-surface-500">You can teach them (your level)</p>
      <div class="mb-4 flex flex-wrap gap-2">
        <Tag
          v-for="s in match.iCanTeachThem"
          :key="s.id"
          :value="s.level ? `${s.name} · ${proficiencyLabel(s.level)}` : s.name"
          severity="secondary"
        />
      </div>

      <div class="flex flex-wrap items-center gap-3">
        <Button v-if="match.relation === 'NONE'" label="Request exchange" icon="pi pi-send" size="small" @click="emit('request', match)" />
        <Button
          v-else-if="match.relation === 'REQUEST_RECEIVED'"
          label="Review request"
          icon="pi pi-inbox"
          size="small"
          @click="router.push('/requests')"
        />
        <Button label="View profile" icon="pi pi-user" severity="secondary" size="small" @click="viewProfile" />
        <Tag v-if="match.relation === 'REQUEST_SENT'" value="Request sent" severity="info" />
        <Tag v-else-if="match.relation === 'REQUEST_RECEIVED'" value="Sent you a request" severity="warn" />
      </div>
    </template>
  </Card>
</template>
