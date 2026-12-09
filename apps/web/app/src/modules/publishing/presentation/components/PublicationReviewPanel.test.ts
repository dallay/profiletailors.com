import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import PublicationReviewPanel from './PublicationReviewPanel.vue'

const listCommentsMock = vi.fn()
const addCommentMock = vi.fn()
const resolveCommentMock = vi.fn()
const createLinkMock = vi.fn()
const revokeLinkMock = vi.fn()

vi.mock('@modules/publishing/services/publication-review-api', () => ({
  listReviewComments: (...args: unknown[]) => listCommentsMock(...args),
  addReviewComment: (...args: unknown[]) => addCommentMock(...args),
  setReviewCommentResolved: (...args: unknown[]) => resolveCommentMock(...args),
  createPublicPreviewLink: (...args: unknown[]) => createLinkMock(...args),
  revokePublicPreviewLink: (...args: unknown[]) => revokeLinkMock(...args),
}))

describe('PublicationReviewPanel', () => {
  beforeEach(() => {
    listCommentsMock.mockReset()
    addCommentMock.mockReset()
    resolveCommentMock.mockReset()
    createLinkMock.mockReset()
    revokeLinkMock.mockReset()
  })

  it('adds and resolves comments and creates/revokes a public preview link', async () => {
    listCommentsMock.mockResolvedValueOnce([])
    addCommentMock.mockResolvedValueOnce({
      id: 'c1',
      publicationId: 'pub-1',
      authorPrincipalId: 'user-1',
      bodyText: 'Check the CTA link',
      resolved: false,
      resolvedAt: null,
      createdAt: '2026-07-06T12:00:00Z',
    })
    resolveCommentMock.mockResolvedValueOnce({
      id: 'c1',
      publicationId: 'pub-1',
      authorPrincipalId: 'user-1',
      bodyText: 'Check the CTA link',
      resolved: true,
      resolvedAt: '2026-07-06T12:05:00Z',
      createdAt: '2026-07-06T12:00:00Z',
    })
    createLinkMock.mockResolvedValueOnce({
      id: 'link-1',
      publicationId: 'pub-1',
      token: 'opaque-token-123',
      expiresAt: '2026-07-13T12:00:00Z',
    })
    revokeLinkMock.mockResolvedValueOnce(undefined)

    const wrapper = mount(PublicationReviewPanel, {
      props: { publicationId: 'pub-1' },
    })
    await flushPromises()

    await wrapper.find('[data-testid="review-comment-input"]').setValue('Check the CTA link')
    await wrapper.find('[data-testid="review-comment-submit"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('Check the CTA link')

    await wrapper.find('[data-testid="resolve-comment-c1"]').trigger('click')
    await flushPromises()
    expect(wrapper.find('[data-testid="resolve-comment-c1"]').attributes('aria-pressed')).toBe(
      'true',
    )

    await wrapper.find('[data-testid="create-preview-link-btn"]').trigger('click')
    await flushPromises()
    expect(wrapper.find('[data-testid="active-preview-link-box"]').text()).toContain(
      '/p/opaque-token-123',
    )

    await wrapper.find('[data-testid="revoke-preview-link-btn"]').trigger('click')
    await flushPromises()
    expect(wrapper.find('[data-testid="active-preview-link-box"]').exists()).toBe(false)
  })
})
