import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createI18n } from 'vue-i18n'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import LoginView from '@/views/LoginView.vue'
import { messages } from '@/i18n'
import { useAdminAuthStore } from '@/stores/auth.store'

const query = vi.hoisted(() => ({ redirect: '/waitlist', error: undefined as string | undefined }))
vi.mock('vue-router', () => ({
  useRoute: () => ({ query }),
}))

describe('LoginView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    query.error = undefined
  })

  it('starts the admin BFF login with the requested return route', async () => {
    const authStore = useAdminAuthStore()
    const signIn = vi.fn()
    authStore.signIn = signIn
    const wrapper = mountLogin()

    await wrapper.get('[data-testid="admin-login-button"]').trigger('click')

    expect(signIn).toHaveBeenCalledWith('/waitlist')
    expect(wrapper.find('input[type="password"]').exists()).toBe(false)
    expect(wrapper.find('[role="alert"]').exists()).toBe(false)
  })

  it('shows the localized message for an invalid identity', () => {
    query.error = 'invalid_oidc_identity'

    expect(mountLogin('es').get('[role="alert"]').text()).toContain(
      'No pudimos verificar tu cuenta.',
    )
  })

  it('uses generic copy for unrecognized failure details', () => {
    query.error = 'Unexpected exception details'

    expect(mountLogin().get('[role="alert"]').text()).toBe('Unable to sign in. Please try again.')
  })
})

function mountLogin(locale = 'en') {
  return mount(LoginView, {
    global: {
      plugins: [createI18n({ legacy: false, locale, messages })],
    },
  })
}
