import { z } from 'zod'
import { useAuthStore } from '@modules/auth'

export const WEBHOOK_EVENTS = [
  'PUBLICATION_PUBLISHED',
  'PUBLICATION_FAILED',
  'CHANNEL_DISCONNECTED',
] as const

export type WebhookEventType = (typeof WEBHOOK_EVENTS)[number]

export type WorkspaceApiKeySummary = {
  id: string
  name: string
  keyPrefix: string
  revokedAt: string | null
  createdAt: string
}

export type CreatedWorkspaceApiKey = {
  id: string
  name: string
  keyPrefix: string
  rawKey: string
  createdAt: string
}

export type WebhookSummary = {
  id: string
  name: string
  targetUrl: string
  events: WebhookEventType[]
  active: boolean
  createdAt: string
}

export type CreatedWebhook = WebhookSummary & {
  signingSecret: string
}

export type WebhookTestResult = {
  webhookId: string
  signatureHeader: string
  timestampEpochSeconds: number
  payload: string
}

const webhookEventSchema = z.enum(WEBHOOK_EVENTS)

const apiKeySummarySchema: z.ZodType<WorkspaceApiKeySummary> = z.object({
  id: z.string(),
  name: z.string(),
  keyPrefix: z.string(),
  revokedAt: z.string().nullable(),
  createdAt: z.string(),
})

const createdApiKeySchema: z.ZodType<CreatedWorkspaceApiKey> = z.object({
  id: z.string(),
  name: z.string(),
  keyPrefix: z.string(),
  rawKey: z.string(),
  createdAt: z.string(),
})

const webhookSummarySchema: z.ZodType<WebhookSummary> = z.object({
  id: z.string(),
  name: z.string(),
  targetUrl: z.string(),
  events: z.array(webhookEventSchema),
  active: z.boolean(),
  createdAt: z.string(),
})

const createdWebhookSchema: z.ZodType<CreatedWebhook> = webhookSummarySchema.and(
  z.object({ signingSecret: z.string() }),
)

const webhookTestSchema: z.ZodType<WebhookTestResult> = z.object({
  webhookId: z.string(),
  signatureHeader: z.string(),
  timestampEpochSeconds: z.number(),
  payload: z.string(),
})

export async function listWorkspaceApiKeys(): Promise<WorkspaceApiKeySummary[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>('/api/publishing/developer/api-keys', {
    method: 'GET',
    workspaceScoped: true,
  })
  return z.object({ apiKeys: z.array(apiKeySummarySchema) }).parse(payload).apiKeys
}

export async function createWorkspaceApiKey(name: string): Promise<CreatedWorkspaceApiKey> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/developer/api-keys', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify({ name }),
  })
  return createdApiKeySchema.parse(await response.json())
}

export async function revokeWorkspaceApiKey(id: string): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(`/api/publishing/developer/api-keys/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    workspaceScoped: true,
  })
}

export async function listWebhooks(): Promise<WebhookSummary[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>('/api/publishing/developer/webhooks', {
    method: 'GET',
    workspaceScoped: true,
  })
  return z.object({ webhooks: z.array(webhookSummarySchema) }).parse(payload).webhooks
}

export async function createWebhook(input: {
  name: string
  targetUrl: string
  events: WebhookEventType[]
}): Promise<CreatedWebhook> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/developer/webhooks', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify(input),
  })
  return createdWebhookSchema.parse(await response.json())
}

export async function deleteWebhook(id: string): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(`/api/publishing/developer/webhooks/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    workspaceScoped: true,
  })
}

export async function testWebhook(id: string): Promise<WebhookTestResult> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(
    `/api/publishing/developer/webhooks/${encodeURIComponent(id)}/test`,
    {
      method: 'POST',
      workspaceScoped: true,
    },
  )
  return webhookTestSchema.parse(await response.json())
}
