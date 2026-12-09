import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { ContentTemplate } from '@modules/publishing/services/content-templates-api'
import ContentTemplateManagerDialog from './ContentTemplateManagerDialog.vue'

const api = vi.hoisted(() => ({
  listContentTemplates: vi.fn(),
  createContentTemplate: vi.fn(),
  updateContentTemplate: vi.fn(),
  deleteContentTemplate: vi.fn(),
}))

vi.mock('@modules/publishing/services/content-templates-api', () => api)
vi.mock('vue-i18n', () => ({ useI18n: () => ({ t: (key: string) => key }) }))
vi.mock('@/components/ui/dialog', () => ({
  Dialog: {
    props: ['open'],
    emits: ['update:open'],
    template: '<div v-if="open"><slot /></div>',
  },
  DialogContent: { template: '<div data-testid="content-template-manager"><slot /></div>' },
  DialogDescription: { template: '<p><slot /></p>' },
  DialogTitle: { template: '<h2><slot /></h2>' },
}))

const template: ContentTemplate = {
  id: 'template-1',
  workspaceId: 'workspace-1',
  name: 'Weekly post',
  bodyText: 'Main content',
  callToAction: 'Read more',
  signature: 'Profile Tailors',
  createdAt: '2026-08-01T00:00:00Z',
  updatedAt: '2026-08-01T00:00:00Z',
}

