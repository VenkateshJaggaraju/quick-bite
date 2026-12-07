import { createContext, useContext, useState } from 'react'
import type { ReactNode } from 'react'
import { api, tokens } from '../api/client'
import type { AuthResponse, Role, User } from '../types'

interface Ctx {
  user: User | null
  login: (email: string, password: string) => Promise<User>
  register: (b: {
    email: string
    password: string
    fullName: string
    phone: string
    role: Role
  }) => Promise<User>
  logout: () => Promise<void>
}

const AuthCtx = createContext<Ctx>(null!)

export const useAuth = () => useContext(AuthCtx)

export const homeFor = (role: Role): string => {
  switch (role) {
    case 'CUSTOMER':
      return '/customer'
    case 'RESTAURANT_OWNER':
      return '/owner'
    case 'DELIVERY_PARTNER':
      return '/delivery'
    case 'ADMIN':
      return '/admin'
    default:
      return '/login'
  }
}

export function AuthProvider({
  children,
}: {
  children: ReactNode
}) {
  const [user, setUser] = useState<User | null>(
    tokens.get()?.user ?? null,
  )

  const accept = (a: AuthResponse) => {
    tokens.set(a)
    setUser(a.user)
    return a.user
  }

  const value: Ctx = {
    user,

    login: async (email, password) =>
      accept(
        (
          await api.post<AuthResponse>(
            '/api/auth/login',
            { email, password },
          )
        ).data,
      ),

    register: async (b) =>
      accept(
        (
          await api.post<AuthResponse>(
            '/api/auth/register',
            b,
          )
        ).data,
      ),

    logout: async () => {
      const t = tokens.get()

      if (t) {
        await api
          .post('/api/auth/logout', {
            refreshToken: t.refreshToken,
          })
          .catch(() => {})
      }

      tokens.set(null)
      setUser(null)
    },
  }

  return (
    <AuthCtx.Provider value={value}>
      {children}
    </AuthCtx.Provider>
  )
}