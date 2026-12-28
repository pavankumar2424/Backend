import { apiClient } from './axiosClient'
export const transactionApi = {
  transfer: (payload, idempotencyKey) => apiClient.post('/api/transactions/transfers', payload, { headers: { 'Idempotency-Key': idempotencyKey } }),
  list: () => apiClient.get('/api/transactions'),
  get: (id) => apiClient.get(`/api/transactions/${id}`),
  accountHistory: (accountId) => apiClient.get(`/api/transactions/account/${accountId}`),
}
