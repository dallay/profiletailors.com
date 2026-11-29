<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AppShell from '@layouts/AppShell.vue'
import { useAuthStore } from '@modules/auth/infrastructure/auth.store'

const route = useRoute()
const auth = useAuthStore()

const isStandaloneRoute = computed(() => route.meta.standalone === true)
const canRenderAuthenticatedShell = computed(
  () => !isStandaloneRoute.value && auth.isAuthenticated,
)
</script>

<template>
  <RouterView v-if="isStandaloneRoute" />
  <AppShell v-else-if="canRenderAuthenticatedShell" />
</template>
