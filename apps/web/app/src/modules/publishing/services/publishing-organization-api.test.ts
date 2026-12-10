import { beforeEach, describe, expect, it, vi } from 'vitest'
import {
  assignPublicationTags,
  createChannelSet,
  createPublicationTag,
  createSignature,
  listChannelSets,
  listPublicationTags,
  listSignatures,
} from './publishing-organization-api'

const apiFetchMock = vi.fn()
const apiFetchRawMock = vi.fn()

vi.mock('@modules/auth', () => ({
  useAuthStore: () => ({
    apiFetch: apiFetchMock,
    apiFetchRaw: apiFetchRawMock,
  }),
}))

describe('publishing-organization-api', () => {
  beforeEach(() => {
    apiFetchMock.mockReset()
    apiFetchRawMock.mockReset()
  })

  it('lists and creates channel sets', async () => {
    apiFetchMock.mockResolvedValueOnce({
      channelSets: [
        {
          id: 'set-1',
          workspaceId: 'ws-1',
          name: 'Core',
          socialAccountIds: ['acc-1'],
          createdAt: null,
          updatedAt: null,
        },
      ],
    })
    apiFetchRawMock.mockResolvedValueOnce({
      json: async () => ({
        id: 'set-2',
        workspaceId: 'ws-1',
        name: 'Launch',
        socialAccountIds: ['acc-1', 'acc-2'],
        createdAt: null,
        updatedAt: null,
      }),
    })

    const list = await listChannelSets()
    const created = await createChannelSet({
      name: 'Launch',
      socialAccountIds: ['acc-1', 'acc-2'],
    })

    expect(list).toHaveLength(1)
    expect(created.name).toBe('Launch')
  })

  it('lists and creates signatures', async () => {
    apiFetchMock.mockResolvedValueOnce({ signatures: [] })
    apiFetchRawMock.mockResolvedValueOnce({
      json: async () => ({
        id: 'sig-1',
        workspaceId: 'ws-1',
        name: 'Default',
        bodyText: '— Profile Tailors',
        isDefault: true,
        createdAt: null,
        updatedAt: null,
      }),
    })

    expect(await listSignatures()).toEqual([])
    const created = await createSignature({
      name: 'Default',
      bodyText: '— Profile Tailors',
      isDefault: true,
    })
    expect(created.isDefault).toBe(true)
  })

  it('lists, creates, and assigns publication tags', async () => {
    apiFetchMock.mockResolvedValueOnce({ tags: [] })
    apiFetchRawMock
      .mockResolvedValueOnce({
        json: async () => ({
          id: 'tag-1',
          workspaceId: 'ws-1',
          name: 'Release',
          color: '#10b981',
          createdAt: null,
        }),
      })
      .mockResolvedValueOnce({
        json: async () => ({
          publicationId: 'pub-1',
          tagIds: ['tag-1'],
        }),
      })

    expect(await listPublicationTags()).toEqual([])
    const tag = await createPublicationTag({ name: 'Release', color: '#10b981' })
    const assigned = await assignPublicationTags('pub-1', [tag.id])
    expect(assigned).toEqual(['tag-1'])
  })
})
