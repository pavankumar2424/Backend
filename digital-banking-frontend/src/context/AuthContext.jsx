import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/authApi'
import { tokenStorage } from '../api/axiosClient'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const load = async () => {
      if (!tokenStorage.getAccess()) { setLoading(false); return }
      try { setUser((await authApi.me()).data) } catch { tokenStorage.clear(); setUser(null) }
      finally { setLoading(false) }
    }
    load()
    const expired = () => { tokenStorage.clear(); setUser(null); window.location.assign('/login') }
    window.addEventListener('nova:session-expired', expired)
    return () => window.removeEventListener('nova:session-expired', expired)
  }, [])

  const login = async (payload) => {
    const { data } = await authApi.login(payload)
    tokenStorage.set(data.accessToken, data.refreshToken)
    const me = (await authApi.me()).data
    setUser(me)
    return me
  }
  const logout = async () => {
    try { await authApi.logoutAll() } finally { tokenStorage.clear(); setUser(null) }
  }
  const value = useMemo(() => ({ user, loading, login, logout, isAuthenticated: Boolean(user), hasRole: (...roles) => roles.includes(user?.role) }), [user, loading])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
