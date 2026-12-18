import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { api, errorMessage } from '../api/client'
import logo from '../assets/quick-chaat.jpg'

const ResetPassword = () => {
  const location = useLocation()
  const navigate = useNavigate()
  const state = location.state as { email?: string; otp?: string } | null
  const email = state?.email ?? ''
  const otp = state?.otp ?? ''
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [message, setMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)

  // Only reachable after the OTP step succeeded.
  if (!email || !otp) {
    return <Navigate to="/login" replace />
  }

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setMessage('')

    if (newPassword !== confirmPassword) {
      setMessage('Passwords do not match.')
      return
    }

    setSubmitting(true)

    try {
      await api.post('/api/auth/reset-password', {
        email,
        otp,
        newPassword,
      })
      navigate('/login', { replace: true, state: { resetComplete: true } })
    } catch (error) {
      setMessage(errorMessage(error))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-orange-50 px-6 py-10 text-stone-900">
      <section className="w-full max-w-sm rounded-2xl bg-white p-8 shadow-xl shadow-orange-950/10">
        <img src={logo} alt="QuickChaat" className="mb-4 h-12 w-auto object-contain" />
        <h1 className="text-2xl font-bold">Create a new password</h1>
        <p className="mt-3 text-sm leading-6 text-stone-600">
          Choose a new password and enter it again to confirm.
        </p>

        <form onSubmit={submit} className="mt-6 space-y-4">
          <div>
            <label htmlFor="new-password" className="mb-1.5 block text-sm font-medium">New password</label>
            <input
              id="new-password"
              type="password"
              autoComplete="new-password"
              minLength={8}
              required
              value={newPassword}
              onChange={(event) => setNewPassword(event.target.value)}
              className="w-full rounded-lg border border-stone-300 px-3 py-2.5 outline-none focus:border-orange-500 focus:ring-2 focus:ring-orange-100"
            />
          </div>
          <div>
            <label htmlFor="confirm-password" className="mb-1.5 block text-sm font-medium">Re-enter password</label>
            <input
              id="confirm-password"
              type="password"
              autoComplete="new-password"
              minLength={8}
              required
              value={confirmPassword}
              onChange={(event) => setConfirmPassword(event.target.value)}
              className="w-full rounded-lg border border-stone-300 px-3 py-2.5 outline-none focus:border-orange-500 focus:ring-2 focus:ring-orange-100"
            />
          </div>
          {message && <p role="alert" className="text-sm text-red-700">{message}</p>}
          <button
            type="submit"
            disabled={submitting}
            className="w-full rounded-lg bg-orange-600 px-4 py-3 font-semibold text-white transition hover:bg-orange-700 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {submitting ? 'Updating…' : 'Update password'}
          </button>
        </form>

        <p className="mt-5 text-center text-sm text-stone-600">
          <Link to="/login" className="font-medium text-orange-700 hover:underline">Back to login</Link>
        </p>
      </section>
    </main>
  )
}

export default ResetPassword
