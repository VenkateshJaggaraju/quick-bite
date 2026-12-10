import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useParams } from 'react-router-dom'
import { api, errorMessage } from '../../api/client'
import { ErrorNote, StatusBadge, money } from '../../components/ui'
import type { Order, Payment, Tracking } from '../../types'

const FLOW = [
  'PENDING',
  'INVENTORY_RESERVED',
  'PAYMENT_PENDING',
  'CONFIRMED',
  'ACCEPTED',
  'PREPARING',
  'READY_FOR_PICKUP',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
]
const TERMINAL = ['DELIVERED', 'CANCELLED']

export default function OrderTracking() {
  const { id } = useParams()
  const queryClient = useQueryClient()

  // Phase 1 polls every 4 seconds until the order is complete.
  // Phase 3 can replace polling with SSE or WebSocket updates.
  const order = useQuery({
    queryKey: ['order', id],
    queryFn: async () => (await api.get<Order>(`/api/orders/${id}`)).data,
    refetchInterval: (query) =>
      query.state.data && TERMINAL.includes(query.state.data.status)
        ? false
        : 4000,
  })

  const tracking = useQuery({
    queryKey: ['tracking', id],
    queryFn: async () =>
      (await api.get<Tracking>(`/api/orders/${id}/tracking`)).data,
    refetchInterval: () =>
      order.data && TERMINAL.includes(order.data.status) ? false : 4000,
  })

  const payment = useQuery({
    queryKey: ['payment', id],
    enabled: order.data?.status === 'PAYMENT_PENDING',
    refetchInterval: 4000,
    queryFn: async () =>
      (await api.get<Payment>(`/api/payments/order/${id}`)).data,
  })

  const refreshOrder = () =>
    queryClient.invalidateQueries({ queryKey: ['order', id] })

  const pay = useMutation({
    mutationFn: (success: boolean) =>
      api.post(`/api/payments/${payment.data!.id}/verify`, { success }),
    onSuccess: refreshOrder,
  })

  const cancel = useMutation({
    mutationFn: () => api.post(`/api/orders/${id}/cancel`, {}),
    onSuccess: refreshOrder,
  })

  const currentOrder = order.data
  if (!currentOrder) return <p>Loading…</p>

  const currentStep = FLOW.indexOf(currentOrder.status)

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-bold">
          Order {currentOrder.id.slice(0, 8)}
        </h1>
        <StatusBadge status={currentOrder.status} />
      </div>

      {currentOrder.status === 'CANCELLED' && (
        <p className="card text-red-800">
          Cancelled: {currentOrder.cancelReason}
        </p>
      )}

      {currentOrder.status !== 'CANCELLED' && (
        <ol className="card space-y-1.5 text-sm">
          {FLOW.map((status, index) => (
            <li
              key={status}
              className={
                index <= currentStep
                  ? 'font-medium text-brand'
                  : 'text-stone-400'
              }
            >
              {index < currentStep ? '✓' : index === currentStep ? '●' : '○'}{' '}
              {status.replaceAll('_', ' ').toLowerCase()}
            </li>
          ))}
        </ol>
      )}

      {currentOrder.status === 'PAYMENT_PENDING' && payment.data && (
        <div className="card space-y-2">
          <p>
            Pay {money(currentOrder.total)} to confirm your order.{' '}
            <span className="text-stone-500">
              (Mock provider: choose the outcome.)
            </span>
          </p>
          <div className="flex gap-2">
            <button className="btn" onClick={() => pay.mutate(true)}>
              Pay now
            </button>
            <button className="btn-ghost" onClick={() => pay.mutate(false)}>
              Simulate failure
            </button>
          </div>
        </div>
      )}

      <div className="card text-sm">
        <p className="mb-1 font-medium">Timeline</p>
        {tracking.data?.timeline.map((event, index) => (
          <p key={index} className="text-stone-600">
            {new Date(event.at).toLocaleTimeString()} —{' '}
            {event.note ?? event.status}
          </p>
        ))}
      </div>

      <ErrorNote
        msg={
          cancel.isError
            ? errorMessage(cancel.error)
            : pay.isError
              ? errorMessage(pay.error)
              : undefined
        }
      />

      {[
        'PENDING',
        'INVENTORY_RESERVED',
        'PAYMENT_PENDING',
        'CONFIRMED',
        'ACCEPTED',
      ].includes(currentOrder.status) && (
        <button className="btn-ghost" onClick={() => cancel.mutate()}>
          Cancel order
        </button>
      )}
    </div>
  )
}
