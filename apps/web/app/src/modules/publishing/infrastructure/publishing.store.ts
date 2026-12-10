import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { consumeSseStream } from '@shared/lib/sse'
import type { ProviderCatalogItem } from '@shared/lib/provider-presentation'
import { resolveApiUrl, useAuthStore } from '@modules/auth'
import { useWorkspaceStore } from '@modules/workspace/infrastructure/workspace.store'
import type { Channel } from '@modules/publishing/domain/channel'
import { createCalendarInvalidationChannel } from '@modules/publishing/application/calendar-invalidation-channel'

export type { ProviderCatalogItem } from '@shared/lib/provider-presentation'
export type { Channel } from '@modules/publishing/domain/channel'

// ---------------------------------------------------------------------------
// Types — Channel & Publication (frontend model)
// ---------------------------------------------------------------------------

export type SocialProvider = 'twitter' | 'linkedin' | 'instagram' | 'facebook' | 'threads'

const SOCIAL_PROVIDERS = new Set<SocialProvider>([
  'twitter',
  'linkedin',
  'instagram',
  'facebook',
  'threads',
])

export function isSocialProvider(provider: string): provider is SocialProvider {
  return SOCIAL_PROVIDERS.has(provider as SocialProvider)
}

export type SocialConnectionResult = {
  connectionId: string
  workspaceId: string
  provider: string
  status: string
  account: SocialAccountSummary
}

export type SocialAccountSummary = {
  accountId: string
  providerAccountId: string
  displayName: string
  kind: string
  profileUrn: string | null
}

export type Publication = {
  id: string
  content: string
  title?: string
  channels: SocialProvider[]
  scheduledAt: string // ISO string
  scheduleMode?: 'NOW' | 'NEXT_SLOT' | 'SCHEDULED_AT'
  status:
    | 'DRAFT'
    | 'QUEUED'
    | 'SCHEDULED'
    | 'PROCESSING'
    | 'PUBLISHED'
    | 'BLOCKED'
    | 'FAILED'
    | 'CANCELLED'
  priority: boolean
  thumbnail?: string
  assetIds?: string[]
  mediaFiles?: File[] // Local file list for previewing uploads
  hasConflict?: boolean
  conflictingPublicationIds?: string[]
  /** The originating social account ID; used for direct account-level filtering. */
  accountId?: string
  /** LinkedIn external publication id (e.g. urn:li:share:...) — only set after a successful publish. */
  externalPublicationId?: string
  /** Direct URL to the published post on the provider (LinkedIn share URL). */
  publicUrl?: string
  /** Wall-clock instant the provider confirmed publish. */
  publishedAt?: string
  updatedAt?: string | null
  /** Reason the publication was blocked (e.g., account DISABLED or REQUIRES_RECONNECT). */
  blockedReason?: string
  /** Provider or domain error code explaining a FAILED publication. */
  errorCode?: string
  groupId?: string
}

export type PublicationUpdate = Partial<Publication> & {
  assetIds?: string[]
}

export type RecurringScheduleStatus = 'ACTIVE' | 'PAUSED' | 'CANCELLED'
export type RecurrenceFrequency = 'daily' | 'weekly' | 'monthly'

export type RecurringSchedule = {
  id: string
  workspaceId: string
  createdBy: string
  templatePostId: string
  frequency: RecurrenceFrequency
  interval: number
  daysOfWeek: number[]
  dayOfMonth: number | null
  endDate: string | null
  maxOccurrences: number | null
  timezone: string
  nextScheduledAt: string | null
  status: RecurringScheduleStatus
  createdAt: string | null
  updatedAt: string | null
}

export type RecurringScheduleInput = {
  frequency: RecurrenceFrequency
  interval: number
  daysOfWeek?: number[]
  dayOfMonth?: number | null
  endDate?: string | null
  maxOccurrences?: number | null
  startsAt: string
  timezone?: string
}

export type RecurringScheduleUpdate = Partial<RecurringScheduleInput> & {
  status?: RecurringScheduleStatus
}

// ---------------------------------------------------------------------------
// Types — Backend DTOs (calendar API response)
// ---------------------------------------------------------------------------

export type ActivityDensity = 'NONE' | 'LIGHT' | 'MEDIUM' | 'HIGH'

export type CalendarPublicationResult = {
  id: string
  workspaceId: string
  socialAccountId: string
  provider: string
  status: string
  scheduleMode: string
  priority: boolean
  title: string | null
  bodyText: string | null
  assetIds: string[]
  scheduledFor: string | null
  hasConflict: boolean
  conflictingPublicationIds: string[]
  externalPublicationId?: string | null
  publicUrl?: string | null
  publishedAt?: string | null
  previewUrl?: string | null
  updatedAt?: string | null
  blockedReason?: string | null
  errorCode?: string | null
  groupId?: string | null
}

export type ConflictEntry = {
  publicationId: string
  conflictingPublicationIds: string[]
  reason: string
}

export type ActivityEntry = {
  date: string // ISO LocalDate
  density: ActivityDensity
  count: number
}

export type CalendarResponse = {
  publications: CalendarPublicationResult[]
  conflicts: ConflictEntry[]
  activity: ActivityEntry[]
}

export type PublicationBatchTargetResult = {
  socialAccountId: string
  publicationId?: string
  status: string
  errorCode?: string
  errorMessage?: string
  groupId?: string
}

export type PublicationBatchResult = {
  status: 'ALL_CREATED' | 'PARTIAL' | 'ALL_FAILED'
  results: PublicationBatchTargetResult[]
}

function isPublicationBatchFailure(
  error: unknown,
): error is Error & { results: PublicationBatchTargetResult[] } {
  return (
    error instanceof Error &&
    'results' in error &&
    Array.isArray(error.results) &&
    error.results.every(
      (result) =>
        typeof result === 'object' &&
        result !== null &&
        'socialAccountId' in result &&
        typeof result.socialAccountId === 'string' &&
        'status' in result &&
        typeof result.status === 'string',
    )
  )
}

type PublicationMutationResult = {
  publicationId: string
  workspaceId: string
  socialAccountId: string
  status: string
  scheduleMode: string
  priority: boolean
  title: string | null
  bodyText: string | null
  assetIds: string[]
  scheduledFor: string | null
  nextSlotAfter: string | null
  externalPublicationId?: string | null
  publicUrl?: string | null
  publishedAt?: string | null
  updatedAt?: string | null
}

export type ConnectedSocialChannelSummary = {
  socialAccountId: string
  connectionId: string
  provider: string
  accountKind: string
  displayName: string
  status: string
  avatarUrl?: string | null
  connectedAt: string | null
  lastSyncedAt: string | null
}

export type ConnectedChannelsResponse = {
  channels: ConnectedSocialChannelSummary[]
}

export type RefreshChannelAvatarsResponse = {
  refreshedAccountIds: string[]
  skippedAccountIds: string[]
  failedAccountIds: string[]
  refreshed: number
  skipped: number
  failed: number
}

type ProviderCatalogResponse = {
  providers: ProviderCatalogItem[]
}

