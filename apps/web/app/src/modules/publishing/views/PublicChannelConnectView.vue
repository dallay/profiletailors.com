<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  fetchPublicConnectLink,
  initiatePublicConnectLink,
  type PublicConnectLinkInfo,
} from '@modules/publishing/services/channel-connect-links-api'

const route = useRoute()
const linkInfo = ref<PublicConnectLinkInfo | null>(null)
const loading = ref(true)
const initiating = ref(false)
const errorMessage = ref<string | null>(null)
const initiatedUrl = ref<string | null>(null)

const rawToken = typeof route.params.token === 'string' ? route.params.token : ''

async function startConnect() {
  if (!linkInfo.value || !rawToken || initiating.value) return
  initiating.value = true
  errorMessage.value = null
  try {
    const providerSlug = linkInfo.value.provider.toLowerCase()
    const redirectUri = `${window.location.origin}/integrations/${providerSlug}/callback`
    const result = await initiatePublicConnectLink(rawToken, redirectUri)
    initiatedUrl.value = result.authorizationUrl
  } catch (err) {
    errorMessage.value =
      err instanceof Error ? err.message : 'Failed to start OAuth connection.'
  } finally {
    initiating.value = false
  }
}

onMounted(async () => {
  if (!rawToken) {
    errorMessage.value = 'This connection link is invalid.'
    loading.value = false
    return
  }
  try {
    linkInfo.value = await fetchPublicConnectLink(rawToken)
  } catch (err) {
    errorMessage.value =
      err instanceof Error ? err.message : 'Unable to load this connection link.'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <main class="min-h-screen bg-bg-primary text-text-body flex items-center justify-center p-6">
    <div class="w-full max-w-md rounded-2xl border border-border-subtle bg-bg-surface p-6 space-y-5 shadow-lg">
      <header class="space-y-1">
        <p class="font-mono text-[10px] uppercase tracking-widest text-text-secondary">
          Profile Tailors • Single-Use Connect Link
        </p>
        <h1 class="text-xl font-semibold text-text-display">
          Connect Social Account
        </h1>
      </header>

      <div v-if="loading" class="text-sm text-text-secondary py-4">
        Validating connection link...
      </div>

      <div
        v-else-if="errorMessage"
        role="alert"
        data-testid="public-connect-error"
        class="rounded-xl border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400"
      >
        {{ errorMessage }}
      </div>

      <div v-else-if="linkInfo" data-testid="public-connect-card" class="space-y-4">
        <p class="text-sm text-text-secondary">
          You have been invited to connect a
          <strong class="text-text-display capitalize">{{ linkInfo.provider.toLowerCase() }}</strong>
          channel to a Profile Tailors workspace. This link can only be used once.
        </p>

        <div v-if="initiatedUrl" data-testid="public-connect-ready" class="space-y-2">
          <a
            :href="initiatedUrl"
            class="inline-flex w-full justify-center rounded-xl bg-primary-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-primary-500"
          >
            Continue to {{ linkInfo.provider }}
          </a>
        </div>

        <button
          v-else
          type="button"
          data-testid="public-connect-start-btn"
          :disabled="initiating"
          class="w-full rounded-xl bg-primary-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-primary-500 disabled:opacity-50 cursor-pointer"
          @click="startConnect"
        >
          {{ initiating ? 'Starting OAuth...' : `Connect ${linkInfo.provider}` }}
        </button>
      </div>
    </div>
  </main>
</template>
