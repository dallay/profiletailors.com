<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  fetchPublicPublicationPreview,
  type PublicPublicationPreview,
} from '@modules/publishing/services/publication-review-api'

const route = useRoute()
const preview = ref<PublicPublicationPreview | null>(null)
const loading = ref(true)
const errorMessage = ref<string | null>(null)

const formattedScheduledFor = computed(() => {
  if (!preview.value?.scheduledFor) return null
  return new Date(preview.value.scheduledFor).toLocaleString(undefined, {
    weekday: 'short',
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
})

onMounted(async () => {
  const rawToken = typeof route.params.token === 'string' ? route.params.token : ''
  if (!rawToken) {
    errorMessage.value = 'This preview link is invalid.'
    loading.value = false
    return
  }
  try {
    preview.value = await fetchPublicPublicationPreview(rawToken)
  } catch (err) {
    errorMessage.value =
      err instanceof Error ? err.message : 'Unable to load this preview link.'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <main class="min-h-screen bg-bg-primary text-text-body flex items-center justify-center p-6">
    <div class="w-full max-w-xl rounded-2xl border border-border-subtle bg-bg-surface p-6 space-y-5 shadow-lg">
      <header class="flex items-center justify-between gap-3 border-b border-border-subtle pb-4">
        <div>
          <p class="font-mono text-[10px] uppercase tracking-widest text-text-secondary">
            Profile Tailors • Shared Preview
          </p>
          <h1 class="text-lg font-semibold text-text-display mt-1">
            {{ preview?.title || 'Publication Preview' }}
          </h1>
        </div>
        <span
          v-if="preview"
          data-testid="public-preview-provider"
          class="rounded-full border border-border-subtle bg-bg-subtle px-3 py-1 font-mono text-[11px] uppercase text-text-display"
        >
          {{ preview.provider }}
        </span>
      </header>

      <div v-if="loading" class="text-sm text-text-secondary py-6 text-center">
        Loading preview...
      </div>

      <div
        v-else-if="errorMessage"
        role="alert"
        data-testid="public-preview-error"
        class="rounded-xl border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400"
      >
        {{ errorMessage }}
      </div>

      <article v-else-if="preview" data-testid="public-preview-card" class="space-y-4">
        <div class="flex flex-wrap items-center gap-3 text-xs text-text-secondary">
          <span>Status: <strong class="text-text-display">{{ preview.status }}</strong></span>
          <span v-if="formattedScheduledFor">
            Scheduled: <strong class="text-text-display">{{ formattedScheduledFor }}</strong>
          </span>
        </div>

        <div class="rounded-xl border border-border-subtle bg-bg-primary p-4 whitespace-pre-wrap text-sm leading-relaxed text-text-display">
          {{ preview.bodyText || 'No copy provided.' }}
        </div>
      </article>
    </div>
  </main>
</template>
