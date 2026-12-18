import '../../styles/RestaurantOrders.css'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { FormEvent } from 'react'
import { useState } from 'react'
import { api, errorMessage } from '../../api/client'
import { Empty, ErrorNote, StatusBadge, money } from '../../components/ui'
import type { Order, OrderStatus, Page, Restaurant } from '../../types'

const NEXT: Partial<Record<OrderStatus, { to: OrderStatus; label: string }>> = {
  CONFIRMED: { to: 'ACCEPTED', label: 'Accept' },
  ACCEPTED: { to: 'PREPARING', label: 'Start preparing' },
  PREPARING: { to: 'READY_FOR_PICKUP', label: 'Mark ready' },
}

function RegisterRestaurant() {
  const queryClient = useQueryClient()
  const [form, setForm] = useState({
    name: '',
    cuisine: '',
    address: '',
    latitude: '',
    longitude: '',
  })

  const createRestaurant = useMutation({
    mutationFn: () =>
      api.post('/api/restaurants', {
        name: form.name,
        cuisine: form.cuisine,
        address: form.address,
        latitude: form.latitude ? Number(form.latitude) : null,
        longitude: form.longitude ? Number(form.longitude) : null,
      }),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ['my-restaurants'] }),
  })

  const submit = (event: FormEvent) => {
    event.preventDefault()
    createRestaurant.mutate()
  }

  return (
    <form onSubmit={submit} className="card restaurantorders-utility-1">
      <h2 className="restaurantorders-utility-2">Register your restaurant</h2>
      <input
        className="input"
        placeholder="Restaurant name"
        value={form.name}
        onChange={(event) => setForm({ ...form, name: event.target.value })}
        required
      />
      <input
        className="input"
        placeholder="Cuisine (e.g. South Indian)"
        value={form.cuisine}
        onChange={(event) => setForm({ ...form, cuisine: event.target.value })}
      />
      <input
        className="input"
        placeholder="Address"
        value={form.address}
        onChange={(event) => setForm({ ...form, address: event.target.value })}
        required
      />
      <div className="restaurantorders-utility-3">
        <input
          className="input"
          placeholder="Latitude"
          inputMode="decimal"
          value={form.latitude}
          onChange={(event) => setForm({ ...form, latitude: event.target.value })}
        />
        <input
          className="input"
          placeholder="Longitude"
          inputMode="decimal"
          value={form.longitude}
          onChange={(event) =>
            setForm({ ...form, longitude: event.target.value })
          }
        />
      </div>
      <ErrorNote
        msg={
          createRestaurant.isError
            ? errorMessage(createRestaurant.error)
            : undefined
        }
      />
      <button className="btn" disabled={createRestaurant.isPending}>
        Submit for approval
      </button>
    </form>
  )
}

export default function RestaurantOrders() {
  const queryClient = useQueryClient()

  const restaurants = useQuery({
    queryKey: ['my-restaurants'],
    queryFn: async () =>
      (await api.get<Restaurant[]>('/api/restaurants/owner/me')).data,
  })

  const restaurant = restaurants.data?.[0]

  const orders = useQuery({
    queryKey: ['restaurant-orders', restaurant?.id],
    enabled: !!restaurant,
    refetchInterval: 5000,
    queryFn: async () =>
      (
        await api.post<Page<Order>>(
          `/api/orders/restaurant/${restaurant!.id}/search`,
          {},
        )
      ).data,
  })

  const updateOrder = useMutation({
    mutationFn: (update: { id: string; status: OrderStatus; note?: string }) =>
      api.patch(`/api/orders/${update.id}/status`, {
        status: update.status,
        note: update.note,
      }),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ['restaurant-orders'] }),
  })

  const toggleAvailability = useMutation({
    mutationFn: () =>
      api.patch(`/api/restaurants/${restaurant!.id}/availability`, {
        open: !restaurant!.open,
      }),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ['my-restaurants'] }),
  })

  if (restaurants.isSuccess && !restaurant) return <RegisterRestaurant />
  if (!restaurant) return <p>Loading…</p>

  const liveOrders =
    orders.data?.content.filter(
      (order) =>
        ![
          'DELIVERED',
          'CANCELLED',
          'PENDING',
          'INVENTORY_RESERVED',
          'PAYMENT_PENDING',
        ].includes(order.status),
    ) ?? []

  return (
    <div className="restaurantorders-utility-4">
      <div className="card restaurantorders-utility-5">
        <div>
          <p className="restaurantorders-utility-2">{restaurant.name}</p>
          <p className="restaurantorders-utility-6">
            Approval: {restaurant.approvalStatus.toLowerCase()}
          </p>
        </div>
        <button
          className="btn"
          disabled={
            restaurant.approvalStatus !== 'APPROVED' ||
            toggleAvailability.isPending
          }
          onClick={() => toggleAvailability.mutate()}
        >
          {restaurant.open ? 'Close restaurant' : 'Open for orders'}
        </button>
      </div>

      <ErrorNote
        msg={
          updateOrder.isError
            ? errorMessage(updateOrder.error)
            : toggleAvailability.isError
              ? errorMessage(toggleAvailability.error)
              : undefined
        }
      />

      {liveOrders.length === 0 && <Empty>No active orders right now.</Empty>}

      {liveOrders.map((order) => {
        const next = NEXT[order.status]

        return (
          <div
            key={order.id}
            className="card restaurantorders-utility-7"
          >
            <div>
              <p className="restaurantorders-utility-8">
                {order.items
                  .map((item) => `${item.quantity}× ${item.name}`)
                  .join(', ')}
              </p>
              <p className="restaurantorders-utility-6">
                {money(order.total)} · {order.deliveryAddress}
              </p>
            </div>

            <div className="restaurantorders-utility-9">
              <StatusBadge status={order.status} />
              {next && (
                <button
                  className="btn"
                  onClick={() =>
                    updateOrder.mutate({ id: order.id, status: next.to })
                  }
                >
                  {next.label}
                </button>
              )}
              {['CONFIRMED', 'ACCEPTED'].includes(order.status) && (
                <button
                  className="btn-ghost"
                  onClick={() =>
                    updateOrder.mutate({
                      id: order.id,
                      status: 'CANCELLED',
                      note: 'Rejected by restaurant',
                    })
                  }
                >
                  Reject
                </button>
              )}
            </div>
          </div>
        )
      })}
    </div>
  )
}
