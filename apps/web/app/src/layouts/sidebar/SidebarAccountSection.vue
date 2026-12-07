<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ChevronsUpDown, Globe, LogOut, Moon, Settings, Sun } from '@lucide/vue'
import { VersionBadge } from '@profiletailors/vue-ui'
import { useSettingsStore } from '@modules/settings/infrastructure/settings.store'
import { Avatar, AvatarFallback } from '@/components/ui/avatar'
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuRadioGroup,
  DropdownMenuRadioItem,
  DropdownMenuSeparator,
  DropdownMenuSub,
  DropdownMenuSubContent,
  DropdownMenuSubTrigger,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'

interface ChangelogSummary {
  readonly id: string
  readonly title: string
}

const props = withDefaults(
  defineProps<{
    user: {
      displayName: string
      email: string | null
      initials: string
      isRefreshing: boolean
    }
    changelogEntries?: readonly ChangelogSummary[]
    unreadChangelogCount?: number
  }>(),
  {
    changelogEntries: () => [],
    unreadChangelogCount: 0,
  },
)

const emit = defineEmits<{
  openSettings: []
  openChangelog: [index?: number]
  logout: []
}>()

const { t } = useI18n()
const settings = useSettingsStore()
const route = useRoute()

const open = ref(false)

const recentChangelogEntries = computed(() => props.changelogEntries.slice(0, 2))

const themeModel = computed({
  get: () => settings.currentTheme,
  set: (value: string) => {
    if (value === 'dark' || value === 'light') {
      settings.setTheme(value)
    }
  },
})

const localeModel = computed({
  get: () => settings.currentLocale,
  set: (value: string) => {
    if (value === 'en' || value === 'es') {
      settings.setLocale(value)
    }
  },
})

watch(
  () => route.fullPath,
  () => {
    open.value = false
  },
)

function onOpenSettings() {
  emit('openSettings')
  open.value = false
}

function onOpenChangelog(index?: number) {
  emit('openChangelog', index)
  open.value = false
}

function onLogout() {
  emit('logout')
  open.value = false
}
</script>

