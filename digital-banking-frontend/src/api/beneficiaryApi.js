import { apiClient } from './axiosClient'
export const beneficiaryApi = {
  create: (payload) => apiClient.post('/api/beneficiaries', payload),
  list: () => apiClient.get('/api/beneficiaries'),
  deactivate: (id) => apiClient.delete(`/api/beneficiaries/${id}`),
  verify: (id, payload) => apiClient.patch(`/api/beneficiaries/${id}/verify`, payload),
  eligibility: (id) => apiClient.get(`/api/beneficiaries/${id}/eligibility`),
}
