import { AxiosError } from 'axios'
import { describe, expect, it } from 'vitest'
import { apiClient, tokenStorage } from '../api/axiosClient'

describe('apiClient', () => {
  it('ends the session when the token refresh is also rejected', async () => {
    apiClient.defaults.adapter = async (config) => {
      throw new AxiosError('Unauthorized', 'ERR_BAD_REQUEST', config, null, { status: 401, config })
    }
    tokenStorage.set('expired-access', 'expired-refresh')

    await expect(apiClient.get('/api/auth/me')).rejects.toThrow('Unauthorized')
    expect(tokenStorage.getRefresh()).toBeNull()
  })
})
