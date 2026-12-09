<script setup lang="ts">
import { computed, onBeforeUnmount, ref, shallowRef, watch } from 'vue'
import {
  isNavigationFailure,
  NavigationFailureType,
  RouterView,
  useRoute,
  useRouter,
  type RouteLocationNormalized,
} from 'vue-router'
import { useI18n } from 'vue-i18n'
import { extractFirstChannelId, useCalendarUrl } from '@modules/publishing/application/useCalendarUrl'
import { useNav } from '@shared/nav'
import {
  SidebarGroup,
  SidebarGroupLabel,
  SidebarMenu,
  SidebarMenuItem,
} from '@profiletailors/vue-ui/shell/sidebar'
import { DashboardShell } from '@profiletailors/vue-ui/shell'
import AppHeader from './AppHeader.vue'
import {
  getProviderPresentation,
  PROVIDER_ACTIONS,
  type ProviderCatalogItem,
} from '@shared/lib/provider-presentation'
import type { ApiError } from '@modules/auth/infrastructure/auth-api'
import { useAuthStore } from '@modules/auth/infrastructure/auth.store'
import { useSettingsStore } from '@modules/settings/infrastructure/settings.store'
import { useWorkspaceStore } from '@modules/workspace/infrastructure/workspace.store'
import { usePublishingStore, type Channel } from '@modules/publishing/infrastructure/publishing.store'
import SidebarHeaderSection from '@layouts/sidebar/SidebarHeaderSection.vue'
import SidebarNavSection from '@layouts/sidebar/SidebarNavSection.vue'
import SidebarChannelsSection, { type SidebarChannel } from '@layouts/sidebar/SidebarChannelsSection.vue'
import SidebarConnectSection from '@layouts/sidebar/SidebarConnectSection.vue'
import SidebarAccountSection from '@layouts/sidebar/SidebarAccountSection.vue'
import UploadProgressToast from '@layouts/UploadProgressToast.vue'
import UpdatePrompt from '@/pwa/UpdatePrompt.vue'
import InstallPrompt from '@/pwa/InstallPrompt.vue'
import { startAppTour } from '@/lib/app-tour'
import { Toaster } from '@/components/ui/sonner'
import { toast } from 'vue-sonner'
import ConsentBanner from '@/components/consent/ConsentBanner.vue'
import CookieSettings from '@/components/consent/CookieSettings.vue'
import { useQueuedCounts } from '@modules/publishing/application/useQueuedCounts'
import { ChangelogModal, useChangelog } from '@modules/changelog'
import CreateWorkspaceModal from '@modules/workspace/presentation/components/CreateWorkspaceModal.vue'

// ---------------------------------------------------------------------------
// Stores
// ---------------------------------------------------------------------------

const auth = useAuthStore()
const settings = useSettingsStore()
const workspace = useWorkspaceStore()
const publishingStore = usePublishingStore()
const showCookieSettings = ref(false)
const showChangelogModal = ref(false)
const showCreateWorkspaceModal = ref(false)
const workspaceSwitcherTrigger = shallowRef<HTMLElement | null>(null)
const isCreatingWorkspace = ref(false)
const createWorkspaceError = ref<string | null>(null)
const changelog = useChangelog()
const router = useRouter()
const route = useRoute()
const { t, te } = useI18n()
const calendarUrl = useCalendarUrl()
const { groups: navigationGroups } = useNav()

const pendingNavigation = shallowRef<RouteLocationNormalized | null>(null)
const removeNavigationStart = router.beforeEach((to) => {
  pendingNavigation.value = to
})
const removeNavigationEnd = router.afterEach((to, from, failure) => {
  // Duplicates skip beforeEach but still abandon the in-flight navigation.
  const returnedToCurrentRoute =
    isNavigationFailure(failure, NavigationFailureType.duplicated) &&
    from === router.currentRoute.value
  if (pendingNavigation.value === to || returnedToCurrentRoute) pendingNavigation.value = null
})
const removeNavigationError = router.onError((_error, to) => {
  if (pendingNavigation.value === to) pendingNavigation.value = null
})

// Page title for SPA route announcer (screen readers)
const pageTitle = computed(() => {
  const name = route.name
  if (typeof name === 'string' && te(`nav.${name}`)) {
    return t(`nav.${name}`)
  }
  if (name === 'linkedin-callback') return 'LinkedIn'
  if (name === 'provider-callback') return String(route.params.provider ?? 'Provider')
  return String(name ?? '')
})

