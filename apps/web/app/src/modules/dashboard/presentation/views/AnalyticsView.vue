<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { z } from 'zod'
import {
  BarChart2,
  Download,
  Eye,
  MousePointerClick,
  TrendingUp,
  UserPlus,
  Clock,
} from '@lucide/vue'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@profiletailors/vue-ui/shell/button'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Input } from '@profiletailors/vue-ui/shell/input'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import SocialProviderIcon from '@shared/components/SocialProviderIcon.vue'
import { useAnalyticsStore } from '@modules/analytics/infrastructure/analytics.store'
import type { DateRangePreset, PostAnalyticsSummary } from '@modules/analytics/domain/types'

const { t } = useI18n()
const store = useAnalyticsStore()
const selectedPost = ref<PostAnalyticsSummary | null>(null)

const dateSchema = z.iso.date()
const reportingPeriod = computed(() => {
  const { startDate, endDate } = store.activeDateRange
  if (!dateSchema.safeParse(startDate).success || !dateSchema.safeParse(endDate).success) return '—'

  const format = new Intl.DateTimeFormat(undefined, { month: 'short', day: 'numeric', year: 'numeric' })
  const formatDay = (day: string) => format.format(new Date(`${day}T00:00:00`))
  return `${formatDay(startDate)} – ${formatDay(endDate)}`
})

const hasAnalyticsData = computed(
  () =>
    (store.overview?.dailyMetrics?.length ?? 0) > 0 ||
    (store.postAnalytics?.posts?.length ?? 0) > 0 ||
    [
      store.overview?.totalImpressions,
      store.overview?.totalEngagements,
      store.overview?.totalClicks,
      store.overview?.newFollowers,
    ].some((total) => (total ?? 0) > 0),
)

onMounted(() => {
  store.refresh().catch(() => undefined)
})

watch(() => store.activeDateRange, () => {
  store.refresh().catch(() => undefined)
})

const DAYS_OF_WEEK = computed(() => [
  t('analytics.days.sun'),
  t('analytics.days.mon'),
  t('analytics.days.tue'),
  t('analytics.days.wed'),
  t('analytics.days.thu'),
  t('analytics.days.fri'),
  t('analytics.days.sat'),
])

const barMax = computed(() => {
  const metrics = store.overview?.dailyMetrics ?? []
  return Math.max(1, ...metrics.map((m) => m.impressions))
})

const averageEngagementRate = computed(() => {
  const posts = store.postAnalytics?.posts ?? []
  if (posts.length === 0) return 0
  return posts.reduce((total, post) => total + post.engagementRate, 0) / posts.length
})

function barGeometry(
  impressions: number,
  index: number,
  count: number,
): { x: number; y: number; width: number; height: number } {
  const slot = 100 / count
  const height = (Math.max(4, (impressions / barMax.value) * 100) / 100) * 40
  return { x: index * slot + slot * 0.05, y: 40 - height, width: slot * 0.9, height }
}

const chartBars = computed(() => {
  const metrics = store.overview?.dailyMetrics ?? []
  return metrics.map((metric, index) => ({
    date: metric.date,
    impressions: metric.impressions,
    ...barGeometry(metric.impressions, index, metrics.length),
  }))
})

function formatNumber(n: number): string {
  if (n >= 1_000_000) return `${(n / 1_000_000).toFixed(1)}M`
  if (n >= 1_000) return `${(n / 1_000).toFixed(1)}K`
  return String(n)
}

function formatRate(r: number): string {
  return `${r.toFixed(2)}%`
}

function clickThroughRate(post: PostAnalyticsSummary): number {
  if (post.impressions === 0) return 0
  return (post.clicks / post.impressions) * 100
}

function comparisonRate(post: PostAnalyticsSummary): number {
  return post.engagementRate - averageEngagementRate.value
}

