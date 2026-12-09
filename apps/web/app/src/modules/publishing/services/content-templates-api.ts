import { z } from 'zod'
import { useAuthStore } from '@modules/auth'

export type ContentTemplate = {
  id: string
  workspaceId: string
  name: string
  bodyText: string
  callToAction: string | null
  signature: string | null
  createdAt: string
  updatedAt: string
}

export type ContentTemplateInput = {
  name: string
  bodyText: string
  callToAction: string
  signature: string
}

export type ContentTemplatesResult = {
  templates: ContentTemplate[]
}

const contentTemplateSchema: z.ZodType<ContentTemplate> = z.object({
  id: z.string(),
  workspaceId: z.string(),
  name: z.string(),
  bodyText: z.string(),
  callToAction: z.string().nullable(),
  signature: z.string().nullable(),
  createdAt: z.string(),
  updatedAt: z.string(),
})

const contentTemplatesResultSchema: z.ZodType<ContentTemplatesResult> = z.object({
  templates: z.array(contentTemplateSchema),
})

async function getJson<T>(path: string, schema: z.ZodType<T>): Promise<T> {
  const auth = useAuthStore()
  return schema.parse(
    await auth.apiFetch<unknown>(path, {
      method: 'GET',
      workspaceScoped: true,
    }),
  )
}

async function sendJson<T>(
  path: string,
  method: 'POST' | 'PATCH',
  body: ContentTemplateInput,
  schema: z.ZodType<T>,
): Promise<T> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(path, {
    method,
    workspaceScoped: true,
    body: JSON.stringify(body),
  })
  return schema.parse(await response.json())
}

export async function listContentTemplates(): Promise<ContentTemplatesResult> {
  return getJson('/api/publishing/content-templates', contentTemplatesResultSchema)
}

export async function createContentTemplate(input: ContentTemplateInput): Promise<ContentTemplate> {
  return sendJson('/api/publishing/content-templates', 'POST', input, contentTemplateSchema)
}

export async function updateContentTemplate(
  templateId: string,
  input: ContentTemplateInput,
): Promise<ContentTemplate> {
  return sendJson(
    `/api/publishing/content-templates/${encodeURIComponent(templateId)}`,
    'PATCH',
    input,
    contentTemplateSchema,
  )
}

export async function deleteContentTemplate(templateId: string): Promise<void> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(
    `/api/publishing/content-templates/${encodeURIComponent(templateId)}`,
    {
      method: 'DELETE',
      workspaceScoped: true,
    },
  )
  if (response.status !== 204) throw new Error('Content template deletion did not return 204.')
}
