import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import ChannelPostingSlotsPanel from './ChannelPostingSlotsPanel.vue'

const getScheduleMock = vi.fn()
const updateScheduleMock = vi.fn()

vi.mock('@modules/publishing/services/channel-posting-slots-api', async (importOriginal) => {
  const actual =
    await importOriginal<typeof import('@modules/publishing/services/channel-posting-slots-api')>()
  return {
    ...actual,
    getChannelPostingSchedule: (...args: unknown[]) => getScheduleMock(...args),
    updateChannelPostingSchedule: (...args: unknown[]) => updateScheduleMock(...args),
  }
})

vi.mock('vue-sonner', () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
  },
}))

describe('ChannelPostingSlotsPanel', () => {
  beforeEach(() => {
    getScheduleMock.mockReset()
    updateScheduleMock.mockReset()
  })

  it('shows slots in chronological order within each day', async () => {
    getScheduleMock.mockResolvedValueOnce({
      socialAccountId: 'chan-1',
      timezone: 'Europe/Madrid',
      slots: [
        { dayOfWeek: 'MONDAY', time: '14:30' },
        { dayOfWeek: 'MONDAY', time: '09:00' },
        { dayOfWeek: 'MONDAY', time: '10:15' },
      ],
      updatedAt: null,
    })

    const wrapper = mount(ChannelPostingSlotsPanel, {
      props: { channelId: 'chan-1', channelName: 'Profile Tailors' },
    })
    await flushPromises()

    expect(
      wrapper
        .findAll('button[aria-label^="Remove "]')
        .map((button) => button.attributes('aria-label')),
    ).toEqual(['Remove Mon 09:00 slot', 'Remove Mon 10:15 slot', 'Remove Mon 14:30 slot'])
  })

  it('loads existing slots, adds a new slot, and saves schedule', async () => {
    getScheduleMock.mockResolvedValueOnce({
      socialAccountId: 'chan-1',
      timezone: 'Europe/Madrid',
      slots: [{ dayOfWeek: 'MONDAY', time: '09:00' }],
      updatedAt: null,
    })
    updateScheduleMock.mockResolvedValueOnce({
      socialAccountId: 'chan-1',
      timezone: 'Europe/Madrid',
      slots: [
        { dayOfWeek: 'MONDAY', time: '09:00' },
        { dayOfWeek: 'WEDNESDAY', time: '14:30' },
      ],
      updatedAt: '2026-07-06T08:00:00Z',
    })

    const wrapper = mount(ChannelPostingSlotsPanel, {
      props: {
        channelId: 'chan-1',
        channelName: 'Profile Tailors',
      },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('09:00')

    await wrapper.find('[data-testid="posting-slot-day-select"]').setValue('WEDNESDAY')
    await wrapper.find('[data-testid="posting-slot-time-input"]').setValue('14:30')
    await wrapper.find('[data-testid="posting-slot-add-btn"]').trigger('click')
    await wrapper.find('[data-testid="posting-slot-save-btn"]').trigger('click')
    await flushPromises()

    expect(updateScheduleMock).toHaveBeenCalledWith('chan-1', {
      timezone: 'Europe/Madrid',
      slots: [
        { dayOfWeek: 'MONDAY', time: '09:00' },
        { dayOfWeek: 'WEDNESDAY', time: '14:30' },
      ],
    })
    expect(wrapper.emitted('saved')).toHaveLength(1)
  })
})
