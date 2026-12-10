<script setup lang="ts">
import { Plus, Trash2 } from '@lucide/vue'

export type ComposerFollowUpItem = {
  id: string
  bodyText: string
  delayMinutes: number
}

const DELAY_PRESETS = [
  { label: 'Immediately (0m)', value: 0 },
  { label: '+5 min', value: 5 },
  { label: '+15 min', value: 15 },
  { label: '+30 min', value: 30 },
  { label: '+1 hour', value: 60 },
] as const

const props = withDefaults(
  defineProps<{
    items: ComposerFollowUpItem[]
    maxItems?: number
  }>(),
  {
    maxItems: 10,
  },
)

const emit = defineEmits<{
  'update:items': [items: ComposerFollowUpItem[]]
}>()

function addItem() {
  if (props.items.length >= props.maxItems) return
  emit('update:items', [
    ...props.items,
    {
      id: crypto.randomUUID(),
      bodyText: '',
      delayMinutes: 0,
    },
  ])
}

function updateBody(id: string, bodyText: string) {
  emit(
    'update:items',
    props.items.map((item) => (item.id === id ? { ...item, bodyText } : item)),
  )
}

function updateDelay(id: string, rawDelay: string) {
  const parsed = Number.parseInt(rawDelay, 10)
  const delayMinutes = Number.isNaN(parsed) ? 0 : Math.min(1440, Math.max(0, parsed))
  emit(
    'update:items',
    props.items.map((item) => (item.id === id ? { ...item, delayMinutes } : item)),
  )
}

function removeItem(id: string) {
  emit(
    'update:items',
    props.items.filter((item) => item.id !== id),
  )
}
</script>

<template>
  <div data-testid="composer-thread-followups" class="space-y-2.5">
    <div class="flex items-center justify-between gap-2">
      <span class="font-mono text-[9px] tracking-widest text-text-secondary uppercase">
        Thread & Delayed Follow-Ups ({{ items.length }}/{{ maxItems }})
      </span>
      <button
        type="button"
        data-testid="add-thread-followup-btn"
        :disabled="items.length >= maxItems"
        class="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-bg-primary px-2.5 py-1 text-[11px] font-medium text-text-display hover:border-text-display disabled:opacity-40 transition-colors cursor-pointer"
        @click="addItem"
      >
        <Plus class="size-3" />
        <span>Add follow-up</span>
      </button>
    </div>

    <div v-if="items.length > 0" class="space-y-2">
      <div
        v-for="(item, index) in items"
        :key="item.id"
        :data-testid="`thread-followup-item-${index}`"
        class="rounded-xl border border-border-subtle bg-bg-primary/60 p-3 space-y-2"
      >
        <div class="flex items-center justify-between gap-2">
          <span class="font-mono text-[10px] font-semibold text-text-secondary uppercase">
            Follow-up #{{ index + 1 }}
          </span>
          <div class="flex items-center gap-2">
            <label :for="`followup-delay-${item.id}`" class="text-[11px] text-text-secondary">
              Delay
            </label>
            <select
              :id="`followup-delay-${item.id}`"
              :data-testid="`thread-followup-delay-${index}`"
              :value="item.delayMinutes"
              class="rounded-lg border border-border-subtle bg-bg-surface px-2 py-1 text-[11px] text-text-body"
              @change="updateDelay(item.id, ($event.target as HTMLSelectElement).value)"
            >
              <option
                v-for="preset in DELAY_PRESETS"
                :key="preset.value"
                :value="preset.value"
              >
                {{ preset.label }}
              </option>
            </select>
            <button
              type="button"
              :aria-label="`Remove follow-up ${index + 1}`"
              :data-testid="`thread-followup-remove-${index}`"
              class="text-text-muted hover:text-red-400 transition-colors cursor-pointer"
              @click="removeItem(item.id)"
            >
              <Trash2 class="size-3.5" />
            </button>
          </div>
        </div>

        <label :for="`followup-body-${item.id}`" class="sr-only">
          Follow-up {{ index + 1 }} text
        </label>
        <textarea
          :id="`followup-body-${item.id}`"
          :data-testid="`thread-followup-body-${index}`"
          :value="item.bodyText"
          rows="2"
          placeholder="Write a thread reply or delayed comment..."
          class="w-full rounded-lg border border-border-visible bg-bg-surface px-3 py-2 text-xs text-text-body placeholder:text-text-secondary focus:outline-none focus:border-text-display resize-none"
          @input="updateBody(item.id, ($event.target as HTMLTextAreaElement).value)"
        />
      </div>
    </div>
  </div>
</template>
