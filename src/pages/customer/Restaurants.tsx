import { useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { api, errorMessage } from '../../api/client'
import { ErrorNote } from '../../components/ui'
import { useAuth } from '../../auth/AuthContext'
import type { Restaurant } from '../../types'

export default function Restaurants() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [search, setSearch] = useState('')
  const [showOwnerPrompt, setShowOwnerPrompt] = useState(false)
  const restaurants = useQuery({
    queryKey: ['restaurants'],
    queryFn: async () => (await api.get<Restaurant[]>('/api/restaurants')).data,
  })
  const filtered = useMemo(() => {
    const term = search.trim().toLocaleLowerCase()
    return (restaurants.data ?? []).filter((restaurant) =>
      `${restaurant.name} ${restaurant.cuisine ?? ''} ${restaurant.address ?? ''}`
        .toLocaleLowerCase()
        .includes(term),
    )
  }, [restaurants.data, search])

  const continueAsOwner = async () => {
    if (user) await logout()
    setShowOwnerPrompt(false)
    navigate('/login?role=RESTAURANT_OWNER')
  }

  const createOwnerAccount = async () => {
    if (user) await logout()
    setShowOwnerPrompt(false)
    navigate('/register?role=RESTAURANT_OWNER')
  }

  return (
    <section className="space-y-5">
      <header className="space-y-6">
        <div className="flex items-center justify-between gap-4">
          <div>
          <p className="text-sm font-semibold uppercase tracking-wider text-orange-500">Discover</p>
          <h1 className="mt-1 text-2xl font-bold text-white">Restaurants</h1>
          </div>
          <button
            type="button"
            onClick={() => {
              setShowOwnerPrompt(true)
            }}
            className="shrink-0 rounded-lg bg-orange-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-orange-700"
          >
            Add restaurant
          </button>
        </div>
        <label className="relative block w-full max-w-xl">
          <span className="sr-only">Search for restaurant</span>
          <input
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Search for restaurant"
            className="h-20 w-full rounded-2xl border-[3px] border-black bg-white px-6 pr-16 text-lg text-black placeholder:text-stone-500 focus:outline-none focus:ring-2 focus:ring-orange-500"
          />
          <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" className="pointer-events-none absolute right-6 top-1/2 h-7 w-7 -translate-y-1/2 text-black">
            <circle cx="10.8" cy="10.8" r="6.8" stroke="currentColor" strokeWidth="2.5" />
            <path d="m16 16 5 5" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" />
          </svg>
        </label>
      </header>

      <ErrorNote msg={restaurants.isError ? errorMessage(restaurants.error) : undefined} />
      {restaurants.isLoading ? <p className="text-stone-300">Loading restaurants…</p> : null}
      {!restaurants.isLoading && !restaurants.isError && filtered.length === 0 ? (
        <p className="text-stone-300">No restaurants found.</p>
      ) : null}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {filtered.map((restaurant) => (
          <Link
            key={restaurant.id}
            to={`/restaurants/${restaurant.id}`}
            className="overflow-hidden rounded-xl border border-stone-700 bg-[#111] transition hover:border-orange-500"
          >
            {restaurant.imageUrl ? (
              <img src={restaurant.imageUrl} alt="" className="h-40 w-full object-cover" />
            ) : null}
            <div className="p-4">
              <h2 className="font-semibold text-white">{restaurant.name}</h2>
              {restaurant.cuisine ? <p className="mt-1 text-sm text-stone-400">{restaurant.cuisine}</p> : null}
              {restaurant.address ? <p className="mt-1 text-sm text-stone-400">{restaurant.address}</p> : null}
              <p className="mt-2 text-sm text-orange-400">{restaurant.open ? 'Open' : 'Closed'}</p>
            </div>
          </Link>
        ))}
      </div>

      {showOwnerPrompt ? (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 px-4"
          role="presentation"
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) setShowOwnerPrompt(false)
          }}
        >
          <section
            aria-labelledby="owner-prompt-title"
            aria-modal="true"
            className="w-full max-w-md space-y-4 rounded-xl border border-stone-700 bg-[#111] p-6 text-white shadow-2xl"
            role="dialog"
          >
            <div>
              <h2 id="owner-prompt-title" className="text-xl font-bold">
                Are you a restaurant owner?
              </h2>
              <p className="mt-2 text-sm text-stone-300">
                Restaurant owners can register a restaurant and manage incoming orders.
              </p>
            </div>
            <div className="flex flex-wrap justify-end gap-3">
              <button
                type="button"
                onClick={createOwnerAccount}
                className="rounded-lg border border-stone-600 px-4 py-2 text-sm font-semibold hover:bg-stone-800"
              >
                No, create an owner account
              </button>
              <button
                type="button"
                onClick={continueAsOwner}
                className="rounded-lg bg-orange-600 px-4 py-2 text-sm font-semibold hover:bg-orange-700"
              >
                Yes, continue
              </button>
            </div>
            <button
              type="button"
              onClick={() => setShowOwnerPrompt(false)}
              className="text-sm text-stone-400 underline hover:text-white"
            >
              Cancel
            </button>
          </section>
        </div>
      ) : null}
    </section>
  )
}
