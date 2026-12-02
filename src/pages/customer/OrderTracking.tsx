import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useParams } from 'react-router-dom'
import { api, errorMessage } from '../../api/client'
import { ErrorNote, StatusBadge, money } from '../../components/ui'
import type { Order, Payment, Tracking } from '../../types'

const FLOW = ['PENDING', 'INVENTORY_RESERVED', 'PAYMENT_PENDING', 'CONFIRMED', 'ACCEPTED', 'PREPARING', 'READY_FOR_PICKUP', 'OUT_FOR_DELIVERY', 'DELIVERED']
const TERMINAL = ['DELIVERED', 'CANCELLED']

export default function OrderTracking() {
  const { id } = useParams(); const qc = useQueryClient()
  // Phase 1: poll every 4s until terminal. Phase 3 swaps this for SSE/WebSocket pushes.
  const order = useQuery({ queryKey: ['order', id], queryFn: async () => (await api.get<Order>(`/api/orders/${id}`)).data, refetchInterval: (q) => (q.state.data && TERMINAL.includes(q.state.data.status) ? false : 4000) })
  const track = useQuery({ queryKey: ['tracking', id], queryFn: async () => (await api.get<Tracking>(`/api/orders/${id}/tracking`)).data, refetchInterval: () => (order.data && TERMINAL.includes(order.data.status) ? false : 4000) })
  const payment = useQuery({ queryKey: ['payment', id], enabled: order.data?.status === 'PAYMENT_PENDING', refetchInterval: 4000, queryFn: async () => (await api.get<Payment>(`/api/payments/order/${id}`)).data })
  const pay = useMutation({ mutationFn: (success: boolean) => api.post(`/api/payments/${payment.data!.id}/verify`, { success }), onSuccess: () => qc.invalidateQueries({ queryKey: ['order', id] }) })
  const cancel = useMutation({ mutationFn: () => api.post(`/api/orders/${id}/cancel`, {}), onSuccess: () => qc.invalidateQueries({ queryKey: ['order', id] }) })
  const o = order.data
  if (!o) return <p>Loading…</p>
  const step = FLOW.indexOf(o.status)
  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between"><h1 className="text-xl font-bold">Order {o.id.slice(0, 8)}</h1><StatusBadge status={o.status} /></div>
      {o.status === 'CANCELLED' && <p className="card text-red-800">Cancelled: {o.cancelReason}</p>}
      {o.status !== 'CANCELLED' && (
        <ol className="card space-y-1.5 text-sm">
          {FLOW.map((s, i) => <li key={s} className={i <= step ? 'font-medium text-brand' : 'text-stone-400'}>{i < step ? '✓' : i === step ? '●' : '○'} {s.replaceAll('_', ' ').toLowerCase()}</li>)}
        </ol>
      )}
      {o.status === 'PAYMENT_PENDING' && payment.data && (
        <div className="card space-y-2">
          <p>Pay {money(o.total)} to confirm your order. <span className="text-stone-500">(Mock provider: choose the outcome.)</span></p>
          <div className="flex gap-2"><button className="btn" onClick={() => pay.mutate(true)}>Pay now</button><button className="btn-ghost" onClick={() => pay.mutate(false)}>Simulate failure</button></div>
        </div>
      )}
      <div className="card text-sm"><p className="mb-1 font-medium">Timeline</p>
        {track.data?.timeline.map((t, i) => <p key={i} className="text-stone-600">{new Date(t.at).toLocaleTimeString()} — {t.note ?? t.status}</p>)}
      </div>
      <ErrorNote msg={cancel.isError ? errorMessage(cancel.error) : pay.isError ? errorMessage(pay.error) : undefined} />
      {['PENDING', 'INVENTORY_RESERVED', 'PAYMENT_PENDING', 'CONFIRMED', 'ACCEPTED'].includes(o.status) && <button className="btn-ghost" onClick={() => cancel.mutate()}>Cancel order</button>}
    </div>
  )
}
