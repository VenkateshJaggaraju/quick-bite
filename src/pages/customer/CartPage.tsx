import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, errorMessage } from '../../api/client'
import { Empty, ErrorNote, money } from '../../components/ui'
import type { Cart, Order } from '../../types'

export default function CartPage() {
  const qc = useQueryClient(); const nav = useNavigate(); const [address, setAddress] = useState('')
  const cart = useQuery({ queryKey: ['cart'], queryFn: async () => (await api.get<Cart>('/api/cart')).data })
  const refresh = () => qc.invalidateQueries({ queryKey: ['cart'] })
  const setQty = useMutation({ mutationFn: (v: { id: number; quantity: number }) => api.put(`/api/cart/items/${v.id}`, { quantity: v.quantity }), onSuccess: refresh })
  const remove = useMutation({ mutationFn: (id: number) => api.delete(`/api/cart/items/${id}`), onSuccess: refresh })
  const place = useMutation({
    mutationFn: async () => (await api.post<Order>('/api/orders', { deliveryAddress: address })).data,
    onSuccess: (o) => { refresh(); nav(`/orders/${o.id}`) },
  })
  if (!cart.data?.items.length) return <Empty>Your cart is empty. Pick a restaurant to start an order.</Empty>
  return (
    <div className="space-y-4">
      <ul className="divide-y divide-stone-200 rounded-lg border border-stone-200 bg-white">
        {cart.data.items.map((i) => (
          <li key={i.menuItemId} className="flex items-center justify-between gap-4 p-4">
            <div><p className="font-medium">{i.name}</p><p className="text-sm text-stone-500">{money(i.unitPrice)} each</p></div>
            <div className="flex items-center gap-2">
              <button className="btn-ghost" aria-label="Decrease" onClick={() => (i.quantity > 1 ? setQty.mutate({ id: i.menuItemId, quantity: i.quantity - 1 }) : remove.mutate(i.menuItemId))}>−</button>
              <span className="w-6 text-center">{i.quantity}</span>
              <button className="btn-ghost" aria-label="Increase" onClick={() => setQty.mutate({ id: i.menuItemId, quantity: i.quantity + 1 })}>+</button>
              <button className="btn-ghost" onClick={() => remove.mutate(i.menuItemId)}>Remove</button>
            </div>
          </li>
        ))}
      </ul>
      <div className="card space-y-3">
        <p className="flex justify-between font-semibold"><span>Subtotal</span><span>{money(cart.data.subtotal)}</span></p>
        <textarea className="input" rows={2} placeholder="Delivery address" value={address} onChange={(e) => setAddress(e.target.value)} />
        <ErrorNote msg={place.isError ? errorMessage(place.error) : undefined} />
        <button className="btn w-full" disabled={!address.trim() || place.isPending} onClick={() => place.mutate()}>Place order</button>
      </div>
    </div>
  )
}
