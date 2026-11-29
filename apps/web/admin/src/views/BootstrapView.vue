<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ApiRequestError, apiFetch, ensureApiSuccess, resolveApiUrl } from '@/lib/api'

const BOOTSTRAP_TOKEN_STORAGE_KEY = 'pt.admin.bootstrap.token'

const { t } = useI18n()
const { token: invitationToken, storageFailed } = consumeInvitationToken()
const storageReadFailed = storageFailed && !invitationToken
const currentTermsVersion = ref<string | null>(null)
const verifiedEmail = ref<string | null>(null)
const acceptedTerms = ref(false)
const loading = ref(!storageReadFailed)
const pending = ref(false)
const completed = ref(false)
const error = ref<string | null>(null)
const errorAlert = ref<HTMLElement | null>(null)

if (!storageReadFailed) {
  onMounted(loadRequirements)
}

async function loadRequirements(): Promise<void> {
  try {
    const [requirementsResponse, onboardingResponse] = await Promise.all([
      apiFetch('/api/bootstrap/requirements'),
      apiFetch('/api/auth/onboarding-session?client=pt-admin'),
    ])
    const requirementsPayload: unknown = await ensureApiSuccess(requirementsResponse).then((r) => r.json())
    if (!isBootstrapRequirements(requirementsPayload)) {
      throw new Error('Invalid bootstrap requirements response')
    }
    currentTermsVersion.value = requirementsPayload.currentTermsVersion

    if (onboardingResponse.ok) {
      const onboardingPayload: unknown = await onboardingResponse.json()
      if (isOnboardingSession(onboardingPayload) && onboardingPayload.active && onboardingPayload.email) {
        verifiedEmail.value = onboardingPayload.email
      }
    }
  } catch {
    error.value = 'requirementsUnavailable'
  } finally {
    loading.value = false
  }
}

async function startKeycloakBootstrap(): Promise<void> {
  const claimCompleted = error.value === 'signInAgain'
  if (storageFailed && !claimCompleted) {
    error.value = 'tokenStorageUnavailable'
    await nextTick()
    errorAlert.value?.focus()
    return
  }
  const returnTo = claimCompleted ? '/' : '/bootstrap'
  window.location.assign(`${resolveApiUrl('/oauth2/authorization/pt-admin')}?returnTo=${encodeURIComponent(returnTo)}`)
}

async function submit(): Promise<void> {
  if (
    pending.value ||
    loading.value ||
    !invitationToken ||
    !verifiedEmail.value ||
    !currentTermsVersion.value ||
    !acceptedTerms.value
  ) {
    return
  }

  pending.value = true
  error.value = null
  try {
    const csrfResponse = await ensureApiSuccess(await apiFetch('/api/auth/csrf'))
    const csrfPayload: unknown = await csrfResponse.json()
    const csrfToken = isCsrfResponse(csrfPayload) ? csrfPayload.token : ''
    await ensureApiSuccess(
      await apiFetch('/api/bootstrap/complete', {
        method: 'POST',
        headers: csrfToken ? { 'X-CSRF-TOKEN': csrfToken } : {},
        body: JSON.stringify({
          invitationToken,
          acceptedTermsVersion: currentTermsVersion.value,
        }),
      }),
    )
    clearStoredInvitationToken()
    completed.value = true
  } catch (requestError) {
    if (requestError instanceof ApiRequestError && requestError.status === 401) {
      verifiedEmail.value = null
      error.value = requestError.code === 'ONBOARDING_SIGN_IN_AGAIN' ? 'signInAgain' : 'genericError'
    } else {
      error.value =
        requestError instanceof ApiRequestError && requestError.code === 'BOOTSTRAP_UNAVAILABLE'
          ? 'unavailable'
          : 'genericError'
    }
    await nextTick()
    errorAlert.value?.focus()
  } finally {
    pending.value = false
  }
}

function consumeInvitationToken(): { token: string | null; storageFailed: boolean } {
  const fragmentToken = window.location.hash.slice(1)
  if (window.location.hash) {
    window.history.replaceState(
      window.history.state,
      '',
      `${window.location.pathname}${window.location.search}`,
    )
  }
  if (fragmentToken) {
    try {
      window.sessionStorage.setItem(BOOTSTRAP_TOKEN_STORAGE_KEY, fragmentToken)
    } catch {
      return { token: fragmentToken, storageFailed: true }
    }
    return { token: fragmentToken, storageFailed: false }
  }
  try {
    return { token: window.sessionStorage.getItem(BOOTSTRAP_TOKEN_STORAGE_KEY) || null, storageFailed: false }
  } catch {
    return { token: null, storageFailed: true }
  }
}

function clearStoredInvitationToken(): void {
  try {
    window.sessionStorage.removeItem(BOOTSTRAP_TOKEN_STORAGE_KEY)
  } catch {
  }
}

