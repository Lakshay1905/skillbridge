<script setup lang="ts">
import { ref, watch } from 'vue'
import Button from 'primevue/button'
import Textarea from 'primevue/textarea'
import StatusTag from '@/components/StatusTag.vue'
import { useConfirm } from 'primevue/useconfirm'
import UserAvatar from '@/components/UserAvatar.vue'
import FieldError from '@/components/FieldError.vue'
import { useAuthStore } from '@/stores/auth'
import { useQuestionsStore } from '@/stores/questions'
import { useNotify } from '@/composables/useNotify'
import { formatDate } from '@/utils/format'
import type { Answer } from '@/types'

const props = defineProps<{ answer: Answer; askerId: number }>()

const auth = useAuthStore()
const store = useQuestionsStore()
const notify = useNotify()
const confirm = useConfirm()

const isMine = () => props.answer.author.id === auth.user?.id
const iAmAsker = () => props.askerId === auth.user?.id

const editing = ref(false)
const text = ref('')
const editError = ref('')
watch(text, () => (editError.value = ''))
const busy = ref(false)

async function run(action: () => Promise<void>, message?: string) {
  busy.value = true
  try {
    await action()
    if (message) notify.success(message)
  } catch (e) {
    notify.error(e)
  } finally {
    busy.value = false
  }
}

function startEdit() {
  text.value = props.answer.body
  editing.value = true
}

async function saveEdit() {
  editError.value = ''
  if (!text.value.trim()) {
    editError.value = 'Answer is required'
    return
  }
  await run(() => store.updateAnswer(props.answer.id, text.value), 'Answer updated')
  editing.value = false
}

function askDelete() {
  confirm.require({
    header: 'Delete answer',
    message: 'Delete your answer? This cannot be undone.',
    rejectProps: { label: 'Cancel', severity: 'secondary' },
    acceptProps: { label: 'Delete', severity: 'danger' },
    accept: () => run(() => store.removeAnswer(props.answer.id), 'Answer deleted'),
  })
}
</script>

<template>
  <div class="border-b border-surface-200 py-4 last:border-b-0">
    <div class="mb-2 flex flex-wrap items-center gap-3">
      <UserAvatar :name="answer.author.name" />
      <RouterLink :to="`/users/${answer.author.id}`" class="font-medium text-primary">{{ answer.author.name }}</RouterLink>
      <span class="text-sm text-surface-500">{{ formatDate(answer.createdAt) }}</span>
      <StatusTag v-if="answer.accepted" status="ACCEPTED" />
    </div>

    <template v-if="editing">
      <Textarea v-model="text" rows="4" :invalid="!!editError" fluid class="mb-2" />
      <FieldError :message="editError" />
      <div class="flex gap-2">
        <Button label="Save" icon="pi pi-save" size="small" :loading="busy" @click="saveEdit" />
        <Button label="Cancel" severity="secondary" size="small" @click="editing = false" />
      </div>
    </template>
    <p v-else class="mt-0 mb-3 whitespace-pre-line">{{ answer.body }}</p>

    <div v-if="!editing" class="flex flex-wrap items-center gap-2">
      <Button
        v-if="!isMine()"
        :label="`${answer.votedByMe ? 'Voted' : 'Upvote'} (${answer.votes})`"
        icon="pi pi-thumbs-up"
        :severity="answer.votedByMe ? undefined : 'secondary'"
        size="small"
        :disabled="busy"
        @click="run(() => store.toggleVote(answer))"
      />
      <span v-else class="text-sm text-surface-500">{{ answer.votes }} {{ answer.votes === 1 ? 'vote' : 'votes' }}</span>

      <Button
        v-if="iAmAsker() && !isMine()"
        :label="answer.accepted ? 'Remove accepted mark' : 'Accept answer'"
        :icon="answer.accepted ? 'pi pi-times' : 'pi pi-check'"
        severity="secondary"
        size="small"
        :disabled="busy"
        @click="run(() => store.toggleAccept(answer))"
      />
      <Button v-if="isMine()" label="Edit" icon="pi pi-pencil" severity="secondary" size="small" text @click="startEdit" />
      <Button v-if="isMine()" label="Delete" icon="pi pi-trash" severity="danger" size="small" text @click="askDelete" />
    </div>
  </div>
</template>
