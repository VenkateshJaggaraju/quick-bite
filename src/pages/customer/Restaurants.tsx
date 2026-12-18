import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { api, errorMessage } from '../../api/client'
import { ErrorNote } from '../../components/ui'
import { useAuth } from '../../auth/AuthContext'
import type { Restaurant } from '../../types'

export default function Restaurants() {
  const { user } = useAuth()
  const [search, setSearch] = useState('')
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

  return (
    <section className="space-y-5">
      <header className="space-y-6">
        <div className="flex items-center justify-between gap-4">
          <div>
          <p className="text-sm font-semibold uppercase tracking-wider text-orange-500">Discover</p>
          <h1 className="mt-1 text-2xl font-bold text-white">Restaurants</h1>
          </div>
          <Link
            to={user ? '/restaurant' : '/login'}
            className="shrink-0 rounded-lg bg-orange-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-orange-700"
          >
            Add restaurant
          </Link>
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
    </section>
  )
}
