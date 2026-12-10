import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useParams } from 'react-router-dom'
import { api, errorMessage } from '../../api/client'
import { ErrorNote, money } from '../../components/ui'
import type { MenuItem, Restaurant } from '../../types'

export default function RestaurantMenu() {
  const { id } = useParams()
  const queryClient = useQueryClient()

  const restaurant = useQuery({
    queryKey: ['restaurant', id],
    queryFn: async () =>
      (await api.get<Restaurant>(`/api/restaurants/${id}`)).data,
  })

  const menu = useQuery({
    queryKey: ['menu', id],
    queryFn: async () =>
      (await api.get<MenuItem[]>(`/api/restaurants/${id}/menu`)).data,
  })

  const addToCart = useMutation({
    mutationFn: (item: MenuItem) =>
      api.post('/api/cart/items', {
        restaurantId: Number(id),
        menuItemId: item.id,
        name: item.name,
        unitPrice: item.price,
        quantity: 1,
      }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['cart'] }),
  })

  const groupedMenu = Object.entries(
    (menu.data ?? []).reduce<Record<string, MenuItem[]>>((groups, item) => {
      const category = item.category ?? 'Menu'
      groups[category] ??= []
      groups[category].push(item)
      return groups
    }, {}),
  )

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">{restaurant.data?.name}</h1>
        <p className="text-stone-600">{restaurant.data?.cuisine}</p>
      </div>

      <ErrorNote
        msg={addToCart.isError ? errorMessage(addToCart.error) : undefined}
      />

      {groupedMenu.map(([category, items]) => (
        <section key={category}>
          <h2 className="mb-2 text-lg font-semibold">{category}</h2>
          <ul className="divide-y divide-stone-200 rounded-lg border border-stone-200 bg-white">
            {items.map((item) => (
              <li
                key={item.id}
                className="flex items-center justify-between gap-4 p-4"
              >
                <div>
                  <p className="font-medium">{item.name}</p>
                  <p className="text-sm text-stone-500">
                    {item.description}
                  </p>
                  <p className="text-sm">{money(item.price)}</p>
                </div>
                <button
                  className="btn"
                  disabled={
                    !item.available ||
                    addToCart.isPending ||
                    restaurant.data?.open === false
                  }
                  onClick={() => addToCart.mutate(item)}
                >
                  {item.available ? 'Add to cart' : 'Sold out'}
                </button>
              </li>
            ))}
          </ul>
        </section>
      ))}
    </div>
  )
}
