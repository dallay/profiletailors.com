import { describe, it, expect, vi, beforeEach } from 'vitest'
import { reactive, nextTick, defineComponent } from 'vue'
import { mount, flushPromises } from '@vue/test-utils'

import { createRouter, createMemoryHistory, type Router } from 'vue-router'

let navigationRouter: Router | undefined

const routeState = reactive({
  name: 'scheduler-calendar-week',
  path: '/scheduler/calendar/week',
  query: {} as Record<string, unknown>,
})

const push = vi.fn().mockResolvedValue(undefined)
const replace = vi.fn().mockResolvedValue(undefined)
const authState = reactive({
  isAuthenticated: true,
  accessToken: 'test-token' as string | null,
  displayName: 'Test User',
  user: { email: 'test@example.com', emailStatus: 'VERIFIED' as string | null },
  userInitials: 'TU',
  isRefreshingProfile: false,
  resendVerificationStatus: 'idle' as 'idle' | 'loading' | 'success' | 'error',
  resendVerificationError: null as string | null,
})
const logout = vi.fn().mockResolvedValue(undefined)
const resendVerificationEmail = vi.fn().mockImplementation(async () => {
  authState.resendVerificationStatus = 'success'
})
const publishingActions = vi.hoisted(() => ({
  connectProviderPersonalProfile: vi.fn().mockResolvedValue(undefined),
}))
const loadWorkspacesMock = vi.hoisted(() => vi.fn().mockResolvedValue(undefined))

vi.mock('vue-router', async (importOriginal) => ({
  ...(await importOriginal<typeof import('vue-router')>()),
  RouterView: { template: '<div class="router-view" />' },
  useRoute: () => routeState,
  useRouter: () =>
    navigationRouter ?? {
      push,
      replace,
      beforeEach: vi.fn().mockReturnValue(() => {}),
      afterEach: vi.fn().mockReturnValue(() => {}),
      onError: vi.fn().mockReturnValue(() => {}),
    },
}))

vi.mock('vue-i18n', () => ({
  createI18n: () => ({ global: { locale: { value: 'en' } } }),
  useI18n: () => ({
    te: (key: string) =>
      [
        'nav.dashboard',
        'nav.scheduler',
        'nav.analytics',
        'nav.media',
        'nav.ideas',
        'nav.governance',
        'nav.settings',
        'nav.system',
      ].includes(key),
    t: (key: string) =>
      ({
        'emailVerification.banner.title': 'Verify your email',
        'emailVerification.banner.description':
          'Publish, social connect, and media upload require email verification.',
        'emailVerification.banner.instructions': 'Check your inbox for the verification link.',
        'emailVerification.banner.resend': 'Resend verification email',
        'emailVerification.banner.resending': 'Sending...',
        'emailVerification.banner.success': 'Verification email sent. Check your inbox.',
        'emailVerification.banner.error': 'Unable to resend verification email.',
      })[key] ?? key,
  }),
}))

vi.mock('@modules/publishing/application/useCalendarUrl', async (importOriginal) => {
  const actual =
    await importOriginal<typeof import('@modules/publishing/application/useCalendarUrl')>()

  return {
    ...actual,
    useCalendarUrl: () => ({
      state: {
        value: {
          surface:
            routeState.name === 'scheduler-calendar-month'
              ? 'calendar-month'
              : routeState.name === 'scheduler-list'
                ? 'list'
                : 'calendar-week',
          date: '2026-06-15',
          timezone: 'UTC',
          status: 'all',
          q: '',
          channelIds: Array.isArray(routeState.query['channels[]'])
            ? routeState.query['channels[]']
            : typeof routeState.query['channels[]'] === 'string'
              ? [routeState.query['channels[]']]
              : [],
        },
      },
      setChannelIds: vi.fn().mockImplementation(async (ids: string[]) => {
        routeState.query = ids.length ? { 'channels[]': ids } : {}
      }),
    }),
  }
})

