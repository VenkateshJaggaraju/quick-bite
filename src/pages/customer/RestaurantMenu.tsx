import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useParams } from 'react-router-dom'
import { api, errorMessage } from '../../api/client'
import { ErrorNote, money } from '../../components/ui'
import type { MenuItem, Restaurant } from '../../types'

export default function RestaurantMenu() {
  const { id } = useParams(); const qc = useQueryClient()
  const restaurant = useQuery({ queryKey: ['restaurant', id], queryFn: async () => (await api.get<Restaurant>(`/api/restaurants/${id}`)).data })
  const menu = useQuery({ queryKey: ['menu', id], queryFn: async () => (await api.get<MenuItem[]>(`/api/restaurants/${id}/menu`)).data })
  const add = useMutation({
    mutationFn: (m: MenuItem) => api.post('/api/cart/items', { restaurantId: Number(id), menuItemId: m.id, name: m.name, unitPrice: m.price, quantity: 1 }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })
  const grouped = Object.entries((menu.data ?? []).reduce<Record<string, MenuItem[]>>((acc, m) => ((acc[m.category ?? 'Menu'] ??= []).push(m), acc), {}))
  return (
    <div className="space-y-6">
      <div><h1 className="text-2xl font-bold">{restaurant.data?.name}</h1><p className="text-stone-600">{restaurant.data?.cuisine}</p></div>
      <ErrorNote msg={add.isError ? errorMessage(add.error) : undefined} />
      {grouped.map(([cat, items]) => (
        <section key={cat}>
          <h2 className="mb-2 text-lg font-semibold">{cat}</h2>
          <ul className="divide-y divide-stone-200 rounded-lg border border-stone-200 bg-white">
            {items.map((m) => (
              <li key={m.id} className="flex items-center justify-between gap-4 p-4">
                <div><p className="font-medium">{m.name}</p><p className="text-sm text-stone-500">{m.description}</p><p className="text-sm">{money(m.price)}</p></div>
                <button className="btn" disabled={!m.available || add.isPending || restaurant.data?.open === false} onClick={() => add.mutate(m)}>{m.available ? 'Add to cart' : 'Sold out'}</button>
              </li>
            ))}
          </ul>
        </section>
      ))}
    </div>
  )
}
