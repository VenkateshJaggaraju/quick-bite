import { useQuery } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import type { Role } from '../types'

const NAV: Record<Role, { to: string; label: string }[]> = {
  CUSTOMER: [
    { to: '/', label: 'Restaurants' },
    { to: '/cart', label: 'Cart' },
    { to: '/orders', label: 'My orders' },
  ],
  RESTAURANT_OWNER: [
    { to: '/restaurant', label: 'Incoming orders' },
    { to: '/restaurant/menu', label: 'Menu' },
  ],
  DELIVERY_PARTNER: [{ to: '/delivery', label: 'Deliveries' }],
  ADMIN: [
    { to: '/admin', label: 'Overview' },
    { to: '/admin/users', label: 'Users' },
    { to: '/admin/restaurants', label: 'Restaurants' },
  ],
}

const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  isActive
    ? 'font-semibold text-brand'
    : 'text-stone-600 hover:text-ink'

export default function Shell({ children }: { children: ReactNode }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const unread = useQuery({
    queryKey: ['unread'],
    enabled: !!user,
    refetchInterval: 15000,
    queryFn: async () =>
      (
        await api.get<{ count: number }>('/api/notifications/unread-count')
      ).data.count,
  })

  if (!user) return null

  return (
    <div className="min-h-screen">
      <header className="border-b border-stone-200 bg-white">
        <div className="mx-auto flex max-w-5xl items-center gap-6 px-4 py-3">
          <span className="text-lg font-bold text-brand">QuickBite</span>

          <nav className="flex flex-1 gap-4 text-sm">
            <NavLink to="/features" className={navLinkClass}>
              Feature Hub
            </NavLink>
            {NAV[user.role].map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end
                className={navLinkClass}
              >
                {item.label}
              </NavLink>
            ))}
          </nav>

          <NavLink
            to="/notifications"
            className="text-sm text-stone-600 hover:text-ink"
            aria-label="Notifications"
          >
            Alerts
            {unread.data ? (
              <span className="ml-1 rounded-full bg-brand px-1.5 text-xs text-white">
                {unread.data}
              </span>
            ) : null}
          </NavLink>

          <span className="text-sm text-stone-500">{user.fullName}</span>
          <button
            className="btn-ghost"
            onClick={async () => {
              await logout()
              navigate('/login')
            }}
          >
            Sign out
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-5xl px-4 py-6">{children}</main>
    </div>
  )
}