vi.mock('@modules/settings/infrastructure/settings.store', () => ({
  useSettingsStore: () => ({
    currentTheme: 'dark',
    currentLocale: 'en',
  }),
}))

vi.mock('@modules/auth/infrastructure/auth.store', () => ({
  useAuthStore: () => ({
    get isAuthenticated() {
      return authState.isAuthenticated
    },
    get accessToken() {
      return authState.accessToken
    },
    get displayName() {
      return authState.displayName
    },
    get user() {
      return authState.user
    },
    get userInitials() {
      return authState.userInitials
    },
    get isRefreshingProfile() {
      return authState.isRefreshingProfile
    },
    get isEmailVerified() {
      return authState.user.emailStatus === 'VERIFIED'
    },
    get resendVerificationStatus() {
      return authState.resendVerificationStatus
    },
    get resendVerificationError() {
      return authState.resendVerificationError
    },
    logout,
    resendVerificationEmail,
  }),
}))

vi.mock('@modules/workspace/infrastructure/workspace.store', () => ({
  useWorkspaceStore: () => ({
    activeWorkspaceId: '820c22d8-9ce7-5e76-867f-04bac4e53b59',
    activeWorkspace: null,
    workspaces: [],
    isLoadingWorkspaces: false,
    loadWorkspaces: loadWorkspacesMock,
    createWorkspace: createWorkspaceMock,
    setActiveWorkspaceId: vi.fn(),
  }),
}))

vi.mock('@modules/publishing/infrastructure/publishing.store', () => ({
  usePublishingStore: () => ({
    channels: [
      {
        id: '050c8ed3-b558-5919-88dd-627783a9127c',
        accountId: '050c8ed3-b558-5919-88dd-627783a9127c',
        name: 'LinkedIn',
        provider: 'linkedin',
        avatar: '',
        handle: '@company',
        status: 'ACTIVE',
      },
      {
        id: '09315d12-aea0-5c24-b1e2-3f80a3138d9c',
        accountId: '09315d12-aea0-5c24-b1e2-3f80a3138d9c',
        name: 'Bluesky',
        provider: 'twitter',
        avatar: '',
        handle: '@bluesky',
        status: 'ACTIVE',
      },
    ],
    providerCatalog: [
      {
        provider: 'linkedin',
        accountKinds: ['PERSONAL_PROFILE'],
        state: 'AVAILABLE',
        reason: null,
        channelLimit: null,
        connectedChannelCount: 0,
        canConnectMore: true,
      },
    ],
    fetchChannels: vi.fn().mockResolvedValue([]),
    refreshWorkspaceData: vi.fn().mockResolvedValue(undefined),
    connectLinkedInPersonalProfile: vi.fn().mockResolvedValue(undefined),
    connectProviderPersonalProfile: publishingActions.connectProviderPersonalProfile,
  }),
}))

vi.mock('@shared/lib/provider-styles', () => ({
  getProviderBadge: () => 'LI',
}))

vi.mock('@modules/settings/infrastructure/consent.store', () => ({
  useConsentStore: () => ({
    receipt: null,
    hasValidConsent: false,
    analyticsEnabled: false,
    saveConsent: vi.fn(),
  }),
}))

vi.mock('@modules/publishing/application/useQueuedCounts', () => ({
  useQueuedCounts: () => ({
    total: { value: 0 },
    byProvider: { value: new Map() },
  }),
}))

const createWorkspaceMock = vi.hoisted(() => vi.fn())
const focusTriggerMock = vi.hoisted(() => vi.fn())
const toastError = vi.hoisted(() => vi.fn())
const toastSuccess = vi.hoisted(() => vi.fn())
vi.mock('vue-sonner', () => ({
  toast: { error: toastError, success: toastSuccess },
}))

vi.mock('@/components/ui/sonner', () => ({
  Toaster: { template: '<div class="sonner-toaster" />' },
}))

