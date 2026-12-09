import { z } from 'zod'
import { useAuthStore } from '@modules/auth'
import { resolveApiUrl } from '@modules/auth/infrastructure/auth-api'

export type ReviewComment = {
  id: string
  publicationId: string
  authorPrincipalId: string
  bodyText: string
  resolved: boolean
  resolvedAt: string | null
  createdAt: string
}

export type CreatedPreviewLink = {
  id: string
  publicationId: string
  token: string
  expiresAt: string
}

export type PublicPublicationPreview = {
  provider: string
  title: string | null
  bodyText: string | null
  status: string
  scheduledFor: string | null
  expiresAt: string
}

const reviewCommentSchema: z.ZodType<ReviewComment> = z.object({
  id: z.string(),
  publicationId: z.string(),
  authorPrincipalId: z.string(),
  bodyText: z.string(),
  resolved: z.boolean(),
  resolvedAt: z.string().nullable(),
  createdAt: z.string(),
})

const reviewCommentsResponseSchema = z.object({
  comments: z.array(reviewCommentSchema),
})

const createdPreviewLinkSchema: z.ZodType<CreatedPreviewLink> = z.object({
  id: z.string(),
  publicationId: z.string(),
  token: z.string(),
  expiresAt: z.string(),
})

const publicPreviewSchema: z.ZodType<PublicPublicationPreview> = z.object({
  provider: z.string(),
  title: z.string().nullable(),
  bodyText: z.string().nullable(),
  status: z.string(),
  scheduledFor: z.string().nullable(),
  expiresAt: z.string(),
})

export async function listReviewComments(publicationId: string): Promise<ReviewComment[]> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>(
    `/api/publishing/publications/${encodeURIComponent(publicationId)}/comments`,
    { method: 'GET', workspaceScoped: true },
  )
  return reviewCommentsResponseSchema.parse(payload).comments
}

export async function addReviewComment(
  publicationId: string,
  bodyText: string,
): Promise<ReviewComment> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(
    `/api/publishing/publications/${encodeURIComponent(publicationId)}/comments`,
    {
      method: 'POST',
      workspaceScoped: true,
      body: JSON.stringify({ bodyText }),
    },
  )
  return reviewCommentSchema.parse(await response.json())
}

export async function setReviewCommentResolved(
  publicationId: string,
  commentId: string,
  resolved: boolean,
): Promise<ReviewComment> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(
    `/api/publishing/publications/${encodeURIComponent(publicationId)}/comments/${encodeURIComponent(commentId)}`,
    {
      method: 'PATCH',
      workspaceScoped: true,
      body: JSON.stringify({ resolved }),
    },
  )
  return reviewCommentSchema.parse(await response.json())
}

export async function createPublicPreviewLink(
  publicationId: string,
  expiresInHours = 168,
): Promise<CreatedPreviewLink> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(
    `/api/publishing/publications/${encodeURIComponent(publicationId)}/preview-links`,
    {
      method: 'POST',
      workspaceScoped: true,
      body: JSON.stringify({ expiresInHours }),
    },
  )
  return createdPreviewLinkSchema.parse(await response.json())
}

export async function revokePublicPreviewLink(
  publicationId: string,
  linkId: string,
): Promise<void> {
  const auth = useAuthStore()
  await auth.apiFetchRaw(
    `/api/publishing/publications/${encodeURIComponent(publicationId)}/preview-links/${encodeURIComponent(linkId)}`,
    {
      method: 'DELETE',
      workspaceScoped: true,
    },
  )
}

export async function fetchPublicPublicationPreview(
  token: string,
): Promise<PublicPublicationPreview> {
  const response = await fetch(resolveApiUrl(`/api/public/previews/${encodeURIComponent(token)}`), {
    method: 'GET',
    headers: { Accept: 'application/vnd.api.v1+json, application/json' },
  })
  if (!response.ok) {
    throw new Error('This preview link is invalid, expired, or has been revoked.')
  }
  return publicPreviewSchema.parse(await response.json())
}
