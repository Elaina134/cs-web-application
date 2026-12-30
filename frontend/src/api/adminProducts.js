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

export const getAdminProducts = (params = {}) => api.get(`/admin/products${toQuery(params)}`)

export const getAdminProduct = (id) => api.get(`/admin/products/${id}`)

export const createAdminProduct = (payload) => api.post('/admin/products', payload)

export const updateAdminProduct = (id, payload) => api.put(`/admin/products/${id}`, payload)

export const deleteAdminProduct = (id) => api.delete(`/admin/products/${id}`)

export const updateAdminProductStatus = (id, status) =>
  api.patch(`/admin/products/${id}/status`, { status })

export const uploadProductImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return api.post('/admin/files/images', formData)
}
