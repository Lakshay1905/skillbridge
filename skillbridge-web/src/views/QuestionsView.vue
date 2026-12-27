<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import Card from 'primevue/card'
import Select from 'primevue/select'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import IconField from 'primevue/iconfield'
import InputIcon from 'primevue/inputicon'
import Tabs from 'primevue/tabs'
import TabList from 'primevue/tablist'
import Tab from 'primevue/tab'
import PageTitle from '@/components/PageTitle.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import EmptyState from '@/components/EmptyState.vue'
import QuestionCard from '@/components/QuestionCard.vue'
import QuestionDialog from '@/components/QuestionDialog.vue'
import { useQuestionsStore } from '@/stores/questions'
import { useSkillsStore } from '@/stores/skills'
import { useAuthStore } from '@/stores/auth'
import { useNotify } from '@/composables/useNotify'

const store = useQuestionsStore()
const skills = useSkillsStore()
const auth = useAuthStore()
const notify = useNotify()
const router = useRouter()

const skillFilter = ref<number | null>(null)
const showAsk = ref(false)
const search = ref('')
const sortBy = ref<'newest' | 'answers'>('newest')
const SORT_OPTIONS = [
  { label: 'Newest', value: 'newest' },
  { label: 'Most answers', value: 'answers' },
]

async function load() {
  try {
    await store.load(skillFilter.value)
  } catch (e) {
    notify.error(e)
  }
}

onMounted(async () => {
  try {
    await Promise.all([skills.loadCatalog(), skills.loadMine()])
  } catch (e) {
    notify.error(e)
  }
  await load()
})

watch(skillFilter, load)

const tab = ref<'newest' | 'can' | 'none' | 'mine'>('newest')
const isMine = (q: { author: { id: number } }) => q.author.id === auth.user?.id
const offeredIds = computed(() => new Set(skills.offered.map((s) => s.skill.id)))

const canAnswer = computed(() => store.questions.filter((q) => !isMine(q) && !q.answered && offeredIds.value.has(q.skill.id)))
const noAnswers = computed(() => store.questions.filter((q) => q.answerCount === 0))
const mine = computed(() => store.questions.filter(isMine))

const tabList = computed(() =>
  tab.value === 'can' ? canAnswer.value : tab.value === 'none' ? noAnswers.value : tab.value === 'mine' ? mine.value : store.questions,
)

const shown = computed(() => {
  const words = search.value.trim().toLowerCase()
  const list = words
    ? tabList.value.filter((q) => `${q.title} ${q.excerpt} ${q.skill.name}`.toLowerCase().includes(words))
    : [...tabList.value]
  if (sortBy.value === 'answers') list.sort((a, b) => b.answerCount - a.answerCount)
  return list
})

const filtersActive = computed(() => search.value.trim() !== '' || skillFilter.value !== null)
function clearFilters() {
  search.value = ''
  skillFilter.value = null
}

type EmptyAction = 'ask' | 'clear' | 'profile' | null
const empty = computed<{ title: string; message: string; action: EmptyAction }>(() => {
  if (filtersActive.value && tabList.value.length > 0) {
    return { title: 'No questions match', message: 'Try other words or clear the filters.', action: 'clear' }
  }
  if (tab.value === 'can') {
    return skills.offered.length === 0
      ? { title: 'Add skills you can teach', message: 'We show questions about the skills you offer. Add some on My Profile.', action: 'profile' }
      : { title: 'Nothing to answer right now', message: 'There are no open questions about your skills. Check back later.', action: null }
  }
  if (tab.value === 'none') return { title: 'Everything has an answer', message: 'Every question here has been answered. Nice!', action: null }
  if (tab.value === 'mine') return { title: 'You have not asked anything yet', message: 'Stuck on something? Ask the community.', action: 'ask' }
  if (skillFilter.value) return { title: 'No questions about this skill', message: 'Be the first to ask one.', action: 'ask' }
  return { title: 'No questions yet', message: 'Start the conversation. Ask something about a skill you are learning.', action: 'ask' }
})

const emptyLabel = computed(() => ({ ask: 'Ask a question', clear: 'Clear filters', profile: 'Go to My Profile' })[empty.value.action ?? 'ask'])
function onEmptyAction() {
  if (empty.value.action === 'ask') showAsk.value = true
  if (empty.value.action === 'clear') clearFilters()
}

function opened(id: number) {
  router.push(`/questions/${id}`)
}
</script>

<template>
  <PageTitle title="Q&A" subtitle="Ask the community about a skill, or help someone by answering" />

  <Card class="mb-4">
    <template #content>
      <div class="flex items-center gap-3">
        <UserAvatar v-if="auth.user" :name="auth.user.name" />
        <button
          type="button"
          class="min-w-0 flex-1 cursor-pointer truncate rounded-full border border-surface-300 bg-surface-50 px-4 py-2 text-left text-surface-500 hover:bg-surface-100"
          @click="showAsk = true"
        >
          What do you want to know?
        </button>
        <Button label="Ask" icon="pi pi-plus" @click="showAsk = true" />
      </div>
    </template>
  </Card>

  <Card class="mb-4">
    <template #content>
      <Tabs v-model:value="tab" scrollable class="mb-4">
        <TabList>
          <Tab value="newest">Newest</Tab>
          <Tab value="can">Can you answer? ({{ canAnswer.length }})</Tab>
          <Tab value="none">No answers yet ({{ noAnswers.length }})</Tab>
          <Tab value="mine">My questions ({{ mine.length }})</Tab>
        </TabList>
      </Tabs>

      <div class="flex flex-wrap items-center gap-3">
        <IconField class="w-full sm:w-64">
          <InputIcon class="pi pi-search" />
          <InputText v-model="search" placeholder="Search questions" aria-label="Search questions" fluid />
        </IconField>
        <Select
          v-model="skillFilter"
          :options="skills.catalog"
          option-label="name"
          option-value="id"
          placeholder="All skills"
          aria-label="Filter by skill"
          show-clear
          filter
          class="w-full sm:w-52"
        />
        <Select
          v-model="sortBy"
          :options="SORT_OPTIONS"
          option-label="label"
          option-value="value"
          aria-label="Sort by"
          class="w-full sm:w-48"
        />
        <Button v-if="filtersActive" label="Clear" icon="pi pi-filter-slash" severity="secondary" text @click="clearFilters" />
      </div>
    </template>
  </Card>

  <Card v-if="shown.length === 0">
    <template #content>
      <EmptyState
        icon="pi-comments"
        :title="empty.title"
        :message="empty.message"
        :to="empty.action === 'profile' ? '/profile' : undefined"
        :action-label="empty.action ? emptyLabel : undefined"
        :action-icon="empty.action === 'clear' ? 'pi-filter-slash' : empty.action === 'ask' ? 'pi-plus' : 'pi-arrow-right'"
        @action="onEmptyAction"
      />
    </template>
  </Card>
  <div v-else class="grid gap-4">
    <QuestionCard v-for="q in shown" :key="q.id" :question="q" :mine="isMine(q)" />
  </div>

  <QuestionDialog v-model:visible="showAsk" :question="null" @saved="opened" />
</template>
