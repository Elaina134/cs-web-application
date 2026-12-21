import { api } from './http'

export const getCart = () => api.get('/cart')

export const addCartItem = (payload) => api.post('/cart/items', payload)

export const updateCartItem = (itemId, quantity) =>
  api.put(`/cart/items/${itemId}`, { quantity })

export const removeCartItem = (itemId) => api.delete(`/cart/items/${itemId}`)
