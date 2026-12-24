import { http } from './http'
import type { ExchangeSummary } from '@/types'

export const exchangesApi = {
  list: () => http.get<ExchangeSummary[]>('/exchanges').then((r) => r.data),
}
