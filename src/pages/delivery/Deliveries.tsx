import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { FormEvent } from 'react'
import { useState } from 'react'
import { AxiosError } from 'axios'
import { api, errorMessage } from '../../api/client'
import { Empty, ErrorNote } from '../../components/ui'
import type { Delivery } from '../../types'

interface Partner {
  id: number
  vehicleType: string
  available: boolean
}

const ACTION: Record<string, { path: string; label: string } | undefined> = {
  ASSIGNED: { path: 'accept', label: 'Accept' },
  ACCEPTED: { path: 'pickup', label: 'Picked up' },
  PICKED_UP: { path: 'complete', label: 'Delivered' },
}

export default function Deliveries() {
  const queryClient = useQueryClient()
  const [vehicle, setVehicle] = useState('BIKE')

  const partner = useQuery({
    queryKey: ['partner'],
    retry: false,
    queryFn: async () =>
      (await api.get<Partner>('/api/delivery-partners/me')).data,
  })

  const deliveries = useQuery({
    queryKey: ['deliveries'],
    enabled: !!partner.data,
    refetchInterval: 5000,
    queryFn: async () =>
      (await api.get<Delivery[]>('/api/delivery-partners/me/deliveries')).data,
  })

  const refreshPartner = () =>
    queryClient.invalidateQueries({ queryKey: ['partner'] })

  const registerPartner = useMutation({
    mutationFn: () =>
      api.post('/api/delivery-partners/register', { vehicleType: vehicle }),
    onSuccess: refreshPartner,
  })

  const toggleAvailability = useMutation({
    mutationFn: () =>
      api.patch('/api/delivery-partners/me/availability', {
        available: !partner.data!.available,
      }),
    onSuccess: () => {
      refreshPartner()
      queryClient.invalidateQueries({ queryKey: ['deliveries'] })
    },
  })

  const updateDelivery = useMutation({
    mutationFn: (action: { id: number; path: string }) =>
      api.patch(`/api/deliveries/${action.id}/${action.path}`),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ['deliveries'] }),
  })

  const declineDelivery = useMutation({
    mutationFn: (id: number) => api.patch(`/api/deliveries/${id}/cancel`),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ['deliveries'] }),
  })

  if ((partner.error as AxiosError | null)?.response?.status === 404) {
    const submit = (event: FormEvent) => {
      event.preventDefault()
      registerPartner.mutate()
    }

    return (
      <form onSubmit={submit} className="card max-w-sm space-y-3">
        <h2 className="font-semibold">Set up your delivery profile</h2>
        <select
          className="input"
          value={vehicle}
          onChange={(event) => setVehicle(event.target.value)}
          aria-label="Vehicle"
        >
          <option>BIKE</option>
          <option>SCOOTER</option>
          <option>BICYCLE</option>
        </select>
        <ErrorNote
          msg={
            registerPartner.isError
              ? errorMessage(registerPartner.error)
              : undefined
          }
        />
        <button className="btn">Continue</button>
      </form>
    )
  }

  if (!partner.data) return <p>Loading…</p>

  return (
    <div className="space-y-4">
      <div className="card flex items-center justify-between">
        <p className="font-medium">
          {partner.data.available ? 'You are online' : 'You are offline'}
        </p>
        <button className="btn" onClick={() => toggleAvailability.mutate()}>
          {partner.data.available ? 'Go offline' : 'Go online'}
        </button>
      </div>

      {!deliveries.data?.length && (
        <Empty>No deliveries yet. Go online and requests will appear here.</Empty>
      )}

      {deliveries.data?.map((delivery) => {
        const action = ACTION[delivery.status]

        return (
          <div
            key={delivery.id}
            className="card flex items-center justify-between gap-3"
          >
            <div>
              <p className="font-medium">
                Order {delivery.orderId.slice(0, 8)}
              </p>
              <p className="text-sm text-stone-500">
                {delivery.pickupAddress} → {delivery.dropAddress}
              </p>
            </div>

            <div className="flex gap-2">
              {action ? (
                <button
                  className="btn"
                  onClick={() =>
                    updateDelivery.mutate({
                      id: delivery.id,
                      path: action.path,
                    })
                  }
                >
                  {action.label}
                </button>
              ) : (
                <span className="text-sm text-stone-500">
                  {delivery.status}
                </span>
              )}

              {['ASSIGNED', 'ACCEPTED'].includes(delivery.status) && (
                <button
                  className="btn-ghost"
                  onClick={() => declineDelivery.mutate(delivery.id)}
                >
                  Decline
                </button>
              )}
            </div>
          </div>
        )
      })}
    </div>
  )
}
