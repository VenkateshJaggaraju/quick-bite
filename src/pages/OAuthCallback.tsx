import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { homeFor, useAuth } from '../auth/AuthContext'
import { ErrorNote } from '../components/ui'
import type { AuthResponse } from '../types'
import logo from '../assets/quickbite-logo.jpg'

export default function OAuthCallback() {
  const { completeAuth } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const handled = useRef(false)

  useEffect(() => {
    if (handled.current) return
    handled.current = true
    try {
      const encoded = new URLSearchParams(window.location.hash.slice(1)).get('qb_auth')
      if (!encoded) throw new Error('The sign-in provider did not return an account.')

      const base64 = encoded.replace(/-/g, '+').replace(/_/g, '/')
      const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')
      const bytes = Uint8Array.from(atob(padded), (character) => character.charCodeAt(0))
      const auth = JSON.parse(new TextDecoder().decode(bytes)) as AuthResponse
      const user = completeAuth(auth)

      window.history.replaceState(null, '', '/oauth2/callback')
      navigate(homeFor(user.role), { replace: true })
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Could not complete provider sign-in.')
    }
  }, [completeAuth, navigate])

  return (
    <main className="mx-auto mt-16 max-w-md space-y-4 p-4">
      <img src={logo} alt="QuickBite" className="h-12 w-auto object-contain" />
      <h1 className="text-xl font-semibold">Completing sign-in</h1>
      {error ? <ErrorNote msg={error} /> : <p>Please wait while QuickBite signs you in…</p>}
    </main>
  )
}
