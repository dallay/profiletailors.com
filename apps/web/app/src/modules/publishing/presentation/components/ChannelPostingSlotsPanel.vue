<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { toast } from 'vue-sonner'
import { Clock, Plus, Trash2 } from '@lucide/vue'
import {
  DAYS_OF_WEEK,
  getChannelPostingSchedule,
  updateChannelPostingSchedule,
  type ChannelPostingSlot,
  type DayOfWeek,
} from '@modules/publishing/services/channel-posting-slots-api'

const DAY_LABELS: Record<DayOfWeek, string> = {
  MONDAY: 'Mon',
  TUESDAY: 'Tue',
  WEDNESDAY: 'Wed',
  THURSDAY: 'Thu',
  FRIDAY: 'Fri',
  SATURDAY: 'Sat',
  SUNDAY: 'Sun',
}

const props = defineProps<{
  channelId: string
  channelName: string
}>()

const emit = defineEmits<{
  saved: []
}>()

const detectedTimezone = Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC'

const timezone = ref(detectedTimezone)
const slots = ref<ChannelPostingSlot[]>([])
const newDay = ref<DayOfWeek>('MONDAY')
const newTime = ref('09:00')
const isLoading = ref(false)
const isSaving = ref(false)
const errorMessage = ref<string | null>(null)

const groupedSlots = computed(() =>
  DAYS_OF_WEEK.map((day) => ({
    day,
    label: DAY_LABELS[day],
    times: slots.value
      .filter((slot) => slot.dayOfWeek === day)
      .map((slot) => slot.time)
      .sort((left, right) => left.localeCompare(right)),
  })),
)

function addSlot() {
  const trimmedTime = newTime.value.trim()
  if (!trimmedTime) return
  const exists = slots.value.some(
    (slot) => slot.dayOfWeek === newDay.value && slot.time === trimmedTime,
  )
  if (exists) return
  slots.value = [...slots.value, { dayOfWeek: newDay.value, time: trimmedTime }]
}

function removeSlot(dayOfWeek: DayOfWeek, time: string) {
  slots.value = slots.value.filter(
    (slot) => !(slot.dayOfWeek === dayOfWeek && slot.time === time),
  )
}

async function loadSchedule() {
  isLoading.value = true
  errorMessage.value = null
  try {
    const schedule = await getChannelPostingSchedule(props.channelId)
    timezone.value = schedule.slots.length > 0 ? schedule.timezone : detectedTimezone
    slots.value = schedule.slots
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : 'Failed to load posting schedule.'
  } finally {
    isLoading.value = false
  }
}

async function saveSchedule() {
  isSaving.value = true
  errorMessage.value = null
  try {
    const saved = await updateChannelPostingSchedule(props.channelId, {
      timezone: timezone.value.trim() || 'UTC',
      slots: slots.value,
    })
    timezone.value = saved.timezone
    slots.value = saved.slots
    toast.success(`Saved posting schedule for ${props.channelName}.`)
    emit('saved')
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : 'Failed to save posting schedule.'
  } finally {
    isSaving.value = false
  }
}

onMounted(() => {
  loadSchedule().catch(() => undefined)
})
</script>

<template>
  <div
    data-testid="channel-posting-slots-panel"
    class="mt-4 rounded-xl border border-border-subtle bg-bg-primary/40 p-4 space-y-4"
  >
    <div class="flex flex-wrap items-center justify-between gap-3">
      <div class="flex items-center gap-2">
        <Clock class="w-4 h-4 text-text-secondary" />
        <h3 class="text-xs font-semibold text-text-display uppercase tracking-wider">
          Posting Queue Schedule
        </h3>
      </div>

      <div class="flex items-center gap-2">
        <label :for="`tz-${channelId}`" class="text-xs text-text-secondary">Timezone</label>
        <input
          :id="`tz-${channelId}`"
          v-model="timezone"
          data-testid="posting-slots-timezone"
          type="text"
          class="rounded-lg border border-border-subtle bg-bg-surface px-2.5 py-1 text-xs text-text-body focus:outline-none focus:border-text-display"
        />
      </div>
    </div>

    <div v-if="isLoading" class="text-xs text-text-muted py-2">
      Loading schedule...
    </div>

    <template v-else>
      <div class="flex flex-wrap items-center gap-2">
        <label :for="`day-${channelId}`" class="sr-only">Day of week</label>
        <select
          :id="`day-${channelId}`"
          v-model="newDay"
          data-testid="posting-slot-day-select"
          class="rounded-lg border border-border-subtle bg-bg-surface px-2.5 py-1.5 text-xs text-text-body"
        >
          <option v-for="day in DAYS_OF_WEEK" :key="day" :value="day">
            {{ DAY_LABELS[day] }}
          </option>
        </select>

        <label :for="`time-${channelId}`" class="sr-only">Posting time</label>
        <input
          :id="`time-${channelId}`"
          v-model="newTime"
          data-testid="posting-slot-time-input"
          type="time"
          class="rounded-lg border border-border-subtle bg-bg-surface px-2.5 py-1.5 text-xs text-text-body"
        />

        <button
          type="button"
          data-testid="posting-slot-add-btn"
          class="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-bg-surface px-3 py-1.5 text-xs font-medium text-text-display hover:border-text-display transition-colors cursor-pointer"
          @click="addSlot"
        >
          <Plus class="w-3.5 h-3.5" />
          <span>Add slot</span>
        </button>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-7 gap-2">
        <div
          v-for="group in groupedSlots"
          :key="group.day"
          class="rounded-lg border border-border-subtle/70 bg-bg-surface p-2 space-y-1.5"
        >
          <p class="text-[11px] font-semibold text-text-secondary uppercase">
            {{ group.label }}
          </p>
          <p v-if="!group.times.length" class="text-[11px] text-text-muted">
            No slots
          </p>
          <div v-else class="space-y-1">
            <div
              v-for="time in group.times"
              :key="`${group.day}-${time}`"
              class="flex items-center justify-between gap-1 rounded bg-bg-subtle px-2 py-1 text-xs font-mono text-text-display"
            >
              <span>{{ time }}</span>
              <button
                type="button"
                :aria-label="`Remove ${group.label} ${time} slot`"
                class="text-text-muted hover:text-red-400 transition-colors cursor-pointer"
                @click="removeSlot(group.day, time)"
              >
                <Trash2 class="w-3 h-3" />
              </button>
            </div>
          </div>
        </div>
      </div>

      <p v-if="errorMessage" role="alert" class="text-xs text-red-400">
        {{ errorMessage }}
      </p>

      <div class="flex justify-end">
        <button
          type="button"
          data-testid="posting-slot-save-btn"
          :disabled="isSaving"
          class="px-4 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 disabled:opacity-50 transition-colors cursor-pointer"
          @click="saveSchedule"
        >
          {{ isSaving ? 'Saving...' : 'Save schedule' }}
        </button>
      </div>
    </template>
  </div>
</template>
