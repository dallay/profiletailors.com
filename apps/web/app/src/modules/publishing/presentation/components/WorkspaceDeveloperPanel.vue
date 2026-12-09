<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { KeyRound, Trash2, Webhook } from '@lucide/vue'
import {
  createWebhook,
  createWorkspaceApiKey,
  deleteWebhook,
  listWebhooks,
  listWorkspaceApiKeys,
  revokeWorkspaceApiKey,
  testWebhook,
  WEBHOOK_EVENTS,
  type CreatedWebhook,
  type CreatedWorkspaceApiKey,
  type WebhookEventType,
  type WebhookSummary,
  type WorkspaceApiKeySummary,
} from '@modules/publishing/services/developer-api'

const apiKeys = ref<WorkspaceApiKeySummary[]>([])
const webhooks = ref<WebhookSummary[]>([])

const newKeyName = ref('')
const revealedKey = ref<CreatedWorkspaceApiKey | null>(null)

const newHookName = ref('')
const newHookUrl = ref('')
const selectedEvents = ref<WebhookEventType[]>(['PUBLICATION_PUBLISHED'])
const revealedWebhook = ref<CreatedWebhook | null>(null)
const lastTestSignature = ref<string | null>(null)

function toggleEvent(event: WebhookEventType) {
  if (selectedEvents.value.includes(event)) {
    selectedEvents.value = selectedEvents.value.filter((item) => item !== event)
    return
  }
  selectedEvents.value = [...selectedEvents.value, event]
}

async function handleCreateKey() {
  if (!newKeyName.value.trim()) return
  const created = await createWorkspaceApiKey(newKeyName.value.trim())
  revealedKey.value = created
  apiKeys.value = [
    {
      id: created.id,
      name: created.name,
      keyPrefix: created.keyPrefix,
      revokedAt: null,
      createdAt: created.createdAt,
    },
    ...apiKeys.value,
  ]
  newKeyName.value = ''
}

async function handleRevokeKey(id: string) {
  await revokeWorkspaceApiKey(id)
  apiKeys.value = apiKeys.value.map((key) =>
    key.id === id ? { ...key, revokedAt: new Date().toISOString() } : key,
  )
}

async function handleCreateWebhook() {
  if (!newHookName.value.trim() || !newHookUrl.value.trim() || selectedEvents.value.length === 0) {
    return
  }
  const created = await createWebhook({
    name: newHookName.value.trim(),
    targetUrl: newHookUrl.value.trim(),
    events: selectedEvents.value,
  })
  revealedWebhook.value = created
  webhooks.value = [created, ...webhooks.value]
  newHookName.value = ''
  newHookUrl.value = ''
}

async function handleDeleteWebhook(id: string) {
  await deleteWebhook(id)
  webhooks.value = webhooks.value.filter((hook) => hook.id !== id)
}

async function handleTestWebhook(id: string) {
  const result = await testWebhook(id)
  lastTestSignature.value = result.signatureHeader
}

onMounted(async () => {
  const [keys, hooks] = await Promise.all([
    listWorkspaceApiKeys().catch(() => []),
    listWebhooks().catch(() => []),
  ])
  apiKeys.value = keys
  webhooks.value = hooks
})
</script>

