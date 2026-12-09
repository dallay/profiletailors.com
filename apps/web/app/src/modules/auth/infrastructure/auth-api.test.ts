import { describe, it, expect, vi, beforeEach } from 'vitest'
import i18n from '@shared/i18n'
import {
  fetchPublicCapabilities,
  login,
  register,
  requestPasswordReset,
  resetPassword,
  refreshSession,
  logoutSession,
  getCurrentUserProfile,
  resendVerification,
  createApiFetch,
  proxyImageUrl,
  resolveApiUrl,
  renameWorkspace,
  verifyEmail,
  getBffSession,
  logoutBffSession,
  buildBffLoginUrl,
  fetchWorkspaces,
  type AuthTokens,
  type CurrentUserProfile,
} from './auth-api'

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

function mockFetch(response: Response) {
  const fetchMock = vi.fn(() => response) as ReturnType<typeof vi.fn>
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

function fetchHeaders(fetchMock: ReturnType<typeof vi.fn>, callIndex = 0) {
  return fetchMock.mock.calls[callIndex]?.[1]?.headers as Record<string, string>
}

function mockImportMetaEnv(env: Record<string, string> = {}) {
  // Vite maps process.env to import.meta.env — use this for reliable mocking
  if (env.VITE_API_BASE_URL !== undefined) {
    process.env.VITE_API_BASE_URL = env.VITE_API_BASE_URL
  } else {
    delete process.env.VITE_API_BASE_URL
  }
}

// ---------------------------------------------------------------------------
// login
// ---------------------------------------------------------------------------

describe('login', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('returns auth tokens on successful login', async () => {
    const tokens: AuthTokens = {
      accessToken: 'access-123',
      tokenType: 'Bearer',
      expiresIn: 3600,
      principalId: '18f3c8ec-b5fd-5d86-ac83-465965479890',
      email: 'user@example.com',
      username: 'testuser',
      emailStatus: 'ACTIVE',
      workspaceId: null,
    }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(tokens), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await login({ email: 'user@example.com', password: 'password123' })

    expect(result).toEqual(tokens)
    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/auth/login',
      expect.objectContaining({
        method: 'POST',
        credentials: 'include',
        headers: expect.objectContaining({
          'Content-Type': 'application/json',
          Accept: 'application/vnd.api.v1+json',
        }),
        body: JSON.stringify({ email: 'user@example.com', password: 'password123' }),
      }),
    )
  })

  it('throws ApiError on login failure', async () => {
    mockFetch(
      new Response(JSON.stringify({ title: 'Unauthorized', detail: 'Invalid credentials' }), {
        status: 401,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await expect(login({ email: 'user@example.com', password: 'wrong' })).rejects.toMatchObject({
      title: 'Unauthorized',
      detail: 'Invalid credentials',
      status: 401,
    })
  })

  it('throws ApiError on server error', async () => {
    mockFetch(
      new Response(
        JSON.stringify({ title: 'Internal Server Error', detail: 'Something went wrong' }),
        {
          status: 500,
          headers: { 'Content-Type': 'application/json' },
        },
      ),
    )

    await expect(login({ email: 'user@example.com', password: 'password' })).rejects.toMatchObject({
      title: 'Internal Server Error',
      detail: 'Something went wrong',
      status: 500,
    })
  })

  it('preserves AI quota metadata from a non-OK JSON response', async () => {
    const resetAt = '2026-08-31T00:00:00.000Z'
    const upgradeOptions = ['Free 10/mo', 'Pro 100/mo', 'Team 500/mo']
    mockFetch(
      new Response(
        JSON.stringify({
          title: 'Too Many Requests',
          detail: 'Monthly AI generation limit reached.',
          resetAt,
          upgradeOptions,
        }),
        {
          status: 429,
          headers: { 'Content-Type': 'application/json' },
        },
      ),
    )

    await expect(
      login({ email: 'user@example.com', password: 'password123' }),
    ).rejects.toMatchObject({
      status: 429,
      resetAt,
      upgradeOptions,
    })
  })

  it('throws ApiError when server returns non-JSON error body', async () => {
    mockFetch(
      new Response('plain text error', {
        status: 400,
        headers: { 'Content-Type': 'text/plain' },
      }),
    )

    await expect(login({ email: 'user@example.com', password: 'password' })).rejects.toMatchObject({
      title: 'Request failed',
      detail: 'An unexpected error occurred.',
      status: 400,
    })
  })
})

describe('BFF authentication', () => {
  beforeEach(() => mockImportMetaEnv({ VITE_API_BASE_URL: '' }))

  it('loads the current-user session without sending a provider token', async () => {
    const fetchMock = mockFetch(
      new Response(JSON.stringify({ principalId: 'principal' }), { status: 200 }),
    )

    await getBffSession()

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/auth/me',
      expect.objectContaining({ credentials: 'include' }),
    )
    expect(fetchHeaders(fetchMock).Authorization).toBeUndefined()
  })

  it('adds a CSRF token to unsafe session requests', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'csrf-proof' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(null, { status: 204 }))
    vi.stubGlobal('fetch', fetchMock)

    await logoutBffSession()

    expect(fetchMock).toHaveBeenNthCalledWith(
      1,
      '/api/auth/csrf',
      expect.objectContaining({ credentials: 'include' }),
    )
    expect(fetchMock).toHaveBeenNthCalledWith(
      2,
      '/api/auth/logout',
      expect.objectContaining({
        method: 'POST',
        credentials: 'include',
        headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'csrf-proof' }),
      }),
    )
  })

  it('starts pt-app login with a safe local return destination', () => {
    expect(buildBffLoginUrl('/scheduler?view=week')).toBe(
      '/oauth2/authorization/pt-app?returnTo=%2Fscheduler%3Fview%3Dweek',
    )
    expect(buildBffLoginUrl('//attacker.example')).toBe('/oauth2/authorization/pt-app?returnTo=%2F')
    expect(buildBffLoginUrl('https://attacker.example')).toBe(
      '/oauth2/authorization/pt-app?returnTo=%2F',
    )
  })

  it('prefixes pt-app login with VITE_API_BASE_URL when configured', () => {
    mockImportMetaEnv({ VITE_API_BASE_URL: 'https://api.profiletailors.com' })

    expect(buildBffLoginUrl('/scheduler?view=week')).toBe(
      'https://api.profiletailors.com/oauth2/authorization/pt-app?returnTo=%2Fscheduler%3Fview%3Dweek',
    )
    expect(buildBffLoginUrl('//attacker.example')).toBe(
      'https://api.profiletailors.com/oauth2/authorization/pt-app?returnTo=%2F',
    )
  })
})

