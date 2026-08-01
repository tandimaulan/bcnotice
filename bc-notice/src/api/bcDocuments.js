import { ApiError, jsonOptions, request } from './http'

export { ApiError as BcApiError }

export function listBcDocuments(codes, query = '') {
  const params = new URLSearchParams()
  codes.forEach((code) => params.append('kode', code))
  if (query.trim()) params.set('query', query.trim())
  return request(`/api/bc?${params}`)
}

export function getBcDocument(bcCode, id) {
  return request(`/api/bc/${encodeURIComponent(bcCode)}/${id}`)
}

export function deleteBcDocument(bcCode, id) {
  return request(`/api/bc/${encodeURIComponent(bcCode)}/${id}`, {
    method: 'DELETE',
  })
}

export function getBcDocumentStatus(bcCode, id) {
  return request(`/api/bc/${encodeURIComponent(bcCode)}/${id}/status`)
}

export async function downloadBcDocumentPdf(bcCode, id) {
  return request(`/api/bc/${encodeURIComponent(bcCode)}/${id}/pdf`, {
    responseType: 'blob',
  })
}

export async function saveBcDocument(
  bcCode,
  payload,
  { id, final = false } = {},
) {
  if (id != null) {
    const suffix = final ? '/final' : ''
    return request(
      `/api/bc/${encodeURIComponent(bcCode)}/${id}${suffix}`,
      jsonOptions('PUT', payload),
    )
  }
  const action = final ? 'final' : 'submit'
  return request(
    `/api/bc/${encodeURIComponent(bcCode)}/${action}`,
    jsonOptions('POST', payload),
  )
}

export const submitBcDocument = saveBcDocument
