import { FormEvent, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, errorMessage } from '../../api/client'
import { Empty, ErrorNote, StatusBadge, money } from '../../components/ui'
import type { Order, OrderStatus, Page, Restaurant } from '../../types'

const NEXT: Partial<Record<OrderStatus, { to: OrderStatus; label: string }>> = {
  CONFIRMED: { to: 'ACCEPTED', label: 'Accept' }, ACCEPTED: { to: 'PREPARING', label: 'Start preparing' }, PREPARING: { to: 'READY_FOR_PICKUP', label: 'Mark ready' },
}

function RegisterRestaurant() {
  const qc = useQueryClient()
  const [f, setF] = useState({ name: '', cuisine: '', address: '', latitude: '', longitude: '' })
  const create = useMutation({
    mutationFn: () => api.post('/api/restaurants', { name: f.name, cuisine: f.cuisine, address: f.address, latitude: f.latitude ? Number(f.latitude) : null, longitude: f.longitude ? Number(f.longitude) : null }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['my-restaurants'] }),
  })
  const submit = (e: FormEvent) => { e.preventDefault(); create.mutate() }
  return (
    <form onSubmit={submit} className="card max-w-md space-y-3">
      <h2 className="font-semibold">Register your restaurant</h2>
      <input className="input" placeholder="Restaurant name" value={f.name} onChange={(e) => setF({ ...f, name: e.target.value })} required />
      <input className="input" placeholder="Cuisine (e.g. South Indian)" value={f.cuisine} onChange={(e) => setF({ ...f, cuisine: e.target.value })} />
      <input className="input" placeholder="Address" value={f.address} onChange={(e) => setF({ ...f, address: e.target.value })} required />
      <div className="grid grid-cols-2 gap-2">
        <input className="input" placeholder="Latitude" inputMode="decimal" value={f.latitude} onChange={(e) => setF({ ...f, latitude: e.target.value })} />
        <input className="input" placeholder="Longitude" inputMode="decimal" value={f.longitude} onChange={(e) => setF({ ...f, longitude: e.target.value })} />
      </div>
      <ErrorNote msg={create.isError ? errorMessage(create.error) : undefined} />
      <button className="btn" disabled={create.isPending}>Submit for approval</button>
    </form>
  )
}

export default function RestaurantOrders() {
  const qc = useQueryClient()
  const mine = useQuery({ queryKey: ['my-restaurants'], queryFn: async () => (await api.get<Restaurant[]>('/api/restaurants/owner/me')).data })
  const r = mine.data?.[0]
  const orders = useQuery({ queryKey: ['restaurant-orders', r?.id], enabled: !!r, refetchInterval: 5000, queryFn: async () => (await api.get<Page<Order>>(`/api/orders/restaurant/${r!.id}`)).data })
  const update = useMutation({ mutationFn: (v: { id: string; status: OrderStatus; note?: string }) => api.patch(`/api/orders/${v.id}/status`, { status: v.status, note: v.note }), onSuccess: () => qc.invalidateQueries({ queryKey: ['restaurant-orders'] }) })
  const toggle = useMutation({ mutationFn: () => api.patch(`/api/restaurants/${r!.id}/availability`, { open: !r!.open }), onSuccess: () => qc.invalidateQueries({ queryKey: ['my-restaurants'] }) })
  if (mine.isSuccess && !r) return <RegisterRestaurant />
  if (!r) return <p>Loading…</p>
  const live = orders.data?.content.filter((o) => !['DELIVERED', 'CANCELLED', 'PENDING', 'INVENTORY_RESERVED', 'PAYMENT_PENDING'].includes(o.status)) ?? []
  return (
    <div className="space-y-4">
      <div className="card flex items-center justify-between">
        <div><p className="font-semibold">{r.name}</p><p className="text-sm text-stone-500">Approval: {r.approvalStatus.toLowerCase()}</p></div>
        <button className="btn" disabled={r.approvalStatus !== 'APPROVED' || toggle.isPending} onClick={() => toggle.mutate()}>{r.open ? 'Close restaurant' : 'Open for orders'}</button>
      </div>
      <ErrorNote msg={update.isError ? errorMessage(update.error) : toggle.isError ? errorMessage(toggle.error) : undefined} />
      {live.length === 0 && <Empty>No active orders right now.</Empty>}
      {live.map((o) => (
        <div key={o.id} className="card flex items-center justify-between gap-4">
          <div><p className="font-medium">{o.items.map((i) => `${i.quantity}× ${i.name}`).join(', ')}</p><p className="text-sm text-stone-500">{money(o.total)} · {o.deliveryAddress}</p></div>
          <div className="flex items-center gap-2">
            <StatusBadge status={o.status} />
            {NEXT[o.status] && <button className="btn" onClick={() => update.mutate({ id: o.id, status: NEXT[o.status]!.to })}>{NEXT[o.status]!.label}</button>}
            {['CONFIRMED', 'ACCEPTED'].includes(o.status) && <button className="btn-ghost" onClick={() => update.mutate({ id: o.id, status: 'CANCELLED', note: 'Rejected by restaurant' })}>Reject</button>}
          </div>
        </div>
      ))}
    </div>
  )
}
