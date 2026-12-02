import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api/client'
import { Empty } from '../../components/ui'
import type { Page, Restaurant } from '../../types'

export default function Restaurants() {
  const [q, setQ] = useState('')
  const { data, isLoading, isError } = useQuery({
    queryKey: ['restaurants', q],
    queryFn: async () => (await api.get<Page<Restaurant>>(q ? '/api/restaurants/search' : '/api/restaurants', { params: q ? { q } : { size: 24 } })).data,
  })
  return (
    <div className="space-y-4">
      <input className="input max-w-sm" placeholder="Search restaurants or cuisines" value={q} onChange={(e) => setQ(e.target.value)} />
      {isLoading && <p>Loading…</p>}
      {isError && <Empty>Couldn't load restaurants. Check that the restaurant service is running.</Empty>}
      {data?.content.length === 0 && <Empty>No restaurants match your search.</Empty>}
      <div className="grid gap-4 sm:grid-cols-2">
        {data?.content.map((r) => (
          <Link key={r.id} to={`/restaurants/${r.id}`} className="card block hover:border-brand">
            <div className="flex items-start justify-between">
              <h3 className="font-semibold">{r.name}</h3>
              <span className={`text-xs ${r.open ? 'text-green-700' : 'text-stone-500'}`}>{r.open ? 'Open' : 'Closed'}</span>
            </div>
            <p className="text-sm text-stone-600">{r.cuisine}</p>
            <p className="text-sm text-stone-500">{r.address}</p>
          </Link>
        ))}
      </div>
    </div>
  )
}
