import { expect, test } from '../fixtures/media-mocked-test'
import { ensureChannelsLoaded } from '../fixtures/scheduler-mocks'
import { ComposeModalPage } from '../pages/compose-modal-page'
import { SchedulerPage } from '../pages/scheduler-page'

const CHANNEL_SET_ID = '11111111-1111-1111-1111-111111111111'
const SIGNATURE_ID = '22222222-2222-2222-2222-222222222222'
const TAG_ID = '33333333-3333-3333-3333-333333333333'

test.describe('Publishing Queue, Threads, and Organization @frontend @composer', () => {
  test('resolves next queue slot, applies signature/tag, and adds delayed follow-up in composer', async ({
    page,
  }) => {
    await page.route(/\/api\/publishing\/channels\/[^/]+\/next-slot/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          socialAccountId: 'fa6f01a4-0c74-553d-a3b4-49ab3bed24ed',
          timezone: 'UTC',
          nextSlotAt: '2026-07-07T09:00:00Z',
          hasConfiguredSlots: true,
        }),
      })
    })

    await page.route(/\/api\/publishing\/channel-sets$/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          channelSets: [
            {
              id: CHANNEL_SET_ID,
              workspaceId: '6325c45c-5fdd-5be5-84c2-54f866dfd70e',
              name: 'Launch Pack',
              socialAccountIds: ['fa6f01a4-0c74-553d-a3b4-49ab3bed24ed'],
              createdAt: null,
              updatedAt: null,
            },
          ],
        }),
      })
    })

    await page.route(/\/api\/publishing\/signatures$/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          signatures: [
            {
              id: SIGNATURE_ID,
              workspaceId: '6325c45c-5fdd-5be5-84c2-54f866dfd70e',
              name: 'Default CTA',
              bodyText: '— Read more at profiletailors.com',
              isDefault: true,
              createdAt: null,
              updatedAt: null,
            },
          ],
        }),
      })
    })

    await page.route(/\/api\/publishing\/tags$/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          tags: [
            {
              id: TAG_ID,
              workspaceId: '6325c45c-5fdd-5be5-84c2-54f866dfd70e',
              name: 'Release',
              color: '#10b981',
              createdAt: null,
            },
          ],
        }),
      })
    })

    const scheduler = new SchedulerPage(page)
    await scheduler.goto()
    await scheduler.expectVisible()
    await ensureChannelsLoaded(page)

    const compose = new ComposeModalPage(page)
    await scheduler.clickNewPost()
    await compose.expectVisible()

    const nextSlotResponse = page.waitForResponse(/\/api\/publishing\/channels\/[^/]+\/next-slot/)
    await page.getByTestId('schedule-mode-next').click()
    await nextSlotResponse
    await expect(page.getByTestId('schedule-section')).toContainText(
      'Publishes in the next available schedule slot:',
    )

    await expect(page.getByTestId('composer-organization-bar')).toBeVisible()
    await page.getByTestId(`apply-channel-set-${CHANNEL_SET_ID}`).click()
    await page.getByTestId(`insert-signature-${SIGNATURE_ID}`).click()
    await page.getByTestId(`toggle-tag-${TAG_ID}`).click()
    await expect(page.getByTestId(`toggle-tag-${TAG_ID}`)).toHaveAttribute('aria-pressed', 'true')

    await page.getByTestId('add-thread-followup-btn').click()
    await page.getByTestId('thread-followup-body-0').fill('Follow-up with documentation link')
    await page.getByTestId('thread-followup-delay-0').selectOption('15')
    await expect(page.getByTestId('thread-followup-delay-0')).toHaveValue('15')
  })
})
