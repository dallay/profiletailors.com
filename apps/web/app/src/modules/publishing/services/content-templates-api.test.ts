import { beforeEach, describe, expect, it, vi } from 'vitest'
import {
  createContentTemplate,
  deleteContentTemplate,
  listContentTemplates,
  updateContentTemplate,
} from './content-templates-api'

const { apiFetch } = vi.hoisted(() => ({ apiFetch: vi.fn() }))

vi.mock('@modules/auth/infrastructure/auth.store', () => ({ useAuthStore: () => ({ apiFetch }) }))

describe('content-templates-api.ts', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('lists workspace templates through the authenticated workspace client', async () => {
    apiFetch.mockResolvedValue({ templates: [] })

    await expect(listContentTemplates()).resolves.toEqual({ templates: [] })
    expect(apiFetch).toHaveBeenCalledWith('/api/publishing/content-templates', {
      method: 'GET',
      workspaceScoped: true,
    })
  })

  it('sends template fields when creating a workspace template', async () => {
    apiFetch.mockResolvedValue({ id: 'template-1' })
    const input = { name: 'Weekly post', bodyText: 'Main content', callToAction: '', signature: '' }

    await createContentTemplate(input)

    expect(apiFetch).toHaveBeenCalledWith('/api/publishing/content-templates', {
      method: 'POST',
      workspaceScoped: true,
      body: JSON.stringify(input),
    })
  })

  it('updates and deletes only the selected template identifier', async () => {
    apiFetch.mockResolvedValue({ id: 'template-1' })
    const input = { name: 'Updated', bodyText: 'Updated body', callToAction: '', signature: '' }

    await updateContentTemplate('template/1', input)
    await deleteContentTemplate('template/1')

    expect(apiFetch).toHaveBeenNthCalledWith(1, '/api/publishing/content-templates/template%2F1', {
      method: 'PATCH',
      workspaceScoped: true,
      body: JSON.stringify(input),
    })
    expect(apiFetch).toHaveBeenNthCalledWith(2, '/api/publishing/content-templates/template%2F1', {
      method: 'DELETE',
      workspaceScoped: true,
    })
  })
})
