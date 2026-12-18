import { api } from './http'

export const register = (payload) => api.post('/auth/register', payload)

export const login = (payload) => api.post('/auth/login', payload)

export const logout = () => api.post('/auth/logout')

export const getCurrentUser = () => api.get('/auth/me')

export const updateProfile = (payload) => api.put('/users/me', payload)

export const changePassword = (payload) => api.put('/users/me/password', payload)
