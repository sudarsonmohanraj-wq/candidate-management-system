import { useCallback, useEffect, useState } from 'react'
import './App.css'
import AuthPage from './pages/AuthPage'
import CandidatesPage from './pages/CandidatesPage'
import { logout as invalidateServerSession } from './api/logout'
import { clearSessionToken, readSessionToken, saveSessionToken } from './api/session'

const DASHBOARD_PATH = '/dashboard'

function App() {
  const [token, setToken] = useState(readSessionToken)
  const [pathname, setPathname] = useState(() => {
    const currentPath = window.location.pathname
    const savedToken = readSessionToken()

    if (savedToken) {
      window.history.replaceState({}, '', DASHBOARD_PATH)
      return DASHBOARD_PATH
    }

    if (currentPath === '/' || currentPath === '/candidates' || currentPath === DASHBOARD_PATH) {
      window.history.replaceState({}, '', '/login')
      return '/login'
    }

    return currentPath
  })

  useEffect(() => {
    const handlePopState = () => {
      const currentPath = window.location.pathname
      const nextPath = token
        ? DASHBOARD_PATH
        : currentPath === '/register'
          ? '/register'
          : '/login'

      if (currentPath !== nextPath) {
        window.history.replaceState({}, '', nextPath)
      }
      setPathname(nextPath)
    }
    window.addEventListener('popstate', handlePopState)
    return () => window.removeEventListener('popstate', handlePopState)
  }, [token])

  const logout = useCallback(() => {
    const tokenToInvalidate = token
    clearSessionToken()
    setToken(null)
    window.history.pushState({}, '', '/login')
    setPathname('/login')
    if (tokenToInvalidate) {
      invalidateServerSession(tokenToInvalidate).catch((error) => {
        console.error('Unable to invalidate the server session.', error)
      })
    }
  }, [token])

  useEffect(() => {
    if (!token) {
      return undefined
    }

    const validateStoredSession = () => {
      if (readSessionToken() !== token) {
        logout()
      }
    }
    const validateVisibleSession = () => {
      if (!document.hidden) {
        validateStoredSession()
      }
    }

    window.addEventListener('focus', validateStoredSession)
    window.addEventListener('storage', validateStoredSession)
    document.addEventListener('visibilitychange', validateVisibleSession)
    return () => {
      window.removeEventListener('focus', validateStoredSession)
      window.removeEventListener('storage', validateStoredSession)
      document.removeEventListener('visibilitychange', validateVisibleSession)
    }
  }, [token, logout])

  function onAuthenticated(nextToken) {
    saveSessionToken(nextToken)
    setToken(nextToken)
    window.history.pushState({}, '', DASHBOARD_PATH)
    setPathname(DASHBOARD_PATH)
  }

  function navigate(nextPath) {
    window.history.pushState({}, '', nextPath)
    setPathname(nextPath)
  }

  return (
    <div className="app-container">
      {token ? (
        <CandidatesPage token={token} onLogout={logout} />
      ) : (
        <AuthPage
          key={pathname}
          initialMode={pathname === '/register' ? 'register' : 'login'}
          onAuthenticated={onAuthenticated}
          onNavigate={navigate}
        />
      )}
    </div>
  )
}

export default App