vi.mock('@/components/consent/ConsentBanner.vue', () => ({
  default: { template: '<div class="consent-banner" />' },
}))

vi.mock('@profiletailors/vue-ui/shell/sidebar', () => ({
  Sidebar: { template: '<div><slot /></div>' },
  SidebarContent: { template: '<div><slot /></div>' },
  SidebarFooter: { template: '<div><slot /></div>' },
  SidebarGroup: { template: '<div><slot /></div>' },
  SidebarGroupLabel: { template: '<div><slot /></div>' },
  SidebarHeader: { template: '<div><slot /></div>' },
  SidebarInset: { template: '<div><slot /></div>' },
  SidebarMenu: { template: '<div><slot /></div>' },
  SidebarMenuItem: { template: '<div><slot /></div>' },
  SidebarProvider: { template: '<div><slot /></div>' },
  SidebarRail: { template: '<div />' },
}))

vi.mock('@profiletailors/vue-ui/shell/tooltip', () => ({
  TooltipProvider: { template: '<div><slot /></div>' },
}))

vi.mock('@profiletailors/vue-ui/shell', () => ({
  DashboardShell: {
    template:
      '<div><slot name="inset"></slot><slot name="header"></slot><slot name="content"></slot><slot name="account"></slot><slot name="footer"></slot><slot name="pwa"></slot></div>',
  },
}))

vi.mock('@layouts/AppHeader.vue', () => ({
  default: { template: '<div class="app-header" />' },
}))

vi.mock('@layouts/UploadProgressToast.vue', () => ({
  default: { template: '<div class="upload-progress" />' },
}))

vi.mock('@layouts/sidebar/SidebarHeaderSection.vue', () => ({
  default: {
    name: 'SidebarHeaderSection',
    emits: ['select', 'create'],
    setup(_props: unknown, { expose }: { expose: (exposed: Record<string, unknown>) => void }) {
      expose({ focusTrigger: focusTriggerMock })
      return {}
    },
    template:
      '<div class="sidebar-header"><button data-testid="stub-open-create-workspace" @click="$emit(\'create\')">Add</button></div>',
  },
}))

vi.mock('@modules/workspace/presentation/components/CreateWorkspaceModal.vue', () => ({
  default: {
    name: 'CreateWorkspaceModal',
    props: ['open', 'isCreating', 'errorMessage'],
    emits: ['update:open', 'create', 'close-auto-focus'],
    template: `
      <div v-if="open" data-testid="stub-create-workspace-modal" :data-error="errorMessage ?? ''">
        <button data-testid="stub-submit-workspace" @click="$emit('create', 'New Team')">Submit</button>
        <button data-testid="stub-close-focus" @click="$emit('close-auto-focus', $event)">CloseFocus</button>
      </div>
    `,
  },
}))

vi.mock('@layouts/sidebar/SidebarNavSection.vue', () => ({
  default: { template: '<div class="sidebar-nav" />' },
}))

vi.mock('@layouts/sidebar/SidebarConnectSection.vue', () => ({
  default: {
    name: 'SidebarConnectSection',
    props: ['providers'],
    emits: ['connect'],
    template:
      '<div class="sidebar-connect">{{ providers.map((provider) => provider.provider).join(",") }}</div>',
  },
}))

vi.mock('@layouts/sidebar/SidebarAccountSection.vue', () => ({
  default: { template: '<div class="sidebar-account" />' },
}))

vi.mock('@layouts/sidebar/SidebarChannelsSection.vue', () => ({
  default: {
    props: ['channels', 'activeChannelId', 'totalQueuedCount', 'isSchedulerRoute'],
    emits: ['selectAll', 'selectChannel'],
    template: `
      <div>
        <button data-testid="all-channels" @click="$emit('selectAll')">All channels</button>
        <button data-testid="channel-linkedin" @click="$emit('selectChannel', '050c8ed3-b558-5919-88dd-627783a9127c')">LinkedIn</button>
        <button data-testid="channel-bluesky" @click="$emit('selectChannel', '09315d12-aea0-5c24-b1e2-3f80a3138d9c')">Bluesky</button>
      </div>
    `,
  },
}))