function comparisonLabel(post: PostAnalyticsSummary): string {
  const difference = comparisonRate(post)
  const key = difference >= 0 ? 'analytics.aboveAverage' : 'analytics.belowAverage'
  return t(key, { rate: formatRate(Math.abs(difference)) })
}

function onStartDateChange(event: Event): void {
  store.setCustomRange((event.target as HTMLInputElement).value, store.customEnd)
}

function onEndDateChange(event: Event): void {
  store.setCustomRange(store.customStart, (event.target as HTMLInputElement).value)
}

function previewText(post: { title: string | null; bodyText: string | null }): string {
  return post.title ?? post.bodyText?.slice(0, 60) ?? '—'
}


function closePostDetails(open: boolean): void {
  if (!open) selectedPost.value = null
}
</script>

<template>
  <div class="mx-auto w-full max-w-7xl space-y-10">

    <div class="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4">
      <div class="space-y-1">
        <h2 class="text-3xl font-light tracking-tight text-text-display">
          {{ $t('nav.analytics') }}
        </h2>
        <p class="text-sm text-text-secondary">
          {{ $t('analytics.subtitle') }}
        </p>
        <p class="font-mono text-[11px] text-text-secondary">
          {{ $t('analytics.reportingPeriod') }}: {{ reportingPeriod }}
        </p>
      </div>

      <div class="flex flex-wrap items-center gap-2">
        <label class="sr-only" for="analytics-date-preset">
          {{ $t('analytics.dateRange') }}
        </label>
        <Select
          :model-value="store.preset"
          :aria-label="$t('analytics.dateRange')"
          @update:model-value="(v) => store.setPreset(v as DateRangePreset)"
        >
          <SelectTrigger id="analytics-date-preset" class="w-36 font-mono text-[11px]">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="last7">{{ $t('analytics.last7') }}</SelectItem>
            <SelectItem value="last30">{{ $t('analytics.last30') }}</SelectItem>
            <SelectItem value="last90">{{ $t('analytics.last90') }}</SelectItem>
            <SelectItem value="custom">{{ $t('analytics.custom') }}</SelectItem>
          </SelectContent>
        </Select>

        <template v-if="store.preset === 'custom'">
          <label class="sr-only" for="analytics-start-date">
            {{ $t('analytics.startDate') }}
          </label>
          <Input
            id="analytics-start-date"
            type="date"
            :model-value="store.customStart"
            class="w-36 font-mono text-[11px]"
            @change="onStartDateChange"
          />
          <span class="text-text-secondary font-mono text-[11px]">→</span>
          <label class="sr-only" for="analytics-end-date">
            {{ $t('analytics.endDate') }}
          </label>
          <Input
            id="analytics-end-date"
            type="date"
            :model-value="store.customEnd"
            class="w-36 font-mono text-[11px]"
            @change="onEndDateChange"
          />
        </template>

        <Button
          variant="outline"
          size="sm"
          data-testid="analytics-sync-btn"
          :disabled="store.syncing"
          class="font-mono text-[11px] gap-2"
          @click="store.syncMetrics()"
        >
          {{ store.syncing ? 'Syncing...' : 'Sync metrics' }}
        </Button>

        <Button
          variant="outline"
          size="sm"
          :disabled="store.exporting"
          class="font-mono text-[11px] gap-2"
          @click="store.exportCsv()"
        >
          <Download class="size-3" />
          {{ store.exporting ? $t('analytics.exporting') : $t('analytics.exportCsv') }}
        </Button>
      </div>
    </div>

    <div
      v-if="store.error"
      role="alert"
      class="rounded border border-red-500/30 bg-red-500/10 px-4 py-3 font-mono text-[11px] text-red-400"
    >
      {{ store.error }}
    </div>

    <div
      v-else-if="!store.loadingOverview && !store.loadingPosts && !hasAnalyticsData"
      class="rounded-xl border border-border-visible bg-bg-surface px-4 py-3"
    >
      <p class="text-sm font-medium text-text-display">{{ $t('analytics.zeroDataTitle') }}</p>
      <p class="mt-1 text-xs leading-5 text-text-secondary">{{ $t('analytics.zeroDataGuidance') }}</p>
    </div>

    <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4">
      <Card>
        <CardContent class="p-4 space-y-1">
          <div class="flex items-center gap-2 text-text-secondary">
            <Eye class="size-3" />
            <span class="font-mono text-[9px] uppercase">{{ $t('analytics.impressions') }}</span>
          </div>
          <div class="text-2xl font-light tracking-tight text-text-display">
            <span v-if="store.loadingOverview" class="opacity-30">—</span>
            <span v-else>{{ formatNumber(store.overview?.totalImpressions ?? 0) }}</span>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardContent class="p-4 space-y-1">
          <div class="flex items-center gap-2 text-text-secondary">
            <TrendingUp class="size-3" />
            <span class="font-mono text-[9px] uppercase">{{ $t('analytics.engagements') }}</span>
          </div>
          <div class="text-2xl font-light tracking-tight text-text-display">
            <span v-if="store.loadingOverview" class="opacity-30">—</span>
            <span v-else>{{ formatNumber(store.overview?.totalEngagements ?? 0) }}</span>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardContent class="p-4 space-y-1">
          <div class="flex items-center gap-2 text-text-secondary">
            <BarChart2 class="size-3" />
            <span class="font-mono text-[9px] uppercase">{{ $t('analytics.engagementRate') }}</span>
          </div>
          <div class="text-2xl font-light tracking-tight text-text-display">
            <span v-if="store.loadingOverview" class="opacity-30">—</span>
            <span v-else>{{ formatRate(store.overview?.engagementRate ?? 0) }}</span>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardContent class="p-4 space-y-1">
          <div class="flex items-center gap-2 text-text-secondary">
            <MousePointerClick class="size-3" />
            <span class="font-mono text-[9px] uppercase">{{ $t('analytics.clicks') }}</span>
          </div>
          <div class="text-2xl font-light tracking-tight text-text-display">
            <span v-if="store.loadingOverview" class="opacity-30">—</span>
            <span v-else>{{ formatNumber(store.overview?.totalClicks ?? 0) }}</span>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardContent class="p-4 space-y-1">
          <div class="flex items-center gap-2 text-text-secondary">
            <UserPlus class="size-3" />
            <span class="font-mono text-[9px] uppercase">{{ $t('analytics.newFollowers') }}</span>
          </div>
          <div class="text-2xl font-light tracking-tight text-text-display">
            <span v-if="store.loadingOverview" class="opacity-30">—</span>
            <span v-else>{{ formatNumber(store.overview?.newFollowers ?? 0) }}</span>
          </div>
        </CardContent>
      </Card>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">

      <Card class="lg:col-span-2">
        <CardHeader class="p-0 border-b border-border-subtle pb-4 flex flex-row items-center justify-between">
          <CardTitle class="label-mono text-text-display text-[10px]">
            {{ $t('analytics.dailyTrend') }}
          </CardTitle>
          <span class="font-mono text-[9px] text-text-secondary uppercase">[ {{ $t('analytics.impressions') }} ]</span>
        </CardHeader>
        <CardContent class="p-0 mt-6">
          <div
            v-if="store.loadingOverview"
            class="h-40 flex items-center justify-center font-mono text-[10px] text-text-secondary uppercase"
          >
            {{ $t('analytics.loading') }}
          </div>
          <div
            v-else-if="!store.overview?.dailyMetrics?.length"
            class="h-40 flex items-center justify-center font-mono text-[10px] text-text-secondary uppercase"
          >
            {{ $t('analytics.noData') }}
          </div>
          <svg
            v-else
            class="h-40 w-full"
            viewBox="0 0 100 40"
            preserveAspectRatio="none"
            data-testid="analytics-trend-chart"
          >
            <title>{{ $t('analytics.chartDescription') }}</title>
            <rect
              v-for="bar in chartBars"
              :key="bar.date"
              :x="bar.x"
              :y="bar.y"
              :width="bar.width"
              :height="bar.height"
              rx="0.5"
              class="fill-border-visible transition-colors hover:fill-text-display"
            >
              <title>{{ `${bar.date}: ${bar.impressions} impressions` }}</title>
            </rect>
          </svg>
        </CardContent>
      </Card>

      <Card>
        <CardHeader class="p-0 border-b border-border-subtle pb-4 flex flex-row items-center gap-2">
          <Clock class="size-3 text-text-secondary" />
          <CardTitle class="label-mono text-text-display text-[10px]">
            {{ $t('analytics.bestTimes') }}
          </CardTitle>
        </CardHeader>
        <CardContent class="p-0 mt-4 space-y-2">
          <div
            v-if="store.loadingBestTimes"
            class="font-mono text-[10px] text-text-secondary uppercase"
          >
            {{ $t('analytics.loading') }}
          </div>
          <div
            v-else-if="!store.bestTimes?.slots?.length"
            class="font-mono text-[10px] text-text-secondary uppercase"
          >
            {{ $t('analytics.noData') }}
          </div>
          <template v-else>
            <div
              v-for="(slot, i) in store.bestTimes.slots.slice(0, 5)"
              :key="`${slot.dayOfWeek}-${slot.hour}-${i}`"
              class="flex items-center justify-between font-mono text-[10px]"
            >
              <span class="text-text-secondary">
                {{ DAYS_OF_WEEK[slot.dayOfWeek] }}
              </span>
              <span class="text-text-display">
                {{ String(slot.hour).padStart(2, '0') }}:00
              </span>
            </div>
          </template>
        </CardContent>
      </Card>
    </div>

    <Card>
      <CardHeader class="p-0 border-b border-border-subtle pb-4">
        <CardTitle class="label-mono text-text-display text-[10px]">
          {{ $t('analytics.postPerformance') }}
        </CardTitle>
      </CardHeader>
      <CardContent class="p-0 mt-4">
        <div
          v-if="store.loadingPosts"
          class="py-8 text-center font-mono text-[10px] text-text-secondary uppercase"
        >
          {{ $t('analytics.loading') }}
        </div>
        <div
          v-else-if="!store.postAnalytics?.posts?.length"
          class="py-8 text-center font-mono text-[10px] text-text-secondary uppercase"
        >
          {{ $t('analytics.noPostsInPeriod') }}
        </div>
        <div v-else class="overflow-x-auto">
        <table class="w-full min-w-160 font-mono text-[10px]">
          <caption class="sr-only">{{ $t('analytics.postPerformanceDescription') }}</caption>
          <thead>
            <tr class="border-b border-border-subtle text-text-secondary uppercase">
              <th class="py-2 pr-4 text-left font-normal">{{ $t('analytics.post') }}</th>
              <th class="py-2 pr-4 text-right font-normal">{{ $t('analytics.impressions') }}</th>
              <th class="py-2 pr-4 text-right font-normal">{{ $t('analytics.clicks') }}</th>
              <th class="py-2 pr-4 text-right font-normal">{{ $t('analytics.engagements') }}</th>
              <th class="py-2 text-right font-normal">{{ $t('analytics.engagementRate') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="post in store.postAnalytics.posts"
              :key="post.postId"
              class="border-b border-border-subtle/50 hover:bg-surface-raised transition-colors"
            >
              <td class="py-2 pr-4">
                <div class="flex items-center gap-2">
                  <SocialProviderIcon :provider="post.provider" class="size-3 shrink-0" />
                  <button
                    type="button"
                    class="max-w-50 truncate text-left text-text-display underline-offset-4 hover:underline focus-visible:rounded-sm focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring"
                    @click="selectedPost = post"
                  >
                    {{ previewText(post) }}
                  </button>
                </div>
              </td>
              <td class="py-2 pr-4 text-right text-text-secondary">{{ formatNumber(post.impressions) }}</td>
              <td class="py-2 pr-4 text-right text-text-secondary">{{ formatNumber(post.clicks) }}</td>
              <td class="py-2 pr-4 text-right text-text-secondary">{{ formatNumber(post.engagements) }}</td>
              <td class="py-2 text-right text-text-secondary">{{ formatRate(post.engagementRate) }}</td>
            </tr>
          </tbody>
        </table>
        </div>

        <div
          v-if="store.postAnalytics && (store.postAnalytics.total > store.postAnalytics.size)"
          class="mt-4 flex items-center justify-between font-mono text-[10px] text-text-secondary"
        >
          <span>
            {{ $t('analytics.showing', {
              from: (store.postAnalytics.page * store.postAnalytics.size) + 1,
              to: Math.min((store.postAnalytics.page + 1) * store.postAnalytics.size, store.postAnalytics.total),
              total: store.postAnalytics.total,
            }) }}
          </span>
          <div class="flex gap-2">
            <Button
              variant="ghost"
              size="sm"
              class="text-[10px]"
              :disabled="store.postAnalytics.page === 0"
              @click="store.fetchPostAnalytics(store.postAnalytics.page - 1)"
            >
              ←
            </Button>
            <Button
              variant="ghost"
              size="sm"
              class="text-[10px]"
              :disabled="(store.postAnalytics.page + 1) * store.postAnalytics.size >= store.postAnalytics.total"
              @click="store.fetchPostAnalytics(store.postAnalytics.page + 1)"
            >
              →
            </Button>
          </div>
        </div>
      </CardContent>
    </Card>

    <Dialog :open="selectedPost !== null" @update:open="closePostDetails">
      <DialogContent class="sm:max-w-xl">
        <template v-if="selectedPost">
          <DialogHeader>
            <div class="flex items-center gap-2 pr-8">
              <SocialProviderIcon :provider="selectedPost.provider" class="size-4 shrink-0" />
              <DialogTitle>{{ previewText(selectedPost) }}</DialogTitle>
            </div>
            <DialogDescription>
              {{ $t('analytics.publishedOn', { date: new Date(selectedPost.publishedAt).toLocaleDateString() }) }}
            </DialogDescription>
          </DialogHeader>

          <div class="grid grid-cols-2 gap-px overflow-hidden rounded-lg border border-border bg-border sm:grid-cols-3">
            <div v-for="metric in [
              { label: $t('analytics.impressions'), value: formatNumber(selectedPost.impressions) },
              { label: $t('analytics.clicks'), value: formatNumber(selectedPost.clicks) },
              { label: $t('analytics.clickThroughRate'), value: formatRate(clickThroughRate(selectedPost)) },
              { label: $t('analytics.reactions'), value: formatNumber(selectedPost.reactions) },
              { label: $t('analytics.comments'), value: formatNumber(selectedPost.comments) },
              { label: $t('analytics.shares'), value: formatNumber(selectedPost.shares) },
            ]" :key="metric.label" class="bg-popover p-4">
              <p class="font-mono text-[9px] uppercase tracking-wider text-text-secondary">{{ metric.label }}</p>
              <p class="mt-2 font-mono text-xl tabular-nums text-text-display">{{ metric.value }}</p>
            </div>
          </div>

          <div class="flex items-center justify-between border-t border-border-subtle pt-4">
            <div>
              <p class="font-mono text-[9px] uppercase tracking-wider text-text-secondary">
                {{ $t('analytics.engagementRate') }}
              </p>
              <p class="mt-1 font-mono text-2xl tabular-nums text-text-display">
                {{ formatRate(selectedPost.engagementRate) }}
              </p>
            </div>
            <p class="font-mono text-[10px] text-text-secondary">
              {{ comparisonLabel(selectedPost) }}
            </p>
          </div>
        </template>
      </DialogContent>
    </Dialog>
  </div>
</template>
