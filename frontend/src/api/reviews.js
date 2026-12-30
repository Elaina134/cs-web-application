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

export const getProductReviews = (productId, params = {}) =>
  api.get(`/products/${productId}/reviews${toQuery(params)}`)

export const createReview = (payload) => api.post('/reviews', payload)
