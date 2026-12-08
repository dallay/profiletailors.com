import { describe, expect, it, vi } from 'vitest'
import { nextTick } from 'vue'
import { mount } from '@vue/test-utils'
import CreateWorkspaceModal from './CreateWorkspaceModal.vue'

vi.mock('vue-i18n', () => ({
  useI18n: () => ({ t: (key: string) => key }),
}))

vi.mock('@/components/ui/dialog', () => ({
  Dialog: {
    name: 'Dialog',
    props: ['open'],
    template: '<div v-if="open" class="dialog"><slot /></div>',
  },
  DialogContent: {
    name: 'DialogContent',
    template: '<div class="dialog-content"><slot /></div>',
  },
  DialogTitle: {
    name: 'DialogTitle',
    template: '<h2><slot /></h2>',
  },
  DialogDescription: {
    name: 'DialogDescription',
    template: '<p><slot /></p>',
  },
}))

vi.mock('@profiletailors/vue-ui/shell/button', () => ({
  Button: {
    name: 'Button',
    props: ['type', 'disabled'],
    template: '<button :type="type" :disabled="disabled"><slot /></button>',
  },
}))

vi.mock('@lucide/vue', () => ({
  X: { name: 'X', template: '<span />' },
}))

describe('CreateWorkspaceModal', () => {
  it('shows accessible validation error and focuses input when submitting a blank workspace name', async () => {
    const wrapper = mount(CreateWorkspaceModal, {
      props: { open: true },
      attachTo: document.body,
    })

    await wrapper.find('form').trigger('submit')
    await nextTick()

    const input = wrapper.find('[data-testid="create-workspace-name-input"]')
    const alert = wrapper.find('[role="alert"]')
    expect(alert.text()).toBe('workspace.workspaceNameRequired')
    expect(alert.attributes('id')).toBe('create-workspace-error')
    expect(input.attributes('aria-invalid')).toBe('true')
    expect(input.attributes('aria-describedby')).toBe('create-workspace-error')
    expect(document.activeElement).toBe(input.element)
    expect(wrapper.emitted('create')).toBeUndefined()

    wrapper.unmount()
  })

  it('emits trimmed workspace name on valid submit', async () => {
    const wrapper = mount(CreateWorkspaceModal, {
      props: { open: true },
    })

    const input = wrapper.find('[data-testid="create-workspace-name-input"]')
    await input.setValue('  Brand Studio  ')
    await wrapper.find('form').trigger('submit')

    expect(wrapper.emitted('create')).toEqual([['Brand Studio']])
  })

  it('displays server error message with aria attributes when provided', () => {
    const wrapper = mount(CreateWorkspaceModal, {
      props: { open: true, errorMessage: 'Server error' },
    })

    const input = wrapper.find('[data-testid="create-workspace-name-input"]')
    expect(wrapper.find('[role="alert"]').text()).toBe('Server error')
    expect(input.attributes('aria-invalid')).toBe('true')
    expect(input.attributes('aria-describedby')).toBe('create-workspace-error')
  })

  it('rejects names longer than 255 characters and resets state on reopen', async () => {
    const wrapper = mount(CreateWorkspaceModal, {
      props: { open: true },
      attachTo: document.body,
    })

    const input = wrapper.find('[data-testid="create-workspace-name-input"]')
    await input.setValue('a'.repeat(256))
    await wrapper.find('form').trigger('submit')
    await nextTick()

    expect(wrapper.find('[role="alert"]').text()).toBe('workspace.workspaceNameTooLong')
    expect(document.activeElement).toBe(input.element)
    expect(wrapper.emitted('create')).toBeUndefined()

    await wrapper.setProps({ open: false })
    await wrapper.setProps({ open: true })
    expect(wrapper.find('[role="alert"]').exists()).toBe(false)

    wrapper.unmount()
  })

  it('closes via cancel button unless creation is in progress', async () => {
    const wrapper = mount(CreateWorkspaceModal, {
      props: { open: true, isCreating: true },
    })

    await wrapper.find('button[aria-label="common.close"]').trigger('click')
    expect(wrapper.emitted('update:open')).toBeUndefined()

    await wrapper.setProps({ isCreating: false })
    await wrapper.find('button[aria-label="common.close"]').trigger('click')
    expect(wrapper.emitted('update:open')).toEqual([[false]])
  })
})
