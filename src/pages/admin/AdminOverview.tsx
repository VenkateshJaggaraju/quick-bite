import { useQuery } from '@tanstack/react-query'
import { api } from '../../api/client'
import type { Page, User } from '../../types'

export default function AdminOverview() {
  const total = useQuery({ queryKey: ['stat-users'], queryFn: async () => (await api.get<Page<User>>('/api/users', { params: { size: 1 } })).data.totalElements })
  const owners = useQuery({ queryKey: ['stat-owners'], queryFn: async () => (await api.get<Page<User>>('/api/users', { params: { size: 1, role: 'RESTAURANT_OWNER' } })).data.totalElements })
  const couriers = useQuery({ queryKey: ['stat-couriers'], queryFn: async () => (await api.get<Page<User>>('/api/users', { params: { size: 1, role: 'DELIVERY_PARTNER' } })).data.totalElements })
  const Stat = ({ label, v }: { label: string; v?: number }) => <div className="card"><p className="text-sm text-stone-500">{label}</p><p className="text-3xl font-bold">{v ?? '–'}</p></div>
  return (
    <div className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-3"><Stat label="Users" v={total.data} /><Stat label="Restaurant owners" v={owners.data} /><Stat label="Delivery partners" v={couriers.data} /></div>
      <p className="text-sm text-stone-500">Order, revenue and restaurant-approval analytics arrive in phase 2 with the restaurant service and an analytics read model.</p>
    </div>
  )
}
