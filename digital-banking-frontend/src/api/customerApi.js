import { apiClient } from './axiosClient'
export const customerApi = {
  create: (payload) => apiClient.post('/api/customers', payload),
  me: () => apiClient.get('/api/customers/me'),
  overview: () => apiClient.get('/api/customers/me/overview'),
  get: (id) => apiClient.get(`/api/customers/${id}`),
  update: (payload) => apiClient.put('/api/customers/me', payload),
  addAddress: (payload) => apiClient.post('/api/customers/me/addresses', payload),
  removeAddress: (id) => apiClient.delete(`/api/customers/me/addresses/${id}`),
  addNominee: (payload) => apiClient.post('/api/customers/me/nominees', payload),
  removeNominee: (id) => apiClient.delete(`/api/customers/me/nominees/${id}`),
  list: (page = 0, size = 20) => apiClient.get('/api/customers', { params: { page, size } }),
  setStatus: (id, payload) => apiClient.patch(`/api/customers/${id}/status`, payload),
}
