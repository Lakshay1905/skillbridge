<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Card from 'primevue/card'
import Button from 'primevue/button'
import Textarea from 'primevue/textarea'
import Tag from 'primevue/tag'
import Message from 'primevue/message'
import { useConfirm } from 'primevue/useconfirm'
import PageTitle from '@/components/PageTitle.vue'
import BackLink from '@/components/BackLink.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import EmptyState from '@/components/EmptyState.vue'
import FieldError from '@/components/FieldError.vue'
import AnswerItem from '@/components/AnswerItem.vue'
import QuestionDialog from '@/components/QuestionDialog.vue'
import { useAuthStore } from '@/stores/auth'
import { useQuestionsStore } from '@/stores/questions'
import { useNotify } from '@/composables/useNotify'
import { getErrorMessage } from '@/api/http'
import { formatDate } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const store = useQuestionsStore()
const notify = useNotify()
const confirm = useConfirm()

const error = ref('')
const showEdit = ref(false)
const newAnswer = ref('')
const answerError = ref('')
watch(newAnswer, () => (answerError.value = ''))
const posting = ref(false)

const question = computed(() => store.current)
const isAsker = computed(() => question.value?.author.id === auth.user?.id)
const alreadyAnswered = computed(() => question.value?.answers.some((a) => a.author.id === auth.user?.id) ?? false)

async function load() {
  error.value = ''
  store.current = null
  try {
    await store.loadOne(Number(route.params.id))
  } catch (e) {
    error.value = getErrorMessage(e)
  }
}
watch(() => route.params.id, load, { immediate: true })

function focusAnswer() {
  document.getElementById('answer-box')?.focus()
}

async function postAnswer() {
  answerError.value = ''
  if (!newAnswer.value.trim()) {
    answerError.value = 'Please write your answer first'
    return
  }
  posting.value = true
  try {
    await store.addAnswer(newAnswer.value)
    newAnswer.value = ''
    notify.success('Answer posted')
  } catch (e) {
    notify.error(e)
  } finally {
    posting.value = false
  }
}

function askDelete() {
  confirm.require({
    header: 'Delete question',
    message: 'Delete this question with all its answers? This cannot be undone.',
    rejectProps: { label: 'Cancel', severity: 'secondary' },
    acceptProps: { label: 'Delete', severity: 'danger' },
    accept: async () => {
      try {
        await store.remove()
        notify.success('Question deleted')
        router.push('/questions')
      } catch (e) {
        notify.error(e)
      }
    },
  })
}
</script>

<template>
  <Message v-if="error" severity="error">{{ error }}</Message>
  <template v-else-if="question">
    <BackLink to="/questions" label="All questions" />
    <PageTitle :title="question.title" />

    <Card class="mb-6">
      <template #content>
        <div class="mb-3 flex flex-wrap items-center gap-3">
          <UserAvatar :name="question.author.name" />
          <RouterLink :to="`/users/${question.author.id}`" class="font-medium text-primary">
            {{ question.author.name }}
          </RouterLink>
          <span class="text-sm text-surface-500">{{ formatDate(question.createdAt) }}</span>
          <Tag :value="question.skill.name" severity="secondary" />
        </div>
        <p class="mt-0 mb-3 whitespace-pre-line">{{ question.body }}</p>
        <div v-if="isAsker" class="flex gap-2">
          <Button label="Edit" icon="pi pi-pencil" severity="secondary" size="small" @click="showEdit = true" />
          <Button label="Delete" icon="pi pi-trash" severity="danger" size="small" text @click="askDelete" />
        </div>
      </template>
    </Card>

    <Card class="mb-6">
      <template #title>{{ question.answers.length }} {{ question.answers.length === 1 ? 'answer' : 'answers' }}</template>
      <template #content>
        <EmptyState
          v-if="question.answers.length === 0"
          icon="pi-comments"
          title="No answers yet"
          message="Be the first to help. Share what you know."
          action-label="Write an answer"
          action-icon="pi-pencil"
          @action="focusAnswer"
        />
        <AnswerItem v-for="a in question.answers" :key="a.id" :answer="a" :asker-id="question.author.id" />
      </template>
    </Card>

    <Card>
      <template #title>Your answer</template>
      <template #content>
        <p v-if="alreadyAnswered" class="m-0 text-surface-500">
          You have already answered this question. You can edit your answer above.
        </p>
        <template v-else>
          <Textarea id="answer-box" v-model="newAnswer" rows="4" placeholder="Write your answer" :invalid="!!answerError" fluid class="mb-2" />
          <FieldError :message="answerError" />
          <Button label="Post answer" icon="pi pi-send" :loading="posting" @click="postAnswer" />
        </template>
      </template>
    </Card>

    <QuestionDialog v-model:visible="showEdit" :question="question" />
  </template>
</template>
