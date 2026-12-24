import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { requestsApi } from '@/api/requests'
import type { ExchangeRequest } from '@/types'

export const useRequestsStore = defineStore('requests', () => {
  const inbox = ref<ExchangeRequest[]>([])
  const outbox = ref<ExchangeRequest[]>([])

  async function load() {
    const [i, o] = await Promise.all([requestsApi.inbox(), requestsApi.outbox()])
    inbox.value = i
    outbox.value = o
  }

  async function loadInbox() {
    inbox.value = await requestsApi.inbox()
  }

  async function send(receiverId: number, offeredSkillId: number, wantedSkillId: number, message: string) {
    await requestsApi.send({ receiverId, offeredSkillId, wantedSkillId, message })
  }

  async function accept(id: number) {
    await requestsApi.accept(id)
    await load()
  }

  async function reject(id: number) {
    await requestsApi.reject(id)
    await load()
  }

  async function withdraw(id: number) {
    await requestsApi.withdraw(id)
    await load()
  }

  const pendingCount = computed(() => inbox.value.filter((r) => r.status === 'PENDING').length)

  return { inbox, outbox, pendingCount, load, loadInbox, send, accept, reject, withdraw }
})
