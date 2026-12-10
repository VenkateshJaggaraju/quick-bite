import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, errorMessage } from '../../api/client'
import { Empty, ErrorNote, money } from '../../components/ui'
import type { Cart, Order } from '../../types'

export default function CartPage() {
  const queryClient = useQueryClient()
  const navigate = useNavigate()
  const [address, setAddress] = useState('')

  const cart = useQuery({
    queryKey: ['cart'],
    queryFn: async () => (await api.get<Cart>('/api/cart')).data,
  })

  const refreshCart = () =>
    queryClient.invalidateQueries({ queryKey: ['cart'] })

  const updateQuantity = useMutation({
    mutationFn: (item: { id: number; quantity: number }) =>
      api.put(`/api/cart/items/${item.id}`, { quantity: item.quantity }),
    onSuccess: refreshCart,
  })

  const removeItem = useMutation({
    mutationFn: (id: number) => api.delete(`/api/cart/items/${id}`),
    onSuccess: refreshCart,
  })

  const placeOrder = useMutation({
    mutationFn: async () =>
      (
        await api.post<Order>('/api/orders', {
          deliveryAddress: address,
        })
      ).data,
    onSuccess: (order) => {
      refreshCart()
      navigate(`/orders/${order.id}`)
    },
  })

  if (!cart.data?.items.length) {
    return <Empty>Your cart is empty. Pick a restaurant to start an order.</Empty>
  }

  return (
    <div className="space-y-4">
      <ul className="divide-y divide-stone-200 rounded-lg border border-stone-200 bg-white">
        {cart.data.items.map((item) => (
          <li
            key={item.menuItemId}
            className="flex items-center justify-between gap-4 p-4"
          >
            <div>
              <p className="font-medium">{item.name}</p>
              <p className="text-sm text-stone-500">
                {money(item.unitPrice)} each
              </p>
            </div>

            <div className="flex items-center gap-2">
              <button
                className="btn-ghost"
                aria-label="Decrease"
                onClick={() =>
                  item.quantity > 1
                    ? updateQuantity.mutate({
                        id: item.menuItemId,
                        quantity: item.quantity - 1,
                      })
                    : removeItem.mutate(item.menuItemId)
                }
              >
                −
              </button>
              <span className="w-6 text-center">{item.quantity}</span>
              <button
                className="btn-ghost"
                aria-label="Increase"
                onClick={() =>
                  updateQuantity.mutate({
                    id: item.menuItemId,
                    quantity: item.quantity + 1,
                  })
                }
              >
                +
              </button>
              <button
                className="btn-ghost"
                onClick={() => removeItem.mutate(item.menuItemId)}
              >
                Remove
              </button>
            </div>
          </li>
        ))}
      </ul>

      <div className="card space-y-3">
        <p className="flex justify-between font-semibold">
          <span>Subtotal</span>
          <span>{money(cart.data.subtotal)}</span>
        </p>
        <textarea
          className="input"
          rows={2}
          placeholder="Delivery address"
          value={address}
          onChange={(event) => setAddress(event.target.value)}
        />
        <ErrorNote
          msg={placeOrder.isError ? errorMessage(placeOrder.error) : undefined}
        />
        <button
          className="btn w-full"
          disabled={!address.trim() || placeOrder.isPending}
          onClick={() => placeOrder.mutate()}
        >
          Place order
        </button>
      </div>
    </div>
  )
}
