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
  headerClass,
  titleClass,
  descriptionClass,
  title,
  description,
  children,
}: {
  headerClass: string
  titleClass: string
  descriptionClass: string
  title: string
  description: string
  children: ReactNode
}) {
  return (
    <main className="auth-page">
      <section className="auth-card">
        {/* QuickBite Logo */}
        <h1 className="auth-logo">QuickBite</h1>
        <p className="auth-subtitle">
          Delicious food, delivered to your door.
        </p>

        {/* Page Title */}
        <div className={headerClass}>
          <h2 className={titleClass}>{title}</h2>
          <p className={descriptionClass}>{description}</p>
        </div>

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
    <Frame
      headerClass="login-header"
      titleClass="login-title"
      descriptionClass="login-description"
      title="Welcome back!"
      description="Sign in to your QuickBite account and enjoy your favorite food."
    >
      <form onSubmit={submit} className="login-form">
        {/* Email */}
        <div className="auth-field">
          <label htmlFor="login-email" className="auth-label">
            Email address
          </label>
          <input
            id="login-email"
            className="auth-input"
            type="email"
            placeholder="you@example.com"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        {/* Password */}
        <div className="auth-field">
          <label htmlFor="login-password" className="auth-label">
            Password
          </label>
          <input
            id="login-password"
            className="auth-input"
            type="password"
            placeholder="Enter your password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>

        {/* Error */}
        <ErrorNote msg={err} />

        {/* Login Button */}
        <button className="auth-button login-submit" type="submit">
          Sign In
        </button>
      </form>

      {/* Register Link */}
      <div className="auth-footer">
        <p>
          New to QuickBite?{' '}
          <Link to="/register" className="auth-link">
            Create an account
          </Link>
        </p>
      </div>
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
    <Frame
      headerClass="register-header"
      titleClass="register-title"
      descriptionClass="register-description"
      title="Create your account"
      description="Join QuickBite and discover delicious food delivered to your door."
    >
      <form onSubmit={submit} className="register-form">
        {/* Full Name */}
        <div className="auth-field">
          <label htmlFor="register-name" className="auth-label">
            Full name
          </label>
          <input
            id="register-name"
            className="auth-input"
            type="text"
            placeholder="Enter your full name"
            autoComplete="name"
            value={f.fullName}
            onChange={(e) => setF({ ...f, fullName: e.target.value })}
            required
          />
        </div>

        {/* Email */}
        <div className="auth-field">
          <label htmlFor="register-email" className="auth-label">
            Email address
          </label>
          <input
            id="register-email"
            className="auth-input"
            type="email"
            placeholder="you@example.com"
            autoComplete="email"
            value={f.email}
            onChange={(e) => setF({ ...f, email: e.target.value })}
            required
          />
        </div>

        {/* Phone */}
        <div className="auth-field">
          <label htmlFor="register-phone" className="auth-label">
            Phone number
          </label>
          <input
            id="register-phone"
            className="auth-input"
            type="tel"
            placeholder="Enter your phone number"
            autoComplete="tel"
            value={f.phone}
            onChange={(e) => setF({ ...f, phone: e.target.value })}
          />
        </div>

        {/* Password */}
        <div className="auth-field">
          <label htmlFor="register-password" className="auth-label">
            Password
          </label>
          <input
            id="register-password"
            className="auth-input"
            type="password"
            placeholder="Create a password (8+ characters)"
            autoComplete="new-password"
            minLength={8}
            value={f.password}
            onChange={(e) => setF({ ...f, password: e.target.value })}
            required
          />
        </div>

        {/* Role */}
        <div className="auth-field">
          <label htmlFor="register-role" className="auth-label">
            I am a
          </label>
          <select
            id="register-role"
            className="register-role cursor-pointer"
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
            <option value="RESTAURANT_OWNER">Restaurant owner</option>
            <option value="DELIVERY_PARTNER">Delivery partner</option>
          </select>
        </div>

        {/* Error */}
        <ErrorNote msg={err} />

        {/* Register Button */}
        <button className="auth-button register-submit" type="submit">
          Create Account
        </button>
      </form>

      {/* Login Link */}
      <div className="auth-footer">
        <p>
          Already have an account?{' '}
          <Link to="/login" className="auth-link">
            Sign In
          </Link>
        </p>
      </div>
    </Frame>
  )
}