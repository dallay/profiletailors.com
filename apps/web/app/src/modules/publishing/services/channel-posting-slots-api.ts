import { z } from 'zod'
import { useAuthStore } from '@modules/auth'

export const DAYS_OF_WEEK = [
  'MONDAY',
  'TUESDAY',
  'WEDNESDAY',
  'THURSDAY',
  'FRIDAY',
  'SATURDAY',
  'SUNDAY',
] as const

export type DayOfWeek = (typeof DAYS_OF_WEEK)[number]

export type ChannelPostingSlot = {
  dayOfWeek: DayOfWeek
  time: string
}

export type ChannelPostingSchedule = {
  socialAccountId: string
  timezone: string
  slots: ChannelPostingSlot[]
  updatedAt: string | null
}

export type UpdateChannelPostingScheduleInput = {
  timezone: string
  slots: ChannelPostingSlot[]
}

export type NextSlotResolution = {
  socialAccountId: string
  timezone: string
  nextSlotAt: string | null
  hasConfiguredSlots: boolean
}

const dayOfWeekSchema = z.enum(DAYS_OF_WEEK)

const channelPostingSlotSchema: z.ZodType<ChannelPostingSlot> = z.object({
  dayOfWeek: dayOfWeekSchema,
  time: z.string(),
})

const channelPostingScheduleSchema: z.ZodType<ChannelPostingSchedule> = z.object({
  socialAccountId: z.string(),
  timezone: z.string(),
  slots: z.array(channelPostingSlotSchema),
  updatedAt: z.string().nullable(),
})

const nextSlotResolutionSchema: z.ZodType<NextSlotResolution> = z.object({
  socialAccountId: z.string(),
  timezone: z.string(),
  nextSlotAt: z.string().nullable(),
  hasConfiguredSlots: z.boolean(),
})

export async function getChannelPostingSchedule(
  channelId: string,
): Promise<ChannelPostingSchedule> {
  const auth = useAuthStore()
  const payload = await auth.apiFetch<unknown>(
    `/api/publishing/channels/${encodeURIComponent(channelId)}/posting-slots`,
    {
      method: 'GET',
      workspaceScoped: true,
    },
  )
  return channelPostingScheduleSchema.parse(payload)
}

export async function updateChannelPostingSchedule(
  channelId: string,
  input: UpdateChannelPostingScheduleInput,
): Promise<ChannelPostingSchedule> {
  const auth = useAuthStore()
  const response = await auth.apiFetchRaw(
    `/api/publishing/channels/${encodeURIComponent(channelId)}/posting-slots`,
    {
      method: 'PUT',
      workspaceScoped: true,
      body: JSON.stringify(input),
    },
  )
  return channelPostingScheduleSchema.parse(await response.json())
}

export async function resolveChannelNextSlot(
  channelId: string,
  after?: string,
): Promise<NextSlotResolution> {
  const auth = useAuthStore()
  const query = after ? `?after=${encodeURIComponent(after)}` : ''
  const payload = await auth.apiFetch<unknown>(
    `/api/publishing/channels/${encodeURIComponent(channelId)}/next-slot${query}`,
    {
      method: 'GET',
      workspaceScoped: true,
    },
  )
  return nextSlotResolutionSchema.parse(payload)
}
