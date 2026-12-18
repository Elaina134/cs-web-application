const API_BASE = import.meta.env.VITE_API_BASE || '/api'

/**
 * 统一的 API 请求封装。
 *
 * - 使用浏览器 fetch，不引入 Axios。
 * - 自动携带 Session Cookie。
 * - 后端统一返回 { code, message, data }；code 为 0 表示成功。
 */
export class ApiError extends Error {
  constructor(status, message, payload) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.payload = payload
  }
}

export async function request(path, options = {}) {
  const { method = 'GET', body, headers = {}, ...rest } = options
  const isFormData = typeof FormData !== 'undefined' && body instanceof FormData

  const requestHeaders = { ...headers }
  if (body !== undefined && !isFormData) {
    requestHeaders['Content-Type'] = 'application/json'
  }

  const response = await fetch(`${API_BASE}${path}`, {
    method,
    credentials: 'include',
    headers: requestHeaders,
    body: body === undefined || isFormData ? body : JSON.stringify(body),
    ...rest
  })

  let payload = null
  const text = await response.text()
  if (text) {
    try {
      payload = JSON.parse(text)
    } catch {
      payload = text
    }
  }

  const businessError =
    payload && typeof payload === 'object' && 'code' in payload && payload.code !== 0

  if (!response.ok || businessError) {
    const message =
      (payload && typeof payload === 'object' && payload.message) ||
      `请求失败（HTTP ${response.status}）`
    throw new ApiError(response.status, message, payload)
  }

  return payload && typeof payload === 'object' && 'data' in payload ? payload.data : payload
}

export const api = {
  get: (path, options = {}) => request(path, { ...options, method: 'GET' }),
  post: (path, body, options = {}) => request(path, { ...options, method: 'POST', body }),
  put: (path, body, options = {}) => request(path, { ...options, method: 'PUT', body }),
  patch: (path, body, options = {}) => request(path, { ...options, method: 'PATCH', body }),
  delete: (path, options = {}) => request(path, { ...options, method: 'DELETE' })
}
