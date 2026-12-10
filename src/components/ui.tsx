import type { ReactNode } from 'react'
import type { OrderStatus } from '../types'

const STATUS_TONE: Partial<Record<OrderStatus, string>> = {
  CANCELLED: 'bg-red-100 text-red-800',
  DELIVERED: 'bg-green-100 text-green-800',
  OUT_FOR_DELIVERY: 'bg-blue-100 text-blue-800',
  PREPARING: 'bg-amber-100 text-amber-800',
  READY_FOR_PICKUP: 'bg-amber-100 text-amber-800',
}

export const StatusBadge = ({ status }: { status: OrderStatus }) => (
  <span
    className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${
      STATUS_TONE[status] ?? 'bg-stone-100 text-stone-700'
    }`}
  >
    {status.replaceAll('_', ' ').toLowerCase()}
  </span>
)

export const money = (amount: number) =>
  new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
  }).format(amount)

export const Empty = ({ children }: { children: ReactNode }) => (
  <p className="card text-center text-stone-500">{children}</p>
)

interface ErrorNoteProps {
  msg?: string
}

export const ErrorNote = ({ msg }: ErrorNoteProps) => {
  if (!msg) return null

  return (
    <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">
      {msg}
    </p>
  )
}
