import { http } from './http'
import type { MessageResponse, PublicProfile, Review, User } from '@/types'

export const usersApi = {
  updateMe: (data: { name: string; bio: string; city: string }) =>
    http.put<User>('/users/me', data).then((r) => r.data),

  changePassword: (currentPassword: string, newPassword: string) =>
    http.put<MessageResponse>('/users/me/password', { currentPassword, newPassword }).then((r) => r.data),

  reviews: (id: number) => http.get<Review[]>(`/users/${id}/reviews`).then((r) => r.data),

  getPublic: (id: number) => http.get<PublicProfile>(`/users/${id}`).then((r) => r.data),
}
