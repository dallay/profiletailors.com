<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Rss, Trash2, Zap } from '@lucide/vue'
import type { Channel } from '@modules/publishing/infrastructure/publishing.store'
import {
  createChannelPlug,
  createRssFeed,
  deleteChannelPlug,
  deleteRssFeed,
  listChannelPlugs,
  listRssFeeds,
  PLUG_TYPES,
  type ChannelPlugType,
  type ChannelPostPlug,
  type RssAutoPostFeed,
} from '@modules/publishing/services/automation-and-plugs-api'

const props = defineProps<{
  channels: Channel[]
}>()

const feeds = ref<RssAutoPostFeed[]>([])
const plugs = ref<ChannelPostPlug[]>([])

const feedAccountId = ref('')
const feedName = ref('')
const feedUrl = ref('')
const feedAutoQueue = ref(false)

const plugAccountId = ref('')
const plugType = ref<ChannelPlugType>('AUTO_COMMENT_LINK')
const plugTemplate = ref('Read the full post: {url}')

function resolveAccount(selected: string): string {
  return selected || props.channels[0]?.accountId || ''
}

async function handleCreateFeed() {
  const socialAccountId = resolveAccount(feedAccountId.value)
  if (!socialAccountId || !feedName.value.trim() || !feedUrl.value.trim()) return
  const created = await createRssFeed({
    socialAccountId,
    name: feedName.value.trim(),
    feedUrl: feedUrl.value.trim(),
    autoQueue: feedAutoQueue.value,
  })
  feeds.value = [created, ...feeds.value]
  feedName.value = ''
  feedUrl.value = ''
}

async function handleDeleteFeed(id: string) {
  await deleteRssFeed(id)
  feeds.value = feeds.value.filter((feed) => feed.id !== id)
}

async function handleCreatePlug() {
  const socialAccountId = resolveAccount(plugAccountId.value)
  if (!socialAccountId || !plugTemplate.value.trim()) return
  const created = await createChannelPlug({
    socialAccountId,
    plugType: plugType.value,
    configJson: JSON.stringify({ template: plugTemplate.value.trim() }),
  })
  plugs.value = [created, ...plugs.value]
}

async function handleDeletePlug(id: string) {
  await deleteChannelPlug(id)
  plugs.value = plugs.value.filter((plug) => plug.id !== id)
}

onMounted(async () => {
  const [loadedFeeds, loadedPlugs] = await Promise.all([
    listRssFeeds().catch(() => []),
    listChannelPlugs().catch(() => []),
  ])
  feeds.value = loadedFeeds
  plugs.value = loadedPlugs
})
</script>

<template>
  <div
    data-testid="workspace-automation-panel"
    class="rounded-xl border border-border-subtle bg-bg-surface p-6 space-y-6 shadow-sm"
  >
    <h2 class="text-xs font-semibold text-text-muted uppercase tracking-wider">
      RSS AutoPost Feeds & Post-Publish Plugs
    </h2>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <section class="space-y-3">
        <div class="flex items-center gap-2 text-sm font-semibold text-text-display">
          <Rss class="w-4 h-4 text-text-secondary" />
          <h3>RSS / Atom AutoPost</h3>
        </div>

        <div class="space-y-2">
          <label for="rss-feed-name" class="sr-only">Feed name</label>
          <input
            id="rss-feed-name"
            v-model="feedName"
            data-testid="rss-feed-name-input"
            type="text"
            placeholder="Feed name (e.g. Changelog)"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <label for="rss-feed-url" class="sr-only">Feed HTTPS URL</label>
          <input
            id="rss-feed-url"
            v-model="feedUrl"
            data-testid="rss-feed-url-input"
            type="url"
            placeholder="https://profiletailors.com/changelog/rss.xml"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <label class="inline-flex items-center gap-2 text-xs text-text-secondary">
            <input v-model="feedAutoQueue" type="checkbox" />
            <span>Queue automatically into next slot</span>
          </label>
          <div>
            <button
              type="button"
              data-testid="rss-feed-create-btn"
              class="px-3 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 cursor-pointer"
              @click="handleCreateFeed"
            >
              Add RSS feed
            </button>
          </div>
        </div>

        <ul class="space-y-1.5">
          <li
            v-for="feed in feeds"
            :key="feed.id"
            class="flex items-center justify-between gap-2 rounded-lg border border-border-subtle px-3 py-2 text-xs"
          >
            <div class="min-w-0">
              <p class="font-medium text-text-display truncate">{{ feed.name }}</p>
              <p class="font-mono text-[11px] text-text-secondary truncate">{{ feed.feedUrl }}</p>
            </div>
            <button
              type="button"
              :aria-label="`Delete RSS feed ${feed.name}`"
              class="text-text-muted hover:text-red-400 cursor-pointer shrink-0"
              @click="handleDeleteFeed(feed.id)"
            >
              <Trash2 class="w-3.5 h-3.5" />
            </button>
          </li>
        </ul>
      </section>

      <section class="space-y-3">
        <div class="flex items-center gap-2 text-sm font-semibold text-text-display">
          <Zap class="w-4 h-4 text-text-secondary" />
          <h3>Post-Publish Plugs</h3>
        </div>

        <div class="space-y-2">
          <label for="plug-type-select" class="sr-only">Plug type</label>
          <select
            id="plug-type-select"
            v-model="plugType"
            data-testid="plug-type-select"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          >
            <option v-for="type in PLUG_TYPES" :key="type" :value="type">
              {{ type }}
            </option>
          </select>
          <label for="plug-template-input" class="sr-only">Plug template</label>
          <input
            id="plug-template-input"
            v-model="plugTemplate"
            data-testid="plug-template-input"
            type="text"
            class="w-full rounded-lg border border-border-subtle bg-bg-primary px-3 py-1.5 text-xs text-text-body"
          />
          <button
            type="button"
            data-testid="plug-create-btn"
            class="px-3 py-1.5 rounded-lg bg-primary-600 text-white text-xs font-medium hover:bg-primary-500 cursor-pointer"
            @click="handleCreatePlug"
          >
            Add plug
          </button>
        </div>

        <ul class="space-y-1.5">
          <li
            v-for="plug in plugs"
            :key="plug.id"
            class="flex items-center justify-between gap-2 rounded-lg border border-border-subtle px-3 py-2 text-xs"
          >
            <span class="font-mono text-[11px] text-text-display">{{ plug.plugType }}</span>
            <button
              type="button"
              :aria-label="`Delete plug ${plug.plugType}`"
              class="text-text-muted hover:text-red-400 cursor-pointer shrink-0"
              @click="handleDeletePlug(plug.id)"
            >
              <Trash2 class="w-3.5 h-3.5" />
            </button>
          </li>
        </ul>
      </section>
    </div>
  </div>
</template>
