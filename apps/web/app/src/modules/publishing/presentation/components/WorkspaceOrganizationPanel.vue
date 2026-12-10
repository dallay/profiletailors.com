<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { toast } from 'vue-sonner'
import { Trash2 } from '@lucide/vue'
import type { Channel } from '@modules/publishing/infrastructure/publishing.store'
import {
  createChannelSet,
  createPublicationTag,
  createSignature,
  deleteChannelSet,
  deletePublicationTag,
  deleteSignature,
  listChannelSets,
  listPublicationTags,
  listSignatures,
  type ChannelSet,
  type PublicationTag,
  type Signature,
} from '@modules/publishing/services/publishing-organization-api'

defineProps<{
  channels: Channel[]
}>()

const channelSets = ref<ChannelSet[]>([])
const signatures = ref<Signature[]>([])
const tags = ref<PublicationTag[]>([])

const newSetName = ref('')
const selectedSetAccountIds = ref<string[]>([])

const newSigName = ref('')
const newSigBody = ref('')
const newSigDefault = ref(false)

const newTagName = ref('')
const newTagColor = ref('#6366f1')

async function loadAll() {
  const [loadedSets, loadedSigs, loadedTags] = await Promise.all([
    listChannelSets().catch(() => []),
    listSignatures().catch(() => []),
    listPublicationTags().catch(() => []),
  ])
  channelSets.value = loadedSets
  signatures.value = loadedSigs
  tags.value = loadedTags
}

function toggleAccount(accountId: string) {
  if (selectedSetAccountIds.value.includes(accountId)) {
    selectedSetAccountIds.value = selectedSetAccountIds.value.filter((id) => id !== accountId)
    return
  }
  selectedSetAccountIds.value = [...selectedSetAccountIds.value, accountId]
}

async function handleCreateChannelSet() {
  if (!newSetName.value.trim() || selectedSetAccountIds.value.length === 0) return
  const created = await createChannelSet({
    name: newSetName.value.trim(),
    socialAccountIds: selectedSetAccountIds.value,
  })
  channelSets.value = [...channelSets.value, created]
  newSetName.value = ''
  selectedSetAccountIds.value = []
  toast.success(`Created channel set "${created.name}".`)
}

async function handleDeleteChannelSet(id: string) {
  await deleteChannelSet(id)
  channelSets.value = channelSets.value.filter((set) => set.id !== id)
}

async function handleCreateSignature() {
  if (!newSigName.value.trim() || !newSigBody.value.trim()) return
  const created = await createSignature({
    name: newSigName.value.trim(),
    bodyText: newSigBody.value.trim(),
    isDefault: newSigDefault.value,
  })
  signatures.value = [
    ...signatures.value.map((sig) => (created.isDefault ? { ...sig, isDefault: false } : sig)),
    created,
  ]
  newSigName.value = ''
  newSigBody.value = ''
  newSigDefault.value = false
  toast.success(`Created signature "${created.name}".`)
}

async function handleDeleteSignature(id: string) {
  await deleteSignature(id)
  signatures.value = signatures.value.filter((sig) => sig.id !== id)
}

async function handleCreateTag() {
  if (!newTagName.value.trim()) return
  const created = await createPublicationTag({
    name: newTagName.value.trim(),
    color: newTagColor.value,
  })
  tags.value = [...tags.value, created]
  newTagName.value = ''
  toast.success(`Created tag "${created.name}".`)
}

async function handleDeleteTag(id: string) {
  await deletePublicationTag(id)
  tags.value = tags.value.filter((tag) => tag.id !== id)
}

onMounted(() => {
  loadAll().catch(() => undefined)
})
</script>