// ---------------------------------------------------------------------------
// register
// ---------------------------------------------------------------------------

describe('register', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('returns auth tokens on successful registration', async () => {
    const tokens: AuthTokens = {
      accessToken: 'access-456',
      tokenType: 'Bearer',
      expiresIn: 7200,
      principalId: 'c9199f5a-074c-5846-aed4-16f6eff2f72a',
      email: 'newuser@example.com',
      username: 'newuser',
      emailStatus: 'PENDING',
      workspaceId: null,
    }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(tokens), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await register({
      email: 'newuser@example.com',
      password: 'password123',
      confirmedAgeEligibility: true,
      acceptedTermsVersion: 'terms-v1.0.0',
    })

    expect(result).toEqual(tokens)
    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/auth/register',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({
          email: 'newuser@example.com',
          password: 'password123',
          confirmedAgeEligibility: true,
          acceptedTermsVersion: 'terms-v1.0.0',
        }),
      }),
    )
  })
})

// ---------------------------------------------------------------------------
// refreshSession
// ---------------------------------------------------------------------------

describe('refreshSession', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('returns auth tokens on successful refresh', async () => {
    const tokens: AuthTokens = {
      accessToken: 'access-refreshed',
      tokenType: 'Bearer',
      expiresIn: 3600,
      principalId: '18f3c8ec-b5fd-5d86-ac83-465965479890',
      email: 'user@example.com',
      username: null,
      emailStatus: 'ACTIVE',
      workspaceId: null,
    }
    mockFetch(
      new Response(JSON.stringify(tokens), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await refreshSession()

    expect(result).toEqual(tokens)
  })

  it('returns null on 401 (no active session)', async () => {
    mockFetch(new Response(null, { status: 401 }))

    const result = await refreshSession()

    expect(result).toBeNull()
  })

  it('re-throws non-401 errors', async () => {
    mockFetch(
      new Response(JSON.stringify({ title: 'Server Error', detail: 'Database error' }), {
        status: 500,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await expect(refreshSession()).rejects.toMatchObject({
      title: 'Server Error',
      detail: 'Database error',
      status: 500,
    })
  })
})

// ---------------------------------------------------------------------------
// logoutSession
// ---------------------------------------------------------------------------

describe('logoutSession', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('always resolves even on network error', async () => {
    mockFetch(new Response(null, { status: 500 }))

    // Should not throw
    await expect(logoutSession()).resolves.toBeUndefined()
  })

  it('resolves successfully on 204 No Content', async () => {
    mockFetch(new Response(null, { status: 204 }))

    await expect(logoutSession()).resolves.toBeUndefined()
  })
})

// ---------------------------------------------------------------------------
// getCurrentUserProfile
// ---------------------------------------------------------------------------

describe('getCurrentUserProfile', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('returns current user profile with authoritative email status', async () => {
    const profile: CurrentUserProfile = {
      principalId: '18f3c8ec-b5fd-5d86-ac83-465965479890',
      email: 'user@example.com',
      username: 'testuser',
      displayIdentity: 'testuser (user@example.com)',
      emailStatus: 'PENDING',
    }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(profile), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await getCurrentUserProfile('access-token-123')

    expect(result).toEqual(profile)
    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/auth/me',
      expect.objectContaining({
        method: 'GET',
        headers: expect.objectContaining({
          Authorization: 'Bearer access-token-123',
        }),
      }),
    )
  })

  it('throws ApiError on failure', async () => {
    mockFetch(
      new Response(JSON.stringify({ title: 'Unauthorized', detail: 'Invalid token' }), {
        status: 401,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await expect(getCurrentUserProfile('bad-token')).rejects.toMatchObject({
      title: 'Unauthorized',
      detail: 'Invalid token',
      status: 401,
    })
  })
})

// ---------------------------------------------------------------------------
// resendVerification
// ---------------------------------------------------------------------------

describe('resendVerification', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('posts the current email to the resend endpoint', async () => {
    const fetchMock = mockFetch(new Response(null, { status: 202 }))

    await expect(resendVerification('user@example.com')).resolves.toBeUndefined()

    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/auth/resend-verification',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ email: 'user@example.com' }),
      }),
    )
  })
})

