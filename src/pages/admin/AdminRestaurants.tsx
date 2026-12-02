import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { api } from '../../api/client'
import { Empty } from '../../components/ui'
import type { Page, Restaurant } from '../../types'

export default function AdminRestaurants() {
  const qc = useQueryClient(); const [approval, setApproval] = useState('PENDING')
  const list = useQuery({ queryKey: ['admin-restaurants', approval], queryFn: async () => (await api.get<Page<Restaurant>>('/api/restaurants', { params: { approval, size: 50 } })).data })
  const review = useMutation({ mutationFn: (v: { id: number; approved: boolean }) => api.patch(`/api/restaurants/${v.id}/approval`, { approved: v.approved, reason: v.approved ? null : 'Did not meet onboarding requirements' }), onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-restaurants'] }) })
  return (
    <div className="space-y-3">
      <select className="input max-w-44" value={approval} onChange={(e) => setApproval(e.target.value)} aria-label="Approval status"><option>PENDING</option><option>APPROVED</option><option>REJECTED</option></select>
      {list.data?.content.length === 0 && <Empty>No {approval.toLowerCase()} restaurants.</Empty>}
      {list.data?.content.map((r) => (
        <div key={r.id} className="card flex items-center justify-between">
          <div><p className="font-medium">{r.name}</p><p className="text-sm text-stone-500">{r.cuisine} · {r.address}</p></div>
          <div className="flex gap-2">
            {r.approvalStatus !== 'APPROVED' && <button className="btn" onClick={() => review.mutate({ id: r.id, approved: true })}>Approve</button>}
            {r.approvalStatus !== 'REJECTED' && <button className="btn-ghost" onClick={() => review.mutate({ id: r.id, approved: false })}>Reject</button>}
          </div>
        </div>
      ))}
    </div>
  )
}
