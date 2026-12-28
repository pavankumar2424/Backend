import { apiClient } from './axiosClient'
export const notificationApi = {
  list: (page = 0, size = 10) => apiClient.get('/api/notifications', { params: { page, size } }),
  markRead: (id) => apiClient.patch(`/api/notifications/${id}/read`),
}