<template>
  <div
    data-testid="workspace-developer-panel"
    class="rounded-xl border border-border-subtle bg-bg-surface p-6 space-y-6 shadow-sm"
  >
    <h2 class="text-xs font-semibold text-text-muted uppercase tracking-wider">
      Public API v1 Keys & Outgoing Webhooks
    </h2>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <section class="space-y-3">
        <div class="flex items-center gap-2 text-sm font-semibold text-text-display">
          <KeyRound class="w-4 h-4 text-text-secondary" />
          <h3>Workspace API Keys</h3>
        </div>

        <div class="flex items-center gap-2">
          <label for="dev-api-key-name" class="sr-only">API key name</label>
          <input
            id="dev-api-key-name"
            v-model="newKeyName"
            data-testid="dev-api-key-name-input"
            type="text"
            placeholder="Key name (e.g. Editorial CI)"
            class="flex-1 rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <button
            type="button"
            data-testid="dev-api-key-create-btn"
            class="px-3 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 cursor-pointer"
            @click="handleCreateKey"
          >
            Generate key
          </button>
        </div>

        <div
          v-if="revealedKey"
          data-testid="dev-api-key-revealed"
          class="rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-3 text-xs space-y-1"
        >
          <p class="font-medium text-emerald-400">Copy this API key now — it will not be shown again:</p>
          <code class="block font-mono text-[11px] break-all text-text-display">{{ revealedKey.rawKey }}</code>
        </div>

        <ul class="space-y-1.5">
          <li
            v-for="key in apiKeys"
            :key="key.id"
            class="flex items-center justify-between rounded-lg border border-border-subtle px-3 py-2 text-xs"
          >
            <div>
              <p class="font-medium text-text-display">{{ key.name }}</p>
              <p class="font-mono text-[11px] text-text-secondary">
                {{ key.keyPrefix }}… {{ key.revokedAt ? '(revoked)' : '(active)' }}
              </p>
            </div>
            <button
              v-if="!key.revokedAt"
              type="button"
              :data-testid="`revoke-api-key-${key.id}`"
              :aria-label="`Revoke API key ${key.name}`"
              class="text-text-muted hover:text-red-400 cursor-pointer"
              @click="handleRevokeKey(key.id)"
            >
              <Trash2 class="w-3.5 h-3.5" />
            </button>
          </li>
        </ul>
      </section>

      <section class="space-y-3">
        <div class="flex items-center gap-2 text-sm font-semibold text-text-display">
          <Webhook class="w-4 h-4 text-text-secondary" />
          <h3>Outgoing Webhooks</h3>
        </div>

        <div class="space-y-2">
          <label for="dev-webhook-name" class="sr-only">Webhook name</label>
          <input
            id="dev-webhook-name"
            v-model="newHookName"
            data-testid="dev-webhook-name-input"
            type="text"
            placeholder="Webhook name"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <label for="dev-webhook-url" class="sr-only">Webhook HTTPS URL</label>
          <input
            id="dev-webhook-url"
            v-model="newHookUrl"
            data-testid="dev-webhook-url-input"
            type="url"
            placeholder="https://hooks.example.com/profile-tailors"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <div class="flex flex-wrap gap-1.5">
            <button
              v-for="ev in WEBHOOK_EVENTS"
              :key="ev"
              type="button"
              :aria-pressed="selectedEvents.includes(ev)"
              class="rounded-full border px-2 py-0.5 font-mono text-[10px] cursor-pointer"
              :class="
                selectedEvents.includes(ev)
                  ? 'border-text-display bg-text-display text-bg-primary'
                  : 'border-border-subtle text-text-secondary'
              "
              @click="toggleEvent(ev)"
            >
              {{ ev }}
            </button>
          </div>
          <button
            type="button"
            data-testid="dev-webhook-create-btn"
            class="px-3 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 cursor-pointer"
            @click="handleCreateWebhook"
          >
            Add webhook
          </button>
        </div>

        <div
          v-if="revealedWebhook"
          data-testid="dev-webhook-secret"
          class="rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-3 text-xs space-y-1"
        >
          <p class="font-medium text-emerald-400">HMAC signing secret:</p>
          <code class="block font-mono text-[11px] break-all text-text-display">{{ revealedWebhook.signingSecret }}</code>
        </div>

        <p
          v-if="lastTestSignature"
          data-testid="dev-webhook-test-signature"
          class="font-mono text-[11px] text-primary-400 break-all"
        >
          Test signature: {{ lastTestSignature }}
        </p>

        <ul class="space-y-1.5">
          <li
            v-for="hook in webhooks"
            :key="hook.id"
            class="flex items-center justify-between gap-2 rounded-lg border border-border-subtle px-3 py-2 text-xs"
          >
            <div class="min-w-0">
              <p class="font-medium text-text-display truncate">{{ hook.name }}</p>
              <p class="font-mono text-[11px] text-text-secondary truncate">{{ hook.targetUrl }}</p>
            </div>
            <div class="flex items-center gap-2 shrink-0">
              <button
                type="button"
                :data-testid="`test-webhook-${hook.id}`"
                class="rounded border border-border-subtle px-2 py-0.5 text-[11px] hover:border-text-display cursor-pointer"
                @click="handleTestWebhook(hook.id)"
              >
                Test
              </button>
              <button
                type="button"
                :aria-label="`Delete webhook ${hook.name}`"
                class="text-text-muted hover:text-red-400 cursor-pointer"
                @click="handleDeleteWebhook(hook.id)"
              >
                <Trash2 class="w-3.5 h-3.5" />
              </button>
            </div>
          </li>
        </ul>
      </section>
    </div>
  </div>
</template>
