<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import Card from 'primevue/card'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import Button from 'primevue/button'
import Message from 'primevue/message'
import { useConfirm } from 'primevue/useconfirm'
import PageTitle from '@/components/PageTitle.vue'
import BackLink from '@/components/BackLink.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusTag from '@/components/StatusTag.vue'
import SessionCard from '@/components/SessionCard.vue'
import ExchangeProgress from '@/components/ExchangeProgress.vue'
import GoalDialog from '@/components/GoalDialog.vue'
import SessionDialog from '@/components/SessionDialog.vue'
import ReviewDialog from '@/components/ReviewDialog.vue'
import ReviewList from '@/components/ReviewList.vue'
import { useAuthStore } from '@/stores/auth'
import { useExchangesStore } from '@/stores/exchanges'
import { useNotify } from '@/composables/useNotify'
import { getErrorMessage } from '@/api/http'
import { formatDate } from '@/utils/format'
import type { Goal, SessionItem } from '@/types'

const route = useRoute()
const auth = useAuthStore()
const store = useExchangesStore()
const notify = useNotify()
const confirm = useConfirm()

const exchange = computed(() => store.current)
const active = computed(() => exchange.value?.status === 'ACTIVE')
const loadError = ref('')

const myReview = computed(() => exchange.value?.reviews.find((r) => r.reviewer.id === auth.user?.id))
const canReview = computed(() => exchange.value?.status === 'COMPLETED' && !myReview.value)

const showGoal = ref(false)
const editingGoal = ref<Goal | null>(null)
const showReview = ref(false)
const showSession = ref(false)
const editingSession = ref<SessionItem | null>(null)

onMounted(async () => {
  store.current = null
  try {
    await store.loadOne(Number(route.params.id))
  } catch (e) {
    loadError.value = getErrorMessage(e)
  }
})

async function run(action: () => Promise<void>, successMessage: string) {
  try {
    await action()
    notify.success(successMessage)
  } catch (e) {
    notify.error(e)
    await store.refresh().catch(() => {})
  }
}

const isMine = (g: Goal) => g.owner.id === auth.user?.id

function openAddGoal() {
  editingGoal.value = null
  showGoal.value = true
}
function openEditGoal(g: Goal) {
  editingGoal.value = g
  showGoal.value = true
}
function toggleGoal(g: Goal) {
  const done = g.status !== 'DONE'
  run(
    () =>
      store.updateGoal(g.id, {
        title: g.title,
        description: g.description ?? '',
        targetDate: g.targetDate,
        status: done ? 'DONE' : 'PENDING',
      }),
    done ? 'Goal marked as done' : 'Goal reopened',
  )
}
function askDeleteGoal(g: Goal) {
  confirm.require({
    header: 'Delete goal',
    message: `Delete the goal "${g.title}"?`,
    rejectProps: { label: 'Cancel', severity: 'secondary' },
    acceptProps: { label: 'Delete', severity: 'danger' },
    accept: () => run(() => store.deleteGoal(g.id), 'Goal deleted'),
  })
}

function askComplete() {
  confirm.require({
    header: 'Complete exchange',
    message: 'Mark this exchange as completed? Goals and sessions can no longer be changed, and you can both write reviews.',
    rejectProps: { label: 'Not yet', severity: 'secondary' },
    acceptProps: { label: 'Complete exchange' },
    accept: () => run(() => store.complete(), 'Exchange completed'),
  })
}

function openAddSession() {
  editingSession.value = null
  showSession.value = true
}
function openEditSession(s: SessionItem) {
  editingSession.value = s
  showSession.value = true
}
function markSessionDone(s: SessionItem) {
  run(() => store.setSessionStatus(s.id, 'DONE'), 'Session marked as done')
}
function askCancelSession(s: SessionItem) {
  confirm.require({
    header: 'Cancel session',
    message: `Cancel the session "${s.topic}"?`,
    rejectProps: { label: 'Keep it', severity: 'secondary' },
    acceptProps: { label: 'Cancel session', severity: 'danger' },
    accept: () => run(() => store.setSessionStatus(s.id, 'CANCELLED'), 'Session cancelled'),
  })
}
</script>

