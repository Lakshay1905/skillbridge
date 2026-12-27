<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import Card from 'primevue/card'
import Tag from 'primevue/tag'
import Message from 'primevue/message'
import PageTitle from '@/components/PageTitle.vue'
import ReviewList from '@/components/ReviewList.vue'
import EmptyState from '@/components/EmptyState.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import { usersApi } from '@/api/users'
import { getErrorMessage } from '@/api/http'
import { proficiencyLabel } from '@/constants'
import type { PublicProfile, Review } from '@/types'

const route = useRoute()
const profile = ref<PublicProfile | null>(null)
const reviews = ref<Review[]>([])
const error = ref('')

async function load() {
  error.value = ''
  profile.value = null
  reviews.value = []
  try {
    const id = Number(route.params.id)
    profile.value = await usersApi.getPublic(id)
    reviews.value = await usersApi.reviews(id)
  } catch (e) {
    error.value = getErrorMessage(e)
  }
}

watch(() => route.params.id, load, { immediate: true })
</script>

<template>
  <Message v-if="error" severity="error">{{ error }}</Message>
  <template v-else-if="profile">
    <PageTitle :title="profile.name" :subtitle="profile.city ?? 'Location not set'" />

    <Card class="mb-6">
      <template #content>
        <div class="mb-3 flex items-center gap-3">
          <UserAvatar :name="profile.name" size="xlarge" />
          <p class="m-0">{{ profile.bio ?? 'This user has not written a bio yet.' }}</p>
        </div>
        <p class="m-0 font-medium">
          <template v-if="profile.reviewCount > 0">
            Rating: {{ profile.averageRating.toFixed(1) }} / 5 ({{ profile.reviewCount }}
            {{ profile.reviewCount === 1 ? 'review' : 'reviews' }})
          </template>
          <template v-else>No reviews yet</template>
        </p>
        <p class="mt-1 mb-0 font-medium">
          Q&A: {{ profile.answerCount }} {{ profile.answerCount === 1 ? 'answer' : 'answers' }},
          {{ profile.acceptedAnswerCount }} accepted
        </p>
      </template>
    </Card>

    <div class="grid gap-6 md:grid-cols-2">
      <Card>
        <template #title>Can teach</template>
        <template #content>
          <EmptyState v-if="profile.offered.length === 0" icon="pi-bookmark" message="No skills to teach listed yet." compact />
          <div v-else class="flex flex-wrap gap-2">
            <Tag
              v-for="s in profile.offered"
              :key="s.id"
              :value="`${s.skill.name} · ${proficiencyLabel(s.proficiency)}`"
              severity="secondary"
            />
          </div>
        </template>
      </Card>
      <Card>
        <template #title>Wants to learn</template>
        <template #content>
          <EmptyState v-if="profile.wanted.length === 0" icon="pi-bookmark" message="No skills to learn listed yet." compact />
          <div v-else class="flex flex-wrap gap-2">
            <Tag
              v-for="s in profile.wanted"
              :key="s.id"
              :value="`${s.skill.name} · ${proficiencyLabel(s.proficiency)}`"
              severity="secondary"
            />
          </div>
        </template>
      </Card>
    </div>

    <Card class="mt-6">
      <template #title>Reviews</template>
      <template #content>
        <ReviewList :reviews="reviews" empty="Reviews from completed exchanges appear here." />
      </template>
    </Card>
  </template>
</template>
