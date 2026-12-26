<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import Card from 'primevue/card'
import Message from 'primevue/message'
import PageTitle from '@/components/PageTitle.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatCard from '@/components/StatCard.vue'
import ExchangeCard from '@/components/ExchangeCard.vue'
import SessionCard from '@/components/SessionCard.vue'
import { useAuthStore } from '@/stores/auth'
import { useExchangesStore } from '@/stores/exchanges'
import { useRequestsStore } from '@/stores/requests'
import { exchangesApi } from '@/api/exchanges'
import { usersApi } from '@/api/users'
import { getErrorMessage } from '@/api/http'
import { toLocalDateTime } from '@/utils/format'
import type { PublicProfile, UpcomingSession } from '@/types'

const auth = useAuthStore()
const exchangesStore = useExchangesStore()
const requestsStore = useRequestsStore()

const upcoming = ref<UpcomingSession[]>([])
const profile = ref<PublicProfile | null>(null)
const loaded = ref(false)
const error = ref('')

const activeExchanges = computed(() => exchangesStore.exchanges.filter((e) => e.status === 'ACTIVE'))
const waitingRequests = computed(() => requestsStore.inbox.filter((r) => r.status === 'PENDING').length)
const needsSkills = computed(() => !!profile.value && (profile.value.offered.length === 0 || profile.value.wanted.length === 0))

const ratingValue = computed(() =>
  profile.value && profile.value.reviewCount > 0 ? `${profile.value.averageRating.toFixed(1)} / 5` : 'No reviews yet',
)
const ratingNote = computed(() =>
  profile.value && profile.value.reviewCount > 0
    ? `${profile.value.reviewCount} ${profile.value.reviewCount === 1 ? 'review' : 'reviews'}`
    : 'Reviews appear after a completed exchange',
)

onMounted(async () => {
  try {
    const [, , sessions, me] = await Promise.all([
      exchangesStore.load(),
      requestsStore.load(),
      exchangesApi.upcomingSessions(toLocalDateTime(new Date())),
      usersApi.getPublic(auth.user!.id),
    ])
    upcoming.value = sessions
    profile.value = me
  } catch (e) {
    error.value = getErrorMessage(e)
  } finally {
    loaded.value = true
  }
})
</script>

<template>
  <PageTitle :title="`Welcome, ${auth.user?.name ?? ''}`" subtitle="Your SkillBridge home" />

  <Message v-if="error" severity="error" class="mb-6">{{ error }}</Message>

  <template v-else-if="loaded">
    <Message v-if="needsSkills" severity="info" class="mb-6">
      Add the skills you offer and the skills you want to see matches.
      <RouterLink to="/profile" class="text-primary">Go to My Profile</RouterLink>
    </Message>

    <div class="mb-6 grid gap-6 md:grid-cols-3">
      <StatCard
        title="Active exchanges"
        :value="String(activeExchanges.length)"
        note="Exchanges you are taking part in"
        to="/exchanges"
        link-label="My Exchanges"
        icon="pi-arrow-right-arrow-left"
      />
      <StatCard
        title="Requests waiting for you"
        :value="String(waitingRequests)"
        note="Pending requests in your inbox"
        to="/requests"
        link-label="Open Requests"
        icon="pi-inbox"
      />
      <StatCard
        title="Your rating"
        :value="ratingValue"
        :note="ratingNote"
        :to="`/users/${auth.user?.id}`"
        link-label="View my public profile"
        icon="pi-star"
      />
    </div>

    <Card class="mb-6">
      <template #title>Upcoming sessions</template>
      <template #content>
        <EmptyState
          v-if="upcoming.length === 0"
          icon="pi-calendar"
          title="No upcoming sessions"
          message="Schedule one from an active exchange."
          to="/exchanges"
          action-label="Open My Exchanges"
          action-icon="pi-arrow-right"
        />
        <div v-else class="grid gap-3">
          <SessionCard
            v-for="u in upcoming"
            :key="u.id"
            :session="u"
            :me-id="auth.user?.id"
            :partner="u.partner"
            :exchange-id="u.exchangeId"
          />
        </div>
      </template>
    </Card>

    <section>
      <h2 class="m-0 mb-4 text-xl font-medium">Active exchanges</h2>
      <Card v-if="activeExchanges.length === 0">
        <template #content>
          <EmptyState
            icon="pi-arrow-right-arrow-left"
            title="No active exchanges yet"
            message="Find someone who teaches what you want to learn."
            to="/discover"
            action-label="Find a match"
            action-icon="pi-search"
          />
        </template>
      </Card>
      <div v-else class="grid gap-4 md:grid-cols-2">
        <ExchangeCard v-for="e in activeExchanges" :key="e.id" :exchange="e" />
      </div>
    </section>
  </template>
</template>
