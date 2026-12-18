import '../styles/ui.css'
import type { ReactNode } from 'react'
import type { OrderStatus } from '../types'

const STATUS_TONE: Partial<Record<OrderStatus, string>> = {
  CANCELLED: 'status-badge--cancelled',
  DELIVERED: 'status-badge--delivered',
  OUT_FOR_DELIVERY: 'status-badge--out-for-delivery',
  PREPARING: 'status-badge--preparing',
  READY_FOR_PICKUP: 'status-badge--preparing',
}

export const StatusBadge = ({ status }: { status: OrderStatus }) => (
  <span
    className={`status-badge ${
      STATUS_TONE[status] ?? 'status-badge--default'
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
  <p className="card ui-utility-1">{children}</p>
)

interface ErrorNoteProps {
  msg?: string
}

export const ErrorNote = ({ msg }: ErrorNoteProps) => {
  if (!msg) return null

  return (
    <p role="alert" className="ui-utility-2">
      {msg}
    </p>
  )
}