<template>
  <div
    data-testid="workspace-organization-panel"
    class="rounded-xl border border-border-subtle bg-bg-surface p-6 space-y-6 shadow-sm"
  >
    <h2 class="text-xs font-semibold text-text-muted uppercase tracking-wider">
      Channel Sets, Signatures & Tags
    </h2>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <section class="space-y-3">
        <h3 class="text-sm font-semibold text-text-display">Channel Sets</h3>
        <div class="space-y-2">
          <label for="org-set-name" class="sr-only">Channel set name</label>
          <input
            id="org-set-name"
            v-model="newSetName"
            data-testid="org-set-name-input"
            type="text"
            placeholder="Set name (e.g. Launch)"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <div class="flex flex-wrap gap-1.5">
            <button
              v-for="channel in channels"
              :key="channel.id"
              type="button"
              :aria-pressed="selectedSetAccountIds.includes(channel.accountId)"
              class="rounded-full border px-2 py-0.5 text-[11px] cursor-pointer"
              :class="
                selectedSetAccountIds.includes(channel.accountId)
                  ? 'border-text-display bg-text-display text-bg-primary'
                  : 'border-border-subtle text-text-secondary'
              "
              @click="toggleAccount(channel.accountId)"
            >
              {{ channel.name }}
            </button>
          </div>
          <button
            type="button"
            data-testid="org-set-create-btn"
            class="px-3 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 cursor-pointer"
            @click="handleCreateChannelSet"
          >
            Create set
          </button>
        </div>
        <ul class="space-y-1.5">
          <li
            v-for="set in channelSets"
            :key="set.id"
            class="flex items-center justify-between rounded-lg border border-border-subtle px-2.5 py-1.5 text-xs"
          >
            <span>{{ set.name }} ({{ set.socialAccountIds.length }})</span>
            <button
              type="button"
              :aria-label="`Delete channel set ${set.name}`"
              class="text-text-muted hover:text-red-400 cursor-pointer"
              @click="handleDeleteChannelSet(set.id)"
            >
              <Trash2 class="w-3.5 h-3.5" />
            </button>
          </li>
        </ul>
      </section>

      <section class="space-y-3">
        <h3 class="text-sm font-semibold text-text-display">Signatures</h3>
        <div class="space-y-2">
          <label for="org-sig-name" class="sr-only">Signature name</label>
          <input
            id="org-sig-name"
            v-model="newSigName"
            data-testid="org-sig-name-input"
            type="text"
            placeholder="Signature name"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <label for="org-sig-body" class="sr-only">Signature body</label>
          <textarea
            id="org-sig-body"
            v-model="newSigBody"
            data-testid="org-sig-body-input"
            rows="2"
            placeholder="Signature text..."
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body resize-none"
          />
          <label class="inline-flex items-center gap-2 text-xs text-text-secondary">
            <input v-model="newSigDefault" type="checkbox" />
            <span>Default signature</span>
          </label>
          <div>
            <button
              type="button"
              data-testid="org-sig-create-btn"
              class="px-3 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 cursor-pointer"
              @click="handleCreateSignature"
            >
              Create signature
            </button>
          </div>
        </div>
        <ul class="space-y-1.5">
          <li
            v-for="sig in signatures"
            :key="sig.id"
            class="flex items-center justify-between rounded-lg border border-border-subtle px-2.5 py-1.5 text-xs"
          >
            <span>{{ sig.name }}{{ sig.isDefault ? ' ★' : '' }}</span>
            <button
              type="button"
              :aria-label="`Delete signature ${sig.name}`"
              class="text-text-muted hover:text-red-400 cursor-pointer"
              @click="handleDeleteSignature(sig.id)"
            >
              <Trash2 class="w-3.5 h-3.5" />
            </button>
          </li>
        </ul>
      </section>

      <section class="space-y-3">
        <h3 class="text-sm font-semibold text-text-display">Publication Tags</h3>
        <div class="space-y-2">
          <div class="flex items-center gap-2">
            <label for="org-tag-name" class="sr-only">Tag name</label>
            <input
              id="org-tag-name"
              v-model="newTagName"
              data-testid="org-tag-name-input"
              type="text"
              placeholder="Tag name"
              class="flex-1 rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
            />
            <label for="org-tag-color" class="sr-only">Tag color</label>
            <input
              id="org-tag-color"
              v-model="newTagColor"
              data-testid="org-tag-color-input"
              type="color"
              class="h-8 w-10 rounded border border-border-subtle bg-bg-primary cursor-pointer"
            />
          </div>
          <button
            type="button"
            data-testid="org-tag-create-btn"
            class="px-3 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 cursor-pointer"
            @click="handleCreateTag"
          >
            Create tag
          </button>
        </div>
        <ul class="space-y-1.5">
          <li
            v-for="tag in tags"
            :key="tag.id"
            class="flex items-center justify-between rounded-lg border border-border-subtle px-2.5 py-1.5 text-xs"
          >
            <span class="inline-flex items-center gap-2">
              <span class="size-2.5 rounded-full" :style="{ backgroundColor: tag.color }" />
              <span>{{ tag.name }}</span>
            </span>
            <button
              type="button"
              :aria-label="`Delete tag ${tag.name}`"
              class="text-text-muted hover:text-red-400 cursor-pointer"
              @click="handleDeleteTag(tag.id)"
            >
              <Trash2 class="w-3.5 h-3.5" />
            </button>
          </li>
        </ul>
      </section>
    </div>
  </div>
</template>
