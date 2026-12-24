import { http } from './http'
import type { Match } from '@/types'

export const matchesApi = {
  list: () => http.get<Match[]>('/matches').then((r) => r.data),
}