export type ProviderConnectionInitiationResult = {
  authorizationUrl: string
  state: string
  expiresAt: string
}

type ProviderConnectionOptions = {
  provider: SocialProvider
  redirectUri: string
}

/** Filter params accepted by fetchCalendar */
export type CalendarFilters = {
  status?: string
  socialAccountId?: string
  timezone?: string
}

export type PublicationInvalidation = {
  workspaceId: string
  publicationId: string
  socialAccountId?: string
  changeType: string
  occurredAt: string
}

const PUBLICATION_INVALIDATION_TYPES = new Set([
  'publication.created',
  'publication.updated',
  'publication.rescheduled',
  'publication.deleted',
  'publication.status-changed',
])

function isNonEmptyString(value: unknown): value is string {
  return typeof value === 'string' && value.length > 0
}

/**
 * Returns supported event metadata or null for an invalid shape or unknown change type.
 * Occurrence time must be nonempty but is not parsed; workspace filtering is left to callers.
 */
function toPublicationInvalidation(data: unknown): PublicationInvalidation | null {
  if (!data || typeof data !== 'object') return null
  const record = data as Record<string, unknown>
  if (!isNonEmptyString(record.workspaceId)) return null
  if (!isNonEmptyString(record.publicationId)) return null
  if (!isNonEmptyString(record.occurredAt)) return null
  if (
    typeof record.changeType !== 'string' ||
    !PUBLICATION_INVALIDATION_TYPES.has(record.changeType)
  ) {
    return null
  }
  if (record.socialAccountId !== undefined && typeof record.socialAccountId !== 'string')
    return null
  return {
    workspaceId: record.workspaceId,
    publicationId: record.publicationId,
    ...(typeof record.socialAccountId === 'string'
      ? { socialAccountId: record.socialAccountId }
      : {}),
    changeType: record.changeType,
    occurredAt: record.occurredAt,
  }
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/**
 * Normalizes a text input by trimming leading/trailing whitespace.
 * Internal spacing and intentional newlines are preserved.
 */
function normalizeText(input: string): string {
  return input.trim()
}

async function computeCsvHash(csvText: string): Promise<string> {
  const bytes = new TextEncoder().encode(csvText)
  const digest = await crypto.subtle.digest('SHA-256', bytes)
  return Array.from(new Uint8Array(digest))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('')
}

function deriveTimezone(): string {
  try {
    return Intl.DateTimeFormat().resolvedOptions().timeZone
  } catch {
    return 'UTC'
  }
}

function readStoredPublications(): string | null {
  if (typeof localStorage === 'undefined') return null
  return localStorage.getItem('pt_publications')
}

/** Maps a backend provider string to the frontend channel type. */
function toChannelProvider(backendProvider: string): Publication['channels'][number] {
  const lower = backendProvider.toLowerCase()
  return isSocialProvider(lower) ? lower : 'linkedin'
}

const CHANNEL_ATTACHMENT_LIMITS: Record<SocialProvider, number> = {
  linkedin: 9,
  twitter: 4,
  instagram: 10,
  facebook: 10,
  threads: 20,
}

function resolveChannelMaxAttachments(provider: string): number | undefined {
  return CHANNEL_ATTACHMENT_LIMITS[provider as SocialProvider]
}

function apiChannelToChannel(api: ConnectedSocialChannelSummary): Channel {
  const provider = api.provider.toLowerCase()

  return {
    id: api.socialAccountId,
    accountId: api.socialAccountId,
    name: api.displayName,
    provider,
    avatar: '',
    avatarUrl: api.avatarUrl ?? undefined,
    handle: api.displayName,
    status: api.status as Channel['status'],
    maxAttachments: resolveChannelMaxAttachments(provider),
  }
}

function findActiveSelectedChannel(
  channels: Channel[],
  selectedProviders: SocialProvider[],
  socialAccountId?: string,
): Channel | undefined {
  if (socialAccountId) {
    return channels.find((c) => c.accountId === socialAccountId && c.status === 'ACTIVE')
  }

  return channels.find(
    (c) =>
      c.status === 'ACTIVE' &&
      isSocialProvider(c.provider) &&
      selectedProviders.includes(c.provider),
  )
}

function matchesPublicationFilters(
  pub: Publication,
  filters: {
    channel?: string
    socialAccountId?: string
    tag?: string
    postType?: string
  },
): boolean {
  if (filters.channel && !(pub.channels as string[]).includes(filters.channel)) {
    return false
  }
  if (filters.socialAccountId && pub.accountId !== filters.socialAccountId) {
    return false
  }
  if (filters.tag && !pub.content.toLowerCase().includes(filters.tag.toLowerCase())) {
    return false
  }

  switch (filters.postType) {
    case 'queued':
      return pub.status === 'QUEUED'
    case 'published':
      return pub.status === 'PUBLISHED'
    case 'cancelled':
      return pub.status === 'CANCELLED'
    default:
      return true
  }
}

/** Converts a single API result to a frontend Publication. */
function apiResultToPublication(api: CalendarPublicationResult): Publication {
  return {
    id: api.id,
    content: api.bodyText ?? api.title ?? '',
    title: api.title ?? undefined,
    channels: [toChannelProvider(api.provider)],
    scheduledAt: api.scheduledFor ?? new Date().toISOString(),
    scheduleMode: api.scheduleMode as Publication['scheduleMode'],
    status: mapApiStatus(api.status),
    priority: api.priority,
    assetIds: api.assetIds,
    hasConflict: api.hasConflict,
    conflictingPublicationIds: api.conflictingPublicationIds,
    accountId: api.socialAccountId,
    externalPublicationId: api.externalPublicationId ?? undefined,
    publicUrl: api.publicUrl ?? undefined,
    publishedAt: api.publishedAt ?? undefined,
    updatedAt: api.updatedAt ?? null,
    blockedReason: api.blockedReason ?? undefined,
    errorCode: api.errorCode ?? undefined,
    groupId: api.groupId ?? undefined,
    thumbnail: api.previewUrl ? resolveApiUrl(api.previewUrl) : undefined,
  }
}

/**
 * Merges server mutation fields into the current publication, preserving other UI fields.
 * NEXT_SLOT uses nextSlotAfter for scheduledAt; absent scheduling becomes an empty string.
 * A missing updatedAt retains the current timestamp, and prior failure details are cleared.
 */
function publicationMutationResultToPublication(
  result: PublicationMutationResult,
  current: Publication,
): Publication {
  const scheduleMode = result.scheduleMode as Publication['scheduleMode']
  const scheduledAt = scheduleMode === 'NEXT_SLOT' ? result.nextSlotAfter : result.scheduledFor

  return {
    ...current,
    id: result.publicationId,
    title: result.title ?? undefined,
    content: result.bodyText ?? result.title ?? '',
    scheduledAt: scheduledAt ?? '',
    scheduleMode,
    status: mapApiStatus(result.status),
    priority: result.priority,
    assetIds: result.assetIds,
    accountId: result.socialAccountId,
    externalPublicationId: result.externalPublicationId ?? undefined,
    publicUrl: result.publicUrl ?? undefined,
    publishedAt: result.publishedAt ?? undefined,
    updatedAt: result.updatedAt ?? current.updatedAt ?? null,
    blockedReason: undefined,
    errorCode: undefined,
  }
}

/** Converts backend status strings to frontend union. */
function mapApiStatus(s: string): Publication['status'] {
  const valid: Set<string> = new Set([
    'DRAFT',
    'QUEUED',
    'SCHEDULED',
    'PROCESSING',
    'PUBLISHED',
    'BLOCKED',
    'FAILED',
    'CANCELLED',
  ])
  return valid.has(s) ? (s as Publication['status']) : 'DRAFT'
}

const MUTABLE_PUBLICATION_STATUSES = new Set<Publication['status']>([
  'DRAFT',
  'QUEUED',
  'SCHEDULED',
])

function isPublicationEditable(status: Publication['status']): boolean {
  return MUTABLE_PUBLICATION_STATUSES.has(status)
}

function isPublicationDeletable(status: Publication['status']): boolean {
  return MUTABLE_PUBLICATION_STATUSES.has(status)
}

// ---------------------------------------------------------------------------
// Store
// ---------------------------------------------------------------------------

export const usePublishingStore = defineStore('publishing', () => {
  const auth = useAuthStore()
  const workspace = useWorkspaceStore()

  const channels = ref<Channel[]>([])
  const channelsLoading = ref(false)
  const channelsError = ref<string | null>(null)
  const channelEventsConnected = ref(false)
  const channelEventsAbortController = ref<AbortController | null>(null)
  const publicationEventsConnected = ref(false)
  const publicationEventsAbortController = ref<AbortController | null>(null)
  const latestChannelsFetchId = ref(0)

  // Monotonic counter that tracks the most recent in-flight fetchCalendar call.
  // Stale callers compare their captured id against this and bail out before
  // writing to publications/activity/conflicts, so overlapping requests (e.g.
  // rapid watcher firings when URL state changes) cannot clobber newer data.
  const latestCalendarFetchId = ref(0)
  let invalidationChannel: ReturnType<typeof createCalendarInvalidationChannel> | null = null
  let invalidationWorkspaceId: string | null = null

  /**
   * Broadcasts mutation metadata for the authenticated active workspace; otherwise does nothing.
   * Channel errors propagate even when the mutation has already succeeded.
   */
  function emitCalendarInvalidation(
    publicationId: string | undefined,
    reason: 'created' | 'updated' | 'deleted' | 'rescheduled' | 'cancelled',
  ): void {
    const workspaceId = workspace.activeWorkspaceId
    if (!auth.isAuthenticated || !workspaceId) return
    if (invalidationWorkspaceId !== workspaceId) {
      invalidationChannel?.close()
      invalidationChannel = createCalendarInvalidationChannel(workspaceId)
      invalidationWorkspaceId = workspaceId
    }
    invalidationChannel?.publish({
      workspaceId,
      ...(publicationId ? { publicationId } : {}),
      reason,
    })
  }

  const providerCatalog = ref<ProviderCatalogItem[]>([])
  const providerCatalogError = ref<string | null>(null)
  const configuredProviders = ref<string[]>([])
  const providersLoading = ref(false)
  const latestProviderCatalogFetchId = ref(0)

  const recurringSchedules = ref<RecurringSchedule[]>([])
  const recurringSchedulesLoading = ref(false)
  const recurringSchedulesError = ref<string | null>(null)
  const latestRecurringSchedulesFetchId = ref(0)

  // Seeding initial mock publications
  const initialPublications: Publication[] = [
    {
      id: '48c5787c-4ddb-5cd5-b205-cd0f99e7fc07',
      content:
        'El error más común con DDD: crear modelos anémicos y tratar la base de datos como el centro del diseño. ¡Concéntrate en el comportamiento primero!',
      title: 'Common DDD Mistake',
      channels: ['linkedin', 'twitter'],
      scheduledAt: '2026-06-09T22:00:00Z',
      status: 'QUEUED',
      priority: false,
      thumbnail:
        'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=200&q=80',
    },
    {
      id: 'b52a13aa-706c-5325-9156-bcd2f04951d1',
      content:
        '¿Por qué tu Arquitectura debería seguir principios de diseño suizos? Minimalismo visual, tipografía clara y cero ruido ornamental.',
      title: 'Swiss Design Architecture',
      channels: ['linkedin'],
      scheduledAt: '2026-06-09T22:00:00Z',
      status: 'QUEUED',
      priority: false,
      thumbnail:
        'https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?auto=format&fit=crop&w=200&q=80',
    },
  ]

  // Persisted publications list
  const publications = ref<Publication[]>([])
  // Track object URLs for memory cleanup
  const objectUrls = new Map<string, string>()

  if (!auth.isAuthenticated) {
    const stored = readStoredPublications()
    if (stored) {
      try {
        publications.value = JSON.parse(stored)
      } catch {
        publications.value = initialPublications
      }
    } else {
      publications.value = initialPublications
    }
  } else {
    publications.value = []
  }

  // Activity & conflicts from calendar API
  const activity = ref<ActivityEntry[]>([])
  const conflicts = ref<ConflictEntry[]>([])

  // Active filters and settings
  const userTimezone = ref(deriveTimezone())
  const filterTag = ref('')
  const filterChannel = ref('')
  const filterPostType = ref('all')
  const filterSocialAccountId = ref('')
  const viewMode = ref<'calendar' | 'list'>('calendar')

  // Reconnect state
  const isReconnectRequiredStatus = (status: Channel['status']) =>
    status === 'REQUIRES_RECONNECT' || status === 'REVOKED' || status === 'EXPIRED'

  const hasReconnectRequiredChannels = computed(() =>
    channels.value.some((ch) => isReconnectRequiredStatus(ch.status)),
  )

  /**
   * True when no connected channels are available.
   * Used as a guard to block post creation UI when the workspace has no channels.
   */
  const hasNoChannels = computed(
    () => channels.value.filter((ch) => ch.status === 'ACTIVE').length === 0,
  )
  const reconnectRequiredChannels = computed(() =>
    channels.value.filter((ch) => isReconnectRequiredStatus(ch.status)),
  )

  /** Filters for the calendar API — derived from reactive filter state. */
  const calendarFilters = computed<CalendarFilters>(() => ({
    ...(filterPostType.value === 'all' ? {} : { status: filterPostType.value.toUpperCase() }),
    ...(filterSocialAccountId.value ? { socialAccountId: filterSocialAccountId.value } : {}),
  }))

  // Save changes helper
  /**
   * Persists guest publications when localStorage exists; authenticated data is not saved.
   * Serialization and storage errors propagate.
   */
  function saveToStorage(): void {
    if (auth.isAuthenticated || typeof localStorage === 'undefined') return
    localStorage.setItem('pt_publications', JSON.stringify(publications.value))
  }

  // -----------------------------------------------------------------------
  // Actions — Channel API
  // -----------------------------------------------------------------------

  async function fetchChannels(): Promise<Channel[]> {
    const fetchId = ++latestChannelsFetchId.value
    if (!auth.isAuthenticated) {
      channels.value = []
      channelsError.value = null
      return []
    }

    channelsLoading.value = true
    channelsError.value = null

    try {
      const data = await auth.apiFetch<ConnectedChannelsResponse>('/api/publishing/channels', {
        method: 'GET',
        workspaceScoped: true,
      })
      if (fetchId !== latestChannelsFetchId.value) return channels.value
      channels.value = data.channels.map(apiChannelToChannel)
      await refreshAvatarsAfterFetch(fetchId)
      return channels.value
    } catch (err) {
      if (fetchId !== latestChannelsFetchId.value) return channels.value
      const message = err instanceof Error ? err.message : 'Unable to load connected channels.'
      channelsError.value = message
      throw err
    } finally {
      if (fetchId === latestChannelsFetchId.value) channelsLoading.value = false
    }
  }

  /**
   * Refreshes stale provider avatar URLs after channels load. A single reload
   * follows when avatars changed; refresh failures never break the loaded list.
   */
  async function refreshAvatarsAfterFetch(fetchId: number): Promise<void> {
    let result: RefreshChannelAvatarsResponse | null = null
    try {
      result = await auth.apiFetch<RefreshChannelAvatarsResponse>(
        '/api/publishing/channels/refresh-avatars',
        { method: 'POST', workspaceScoped: true },
      )
    } catch {
      return
    }
    if (fetchId !== latestChannelsFetchId.value) return
    if ((result?.refreshed ?? 0) <= 0) return
    try {
      const data = await auth.apiFetch<ConnectedChannelsResponse>('/api/publishing/channels', {
        method: 'GET',
        workspaceScoped: true,
      })
      if (fetchId !== latestChannelsFetchId.value) return
      channels.value = data.channels.map(apiChannelToChannel)
    } catch {
      return
    }
  }

  async function fetchProviderCatalog(): Promise<ProviderCatalogItem[]> {
    const fetchId = ++latestProviderCatalogFetchId.value
    if (!auth.isAuthenticated) {
      providerCatalog.value = []
      providerCatalogError.value = null
      configuredProviders.value = []
      return []
    }

    providersLoading.value = true
    providerCatalogError.value = null
    providerCatalog.value = []
    try {
      const data = await auth.apiFetch<ProviderCatalogResponse>(
        '/api/publishing/channels/providers',
        { method: 'GET', workspaceScoped: true },
      )
      if (fetchId !== latestProviderCatalogFetchId.value) return providerCatalog.value
      providerCatalog.value = data.providers
      configuredProviders.value = data.providers
        .filter((provider) => provider.state === 'AVAILABLE')
        .map((provider) => provider.provider)
      return providerCatalog.value
    } catch (err) {
      if (fetchId !== latestProviderCatalogFetchId.value) return providerCatalog.value
      providerCatalog.value = []
      configuredProviders.value = []
      providerCatalogError.value =
        err instanceof Error ? err.message : 'Unable to load available providers.'
      throw err
    } finally {
      if (fetchId === latestProviderCatalogFetchId.value) providersLoading.value = false
    }
  }

  async function fetchConfiguredProviders(): Promise<void> {
    await fetchProviderCatalog()
  }

  async function refreshWorkspaceData(): Promise<void> {
    await Promise.allSettled([fetchChannels(), fetchProviderCatalog()])
  }

  function recurringPath(): string {
    const workspaceId = workspace.activeWorkspaceId
    if (!workspaceId) throw new Error('Select a workspace before managing recurring posts.')
    return `/api/v1/workspaces/${encodeURIComponent(workspaceId)}/recurring`
  }

  async function fetchRecurringSchedules(): Promise<RecurringSchedule[]> {
    const fetchId = ++latestRecurringSchedulesFetchId.value
    recurringSchedulesLoading.value = true
    recurringSchedulesError.value = null
    try {
      if (!auth.isAuthenticated) {
        recurringSchedules.value = []
        return []
      }
      const data = await auth.apiFetch<{ schedules: RecurringSchedule[] }>(recurringPath(), {
        method: 'GET',
        workspaceScoped: true,
      })
      if (fetchId !== latestRecurringSchedulesFetchId.value) return recurringSchedules.value
      recurringSchedules.value = data.schedules
      return data.schedules
    } catch (error) {
      if (fetchId !== latestRecurringSchedulesFetchId.value) return recurringSchedules.value
      recurringSchedulesError.value =
        error instanceof Error ? error.message : 'Unable to load recurring schedules.'
      throw error
    } finally {
      if (fetchId === latestRecurringSchedulesFetchId.value) recurringSchedulesLoading.value = false
    }
  }

  async function createRecurringSchedule(
    templatePostId: string,
    input: RecurringScheduleInput,
  ): Promise<RecurringSchedule> {
    const data = await auth.apiFetch<RecurringSchedule>(recurringPath(), {
      method: 'POST',
      body: JSON.stringify({ templatePostId, ...input }),
      workspaceScoped: true,
    })
    recurringSchedules.value = [...recurringSchedules.value, data]
    return data
  }

  async function updateRecurringSchedule(
    id: string,
    input: RecurringScheduleUpdate,
  ): Promise<RecurringSchedule> {
    const data = await auth.apiFetch<RecurringSchedule>(
      `${recurringPath()}/${encodeURIComponent(id)}`,
      {
        method: 'PATCH',
        body: JSON.stringify(input),
        workspaceScoped: true,
      },
    )
    const index = recurringSchedules.value.findIndex((schedule) => schedule.id === id)
    if (index >= 0) recurringSchedules.value[index] = data
    return data
  }

  async function cancelRecurringSchedule(id: string): Promise<void> {
    await auth.apiFetch(`${recurringPath()}/${encodeURIComponent(id)}`, {
      method: 'DELETE',
      workspaceScoped: true,
    })
    const schedule = recurringSchedules.value.find((item) => item.id === id)
    if (schedule) schedule.status = 'CANCELLED'
  }

  const isLinkedInConfigured = computed(() => configuredProviders.value.includes('linkedin'))

  async function connectProviderPersonalProfile(
    provider: SocialProvider,
    redirectUri = `${globalThis.location.origin}/integrations/${provider}/callback`,
  ): Promise<ProviderConnectionInitiationResult> {
    const data = await auth.apiFetch<ProviderConnectionInitiationResult>(
      `/api/publishing/${provider}/connections/initiate`,
      {
        method: 'POST',
        body: JSON.stringify({ redirectUri }),
        workspaceScoped: true,
      },
    )
    globalThis.location.assign(data.authorizationUrl)
    return data
  }

  async function connectLinkedInPersonalProfile(
    redirectUri = `${globalThis.location.origin}/integrations/linkedin/callback`,
  ): Promise<ProviderConnectionInitiationResult> {
    return connectProviderPersonalProfile('linkedin', redirectUri)
  }

  async function connectThreadsPersonalProfile(
    redirectUri = `${globalThis.location.origin}/integrations/threads/callback`,
  ): Promise<ProviderConnectionInitiationResult> {
    return connectProviderPersonalProfile('threads', redirectUri)
  }

  async function completeProviderConnectionFromCallback(
    opts: ProviderConnectionOptions & { code: string; state: string },
  ): Promise<SocialConnectionResult> {
    const result = await auth.apiFetch<SocialConnectionResult>(
      `/api/publishing/${opts.provider}/connections/complete`,
      {
        method: 'POST',
        body: JSON.stringify({
          authorizationCode: opts.code,
          redirectUri: opts.redirectUri,
          state: opts.state,
        }),
        workspaceScoped: true,
      },
    )
    await fetchChannels()
    return result
  }

  async function completeLinkedInConnectionFromCallback(opts: {
    code: string
    state: string
    redirectUri: string
  }): Promise<SocialConnectionResult> {
    return completeProviderConnectionFromCallback({ ...opts, provider: 'linkedin' })
  }

  async function subscribeChannelEvents(): Promise<null> {
    if (!auth.isAuthenticated) {
      channelEventsConnected.value = false
      return null
    }

    unsubscribeChannelEvents()
    const abortController = new AbortController()
    channelEventsAbortController.value = abortController

    try {
      const response = await auth.apiFetchRaw('/api/publishing/channels/events', {
        method: 'GET',
        headers: { Accept: 'text/event-stream' },
        workspaceScoped: true,
        signal: abortController.signal,
      })
      channelEventsConnected.value = true
      await consumeSseStream(response, async ({ event }) => {
        if (event === 'connected-channel.updated' || event === 'connected-channel.removed') {
          await fetchChannels()
        }
      })
    } catch (err) {
      if (!abortController.signal.aborted) {
        console.warn('Channel event stream unavailable; continuing with REST channel list.', err)
      }
    } finally {
      if (channelEventsAbortController.value === abortController) {
        channelEventsAbortController.value = null
      }
      channelEventsConnected.value = false
    }

    return null
  }

  function unsubscribeChannelEvents(): void {
    channelEventsAbortController.value?.abort()
    channelEventsAbortController.value = null
    channelEventsConnected.value = false
  }

  async function subscribePublicationEvents(
    onInvalidation: (event: PublicationInvalidation) => void,
  ): Promise<null | 'unavailable'> {
    if (!auth.isAuthenticated) {
      publicationEventsConnected.value = false
      return null
    }

    unsubscribePublicationEvents()
    const abortController = new AbortController()
    publicationEventsAbortController.value = abortController

    try {
      const response = await auth.apiFetchRaw('/api/publishing/publications/events', {
        method: 'GET',
        headers: { Accept: 'text/event-stream' },
        workspaceScoped: true,
        signal: abortController.signal,
      })
      if (
        publicationEventsAbortController.value !== abortController ||
        abortController.signal.aborted
      ) {
        await response.body?.cancel()
        return null
      }
      publicationEventsConnected.value = true
      await consumeSseStream<unknown>(response, ({ data }) => {
        if (
          abortController.signal.aborted ||
          publicationEventsAbortController.value !== abortController
        )
          return
        const invalidation = toPublicationInvalidation(data)
        if (!invalidation) return
        if (invalidation.workspaceId !== workspace.activeWorkspaceId) return
        onInvalidation(invalidation)
      })
    } catch (err) {
      if (
        publicationEventsAbortController.value === abortController &&
        !abortController.signal.aborted
      ) {
        console.warn('Publication event stream unavailable; continuing with REST calendar.', err)
        if (
          typeof err === 'object' &&
          err !== null &&
          'status' in err &&
          (err.status === 404 || err.status === 405)
        )
          return 'unavailable'
      }
    } finally {
      if (publicationEventsAbortController.value === abortController) {
        publicationEventsAbortController.value = null
        publicationEventsConnected.value = false
      }
    }

    return null
  }

  function unsubscribePublicationEvents(): void {
    publicationEventsAbortController.value?.abort()
    publicationEventsAbortController.value = null
    publicationEventsConnected.value = false
  }

  // -----------------------------------------------------------------------
  // Actions — Calendar API
  // -----------------------------------------------------------------------

  /**
   * Fetch publications, conflicts, and activity for a date range.
   * from is inclusive and to is exclusive for authenticated API requests.
   * Request failures are caught and leave authenticated calendar data unchanged.
   * Guests filter existing local publications, without applying the requested date range,
   * and clear conflicts and activity. Local storage failures propagate.
   *
   * Overlapping calls are guarded by `latestCalendarFetchId`: each invocation
   * captures a monotonic id on entry and only writes to the store if its id
   * is still the latest one when the response (or fallback) resolves. This
   * prevents stale responses from clobbering fresher data when the URL
   * state changes faster than the network round-trip completes.
   */
  async function fetchCalendar(from: string, to: string, filters?: CalendarFilters): Promise<void> {
    const fetchId = ++latestCalendarFetchId.value
    const params = buildCalendarQuery(from, to, filters)

    if (auth.isAuthenticated) {
      try {
        await applyRemoteCalendar(fetchId, params)
        return
      } catch (err) {
        console.warn('Calendar API unavailable', err)
      }
    }

    if (auth.isAuthenticated) return
    if (isStaleFetch(fetchId)) return
    applyLocalCalendarFallback()
  }

  function buildCalendarQuery(from: string, to: string, filters?: CalendarFilters): string {
    const params = new URLSearchParams({
      from,
      to,
      timezone: filters?.timezone ?? userTimezone.value,
    })
    if (filters?.status) params.set('status', filters.status)
    if (filters?.socialAccountId) params.set('socialAccountId', filters.socialAccountId)
    return params.toString()
  }

  async function applyRemoteCalendar(fetchId: number, query: string): Promise<void> {
    const data = await auth.apiFetch<CalendarResponse>(
      `/api/publishing/publications/calendar?${query}`,
      { workspaceScoped: true },
    )
    if (isStaleFetch(fetchId)) return

    publications.value = data.publications.map(apiResultToPublication)
    activity.value = data.activity
    conflicts.value = data.conflicts
    pruneStaleObjectUrls(publications.value.map((p) => p.id))
    saveToStorage()
  }

  /**
   * Filters guest publications with the current store filters, clears activity and conflicts,
   * then persists the result. Authenticated calls do nothing; storage failures propagate.
   */
  function applyLocalCalendarFallback(): void {
    if (auth.isAuthenticated) return
    publications.value = applyLocalFilters(publications.value)
    activity.value = []
    conflicts.value = []
    saveToStorage()
  }

  function isStaleFetch(fetchId: number): boolean {
    return fetchId !== latestCalendarFetchId.value
  }

  function pruneStaleObjectUrls(activeIds: string[]): void {
    const active = new Set(activeIds)
    for (const id of objectUrls.keys()) {
      if (active.has(id)) continue
      const url = objectUrls.get(id)
      if (url) URL.revokeObjectURL(url)
      objectUrls.delete(id)
    }
  }

  /**
   * Quick-creates a scheduled publication from a calendar cell without assets or multiple channels.
   * Inserts the API result when authenticated, otherwise creates a guest publication locally.
   * API errors propagate before insertion; storage or broadcast errors can occur after insertion.
   */
  async function quickCreatePost(opts: {
    socialAccountId: string
    title?: string
    bodyText: string
    scheduledFor: string
    priority?: boolean
  }): Promise<Publication> {
    const localPub: Publication = {
      id: crypto.randomUUID(),
      content: opts.bodyText,
      title: opts.title,
      channels: [toChannelProvider('linkedin')],
      accountId: opts.socialAccountId,
      scheduledAt: opts.scheduledFor,
      scheduleMode: 'SCHEDULED_AT',
      status: 'QUEUED',
      priority: opts.priority ?? false,
    }

    const newPub = auth.isAuthenticated
      ? publicationMutationResultToPublication(
          await auth.apiFetch<PublicationMutationResult>(
            '/api/publishing/publications/quick-create',
            {
              method: 'POST',
              body: JSON.stringify({
                socialAccountId: opts.socialAccountId,
                title: opts.title ?? 'Quick post',
                bodyText: opts.bodyText,
                scheduledFor: opts.scheduledFor,
                priority: opts.priority ?? false,
              }),
              workspaceScoped: true,
            },
          ),
          localPub,
        )
      : localPub

    publications.value.unshift(newPub)
    saveToStorage()
    emitCalendarInvalidation(newPub.id, 'created')
    return newPub
  }

  /**
   * Reschedule a publication with optimistic update + rollback on failure.
   * Returns the updated publication and broadcasts authenticated changes. Missing IDs throw.
   * Authenticated request or broadcast errors restore the previous entry if still present
   * and are rethrown. Guest changes are saved locally; storage errors propagate.
   */
  async function reschedulePublication(id: string, newScheduledFor: string): Promise<Publication> {
    const idx = publications.value.findIndex((p) => p.id === id)
    if (idx === -1) throw new Error(`Publication ${id} not found`)

    const current = publications.value[idx]
    if (!current) throw new Error(`Publication ${id} not found`)

    const previous: Publication = { ...current }
    const rollbackValue = previous.scheduledAt

    // Optimistic update
    publications.value[idx] = { ...previous, scheduledAt: newScheduledFor }

    if (auth.isAuthenticated) {
      try {
        await auth.apiFetch<unknown>(`/api/publishing/publications/${id}/reschedule`, {
          method: 'PATCH',
          body: JSON.stringify({
            scheduleMode: 'SCHEDULED_AT',
            scheduledFor: newScheduledFor,
            priority: previous.priority,
          }),
          workspaceScoped: true,
        })
        saveToStorage()
        const updatedIdx = publications.value.findIndex((p) => p.id === id)
        const updated = publications.value[updatedIdx]
        if (!updated) throw new Error(`Publication ${id} not found after reschedule`)
        emitCalendarInvalidation(id, 'rescheduled')
        return updated
      } catch (err) {
        // Rollback
        const rollbackIdx = publications.value.findIndex((p) => p.id === id)
        if (rollbackIdx !== -1) {
          publications.value[rollbackIdx] = { ...previous, scheduledAt: rollbackValue }
        }
        saveToStorage()
        throw err
      }
    }

    // Unauthenticated: just save locally
    saveToStorage()
    const updatedIdx = publications.value.findIndex((p) => p.id === id)
    const updated = publications.value[updatedIdx]
    if (!updated) throw new Error(`Publication ${id} not found after save`)
    return updated
  }

  /**
   * Retries an existing publication in NOW mode through the API and broadcasts the change.
   * Guests only set the local status to QUEUED and clear failure details. Returns the result.
   * Missing IDs throw; authenticated errors restore the previous entry if present and propagate.
   * Guest storage errors propagate after the local update.
   */
  async function retryPublication(id: string): Promise<Publication> {
    const idx = publications.value.findIndex((p) => p.id === id)
    if (idx === -1) throw new Error(`Publication ${id} not found`)

    const current = publications.value[idx]
    if (!current) throw new Error(`Publication ${id} not found`)

    const previous: Publication = { ...current }

    if (auth.isAuthenticated) {
      try {
        const result = await auth.apiFetch<PublicationMutationResult>(
          `/api/publishing/publications/${id}/retry`,
          {
            method: 'POST',
            body: JSON.stringify({
              scheduleMode: 'NOW',
              priority: previous.priority,
            }),
            workspaceScoped: true,
          },
        )
        const updated = publicationMutationResultToPublication(result, previous)
        const updatedIdx = publications.value.findIndex((p) => p.id === id)
        if (updatedIdx !== -1) {
          publications.value[updatedIdx] = updated
        }
        saveToStorage()
        emitCalendarInvalidation(id, 'updated')
        return updated
      } catch (err) {
        const rollbackIdx = publications.value.findIndex((p) => p.id === id)
        if (rollbackIdx !== -1) {
          publications.value[rollbackIdx] = previous
        }
        saveToStorage()
        throw err
      }
    }

    const updated: Publication = {
      ...previous,
      status: 'QUEUED',
      blockedReason: undefined,
      errorCode: undefined,
    }
    const updatedIdx = publications.value.findIndex((p) => p.id === id)
    if (updatedIdx !== -1) {
      publications.value[updatedIdx] = updated
    }
    saveToStorage()
    return updated
  }

  function bulkBasePath(): string {
    const workspaceId = workspace.activeWorkspaceId
    if (!workspaceId) throw new Error('Select a workspace before bulk import.')
    return `/api/v1/workspaces/${encodeURIComponent(workspaceId)}/bulk`
  }

  async function validateBulk(
    csvText: string,
  ): Promise<import('@modules/publishing/domain/bulk').ValidateBulkResult> {
    return await auth.apiFetch<import('@modules/publishing/domain/bulk').ValidateBulkResult>(
      `${bulkBasePath()}/validate`,
      { method: 'POST', body: JSON.stringify({ csvText }), workspaceScoped: true },
    )
  }

  async function scheduleBulk(
    csvText: string,
    csvHash?: string,
  ): Promise<import('@modules/publishing/domain/bulk').ScheduleBulkResult> {
    const hash =
      csvHash ??
      (typeof crypto !== 'undefined' && crypto.subtle ? await computeCsvHash(csvText) : csvText)
    return auth.apiFetch<import('@modules/publishing/domain/bulk').ScheduleBulkResult>(
      `${bulkBasePath()}/schedule`,
      { method: 'POST', body: JSON.stringify({ csvText, csvHash: hash }), workspaceScoped: true },
    )
  }

  async function fetchBulkJob(
    jobId: string,
  ): Promise<import('@modules/publishing/domain/bulk').BulkJobResult> {
    return await auth.apiFetch<import('@modules/publishing/domain/bulk').BulkJobResult>(
      `${bulkBasePath()}/jobs/${encodeURIComponent(jobId)}`,
      { method: 'GET', workspaceScoped: true },
    )
  }

  async function fetchBulkTemplates(): Promise<
    import('@modules/publishing/domain/bulk').BulkTemplatesResult
  > {
    return await auth.apiFetch<import('@modules/publishing/domain/bulk').BulkTemplatesResult>(
      `${bulkBasePath()}/templates`,
      { method: 'GET', workspaceScoped: true },
    )
  }

  async function fetchBulkTemplateCsv(templateId: string): Promise<string> {
    const response = await auth.apiFetchRaw(
      `${bulkBasePath()}/templates/${encodeURIComponent(templateId)}/csv`,
      {
        method: 'GET',
        workspaceScoped: true,
      },
    )
    return response.text()
  }

  // -----------------------------------------------------------------------
  // Actions — Existing  (modified with fallback awareness)
  /**
   * Creates and queues a publication using the selected channels and scheduling options.
   * Authenticated creation requires a connected LinkedIn channel and propagates API errors
   * before insertion. Guests save locally. Storage or broadcast errors can propagate after
   * insertion; blob thumbnails are tracked for later cleanup.
   *
   * @param post - Publication content, channels, scheduling options, priority, and optional media.
   * @param post.scheduleMode - Scheduling mode: `NOW`, `SCHEDULED_AT`, or `NEXT_SLOT`; defaults to `SCHEDULED_AT`.
   * @param post.scheduledAt - Requested publication time for `SCHEDULED_AT`.
   * @param post.nextSlotAfter - Earliest acceptable time for `NEXT_SLOT`.
   * @returns The created publication.
   *
   * @example
   * ```ts
   * await schedulePost({
   *   content: 'Scheduled update',
   *   channels: ['linkedin'],
   *   scheduledAt: '2025-03-15T09:00:00Z',
   *   priority: false,
   * })
   * ```
   */

  async function scheduleMultiChannel(input: {
    title?: string
    scheduleMode: 'NOW' | 'SCHEDULED_AT' | 'NEXT_SLOT'
    scheduledAt?: string
    nextSlotAfter?: string
    priority: boolean
    assetIds?: string[]
    followUps?: Array<{ bodyText: string; delayMinutes: number; assetIds?: string[] }>
    targets: Array<{ socialAccountId: string; provider: SocialProvider; content: string }>
  }): Promise<PublicationBatchResult> {
    if (!auth.isAuthenticated) {
      throw new Error('Multi-channel publishing requires an authenticated workspace.')
    }

    const targets = input.targets.map((target) => {
      const channel = channels.value.find(
        (candidate) =>
          candidate.accountId === target.socialAccountId && candidate.status === 'ACTIVE',
      )
      if (!channel) {
        throw new Error('A selected social account is unavailable.')
      }
      return { ...target, channel }
    })
    let result: PublicationBatchResult
    try {
      result = await auth.apiFetch<PublicationBatchResult>('/api/publishing/publications/batch', {
        method: 'POST',
        body: JSON.stringify({
          title: input.title,
          bodyText: targets[0]?.content ?? '',
          targets: targets.map(({ socialAccountId, content }) => ({
            socialAccountId,
            bodyText: content,
            assetIds: input.assetIds ?? [],
          })),
          scheduleMode: input.scheduleMode,
          scheduledFor: input.scheduledAt,
          nextSlotAfter: input.nextSlotAfter,
          priority: input.priority,
          ...(input.followUps && input.followUps.length > 0 ? { followUps: input.followUps } : {}),
        }),
        workspaceScoped: true,
      })
    } catch (error) {
      if (isPublicationBatchFailure(error)) {
        result = { status: 'ALL_FAILED', results: error.results }
      } else {
        throw error
      }
    }

    for (const targetResult of result.results) {
      if (!targetResult.publicationId) continue
      const target = targets.find(
        (candidate) => candidate.socialAccountId === targetResult.socialAccountId,
      )
      if (!target) continue
      const publication: Publication = {
        id: targetResult.publicationId,
        content: target.content,
        title: input.title,
        channels: [target.provider],
        scheduledAt:
          input.scheduleMode === 'NEXT_SLOT'
            ? (input.nextSlotAfter ?? new Date().toISOString())
            : (input.scheduledAt ?? new Date().toISOString()),
        scheduleMode: input.scheduleMode,
        status: input.scheduleMode === 'NOW' ? 'QUEUED' : 'SCHEDULED',
        priority: input.priority,
        assetIds: input.assetIds ?? [],
        accountId: target.socialAccountId,
        groupId: targetResult.groupId,
      }
      publications.value.unshift(publication)
      emitCalendarInvalidation(publication.id, 'created')
    }
    saveToStorage()
    return result
  }

  async function schedulePost(post: {
    content: string
    title?: string
    channels: SocialProvider[]
    scheduledAt?: string
    nextSlotAfter?: string
    scheduleMode?: 'NOW' | 'SCHEDULED_AT' | 'NEXT_SLOT'
    priority: boolean
    thumbnail?: string
    assetIds?: string[]
    socialAccountId?: string
    followUps?: Array<{ bodyText: string; delayMinutes: number; assetIds?: string[] }>
  }): Promise<Publication> {
    const publicationId = crypto.randomUUID()

    const effectiveMode = post.scheduleMode ?? 'SCHEDULED_AT'
    const effectiveScheduledAt =
      effectiveMode === 'SCHEDULED_AT'
        ? (post.scheduledAt ?? new Date().toISOString())
        : (post.nextSlotAfter ?? new Date().toISOString())

    const newPub: Publication = {
      id: publicationId,
      content: normalizeText(post.content),
      title: post.title || undefined,
      channels: post.channels,
      accountId: post.socialAccountId,
      scheduledAt: effectiveScheduledAt,
      status: 'QUEUED',
      priority: post.priority,
      thumbnail: post.thumbnail,
      assetIds: post.assetIds ?? [],
    }

    const persistedPub = auth.isAuthenticated
      ? publicationMutationResultToPublication(
          await syncPublicationWithApi(post, effectiveMode),
          newPub,
        )
      : newPub

    publications.value.unshift(persistedPub)
    if (typeof persistedPub.thumbnail === 'string' && persistedPub.thumbnail.startsWith('blob:')) {
      objectUrls.set(persistedPub.id, persistedPub.thumbnail)
    }
    saveToStorage()
    emitCalendarInvalidation(persistedPub.id, 'created')
    return persistedPub
  }

  /** Syncs an authenticated LinkedIn publication and returns backend server truth. */
  function syncPublicationWithApi(
    post: Parameters<typeof schedulePost>[0],
    effectiveMode: string,
  ): Promise<PublicationMutationResult> {
    const selectedChannel = findActiveSelectedChannel(
      channels.value,
      post.channels,
      post.socialAccountId,
    )
    if (!selectedChannel?.accountId) {
      throw new Error('Connect a social profile before scheduling authenticated posts.')
    }

    const resolvedAssetIds = post.assetIds ?? []

    return auth.apiFetch<PublicationMutationResult>('/api/publishing/publications', {
      method: 'POST',
      body: JSON.stringify({
        socialAccountId: selectedChannel.accountId,
        title: post.title || 'Post via Web App',
        bodyText: normalizeText(post.content),
        assetIds: resolvedAssetIds,
        scheduleMode: effectiveMode,
        ...(effectiveMode === 'SCHEDULED_AT' ? { scheduledFor: post.scheduledAt } : {}),
        ...(effectiveMode === 'NEXT_SLOT' ? { nextSlotAfter: post.nextSlotAfter } : {}),
        priority: post.priority,
        ...(post.followUps && post.followUps.length > 0 ? { followUps: post.followUps } : {}),
      }),
      workspaceScoped: true,
    })
  }

  /**
   * Deletes through the API when authenticated, removes the local entry, and releases its blob URL.
   * Missing IDs and API failures throw before local removal. Storage or broadcast errors can
   * propagate after removal.
   */
  async function deletePost(id: string): Promise<void> {
    if (!publications.value.some((p) => p.id === id)) {
      throw new Error(`Publication ${id} not found`)
    }

    if (auth.isAuthenticated) {
      await auth.apiFetch<PublicationMutationResult>(`/api/publishing/publications/${id}`, {
        method: 'DELETE',
        workspaceScoped: true,
      })
    }

    const url = objectUrls.get(id)
    if (url) {
      URL.revokeObjectURL(url)
      objectUrls.delete(id)
    }
    publications.value = publications.value.filter((p) => p.id !== id)
    saveToStorage()
    emitCalendarInvalidation(id, 'deleted')
  }

  /**
   * Marks an existing local entry CANCELLED and broadcasts authenticated changes; missing IDs
   * are ignored. Makes no cancellation API request. Storage or broadcast errors propagate.
   */
  function cancelPost(id: string): void {
    const post = publications.value.find((p) => p.id === id)
    if (post) {
      post.status = 'CANCELLED'
      saveToStorage()
      emitCalendarInvalidation(id, 'cancelled')
    }
  }

  /**
   * Update tracked object URLs (blob revocations / assignments) for a publication.
   * Shared between the authenticated and unauthenticated paths of updatePost
   * to avoid duplicated cognitive complexity.
   */
  function updateTrackedObjectUrls(
    id: string,
    updates: { thumbnail?: string },
    _current: { thumbnail?: string },
  ): void {
    if (!Object.hasOwn(updates, 'thumbnail')) return

    const trackedUrl = objectUrls.get(id)
    if (trackedUrl) {
      URL.revokeObjectURL(trackedUrl)
      objectUrls.delete(id)
    }

    if (typeof updates.thumbnail === 'string' && updates.thumbnail.startsWith('blob:')) {
      objectUrls.set(id, updates.thumbnail)
    }
  }

  /**
   * Updates an existing publication through the API when authenticated, otherwise locally.
   * Returns the merged entry, updates tracked thumbnail URLs, and broadcasts authenticated changes.
   * Omitted assetIds preserve assets; explicitly supplied nullish assetIds clear them in API requests.
   * Missing IDs and API failures throw before local changes; storage or broadcast failures can
   * propagate after the update.
   */
  async function updatePost(id: string, updates: PublicationUpdate): Promise<Publication> {
    const current = publications.value.find((p) => p.id === id)
    if (!current) {
      throw new Error(`Publication ${id} not found`)
    }

    if (auth.isAuthenticated) {
      const result = await auth.apiFetch<PublicationMutationResult>(
        `/api/publishing/publications/${id}`,
        {
          method: 'PATCH',
          body: JSON.stringify({
            socialAccountId: current.accountId,
            title: updates.title ?? current.title ?? null,
            bodyText: updates.content ?? current.content,
            ...(Object.hasOwn(updates, 'assetIds') ? { assetIds: updates.assetIds ?? [] } : {}),
            scheduleMode: updates.scheduleMode ?? current.scheduleMode ?? 'SCHEDULED_AT',
            scheduledFor: updates.scheduledAt ?? current.scheduledAt,
            priority: updates.priority ?? current.priority,
          }),
          workspaceScoped: true,
        },
      )

      updateTrackedObjectUrls(id, updates, current)

      const merged = publicationMutationResultToPublication(result, {
        ...current,
        ...updates,
      })
      publications.value[publications.value.indexOf(current)] = merged
      saveToStorage()
      emitCalendarInvalidation(id, 'updated')
      return merged
    }

    updateTrackedObjectUrls(id, updates, current)
    const updated = { ...current, ...updates }
    publications.value[publications.value.indexOf(current)] = updated
    saveToStorage()
    emitCalendarInvalidation(id, 'updated')
    return updated
  }

  // -----------------------------------------------------------------------
  // Helpers — local filtering fallback
  // -----------------------------------------------------------------------

  function applyLocalFilters(list: Publication[]): Publication[] {
    return list.filter((pub) =>
      matchesPublicationFilters(pub, {
        channel: filterChannel.value || undefined,
        socialAccountId: filterSocialAccountId.value || undefined,
        tag: filterTag.value || undefined,
        postType: filterPostType.value === 'all' ? undefined : filterPostType.value,
      }),
    )
  }

  // -----------------------------------------------------------------------
  // Public surface
  // -----------------------------------------------------------------------

  return {
    // State
    channels,
    channelsLoading,
    channelsError,
    channelEventsConnected,
    channelEventsAbortController,
    publicationEventsConnected,
    publicationEventsAbortController,
    providerCatalog,
    providerCatalogError,
    publications,
    activity,
    conflicts,
    userTimezone,
    filterTag,
    filterChannel,
    filterPostType,
    filterSocialAccountId,
    viewMode,
    calendarFilters,
    configuredProviders,
    providersLoading,
    recurringSchedules,
    recurringSchedulesLoading,
    recurringSchedulesError,
    isLinkedInConfigured,
    hasReconnectRequiredChannels,
    reconnectRequiredChannels,
    hasNoChannels,
    isPublicationEditable,
    isPublicationDeletable,
    // Actions
    scheduleMultiChannel,
    fetchChannels,
    fetchProviderCatalog,
    fetchConfiguredProviders,
    refreshWorkspaceData,
    fetchRecurringSchedules,
    createRecurringSchedule,
    updateRecurringSchedule,
    cancelRecurringSchedule,
    connectProviderPersonalProfile,
    connectLinkedInPersonalProfile,
    connectThreadsPersonalProfile,
    completeProviderConnectionFromCallback,
    completeLinkedInConnectionFromCallback,
    subscribeChannelEvents,
    unsubscribeChannelEvents,
    subscribePublicationEvents,
    unsubscribePublicationEvents,
    fetchCalendar,
    quickCreatePost,
    reschedulePublication,
    retryPublication,
    validateBulk,
    scheduleBulk,
    fetchBulkJob,
    fetchBulkTemplates,
    fetchBulkTemplateCsv,
    schedulePost,
    deletePost,
    cancelPost,
    updatePost,
  }
})
