import type { ApiErrorBody } from '../types/auth'

export class ApiError extends Error {
  readonly status: number
  readonly campos?: Record<string, string>

  constructor(status: number, body: ApiErrorBody) {
    super(body.mensagem)
    this.name = 'ApiError'
    this.status = status
    this.campos = body.campos
  }
}

type UnauthorizedListener = () => void
const unauthorizedListeners = new Set<UnauthorizedListener>()

export function subscribeToUnauthorized(listener: UnauthorizedListener) {
  unauthorizedListeners.add(listener)
  return () => unauthorizedListeners.delete(listener)
}

function csrfToken() {
  const cookie = document.cookie
    .split('; ')
    .find((entry) => entry.startsWith('XSRF-TOKEN='))

  return cookie ? decodeURIComponent(cookie.slice('XSRF-TOKEN='.length)) : null
}

type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'

async function request<T>(path: string, method: HttpMethod, body?: unknown): Promise<T> {
  const headers = new Headers()
  if (body !== undefined) headers.set('Content-Type', 'application/json')

  if (method !== 'GET') {
    const token = csrfToken()
    if (!token) {
      throw new ApiError(0, { mensagem: 'O token de segurança CSRF não está disponível.' })
    }
    headers.set('X-XSRF-TOKEN', token)
  }

  let response: Response
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers,
      credentials: 'include',
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, { mensagem: 'Não foi possível conectar ao servidor.' })
  }

  if (response.status === 204) return undefined as T

  let data: unknown
  try {
    data = await response.json()
  } catch {
    data = null
  }

  if (!response.ok) {
    const errorBody =
      typeof data === 'object' &&
      data !== null &&
      'mensagem' in data &&
      typeof data.mensagem === 'string'
        ? (data as ApiErrorBody)
        : { mensagem: 'Não foi possível concluir a solicitação.' }

    if (response.status === 401 && path !== '/auth/login') {
      unauthorizedListeners.forEach((listener) => listener())
    }

    throw new ApiError(response.status, errorBody)
  }

  return data as T
}

export const api = {
  get<T>(path: string) {
    return request<T>(path, 'GET')
  },
  post<T>(path: string, body?: unknown) {
    return request<T>(path, 'POST', body)
  },
  put<T>(path: string, body: unknown) {
    return request<T>(path, 'PUT', body)
  },
  patch<T>(path: string, body: unknown) {
    return request<T>(path, 'PATCH', body)
  },
  delete<T = void>(path: string) {
    return request<T>(path, 'DELETE')
  },
}
