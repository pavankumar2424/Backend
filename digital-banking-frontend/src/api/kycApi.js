import { apiClient } from './axiosClient'
export const kycApi = {
  create: (payload) => apiClient.post('/api/kyc/applications', payload),
  update: (id, payload) => apiClient.put(`/api/kyc/applications/${id}`, payload),
  get: (id) => apiClient.get(`/api/kyc/applications/${id}`),
  queue: (page = 0, size = 20) => apiClient.get('/api/kyc/review/queue', { params: { page, size } }),
  assigned: (page = 0, size = 20) => apiClient.get('/api/kyc/review/assigned', { params: { page, size } }),
  claim: (id) => apiClient.post(`/api/kyc/applications/${id}/claim`),
  decide: (id, payload) => apiClient.patch(`/api/kyc/applications/${id}/decision`, payload),
  mine: () => apiClient.get('/api/kyc/applications/me'),
  eligibility: () => apiClient.get('/api/kyc/eligibility/me'),
}
