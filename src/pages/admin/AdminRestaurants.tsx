import '../../styles/AdminRestaurants.css'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { api } from '../../api/client'
import { Empty } from '../../components/ui'
import type { Page, Restaurant } from '../../types'

export default function AdminRestaurants() {
  const queryClient = useQueryClient()
  const [approval, setApproval] = useState('PENDING')

  const restaurants = useQuery({
    queryKey: ['admin-restaurants', approval],
    queryFn: async () =>
      (
        await api.post<Page<Restaurant>>('/api/restaurants/filter', {
          approval,
        }, {
          params: { size: 50 },
        })
      ).data,
  })

  const reviewRestaurant = useMutation({
    mutationFn: (review: { id: number; approved: boolean }) =>
      api.patch(`/api/restaurants/${review.id}/approval`, {
        approved: review.approved,
        reason: review.approved
          ? null
          : 'Did not meet onboarding requirements',
      }),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ['admin-restaurants'] }),
  })

  return (
    <div className="adminrestaurants-utility-1">
      <select
        className="input adminrestaurants-utility-2"
        value={approval}
        onChange={(event) => setApproval(event.target.value)}
        aria-label="Approval status"
      >
        <option>PENDING</option>
        <option>APPROVED</option>
        <option>REJECTED</option>
      </select>

      {restaurants.data?.content.length === 0 && (
        <Empty>No {approval.toLowerCase()} restaurants.</Empty>
      )}

      {restaurants.data?.content.map((restaurant) => (
        <div
          key={restaurant.id}
          className="card adminrestaurants-utility-3"
        >
          <div>
            <p className="adminrestaurants-utility-4">{restaurant.name}</p>
            <p className="adminrestaurants-utility-5">
              {restaurant.cuisine} · {restaurant.address}
            </p>
          </div>

          <div className="adminrestaurants-utility-6">
            {restaurant.approvalStatus !== 'APPROVED' && (
              <button
                className="btn"
                onClick={() =>
                  reviewRestaurant.mutate({
                    id: restaurant.id,
                    approved: true,
                  })
                }
              >
                Approve
              </button>
            )}
            {restaurant.approvalStatus !== 'REJECTED' && (
              <button
                className="btn-ghost"
                onClick={() =>
                  reviewRestaurant.mutate({
                    id: restaurant.id,
                    approved: false,
                  })
                }
              >
                Reject
              </button>
            )}
          </div>
        </div>
      ))}
    </div>
  )
}
