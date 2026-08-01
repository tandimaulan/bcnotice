const API_BASE = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/$/, '')

let authAdapter = null
let refreshPromise = null

export class ApiError extends Error {
  constructor(message, details = [], status = 0, code = '') {
    super(message)
    this.name = 'ApiError'
    this.details = details
    this.status = status
    this.code = code
  }
}

export function configureAuth(adapter) {
  authAdapter = adapter
}

function errorDetails(body) {
  if (Array.isArray(body?.details)) return body.details
  if (Array.isArray(body?.errors)) return body.errors
  if (body?.fields) {
    return Object.entries(body.fields).map(([key, value]) => `${key}: ${value}`)
  }
  return []
}

async function parseResponse(response, responseType) {
  if (response.status === 204) return null
  if (responseType === 'blob') return response.blob()
  const contentType = response.headers.get('content-type') ?? ''
  return contentType.includes('application/json')
    ? response.json().catch(() => ({}))
    : response.text().catch(() => '')
}

async function send(path, options, token) {
  const headers = new Headers(options.headers ?? {})
  if (token) headers.set('Authorization', `Bearer ${token}`)
  try {
    return await fetch(`${API_BASE}${path}`, { ...options, headers })
  } catch (error) {
    throw new ApiError(error.message || 'Backend tidak dapat dihubungi.')
  }
}

export async function request(
  path,
  { skipAuth = false, skipRefresh = false, responseType, ...options } = {},
) {
  const token = skipAuth ? null : authAdapter?.getAccessToken()
  let response = await send(path, options, token)

  if (response.status === 401 && !skipAuth && !skipRefresh && authAdapter) {
    refreshPromise ??= authAdapter.refresh().finally(() => {
      refreshPromise = null
    })
    const refreshed = await refreshPromise.catch(() => false)
    if (refreshed) {
      response = await send(path, options, authAdapter.getAccessToken())
    } else {
      authAdapter.clear()
    }
  }

  const body = await parseResponse(response, responseType)
  if (!response.ok) {
    const message =
      body?.error ??
      body?.message ??
      body?.detail ??
      `Permintaan gagal (${response.status}).`
    throw new ApiError(
      message,
      errorDetails(body),
      response.status,
      body?.code ?? '',
    )
  }
  return body
}

export const jsonOptions = (method, payload, options = {}) => ({
  ...options,
  method,
  headers: { ...options.headers, 'Content-Type': 'application/json' },
  body: JSON.stringify(payload),
})
