import { describe, expect, it, vi } from 'vitest'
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
  it('shows validation error when submitting a blank workspace name', async () => {
    const wrapper = mount(CreateWorkspaceModal, {
      props: { open: true },
      attachTo: document.body,
    })

    await wrapper.find('form').trigger('submit')

    const input = wrapper.get('input')
    const alert = wrapper.get('[role="alert"]')
    expect(alert.text()).toBe('workspace.workspaceNameRequired')
    expect(input.attributes('aria-invalid')).toBe('true')
    expect(input.attributes('aria-describedby')).toBe(alert.attributes('id'))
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

  it('displays server error message when provided', () => {
    const wrapper = mount(CreateWorkspaceModal, {
      props: { open: true, errorMessage: 'Server error' },
    })

    expect(wrapper.find('[role="alert"]').text()).toBe('Server error')
  })
})
