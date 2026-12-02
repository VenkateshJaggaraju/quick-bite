import { FormEvent, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, errorMessage } from '../../api/client'
import { Empty, ErrorNote, money } from '../../components/ui'
import type { Category, MenuItem, Restaurant } from '../../types'

export default function MenuManager() {
  const qc = useQueryClient()
  const [cat, setCat] = useState(''); const [f, setF] = useState({ name: '', description: '', price: '', categoryId: '' })
  const mine = useQuery({ queryKey: ['my-restaurants'], queryFn: async () => (await api.get<Restaurant[]>('/api/restaurants/owner/me')).data })
  const rid = mine.data?.[0]?.id
  const menu = useQuery({ queryKey: ['menu', String(rid)], enabled: !!rid, queryFn: async () => (await api.get<MenuItem[]>(`/api/restaurants/${rid}/menu`)).data })
  const cats = useQuery({ queryKey: ['categories', rid], enabled: !!rid, queryFn: async () => (await api.get<Category[]>(`/api/restaurants/${rid}/categories`)).data })
  const refresh = () => { qc.invalidateQueries({ queryKey: ['menu'] }); qc.invalidateQueries({ queryKey: ['categories'] }) }
  const toggle = useMutation({ mutationFn: (m: MenuItem) => api.patch(`/api/menu-items/${m.id}/availability`, { available: !m.available }), onSuccess: refresh })
  const remove = useMutation({ mutationFn: (id: number) => api.delete(`/api/menu-items/${id}`), onSuccess: refresh })
  const addCat = useMutation({ mutationFn: () => api.post(`/api/restaurants/${rid}/categories`, { name: cat }), onSuccess: () => { setCat(''); refresh() } })
  const addItem = useMutation({
    mutationFn: () => api.post(`/api/restaurants/${rid}/menu-items`, { name: f.name, description: f.description, price: Number(f.price), categoryId: f.categoryId ? Number(f.categoryId) : null }),
    onSuccess: () => { setF({ name: '', description: '', price: '', categoryId: '' }); refresh() },
  })
  if (!rid) return <Empty>Register your restaurant first from the Incoming orders tab.</Empty>
  const err = [addCat, addItem, toggle, remove].find((m) => m.isError)
  const submit = (e: FormEvent) => { e.preventDefault(); addItem.mutate() }
  return (
    <div className="space-y-6">
      <ErrorNote msg={err ? errorMessage(err.error) : undefined} />
      <div className="grid gap-4 md:grid-cols-2">
        <form onSubmit={(e) => { e.preventDefault(); addCat.mutate() }} className="card space-y-2">
          <h2 className="font-semibold">New category</h2>
          <div className="flex gap-2"><input className="input" placeholder="e.g. Starters" value={cat} onChange={(e) => setCat(e.target.value)} required /><button className="btn">Add</button></div>
        </form>
        <form onSubmit={submit} className="card space-y-2">
          <h2 className="font-semibold">New item</h2>
          <input className="input" placeholder="Name" value={f.name} onChange={(e) => setF({ ...f, name: e.target.value })} required />
          <input className="input" placeholder="Description" value={f.description} onChange={(e) => setF({ ...f, description: e.target.value })} />
          <div className="flex gap-2">
            <input className="input" placeholder="Price" inputMode="decimal" value={f.price} onChange={(e) => setF({ ...f, price: e.target.value })} required />
            <select className="input" value={f.categoryId} onChange={(e) => setF({ ...f, categoryId: e.target.value })} aria-label="Category"><option value="">No category</option>{cats.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}</select>
          </div>
          <button className="btn">Add item</button>
        </form>
      </div>
      <ul className="divide-y divide-stone-200 rounded-lg border border-stone-200 bg-white">
        {menu.data?.map((m) => (
          <li key={m.id} className="flex items-center justify-between gap-2 p-4"><span>{m.name} · {money(m.price)} <span className="text-xs text-stone-400">{m.category}</span></span>
            <span className="flex gap-2"><button className="btn-ghost" onClick={() => toggle.mutate(m)}>{m.available ? 'Mark sold out' : 'Mark available'}</button><button className="btn-ghost" onClick={() => remove.mutate(m.id)}>Delete</button></span></li>
        ))}
      </ul>
    </div>
  )
}
