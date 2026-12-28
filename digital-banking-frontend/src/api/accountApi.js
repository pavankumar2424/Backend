import { apiClient } from './axiosClient'
export const accountApi = {
  open: (payload) => apiClient.post('/api/accounts', payload),
  mine: (page = 0, size = 20) => apiClient.get('/api/accounts/me', { params: { page, size } }),
  get: (id) => apiClient.get(`/api/accounts/${id}`),
  freeze: (id, payload) => apiClient.patch(`/api/accounts/${id}/freeze`, payload),
  history: (id) => apiClient.get(`/api/accounts/${id}/history`),
}
