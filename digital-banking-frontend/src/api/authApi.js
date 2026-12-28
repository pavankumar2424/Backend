import { apiClient } from './axiosClient'

export const authApi = {
  register: (payload) => apiClient.post('/api/auth/register', payload),
  login: (payload) => apiClient.post('/api/auth/login', payload),
  refresh: (refreshToken) => apiClient.post('/api/auth/refresh', { refreshToken }),
  logoutAll: () => apiClient.post('/api/auth/logout-all'),
  sessions: () => apiClient.get('/api/auth/sessions'),
  me: () => apiClient.get('/api/auth/me'),
}
