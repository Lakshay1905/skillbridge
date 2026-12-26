import { http } from './http'
import type { ExchangeDetail, ExchangeSummary, Goal, Review, SessionItem, UpcomingSession } from '@/types'

export interface GoalPayload {
  title: string
  description: string
  targetDate: string | null
  status?: 'PENDING' | 'DONE'
}

export interface SessionPayload {
  topic: string
  description: string
  scheduledAt: string
  durationMinutes: number
  meetingLink: string
  skillId: number | null
}

export const exchangesApi = {
  list: () => http.get<ExchangeSummary[]>('/exchanges').then((r) => r.data),
  get: (id: number) => http.get<ExchangeDetail>(`/exchanges/${id}`).then((r) => r.data),

  complete: (id: number) => http.put<ExchangeDetail>(`/exchanges/${id}/complete`).then((r) => r.data),
  addReview: (exchangeId: number, data: { rating: number; feedback: string }) =>
    http.post<Review>(`/exchanges/${exchangeId}/reviews`, data).then((r) => r.data),

  upcomingSessions: (after: string) =>
    http.get<UpcomingSession[]>('/sessions/upcoming', { params: { after } }).then((r) => r.data),

  addGoal: (exchangeId: number, data: GoalPayload) =>
    http.post<Goal>(`/exchanges/${exchangeId}/goals`, data).then((r) => r.data),
  updateGoal: (id: number, data: GoalPayload) => http.put<Goal>(`/goals/${id}`, data).then((r) => r.data),
  deleteGoal: (id: number) => http.delete(`/goals/${id}`),

  addSession: (exchangeId: number, data: SessionPayload) =>
    http.post<SessionItem>(`/exchanges/${exchangeId}/sessions`, data).then((r) => r.data),
  updateSession: (id: number, data: SessionPayload) =>
    http.put<SessionItem>(`/sessions/${id}`, data).then((r) => r.data),
  setSessionStatus: (id: number, status: 'DONE' | 'CANCELLED') =>
    http.put<SessionItem>(`/sessions/${id}/status`, { status }).then((r) => r.data),
}
