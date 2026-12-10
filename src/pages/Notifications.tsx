import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '../api/client'
import { Empty } from '../components/ui'
import type { AppNotification, Page } from '../types'

export default function Notifications() {
  const queryClient = useQueryClient()

  const notifications = useQuery({
    queryKey: ['notifications'],
    queryFn: async () =>
      (
        await api.get<Page<AppNotification>>('/api/notifications', {
          params: { size: 30 },
        })
      ).data,
  })

  const refreshNotifications = () => {
    queryClient.invalidateQueries({ queryKey: ['notifications'] })
    queryClient.invalidateQueries({ queryKey: ['unread'] })
  }

  const markAllRead = useMutation({
    mutationFn: () => api.patch('/api/notifications/read-all'),
    onSuccess: refreshNotifications,
  })

  const markOneRead = useMutation({
    mutationFn: (id: string) => api.patch(`/api/notifications/${id}/read`),
    onSuccess: refreshNotifications,
  })

  if (notifications.data?.content.length === 0) {
    return <Empty>You&apos;re all caught up.</Empty>
  }

  return (
    <div className="space-y-3">
      <button
        className="btn-ghost"
        onClick={() => markAllRead.mutate()}
      >
        Mark all as read
      </button>

      {notifications.data?.content.map((notification) => (
        <button
          key={notification.id}
          onClick={() =>
            !notification.read && markOneRead.mutate(notification.id)
          }
          className={`card block w-full text-left ${
            notification.read ? 'opacity-60' : 'border-brand'
          }`}
        >
          <p className="font-medium">{notification.title}</p>
          <p className="text-sm text-stone-600">{notification.body}</p>
          <p className="mt-1 text-xs text-stone-400">
            {new Date(notification.createdAt).toLocaleString()}
          </p>
        </button>
      ))}
    </div>
  )
}
