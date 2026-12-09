import { z } from 'zod'
import { useAuthStore } from '@modules/auth'
import { resolveApiUrl } from '@modules/auth/infrastructure/auth-api'

export type CreatedConnectLink = {
  id: string
  provider: string
  token: string
  expiresAt: string
}

export type PublicConnectLinkInfo = {
  provider: string
  expiresAt: string
}

export type PublicConnectInitiation = {
  provider: string
  authorizationUrl: string
  state: string
  expiresAt: string
}

const createdConnectLinkSchema: z.ZodType<CreatedConnectLink> = z.object({
  id: z.string(),
  provider: z.string(),
  token: z.string(),
  expiresAt: z.string(),
})

const publicConnectLinkSchema: z.ZodType<PublicConnectLinkInfo> = z.object({
  provider: z.string(),
  expiresAt: z.string(),
})

const publicConnectInitiationSchema: z.ZodType<PublicConnectInitiation> = z.object({
  provider: z.string(),
  authorizationUrl: z.string(),
  state: z.string(),
  expiresAt: z.string(),
})

export async function createChannelConnectLink(
  provider: string,
  expiresInHours = 24,
): Promise<CreatedConnectLink> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw('/api/publishing/channels/connect-links', {
    method: 'POST',
    workspaceScoped: true,
    body: JSON.stringify({ provider: provider.toUpperCase(), expiresInHours }),
  })
  return createdConnectLinkSchema.parse(await response.json())
}

export async function fetchPublicConnectLink(token: string): Promise<PublicConnectLinkInfo> {
  const response = await fetch(
    resolveApiUrl(`/api/public/connect-links/${encodeURIComponent(token)}`),
    {
      method: 'GET',
      headers: { Accept: 'application/vnd.api.v1+json, application/json' },
    },
  )
  if (!response.ok) {
    throw new Error('This connection link is invalid, expired, or has already been used.')
  }
  return publicConnectLinkSchema.parse(await response.json())
}

export async function initiatePublicConnectLink(
  token: string,
  redirectUri: string,
): Promise<PublicConnectInitiation> {
  const response = await fetch(
    resolveApiUrl(`/api/public/connect-links/${encodeURIComponent(token)}/initiate`),
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/vnd.api.v1+json, application/json',
      },
      body: JSON.stringify({ redirectUri }),
    },
  )
  if (!response.ok) {
    throw new Error('Unable to start channel connection. The link may have already been used.')
  }
  return publicConnectInitiationSchema.parse(await response.json())
}
