import { describe, it, expect, vi, beforeEach } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '@modules/auth/infrastructure/auth.store'
import type { CurrentUserProfile } from '@modules/auth/infrastructure/auth-api'

const mockGetBffSession = vi.fn()

vi.mock('@modules/auth/infrastructure/auth-api', () => ({
  createApiFetch: () =>
    Object.assign(
      async function apiFetch<T>() {
        return {} as T
      },
      { raw: async () => new Response(null, { status: 204 }) },
    ),
  getBffSession: (...args: unknown[]) => mockGetBffSession(...args),
  logoutBffSession: vi.fn(),
  buildBffLoginUrl: (returnTo: string) =>
    `/oauth2/authorization/pt-app?returnTo=${encodeURIComponent(returnTo)}`,
  register: vi.fn(),
  fetchPublicCapabilities: vi.fn(),
}))

const mockPublicCapabilitiesLoad = vi.fn()

vi.mock('@modules/auth/infrastructure/public-capabilities.store', () => ({
  usePublicCapabilitiesStore: () => ({
    load: mockPublicCapabilitiesLoad,
    registrationEnabled: false,
    capabilityChecked: true,
  }),
}))

const fakeProfile: CurrentUserProfile = {
  principalId: '18f3c8ec-b5fd-5d86-ac83-465965479890',
  email: 'user@example.com',
  username: 'testuser',
  emailStatus: 'VERIFIED',
}

describe('router real guard navigation', { timeout: 15000 }, () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    mockGetBffSession.mockReset()
    vi.resetModules()
  })

  it('redirects unreachable session from requiresAuth to /offline instead of /login', async () => {
    mockGetBffSession.mockRejectedValue(new TypeError('Failed to fetch'))
    const { default: router } = await import('./index')

    await router.push('/scheduler/calendar/week')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/offline')
    expect(router.currentRoute.value.query.redirect).toBe('/scheduler/calendar/week')
  })

  it('redirects unauthenticated user from canonical scheduler route to /login', async () => {
    mockGetBffSession.mockRejectedValue({ status: 401 })
    const { default: router } = await import('./index')

    await router.push('/scheduler/calendar/week')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/login')
    expect(router.currentRoute.value.query.redirect).toBe('/scheduler/calendar/week')
  })

  it('redirects authenticated user away from /login to /', async () => {
    mockGetBffSession.mockResolvedValue(fakeProfile)
    const { default: router } = await import('./index')
    const auth = useAuthStore()
    await auth.hydrateSession()

    await router.push('/login')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/')
  })

  it('redirects an authenticated user away from guest-only forgot password', async () => {
    mockGetBffSession.mockResolvedValue(fakeProfile)
    const { default: router } = await import('./index')

    await router.push('/forgot-password')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/')
  })

  it('allows an authenticated user to open reset password with its capability', async () => {
    mockGetBffSession.mockRejectedValue({ status: 401 })
    const { default: router } = await import('./index')

    await router.push('/reset-password?token=opaque-capability')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/reset-password')
    expect(router.currentRoute.value.query.token).toBe('opaque-capability')
  })

  it('redirects unauthenticated user from the relocated /media route to /login', async () => {
    mockGetBffSession.mockRejectedValue({ status: 401 })
    const { default: router } = await import('./index')

    await router.push('/media')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/login')
    expect(router.currentRoute.value.query.redirect).toBe('/media')
  })

  it('preserves /register so the route can render its fail-closed state in place', async () => {
    mockGetBffSession.mockRejectedValue({ status: 401 })
    const { default: router } = await import('./index')

    await router.push('/register?email=user@example.com')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/register')
    expect(router.currentRoute.value.query.email).toBe('user@example.com')
    expect(mockPublicCapabilitiesLoad).not.toHaveBeenCalled()
  })

  it('allows navigation to /register when registration is enabled', async () => {
    mockGetBffSession.mockRejectedValue({ status: 401 })
    mockPublicCapabilitiesLoad.mockResolvedValue(undefined)
    vi.doMock('@modules/auth/infrastructure/public-capabilities.store', () => ({
      usePublicCapabilitiesStore: () => ({
        load: mockPublicCapabilitiesLoad,
        registrationEnabled: true,
        capabilityChecked: true,
      }),
    }))
    vi.resetModules()
    const { default: router } = await import('./index')

    await router.push('/register')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/register')
  })

  it('redirects unauthenticated user from an unknown route to /login', async () => {
    mockGetBffSession.mockRejectedValue({ status: 401 })
    const { default: router } = await import('./index')

    await router.push('/oauth2/authorization/pt-app?returnTo=%2Fsettings')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/login')
  })

  it('redirects authenticated user from an unknown route to /', async () => {
    mockGetBffSession.mockResolvedValue(fakeProfile)
    const { default: router } = await import('./index')

    await router.push('/non-existent-path')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/')
  })
})
