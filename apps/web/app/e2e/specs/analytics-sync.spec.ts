import { expect, test } from '../fixtures/media-mocked-test'

test.describe('Analytics Metrics Ingestion @frontend @analytics', () => {
  test('renders persisted metrics and triggers manual sync refresh', async ({ page }) => {
    let synced = false

    await page.route(/\/api\/analytics\/overview/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          period: { startDate: '2026-06-07', endDate: '2026-07-06' },
          totalImpressions: synced ? 2450 : 1200,
          totalEngagements: synced ? 140 : 60,
          engagementRate: synced ? 5.71 : 5.0,
          totalClicks: synced ? 92 : 40,
          newFollowers: synced ? 18 : 7,
          clickThroughRate: synced ? 3.76 : 3.33,
          dailyMetrics: [
            {
              date: '2026-07-06',
              impressions: synced ? 2450 : 1200,
              engagements: synced ? 140 : 60,
              clicks: synced ? 92 : 40,
            },
          ],
        }),
      })
    })

    await page.route(/\/api\/analytics\/posts/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          posts: [
            {
              postId: '11111111-1111-1111-1111-111111111111',
              title: 'Launch announcement',
              bodyText: 'Profile Tailors update',
              provider: 'LINKEDIN',
              publishedAt: '2026-07-06T09:00:00Z',
              impressions: synced ? 2450 : 1200,
              clicks: synced ? 92 : 40,
              engagements: synced ? 140 : 60,
              reactions: synced ? 100 : 45,
              comments: synced ? 25 : 10,
              shares: synced ? 15 : 5,
              engagementRate: synced ? 5.71 : 5.0,
            },
          ],
          total: 1,
          page: 0,
          size: 20,
        }),
      })
    })

    await page.route(/\/api\/analytics\/best-times/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          slots: [{ dayOfWeek: 1, hour: 9, score: 141 }],
        }),
      })
    })

    await page.route(/\/api\/analytics\/sync$/, async (route) => {
      synced = true
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          syncedPosts: 1,
          skippedPosts: 0,
          syncedAt: '2026-07-06T12:00:00Z',
        }),
      })
    })

    await page.goto('/analytics')
    await expect(page.getByTestId('analytics-sync-btn')).toBeVisible()
    await expect(page.getByText('1.2K').first()).toBeVisible()

    const syncResponse = page.waitForResponse(/\/api\/analytics\/sync$/)
    await page.getByTestId('analytics-sync-btn').click()
    await syncResponse

    await expect(page.getByText('5.71%').first()).toBeVisible()
  })
})
