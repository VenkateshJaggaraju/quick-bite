import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { api, errorMessage } from '../api/client'
import { homeFor, useAuth } from '../auth/AuthContext'
import type { AuthResponse } from '../types'
import logo from '../assets/quickbite-logo.jpg'

const VerifyRegistration = () => {
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const { completeAuth } = useAuth()
  const [email, setEmail] = useState(searchParams.get('email') ?? '')
  const [otp, setOtp] = useState('')
  const [message, setMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const continueTo = searchParams.get('continue')

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setMessage('')
    setSubmitting(true)

    try {
      const response = await api.post<AuthResponse>('/api/auth/register/verify', {
        email,
        otp,
      })
      const user = completeAuth(response.data)
      const destination = continueTo?.startsWith('/') && !continueTo.startsWith('//')
        ? continueTo
        : homeFor(user.role)
      navigate(destination, { replace: true })
    } catch (error) {
      setMessage(errorMessage(error))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-orange-50 px-6 py-10 text-stone-900">
      <section className="w-full max-w-sm rounded-2xl bg-white p-8 shadow-xl shadow-orange-950/10">
        <img src={logo} alt="QuickBite" className="mb-4 h-12 w-auto object-contain" />
        <h1 className="text-2xl font-bold">Check your email</h1>
        <p className="mt-3 text-sm leading-6 text-stone-600">
          Enter the six digit code we sent to finish creating your QuickBite account.
        </p>

        <form onSubmit={submit} className="mt-6 space-y-4">
          <div>
            <label htmlFor="verification-email" className="mb-1.5 block text-sm font-medium">Email</label>
            <input
              id="verification-email"
              type="email"
              autoComplete="email"
              required
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              className="w-full rounded-lg border border-stone-300 px-3 py-2.5 outline-none focus:border-orange-500 focus:ring-2 focus:ring-orange-100"
            />
          </div>
          <div>
            <label htmlFor="verification-code" className="mb-1.5 block text-sm font-medium">Verification code</label>
            <input
              id="verification-code"
              type="text"
              inputMode="numeric"
              pattern="[0-9]{6}"
              maxLength={6}
              autoComplete="one-time-code"
              required
              value={otp}
              onChange={(event) => setOtp(event.target.value.replace(/\D/g, '').slice(0, 6))}
              className="w-full rounded-lg border border-stone-300 px-3 py-2.5 tracking-[0.3em] outline-none focus:border-orange-500 focus:ring-2 focus:ring-orange-100"
            />
          </div>
          {message && <p role="status" className="text-sm text-red-700">{message}</p>}
          <button
            type="submit"
            disabled={submitting}
            className="w-full rounded-lg bg-orange-600 px-4 py-3 font-semibold text-white transition hover:bg-orange-700 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {submitting ? 'Verifying…' : 'Verify and continue'}
          </button>
        </form>

        <p className="mt-5 text-center text-sm text-stone-600">
          Need to try again? <Link to="/register" className="font-medium text-orange-700 hover:underline">Back to registration</Link>
        </p>
      </section>
    </main>
  )
}

export default VerifyRegistration
