import { http } from './http'
import type { Answer, QuestionDetail, QuestionSummary } from '@/types'

export interface QuestionPayload {
  skillId: number | null
  title: string
  body: string
}

export const questionsApi = {
  list: (skillId?: number | null) =>
    http.get<QuestionSummary[]>('/questions', { params: skillId ? { skillId } : {} }).then((r) => r.data),
  get: (id: number) => http.get<QuestionDetail>(`/questions/${id}`).then((r) => r.data),
  create: (data: QuestionPayload) => http.post<QuestionDetail>('/questions', data).then((r) => r.data),
  update: (id: number, data: QuestionPayload) => http.put<QuestionDetail>(`/questions/${id}`, data).then((r) => r.data),
  remove: (id: number) => http.delete(`/questions/${id}`),

  answer: (questionId: number, body: string) =>
    http.post<Answer>(`/questions/${questionId}/answers`, { body }).then((r) => r.data),
  updateAnswer: (id: number, body: string) => http.put<Answer>(`/answers/${id}`, { body }).then((r) => r.data),
  removeAnswer: (id: number) => http.delete(`/answers/${id}`),
  vote: (id: number) => http.post<Answer>(`/answers/${id}/vote`).then((r) => r.data),
  unvote: (id: number) => http.delete<Answer>(`/answers/${id}/vote`).then((r) => r.data),
  accept: (id: number) => http.put<Answer>(`/answers/${id}/accept`).then((r) => r.data),
  unaccept: (id: number) => http.delete<Answer>(`/answers/${id}/accept`).then((r) => r.data),
}
