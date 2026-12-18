import { useEffect, useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { api, errorMessage } from '../api/client'
import logo from '../assets/quick-chaat.jpg'

const ForgotPasswordOtp = () => {
  const location = useLocation()
  const navigate = useNavigate()
  const email = typeof location.state?.email === 'string' ? location.state.email : ''
  const [otp, setOtp] = useState('')
  const [message, setMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [resending, setResending] = useState(false)
  const [secondsLeft, setSecondsLeft] = useState(30)

  useEffect(() => {
    if (!email) navigate('/login', { replace: true })
  }, [email, navigate])

  useEffect(() => {
    if (secondsLeft <= 0) return

    const timer = window.setInterval(() => {
      setSecondsLeft((seconds) => Math.max(seconds - 1, 0))
    }, 1000)

    return () => window.clearInterval(timer)
  }, [secondsLeft])

  if (!email) return null

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setMessage('')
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
    setResending(true)

    try {
      await api.post('/api/auth/forgot-password', { email })
      setOtp('')
      setSecondsLeft(30)
      setMessage('A new OTP has been sent to your email.')
    } catch (error) {
      setMessage(errorMessage(error))
    } finally {
      setResending(false)
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-orange-50 px-6 py-10 text-stone-900">
      <section className="w-full max-w-sm rounded-2xl bg-white p-8 shadow-xl shadow-orange-950/10">
        <img src={logo} alt="QuickChaat" className="mb-4 h-12 w-auto object-contain" />
        <h1 className="text-2xl font-bold">Verify reset code</h1>
        <p className="mt-3 text-sm leading-6 text-stone-600">
          Enter the six-digit OTP sent to <strong>{email}</strong>.
        </p>

        <form onSubmit={submit} className="mt-6 space-y-4">
          <div>
            <label htmlFor="reset-email" className="mb-1.5 block text-sm font-medium">Email</label>
            <input
              id="reset-email"
              type="email"
              readOnly
              value={email}
              className="w-full rounded-lg border border-stone-300 bg-stone-100 px-3 py-2.5 text-stone-600 outline-none"
            />
          </div>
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
          {message && <p role="status" className="text-sm text-red-700">{message}</p>}
          <button
            type="submit"
            disabled={submitting}
            className="w-full rounded-lg bg-orange-600 px-4 py-3 font-semibold text-white transition hover:bg-orange-700 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {submitting ? 'Verifying…' : 'Verify OTP'}
          </button>
        </form>

        <button
          type="button"
          onClick={resend}
          disabled={resending || secondsLeft > 0}
          className="mt-4 w-full text-sm font-medium text-orange-700 hover:underline disabled:cursor-not-allowed disabled:text-stone-400 disabled:no-underline"
        >
          {resending ? 'Sending…' : secondsLeft > 0 ? `Resend OTP in ${secondsLeft}s` : 'Resend OTP'}
        </button>

        <p className="mt-5 text-center text-sm text-stone-600">
          <Link to="/login" className="font-medium text-orange-700 hover:underline">Back to login</Link>
        </p>
      </section>
    </main>
  )
}

export default ForgotPasswordOtp
