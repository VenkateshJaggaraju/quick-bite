import { useEffect, useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { api, errorMessage } from '../api/client'
import logo from '../assets/quick-chaat.jpg'

const RESEND_SECONDS = 30

const ForgotPasswordOtp = () => {
  const location = useLocation()
  const navigate = useNavigate()
  // The email is only ever set by the login page AFTER the backend confirmed the account exists.
  const email = (location.state as { email?: string } | null)?.email ?? ''
  const [otp, setOtp] = useState('')
  const [message, setMessage] = useState('')
  const [info, setInfo] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [cooldown, setCooldown] = useState(RESEND_SECONDS)

  useEffect(() => {
    if (cooldown <= 0) return
    const timer = window.setTimeout(() => setCooldown((value) => value - 1), 1000)
    return () => window.clearTimeout(timer)
  }, [cooldown])

  // Opened directly (or after a refresh) without a verified email -> back to login.
  if (!email) {
    return <Navigate to="/login" replace />
  }

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setMessage('')
    setInfo('')
    setSubmitting(true)

    try {
      await api.post('/api/auth/verify-reset-otp', { email, otp })
      navigate('/reset-password', { replace: true, state: { email, otp } })
    } catch (error) {
      setMessage(errorMessage(error))
    } finally {
      setSubmitting(false)
    }
  }

  const resend = async () => {
    setMessage('')
    setInfo('')

    try {
      await api.post('/api/auth/forgot-password', { email })
      setOtp('')
      setCooldown(RESEND_SECONDS)
      setInfo('A new code has been sent.')
    } catch (error) {
      setMessage(errorMessage(error))
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-orange-50 px-6 py-10 text-stone-900">
      <section className="w-full max-w-sm rounded-2xl bg-white p-8 shadow-xl shadow-orange-950/10">
        <img src={logo} alt="QuickBite" className="mb-4 h-12 w-auto object-contain" />
        <h1 className="text-2xl font-bold">Verify reset code</h1>
        <p className="mt-3 text-sm leading-6 text-stone-600">
          Enter the six-digit OTP sent to your email address.
        </p>

        <form onSubmit={submit} className="mt-6 space-y-4">
          <p className="text-sm text-stone-600">
            Code sent to <span className="font-medium text-stone-900">{email}</span>
          </p>
          <div>
            <label htmlFor="reset-otp" className="mb-1.5 block text-sm font-medium">OTP</label>
            <input
              id="reset-otp"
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
          {message && <p role="alert" className="text-sm text-red-700">{message}</p>}
          {info && <p role="status" className="text-sm text-green-700">{info}</p>}
          <button
            type="submit"
            disabled={submitting}
            className="w-full rounded-lg bg-orange-600 px-4 py-3 font-semibold text-white transition hover:bg-orange-700 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {submitting ? 'Verifying…' : 'Verify OTP'}
          </button>
        </form>

        <p className="mt-5 text-center text-sm text-stone-600">
          <button
            type="button"
            onClick={resend}
            disabled={cooldown > 0}
            className="font-medium text-orange-700 hover:underline disabled:cursor-not-allowed disabled:opacity-60 disabled:no-underline"
          >
            {cooldown > 0 ? `Resend code in ${cooldown}s` : 'Resend code'}
          </button>
          <span className="mx-2">·</span>
          <Link to="/login" className="font-medium text-orange-700 hover:underline">Back to login</Link>
        </p>
      </section>
    </main>
  )
}

export default ForgotPasswordOtp
