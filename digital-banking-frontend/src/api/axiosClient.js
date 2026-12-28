import axios from 'axios'

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
})

const ACCESS_KEY = 'nova.accessToken'
const REFRESH_KEY = 'nova.refreshToken'

export const tokenStorage = {
  getAccess: () => localStorage.getItem(ACCESS_KEY),
  getRefresh: () => localStorage.getItem(REFRESH_KEY),
  set: (accessToken, refreshToken) => {
    if (accessToken) localStorage.setItem(ACCESS_KEY, accessToken)
    if (refreshToken) localStorage.setItem(REFRESH_KEY, refreshToken)
  },
  clear: () => {
    localStorage.removeItem(ACCESS_KEY)
    localStorage.removeItem(REFRESH_KEY)
  },
}

apiClient.interceptors.request.use((config) => {
  const token = tokenStorage.getAccess()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

let refreshPromise = null

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const status = error.response?.status
    const original = error.config
    // A rejected refresh must not trigger another refresh, or it waits on its own promise forever
    if (status === 401 && original && !original._retry && !original.url?.includes('/api/auth/refresh')) {
      const refreshToken = tokenStorage.getRefresh()
      if (refreshToken) {
        original._retry = true
        refreshPromise ||= apiClient.post('/api/auth/refresh', { refreshToken }).then((r) => r.data).finally(() => { refreshPromise = null })
        try {
          const data = await refreshPromise
          tokenStorage.set(data.accessToken, data.refreshToken)
          original.headers.Authorization = `Bearer ${data.accessToken}`
          if (original.url?.includes('/api/transactions/transfers')) return Promise.reject(error)
          return apiClient(original)
        } catch {
          tokenStorage.clear()
          window.dispatchEvent(new Event('nova:session-expired'))
        }
      }
    }
    return Promise.reject(error)
  },
)

