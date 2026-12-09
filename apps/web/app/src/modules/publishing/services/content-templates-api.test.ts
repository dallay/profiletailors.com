import { beforeEach, describe, expect, it, vi } from 'vitest'
import {
  createContentTemplate,
  deleteContentTemplate,
  listContentTemplates,
  updateContentTemplate,
} from './content-templates-api'

const { apiFetch } = vi.hoisted(() => ({ apiFetch: vi.fn() }))
const { apiFetchRaw } = vi.hoisted(() => ({ apiFetchRaw: vi.fn() }))

vi.mock('@modules/auth', () => ({
  useAuthStore: () => ({ apiFetch, apiFetchRaw }),
}))

const template = {
  id: 'template-1',
  workspaceId: 'workspace-1',
  name: 'Weekly post',
  bodyText: 'Main content',
  callToAction: null,
  signature: null,
  createdAt: '2026-08-01T00:00:00Z',
  updatedAt: '2026-08-01T00:00:00Z',
}

describe('content-templates-api.ts', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('lists workspace templates through the authenticated workspace client', async () => {
    apiFetch.mockResolvedValue({ templates: [template] })

    await expect(listContentTemplates()).resolves.toEqual({ templates: [template] })
    expect(apiFetch).toHaveBeenCalledWith('/api/publishing/content-templates', {
      method: 'GET',
      workspaceScoped: true,
    })
  })

  it('sends template fields when creating a workspace template', async () => {
    apiFetchRaw.mockResolvedValue(new Response(JSON.stringify(template), { status: 201 }))
    const input = { name: 'Weekly post', bodyText: 'Main content', callToAction: '', signature: '' }

    await expect(createContentTemplate(input)).resolves.toEqual(template)

    expect(apiFetchRaw).toHaveBeenCalledWith('/api/publishing/content-templates', {
      method: 'POST',
      workspaceScoped: true,
      body: JSON.stringify(input),
    })
  })

  it('rejects malformed list responses', async () => {
    apiFetch.mockResolvedValue({ templates: [{ ...template, name: 7 }] })

    await expect(listContentTemplates()).rejects.toThrow()
  })

  it('rejects malformed create responses', async () => {
    apiFetchRaw.mockResolvedValue(
      new Response(JSON.stringify({ ...template, workspaceId: null }), { status: 201 }),
    )

    await expect(
      createContentTemplate({
        name: 'Weekly post',
        bodyText: 'Main content',
        callToAction: '',
        signature: '',
      }),
    ).rejects.toThrow()
  })

  it('rejects malformed update responses', async () => {
    apiFetchRaw.mockResolvedValue(
      new Response(JSON.stringify({ ...template, updatedAt: 123 }), { status: 200 }),
    )

    await expect(
      updateContentTemplate('template-1', {
        name: 'Updated',
        bodyText: 'Updated body',
        callToAction: '',
        signature: '',
      }),
    ).rejects.toThrow()
  })

  it('updates and deletes only the selected template identifier', async () => {
    apiFetchRaw
      .mockResolvedValueOnce(new Response(JSON.stringify(template), { status: 200 }))
      .mockResolvedValueOnce(new Response(null, { status: 204 }))
    const input = { name: 'Updated', bodyText: 'Updated body', callToAction: '', signature: '' }

    await updateContentTemplate('template/1', input)
    await deleteContentTemplate('template/1')

    expect(apiFetchRaw).toHaveBeenNthCalledWith(
      1,
      '/api/publishing/content-templates/template%2F1',
      {
        method: 'PATCH',
        workspaceScoped: true,
        body: JSON.stringify(input),
      },
    )
    expect(apiFetchRaw).toHaveBeenNthCalledWith(
      2,
      '/api/publishing/content-templates/template%2F1',
      {
        method: 'DELETE',
        workspaceScoped: true,
      },
    )
  })

  it('requires the delete endpoint to return 204 without parsing a JSON body', async () => {
    apiFetchRaw.mockResolvedValue(new Response(JSON.stringify(template), { status: 200 }))

    await expect(deleteContentTemplate('template-1')).rejects.toThrow(
      'Content template deletion did not return 204.',
    )
  })
})
