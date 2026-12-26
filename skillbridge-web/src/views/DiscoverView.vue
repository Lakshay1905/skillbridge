<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import Card from 'primevue/card'
import Select from 'primevue/select'
import Button from 'primevue/button'
import EmptyState from '@/components/EmptyState.vue'
import PageTitle from '@/components/PageTitle.vue'
import MatchCard from '@/components/MatchCard.vue'
import RequestExchangeDialog from '@/components/RequestExchangeDialog.vue'
import { useSkillsStore } from '@/stores/skills'
import { useMatchesStore } from '@/stores/matches'
import { useNotify } from '@/composables/useNotify'
import type { Match } from '@/types'

const skills = useSkillsStore()
const matchesStore = useMatchesStore()
const notify = useNotify()

const ready = computed(() => skills.offered.length > 0 && skills.wanted.length > 0)
const loaded = ref(false)

const showRequest = ref(false)
const selected = ref<Match | null>(null)

function openRequest(match: Match) {
  selected.value = match
  showRequest.value = true
}

async function reload() {
  try {
    await matchesStore.load()
  } catch (e) {
    notify.error(e)
  }
}

const SCORE_OPTIONS = [
  { label: 'Any match', value: 0 },
  { label: '25% or more', value: 25 },
  { label: '50% or more', value: 50 },
  { label: '75% or more', value: 75 },
]
const SORT_OPTIONS = [
  { label: 'Best match', value: 'score' },
  { label: 'Highest rated', value: 'rating' },
  { label: 'Name A to Z', value: 'name' },
]
const skillFilter = ref<number | null>(null)
const cityFilter = ref<string | null>(null)
const minScore = ref(0)
const sortBy = ref<'score' | 'rating' | 'name'>('score')

const skillOptions = computed(() => {
  const byId = new Map<number, string>()
  for (const m of matchesStore.matches) for (const s of m.theyCanTeachMe) byId.set(s.id, s.name)
  return [...byId].map(([id, name]) => ({ id, name })).sort((a, b) => a.name.localeCompare(b.name))
})
const cityOptions = computed(() =>
  [...new Set(matchesStore.matches.map((m) => m.city).filter((c): c is string => !!c))].sort(),
)

const shown = computed(() => {
  const list = matchesStore.matches.filter(
    (m) =>
      m.score >= minScore.value &&
      (cityFilter.value === null || m.city === cityFilter.value) &&
      (skillFilter.value === null || m.theyCanTeachMe.some((s) => s.id === skillFilter.value)),
  )
  if (sortBy.value === 'rating') list.sort((a, b) => b.averageRating - a.averageRating || b.score - a.score)
  if (sortBy.value === 'name') list.sort((a, b) => a.name.localeCompare(b.name))
  return list
})

const filtersActive = computed(
  () => skillFilter.value !== null || cityFilter.value !== null || minScore.value > 0 || sortBy.value !== 'score',
)

function clearFilters() {
  skillFilter.value = null
  cityFilter.value = null
  minScore.value = 0
  sortBy.value = 'score'
}

onMounted(async () => {
  try {
    await skills.loadMine()
    if (ready.value) await matchesStore.load()
  } catch (e) {
    notify.error(e)
  } finally {
    loaded.value = true
  }
})
</script>

<template>
  <PageTitle title="Discover" subtitle="People who can teach what you want and want to learn what you offer" />

  <Card v-if="!ready">
    <template #content>
      <EmptyState
        icon="pi-bookmark"
        title="Add your skills to see matches"
        message="You need at least one skill you offer and one you want to learn."
        to="/profile"
        action-label="Go to My Profile"
        action-icon="pi-arrow-right"
      />
    </template>
  </Card>

  <template v-else>
    <p v-if="!loaded" class="text-surface-500">Finding matches...</p>
    <Card v-else-if="matchesStore.matches.length === 0">
      <template #content>
        <EmptyState
          icon="pi-users"
          title="No matches yet"
          message="No one offers what you want and wants what you offer. Adding more skills to your lists helps."
          to="/profile"
          action-label="Update my skills"
          action-icon="pi-pencil"
        />
      </template>
    </Card>
    <template v-else>
      <div class="mb-4 flex flex-wrap items-center gap-3">
        <Select
          v-model="skillFilter"
          :options="skillOptions"
          option-label="name"
          option-value="id"
          placeholder="Skill they can teach"
          aria-label="Filter by skill they can teach"
          show-clear
          class="w-full sm:w-56"
        />
        <Select
          v-model="cityFilter"
          :options="cityOptions"
          placeholder="Any city"
          aria-label="Filter by city"
          show-clear
          class="w-full sm:w-44"
        />
        <Select
          v-model="minScore"
          :options="SCORE_OPTIONS"
          option-label="label"
          option-value="value"
          aria-label="Minimum match"
          class="w-full sm:w-40"
        />
        <Select
          v-model="sortBy"
          :options="SORT_OPTIONS"
          option-label="label"
          option-value="value"
          aria-label="Sort by"
          class="w-full sm:w-40"
        />
        <Button v-if="filtersActive" label="Clear" icon="pi pi-filter-slash" severity="secondary" text @click="clearFilters" />
      </div>
      <p class="mt-0 mb-4 text-sm text-surface-500">Showing {{ shown.length }} of {{ matchesStore.matches.length }} people</p>

      <EmptyState v-if="shown.length === 0" icon="pi-filter-slash" message="No one matches these filters.">
        <Button label="Clear filters" icon="pi pi-filter-slash" severity="secondary" size="small" @click="clearFilters" />
      </EmptyState>
      <div v-else class="grid gap-6 md:grid-cols-2">
        <MatchCard v-for="m in shown" :key="m.userId" :match="m" @request="openRequest" />
      </div>
    </template>
    <RequestExchangeDialog v-model:visible="showRequest" :match="selected" @sent="reload" />
  </template>
</template>
