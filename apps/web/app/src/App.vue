<script setup lang="ts">
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppShell from '@layouts/AppShell.vue'
import { useAuthStore } from '@modules/auth/infrastructure/auth.store'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const isStandaloneRoute = computed(() => route.meta.standalone === true)
const canRenderAuthenticatedShell = computed(
  () => !isStandaloneRoute.value && auth.isAuthenticated,
)
watch(
  () => auth.isAuthenticated,
  (isAuthenticated) => {
    if (!isAuthenticated && !isStandaloneRoute.value) {
      return router.replace({ path: '/login', query: { redirect: route.fullPath } })
    }
  },
)
</script>

<template>
  <RouterView v-if="isStandaloneRoute" />
  <AppShell v-else-if="canRenderAuthenticatedShell" />
</template>
