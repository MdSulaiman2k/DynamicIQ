import { createContext, useContext, useState, useEffect, useCallback } from 'react'
import * as authService from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  const applyAuth = useCallback((token, userData) => {
    authService.setStoredAuth(token, userData)
    setUser(userData)
  }, [])

  const logout = useCallback(() => {
    authService.clearStoredAuth()
    setUser(null)
  }, [])

  useEffect(() => {
    const params = new URLSearchParams(window.location.search)
    const tokenFromUrl = params.get('token')
    if (tokenFromUrl) {
      authService.setStoredAuth(tokenFromUrl, null)
      window.history.replaceState({}, '', window.location.pathname)
    }

    const token = authService.getStoredToken()
    if (!token) {
      setLoading(false)
      return
    }
    authService.getCurrentUser()
      .then((data) => {
        setUser({
          userId: data.id,
          email: data.email,
          name: data.name,
          ...data,
        })
      })
      .catch(() => {
        authService.clearStoredAuth()
        setUser(null)
      })
      .finally(() => setLoading(false))
  }, [])

  const value = {
    user,
    loading,
    login: applyAuth,
    logout,
    setUser,
  }
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
