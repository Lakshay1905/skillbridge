import { defineStore } from 'pinia'
import { ref } from 'vue'
import { exchangesApi } from '@/api/exchanges'
import type { GoalPayload, SessionPayload } from '@/api/exchanges'
import type { ExchangeDetail, ExchangeSummary } from '@/types'

export const useExchangesStore = defineStore('exchanges', () => {
  const exchanges = ref<ExchangeSummary[]>([])
  const current = ref<ExchangeDetail | null>(null)

  async function load() {
    exchanges.value = await exchangesApi.list()
  }

  async function loadOne(id: number) {
    current.value = await exchangesApi.get(id)
  }

  async function refresh() {
    if (current.value) await loadOne(current.value.id)
  }

  async function complete() {
    current.value = await exchangesApi.complete(current.value!.id)
  }
  async function addReview(data: { rating: number; feedback: string }) {
    await exchangesApi.addReview(current.value!.id, data)
    await refresh()
  }

  async function addGoal(data: GoalPayload) {
    await exchangesApi.addGoal(current.value!.id, data)
    await refresh()
  }
  async function updateGoal(id: number, data: GoalPayload) {
    await exchangesApi.updateGoal(id, data)
    await refresh()
  }
  async function deleteGoal(id: number) {
    await exchangesApi.deleteGoal(id)
    await refresh()
  }

  async function addSession(data: SessionPayload) {
    await exchangesApi.addSession(current.value!.id, data)
    await refresh()
  }
  async function updateSession(id: number, data: SessionPayload) {
    await exchangesApi.updateSession(id, data)
    await refresh()
  }
  async function setSessionStatus(id: number, status: 'DONE' | 'CANCELLED') {
    await exchangesApi.setSessionStatus(id, status)
    await refresh()
  }

  return {
    exchanges, current, load, loadOne, refresh,
    complete, addReview, addGoal, updateGoal, deleteGoal, addSession, updateSession, setSessionStatus,
  }
})
