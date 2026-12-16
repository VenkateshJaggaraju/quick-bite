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
    <div className="space-y-3">
      <select
        className="input max-w-44"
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
          className="card flex items-center justify-between"
        >
          <div>
            <p className="font-medium">{restaurant.name}</p>
            <p className="text-sm text-stone-500">
              {restaurant.cuisine} · {restaurant.address}
            </p>
          </div>

          <div className="flex gap-2">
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
