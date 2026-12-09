<script setup lang="ts">
import type {
  ChannelSet,
  PublicationTag,
  Signature,
} from '@modules/publishing/services/publishing-organization-api'

const props = defineProps<{
  channelSets: ChannelSet[]
  signatures: Signature[]
  tags: PublicationTag[]
  selectedTagIds: string[]
}>()

const emit = defineEmits<{
  'apply-channel-set': [socialAccountIds: string[]]
  'insert-signature': [bodyText: string]
  'toggle-tag': [tagId: string]
}>()

function isTagSelected(tagId: string): boolean {
  return props.selectedTagIds.includes(tagId)
}
</script>

<template>
  <div
    v-if="channelSets.length > 0 || signatures.length > 0 || tags.length > 0"
    data-testid="composer-organization-bar"
    class="rounded-xl border border-border-subtle bg-bg-primary/40 p-3 space-y-2.5"
  >
    <div v-if="channelSets.length > 0" class="flex flex-wrap items-center gap-1.5">
      <span class="font-mono text-[9px] tracking-widest text-text-secondary uppercase mr-1">
        Sets
      </span>
      <button
        v-for="set in channelSets"
        :key="set.id"
        type="button"
        :data-testid="`apply-channel-set-${set.id}`"
        class="rounded-full border border-border-subtle bg-bg-surface px-2.5 py-0.5 text-[11px] font-medium text-text-display hover:border-text-display transition-colors cursor-pointer"
        @click="emit('apply-channel-set', set.socialAccountIds)"
      >
        {{ set.name }}
      </button>
    </div>

    <div v-if="signatures.length > 0" class="flex flex-wrap items-center gap-1.5">
      <span class="font-mono text-[9px] tracking-widest text-text-secondary uppercase mr-1">
        Signatures
      </span>
      <button
        v-for="sig in signatures"
        :key="sig.id"
        type="button"
        :data-testid="`insert-signature-${sig.id}`"
        class="rounded-full border border-border-subtle bg-bg-surface px-2.5 py-0.5 text-[11px] font-medium text-text-display hover:border-text-display transition-colors cursor-pointer"
        @click="emit('insert-signature', sig.bodyText)"
      >
        {{ sig.name }}{{ sig.isDefault ? ' ★' : '' }}
      </button>
    </div>

    <div v-if="tags.length > 0" class="flex flex-wrap items-center gap-1.5">
      <span class="font-mono text-[9px] tracking-widest text-text-secondary uppercase mr-1">
        Tags
      </span>
      <button
        v-for="tag in tags"
        :key="tag.id"
        type="button"
        :aria-pressed="isTagSelected(tag.id)"
        :data-testid="`toggle-tag-${tag.id}`"
        class="inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-[11px] font-medium transition-colors cursor-pointer"
        :class="
          isTagSelected(tag.id)
            ? 'border-text-display bg-text-display text-bg-primary'
            : 'border-border-subtle bg-bg-surface text-text-display hover:border-text-display'
        "
        @click="emit('toggle-tag', tag.id)"
      >
        <span class="size-2 rounded-full" :style="{ backgroundColor: tag.color }" />
        <span>{{ tag.name }}</span>
      </button>
    </div>
  </div>
</template>