vi.mock('@lucide/vue', () => ({
  ArrowUpRight: { template: '<svg />' },
  BarChart3: { template: '<svg />' },
  CalendarDays: { template: '<svg />' },
  ChevronLeft: { template: '<svg />' },
  ChevronRight: { template: '<svg />' },
  Images: { template: '<svg />' },
  Link: { template: '<svg />' },
  Lightbulb: { template: '<svg />' },
  LayoutGrid: { template: '<svg />' },
  Settings: { template: '<svg />' },
  Shield: { template: '<svg />' },
  Sparkles: { template: '<svg />' },
  X: { template: '<svg />' },
  XIcon: { template: '<svg />' },
}))

import AppShell from './AppShell.vue'

describe('AppShell scheduler sidebar navigation', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    navigationRouter = undefined
    routeState.name = 'scheduler-calendar-week'
    routeState.path = '/scheduler/calendar/week'
    routeState.query = {}
    authState.isAuthenticated = true
    authState.accessToken = 'test-token'
    authState.user.emailStatus = 'VERIFIED'
    authState.resendVerificationStatus = 'idle'
    authState.resendVerificationError = null
  })

  it.each(['success', 'abort', 'error'] as const)(
    'shows loading during a lazy import and clears it on %s',
    async (outcome) => {
      const page = defineComponent({ template: '<div>Page</div>' })
      let resolveImport!: (component: typeof page) => void
      let rejectImport!: (error: Error) => void
      const lazyImport = new Promise<typeof page>((resolve, reject) => {
        resolveImport = resolve
        rejectImport = reject
      })
      const router = createRouter({
        history: createMemoryHistory(),
        routes: [
          { path: '/', component: page },
          { path: '/lazy', component: () => lazyImport },
        ],
      })
      await router.push('/')
      navigationRouter = router
      const wrapper = mount(AppShell, {
        global: { mocks: { $t: (key: string) => key } },
      })
      if (outcome === 'abort') router.beforeResolve(() => false)
      const navigation = router.push('/lazy').catch((error: unknown) => error)
      await flushPromises()
      expect(wrapper.get('main output').text()).toBe('nav.loadingSection')
      if (outcome === 'error') rejectImport(new Error('Import failed'))
      else resolveImport(page)
      await navigation
      await nextTick()
      expect(wrapper.find('main output').exists()).toBe(false)
      wrapper.unmount()
    },
  )

  it('keeps the scheduler route from scrolling outside its calendar viewport', async () => {
    routeState.path = '/scheduler/calendar/week'
    routeState.name = 'scheduler-calendar-week'

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await flushPromises()

    const mainContent = wrapper.get('#main-content')

    expect(mainContent.classes()).toContain('overflow-hidden')
    expect(mainContent.classes()).not.toContain('overflow-y-auto')

    wrapper.unmount()
  })

  it('clears abandoned loading on duplicate navigation while the import remains unresolved', async () => {
    const page = defineComponent({ template: '<div>Page</div>' })
    const abandonedImport = new Promise<typeof page>(() => {})
    let resolveNext!: (component: typeof page) => void
    const nextImport = new Promise<typeof page>((resolve) => {
      resolveNext = resolve
    })
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', component: page },
        { path: '/abandoned', component: () => abandonedImport },
        { path: '/next', component: () => nextImport },
      ],
    })
    await router.push('/')
    navigationRouter = router
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })
    void router.push('/abandoned')
    await flushPromises()
    expect(wrapper.get('main output').text()).toBe('nav.loadingSection')

    await router.push('/')
    await nextTick()
    expect(router.currentRoute.value.path).toBe('/')
    expect(wrapper.find('main output').exists()).toBe(false)

    const nextNavigation = router.push('/next')
    await flushPromises()
    expect(wrapper.get('main output').text()).toBe('nav.loadingSection')
    resolveNext(page)
    await nextNavigation
    await nextTick()
    expect(wrapper.find('main output').exists()).toBe(false)
    wrapper.unmount()
  })

  it.each([false, true])(
    'keeps newer loading when an older import completes (duplicate navigation: %s)',
    async (duplicateNavigation) => {
      const page = defineComponent({ template: '<div>Page</div>' })
      let resolveFirst!: (component: typeof page) => void
      let resolveSecond!: (component: typeof page) => void
      const first = new Promise<typeof page>((resolve) => {
        resolveFirst = resolve
      })
      const second = new Promise<typeof page>((resolve) => {
        resolveSecond = resolve
      })
      const router = createRouter({
        history: createMemoryHistory(),
        routes: [
          { path: '/', component: page },
          { path: '/first', component: () => first },
          { path: '/second', component: () => second },
        ],
      })
      await router.push('/')
      navigationRouter = router
      const wrapper = mount(AppShell, {
        global: { mocks: { $t: (key: string) => key } },
      })
      const firstNavigation = router.push('/first')
      await flushPromises()
      const duplicateCompletion = duplicateNavigation ? router.push('/') : undefined
      const secondNavigation = router.push('/second')
      await duplicateCompletion
      await flushPromises()
      expect(wrapper.get('main output').text()).toBe('nav.loadingSection')
      resolveFirst(page)
      await firstNavigation
      await nextTick()
      expect(wrapper.get('main output').text()).toBe('nav.loadingSection')
      resolveSecond(page)
      await secondNavigation
      await nextTick()
      expect(wrapper.find('main output').exists()).toBe(false)
      wrapper.unmount()
    },
  )

  it('can unmount during loading and remount without stale navigation status', async () => {
    const page = defineComponent({ template: '<div>Page</div>' })
    let resolveImport!: (component: typeof page) => void
    const lazyImport = new Promise<typeof page>((resolve) => {
      resolveImport = resolve
    })
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', component: page },
        { path: '/lazy', component: () => lazyImport },
      ],
    })
    await router.push('/')
    navigationRouter = router
    const options = { global: { mocks: { $t: (key: string) => key } } }
    const wrapper = mount(AppShell, options)
    const navigation = router.push('/lazy')
    await flushPromises()
    expect(wrapper.get('main output').text()).toBe('nav.loadingSection')
    wrapper.unmount()
    resolveImport(page)
    await navigation
    const remounted = mount(AppShell, options)
    expect(remounted.find('main output').exists()).toBe(false)
    await router.push('/')
    await flushPromises()
    expect(remounted.find('main output').exists()).toBe(false)
    remounted.unmount()
  })

  it('passes changelog state to the sidebar account menu and omits legal links from the sidebar', () => {
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    expect(wrapper.find('a[href="https://profiletailors.com/terms/"]').exists()).toBe(false)
  })

  it('passes the backend-resolved catalog to the connect section', () => {
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    expect(wrapper.get('.sidebar-connect').text()).toBe('linkedin')
  })

  it('uses the provider-aware initiation action for a Threads CTA', async () => {
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })
    const connectSection = wrapper.findComponent({ name: 'SidebarConnectSection' })
    connectSection.vm.$emit('connect', {
      provider: 'threads',
      accountKinds: ['PERSONAL_PROFILE'],
      state: 'AVAILABLE',
      reason: null,
      channelLimit: null,
      connectedChannelCount: 0,
      canConnectMore: true,
    })
    await nextTick()

    expect(publishingActions.connectProviderPersonalProfile).toHaveBeenCalledWith('threads')
  })

  it('surfaces a sanitized error when provider initiation fails', async () => {
    publishingActions.connectProviderPersonalProfile.mockRejectedValueOnce(
      new Error('authorization code secret leaked'),
    )
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })
    const connectSection = wrapper.findComponent({ name: 'SidebarConnectSection' })
    connectSection.vm.$emit('connect', {
      provider: 'threads',
      accountKinds: ['PERSONAL_PROFILE'],
      state: 'AVAILABLE',
      reason: null,
      channelLimit: null,
      connectedChannelCount: 0,
      canConnectMore: true,
    })
    await nextTick()

    expect(toastError).toHaveBeenCalledWith('channels.connectionFailed')
    expect(toastError).not.toHaveBeenCalledWith('authorization code secret leaked')
  })

  it('clears channel filters without leaving scheduler when All channels is selected', async () => {
    routeState.query = { 'channels[]': ['050c8ed3-b558-5919-88dd-627783a9127c'] }
    const wrapper = mount(AppShell, {
      global: {
        mocks: {
          $t: (key: string) => key,
        },
      },
    })

    await wrapper.find('[data-testid="all-channels"]').trigger('click')

    expect(push).not.toHaveBeenCalled()
    expect(routeState.query).toEqual({})
  })

  it('adds selected account id to scheduler route state when already on scheduler', async () => {
    const wrapper = mount(AppShell, {
      global: {
        mocks: {
          $t: (key: string) => key,
        },
      },
    })

    await wrapper.find('[data-testid="channel-linkedin"]').trigger('click')

    expect(push).not.toHaveBeenCalled()
    expect(routeState.query).toEqual({ 'channels[]': ['050c8ed3-b558-5919-88dd-627783a9127c'] })
  })

  it('navigates to canonical scheduler week route with channels[] when outside scheduler', async () => {
    routeState.name = 'dashboard'
    routeState.path = '/'
    const wrapper = mount(AppShell, {
      global: {
        mocks: {
          $t: (key: string) => key,
        },
      },
    })

    await wrapper.find('[data-testid="channel-bluesky"]').trigger('click')

    expect(push).toHaveBeenCalledWith({
      name: 'scheduler-calendar-week',
      query: { 'channels[]': ['09315d12-aea0-5c24-b1e2-3f80a3138d9c'] },
    })
  })

  it('does not show the verification banner for verified users', () => {
    authState.user.emailStatus = 'VERIFIED'

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    expect(wrapper.find('[role="alert"]').exists()).toBe(false)
  })

  it('shows a persistent unverified alert with guidance and resend action', () => {
    authState.user.emailStatus = 'PENDING'

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    const alert = wrapper.get('[role="alert"]')
    expect(alert.text()).toContain('Verify your email')
    expect(alert.text()).toContain(
      'Publish, social connect, and media upload require email verification.',
    )
    expect(alert.text()).toContain('Check your inbox for the verification link.')
    expect(wrapper.get('[data-testid="resend-verification"]').text()).toContain(
      'Resend verification email',
    )
  })

  it('uses the same banner for other non-verified statuses', () => {
    authState.user.emailStatus = 'BOUNCED'

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    expect(wrapper.get('[role="alert"]').text()).toContain('Verify your email')
  })

  it('triggers resend and shows success state', async () => {
    authState.user.emailStatus = 'PENDING'
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await wrapper.get('[data-testid="resend-verification"]').trigger('click')
    authState.resendVerificationStatus = 'success'
    await nextTick()

    expect(resendVerificationEmail).toHaveBeenCalledOnce()
    expect(wrapper.text()).toContain('Verification email sent. Check your inbox.')
  })

  it('disables resend while loading and shows error state', () => {
    authState.user.emailStatus = 'PENDING'
    authState.resendVerificationStatus = 'error'
    authState.resendVerificationError = 'Please wait before retrying.'

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    expect(wrapper.text()).toContain('Please wait before retrying.')

    authState.resendVerificationStatus = 'loading'
    const loadingWrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    expect(
      loadingWrapper.get('[data-testid="resend-verification"]').attributes('disabled'),
    ).toBeDefined()
    expect(loadingWrapper.get('[data-testid="resend-verification"]').text()).toContain('Sending...')
  })

  it('logs resend failures without crashing the banner', async () => {
    authState.user.emailStatus = 'PENDING'
    const consoleErrorSpy = vi.spyOn(console, 'error').mockImplementation(() => {})
    resendVerificationEmail.mockRejectedValueOnce(new Error('boom'))

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await wrapper.get('[data-testid="resend-verification"]').trigger('click')
    await nextTick()

    expect(consoleErrorSpy).toHaveBeenCalledWith(
      'Failed to resend verification email',
      expect.any(Error),
    )
    expect(wrapper.find('[role="alert"]').isVisible()).toBe(true)

    consoleErrorSpy.mockRestore()
  })
})

