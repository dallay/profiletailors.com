import { useAuthStore } from '@modules/auth/infrastructure/auth.store'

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

async function request<T>(path: string, options?: { method?: string; body?: object }): Promise<T> {
  const auth = useAuthStore()
  return await auth.apiFetch<T>(path, {
    method: options?.method ?? 'GET',
    workspaceScoped: true,
    ...(options?.body ? { body: JSON.stringify(options.body) } : {}),
  })
}

export async function listContentTemplates(): Promise<ContentTemplatesResult> {
  return request<ContentTemplatesResult>('/api/publishing/content-templates')
}

export async function createContentTemplate(input: ContentTemplateInput): Promise<ContentTemplate> {
  return request<ContentTemplate>('/api/publishing/content-templates', {
    method: 'POST',
    body: input,
  })
}

export async function updateContentTemplate(
  templateId: string,
  input: ContentTemplateInput,
): Promise<ContentTemplate> {
  return request<ContentTemplate>(
    `/api/publishing/content-templates/${encodeURIComponent(templateId)}`,
    {
      method: 'PATCH',
      body: input,
    },
  )
}

export async function deleteContentTemplate(templateId: string): Promise<void> {
  await request<void>(`/api/publishing/content-templates/${encodeURIComponent(templateId)}`, {
    method: 'DELETE',
  })
}
