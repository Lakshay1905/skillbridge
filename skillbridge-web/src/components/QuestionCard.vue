<script setup lang="ts">
import Card from 'primevue/card'
import Button from 'primevue/button'
import Tag from 'primevue/tag'
import { useRouter } from 'vue-router'
import StatusTag from '@/components/StatusTag.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import { formatDate } from '@/utils/format'
import type { QuestionSummary } from '@/types'

const props = defineProps<{ question: QuestionSummary; mine: boolean }>()
const router = useRouter()
const open = () => router.push(`/questions/${props.question.id}`)
</script>

<template>
  <Card>
    <template #content>
      <div class="flex flex-wrap items-center gap-2">
        <RouterLink :to="`/users/${question.author.id}`" class="flex items-center gap-2 font-medium text-surface-700">
          <UserAvatar :name="question.author.name" />
          <span>{{ question.author.name }}</span>
        </RouterLink>
        <span class="text-sm text-surface-500">asked on {{ formatDate(question.createdAt) }}</span>
        <Tag :value="question.skill.name" severity="secondary" class="ml-auto" />
      </div>

      <h3 class="mt-3 mb-1 text-lg font-semibold">
        <RouterLink :to="`/questions/${question.id}`" class="text-surface-900">{{ question.title }}</RouterLink>
      </h3>
      <p v-if="question.excerpt" class="m-0 line-clamp-2 text-surface-600">{{ question.excerpt }}</p>

      <div class="mt-4 flex flex-wrap items-center gap-3">
        <span class="flex items-center gap-1 text-sm text-surface-500">
          <i class="pi pi-comment" />
          {{ question.answerCount }} {{ question.answerCount === 1 ? 'answer' : 'answers' }}
        </span>
        <StatusTag v-if="question.answered" status="ANSWERED" />
        <Button
          v-if="!mine"
          :label="question.answerCount === 0 ? 'Be the first to answer' : 'Answer'"
          icon="pi pi-pencil"
          severity="secondary"
          size="small"
          class="ml-auto"
          @click="open"
        />
        <Button v-else label="Open" icon="pi pi-arrow-right" severity="secondary" size="small" class="ml-auto" @click="open" />
      </div>
    </template>
  </Card>
</template>
