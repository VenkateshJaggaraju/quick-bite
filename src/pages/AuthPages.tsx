import { FormEvent, useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { homeFor, useAuth } from '../auth/AuthContext'
import { errorMessage } from '../api/client'
import { ErrorNote } from '../components/ui'
import type { Role } from '../types'

function Frame({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className="mx-auto mt-16 max-w-sm">
      <h1 className="mb-6 text-2xl font-bold text-brand">QuickBite</h1>
      <div className="card space-y-4"><h2 className="text-lg font-semibold">{title}</h2>{children}</div>
    </div>
  )
}

export function Login() {
  const { user, login } = useAuth(); const nav = useNavigate()
  const [email, setEmail] = useState(''); const [password, setPassword] = useState(''); const [err, setErr] = useState<string>()
  if (user) return <Navigate to={homeFor(user.role)} replace />
  const submit = async (e: FormEvent) => {
    e.preventDefault(); setErr(undefined)
    try { nav(homeFor((await login(email, password)).role)) } catch (x) { setErr(errorMessage(x)) }
  }
  return (
    <Frame title="Sign in">
      <form onSubmit={submit} className="space-y-3">
        <input className="input" type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <input className="input" type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        <ErrorNote msg={err} />
        <button className="btn w-full">Sign in</button>
      </form>
      <p className="text-sm text-stone-600">New here? <Link className="text-brand underline" to="/register">Create an account</Link></p>
    </Frame>
  )
}

export function Register() {
  const { register } = useAuth(); const nav = useNavigate()
  const [f, setF] = useState({ fullName: '', email: '', password: '', role: 'CUSTOMER' as Role }); const [err, setErr] = useState<string>()
  const submit = async (e: FormEvent) => {
    e.preventDefault(); setErr(undefined)
    try { nav(homeFor((await register(f)).role)) } catch (x) { setErr(errorMessage(x)) }
  }
  return (
    <Frame title="Create account">
      <form onSubmit={submit} className="space-y-3">
        <input className="input" placeholder="Full name" value={f.fullName} onChange={(e) => setF({ ...f, fullName: e.target.value })} required />
        <input className="input" type="email" placeholder="Email" value={f.email} onChange={(e) => setF({ ...f, email: e.target.value })} required />
        <input className="input" type="password" placeholder="Password (8+ characters)" minLength={8} value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} required />
        <select className="input" value={f.role} onChange={(e) => setF({ ...f, role: e.target.value as Role })} aria-label="I am a">
          <option value="CUSTOMER">Customer</option><option value="RESTAURANT_OWNER">Restaurant owner</option><option value="DELIVERY_PARTNER">Delivery partner</option>
        </select>
        <ErrorNote msg={err} />
        <button className="btn w-full">Create account</button>
      </form>
      <p className="text-sm text-stone-600">Have an account? <Link className="text-brand underline" to="/login">Sign in</Link></p>
    </Frame>
  )
}
