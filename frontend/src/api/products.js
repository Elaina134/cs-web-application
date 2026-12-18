import { api } from './http'

export const getCategories = () => api.get('/categories')

export const getProducts = (params = {}) => {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.append(key, String(value))
    }
  })
  const query = search.toString()
  return api.get(`/products${query ? `?${query}` : ''}`)
}

export const getProduct = (id) => api.get(`/products/${id}`)
