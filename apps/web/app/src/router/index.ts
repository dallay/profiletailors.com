import { createRouter, createWebHistory } from 'vue-router'
import type { RouteLocationNormalized } from 'vue-router'
import HomeView from '@modules/dashboard/presentation/views/HomeView.vue'
import { useAuthStore } from '@modules/auth/infrastructure/auth.store'

function requiresAuth(route: RouteLocationNormalized) {
  return route.matched.length === 0 || route.meta.requiresAuth === true
}

function isGuestOnly(route: RouteLocationNormalized) {
  return route.meta.guestOnly === true
}

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@modules/auth/presentation/AuthView.vue'),
      meta: { guestOnly: true, standalone: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@modules/auth/presentation/AuthView.vue'),
      meta: { guestOnly: true, standalone: true },
    },
    {
      path: '/forgot-password',
      name: 'forgot-password',
      component: () => import('@modules/auth/presentation/ForgotPasswordView.vue'),
      meta: { guestOnly: true, standalone: true },
    },
    {
      path: '/reset-password',
      name: 'reset-password',
      component: () => import('@modules/auth/presentation/ResetPasswordView.vue'),
      meta: { standalone: true },
    },
    {
      path: '/verify-email',
      name: 'verify-email',
      component: () => import('@modules/auth/presentation/VerifyEmailView.vue'),
      meta: { standalone: true },
    },
    {
      path: '/invitations/accept',
      name: 'invitations-accept',
      component: () => import('../views/AcceptInvitationRoute.vue'),
      meta: { standalone: true },
    },
    {
      path: '/p/:token',
      name: 'public-preview',
      component: () => import('@modules/publishing/views/PublicPreviewView.vue'),
      meta: { standalone: true },
    },
    {
      path: '/integrations/connect/:token',
      name: 'public-channel-connect',
      component: () => import('@modules/publishing/views/PublicChannelConnectView.vue'),
      meta: { standalone: true },
    },
    {
      path: '/',
      name: 'dashboard',
      component: HomeView,
      meta: { requiresAuth: true },
    },
    {
      path: '/scheduler',
      redirect: (to) => ({
        name: 'scheduler-calendar-week',
        query: to.query,
      }),
      meta: { requiresAuth: true },
    },
    {
      path: '/scheduler/calendar/week',
      name: 'scheduler-calendar-week',
      component: () => import('@modules/publishing/views/SchedulerView.vue'),
      meta: { requiresAuth: true, viewKey: 'scheduler' },
    },
    {
      path: '/scheduler/calendar/month',
      name: 'scheduler-calendar-month',
      component: () => import('@modules/publishing/views/SchedulerView.vue'),
      meta: { requiresAuth: true, viewKey: 'scheduler' },
    },
    {
      path: '/scheduler/calendar/day',
      name: 'scheduler-calendar-day',
      component: () => import('@modules/publishing/views/SchedulerView.vue'),
      meta: { requiresAuth: true, viewKey: 'scheduler' },
    },
    {
      path: '/scheduler/list',
      name: 'scheduler-list',
      component: () => import('@modules/publishing/views/SchedulerView.vue'),
      meta: { requiresAuth: true, viewKey: 'scheduler' },
    },
    {
      path: '/analytics',
      name: 'analytics',
      component: () => import('@modules/dashboard/presentation/views/AnalyticsView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/shortlinks',
      name: 'shortlinks',
      component: () => import('@modules/shortlinks/presentation/views/ShortlinkAnalyticsView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/media',
      name: 'media',
      component: () => import('@modules/media/presentation/views/MediaLibraryView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/ideas',
      name: 'ideas',
      component: () => import('@modules/ideas/presentation/views/IdeasView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/governance/takedown',
      name: 'governance-takedown',
      component: () => import('@modules/governance/views/GovernanceTakedownView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/settings',
      name: 'settings',
      component: () => import('@modules/settings/presentation/SettingsView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/offline',
      name: 'offline',
      component: () => import('../views/OfflineView.vue'),
      meta: { standalone: true },
    },
    {
      path: '/integrations/:provider/callback',
      name: 'provider-callback',
      component: () => import('@modules/auth/presentation/LinkedInCallbackView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/integrations/linkedin/callback',
      name: 'linkedin-callback',
      component: () => import('@modules/auth/presentation/LinkedInCallbackView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      redirect: '/',
      meta: { requiresAuth: true },
    },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()

  if (!auth.sessionChecked) {
    await auth.hydrateSession()
  }

  if (requiresAuth(to) && auth.bootstrapState === 'unreachable') {
    return {
      path: '/offline',
      query: { redirect: to.fullPath },
    }
  }

  if (requiresAuth(to) && !auth.isAuthenticated) {
    return {
      path: '/login',
      query: { redirect: to.fullPath },
    }
  }

  if (isGuestOnly(to) && auth.isAuthenticated) {
    return '/'
  }

  return true
})

export default router
