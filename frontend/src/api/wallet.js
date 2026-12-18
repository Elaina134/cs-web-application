import { api } from './http'

export const getWallet = () => api.get('/wallet')

export const getWalletLedger = (params = {}) => {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.append(key, String(value))
    }
  })
  const query = search.toString()
  return api.get(`/wallet/ledger${query ? `?${query}` : ''}`)
}

export const setPayPassword = (payload) => api.put('/wallet/pay-password', payload)

