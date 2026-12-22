import axios, { isAxiosError } from 'axios'

export const TOKEN_KEY = 'skillbridge_token'

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api',
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

let onUnauthorized: () => void = () => {}
export function setUnauthorizedHandler(handler: () => void) {
  onUnauthorized = handler
}

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const isAuthCall = String(error.config?.url ?? '').startsWith('/auth/')
    if (isAxiosError(error) && error.response?.status === 401 && !isAuthCall) {
      onUnauthorized()
    }
    return Promise.reject(error)
  },
)

export function getErrorMessage(error: unknown): string {
  if (isAxiosError(error)) {
    if (!error.response) return 'Cannot reach the server. Is the backend running?'
    const data = error.response.data as { message?: string; fields?: Record<string, string> }
    if (data?.fields) return Object.values(data.fields).join('. ')
    if (data?.message) return data.message
  } else if (error instanceof Error && error.message) {
    return error.message
  }
  return 'Something went wrong. Please try again.'
}
