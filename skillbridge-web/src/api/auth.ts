import { http } from './http'
import type { AuthResponse, MessageResponse, User } from '@/types'

export const authApi = {
  register: (data: { name: string; email: string; password: string }) =>
    http.post<AuthResponse>('/auth/register', data).then((r) => r.data),

  login: (data: { email: string; password: string }) =>
    http.post<AuthResponse>('/auth/login', data).then((r) => r.data),

  forgotPassword: (email: string) =>
    http.post<MessageResponse>('/auth/forgot-password', { email }).then((r) => r.data),

  resetPassword: (token: string, newPassword: string) =>
    http.post<MessageResponse>('/auth/reset-password', { token, newPassword }).then((r) => r.data),

  me: () => http.get<User>('/users/me').then((r) => r.data),
}
