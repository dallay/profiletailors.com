import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import WorkspaceAutomationPanel from './WorkspaceAutomationPanel.vue'

const listFeedsMock = vi.fn()
const createFeedMock = vi.fn()
const deleteFeedMock = vi.fn()
const listPlugsMock = vi.fn()
const createPlugMock = vi.fn()
const deletePlugMock = vi.fn()

vi.mock('@modules/publishing/services/automation-and-plugs-api', async (importOriginal) => {
  const actual =
    await importOriginal<typeof import('@modules/publishing/services/automation-and-plugs-api')>()
  return {
    ...actual,
    listRssFeeds: (...args: unknown[]) => listFeedsMock(...args),
    createRssFeed: (...args: unknown[]) => createFeedMock(...args),
    deleteRssFeed: (...args: unknown[]) => deleteFeedMock(...args),
    listChannelPlugs: (...args: unknown[]) => listPlugsMock(...args),
    createChannelPlug: (...args: unknown[]) => createPlugMock(...args),
    deleteChannelPlug: (...args: unknown[]) => deletePlugMock(...args),
  }
})

describe('WorkspaceAutomationPanel', () => {
  beforeEach(() => {
    listFeedsMock.mockReset()
    createFeedMock.mockReset()
    deleteFeedMock.mockReset()
    listPlugsMock.mockReset()
    createPlugMock.mockReset()
    deletePlugMock.mockReset()
  })

  it('registers an RSS AutoPost feed and a post-publish plug', async () => {
    listFeedsMock.mockResolvedValueOnce([])
    listPlugsMock.mockResolvedValueOnce([])
    createFeedMock.mockResolvedValueOnce({
      id: 'f1',
      socialAccountId: 'acc-1',
      name: 'Changelog',
      feedUrl: 'https://profiletailors.com/changelog/rss.xml',
      autoQueue: false,
      active: true,
      lastPolledAt: null,
      createdAt: '2026-07-06T12:00:00Z',
    })
    createPlugMock.mockResolvedValueOnce({
      id: 'p1',
      socialAccountId: 'acc-1',
      plugType: 'AUTO_COMMENT_LINK',
      configJson: '{"template":"Read the full post: {url}"}',
      active: true,
      createdAt: '2026-07-06T12:00:00Z',
    })

    const wrapper = mount(WorkspaceAutomationPanel, {
      props: {
        channels: [
          {
            id: 'acc-1',
            accountId: 'acc-1',
            name: 'Profile Tailors',
            provider: 'linkedin',
            avatar: '',
            handle: 'profiletailors',
            status: 'ACTIVE',
          },
        ],
      },
    })
    await flushPromises()

    await wrapper.find('[data-testid="rss-feed-name-input"]').setValue('Changelog')
    await wrapper
      .find('[data-testid="rss-feed-url-input"]')
      .setValue('https://profiletailors.com/changelog/rss.xml')
    await wrapper.find('[data-testid="rss-feed-create-btn"]').trigger('click')
    await wrapper.find('[data-testid="plug-create-btn"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('Changelog')
    expect(wrapper.text()).toContain('AUTO_COMMENT_LINK')
  })
})
