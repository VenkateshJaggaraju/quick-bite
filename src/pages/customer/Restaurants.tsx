import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api/client'
import { Empty } from '../../components/ui'
import type { Page, Restaurant } from '../../types'

export default function Restaurants() {
  const [search, setSearch] = useState('')

  const { data, isLoading, isError } = useQuery({
    queryKey: ['restaurants', search],
    queryFn: async () =>
      (
        await api.get<Page<Restaurant>>(
          search ? '/api/restaurants/search' : '/api/restaurants',
          {
            params: search ? { q: search } : { size: 24 },
          },
        )
      ).data,
  })

  return (
    <div className="space-y-4">
      <input
        className="input max-w-sm"
        placeholder="Search restaurants or cuisines"
        value={search}
        onChange={(event) => setSearch(event.target.value)}
      />

      {isLoading && <p>Loading…</p>}
      {isError && (
        <Empty>
          Couldn&apos;t load restaurants. Check that the restaurant service is
          running.
        </Empty>
      )}
      {data?.content.length === 0 && (
        <Empty>No restaurants match your search.</Empty>
      )}

      <div className="grid gap-4 sm:grid-cols-2">
        {data?.content.map((restaurant) => (
          <Link
            key={restaurant.id}
            to={`/restaurants/${restaurant.id}`}
            className="card block hover:border-brand"
          >
            <div className="flex items-start justify-between">
              <h3 className="font-semibold">{restaurant.name}</h3>
              <span
                className={`text-xs ${
                  restaurant.open ? 'text-green-700' : 'text-stone-500'
                }`}
              >
                {restaurant.open ? 'Open' : 'Closed'}
              </span>
            </div>
            <p className="text-sm text-stone-600">{restaurant.cuisine}</p>
            <p className="text-sm text-stone-500">{restaurant.address}</p>
          </Link>
        ))}
      </div>
    </div>
  )
}
