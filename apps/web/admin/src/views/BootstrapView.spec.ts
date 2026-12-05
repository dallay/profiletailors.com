import { enableAutoUnmount, flushPromises, mount } from '@vue/test-utils'
import { createI18n } from 'vue-i18n'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { messages } from '@/i18n'
import BootstrapView from '@/views/BootstrapView.vue'

enableAutoUnmount(afterEach)

describe('BootstrapView', () => {
  beforeEach(() => {
    window.sessionStorage.clear()
    window.history.replaceState(null, '', '/bootstrap#one-use-token')
  })

  it('clears the invitation fragment before fetching requirements and prompts for Keycloak login', async () => {
    const sequence: string[] = []
    const originalReplaceState = window.history.replaceState.bind(window.history)
    const historyReplace = vi
      .spyOn(window.history, 'replaceState')
      .mockImplementation((...args) => {
        sequence.push('fragment-clear')
        return originalReplaceState(...args)
      })
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: string) => {
        sequence.push('fetch')
        if (input.includes('/api/auth/onboarding-session')) {
          return Response.json({ active: false, registrationId: null, email: null })
        }
        return Response.json({ currentTermsVersion: 'terms-v1.0.0' })
      }),
    )

    const wrapper = mountBootstrap()
    await flushPromises()

    expect(sequence.indexOf('fragment-clear')).toBeLessThan(sequence.indexOf('fetch'))
    expect(window.location.hash).toBe('')
    expect(window.sessionStorage.getItem('pt.admin.bootstrap.token')).toBe('one-use-token')
    expect(wrapper.find('[data-testid="bootstrap-keycloak-login"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="bootstrap-password"]').exists()).toBe(false)
    historyReplace.mockRestore()
  })

  it('requires Terms acceptance and submits a stored invitation token after Keycloak sign-in', async () => {
    window.history.replaceState(null, '', '/bootstrap')
    window.sessionStorage.setItem('pt.admin.bootstrap.token', '  one-use-token  ')
    const fetchMock = vi.fn(async (input: string, _init?: RequestInit) => {
      if (input.includes('/api/bootstrap/requirements')) {
        return Response.json({ currentTermsVersion: 'terms-v1.0.0' })
      }
      if (input.includes('/api/auth/onboarding-session')) {
        return Response.json({
          active: true,
          registrationId: 'pt-admin',
          email: 'owner@profiletailors.com',
        })
      }
      if (input.includes('/api/auth/csrf')) {
        return Response.json({ token: 'csrf-token' })
      }
      return new Response(null, { status: 202 })
    })
    vi.stubGlobal('fetch', fetchMock)
    const wrapper = mountBootstrap()
    await flushPromises()

    expect(wrapper.get('[data-testid="bootstrap-verified-email"]').text()).toContain(
      'owner@profiletailors.com',
    )
    await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
    await flushPromises()
    expect(fetchMock).toHaveBeenCalledTimes(2)

    await wrapper.get('[data-testid="bootstrap-terms-accepted"]').setValue(true)
    await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
    await flushPromises()

    const completeCall = fetchMock.mock.calls.find(([url]) =>
      String(url).includes('/api/bootstrap/complete'),
    )
    const requestInit = completeCall?.[1]
    expect(JSON.parse(String(requestInit?.body))).toEqual({
      invitationToken: 'one-use-token',
      acceptedTermsVersion: 'terms-v1.0.0',
    })
    expect(wrapper.find('[data-testid="bootstrap-complete"]').exists()).toBe(true)
    expect(window.sessionStorage.getItem('pt.admin.bootstrap.token')).toBeNull()
  })

  it('keeps submission disabled when the requirements have no usable Terms version', async () => {
    window.history.replaceState(null, '', '/bootstrap')
    window.sessionStorage.setItem('pt.admin.bootstrap.token', 'one-use-token')
    const fetchMock = vi.fn(async (input: string) => {
      if (input.includes('/api/bootstrap/requirements')) {
        return Response.json({ currentTermsVersion: '' })
      }
      if (input.includes('/api/auth/onboarding-session')) {
        return Response.json({ active: true, email: 'owner@profiletailors.com' })
      }
      return Response.json({ token: 'csrf-token' })
    })
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mountBootstrap()
    await flushPromises()
    await wrapper.get('[data-testid="bootstrap-terms-accepted"]').setValue(true)

    expect(wrapper.get('button[type="submit"]').attributes('disabled')).toBeDefined()
    await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
    await flushPromises()
    expect(fetchMock).toHaveBeenCalledTimes(2)
  })

  it('shows recovery guidance instead of redirecting when session storage rejects the invitation', async () => {
    const storage = vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => {
      throw new DOMException('Storage unavailable', 'SecurityError')
    })
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: string) =>
        input.includes('/onboarding-session')
          ? Response.json({ active: false, email: null })
          : Response.json({ currentTermsVersion: 'terms-v1.0.0' }),
      ),
    )

    try {
      const wrapper = mountBootstrap()
      await flushPromises()
      await wrapper.get('[data-testid="bootstrap-keycloak-login"]').trigger('click')
      expect(wrapper.get('[data-testid="bootstrap-error"]').text()).toContain(
        'reopen your invitation link before signing in',
      )
    } finally {
      storage.mockRestore()
    }
  })

  it('shows recovery guidance without a claim form when the stored invitation cannot be read', async () => {
    window.history.replaceState(null, '', '/bootstrap')
    const storage = vi.spyOn(Storage.prototype, 'getItem').mockImplementation(() => {
      throw new DOMException('Storage unavailable', 'SecurityError')
    })
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: string) =>
        input.includes('/onboarding-session')
          ? Response.json({ active: true, email: 'owner@example.test' })
          : Response.json({ currentTermsVersion: 'terms-v1.0.0' }),
      ),
    )

    try {
      const wrapper = mountBootstrap()
      await flushPromises()

      expect(wrapper.get('[role="alert"]').text()).toContain(
        'reopen your invitation link before signing in',
      )
      expect(wrapper.find('[data-testid="bootstrap-form"]').exists()).toBe(false)
    } finally {
      storage.mockRestore()
    }
  })

  it('shows invitation guidance without a form or login action when no invitation token is present', async () => {
    window.history.replaceState(null, '', '/bootstrap')
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mountBootstrap()
    await flushPromises()

    expect(fetchMock).not.toHaveBeenCalled()
    expect(wrapper.find('[data-testid="bootstrap-missing-token"]').exists()).toBe(true)
    expect(wrapper.get('[role="alert"]').text()).toContain('one-use bootstrap invitation link')
    expect(wrapper.get('a[href="/login"]').text()).toContain('Go to Admin Sign In')
    expect(wrapper.find('[data-testid="bootstrap-form"]').exists()).toBe(false)
    expect(wrapper.find('button[type="submit"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="bootstrap-keycloak-login"]').exists()).toBe(false)
  })

  it('recovers when the invitation fragment is pasted into the same tab after landing without a token', async () => {
    window.history.replaceState(null, '', '/bootstrap')
    const fetchMock = vi.fn(async (input: string) => {
      if (input.includes('/api/bootstrap/requirements')) {
        return Response.json({ currentTermsVersion: 'terms-v1.0.0' })
      }
      return Response.json({
        active: true,
        registrationId: 'pt-admin',
        email: 'owner@profiletailors.com',
      })
    })
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mountBootstrap()
    await flushPromises()
    expect(wrapper.find('[data-testid="bootstrap-missing-token"]').exists()).toBe(true)

    window.location.hash = '#pasted-token'
    window.dispatchEvent(new HashChangeEvent('hashchange'))
    await flushPromises()

    expect(window.location.hash).toBe('')
    expect(window.sessionStorage.getItem('pt.admin.bootstrap.token')).toBe('pasted-token')
    expect(wrapper.find('[data-testid="bootstrap-missing-token"]').exists()).toBe(false)
    expect(wrapper.get('[data-testid="bootstrap-verified-email"]').text()).toContain(
      'owner@profiletailors.com',
    )
  })

  it('defers hash changes while a claim is pending and processes them after a failed claim', async () => {
    let resolveCompletion: ((response: Response) => void) | undefined
    const completionResponse = new Promise<Response>((resolve) => {
      resolveCompletion = resolve
    })
    const fetchMock = vi.fn(async (input: string) => {
      if (input.includes('/api/bootstrap/requirements')) {
        return Response.json({ currentTermsVersion: 'terms-v1.0.0' })
      }
      if (input.includes('/api/auth/onboarding-session')) {
        return Response.json({ active: true, email: 'owner@profiletailors.com' })
      }
      if (input.includes('/api/auth/csrf')) {
        return Response.json({ token: 'csrf-token' })
      }
      return completionResponse
    })
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mountBootstrap()
    await flushPromises()
    await wrapper.get('[data-testid="bootstrap-terms-accepted"]').setValue(true)
    await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
    await flushPromises()

    const hashChanged = new Promise<void>((resolve) => {
      window.addEventListener('hashchange', () => resolve(), { once: true })
    })
    window.location.hash = '#deferred-token'
    await hashChanged

    expect(window.location.hash).toBe('#deferred-token')
    expect(window.sessionStorage.getItem('pt.admin.bootstrap.token')).toBe('one-use-token')

    resolveCompletion?.(Response.json({ code: 'ONBOARDING_SIGN_IN_AGAIN' }, { status: 401 }))
    await flushPromises()

    expect(window.location.hash).toBe('')
    expect(window.sessionStorage.getItem('pt.admin.bootstrap.token')).toBe('deferred-token')
    expect(wrapper.get('[data-testid="bootstrap-error"]').text()).toContain(
      'Setup is complete. Sign in again',
    )

    const assign = vi.fn()
    vi.stubGlobal('location', { assign })
    try {
      await wrapper.get('[data-testid="bootstrap-keycloak-login"]').trigger('click')
      expect(assign).toHaveBeenCalledWith(expect.stringContaining('returnTo=%2F'))
    } finally {
      vi.unstubAllGlobals()
    }
  })

  it('does not consume a destination fragment after the view unmounts', async () => {
    let resolveCompletion: ((response: Response) => void) | undefined
    const completionResponse = new Promise<Response>((resolve) => {
      resolveCompletion = resolve
    })
    const fetchMock = vi.fn(async (input: string) => {
      if (input.includes('/api/bootstrap/requirements')) {
        return Response.json({ currentTermsVersion: 'terms-v1.0.0' })
      }
      if (input.includes('/api/auth/onboarding-session')) {
        return Response.json({ active: true, email: 'owner@profiletailors.com' })
      }
      if (input.includes('/api/auth/csrf')) {
        return Response.json({ token: 'csrf-token' })
      }
      return completionResponse
    })
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mountBootstrap()
    await flushPromises()
    await wrapper.get('[data-testid="bootstrap-terms-accepted"]').setValue(true)
    await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
    await flushPromises()

    wrapper.unmount()
    window.history.replaceState(null, '', '/login#help')
    resolveCompletion?.(Response.json({ code: 'BOOTSTRAP_UNAVAILABLE' }, { status: 400 }))
    await flushPromises()

    expect(window.location.pathname).toBe('/login')
    expect(window.location.hash).toBe('#help')
    expect(window.sessionStorage.getItem('pt.admin.bootstrap.token')).toBe('one-use-token')
  })

  it('preserves a newer stored invitation token after a successful claim', async () => {
    let resolveCompletion: ((response: Response) => void) | undefined
    const completionResponse = new Promise<Response>((resolve) => {
      resolveCompletion = resolve
    })
    const fetchMock = vi.fn(async (input: string) => {
      if (input.includes('/api/bootstrap/requirements')) {
        return Response.json({ currentTermsVersion: 'terms-v1.0.0' })
      }
      if (input.includes('/api/auth/onboarding-session')) {
        return Response.json({ active: true, email: 'owner@profiletailors.com' })
      }
      if (input.includes('/api/auth/csrf')) {
        return Response.json({ token: 'csrf-token' })
      }
      return completionResponse
    })
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mountBootstrap()
    await flushPromises()
    await wrapper.get('[data-testid="bootstrap-terms-accepted"]').setValue(true)
    await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
    await flushPromises()

    const hashChanged = new Promise<void>((resolve) => {
      window.addEventListener('hashchange', () => resolve(), { once: true })
    })
    window.location.hash = '#deferred-token'
    await hashChanged
    window.sessionStorage.setItem('pt.admin.bootstrap.token', 'newer-token')
    resolveCompletion?.(new Response(null, { status: 202 }))
    await flushPromises()

    expect(wrapper.find('[data-testid="bootstrap-complete"]').exists()).toBe(true)
    expect(window.location.hash).toBe('')
    expect(window.sessionStorage.getItem('pt.admin.bootstrap.token')).toBe('newer-token')
  })

  it.each([
    [400, 'BOOTSTRAP_UNAVAILABLE', 'Invitation unavailable', false],
    [401, null, 'Unable to complete setup', true],
    [401, 'ONBOARDING_SIGN_IN_AGAIN', 'Setup is complete. Sign in again', true],
  ])(
    'shows the claim error and recovery action for %s %s',
    async (status, code, message, showLogin) => {
      const fetchMock = vi.fn(async (input: string) => {
        if (input.includes('/api/bootstrap/requirements')) {
          return Response.json({ currentTermsVersion: 'terms-v1.0.0' })
        }
        if (input.includes('/api/auth/onboarding-session')) {
          return Response.json({
            active: true,
            registrationId: 'pt-admin',
            email: 'owner@profiletailors.com',
          })
        }
        if (input.includes('/api/auth/csrf')) {
          return Response.json({ token: 'csrf-token' })
        }
        return Response.json({ code }, { status })
      })
      vi.stubGlobal('fetch', fetchMock)
      const wrapper = mountBootstrap()
      await flushPromises()

      await wrapper.get('[data-testid="bootstrap-terms-accepted"]').setValue(true)
      await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
      await flushPromises()

      expect(wrapper.get('[data-testid="bootstrap-error"]').text()).toContain(message)
      expect(wrapper.find('[data-testid="bootstrap-keycloak-login"]').exists()).toBe(showLogin)
    },
  )
})

function mountBootstrap() {
  return mount(BootstrapView, {
    global: {
      plugins: [createI18n({ legacy: false, locale: 'en', messages })],
    },
  })
}
