import { createContext, useContext, useState } from 'react'
import type { ReactNode } from 'react'
import { api, tokens } from '../api/client'
import type { AuthResponse, Role, User } from '../types'

interface AuthContextValue {
  user: User | null
  completeOAuth: (auth: AuthResponse) => User
  login: (email: string, password: string) => Promise<User>
  register: (input: {
    email: string
    password: string
    fullName: string
    phone: string
    role: Role
  }) => Promise<User>
  logout: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue>(null!)

export const useAuth = () => useContext(AuthContext)

export const homeFor = (role: Role): string => {
  switch (role) {
    case 'CUSTOMER':
      return '/'
    case 'RESTAURANT_OWNER':
      return '/restaurant'
    case 'DELIVERY_PARTNER':
      return '/delivery'
    case 'ADMIN':
      return '/admin'
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(tokens.get()?.user ?? null)

  const acceptAuth = (auth: AuthResponse) => {
    tokens.set(auth)
    setUser(auth.user)
    return auth.user
  }

  const value: AuthContextValue = {
    user,
    completeOAuth: acceptAuth,

    login: async (email, password) => {
      const response = await api.post<AuthResponse>('/api/auth/login', {
        email,
        password,
      })
      return acceptAuth(response.data)
    },

    register: async (input) => {
      const response = await api.post<AuthResponse>(
        '/api/auth/register',
        input,
      )
      return acceptAuth(response.data)
    },

    logout: async () => {
      const auth = tokens.get()

      if (auth) {
        await api
          .post('/api/auth/logout', { refreshToken: auth.refreshToken })
          .catch(() => {})
      }

      tokens.set(null)
      setUser(null)
    },
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