const shouldShowEmailVerificationBanner = computed(
  () => auth.isAuthenticated && !auth.isEmailVerified,
)
const isResendingVerification = computed(() => auth.resendVerificationStatus === 'loading')
const resendVerificationFeedback = computed(() => {
  if (auth.resendVerificationStatus === 'success') {
    return t('emailVerification.banner.success')
  }
  if (auth.resendVerificationStatus === 'error') {
    return auth.resendVerificationError ?? t('emailVerification.banner.error')
  }
  return null
})

// ---------------------------------------------------------------------------
// Auth/workspace bootstrap watchers
// ---------------------------------------------------------------------------

watch(
  () => [auth.isAuthenticated, auth.accessToken] as const,
  ([isAuthenticated, accessToken]) => {
    if (!isAuthenticated) return

    workspace.loadWorkspaces(accessToken).catch((err) => {
      console.warn('Unable to load workspaces', err)
    })
  },
  { immediate: true },
)

watch(
  () => [auth.isAuthenticated, workspace.activeWorkspaceId] as const,
  ([isAuthenticated, activeWorkspaceId]) => {
    if (!isAuthenticated || !activeWorkspaceId) return

    publishingStore.refreshWorkspaceData().catch((err) => {
      console.warn('Unable to load workspace publishing data', err)
    })
  },
  { immediate: true },
)

// ---------------------------------------------------------------------------
// Nav groups
// ---------------------------------------------------------------------------

const { total: totalQueuedCount, byProvider: queuedByProvider } = useQueuedCounts()

// ---------------------------------------------------------------------------
// Channels (drives SidebarChannelsSection)
// ---------------------------------------------------------------------------

const sidebarChannels = computed<SidebarChannel[]>(() =>
  (publishingStore.channels as Channel[]).map((channel) => ({
    ...channel,
    badge: getProviderPresentation(channel.provider).badge,
    queuedCount: queuedByProvider.value.get(channel.provider) ?? 0,
  })),
)

// ---------------------------------------------------------------------------
// Header pieces
// ---------------------------------------------------------------------------

// ---------------------------------------------------------------------------
// Sidebar handlers
// ---------------------------------------------------------------------------

function isSchedulerRoute() {
  return route.path.startsWith('/scheduler')
}

async function showAllChannels() {
  try {
    if (isSchedulerRoute()) {
      await calendarUrl.setChannelIds([])
      return
    }

    await router.push({
      name: 'scheduler-calendar-week',
      query: {},
    })
  } catch (e) {
    console.error('Failed to navigate to scheduler', e)
  }
}

async function selectChannel(accountId: string) {
  try {
    if (isSchedulerRoute()) {
      await calendarUrl.setChannelIds([accountId])
      return
    }

    await router.push({
      name: 'scheduler-calendar-week',
      query: { 'channels[]': [accountId] },
    })
  } catch (e) {
    console.error('Failed to navigate to scheduler', e)
  }
}

function selectWorkspace(ws: { workspaceId: string }) {
  workspace.setActiveWorkspaceId(ws.workspaceId)
}

function openCreateWorkspaceModal(trigger: HTMLElement | null) {
  workspaceSwitcherTrigger.value = trigger
  createWorkspaceError.value = null
  showCreateWorkspaceModal.value = true
}

function restoreWorkspaceSwitcherFocus(event: Event) {
  const trigger = workspaceSwitcherTrigger.value
  if (!trigger?.isConnected) return

  event.preventDefault()
  trigger.focus()
}

async function handleCreateWorkspace(name: string) {
  isCreatingWorkspace.value = true
  createWorkspaceError.value = null
  try {
    await workspace.createWorkspace(name, auth.accessToken)
    showCreateWorkspaceModal.value = false
    toast.success(t('workspace.createSuccess'))
  } catch (err) {
    const apiError = err as ApiError | null
    createWorkspaceError.value = t(
      apiError?.errorCategory === 'VALIDATION'
        ? 'workspace.createInvalidName'
        : 'workspace.createFailed',
    )
  } finally {
    isCreatingWorkspace.value = false
  }
}

async function handleConnectProvider(provider: ProviderCatalogItem) {
  if (provider.state !== 'AVAILABLE') return

  const action = getProviderPresentation(provider.provider).action
  if (
    action !== PROVIDER_ACTIONS.CONNECT_LINKEDIN_PERSONAL_PROFILE &&
    action !== PROVIDER_ACTIONS.CONNECT_THREADS_PERSONAL_PROFILE
  ) {
    return
  }

  try {
    await publishingStore.connectProviderPersonalProfile(
      provider.provider === 'threads' ? 'threads' : 'linkedin',
    )
  } catch {
    toast.error(t('channels.connectionFailed'))
  }
}

