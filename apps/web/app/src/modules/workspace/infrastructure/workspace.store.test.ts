import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import type { WorkspaceSummary } from '@modules/auth/infrastructure/auth-api'
import { useWorkspaceStore } from './workspace.store'

const mockFetchWorkspaces = vi.hoisted(() => vi.fn())
const mockCreateWorkspace = vi.hoisted(() => vi.fn())

vi.mock('@modules/auth/infrastructure/auth-api', () => ({
  fetchWorkspaces: mockFetchWorkspaces,
  createWorkspace: mockCreateWorkspace,
}))

describe('useWorkspaceStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    vi.clearAllMocks()
  })

  it('creates a workspace, appends it to the list, and selects it as active', async () => {
    const created: WorkspaceSummary = {
      workspaceId: 'ws-new-1',
      name: 'Growth Team',
      role: 'OWNER',
      icon: null,
    }
    mockCreateWorkspace.mockResolvedValue(created)

    const store = useWorkspaceStore()
    const result = await store.createWorkspace('Growth Team', 'token-1')

    expect(mockCreateWorkspace).toHaveBeenCalledWith('Growth Team', 'token-1')
    expect(result).toEqual(created)
    expect(store.workspaces).toEqual([created])
    expect(store.activeWorkspaceId).toBe('ws-new-1')
    expect(store.workspaceName).toBe('Growth Team')
  })

  it('does not let an older in-flight loadWorkspaces overwrite a newly created workspace', async () => {
    let resolveLoad: ((list: WorkspaceSummary[]) => void) | undefined
    mockFetchWorkspaces.mockImplementation(
      () =>
        new Promise<WorkspaceSummary[]>((resolve) => {
          resolveLoad = resolve
        }),
    )
    const created: WorkspaceSummary = {
      workspaceId: 'ws-new-2',
      name: 'Fresh Workspace',
      role: 'OWNER',
      icon: null,
    }
    mockCreateWorkspace.mockResolvedValue(created)

    const store = useWorkspaceStore()
    const loadPromise = store.loadWorkspaces('token-1')
    await store.createWorkspace('Fresh Workspace', 'token-1')

    resolveLoad?.([])
    await loadPromise

    expect(store.workspaces).toEqual([created])
    expect(store.activeWorkspaceId).toBe('ws-new-2')
    expect(store.isLoadingWorkspaces).toBe(false)
  })
})