// ---------------------------------------------------------------------------
// password recovery
// ---------------------------------------------------------------------------

describe('password recovery', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('requests a password reset with the selected locale and preserves empty 202', async () => {
    const fetchMock = mockFetch(new Response(null, { status: 202 }))

    i18n.global.locale.value = 'es'

    await expect(requestPasswordReset('user@example.com')).resolves.toBeUndefined()

    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/auth/forgot-password',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ email: 'user@example.com' }),
        headers: expect.objectContaining({
          Accept: 'application/vnd.api.v1+json',
          'Accept-Language': 'es',
        }),
      }),
    )
  })

  it('resets a password with an exact payload and preserves empty 204', async () => {
    const fetchMock = mockFetch(new Response(null, { status: 204 }))

    await expect(
      resetPassword({ token: 'opaque-capability', newPassword: 'NewPassword123!' }),
    ).resolves.toBeUndefined()

    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/auth/reset-password',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ token: 'opaque-capability', newPassword: 'NewPassword123!' }),
      }),
    )
  })

  it.each([
    [400, 'INVALID_PASSWORD_RESET_TOKEN'],
    [429, 'AUTH_RATE_LIMIT_EXCEEDED'],
    [503, 'PASSWORD_RECOVERY_DISABLED'],
  ])('preserves Problem Details status and code for %s', async (status, code) => {
    mockFetch(
      new Response(JSON.stringify({ title: 'Safe failure', detail: 'Safe detail', status, code }), {
        status,
        headers: { 'Content-Type': 'application/problem+json' },
      }),
    )

    await expect(
      resetPassword({ token: 'opaque-capability', newPassword: 'NewPassword123!' }),
    ).rejects.toMatchObject({ status, code, detail: 'Safe detail' })
  })
})

// ---------------------------------------------------------------------------
// createApiFetch
// ---------------------------------------------------------------------------

