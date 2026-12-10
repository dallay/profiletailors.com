import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import ComposerThreadFollowUps, { type ComposerFollowUpItem } from './ComposerThreadFollowUps.vue'

describe('ComposerThreadFollowUps', () => {
  it('adds, updates body and delay, and removes follow-up items', async () => {
    const initial: ComposerFollowUpItem[] = []
    const wrapper = mount(ComposerThreadFollowUps, {
      props: {
        items: initial,
        maxItems: 3,
      },
    })

    await wrapper.find('[data-testid="add-thread-followup-btn"]').trigger('click')
    const afterAdd = wrapper.emitted('update:items')?.[0]?.[0] as ComposerFollowUpItem[]
    expect(afterAdd).toHaveLength(1)
    expect(afterAdd[0]?.delayMinutes).toBe(0)

    await wrapper.setProps({ items: afterAdd })
    await wrapper.find('[data-testid="thread-followup-body-0"]').setValue('Second post in thread')
    const afterBody = wrapper.emitted('update:items')?.[1]?.[0] as ComposerFollowUpItem[]
    expect(afterBody[0]?.bodyText).toBe('Second post in thread')

    await wrapper.setProps({ items: afterBody })
    await wrapper.find('[data-testid="thread-followup-delay-0"]').setValue('15')
    const afterDelay = wrapper.emitted('update:items')?.[2]?.[0] as ComposerFollowUpItem[]
    expect(afterDelay[0]?.delayMinutes).toBe(15)

    await wrapper.setProps({ items: afterDelay })
    await wrapper.find('[data-testid="thread-followup-remove-0"]').trigger('click')
    const afterRemove = wrapper.emitted('update:items')?.[3]?.[0] as ComposerFollowUpItem[]
    expect(afterRemove).toHaveLength(0)
  })
})
