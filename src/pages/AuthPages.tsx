
import { useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { homeFor, useAuth } from '../auth/AuthContext'
import { errorMessage } from '../api/client'
import { ErrorNote } from '../components/ui'
import type { Role } from '../types'

import '../styles/auth.css'
import '../styles/login.css'
import '../styles/register.css'

function Frame({
  title,
  children,
}: {
  title: string
  children: ReactNode
}) {
  return (
    <div className="auth-page">
      <div className="auth-frame">
        <h1 className="auth-logo">QuickBite</h1>
        <h2 className="auth-title">{title}</h2>
        {children}
      </div>
    </div>
  )
}

export const Login = () => {
  const { user, login } = useAuth()
  const nav = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [err, setErr] = useState<string>()

  if (user) return <Navigate to={homeFor(user.role)} replace />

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
      <p className="login-description">
        Welcome back! Sign in to your QuickBite account.
      </p>

      <form onSubmit={submit} className="auth-form">
        <input
          className="auth-field"
          type="email"
          placeholder="Email address"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />

        <input
          className="auth-field"
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />

        <ErrorNote msg={err} />

        <button className="auth-button login-submit" type="submit">
          Sign in
        </button>
      </form>

      <p className="auth-footer">
        New here?{' '}
        <Link className="auth-link" to="/register">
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
      <p className="register-description">
        Join QuickBite and get started today.
      </p>

      <form onSubmit={submit} className="auth-form">
        <input
          className="auth-field"
          placeholder="Full name"
          value={f.fullName}
          onChange={(e) => setF({ ...f, fullName: e.target.value })}
          required
        />

        <input
          className="auth-field"
          type="email"
          placeholder="Email address"
          value={f.email}
          onChange={(e) => setF({ ...f, email: e.target.value })}
          required
        />

        <input
          className="auth-field"
          type="password"
          placeholder="Password (8+ characters)"
          minLength={8}
          value={f.password}
          onChange={(e) => setF({ ...f, password: e.target.value })}
          required
        />

        <div>
          <label className="register-role-label">
            I am a
          </label>

          <select
            className="auth-select"
            value={f.role}
            onChange={(e) =>
              setF({ ...f, role: e.target.value as Role })
            }
            aria-label="I am a"
          >
            <option value="CUSTOMER">Customer</option>
            <option value="RESTAURANT_OWNER">Restaurant owner</option>
            <option value="DELIVERY_PARTNER">Delivery partner</option>
          </select>
        </div>

        <ErrorNote msg={err} />

        <button className="auth-button register-submit" type="submit">
          Create account
        </button>
      </form>

      <p className="auth-footer">
        Have an account?{' '}
        <Link className="auth-link" to="/login">
          Sign in
        </Link>
      </p>
    </Frame>
  )
}
