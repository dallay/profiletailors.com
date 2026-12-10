import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import WorkspaceDeveloperPanel from './WorkspaceDeveloperPanel.vue'

const listKeysMock = vi.fn()
const createKeyMock = vi.fn()
const revokeKeyMock = vi.fn()
const listWebhooksMock = vi.fn()
const createWebhookMock = vi.fn()
const deleteWebhookMock = vi.fn()
const testWebhookMock = vi.fn()

vi.mock('@modules/publishing/services/developer-api', async (importOriginal) => {
  const actual = await importOriginal<typeof import('@modules/publishing/services/developer-api')>()
  return {
    ...actual,
    listWorkspaceApiKeys: (...args: unknown[]) => listKeysMock(...args),
    createWorkspaceApiKey: (...args: unknown[]) => createKeyMock(...args),
    revokeWorkspaceApiKey: (...args: unknown[]) => revokeKeyMock(...args),
    listWebhooks: (...args: unknown[]) => listWebhooksMock(...args),
    createWebhook: (...args: unknown[]) => createWebhookMock(...args),
    deleteWebhook: (...args: unknown[]) => deleteWebhookMock(...args),
    testWebhook: (...args: unknown[]) => testWebhookMock(...args),
  }
})

describe('WorkspaceDeveloperPanel', () => {
  beforeEach(() => {
    listKeysMock.mockReset()
    createKeyMock.mockReset()
    revokeKeyMock.mockReset()
    listWebhooksMock.mockReset()
    createWebhookMock.mockReset()
    deleteWebhookMock.mockReset()
    testWebhookMock.mockReset()
  })

  it('creates and revokes API keys and creates and tests webhooks', async () => {
    listKeysMock.mockResolvedValueOnce([])
    listWebhooksMock.mockResolvedValueOnce([])
    createKeyMock.mockResolvedValueOnce({
      id: 'k1',
      name: 'CI',
      keyPrefix: 'pt_live_abc',
      rawKey: 'pt_test_fixture_value',
      createdAt: '2026-07-06T12:00:00Z',
    })
    revokeKeyMock.mockResolvedValueOnce(undefined)
    createWebhookMock.mockResolvedValueOnce({
      id: 'w1',
      name: 'Alerts',
      targetUrl: 'https://hooks.example.com/pt',
      signingSecret: 'whsec_test123',
      events: ['PUBLICATION_PUBLISHED'],
      active: true,
      createdAt: '2026-07-06T12:00:00Z',
    })
    testWebhookMock.mockResolvedValueOnce({
      webhookId: 'w1',
      signatureHeader: 'sha256=deadbeef',
      timestampEpochSeconds: 1720000000,
      payload: '{}',
    })

    const wrapper = mount(WorkspaceDeveloperPanel)
    await flushPromises()

    await wrapper.find('[data-testid="dev-api-key-name-input"]').setValue('CI')
    await wrapper.find('[data-testid="dev-api-key-create-btn"]').trigger('click')
    await flushPromises()
    expect(wrapper.find('[data-testid="dev-api-key-revealed"]').text()).toContain(
      'pt_test_fixture_value',
    )

    await wrapper.find('[data-testid="revoke-api-key-k1"]').trigger('click')
    await flushPromises()
    expect(wrapper.text()).toContain('(revoked)')

    await wrapper.find('[data-testid="dev-webhook-name-input"]').setValue('Alerts')
    await wrapper
      .find('[data-testid="dev-webhook-url-input"]')
      .setValue('https://hooks.example.com/pt')
    await wrapper.find('[data-testid="dev-webhook-create-btn"]').trigger('click')
    await flushPromises()
    expect(wrapper.find('[data-testid="dev-webhook-secret"]').text()).toContain('whsec_test123')

    await wrapper.find('[data-testid="test-webhook-w1"]').trigger('click')
    await flushPromises()
    expect(wrapper.find('[data-testid="dev-webhook-test-signature"]').text()).toContain(
      'sha256=deadbeef',
    )
  })
})
