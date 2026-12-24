import { http } from './http'
import type { ExchangeRequest } from '@/types'

export const requestsApi = {
  send: (data: { receiverId: number; offeredSkillId: number; wantedSkillId: number; message: string }) =>
    http.post<ExchangeRequest>('/requests', data).then((r) => r.data),

  inbox: () => http.get<ExchangeRequest[]>('/requests/inbox').then((r) => r.data),
  outbox: () => http.get<ExchangeRequest[]>('/requests/outbox').then((r) => r.data),

  accept: (id: number) => http.put<ExchangeRequest>(`/requests/${id}/accept`).then((r) => r.data),
  withdraw: (id: number) => http.delete(`/requests/${id}`),
  reject: (id: number) => http.put<ExchangeRequest>(`/requests/${id}/reject`).then((r) => r.data),
}
