import { afterEach, describe, expect, it, vi } from 'vitest'
import { resolveApiBaseUrl, resolveApiUrl } from './api'

describe('API URL resolution', () => {
  afterEach(() => {
    vi.unstubAllEnvs()
  })

  it('uses the same-origin proxy when the API base URL is blank in development', () => {
    vi.stubEnv('DEV', true)
    vi.stubEnv('VITE_API_BASE_URL', '')

    expect(resolveApiBaseUrl()).toBe('')
    expect(resolveApiUrl('/oauth2/authorization/pt-admin')).toBe('/oauth2/authorization/pt-admin')
  })

  it('uses the same-origin proxy when the API base URL is unset in development', () => {
    vi.stubEnv('DEV', true)
    vi.stubEnv('VITE_API_BASE_URL', undefined)

    expect(resolveApiBaseUrl()).toBe('')
    expect(resolveApiUrl('/oauth2/authorization/pt-admin')).toBe('/oauth2/authorization/pt-admin')
  })

  it('keeps the localhost fallback outside development when the API base URL is blank', () => {
    vi.stubEnv('DEV', false)
    vi.stubEnv('VITE_API_BASE_URL', '')

    expect(resolveApiBaseUrl()).toBe('http://localhost:7638')
  })
})
