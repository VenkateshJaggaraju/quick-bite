import { FormEvent, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { AxiosError } from 'axios'
import { api, errorMessage } from '../../api/client'
import { Empty, ErrorNote } from '../../components/ui'
import type { Delivery } from '../../types'

interface Partner { id: number; vehicleType: string; available: boolean }
const ACTION: Record<string, { path: string; label: string } | undefined> = {
  ASSIGNED: { path: 'accept', label: 'Accept' }, ACCEPTED: { path: 'pickup', label: 'Picked up' }, PICKED_UP: { path: 'complete', label: 'Delivered' },
}

export default function Deliveries() {
  const qc = useQueryClient(); const [vehicle, setVehicle] = useState('BIKE')
  const me = useQuery({ queryKey: ['partner'], retry: false, queryFn: async () => (await api.get<Partner>('/api/delivery-partners/me')).data })
  const list = useQuery({ queryKey: ['deliveries'], enabled: !!me.data, refetchInterval: 5000, queryFn: async () => (await api.get<Delivery[]>('/api/delivery-partners/me/deliveries')).data })
  const reg = useMutation({ mutationFn: () => api.post('/api/delivery-partners/register', { vehicleType: vehicle }), onSuccess: () => qc.invalidateQueries({ queryKey: ['partner'] }) })
  const online = useMutation({ mutationFn: () => api.patch('/api/delivery-partners/me/availability', { available: !me.data!.available }), onSuccess: () => { qc.invalidateQueries({ queryKey: ['partner'] }); qc.invalidateQueries({ queryKey: ['deliveries'] }) } })
  const act = useMutation({ mutationFn: (v: { id: number; path: string }) => api.patch(`/api/deliveries/${v.id}/${v.path}`), onSuccess: () => qc.invalidateQueries({ queryKey: ['deliveries'] }) })
  const decline = useMutation({ mutationFn: (id: number) => api.patch(`/api/deliveries/${id}/cancel`), onSuccess: () => qc.invalidateQueries({ queryKey: ['deliveries'] }) })

  if ((me.error as AxiosError | null)?.response?.status === 404) {
    const submit = (e: FormEvent) => { e.preventDefault(); reg.mutate() }
    return (
      <form onSubmit={submit} className="card max-w-sm space-y-3">
        <h2 className="font-semibold">Set up your delivery profile</h2>
        <select className="input" value={vehicle} onChange={(e) => setVehicle(e.target.value)} aria-label="Vehicle"><option>BIKE</option><option>SCOOTER</option><option>BICYCLE</option></select>
        <ErrorNote msg={reg.isError ? errorMessage(reg.error) : undefined} />
        <button className="btn">Continue</button>
      </form>
    )
  }
  if (!me.data) return <p>Loading…</p>
  return (
    <div className="space-y-4">
      <div className="card flex items-center justify-between">
        <p className="font-medium">{me.data.available ? 'You are online' : 'You are offline'}</p>
        <button className="btn" onClick={() => online.mutate()}>{me.data.available ? 'Go offline' : 'Go online'}</button>
      </div>
      {!list.data?.length && <Empty>No deliveries yet. Go online and requests will appear here.</Empty>}
      {list.data?.map((d) => (
        <div key={d.id} className="card flex items-center justify-between gap-3">
          <div><p className="font-medium">Order {d.orderId.slice(0, 8)}</p><p className="text-sm text-stone-500">{d.pickupAddress} → {d.dropAddress}</p></div>
          <div className="flex gap-2">
            {ACTION[d.status] ? <button className="btn" onClick={() => act.mutate({ id: d.id, path: ACTION[d.status]!.path })}>{ACTION[d.status]!.label}</button> : <span className="text-sm text-stone-500">{d.status}</span>}
            {['ASSIGNED', 'ACCEPTED'].includes(d.status) && <button className="btn-ghost" onClick={() => decline.mutate(d.id)}>Decline</button>}
          </div>
        </div>
      ))}
    </div>
  )
}
