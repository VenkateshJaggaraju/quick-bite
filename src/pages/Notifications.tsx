import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '../api/client'
import { Empty } from '../components/ui'
import type { AppNotification, Page } from '../types'

export default function Notifications() {
  const qc = useQueryClient()
  const list = useQuery({ queryKey: ['notifications'], queryFn: async () => (await api.get<Page<AppNotification>>('/api/notifications', { params: { size: 30 } })).data })
  const readAll = useMutation({ mutationFn: () => api.patch('/api/notifications/read-all'), onSuccess: () => { qc.invalidateQueries({ queryKey: ['notifications'] }); qc.invalidateQueries({ queryKey: ['unread'] }) } })
  const readOne = useMutation({ mutationFn: (id: string) => api.patch(`/api/notifications/${id}/read`), onSuccess: () => { qc.invalidateQueries({ queryKey: ['notifications'] }); qc.invalidateQueries({ queryKey: ['unread'] }) } })
  if (list.data && list.data.content.length === 0) return <Empty>You're all caught up.</Empty>
  return (
    <div className="space-y-3">
      <button className="btn-ghost" onClick={() => readAll.mutate()}>Mark all as read</button>
      {list.data?.content.map((n) => (
        <button key={n.id} onClick={() => !n.read && readOne.mutate(n.id)} className={`card block w-full text-left ${n.read ? 'opacity-60' : 'border-brand'}`}>
          <p className="font-medium">{n.title}</p><p className="text-sm text-stone-600">{n.body}</p>
          <p className="mt-1 text-xs text-stone-400">{new Date(n.createdAt).toLocaleString()}</p>
        </button>
      ))}
    </div>
  )
}
