import { describe, it, expect, vi, beforeEach } from 'vitest'
import { nextTick } from 'vue'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { usePublishingStore } from '@modules/publishing/infrastructure/publishing.store'
import { useAuthStore } from '@modules/auth/infrastructure/auth.store'
import { getProviderBadge } from '@shared/lib/provider-styles'
import AppComponent from './App.vue'

// ---------------------------------------------------------------------------
// Mocks
// ---------------------------------------------------------------------------

const mockT = (key: string) => key
const routeState = {
  name: 'dashboard',
  path: '/',
  fullPath: '/',
  query: {},
  meta: {} as Record<string, boolean>,
}
const replace = vi.hoisted(() => vi.fn())
const sidebarContext = vi.hoisted(() => ({
  isMobile: { value: false },
  setOpenMobile: vi.fn(),
}))

vi.mock('vue-i18n', () => ({
  useI18n: () => ({ t: mockT, te: () => true, locale: { value: 'en' } }),
  createI18n: () => ({ global: { locale: { value: 'en' } } }),
}))

vi.mock('@shared/i18n', () => ({
  default: { global: { locale: { value: 'en' } } },
}))

vi.mock('vue-router', () => ({
  RouterLink: { template: '<a><slot /></a>' },
  RouterView: {
    template: `<div class="router-view"><slot :Component="'div'" :route="{ fullPath: '/' }" /></div>`,
  },
  useRoute: () => routeState,
  useRouter: () => ({
    push: vi.fn(),
    replace,
    beforeEach: vi.fn(() => vi.fn()),
    afterEach: vi.fn(() => vi.fn()),
    onError: vi.fn(() => vi.fn()),
  }),
}))

vi.mock('@modules/auth/infrastructure/auth-api', () => ({
  createApiFetch: () =>
    async function apiFetch<T>() {
      return {} as T
    },
  refreshSession: vi.fn().mockResolvedValue(null),
  getCurrentUserProfile: vi.fn().mockResolvedValue(null),
  login: vi.fn(),
  register: vi.fn(),
  logoutSession: vi.fn(),
  fetchWorkspaces: vi.fn().mockResolvedValue([]),
  // Latent gap surfaced by the app-shell refactor: SidebarChannelRow calls
  // proxyImageUrl(channel.avatarUrl) and the original mock did not export it.
  proxyImageUrl: (url: string) => url,
}))

vi.mock('@profiletailors/vue-ui/shell/tooltip', () => ({
  TooltipProvider: { template: '<div><slot /></div>' },
}))

vi.mock('@profiletailors/vue-ui/shell/sidebar', () => ({
  Sidebar: { template: '<div class="sidebar"><slot /></div>' },
  SidebarContent: { template: '<div class="sidebar-content"><slot /></div>' },
  SidebarFooter: { template: '<div class="sidebar-footer"><slot /></div>' },
  SidebarGroup: { template: '<div class="sidebar-group"><slot /></div>' },
  SidebarGroupLabel: { template: '<div class="sidebar-group-label"><slot /></div>' },
  SidebarHeader: { template: '<div class="sidebar-header"><slot /></div>' },
  SidebarInset: { template: '<div class="sidebar-inset"><slot /></div>' },
  SidebarMenu: { template: '<div class="sidebar-menu"><slot /></div>' },
  SidebarMenuButton: {
    props: ['asChild', 'isActive', 'tooltip'],
    template: '<button class="sidebar-menu-button"><slot /></button>',
  },
  SidebarMenuItem: { template: '<div class="sidebar-menu-item"><slot /></div>' },
  SidebarProvider: { template: '<div class="sidebar-provider"><slot /></div>' },
  SidebarRail: { template: '<div />' },
  SidebarTrigger: { template: '<button class="sidebar-trigger" />' },
  useSidebar: () => sidebarContext,
}))

vi.mock('@profiletailors/vue-ui/shell/sidebar/utils', () => ({
  useSidebar: () => sidebarContext,
}))

vi.mock('@profiletailors/vue-ui/shell', () => ({
  DashboardHeader: { template: '<header><slot name="actions" /></header>' },
  DashboardShell: {
    template:
      '<div class="dashboard-shell"><slot name="inset"></slot><slot name="header"></slot><slot name="content"></slot><slot name="account"></slot><slot name="footer"></slot><slot name="pwa"></slot></div>',
  },
}))

vi.mock('@shared/components/ThemeToggle.vue', () => ({
  default: { template: '<div class="theme-toggle" />' },
}))

vi.mock('@lucide/vue', () => {
  const stub = { template: '<span />' }
  return {
    ArrowUpRight: stub,
    BarChart3: stub,
    CalendarDays: stub,
    ChevronLeft: stub,
    ChevronRight: stub,
    ChevronsUpDown: stub,
    CircleHelp: stub,
    Images: stub,
    Link: stub,
    Lightbulb: stub,
    LayoutGrid: stub,
    LogOut: stub,
    PanelLeft: stub,
    Plus: stub,
    Settings: stub,
    Shield: stub,
    Sparkles: stub,
    Users: stub,
    X: stub,
    XIcon: stub,
  }
})

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

