import { defineStore } from 'pinia'
import { ref } from 'vue'
import { matchesApi } from '@/api/matches'
import type { Match } from '@/types'

export const useMatchesStore = defineStore('matches', () => {
  const matches = ref<Match[]>([])
  const loading = ref(false)

  async function load() {
    loading.value = true
    try {
      matches.value = await matchesApi.list()
    } finally {
      loading.value = false
    }
  }

  return { matches, loading, load }
})
