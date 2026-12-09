import { beforeEach, describe, expect, it, vi } from 'vitest'
import {
  getChannelPostingSchedule,
  resolveChannelNextSlot,
  updateChannelPostingSchedule,
} from './channel-posting-slots-api'

const apiFetchMock = vi.fn()
const apiFetchRawMock = vi.fn()

vi.mock('@modules/auth', () => ({
  useAuthStore: () => ({
    apiFetch: apiFetchMock,
    apiFetchRaw: apiFetchRawMock,
  }),
}))

describe('channel-posting-slots-api', () => {
  beforeEach(() => {
    apiFetchMock.mockReset()
    apiFetchRawMock.mockReset()
  })

  it('fetches and parses channel posting schedule', async () => {
    apiFetchMock.mockResolvedValueOnce({
      socialAccountId: 'chan-1',
      timezone: 'Europe/Madrid',
      slots: [{ dayOfWeek: 'MONDAY', time: '09:00' }],
      updatedAt: '2026-07-06T08:00:00Z',
    })

    const result = await getChannelPostingSchedule('chan-1')

    expect(apiFetchMock).toHaveBeenCalledWith('/api/publishing/channels/chan-1/posting-slots', {
      method: 'GET',
      workspaceScoped: true,
    })
    expect(result.timezone).toBe('Europe/Madrid')
    expect(result.slots).toEqual([{ dayOfWeek: 'MONDAY', time: '09:00' }])
  })

  it('updates channel posting schedule with PUT', async () => {
    apiFetchRawMock.mockResolvedValueOnce({
      json: async () => ({
        socialAccountId: 'chan-1',
        timezone: 'UTC',
        slots: [{ dayOfWeek: 'TUESDAY', time: '14:30' }],
        updatedAt: '2026-07-06T08:05:00Z',
      }),
    })

    const result = await updateChannelPostingSchedule('chan-1', {
      timezone: 'UTC',
      slots: [{ dayOfWeek: 'TUESDAY', time: '14:30' }],
    })

    expect(apiFetchRawMock).toHaveBeenCalledWith('/api/publishing/channels/chan-1/posting-slots', {
      method: 'PUT',
      workspaceScoped: true,
      body: JSON.stringify({
        timezone: 'UTC',
        slots: [{ dayOfWeek: 'TUESDAY', time: '14:30' }],
      }),
    })
    expect(result.slots).toHaveLength(1)
  })

  it('resolves next available slot with optional after parameter', async () => {
    apiFetchMock.mockResolvedValueOnce({
      socialAccountId: 'chan-1',
      timezone: 'UTC',
      nextSlotAt: '2026-07-06T09:00:00Z',
      hasConfiguredSlots: true,
    })

    const result = await resolveChannelNextSlot('chan-1', '2026-07-06T08:00:00Z')

    expect(apiFetchMock).toHaveBeenCalledWith(
      '/api/publishing/channels/chan-1/next-slot?after=2026-07-06T08%3A00%3A00Z',
      {
        method: 'GET',
        workspaceScoped: true,
      },
    )
    expect(result.nextSlotAt).toBe('2026-07-06T09:00:00Z')
    expect(result.hasConfiguredSlots).toBe(true)
  })
})
