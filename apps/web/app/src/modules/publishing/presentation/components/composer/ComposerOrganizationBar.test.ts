import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import ComposerOrganizationBar from './ComposerOrganizationBar.vue'

describe('ComposerOrganizationBar', () => {
  it('emits channel set selection, signature insertion, and tag toggle events', async () => {
    const wrapper = mount(ComposerOrganizationBar, {
      props: {
        channelSets: [
          {
            id: 'set-1',
            workspaceId: 'ws-1',
            name: 'Launch',
            socialAccountIds: ['acc-1', 'acc-2'],
            createdAt: null,
            updatedAt: null,
          },
        ],
        signatures: [
          {
            id: 'sig-1',
            workspaceId: 'ws-1',
            name: 'Default CTA',
            bodyText: 'Learn more at profiletailors.com',
            isDefault: true,
            createdAt: null,
            updatedAt: null,
          },
        ],
        tags: [
          {
            id: 'tag-1',
            workspaceId: 'ws-1',
            name: 'Product',
            color: '#6366f1',
            createdAt: null,
          },
        ],
        selectedTagIds: [],
      },
    })

    await wrapper.find('[data-testid="apply-channel-set-set-1"]').trigger('click')
    await wrapper.find('[data-testid="insert-signature-sig-1"]').trigger('click')
    await wrapper.find('[data-testid="toggle-tag-tag-1"]').trigger('click')

    expect(wrapper.emitted('apply-channel-set')?.[0]).toEqual([['acc-1', 'acc-2']])
    expect(wrapper.emitted('insert-signature')?.[0]).toEqual(['Learn more at profiletailors.com'])
    expect(wrapper.emitted('toggle-tag')?.[0]).toEqual(['tag-1'])
  })
})
