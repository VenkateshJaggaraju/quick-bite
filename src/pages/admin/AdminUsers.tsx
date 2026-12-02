import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { api } from '../../api/client'
import type { Page, Role, User } from '../../types'

export default function AdminUsers() {
  const qc = useQueryClient(); const [q, setQ] = useState(''); const [role, setRole] = useState<Role | ''>(''); const [page, setPage] = useState(0)
  const users = useQuery({ queryKey: ['users', q, role, page], queryFn: async () => (await api.get<Page<User>>('/api/users', { params: { q: q || undefined, role: role || undefined, page, size: 15 } })).data })
  const toggle = useMutation({ mutationFn: (u: User) => api.patch(`/api/users/${u.id}/status`, { active: !u.active }), onSuccess: () => qc.invalidateQueries({ queryKey: ['users'] }) })
  return (
    <div className="space-y-3">
      <div className="flex gap-2">
        <input className="input max-w-xs" placeholder="Search name or email" value={q} onChange={(e) => { setQ(e.target.value); setPage(0) }} />
        <select className="input max-w-44" value={role} onChange={(e) => { setRole(e.target.value as Role | ''); setPage(0) }} aria-label="Role">
          <option value="">All roles</option><option>CUSTOMER</option><option>RESTAURANT_OWNER</option><option>DELIVERY_PARTNER</option><option>ADMIN</option>
        </select>
      </div>
      <div className="overflow-x-auto rounded-lg border border-stone-200 bg-white">
        <table className="w-full text-left text-sm">
          <thead className="border-b border-stone-200 text-stone-500"><tr><th className="p-3">Name</th><th>Email</th><th>Role</th><th>Status</th><th /></tr></thead>
          <tbody>{users.data?.content.map((u) => (
            <tr key={u.id} className="border-b border-stone-100"><td className="p-3">{u.fullName}</td><td>{u.email}</td><td>{u.role}</td><td>{u.active ? 'Active' : 'Deactivated'}</td>
              <td className="pr-3 text-right">{u.role !== 'ADMIN' && <button className="btn-ghost" onClick={() => toggle.mutate(u)}>{u.active ? 'Deactivate' : 'Activate'}</button>}</td></tr>
          ))}</tbody>
        </table>
      </div>
      {users.data && <div className="flex items-center gap-3 text-sm"><button className="btn-ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>Page {page + 1} of {Math.max(users.data.totalPages, 1)}<button className="btn-ghost" disabled={page + 1 >= users.data.totalPages} onClick={() => setPage(page + 1)}>Next</button></div>}
    </div>
  )
}
