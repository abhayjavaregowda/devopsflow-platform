import { createContext, useCallback, useContext, useMemo, useState } from 'react'
import api from '../api/client'

const AuthContext = createContext(null)
const readUser = () => { try { return JSON.parse(localStorage.getItem('devopsflow_user')) } catch { return null } }

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readUser)
  const persist = useCallback((data) => {
    localStorage.setItem('devopsflow_token', data.accessToken)
    localStorage.setItem('devopsflow_user', JSON.stringify(data.user))
    setUser(data.user)
  }, [])
  const login = useCallback(async (credentials) => { const { data } = await api.post('/auth/login', credentials); persist(data); return data }, [persist])
  const register = useCallback(async (values) => { const { data } = await api.post('/auth/register', values); persist(data); return data }, [persist])
  const logout = useCallback(() => { localStorage.removeItem('devopsflow_token'); localStorage.removeItem('devopsflow_user'); setUser(null) }, [])
  const value = useMemo(() => ({ user, login, register, logout, isAuthenticated: Boolean(user) }), [user, login, register, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
