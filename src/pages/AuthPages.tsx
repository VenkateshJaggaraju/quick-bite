import { useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { homeFor, useAuth } from '../auth/AuthContext'
import { errorMessage } from '../api/client'
import { ErrorNote } from '../components/ui'
import type { Role } from '../types'

function Frame({
  title,
  children,
}: {
  title: string
  children: ReactNode
}) {
  return (
    <main className="flex min-h-screen w-full items-center justify-center bg-gradient-to-br from-orange-50 via-white to-amber-100 px-4 py-10">
      <section className="w-full max-w-md rounded-2xl bg-white p-7 shadow-xl ring-1 ring-orange-100 sm:p-8">
        <h1 className="mb-6 text-center text-3xl font-extrabold tracking-tight text-orange-600">
          QuickBite
        </h1>

        <h2 className="text-2xl font-bold text-gray-900">
          {title}
        </h2>

        {children}
      </section>
    </main>
  )
}

export const Login = () => {
  const { user, login } = useAuth()
  const nav = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [err, setErr] = useState<string>()

  if (user) {
    return <Navigate to={homeFor(user.role)} replace />
  }

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setErr(undefined)

    try {
      nav(homeFor((await login(email, password)).role))
    } catch (x) {
      setErr(errorMessage(x))
    }
  }

  return (
    <Frame title="Sign in">
      <p className="mb-6 mt-2 text-sm text-gray-500">
        Welcome back! Sign in to your QuickBite account.
      </p>

      <form onSubmit={submit} className="space-y-4">
        <input
          className="w-full rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm text-gray-900 outline-none transition placeholder:text-gray-400 focus:border-orange-500 focus:bg-white focus:ring-2 focus:ring-orange-100"
          type="email"
          placeholder="Email address"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />

        <input
          className="w-full rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm text-gray-900 outline-none transition placeholder:text-gray-400 focus:border-orange-500 focus:bg-white focus:ring-2 focus:ring-orange-100"
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />

        <ErrorNote msg={err} />

        <button
          className="mt-2 w-full rounded-xl bg-orange-600 px-4 py-3 font-semibold text-white shadow-md transition duration-200 hover:bg-orange-700 hover:shadow-lg active:scale-[0.98] focus:outline-none focus:ring-2 focus:ring-orange-500 focus:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
          type="submit"
        >
          Sign in
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-gray-500">
        New here?{' '}
        <Link
          className="font-semibold text-orange-600 hover:text-orange-700 hover:underline"
          to="/register"
        >
          Create an account
        </Link>
      </p>
    </Frame>
  )
}

export const Register = () => {
  const { register } = useAuth()
  const nav = useNavigate()

  const [f, setF] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    role: 'CUSTOMER' as Role,
  })

  const [err, setErr] = useState<string>()

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setErr(undefined)

    try {
      nav(homeFor((await register(f)).role))
    } catch (x) {
      setErr(errorMessage(x))
    }
  }

  return (
    <Frame title="Create account">
      <p className="mb-6 mt-2 text-sm text-gray-500">
        Join QuickBite and get started today.
      </p>

      <form onSubmit={submit} className="space-y-4">
        {/* Full name */}
        <input
          className="w-full rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm text-gray-900 outline-none transition placeholder:text-gray-400 focus:border-orange-500 focus:bg-white focus:ring-2 focus:ring-orange-100"
          type="text"
          placeholder="Full name"
          autoComplete="name"
          value={f.fullName}
          onChange={(e) =>
            setF({ ...f, fullName: e.target.value })
          }
          required
        />

        {/* Email */}
        <input
          className="w-full rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm text-gray-900 outline-none transition placeholder:text-gray-400 focus:border-orange-500 focus:bg-white focus:ring-2 focus:ring-orange-100"
          type="email"
          placeholder="Email address"
          autoComplete="email"
          value={f.email}
          onChange={(e) =>
            setF({ ...f, email: e.target.value })
          }
          required
        />

        {/* Phone */}
        <input
          className="w-full rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm text-gray-900 outline-none transition placeholder:text-gray-400 focus:border-orange-500 focus:bg-white focus:ring-2 focus:ring-orange-100"
          type="tel"
          placeholder="Phone number"
          autoComplete="tel"
          value={f.phone}
          onChange={(e) =>
            setF({ ...f, phone: e.target.value })
          }
        />

        {/* Password */}
        <input
          className="w-full rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm text-gray-900 outline-none transition placeholder:text-gray-400 focus:border-orange-500 focus:bg-white focus:ring-2 focus:ring-orange-100"
          type="password"
          placeholder="Password (8+ characters)"
          autoComplete="new-password"
          minLength={8}
          value={f.password}
          onChange={(e) =>
            setF({ ...f, password: e.target.value })
          }
          required
        />

        {/* Role */}
        <div>
          <label className="mb-2 block text-sm font-medium text-gray-700">
            I am a
          </label>

          <select
            className="w-full appearance-none rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm text-gray-700 outline-none transition focus:border-orange-500 focus:bg-white focus:ring-2 focus:ring-orange-100"
            value={f.role}
            onChange={(e) =>
              setF({
                ...f,
                role: e.target.value as Role,
              })
            }
            aria-label="I am a"
          >
            <option value="CUSTOMER">Customer</option>
            <option value="RESTAURANT_OWNER">
              Restaurant owner
            </option>
            <option value="DELIVERY_PARTNER">
              Delivery partner
            </option>
          </select>
        </div>

        <ErrorNote msg={err} />

        <button
          className="mt-2 w-full rounded-xl bg-orange-600 px-4 py-3 font-semibold text-white shadow-md transition duration-200 hover:bg-orange-700 hover:shadow-lg active:scale-[0.98] focus:outline-none focus:ring-2 focus:ring-orange-500 focus:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
          type="submit"
        >
          Create account
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-gray-500">
        Have an account?{' '}
        <Link
          className="font-semibold text-orange-600 hover:text-orange-700 hover:underline"
          to="/login"
        >
          Sign in
        </Link>
      </p>
    </Frame>
  )
}