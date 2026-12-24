import { defineStore } from 'pinia'
import { ref } from 'vue'
import { exchangesApi } from '@/api/exchanges'
import type { ExchangeSummary } from '@/types'

export const useExchangesStore = defineStore('exchanges', () => {
  const exchanges = ref<ExchangeSummary[]>([])

  async function load() {
    exchanges.value = await exchangesApi.list()
  }

  return { exchanges, load }
})