interface TestChannel {
  id: string
  accountId: string
  name: string
  provider: 'linkedin'
  avatar: string
  avatarUrl?: string
  handle: string
  status: 'ACTIVE' | 'INACTIVE'
}

function makeChannel(id: string, overrides: Partial<Omit<TestChannel, 'id'>> = {}): TestChannel {
  return {
    id,
    accountId: id,
    name: `Channel ${id}`,
    provider: 'linkedin',
    avatar: '',
    avatarUrl: undefined,
    handle: `Channel ${id}`,
    status: 'ACTIVE',
    ...overrides,
  }
}

function mountApp(channels: TestChannel[]) {
  const store = usePublishingStore()
  store.channels = channels

  return mount(AppComponent, {
    global: {
      mocks: { $t: mockT },
      stubs: {
        RouterView: {
          template: `<div class="router-view"><slot :Component="'div'" :route="{ fullPath: '/' }" /></div>`,
        },
        SidebarNavSection: { template: '<div class="sidebar-nav-section" />' },
      },
    },
  })
}

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

describe('App.vue — avatar rendering', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    const auth = useAuthStore()
    auth.user = {
      principalId: '18f3c8ec-b5fd-5d86-ac83-465965479890',
      email: 'user@example.com',
      username: 'testuser',
      emailStatus: 'VERIFIED',
      displayIdentity: 'Test User',
    }
    replace.mockClear()
    routeState.name = 'dashboard'
    routeState.fullPath = '/'
    routeState.meta = {}
  })

  it('bypasses AppShell when route metadata marks a standalone view', () => {
    routeState.name = 'reset-password'
    routeState.meta = { standalone: true }
    const wrapper = mountApp([])

    expect(wrapper.find('.router-view').exists()).toBe(true)
    expect(wrapper.find('.dashboard-shell').exists()).toBe(false)
  })

  it('does not render AppShell when the user is unauthenticated', () => {
    const auth = useAuthStore()
    auth.user = null
    const wrapper = mountApp([])

    expect(wrapper.find('.dashboard-shell').exists()).toBe(false)
  })

  it('replaces the current dashboard route with login after session loss', async () => {
    routeState.fullPath = '/scheduler?view=list#today'
    const wrapper = mountApp([])
    expect(wrapper.find('.dashboard-shell').exists()).toBe(true)

    useAuthStore().clearLocalSession()
    await nextTick()

    expect(wrapper.find('.dashboard-shell').exists()).toBe(false)
    expect(replace).toHaveBeenCalledExactlyOnceWith({
      path: '/login',
      query: { redirect: '/scheduler?view=list#today' },
    })
  })

  it('keeps standalone routes in place after session loss', async () => {
    routeState.meta = { standalone: true }
    const wrapper = mountApp([])

    useAuthStore().clearLocalSession()
    await nextTick()

    expect(wrapper.find('.router-view').exists()).toBe(true)
    expect(replace).not.toHaveBeenCalled()
  })

  it('renders AppShell for authenticated routes without standalone metadata', () => {
    const wrapper = mountApp([])

    expect(wrapper.find('.dashboard-shell').exists()).toBe(true)
  })

  it('renders <img> when channel has a valid avatarUrl', () => {
    const wrapper = mountApp([makeChannel('ch-1', { avatarUrl: 'https://example.com/avatar.jpg' })])

    const imgs = wrapper.findAll('img')
    const avatarImg = imgs.find((img) => img.attributes('src') === 'https://example.com/avatar.jpg')
    expect(avatarImg).toBeTruthy()
    expect(avatarImg?.attributes('alt')).toBe('Channel ch-1 avatar')
  })

  it('renders fallback badge when avatarUrl is null/undefined', () => {
    const wrapper = mountApp([makeChannel('ch-2', { avatarUrl: undefined })])

    const badgeText = getProviderBadge('linkedin')
    expect(wrapper.text()).toContain(badgeText)

    // No img with a src attribute should be rendered
    const imgs = wrapper.findAll('img[src]')
    expect(imgs).toHaveLength(0)
  })

  it('shows fallback badge when avatar image fails to load', async () => {
    const wrapper = mountApp([makeChannel('ch-3', { avatarUrl: 'https://example.com/broken.jpg' })])

    const img = wrapper.find('img[src="https://example.com/broken.jpg"]')
    expect(img.exists()).toBe(true)

    await img.trigger('error')

    // After error, the img should be gone and fallback badge shown
    const imgAfterError = wrapper.find('img[src="https://example.com/broken.jpg"]')
    expect(imgAfterError.exists()).toBe(false)

    const badgeText = getProviderBadge('linkedin')
    expect(wrapper.text()).toContain(badgeText)
  })
})