function isBootstrapRequirements(value: unknown): value is { currentTermsVersion: string } {
  return (
    typeof value === 'object' &&
    value !== null &&
    'currentTermsVersion' in value &&
    typeof value.currentTermsVersion === 'string'
  )
}

function isOnboardingSession(value: unknown): value is { active: boolean; email: string | null } {
  return (
    typeof value === 'object' &&
    value !== null &&
    'active' in value &&
    typeof value.active === 'boolean' &&
    'email' in value &&
    (value.email === null || typeof value.email === 'string')
  )
}

function isCsrfResponse(value: unknown): value is { token: string } {
  return typeof value === 'object' && value !== null && 'token' in value && typeof value.token === 'string'
}
</script>

<template>
  <main class="auth-shell dot-grid flex min-h-screen items-center justify-center bg-bg-primary px-4 py-10 text-text-body">
    <section class="w-full max-w-lg rounded-[28px] border border-border-subtle bg-bg-surface p-6 sm:p-8">
      <header class="mb-8 space-y-3 text-center">
        <p class="label-mono text-text-secondary">Profile Tailors</p>
        <h1 class="text-2xl font-semibold text-text-display">{{ t('bootstrap.title') }}</h1>
        <p class="text-sm text-text-secondary">{{ t('bootstrap.description') }}</p>
      </header>

      <output v-if="loading" data-testid="bootstrap-loading" class="block text-sm text-text-secondary">
        {{ t('bootstrap.loading') }}
      </output>

      <div v-else-if="completed" data-testid="bootstrap-complete" class="space-y-4">
        <output class="block rounded-2xl border border-border-visible px-4 py-3 text-sm text-text-body">
          {{ t('bootstrap.completed') }}
        </output>
        <a
          href="/"
          class="flex min-h-11 w-full items-center justify-center rounded-2xl bg-text-display px-4 font-semibold text-bg-primary"
        >
          {{ t('bootstrap.openDashboard') }}
        </a>
      </div>

      <p v-else-if="storageReadFailed" role="alert" data-testid="bootstrap-error" class="mb-5 rounded-2xl border border-error/30 bg-error/10 px-4 py-3 text-sm text-error">
        {{ t('bootstrap.tokenStorageUnavailable') }}
      </p>

      <template v-else>
        <p v-if="error && error !== 'requirementsUnavailable'" ref="errorAlert" role="alert" tabindex="-1" data-testid="bootstrap-error" class="mb-5 rounded-2xl border border-error/30 bg-error/10 px-4 py-3 text-sm text-error">
          {{ t(`bootstrap.${error}`) }}
        </p>

        <p v-if="error === 'requirementsUnavailable'" role="alert" data-testid="bootstrap-requirements-error" class="mb-5 text-sm text-error">
          {{ t(`bootstrap.${error}`) }}
        </p>

        <div v-else-if="!verifiedEmail" class="space-y-5" data-testid="bootstrap-keycloak-step">
          <p class="rounded-2xl border border-border-visible px-4 py-3 text-sm text-text-secondary">
            {{ t('bootstrap.signInPrompt') }}
          </p>
          <button
            type="button"
            data-testid="bootstrap-keycloak-login"
            class="min-h-11 w-full rounded-2xl bg-text-display px-4 font-semibold text-bg-primary"
            @click="startKeycloakBootstrap"
          >
            {{ t('bootstrap.signInAction') }}
          </button>
        </div>

        <form v-else class="space-y-5" name="platform-bootstrap" data-testid="bootstrap-form" :aria-busy="pending" @submit.prevent="submit">
          <p class="rounded-2xl border border-border-visible px-4 py-3 text-sm text-text-body" data-testid="bootstrap-verified-email">
            {{ t('bootstrap.verifiedAccount', { email: verifiedEmail }) }}
          </p>

          <p v-if="currentTermsVersion" class="rounded-2xl border border-border-visible px-4 py-3 text-sm text-text-secondary" data-testid="bootstrap-terms-version">
            {{ t('bootstrap.termsVersion', { version: currentTermsVersion }) }}
          </p>

          <label class="flex min-h-11 items-start gap-3 text-sm text-text-body">
            <input
              v-model="acceptedTerms"
              type="checkbox"
              name="acceptedTerms"
              required
              data-testid="bootstrap-terms-accepted"
              class="mt-1 size-4 accent-text-display focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-text-display"
            >
            <span>{{ t('bootstrap.termsAcceptance') }}</span>
          </label>

          <button
            type="submit"
            :disabled="pending || loading || !acceptedTerms"
            class="min-h-11 w-full rounded-2xl bg-text-display px-4 font-semibold text-bg-primary disabled:opacity-60"
          >
            {{ t(pending ? 'bootstrap.submitting' : 'bootstrap.submit') }}
          </button>
        </form>
      </template>
    </section>
  </main>
</template>