<template>
  <DropdownMenu v-model:open="open">
    <DropdownMenuTrigger as-child>
      <button
        type="button"
        data-testid="sidebar-account-trigger"
        class="flex h-12 w-full min-w-0 items-center gap-2.5 rounded-lg px-2 py-1.5 text-left transition-colors hover:bg-sidebar-accent hover:text-sidebar-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sidebar-ring group-data-[collapsible=icon]:size-8! group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:p-0!"
      >
        <div class="relative shrink-0">
          <Avatar class="size-8 rounded-lg">
            <AvatarFallback class="rounded-lg bg-muted text-xs font-medium text-foreground">
              {{ user.initials }}
            </AvatarFallback>
          </Avatar>
          <span
            v-if="unreadChangelogCount > 0"
            data-testid="changelog-unread-dot"
            class="absolute -top-0.5 -right-0.5 size-2 rounded-full bg-primary ring-2 ring-sidebar"
            aria-hidden="true"
          />
        </div>

        <span class="sr-only">{{ user.displayName }}</span>

        <div class="min-w-0 flex-1 group-data-[collapsible=icon]:hidden">
          <p class="truncate text-sm font-medium leading-tight text-sidebar-foreground">
            {{ user.isRefreshing ? 'Refreshing session...' : user.displayName }}
          </p>
          <p class="truncate text-xs text-muted-foreground">
            {{ user.email || 'Session active' }}
          </p>
        </div>

        <ChevronsUpDown
          class="size-4 shrink-0 text-muted-foreground group-data-[collapsible=icon]:hidden"
          aria-hidden="true"
        />
      </button>
    </DropdownMenuTrigger>

    <DropdownMenuContent
      id="sidebar-account-menu"
      side="top"
      align="start"
      :side-offset="8"
      class="w-60"
    >
      <DropdownMenuLabel class="font-normal">
        <div class="flex flex-col gap-0.5">
          <p class="truncate text-sm font-medium text-popover-foreground">
            {{ user.isRefreshing ? 'Refreshing session...' : user.displayName }}
          </p>
          <p class="truncate text-xs text-muted-foreground">
            {{ user.email || 'Session active' }}
          </p>
        </div>
      </DropdownMenuLabel>

      <DropdownMenuSeparator />

      <DropdownMenuGroup>
        <DropdownMenuItem @select="onOpenSettings">
          <Settings />
          <span>Account settings</span>
        </DropdownMenuItem>

        <DropdownMenuSub>
          <DropdownMenuSubTrigger>
            <Moon v-if="settings.currentTheme === 'dark'" />
            <Sun v-else />
            <span>{{ t('settings.themeLabel') }}</span>
          </DropdownMenuSubTrigger>
          <DropdownMenuSubContent>
            <DropdownMenuRadioGroup v-model="themeModel">
              <DropdownMenuRadioItem value="dark">
                {{ t('settings.themeDark') }}
              </DropdownMenuRadioItem>
              <DropdownMenuRadioItem value="light">
                {{ t('settings.themeLight') }}
              </DropdownMenuRadioItem>
            </DropdownMenuRadioGroup>
          </DropdownMenuSubContent>
        </DropdownMenuSub>

        <DropdownMenuSub>
          <DropdownMenuSubTrigger>
            <Globe />
            <span>{{ t('settings.languageLabel') }}</span>
          </DropdownMenuSubTrigger>
          <DropdownMenuSubContent>
            <DropdownMenuRadioGroup v-model="localeModel">
              <DropdownMenuRadioItem value="en">
                English
              </DropdownMenuRadioItem>
              <DropdownMenuRadioItem value="es">
                Español
              </DropdownMenuRadioItem>
            </DropdownMenuRadioGroup>
          </DropdownMenuSubContent>
        </DropdownMenuSub>
      </DropdownMenuGroup>

      <DropdownMenuSeparator />

      <DropdownMenuGroup>
        <DropdownMenuLabel class="text-xs font-normal text-muted-foreground">
          {{ t('changelog.whatsNew') }}
        </DropdownMenuLabel>

        <div class="relative flex flex-col">
          <span
            v-if="recentChangelogEntries.length > 0"
            class="pointer-events-none absolute top-3.5 bottom-3.5 left-[13px] w-px border-l border-dashed border-border"
            aria-hidden="true"
          />

          <DropdownMenuItem
            v-for="(entry, index) in recentChangelogEntries"
            :key="entry.id"
            class="gap-2.5"
            @select="onOpenChangelog(index)"
          >
            <span
              class="relative z-10 size-1.5 shrink-0 rounded-full"
              :class="index < unreadChangelogCount ? 'bg-foreground' : 'bg-muted-foreground/60'"
              aria-hidden="true"
            />
            <span class="truncate">{{ entry.title }}</span>
          </DropdownMenuItem>

          <DropdownMenuItem
            data-testid="changelog-trigger"
            class="gap-2.5"
            @select="onOpenChangelog(0)"
          >
            <span
              class="relative z-10 size-1.5 shrink-0 rounded-full bg-muted-foreground/60"
              aria-hidden="true"
            />
            <span>{{ t('changelog.fullChangelog') }}</span>
          </DropdownMenuItem>
        </div>
      </DropdownMenuGroup>

      <DropdownMenuSeparator />

      <DropdownMenuGroup>
        <DropdownMenuItem variant="destructive" @select="onLogout">
          <LogOut />
          <span>Log Out</span>
        </DropdownMenuItem>
      </DropdownMenuGroup>

      <DropdownMenuSeparator />

      <div class="px-2 py-1">
        <VersionBadge />
      </div>
    </DropdownMenuContent>
  </DropdownMenu>
</template>