function onOpenSettings() {
  router.push('/settings').catch((err) => {
    console.error('Navigation to settings failed', err)
  })
}

async function handleResendVerification() {
  try {
    await auth.resendVerificationEmail()
  } catch (err) {
    console.error('Failed to resend verification email', err)
  }
}

function openCookieSettings() {
  showCookieSettings.value = true
}

function openChangelogModal(index?: number) {
  if (typeof index === 'number') {
    changelog.selectIndex(index)
  }
  showChangelogModal.value = true
}

function onStartTour() {
  startAppTour()
}

async function handleLogout() {
  try {
    await auth.logout()
  } catch (e) {
    console.error('Logout failed', e)
  } finally {
    try {
      await router.replace('/login')
    } catch (e) {
      console.error('Navigation failed', e)
    }
  }
}

onBeforeUnmount(() => {
  removeNavigationStart()
  removeNavigationEnd()
  removeNavigationError()
})
</script>

<template>
  <!--
    Skip-to-content link — FIRST focusable element in the shell. Hidden by
    default, surfaces on focus. Targets #main-content on the <main> below.
  -->
  <a
    href="#main-content"
    class="sr-only focus:not-sr-only focus:fixed focus:left-4 focus:top-4 focus:z-50 focus:rounded focus:bg-bg-surface focus:px-3 focus:py-2"
  >
    Skip to main content
  </a>

  <!-- SPA route announcer — announces page changes to screen readers -->
  <output
    aria-live="polite"
    aria-atomic="true"
    class="sr-only"
  >
    {{ pageTitle }}
  </output>

  <DashboardShell
    :nav="{ groups: navigationGroups }"
    @sign-out="handleLogout"
    @open-settings="onOpenSettings"
  >
    <template #header>
      <SidebarHeaderSection
        :active-workspace="workspace.activeWorkspace"
        :options="workspace.workspaces"
        :is-loading="workspace.isLoadingWorkspaces"
        data-tour="workspace-switcher"
        @select="selectWorkspace"
        @create="openCreateWorkspaceModal"
      />
    </template>

    <template #content>
      <SidebarGroup class="gap-2">
        <SidebarGroupLabel class="group-data-[collapsible=icon]:hidden">
          {{ $t('workspace.title') }}
        </SidebarGroupLabel>
        <SidebarMenu>
          <SidebarMenuItem>
            <SidebarNavSection
              :groups="navigationGroups"
              :total-queued-count="totalQueuedCount"
              data-tour="primary-navigation"
            />
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarGroup>

      <div class="mx-2 border-t border-sidebar-border group-data-[collapsible=icon]:mx-0" />

      <SidebarGroup class="gap-2">
        <SidebarGroupLabel class="group-data-[collapsible=icon]:hidden">
          {{ $t('channels.title') }}
        </SidebarGroupLabel>

        <SidebarChannelsSection
          :channels="sidebarChannels"
          :active-channel-id="extractFirstChannelId(route.query)"
          :total-queued-count="totalQueuedCount"
          :is-scheduler-route="isSchedulerRoute()"
          data-tour="channel-filters"
          @select-all="showAllChannels"
          @select-channel="selectChannel"
        />

        <SidebarConnectSection
          :providers="publishingStore.providerCatalog"
          @connect="handleConnectProvider"
        />
      </SidebarGroup>
    </template>

    <template #pwa>
      <InstallPrompt />
    </template>

    <template #account>
      <SidebarAccountSection
        :user="{
          displayName: auth.displayName,
          email: auth.user?.email ?? null,
          initials: auth.userInitials,
          isRefreshing: auth.isRefreshingProfile,
        }"
        :changelog-entries="changelog.entries.value"
        :unread-changelog-count="changelog.unreadCount.value"
        @open-settings="onOpenSettings"
        @open-changelog="openChangelogModal"
        @logout="handleLogout"
      />
    </template>

    <template #inset>
      <div class="flex min-h-0 min-w-0 flex-1 flex-col overflow-hidden">
        <AppHeader @start-tour="onStartTour" />

        <section
          v-if="shouldShowEmailVerificationBanner"
          role="alert"
          aria-label="Email verification required"
          class="mx-4 mt-4 rounded-xl border border-amber-400/40 bg-amber-400/10 px-4 py-3 text-sm text-amber-50 md:mx-6 lg:mx-8"
        >
          <div class="flex flex-col gap-3 md:flex-row md:items-start md:justify-between">
            <div class="space-y-1">
              <p class="font-semibold text-amber-100">
                {{ t('emailVerification.banner.title') }}
              </p>
              <p>{{ t('emailVerification.banner.description') }}</p>
              <p class="text-amber-100/80">
                {{ t('emailVerification.banner.instructions') }}
              </p>
              <p
                v-if="resendVerificationFeedback"
                aria-live="polite"
                class="font-medium text-amber-100"
              >
                {{ resendVerificationFeedback }}
              </p>
            </div>

            <button
              type="button"
              data-testid="resend-verification"
              class="inline-flex items-center justify-center rounded-lg border border-amber-300/60 px-3 py-2 font-medium text-amber-50 transition hover:bg-amber-300/10 disabled:cursor-not-allowed disabled:opacity-60"
              :disabled="isResendingVerification"
              @click="handleResendVerification"
            >
              {{
                isResendingVerification
                  ? t('emailVerification.banner.resending')
                  : t('emailVerification.banner.resend')
              }}
            </button>
          </div>
        </section>

        <main
          id="main-content"
          tabindex="-1"
          data-tour="main-content"
          :class="[
            'dot-grid flex-1 px-4 py-6 md:px-6 lg:px-8 lg:py-8',
            isSchedulerRoute() ? 'flex min-h-0 flex-col overflow-hidden' : 'overflow-y-auto',
          ]"
        >
          <output v-if="pendingNavigation" class="mb-4 block text-sm text-text-secondary">
            {{ t('nav.loadingSection') }}
          </output>
          <RouterView v-slot="{ Component }">
            <Suspense timeout="0">
              <div
                :key="String(route.meta.viewKey ?? route.fullPath)"
                :class="isSchedulerRoute() ? 'flex min-h-0 flex-1 flex-col' : ''"
              >
                <component :is="Component" />
              </div>
              <template #fallback>
                <div aria-live="polite" aria-atomic="true" class="mx-auto w-full max-w-7xl space-y-6">
                  <span class="sr-only">{{ t('nav.loadingSection') }}</span>
                  <div class="h-9 w-48 animate-pulse rounded-lg bg-bg-surface" />
                  <div class="h-4 w-80 max-w-full animate-pulse rounded bg-bg-surface" />
                  <div class="grid gap-4 md:grid-cols-3">
                    <div
                      v-for="index in 3"
                      :key="index"
                      class="h-32 animate-pulse rounded-xl border border-border-subtle bg-bg-surface"
                    />
                  </div>
                </div>
              </template>
            </Suspense>
          </RouterView>
        </main>

        <div class="flex items-center justify-center border-t border-border-subtle px-4 py-2">
          <button
            type="button"
            class="text-xs text-text-secondary transition-colors hover:text-text-display hover:underline"
            data-testid="cookie-settings-link"
            data-tour="cookie-settings"
            @click="openCookieSettings"
          >
            {{ t('consent.footer.cookieSettings') }}
          </button>
        </div>

        <UploadProgressToast />
        <UpdatePrompt />
        <Toaster position="bottom-right" :theme="settings.currentTheme" />
        <ConsentBanner />
        <CookieSettings v-model:open="showCookieSettings" />
        <CreateWorkspaceModal
          v-model:open="showCreateWorkspaceModal"
          :is-creating="isCreatingWorkspace"
          :error-message="createWorkspaceError"
          @close-auto-focus="restoreWorkspaceSwitcherFocus"
          @create="handleCreateWorkspace"
        />
        <ChangelogModal
          v-model:open="showChangelogModal"
          :status="changelog.status.value"
          :entries="changelog.entries.value"
          :active-entry="changelog.activeEntry.value"
          :active-index="changelog.activeIndex.value"
          :has-previous="changelog.hasPrevious.value"
          :has-next="changelog.hasNext.value"
          :locale="changelog.currentLocale.value"
          :full-changelog-url="changelog.fullChangelogUrl.value"
          @previous="changelog.selectPrevious()"
          @next="changelog.selectNext()"
          @retry="changelog.refresh()"
          @seen="changelog.markAsRead()"
        />
      </div>
    </template>
  </DashboardShell>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
