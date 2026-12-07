import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { reactive, nextTick } from 'vue'
import { mount, type VueWrapper } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import SidebarAccountSection from './SidebarAccountSection.vue'

const routeState = reactive({ path: '/', fullPath: '/' })
vi.mock('vue-router', () => ({
  useRoute: () => routeState,
  useRouter: () => ({ push: vi.fn(), replace: vi.fn() }),
}))

vi.mock('vue-i18n', () => ({
  createI18n: () => ({
    global: {
      locale: { value: 'en' },
    },
  }),
  useI18n: () => ({ t: (key: string) => key }),
}))

vi.mock('@profiletailors/vue-ui', async (importOriginal) => {
  const actual = await importOriginal<typeof import('@profiletailors/vue-ui')>()
  return {
    ...actual,
    VersionBadge: {
      name: 'VersionBadge',
      template: '<div data-testid="version-badge">v0.3.23</div>',
    },
  }
})

const user = {
  displayName: 'Yuniel A.',
  email: 'yuniel@example.com',
  initials: 'YA',
  isRefreshing: false,
}

const changelogEntries = [
  { id: '2026-12-01-shortlinks', title: 'Shortlinks analytics' },
  { id: '2026-11-24-threads', title: 'Threads publishing' },
  { id: '2026-11-10-media', title: 'Media library folders' },
]

async function openMenu(wrapper: VueWrapper) {
  const trigger = wrapper.find('[data-testid="sidebar-account-trigger"]')
  trigger.element.dispatchEvent(
    new MouseEvent('pointerdown', { bubbles: true, cancelable: true, button: 0, ctrlKey: false }),
  )
  await trigger.trigger('keydown', { key: 'Enter' })
  await nextTick()
  await nextTick()
}

describe('SidebarAccountSection', () => {
  let wrapper: VueWrapper | null = null

  beforeEach(() => {
    setActivePinia(createPinia())
    routeState.path = '/'
    routeState.fullPath = '/'
  })

  afterEach(() => {
    wrapper?.unmount()
    wrapper = null
    document.body.innerHTML = ''
  })

  it('closed state shows the trigger only — no menu panel in the DOM', () => {
    wrapper = mount(SidebarAccountSection, {
      props: { user },
      attachTo: document.body,
    })

    expect(document.querySelector('#sidebar-account-menu')).toBeNull()
    const trigger = wrapper.find('[data-testid="sidebar-account-trigger"]')
    expect(trigger.exists()).toBe(true)
    expect(trigger.attributes('aria-haspopup')).toBe('menu')
    expect(trigger.attributes('aria-expanded')).toBe('false')
    expect(wrapper.text()).toContain('Yuniel A.')
    expect(wrapper.text()).toContain('YA')
  })

  it('shows unread indicator dot when there are unread changelog updates', () => {
    wrapper = mount(SidebarAccountSection, {
      props: { user, changelogEntries, unreadChangelogCount: 1 },
      attachTo: document.body,
    })

    expect(wrapper.find('[data-testid="changelog-unread-dot"]').exists()).toBe(true)
  })

  it('open menu shows account settings, theme & language submenus, latest changelog entries, logout, and version', async () => {
    wrapper = mount(SidebarAccountSection, {
      props: { user, changelogEntries, unreadChangelogCount: 1 },
      attachTo: document.body,
    })

    await openMenu(wrapper)

    const panel = document.querySelector('#sidebar-account-menu')
    expect(panel).not.toBeNull()
    expect(panel?.textContent).toContain('Account settings')
    expect(panel?.textContent).toContain('settings.themeLabel')
    expect(panel?.textContent).toContain('settings.languageLabel')
    expect(panel?.textContent).toContain('changelog.whatsNew')
    expect(panel?.textContent).toContain('Shortlinks analytics')
    expect(panel?.textContent).toContain('Threads publishing')
    expect(panel?.textContent).not.toContain('Media library folders')
    expect(panel?.textContent).toContain('changelog.fullChangelog')
    expect(panel?.textContent).toContain('Log Out')
    expect(panel?.querySelector('[data-testid="version-badge"]')).not.toBeNull()
  })

  it('emits openSettings when Account settings is clicked', async () => {
    wrapper = mount(SidebarAccountSection, {
      props: { user },
      attachTo: document.body,
    })

    await openMenu(wrapper)

    const items = Array.from(
      document.querySelectorAll<HTMLElement>('#sidebar-account-menu [role="menuitem"]'),
    )
    const settingsBtn = items.find((item) => item.textContent?.includes('Account settings'))
    expect(settingsBtn).toBeTruthy()
    settingsBtn?.click()
    await nextTick()

    expect(wrapper.emitted('openSettings')).toBeTruthy()
  })

  it('emits openChangelog with the clicked entry index or 0 for full changelog', async () => {
    wrapper = mount(SidebarAccountSection, {
      props: { user, changelogEntries, unreadChangelogCount: 1 },
      attachTo: document.body,
    })

    await openMenu(wrapper)

    const items = Array.from(
      document.querySelectorAll<HTMLElement>('#sidebar-account-menu [role="menuitem"]'),
    )
    const secondEntry = items.find((item) => item.textContent?.includes('Threads publishing'))
    expect(secondEntry).toBeTruthy()
    secondEntry?.click()
    await nextTick()

    expect(wrapper.emitted('openChangelog')?.[0]).toEqual([1])

    await openMenu(wrapper)
    const fullTrigger = document.querySelector<HTMLElement>('[data-testid="changelog-trigger"]')
    expect(fullTrigger).toBeTruthy()
    fullTrigger?.click()
    await nextTick()

    expect(wrapper.emitted('openChangelog')?.[1]).toEqual([0])
  })

  it('emits logout when Log Out is clicked', async () => {
    wrapper = mount(SidebarAccountSection, {
      props: { user },
      attachTo: document.body,
    })

    await openMenu(wrapper)

    const items = Array.from(
      document.querySelectorAll<HTMLElement>('#sidebar-account-menu [role="menuitem"]'),
    )
    const logoutBtn = items.find((item) => item.textContent?.includes('Log Out'))
    expect(logoutBtn).toBeTruthy()
    logoutBtn?.click()
    await nextTick()

    expect(wrapper.emitted('logout')).toBeTruthy()
  })

  it('closes the menu when the route changes', async () => {
    wrapper = mount(SidebarAccountSection, {
      props: { user },
      attachTo: document.body,
    })

    await openMenu(wrapper)
    const trigger = wrapper.find('[data-testid="sidebar-account-trigger"]')
    expect(trigger.attributes('aria-expanded')).toBe('true')
    expect(document.querySelector('#sidebar-account-menu')).not.toBeNull()

    routeState.path = '/scheduler'
    routeState.fullPath = '/scheduler'
    await nextTick()
    await nextTick()

    expect(trigger.attributes('aria-expanded')).toBe('false')
  })
})