<template>
  <Message v-if="loadError" severity="error">{{ loadError }}</Message>

  <template v-else-if="exchange">
    <BackLink to="/exchanges" label="My Exchanges" />
    <PageTitle
      :title="`Exchange with ${exchange.partner.name}`"
      :subtitle="`You teach ${exchange.iTeach.name} · You learn ${exchange.iLearn.name}`"
    />
    <p class="-mt-4 mb-6">
      <RouterLink :to="`/users/${exchange.partner.id}`" class="text-primary">View {{ exchange.partner.name }}'s profile</RouterLink>
    </p>

    <Card class="mb-6">
      <template #title>
        <div class="flex items-center justify-between gap-3">
          <div class="flex items-center gap-3">
            <span>Learning progress</span>
            <StatusTag :status="exchange.status" />
          </div>
          <Button v-if="active" label="Complete exchange" icon="pi pi-check-circle" size="small" @click="askComplete" />
        </div>
      </template>
      <template #subtitle>Started {{ formatDate(exchange.startDate) }}</template>
      <template #content>
        <ExchangeProgress :progress="exchange.progress" show-sessions />
        <p v-if="!active" class="mt-3 mb-0 text-sm text-surface-500">
          This exchange is completed. Goals and sessions can no longer be changed.
        </p>
      </template>
    </Card>

    <Card class="mb-6">
      <template #title>
        <div class="flex items-center justify-between gap-3">
          <span>Learning goals</span>
          <Button v-if="active" label="Add goal" icon="pi pi-plus" size="small" @click="openAddGoal" />
        </div>
      </template>
      <template #content>
        <p class="mt-0 mb-3 text-sm text-surface-500">
          Goals are what <strong>you</strong> want to learn from this exchange (for example
          {{ exchange.iLearn.name }}). You can see your partner's goals, but only they can change them.
        </p>
        <DataTable :value="exchange.goals" size="small" data-key="id">
          <template #empty>
            <EmptyState
              icon="pi-flag"
              title="No goals yet"
              :message="active ? 'Add the first thing you want to learn in this exchange.' : 'No goals were added to this exchange.'"
              :action-label="active ? 'Add goal' : undefined"
              action-icon="pi-plus"
              @action="openAddGoal"
            />
          </template>
          <Column header="Goal">
            <template #body="{ data }">
              <div class="font-medium">{{ data.title }}</div>
              <div v-if="data.description" class="text-sm text-surface-500">{{ data.description }}</div>
            </template>
          </Column>
          <Column header="Set by">
            <template #body="{ data }">
              <template v-if="isMine(data)">You</template>
              <RouterLink v-else :to="`/users/${data.owner.id}`" class="text-primary">{{ data.owner.name }}</RouterLink>
            </template>
          </Column>
          <Column header="Skill">
            <template #body="{ data }">{{ isMine(data) ? exchange.iLearn.name : exchange.iTeach.name }}</template>
          </Column>
          <Column header="Target">
            <template #body="{ data }">{{ formatDate(data.targetDate) }}</template>
          </Column>
          <Column header="Status">
            <template #body="{ data }"><StatusTag :status="data.status" /></template>
          </Column>
          <Column header="">
            <template #body="{ data }">
              <div v-if="active && isMine(data)" class="flex flex-wrap gap-1">
                <Button
                  :label="data.status === 'DONE' ? 'Reopen' : 'Mark done'"
                  :icon="data.status === 'DONE' ? 'pi pi-replay' : 'pi pi-check'"
                  :severity="data.status === 'DONE' ? 'secondary' : undefined"
                  size="small"
                  @click="toggleGoal(data)"
                />
                <Button label="Edit" icon="pi pi-pencil" severity="secondary" size="small" text @click="openEditGoal(data)" />
                <Button label="Delete" icon="pi pi-trash" severity="danger" size="small" text @click="askDeleteGoal(data)" />
              </div>
            </template>
          </Column>
        </DataTable>
      </template>
    </Card>

    <Card>
      <template #title>
        <div class="flex items-center justify-between gap-3">
          <span>Sessions</span>
          <Button v-if="active" label="Schedule session" icon="pi pi-calendar-plus" size="small" @click="openAddSession" />
        </div>
      </template>
      <template #content>
        <p class="mt-0 mb-3 text-sm text-surface-500">
          Sessions are meetings you share with {{ exchange.partner.name }}. Either of you can schedule or edit
          them. Choose which skill is taught in each session.
        </p>
        <EmptyState
          v-if="exchange.sessions.length === 0"
          icon="pi-calendar"
          title="No sessions yet"
          :message="active ? 'Schedule your first meeting and add a meeting link.' : 'No sessions were scheduled in this exchange.'"
          :action-label="active ? 'Schedule session' : undefined"
          action-icon="pi-calendar-plus"
          @action="openAddSession"
        />
        <div v-else class="grid gap-3">
          <SessionCard
            v-for="s in exchange.sessions"
            :key="s.id"
            :session="s"
            :me-id="auth.user?.id"
            :editable="active && s.status === 'SCHEDULED'"
            @done="markSessionDone(s)"
            @edit="openEditSession(s)"
            @cancel="askCancelSession(s)"
          />
        </div>
      </template>
    </Card>

    <Card v-if="!active" class="mt-6">
      <template #title>
        <div class="flex items-center justify-between gap-3">
          <span>Reviews</span>
          <Button v-if="canReview" :label="`Review ${exchange.partner.name}`" icon="pi pi-star" size="small" @click="showReview = true" />
        </div>
      </template>
      <template #content>
        <p v-if="myReview" class="mt-0 mb-3 text-sm text-surface-500">You have reviewed {{ exchange.partner.name }}.</p>
        <ReviewList :reviews="exchange.reviews" :empty="active ? 'Reviews can be written once the exchange is completed.' : 'Be the first to review your partner.'" />
      </template>
    </Card>

    <ReviewDialog v-model:visible="showReview" :partner-name="exchange.partner.name" />
    <GoalDialog v-model:visible="showGoal" :goal="editingGoal" />
    <SessionDialog v-model:visible="showSession" :session="editingSession" />
  </template>
</template>