describe('ContentTemplateManagerDialog.vue', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    api.listContentTemplates.mockResolvedValue({ templates: [template] })
  })

  it('loads templates and emits the selected one for application', async () => {
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()

    expect(wrapper.text()).toContain('Weekly post')
    await wrapper.get('[data-testid="content-template-use-template-1"]').trigger('click')

    expect(wrapper.emitted('apply')).toEqual([[template]])
  })

  it('does not show an empty-list message when loading templates fails', async () => {
    api.listContentTemplates.mockRejectedValue(new Error('Load denied'))
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()

    expect(wrapper.get('[data-testid="content-template-error"]').text()).toBe(
      'composer.contentTemplates.errors.load',
    )
    expect(wrapper.text()).not.toContain('composer.contentTemplates.empty')
  })

  it('keeps a created template when an earlier list response resolves afterwards', async () => {
    let resolveList: (result: { templates: ContentTemplate[] }) => void = () => undefined
    api.listContentTemplates.mockReturnValue(
      new Promise((resolve) => {
        resolveList = resolve
      }),
    )
    const created = { ...template, id: 'template-2', name: 'New template' }
    api.createContentTemplate.mockResolvedValue(created)
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })

    await wrapper.get('[data-testid="content-template-create"]').trigger('click')
    await wrapper.get('[data-testid="content-template-name"]').setValue('New template')
    await wrapper.get('[data-testid="content-template-body"]').setValue('New body')
    await wrapper.get('form').trigger('submit')
    await flushPromises()
    resolveList({ templates: [template] })
    await flushPromises()

    expect(wrapper.text()).toContain('New template')
  })

  it('creates a template and keeps it available in the list', async () => {
    const created = { ...template, id: 'template-2', name: 'New template' }
    api.createContentTemplate.mockResolvedValue(created)
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()
    await wrapper.get('[data-testid="content-template-create"]').trigger('click')
    await wrapper.get('[data-testid="content-template-name"]').setValue('New template')
    await wrapper.get('[data-testid="content-template-body"]').setValue('New body')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(api.createContentTemplate).toHaveBeenCalledWith({
      name: 'New template',
      bodyText: 'New body',
      callToAction: '',
      signature: '',
    })
    expect(wrapper.text()).toContain('New template')
  })

  it('updates an existing template after editing it', async () => {
    const updated = { ...template, name: 'Updated title' }
    api.updateContentTemplate.mockResolvedValue(updated)
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()
    await wrapper.get('[data-testid="content-template-edit-template-1"]').trigger('click')
    await wrapper.get('[data-testid="content-template-name"]').setValue('Updated title')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(api.updateContentTemplate).toHaveBeenCalledWith('template-1', {
      name: 'Updated title',
      bodyText: 'Main content',
      callToAction: 'Read more',
      signature: 'Profile Tailors',
    })
    expect(wrapper.text()).toContain('Updated title')
  })

  it('keeps form values and reports an error when saving fails', async () => {
    api.createContentTemplate.mockRejectedValue(new Error('Save denied'))
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()
    await wrapper.get('[data-testid="content-template-create"]').trigger('click')
    await wrapper.get('[data-testid="content-template-name"]').setValue('New template')
    await wrapper.get('[data-testid="content-template-body"]').setValue('New body')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(
      (wrapper.get('[data-testid="content-template-name"]').element as HTMLInputElement).value,
    ).toBe('New template')
    expect(wrapper.get('[data-testid="content-template-error"]').text()).toBe(
      'composer.contentTemplates.errors.save',
    )
  })

  it('localizes known content-template API errors', async () => {
    api.updateContentTemplate.mockRejectedValue(
      Object.assign(new Error('Content template not found: template-1'), {
        title: 'Content template not found',
        status: 404,
      }),
    )
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()
    await wrapper.get('[data-testid="content-template-edit-template-1"]').trigger('click')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(wrapper.get('[data-testid="content-template-error"]').text()).toBe(
      'composer.contentTemplates.errors.notFound',
    )
  })

  it('reports whitespace-only required fields, focuses the first invalid field, and preserves the draft', async () => {
    const wrapper = mount(ContentTemplateManagerDialog, {
      attachTo: document.body,
      props: { isOpen: true },
    })
    await flushPromises()
    await wrapper.get('[data-testid="content-template-create"]').trigger('click')
    await wrapper.get('[data-testid="content-template-name"]').setValue('   ')
    await wrapper.get('[data-testid="content-template-body"]').setValue('  \n ')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    const nameField = wrapper.get('[data-testid="content-template-name"]')
    const bodyField = wrapper.get('[data-testid="content-template-body"]')
    expect(nameField.attributes('maxlength')).toBe('100')
    expect(bodyField.attributes('maxlength')).toBe('10000')
    expect(wrapper.get('[data-testid="content-template-cta"]').attributes('maxlength')).toBe('1000')
    expect(wrapper.get('[data-testid="content-template-signature"]').attributes('maxlength')).toBe(
      '1000',
    )
    expect(nameField.attributes('aria-invalid')).toBe('true')
    expect(bodyField.attributes('aria-invalid')).toBe('true')
    expect(wrapper.get('[data-testid="content-template-name-error"]').text()).toBe(
      'composer.contentTemplates.errors.nameRequired',
    )
    expect(wrapper.get('[data-testid="content-template-body-error"]').text()).toBe(
      'composer.contentTemplates.errors.bodyRequired',
    )
    expect(document.activeElement).toBe(nameField.element)
    expect((nameField.element as HTMLInputElement).value).toBe('   ')
    expect((bodyField.element as HTMLTextAreaElement).value).toBe('  \n ')
    expect(api.createContentTemplate).not.toHaveBeenCalled()
    wrapper.unmount()
  })

  it('removes a template only after deletion succeeds', async () => {
    api.deleteContentTemplate.mockResolvedValue(undefined)
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()
    await wrapper.get('[data-testid="content-template-delete-template-1"]').trigger('click')
    await wrapper.get('[data-testid="content-template-delete-confirm"]').trigger('click')
    await flushPromises()

    expect(api.deleteContentTemplate).toHaveBeenCalledWith('template-1')
    expect(wrapper.find('[data-testid="content-template-item-template-1"]').exists()).toBe(false)
  })

  it('keeps a template visible and reports an error when deletion fails', async () => {
    api.deleteContentTemplate.mockRejectedValue(new Error('Permission denied'))
    const wrapper = mount(ContentTemplateManagerDialog, { props: { isOpen: true } })
    await flushPromises()
    await wrapper.get('[data-testid="content-template-delete-template-1"]').trigger('click')
    await wrapper.get('[data-testid="content-template-delete-confirm"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('Weekly post')
    expect(wrapper.get('[data-testid="content-template-error"]').text()).toBe(
      'composer.contentTemplates.errors.delete',
    )
  })
})
