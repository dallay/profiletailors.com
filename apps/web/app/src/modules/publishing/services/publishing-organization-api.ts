import { z } from 'zod'
import { useAuthStore } from '@modules/auth'

export type ChannelSet = {
  id: string
  workspaceId: string
  name: string
  socialAccountIds: string[]
  createdAt: string | null
  updatedAt: string | null
}

export type Signature = {
  id: string
  workspaceId: string
  name: string
  bodyText: string
  isDefault: boolean
  createdAt: string | null
  updatedAt: string | null
}

export type PublicationTag = {
  id: string
  workspaceId: string
  name: string
  color: string
  createdAt: string | null
}

const channelSetSchema: z.ZodType<ChannelSet> = z.object({
  id: z.string(),
  workspaceId: z.string(),
  name: z.string(),
  socialAccountIds: z.array(z.string()),
  createdAt: z.string().nullable(),
  updatedAt: z.string().nullable(),
})

const signatureSchema: z.ZodType<Signature> = z.object({
  id: z.string(),
  workspaceId: z.string(),
  name: z.string(),
  bodyText: z.string(),
  isDefault: z.boolean(),
  createdAt: z.string().nullable(),
  updatedAt: z.string().nullable(),
})

const publicationTagSchema: z.ZodType<PublicationTag> = z.object({
  id: z.string(),
  workspaceId: z.string(),
  name: z.string(),
  color: z.string(),
  createdAt: z.string().nullable(),
})

const channelSetsResponseSchema = z.object({
  channelSets: z.array(channelSetSchema),
})

const signaturesResponseSchema = z.object({
  signatures: z.array(signatureSchema),
})

const tagsResponseSchema = z.object({
  tags: z.array(publicationTagSchema),
})

const assignedTagsResponseSchema = z.object({
  publicationId: z.string(),
  tagIds: z.array(z.string()),
})

export async function listChannelSets(): Promise<ChannelSet[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>('/api/publishing/channel-sets', {
    method: 'GET',
    workspaceScoped: true,
  })
  return channelSetsResponseSchema.parse(payload).channelSets
}

export async function createChannelSet(input: {
  name: string
  socialAccountIds: string[]
}): Promise<ChannelSet> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/channel-sets', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify(input),
  })
  return channelSetSchema.parse(await response.json())
}

export async function deleteChannelSet(id: string): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(`/api/publishing/channel-sets/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    workspaceScoped: true,
  })
}

export async function listSignatures(): Promise<Signature[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>('/api/publishing/signatures', {
    method: 'GET',
    workspaceScoped: true,
  })
  return signaturesResponseSchema.parse(payload).signatures
}

export async function createSignature(input: {
  name: string
  bodyText: string
  isDefault: boolean
}): Promise<Signature> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/signatures', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify(input),
  })
  return signatureSchema.parse(await response.json())
}

export async function deleteSignature(id: string): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(`/api/publishing/signatures/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    workspaceScoped: true,
  })
}

export async function listPublicationTags(): Promise<PublicationTag[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>('/api/publishing/tags', {
    method: 'GET',
    workspaceScoped: true,
  })
  return tagsResponseSchema.parse(payload).tags
}

export async function createPublicationTag(input: {
  name: string
  color?: string
}): Promise<PublicationTag> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/tags', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify(input),
  })
  return publicationTagSchema.parse(await response.json())
}

export async function deletePublicationTag(id: string): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(`/api/publishing/tags/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    workspaceScoped: true,
  })
}

export async function assignPublicationTags(
  publicationId: string,
  tagIds: string[],
): Promise<string[]> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(
    `/api/publishing/publications/${encodeURIComponent(publicationId)}/tags`,
    {
      method: 'PUT',
      workspaceScoped: true,
      body: JSON.stringify({ tagIds }),
    },
  )
  return assignedTagsResponseSchema.parse(await response.json()).tagIds
}