describe('createApiFetch', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('returns data on successful request', async () => {
    mockFetch(
      new Response(JSON.stringify({ id: '9c49a19d-1574-5e8c-9196-48c9bba55351', text: 'Hello' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const apiFetch = createApiFetch({
      getToken: () => 'access-token',
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    const result = await apiFetch('/api/posts/1')

    expect(result).toEqual({ id: '9c49a19d-1574-5e8c-9196-48c9bba55351', text: 'Hello' })
  })

  it('fetches and sends a CSRF token for unsafe raw requests', async () => {
    mockImportMetaEnv({ VITE_API_BASE_URL: '' })
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'csrf-proof' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'created' }), { status: 201 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'updated' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(null, { status: 204 }))
      .mockResolvedValueOnce(new Response(null, { status: 204 }))
    vi.stubGlobal('fetch', fetchMock)

    const apiFetchRaw = createApiFetch({
      getToken: () => 'access-token',
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    }).raw

    await apiFetchRaw('/api/templates', { method: 'POST' })
    await apiFetchRaw('/api/templates/template-1', { method: 'PATCH' })
    await apiFetchRaw('/api/templates/template-1', { method: 'DELETE' })

    expect(fetchMock).toHaveBeenNthCalledWith(
      1,
      '/api/auth/csrf',
      expect.objectContaining({ credentials: 'include' }),
    )

    expect(fetchMock).toHaveBeenNthCalledWith(
      2,
      '/api/templates',
      expect.objectContaining({
        method: 'POST',
        headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'csrf-proof' }),
      }),
    )
    expect(fetchMock).toHaveBeenNthCalledWith(
      3,
      '/api/templates/template-1',
      expect.objectContaining({
        method: 'PATCH',
        headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'csrf-proof' }),
      }),
    )
    expect(fetchMock).toHaveBeenNthCalledWith(
      4,
      '/api/templates/template-1',
      expect.objectContaining({
        method: 'DELETE',
        headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'csrf-proof' }),
      }),
    )
    await logoutBffSession()
  })

  it('includes batch target outcomes in errors from all-failed responses', async () => {
    const outcomes = [
      {
        socialAccountId: 'b0837209-7042-5a29-bddf-5020da6580db',
        status: 'FAILED',
        errorCode: 'INVALID_CONTENT',
      },
    ]
    mockFetch(
      new Response(
        JSON.stringify({
          title: 'Batch failed',
          detail: 'Every target failed.',
          results: outcomes,
        }),
        {
          status: 400,
          headers: { 'Content-Type': 'application/json' },
        },
      ),
    )
    const apiFetch = createApiFetch({
      getToken: () => 'access-token',
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    await expect(apiFetch('/api/publishing/publications/batch')).rejects.toMatchObject({
      status: 400,
      results: outcomes,
    })
  })

  it('retries once after successful token refresh on 401', async () => {
    let callCount = 0
    const fetchMock = vi.fn(() => {
      callCount++
      if (callCount === 1) {
        return Promise.resolve(new Response(null, { status: 401 }))
      }
      return Promise.resolve(
        new Response(
          JSON.stringify({ id: '9c49a19d-1574-5e8c-9196-48c9bba55351', text: 'Hello' }),
          {
            status: 200,
            headers: { 'Content-Type': 'application/json' },
          },
        ),
      )
    })
    vi.stubGlobal('fetch', fetchMock)

    const onUnauthenticated = vi.fn()
    const apiFetch = createApiFetch({
      getToken: () => 'expired-token',
      onRefresh: async () => 'new-access-token',
      onUnauthenticated,
    })

    const result = await apiFetch('/api/posts/1')

    expect(result).toEqual({ id: '9c49a19d-1574-5e8c-9196-48c9bba55351', text: 'Hello' })
    expect(callCount).toBe(2)
    // First call should have used the old token
    expect(fetchMock).toHaveBeenNthCalledWith(
      1,
      'http://localhost:7638/api/posts/1',
      expect.objectContaining({
        headers: expect.objectContaining({ Authorization: 'Bearer expired-token' }),
      }),
    )
    // Second call should have used the new token
    expect(fetchMock).toHaveBeenNthCalledWith(
      2,
      'http://localhost:7638/api/posts/1',
      expect.objectContaining({
        headers: expect.objectContaining({ Authorization: 'Bearer new-access-token' }),
      }),
    )
    expect(onUnauthenticated).not.toHaveBeenCalled()
  })

  it('calls onUnauthenticated and re-throws when refresh returns null on 401', async () => {
    mockFetch(new Response(null, { status: 401 }))

    const onUnauthenticated = vi.fn()
    const apiFetch = createApiFetch({
      getToken: () => 'expired-token',
      onRefresh: async () => null,
      onUnauthenticated,
    })

    await expect(apiFetch('/api/posts/1')).rejects.toMatchObject({
      title: 'Request failed',
      detail: 'An unexpected error occurred.',
      status: 401,
    })
    expect(onUnauthenticated).toHaveBeenCalledOnce()
  })

  it('calls onUnauthenticated and propagates refresh errors when token refresh rejects', async () => {
    mockFetch(new Response(null, { status: 401 }))

    const refreshError = new Error('refresh failed')
    const onUnauthenticated = vi.fn()
    const apiFetch = createApiFetch({
      getToken: () => 'expired-token',
      onRefresh: async () => {
        throw refreshError
      },
      onUnauthenticated,
    })

    await expect(apiFetch('/api/posts/1')).rejects.toBe(refreshError)
    expect(onUnauthenticated).toHaveBeenCalledOnce()
  })

  it('calls onUnauthenticated and propagates retry failure when retried request fails with 401', async () => {
    mockFetch(
      new Response(null, {
        status: 401,
        statusText: 'Unauthorized',
      }),
    )

    const onUnauthenticated = vi.fn()
    const apiFetch = createApiFetch({
      getToken: () => 'expired-token',
      onRefresh: async () => 'new-access-token',
      onUnauthenticated,
    })

    await expect(apiFetch('/api/posts/1')).rejects.toMatchObject({
      status: 401,
    })
    expect(onUnauthenticated).toHaveBeenCalledOnce()
  })

  it('re-throws non-401 errors without refresh attempt', async () => {
    mockFetch(
      new Response(JSON.stringify({ title: 'Forbidden', detail: 'Access denied' }), {
        status: 403,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const onRefresh = vi.fn()
    const apiFetch = createApiFetch({
      getToken: () => 'access-token',
      onRefresh,
      onUnauthenticated: vi.fn(),
    })

    await expect(apiFetch('/api/posts/1')).rejects.toMatchObject({
      title: 'Forbidden',
      detail: 'Access denied',
      status: 403,
    })
    expect(onRefresh).not.toHaveBeenCalled()
  })

  it('injects workspace header for workspace-scoped requests', async () => {
    const fetchMock = mockFetch(
      new Response(JSON.stringify({ ok: true }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const apiFetch = createApiFetch({
      getToken: () => 'token',
      getWorkspaceId: () => 'a219727d-019f-544c-95f9-ac30f00cc8b2',
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    await apiFetch('/api/publishing/channels', { workspaceScoped: true })

    expect(fetchHeaders(fetchMock)['X-Workspace-Id']).toBe('a219727d-019f-544c-95f9-ac30f00cc8b2')
  })

  it('prevents workspace-scoped requests when workspace is missing', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    const apiFetch = createApiFetch({
      getToken: () => 'token',
      getWorkspaceId: () => null,
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    await expect(
      apiFetch('/api/publishing/channels', { workspaceScoped: true }),
    ).rejects.toMatchObject({
      title: 'Workspace context required',
      detail: 'Workspace context is required for this request.',
      status: 400,
    })
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('does not require workspace for non-workspace requests', async () => {
    const fetchMock = mockFetch(
      new Response(JSON.stringify({ ok: true }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const apiFetch = createApiFetch({
      getToken: () => 'token',
      getWorkspaceId: () => null,
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    await apiFetch('/api/auth/me')

    expect(fetchMock).toHaveBeenCalledOnce()
    expect(fetchHeaders(fetchMock)['X-Workspace-Id']).toBeUndefined()
  })

  it('preserves workspace header after successful token refresh on 401', async () => {
    let callCount = 0
    const fetchMock = vi.fn(() => {
      callCount++
      if (callCount === 1) return Promise.resolve(new Response(null, { status: 401 }))
      return Promise.resolve(
        new Response(JSON.stringify({ ok: true }), {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        }),
      )
    })
    vi.stubGlobal('fetch', fetchMock)

    const apiFetch = createApiFetch({
      getToken: () => 'expired-token',
      getWorkspaceId: () => 'a219727d-019f-544c-95f9-ac30f00cc8b2',
      onRefresh: async () => 'new-token',
      onUnauthenticated: vi.fn(),
    })

    await apiFetch('/api/publishing/channels', { workspaceScoped: true })

    expect(fetchHeaders(fetchMock)['X-Workspace-Id']).toBe('a219727d-019f-544c-95f9-ac30f00cc8b2')
    expect(fetchHeaders(fetchMock, 1)['X-Workspace-Id']).toBe(
      'a219727d-019f-544c-95f9-ac30f00cc8b2',
    )
  })

  it('returns raw streaming responses with workspace and accept headers', async () => {
    const fetchMock = mockFetch(new Response('event: heartbeat\n\n', { status: 200 }))
    const apiFetch = createApiFetch({
      getToken: () => 'token',
      getWorkspaceId: () => 'a219727d-019f-544c-95f9-ac30f00cc8b2',
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    const response = await apiFetch.raw('/api/publishing/channels/events', {
      method: 'GET',
      headers: { Accept: 'text/event-stream' },
      workspaceScoped: true,
    })

    expect(response).toBeInstanceOf(Response)
    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/publishing/channels/events',
      expect.objectContaining({
        method: 'GET',
        headers: expect.objectContaining({
          Accept: 'text/event-stream',
          Authorization: 'Bearer token',
          'X-Workspace-Id': 'a219727d-019f-544c-95f9-ac30f00cc8b2',
        }),
      }),
    )
  })

  it('does not force application/json content type for FormData bodies', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'csrf-proof' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(null, { status: 204 }))
    vi.stubGlobal('fetch', fetchMock)
    const apiFetch = createApiFetch({
      getToken: () => 'token',
      getWorkspaceId: () => 'a219727d-019f-544c-95f9-ac30f00cc8b2',
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    const formData = new FormData()
    formData.append('file', new Blob(['abc'], { type: 'text/plain' }), 'sample.txt')

    await apiFetch.raw('/api/media/assets/8bdec504-2ed1-59e4-8a4a-c068789d03d2/upload', {
      method: 'POST',
      body: formData,
      workspaceScoped: true,
    })

    const headers = fetchHeaders(fetchMock, 1)
    expect(headers.Accept).toBe('application/vnd.api.v1+json')
    expect(headers.Authorization).toBe('Bearer token')
    expect(headers['X-Workspace-Id']).toBe('a219727d-019f-544c-95f9-ac30f00cc8b2')
    expect(headers['Content-Type']).toBeUndefined()
  })

  it('uses custom API base URL from environment', async () => {
    // Vite maps process.env to import.meta.env — use this to override
    const original = process.env.VITE_API_BASE_URL
    process.env.VITE_API_BASE_URL = 'https://api.example.com'

    const fetchMock = mockFetch(
      new Response(JSON.stringify({ id: '50bdee96-ac89-52cd-ae8d-7d10b6ced2d3' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const apiFetch = createApiFetch({
      getToken: () => 'token',
      onRefresh: async () => null,
      onUnauthenticated: vi.fn(),
    })

    await apiFetch('/api/test')

    expect(fetchMock).toHaveBeenCalledWith('https://api.example.com/api/test', expect.any(Object))

    // Restore
    if (original === undefined) {
      delete process.env.VITE_API_BASE_URL
    } else {
      process.env.VITE_API_BASE_URL = original
    }
  })
})

// ---------------------------------------------------------------------------
// resolveApiUrl
// ---------------------------------------------------------------------------

describe('resolveApiUrl', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('prepends the default API base URL to an absolute path', () => {
    delete process.env.VITE_API_BASE_URL
    expect(resolveApiUrl('/api/media/assets/abc')).toBe(
      'http://localhost:7638/api/media/assets/abc',
    )
  })

  it('returns the path unchanged when it does not start with /', () => {
    delete process.env.VITE_API_BASE_URL
    expect(resolveApiUrl('https://cdn.example.com/image.jpg')).toBe(
      'https://cdn.example.com/image.jpg',
    )
  })

  it('prepends a custom API base URL configured via env', () => {
    process.env.VITE_API_BASE_URL = 'https://api.staging.example.com'
    expect(resolveApiUrl('/api/media/assets/xyz')).toBe(
      'https://api.staging.example.com/api/media/assets/xyz',
    )
    delete process.env.VITE_API_BASE_URL
  })

  it('returns the path as-is when API base is empty string (same-origin)', () => {
    process.env.VITE_API_BASE_URL = ''
    // resolveApiBaseUrl() returns '' → apiBase is falsy → returns path unchanged
    expect(resolveApiUrl('/api/media/assets/abc')).toBe('/api/media/assets/abc')
    delete process.env.VITE_API_BASE_URL
  })
})

// ---------------------------------------------------------------------------
// login — Zod validation
// ---------------------------------------------------------------------------

describe('login — Zod validation', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('trims and lowercases the email before sending', async () => {
    const tokens = {
      accessToken: 'tok',
      tokenType: 'Bearer',
      expiresIn: 3600,
      principalId: 'cd66b912-3c45-5953-aaa7-bcee5538805c',
      email: 'user@example.com',
      username: null,
      emailStatus: 'ACTIVE',
      workspaceId: null,
    }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(tokens), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await login({ email: '  User@Example.COM  ', password: 'secret123' })

    const sentBody = JSON.parse(
      (fetchMock.mock.calls[0]?.[1] as RequestInit | undefined)?.body as string,
    )
    expect(sentBody.email).toBe('user@example.com')
    expect(sentBody.password).toBe('secret123')
  })

  it('trims whitespace from the password before sending', async () => {
    const tokens = {
      accessToken: 'tok',
      tokenType: 'Bearer',
      expiresIn: 3600,
      principalId: 'cd66b912-3c45-5953-aaa7-bcee5538805c',
      email: 'user@example.com',
      username: null,
      emailStatus: 'ACTIVE',
      workspaceId: null,
    }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(tokens), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await login({ email: 'user@example.com', password: '  mypassword  ' })

    const sentBody = JSON.parse(
      (fetchMock.mock.calls[0]?.[1] as RequestInit | undefined)?.body as string,
    )
    expect(sentBody.password).toBe('mypassword')
  })

  it('rejects invalid email format before making a fetch call', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    await expect(login({ email: 'not-an-email', password: 'secret' })).rejects.toThrow()

    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('rejects blank password before making a fetch call', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    await expect(login({ email: 'user@example.com', password: '   ' })).rejects.toThrow()

    expect(fetchMock).not.toHaveBeenCalled()
  })
})

// ---------------------------------------------------------------------------
// register — Zod validation
// ---------------------------------------------------------------------------

describe('register — Zod validation', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('trims and lowercases the email before sending', async () => {
    const tokens = {
      accessToken: 'tok',
      tokenType: 'Bearer',
      expiresIn: 3600,
      principalId: 'cd66b912-3c45-5953-aaa7-bcee5538805c',
      email: 'newuser@example.com',
      username: null,
      emailStatus: 'PENDING',
      workspaceId: null,
    }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(tokens), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await register({
      email: '  NewUser@Example.COM  ',
      password: 'password123',
      confirmedAgeEligibility: true,
      acceptedTermsVersion: 'terms-v1.0.0',
    })

    const sentBody = JSON.parse(
      (fetchMock.mock.calls[0]?.[1] as RequestInit | undefined)?.body as string,
    )
    expect(sentBody.email).toBe('newuser@example.com')
  })

  it('rejects invalid email format before making a fetch call', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    await expect(
      register({
        email: 'bad@@email',
        password: 'password',
        confirmedAgeEligibility: true,
        acceptedTermsVersion: 'terms-v1.0.0',
      }),
    ).rejects.toThrow()

    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('rejects blank password before making a fetch call', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    await expect(
      register({
        email: 'user@example.com',
        password: '   ',
        confirmedAgeEligibility: true,
        acceptedTermsVersion: 'terms-v1.0.0',
      }),
    ).rejects.toThrow()

    expect(fetchMock).not.toHaveBeenCalled()
  })
})

// ---------------------------------------------------------------------------
// renameWorkspace — Zod validation
// ---------------------------------------------------------------------------

describe('renameWorkspace', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('trims the workspace name before sending', async () => {
    const fetchMock = mockFetch(
      new Response(
        JSON.stringify({ workspaceId: '11111111-1111-4111-8111-111111111111', name: 'My Studio' }),
        {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        },
      ),
    )

    await renameWorkspace('  My Studio  ', 'access-token', '11111111-1111-4111-8111-111111111111')

    const sentBody = JSON.parse(
      (fetchMock.mock.calls[0]?.[1] as RequestInit | undefined)?.body as string,
    )
    expect(sentBody.name).toBe('My Studio')
  })

  it('rejects blank workspace name before making a fetch call', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    await expect(
      renameWorkspace('   ', 'access-token', '11111111-1111-4111-8111-111111111111'),
    ).rejects.toThrow()

    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('rejects workspace name longer than 255 characters', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    await expect(
      renameWorkspace('a'.repeat(256), 'access-token', '11111111-1111-4111-8111-111111111111'),
    ).rejects.toThrow()

    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('sends the workspace id as a header', async () => {
    const fetchMock = mockFetch(
      new Response(
        JSON.stringify({ workspaceId: '11111111-1111-4111-8111-111111111111', name: 'Studio' }),
        {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        },
      ),
    )

    await renameWorkspace('Studio', 'access-token', '11111111-1111-4111-8111-111111111111')

    expect(fetchHeaders(fetchMock)['X-Workspace-Id']).toBe('11111111-1111-4111-8111-111111111111')
  })
})

// ---------------------------------------------------------------------------
// verifyEmail
// ---------------------------------------------------------------------------

describe('verifyEmail', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('posts the token to the verify-email endpoint and returns issued auth tokens', async () => {
    const tokens: AuthTokens = {
      accessToken: 'access-verified',
      tokenType: 'Bearer',
      expiresIn: 3600,
      principalId: '18f3c8ec-b5fd-5d86-ac83-465965479890',
      email: 'verified@example.com',
      username: 'verified-user',
      emailStatus: 'VERIFIED',
      workspaceId: '11111111-1111-4111-8111-111111111111',
    }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(tokens), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await verifyEmail('token-123')

    expect(result).toEqual(tokens)
    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/auth/verify-email',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ token: 'token-123' }),
      }),
    )
  })
})

// ---------------------------------------------------------------------------
// fetchPublicCapabilities
// ---------------------------------------------------------------------------

describe('fetchPublicCapabilities', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('returns PublicCapabilitiesResponse when server returns 200 with registration enabled', async () => {
    const capabilities = { registrationEnabled: true, passwordRecoveryEnabled: true }
    const fetchMock = mockFetch(
      new Response(JSON.stringify(capabilities), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await fetchPublicCapabilities()

    expect(result).toEqual(capabilities)
    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/capabilities/public',
      expect.objectContaining({
        method: 'GET',
        credentials: 'include',
        headers: expect.objectContaining({
          Accept: 'application/vnd.api.v1+json',
        }),
      }),
    )
  })

  it('returns PublicCapabilitiesResponse when server returns 200 with registration disabled', async () => {
    const capabilities = { registrationEnabled: false, passwordRecoveryEnabled: false }
    mockFetch(
      new Response(JSON.stringify(capabilities), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await fetchPublicCapabilities()

    expect(result).toEqual(capabilities)
    expect(result.registrationEnabled).toBe(false)
  })

  it('throws ApiError on network failure', async () => {
    mockFetch(
      new Response(JSON.stringify({ title: 'Service Unavailable', detail: 'Backend is down' }), {
        status: 503,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await expect(fetchPublicCapabilities()).rejects.toMatchObject({
      title: 'Service Unavailable',
      status: 503,
    })
  })
})

describe('fetchWorkspaces', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('requests workspaces with cookies and no Authorization header when no token is given', async () => {
    const workspaces = [
      {
        workspaceId: '11111111-1111-4111-8111-111111111111',
        name: 'Studio',
        role: 'OWNER',
        icon: null,
      },
    ]
    const fetchMock = mockFetch(
      new Response(JSON.stringify(workspaces), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const result = await fetchWorkspaces()

    expect(result).toEqual(workspaces)
    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:7638/api/tenancy/workspaces',
      expect.objectContaining({
        method: 'GET',
        credentials: 'include',
      }),
    )
    expect(fetchHeaders(fetchMock).Authorization).toBeUndefined()
  })

  it('sends a bearer Authorization header when a token is given', async () => {
    const fetchMock = mockFetch(
      new Response(JSON.stringify([]), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await fetchWorkspaces('access-token')

    expect(fetchHeaders(fetchMock).Authorization).toBe('Bearer access-token')
  })
})

describe('createWorkspace', () => {
  it('acquires a CSRF token and posts to /api/tenancy/workspaces with X-CSRF-TOKEN', async () => {
    vi.resetModules()
    const { createWorkspace } = await import('./auth-api')

    const created = {
      workspaceId: 'e6ff7f1f-08ce-47e7-b6bd-6af25a207d05',
      name: 'Growth Team',
      role: 'OWNER',
      icon: null,
    }
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(
        new Response(JSON.stringify({ token: 'csrf-tok-123' }), {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        }),
      )
      .mockResolvedValueOnce(
        new Response(JSON.stringify(created), {
          status: 201,
          headers: { 'Content-Type': 'application/json' },
        }),
      )
    vi.stubGlobal('fetch', fetchMock)

    const result = await createWorkspace('  Growth Team  ')

    expect(result).toEqual(created)
    expect(fetchMock).toHaveBeenNthCalledWith(
      1,
      'http://localhost:7638/api/auth/csrf',
      expect.objectContaining({ credentials: 'include' }),
    )
    expect(fetchMock).toHaveBeenNthCalledWith(
      2,
      'http://localhost:7638/api/tenancy/workspaces',
      expect.objectContaining({
        method: 'POST',
        credentials: 'include',
        body: JSON.stringify({ name: 'Growth Team' }),
      }),
    )
    expect(fetchHeaders(fetchMock, 1)['X-CSRF-TOKEN']).toBe('csrf-tok-123')
  })

  it('uses bearer authentication without starting a BFF session', async () => {
    vi.resetModules()
    const { createWorkspace } = await import('./auth-api')
    const created = { workspaceId: 'ws-created', name: 'Team', role: 'OWNER', icon: null }
    const fetchMock = mockFetch(new Response(JSON.stringify(created), { status: 201 }))

    await expect(createWorkspace('Team', 'bearer-token')).resolves.toEqual(created)

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(fetchMock.mock.calls[0]?.[0]).toMatch(/\/api\/tenancy\/workspaces$/)
    expect(fetchHeaders(fetchMock).Authorization).toBe('Bearer bearer-token')
    expect(fetchHeaders(fetchMock)['X-CSRF-TOKEN']).toBeUndefined()
  })
})

// ---------------------------------------------------------------------------
// proxyImageUrl
// ---------------------------------------------------------------------------

describe('proxyImageUrl', () => {
  beforeEach(() => {
    mockImportMetaEnv({})
  })

  it('uses the media proxy path when the API base is same-origin', () => {
    process.env.VITE_API_BASE_URL = ''

    expect(proxyImageUrl('https://media.licdn.com/dms/image/v2/avatar.jpg')).toBe(
      '/api/media/proxy?url=https%3A%2F%2Fmedia.licdn.com%2Fdms%2Fimage%2Fv2%2Favatar.jpg',
    )
  })

  it('returns already proxied URLs unchanged in same-origin mode', () => {
    process.env.VITE_API_BASE_URL = ''

    expect(
      proxyImageUrl(
        'http://localhost:3000/api/media/proxy?url=https%3A%2F%2Fmedia.licdn.com%2Fa.jpg',
      ),
    ).toBe('http://localhost:3000/api/media/proxy?url=https%3A%2F%2Fmedia.licdn.com%2Fa.jpg')
  })

  it('uses the configured absolute API base for external images', () => {
    process.env.VITE_API_BASE_URL = 'https://api.example.com'

    expect(proxyImageUrl('https://media.licdn.com/dms/image/v2/avatar.jpg')).toBe(
      'https://api.example.com/api/media/proxy?url=https%3A%2F%2Fmedia.licdn.com%2Fdms%2Fimage%2Fv2%2Favatar.jpg',
    )
  })
})
