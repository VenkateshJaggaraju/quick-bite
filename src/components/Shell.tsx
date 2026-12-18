import { useQuery } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { api } from '../api/client'
import { homeFor, useAuth } from '../auth/AuthContext'
import logo from '../assets/quick-chaat.jpg'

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

  return (
    <div className="min-h-screen bg-[#20201f] text-stone-100">
      <header className="sticky top-0 z-50 border-b border-stone-700 bg-[#111111]">
        <div className="mx-auto flex w-full flex-wrap items-center gap-x-10 gap-y-3 px-8 py-4 xl:px-14">
          <NavLink to={user ? homeFor(user.role) : '/'} aria-label="QuickChaat home" className="shrink-0">
            <img src={logo} alt="QuickChaat" className="h-14 w-auto object-contain" />
          </NavLink>

          <nav className="flex flex-1 flex-wrap items-center gap-x-6 gap-y-3 text-base">
            <NavLink to={user ? homeFor(user.role) : '/'} end className={({ isActive }) => isActive ? 'font-semibold text-orange-500' : 'text-stone-300 hover:text-white'}>
              Home
            </NavLink>
            <NavLink
              to="/cart"
              end
              onClick={(event) => {
                if (user && user.role !== 'CUSTOMER') event.preventDefault()
              }}
              aria-disabled={!!user && user.role !== 'CUSTOMER'}
              title={user && user.role !== 'CUSTOMER' ? 'Cart is available to customers only' : undefined}
              className={({ isActive }) => {
                const restricted = !!user && user.role !== 'CUSTOMER'
                return `${isActive ? 'font-semibold text-orange-500' : 'text-stone-300'} ${restricted ? 'cursor-not-allowed opacity-50' : 'hover:text-white'}`
              }}
            >
              Cart
            </NavLink>
            <NavLink to="/orders" end className={navLinkClass}>My orders</NavLink>
            <NavLink to="/restaurants" end className={navLinkClass}>Restaurants</NavLink>
            <NavLink to="/games" className={navLinkClass}>Games</NavLink>
            <NavLink to="/features" className={navLinkClass}>AI service</NavLink>
          </nav>

          {user ? <><NavLink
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
          </> : <div className="flex items-center gap-3">
            <Link to="/login" className="rounded-md border border-stone-700 px-3 py-2 text-sm text-white hover:bg-stone-800">Login</Link>
            <Link to="/register" className="rounded-md bg-orange-600 px-3 py-2 text-sm font-semibold text-white hover:bg-orange-700">Sign up</Link>
          </div>}
        </div>
      </header>

      <main className="mx-auto w-full px-8 py-8 xl:px-14">{children}</main>
    </div>
  )
}
