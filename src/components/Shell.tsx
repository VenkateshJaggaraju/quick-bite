import { useQuery } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { api } from '../api/client'
import { homeFor, useAuth } from '../auth/AuthContext'
import type { Role } from '../types'
import logo from '../assets/quickbite-logo.jpg'

const NAV: Record<Role, { to: string; label: string }[]> = {
  CUSTOMER: [
    { to: '/cart', label: 'Cart' },
    { to: '/orders', label: 'My orders' },
    { to: '/restaurants', label: 'Restaurants' },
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
      <header className="sticky top-0 z-50 border-b border-stone-200 bg-white/95 shadow-sm backdrop-blur">
        <div className="mx-auto flex max-w-7xl items-center gap-8 px-6 py-5">
          <NavLink to={homeFor(user.role)} aria-label="QuickBite home" className="shrink-0">
            <img src={logo} alt="QuickBite" className="h-14 w-auto object-contain" />
          </NavLink>

          <nav className="flex flex-1 flex-wrap items-center gap-x-6 gap-y-3 text-base">
            <NavLink to={homeFor(user.role)} end className={navLinkClass}>
              Home
            </NavLink>
            <NavLink to="/games" className={navLinkClass}>
              Games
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
            <NavLink to="/features" className={navLinkClass}>
              AI service
            </NavLink>
          </nav>

          <NavLink
            to="/notifications"
            className="text-base text-stone-600 hover:text-ink"
            aria-label="Notifications"
          >
            Alerts
            {unread.data ? (
              <span className="ml-1 rounded-full bg-brand px-1.5 text-xs text-white">
                {unread.data}
              </span>
            ) : null}
          </NavLink>

          <span className="text-base text-stone-500">{user.fullName}</span>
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
