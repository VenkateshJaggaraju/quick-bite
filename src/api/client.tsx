import axios, { AxiosError } from 'axios'
import type { InternalAxiosRequestConfig } from 'axios'
import type { AuthResponse } from '../types'

export const api = axios.create({ baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080' })

const KEY = 'qb.auth'
export const tokens = {
  get: (): AuthResponse | null => { try { return JSON.parse(localStorage.getItem(KEY) ?? 'null') } catch { return null } },
  set: (a: AuthResponse | null) => (a ? localStorage.setItem(KEY, JSON.stringify(a)) : localStorage.removeItem(KEY)),
}

api.interceptors.request.use((cfg) => {
  const t = tokens.get()?.accessToken
  if (t) cfg.headers.Authorization = `Bearer ${t}`
  return cfg
})

// One in-flight refresh shared by all 401's.
let refreshing: Promise<AuthResponse> | null = null
api.interceptors.response.use(undefined, async (err: AxiosError) => {
  const original = err.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined
  const current = tokens.get()
  if (err.response?.status === 401 && original && !original._retry && current && !original.url?.includes('/api/auth/')) {
    original._retry = true
    try {
      refreshing ??= axios.post<AuthResponse>(`${api.defaults.baseURL}/api/auth/refresh-token`, { refreshToken: current.refreshToken })
        .then((r) => r.data).finally(() => { refreshing = null })
      const next = await refreshing
      tokens.set(next)
      return api(original)
    } catch {
      tokens.set(null)
      window.location.href = '/login'
    }
  }
  return Promise.reject(err)
})

export const errorMessage = (err: unknown): string => {
  if (err instanceof Error) {
    return err.message
  }

  return 'Something went wrong. Please try again.'
};