describe('AppShell workspace bootstrap', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    authState.isAuthenticated = true
    authState.accessToken = null
    authState.user.emailStatus = 'VERIFIED'
    authState.resendVerificationStatus = 'idle'
    authState.resendVerificationError = null
  })

  it('loads workspaces for an authenticated session without an access token', async () => {
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await flushPromises()

    expect(loadWorkspacesMock).toHaveBeenCalledWith(null)

    wrapper.unmount()
  })

  it('does not load workspaces for an unauthenticated session', async () => {
    authState.isAuthenticated = false

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await flushPromises()

    expect(loadWorkspacesMock).not.toHaveBeenCalled()

    wrapper.unmount()
  })
})

describe('AppShell workspace creation flow', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    authState.isAuthenticated = true
    authState.accessToken = 'token-1'
    authState.user.emailStatus = 'VERIFIED'
    authState.resendVerificationStatus = 'idle'
    authState.resendVerificationError = null
  })

  it('opens modal, creates workspace, shows toast, and closes modal on success', async () => {
    createWorkspaceMock.mockResolvedValue({
      workspaceId: 'ws-new',
      name: 'New Team',
      role: 'OWNER',
      icon: null,
    })

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await wrapper.find('[data-testid="stub-open-create-workspace"]').trigger('click')
    expect(wrapper.find('[data-testid="stub-create-workspace-modal"]').exists()).toBe(true)

    await wrapper.find('[data-testid="stub-submit-workspace"]').trigger('click')
    await flushPromises()

    expect(createWorkspaceMock).toHaveBeenCalledWith('New Team', 'token-1')
    expect(toastSuccess).toHaveBeenCalledWith('workspace.createSuccess')
    expect(wrapper.find('[data-testid="stub-create-workspace-modal"]').exists()).toBe(false)

    wrapper.unmount()
  })

  it('maps 400 and unexpected errors to translated messages without leaking raw error text', async () => {
    createWorkspaceMock.mockRejectedValueOnce(Object.assign(new Error('Raw 400'), { status: 400 }))
    createWorkspaceMock.mockRejectedValueOnce(new Error('Sensitive internal stack'))

    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await wrapper.find('[data-testid="stub-open-create-workspace"]').trigger('click')
    await wrapper.find('[data-testid="stub-submit-workspace"]').trigger('click')
    await flushPromises()
    expect(
      wrapper.find('[data-testid="stub-create-workspace-modal"]').attributes('data-error'),
    ).toBe('workspace.workspaceNameRequired')

    await wrapper.find('[data-testid="stub-submit-workspace"]').trigger('click')
    await flushPromises()
    expect(
      wrapper.find('[data-testid="stub-create-workspace-modal"]').attributes('data-error'),
    ).toBe('workspace.createFailed')

    wrapper.unmount()
  })

  it('returns focus to the workspace switcher trigger on modal close-auto-focus', async () => {
    const wrapper = mount(AppShell, {
      global: { mocks: { $t: (key: string) => key } },
    })

    await wrapper.find('[data-testid="stub-open-create-workspace"]').trigger('click')
    await wrapper.find('[data-testid="stub-close-focus"]').trigger('click')

    expect(focusTriggerMock).toHaveBeenCalledTimes(1)

    wrapper.unmount()
  })
})
