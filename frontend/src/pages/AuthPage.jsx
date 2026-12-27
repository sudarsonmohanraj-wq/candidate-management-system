import { useState } from 'react'
import { login } from '../api/login'
import { register } from '../api/register'

export default function AuthPage({ initialMode = 'login', onAuthenticated, onNavigate }) {
  const [authForm, setAuthForm] = useState({ email: '', password: '' })
  const [authMode, setAuthMode] = useState(initialMode)
  const [authenticating, setAuthenticating] = useState(false)
  const [error, setError] = useState('')

  function updateAuthField(event) {
    setAuthForm({ ...authForm, [event.target.name]: event.target.value })
  }

  async function handleAuthSubmit(event) {
    event.preventDefault()
    setAuthenticating(true)
    setError('')

    try {
      const result =
        authMode === 'login'
          ? await login(authForm)
          : await register(authForm)
      onAuthenticated(result.token)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setAuthenticating(false)
    }
  }

  return (
    <main className="auth-shell">
      <section className="panel auth-panel">
        <p className="eyebrow">TALENT WORKSPACE</p>
        <h1>{authMode === 'login' ? 'Welcome back' : 'Create your account'}</h1>
        <p className="auth-subtitle">
          {authMode === 'login'
            ? 'Sign in to manage your candidate directory.'
            : 'Register to get started with the candidate directory.'}
        </p>
        {error && (
          <div className="error-banner" role="alert">
            <span>{error}</span>
            <button type="button" onClick={() => setError('')} aria-label="Dismiss error">
              ×
            </button>
          </div>
        )}
        <form onSubmit={handleAuthSubmit}>
          <label htmlFor="email">Email</label>
          <input
            id="email"
            name="email"
            type="email"
            autoComplete="email"
            value={authForm.email}
            onChange={updateAuthField}
            required
          />
          <label htmlFor="password">Password</label>
          <input
            id="password"
            name="password"
            type="password"
            autoComplete={authMode === 'login' ? 'current-password' : 'new-password'}
            minLength="8"
            maxLength="72"
            value={authForm.password}
            onChange={updateAuthField}
            required
          />
          <button className="primary-button" type="submit" disabled={authenticating}>
            {authenticating
              ? 'Please wait…'
              : authMode === 'login'
                ? 'Sign in'
                : 'Create account'}
          </button>
        </form>
        <button
          className="auth-switch"
          type="button"
          onClick={() => {
            const nextMode = authMode === 'login' ? 'register' : 'login'
            setAuthMode(nextMode)
            onNavigate(nextMode === 'login' ? '/login' : '/register')
            setError('')
          }}
        >
          {authMode === 'login'
            ? 'New here? Create an account'
            : 'Already registered? Sign in'}
        </button>
      </section>
    </main>
  )
}
