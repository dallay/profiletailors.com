import { flushPromises, mount } from '@vue/test-utils'
import { createI18n } from 'vue-i18n'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { messages } from '@/i18n'
import BootstrapView from '@/views/BootstrapView.vue'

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
    expect(wrapper.find('[data-testid="bootstrap-keycloak-login"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="bootstrap-password"]').exists()).toBe(false)
    historyReplace.mockRestore()
  })

  it('requires Terms acceptance and submits Keycloak claim-by-token bootstrap without password', async () => {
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

  it('shows unavailable message when bootstrap completion rejects the token', async () => {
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
      return Response.json(
        { code: 'BOOTSTRAP_UNAVAILABLE' },
        { status: 400, statusText: 'Bad Request' },
      )
    })
    vi.stubGlobal('fetch', fetchMock)
    const wrapper = mountBootstrap()
    await flushPromises()

    await wrapper.get('[data-testid="bootstrap-terms-accepted"]').setValue(true)
    await wrapper.get('[data-testid="bootstrap-form"]').trigger('submit')
    await flushPromises()

    expect(wrapper.get('[data-testid="bootstrap-error"]').text()).toContain(
      'Invitation unavailable',
    )
  })
})

function mountBootstrap() {
  return mount(BootstrapView, {
    global: {
      plugins: [createI18n({ legacy: false, locale: 'en', messages })],
    },
  })
}
