import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import {
  type WorkspaceSummary,
  createWorkspace as apiCreateWorkspace,
  fetchWorkspaces,
} from '@modules/auth'

const STORAGE_KEY = 'pt_active_workspace_id'
const NAME_STORAGE_KEY = 'pt_active_workspace_name'

function readStoredWorkspaceId(): string | null {
  if (typeof localStorage === 'undefined') return null
  return localStorage.getItem(STORAGE_KEY)
}

function readStoredWorkspaceName(): string | null {
  if (typeof localStorage === 'undefined') return null
  return localStorage.getItem(NAME_STORAGE_KEY)
}

export const useWorkspaceStore = defineStore('workspace', () => {
  const selectedWorkspaceId = ref<string | null>(readStoredWorkspaceId())
  const workspaceName = ref<string | null>(readStoredWorkspaceName())
  const workspaces = ref<WorkspaceSummary[]>([])
  const isLoadingWorkspaces = ref(false)
  let loadGeneration = 0
  let createdDuringLoad: WorkspaceSummary[] = []

  const activeWorkspaceId = computed(() => selectedWorkspaceId.value)

  const activeWorkspace = computed(
    () => workspaces.value.find((ws) => ws.workspaceId === selectedWorkspaceId.value) ?? null,
  )

  function setActiveWorkspaceId(workspaceId: string | null) {
    selectedWorkspaceId.value = workspaceId
    if (typeof localStorage === 'undefined') return

    if (workspaceId) {
      localStorage.setItem(STORAGE_KEY, workspaceId)
    } else {
      localStorage.removeItem(STORAGE_KEY)
    }

    // Sync the workspace name from the list
    const match = workspaces.value.find((ws) => ws.workspaceId === workspaceId)
    setWorkspaceName(match?.name ?? null)
  }

  function setWorkspaceName(name: string | null) {
    workspaceName.value = name
    if (typeof localStorage === 'undefined') return

    if (name) {
      localStorage.setItem(NAME_STORAGE_KEY, name)
    } else {
      localStorage.removeItem(NAME_STORAGE_KEY)
    }
  }

  function updateWorkspaceIcon(workspaceId: string, icon: string | null) {
    const match = workspaces.value.find((ws) => ws.workspaceId === workspaceId)
    if (match) {
      match.icon = icon
    }
  }

  /**
   * Fetch all workspaces for the authenticated user.
   * Auto-selects the first workspace if none is currently selected.
   */
  async function loadWorkspaces(token?: string | null) {
    const generation = ++loadGeneration
    createdDuringLoad = []
    isLoadingWorkspaces.value = true
    try {
      const list = await fetchWorkspaces(token)
      if (generation !== loadGeneration) return
      const fetchedIds = new Set(list.map((ws) => ws.workspaceId))
      const reconciled = [
        ...list,
        ...createdDuringLoad.filter((ws) => !fetchedIds.has(ws.workspaceId)),
      ]
      createdDuringLoad = []
      workspaces.value = reconciled

      // Auto-select if nothing selected yet, or if the selected one is no longer in the list
      if (
        !selectedWorkspaceId.value ||
        !reconciled.some((ws) => ws.workspaceId === selectedWorkspaceId.value)
      ) {
        const [first] = reconciled
        if (first) {
          setActiveWorkspaceId(first.workspaceId)
        } else {
          // No workspaces available — clear stale selection
          setActiveWorkspaceId(null)
          setWorkspaceName(null)
        }
      } else {
        // Sync name from list for the current selection
        const match = reconciled.find((ws) => ws.workspaceId === selectedWorkspaceId.value)
        setWorkspaceName(match?.name ?? null)
      }
    } catch (error) {
      console.error('Failed to load workspaces:', error)
    } finally {
      if (generation === loadGeneration) {
        isLoadingWorkspaces.value = false
      }
    }
  }

  async function createWorkspace(name: string, token?: string | null): Promise<WorkspaceSummary> {
    const created = await apiCreateWorkspace(name, token)
    if (isLoadingWorkspaces.value) {
      createdDuringLoad = [
        ...createdDuringLoad.filter((ws) => ws.workspaceId !== created.workspaceId),
        created,
      ]
    }
    workspaces.value = [
      ...workspaces.value.filter((ws) => ws.workspaceId !== created.workspaceId),
      created,
    ]
    setActiveWorkspaceId(created.workspaceId)
    return created
  }

  function $reset() {
    selectedWorkspaceId.value = null
    workspaceName.value = null
    workspaces.value = []
    createdDuringLoad = []
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem(STORAGE_KEY)
      localStorage.removeItem(NAME_STORAGE_KEY)
    }
  }

  return {
    activeWorkspace,
    activeWorkspaceId,
    createWorkspace,
    isLoadingWorkspaces,
    loadWorkspaces,
    setActiveWorkspaceId,
    setWorkspaceName,
    updateWorkspaceIcon,
    workspaces,
    workspaceName,
    $reset,
  }
})
