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

export const getAdminOrders = (params = {}) => api.get(`/admin/orders${toQuery(params)}`)

export const getAdminOrder = (orderNo) => api.get(`/admin/orders/${orderNo}`)

export const shipAdminOrder = (orderNo, payload) =>
  api.post(`/admin/orders/${orderNo}/ship`, payload)

export const cancelAdminOrder = (orderNo) =>
  api.post(`/admin/orders/${orderNo}/cancel`)
