import { api } from './http'

function toQuery(params = {}) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.append(key, String(value))
    }
  })
  const query = search.toString()
  return query ? `?${query}` : ''
}

export const createOrder = (payload) => api.post('/orders', payload)

export const getOrders = (params = {}) => api.get(`/orders${toQuery(params)}`)

export const getOrder = (orderNo) => api.get(`/orders/${orderNo}`)

export const cancelOrder = (orderNo) => api.post(`/orders/${orderNo}/cancel`)

export const confirmOrder = (orderNo) => api.post(`/orders/${orderNo}/confirm`)

export const payOrder = (orderNo, payPassword) =>
  api.post(`/orders/${orderNo}/pay`, { payPassword })
