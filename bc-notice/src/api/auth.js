import { jsonOptions, request } from './http'

export const login = (payload) =>
  request('/api/auth/login', jsonOptions('POST', payload, { skipAuth: true }))

export const refreshSession = (refreshToken) =>
  request(
    '/api/auth/refresh',
    jsonOptions(
      'POST',
      { refreshToken },
      { skipAuth: true, skipRefresh: true },
    ),
  )

export const logout = () => request('/api/auth/logout', { method: 'POST' })

export const getProfile = () => request('/api/profile')

export const updateProfile = (payload) =>
  request('/api/profile', jsonOptions('PUT', payload))

export const changePassword = (payload) =>
  request('/api/auth/change-password', jsonOptions('POST', payload))

export const forgotPassword = (email) =>
  request(
    '/api/auth/forgot-password',
    jsonOptions('POST', { email }, { skipAuth: true }),
  )

export const resetPassword = (payload) =>
  request(
    '/api/auth/reset-password',
    jsonOptions('POST', payload, { skipAuth: true }),
  )
