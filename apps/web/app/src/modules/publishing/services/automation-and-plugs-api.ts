import { z } from 'zod'
import { useAuthStore } from '@modules/auth'

export const PLUG_TYPES = ['AUTO_COMMENT_LINK', 'AUTO_REPOST_THRESHOLD'] as const
export type ChannelPlugType = (typeof PLUG_TYPES)[number]

export type RssAutoPostFeed = {
  id: string
  socialAccountId: string
  name: string
  feedUrl: string
  autoQueue: boolean
  active: boolean
  lastPolledAt: string | null
  createdAt: string
}

export type ChannelPostPlug = {
  id: string
  socialAccountId: string
  plugType: ChannelPlugType
  configJson: string
  active: boolean
  createdAt: string
}

const rssFeedSchema: z.ZodType<RssAutoPostFeed> = z.object({
  id: z.string(),
  socialAccountId: z.string(),
  name: z.string(),
  feedUrl: z.string(),
  autoQueue: z.boolean(),
  active: z.boolean(),
  lastPolledAt: z.string().nullable(),
  createdAt: z.string(),
})

const plugSchema: z.ZodType<ChannelPostPlug> = z.object({
  id: z.string(),
  socialAccountId: z.string(),
  plugType: z.enum(PLUG_TYPES),
  configJson: z.string(),
  active: z.boolean(),
  createdAt: z.string(),
})

export async function listRssFeeds(): Promise<RssAutoPostFeed[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>('/api/publishing/rss-feeds', {
    method: 'GET',
    workspaceScoped: true,
  })
  return z.object({ feeds: z.array(rssFeedSchema) }).parse(payload).feeds
}

export async function createRssFeed(input: {
  socialAccountId: string
  name: string
  feedUrl: string
  autoQueue: boolean
}): Promise<RssAutoPostFeed> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/rss-feeds', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify(input),
  })
  return rssFeedSchema.parse(await response.json())
}

export async function deleteRssFeed(id: string): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(`/api/publishing/rss-feeds/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    workspaceScoped: true,
  })
}

export async function listChannelPlugs(): Promise<ChannelPostPlug[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>('/api/publishing/plugs', {
    method: 'GET',
    workspaceScoped: true,
  })
  return z.object({ plugs: z.array(plugSchema) }).parse(payload).plugs
}

export async function createChannelPlug(input: {
  socialAccountId: string
  plugType: ChannelPlugType
  configJson: string
}): Promise<ChannelPostPlug> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/plugs', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify(input),
  })
  return plugSchema.parse(await response.json())
}

export async function deleteChannelPlug(id: string): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(`/api/publishing/plugs/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    workspaceScoped: true,
  })
}
