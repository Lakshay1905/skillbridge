import { defineStore } from 'pinia'
import { ref } from 'vue'
import { questionsApi } from '@/api/questions'
import type { QuestionPayload } from '@/api/questions'
import type { Answer, QuestionDetail, QuestionSummary } from '@/types'

export const useQuestionsStore = defineStore('questions', () => {
  const questions = ref<QuestionSummary[]>([])
  const current = ref<QuestionDetail | null>(null)

  async function load(skillId?: number | null) {
    questions.value = await questionsApi.list(skillId)
  }

  async function loadOne(id: number) {
    current.value = await questionsApi.get(id)
  }

  async function refresh() {
    if (current.value) await loadOne(current.value.id)
  }

  async function create(data: QuestionPayload): Promise<number> {
    return (await questionsApi.create(data)).id
  }

  async function update(data: QuestionPayload) {
    current.value = await questionsApi.update(current.value!.id, data)
  }

  async function remove() {
    await questionsApi.remove(current.value!.id)
    current.value = null
  }

  async function addAnswer(body: string) {
    await questionsApi.answer(current.value!.id, body)
    await refresh()
  }

  async function updateAnswer(id: number, body: string) {
    await questionsApi.updateAnswer(id, body)
    await refresh()
  }

  async function removeAnswer(id: number) {
    await questionsApi.removeAnswer(id)
    await refresh()
  }

  async function toggleVote(answer: Answer) {
    if (answer.votedByMe) await questionsApi.unvote(answer.id)
    else await questionsApi.vote(answer.id)
    await refresh()
  }

  async function toggleAccept(answer: Answer) {
    if (answer.accepted) await questionsApi.unaccept(answer.id)
    else await questionsApi.accept(answer.id)
    await refresh()
  }

  return { questions, current, load, loadOne, create, update, remove, addAnswer, updateAnswer, removeAnswer, toggleVote, toggleAccept }
})
