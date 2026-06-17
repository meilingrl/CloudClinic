import { defineStore } from 'pinia'
import { workspaceApi } from '@/api/modules'
import type { RoleCode, WorkItem } from '@/api/types'

interface WorkspaceState {
  items: WorkItem[]
  loading: boolean
  selected?: WorkItem
  lastAction?: string
}

export const useWorkspaceStore = defineStore('workspace', {
  state: (): WorkspaceState => ({ items: [], loading: false }),
  actions: {
    async load(role: RoleCode) {
      this.loading = true
      try {
        this.items = await workspaceApi.list(role)
        this.selected = this.items[0]
      } finally {
        this.loading = false
      }
    },
    async run(role: RoleCode, item: WorkItem, action: string) {
      await workspaceApi.runAction(role, item.id, action)
      this.lastAction = `${item.id}:${action}`
      item.status = action.toUpperCase()
      item.updatedAt = new Date().toLocaleString('zh-CN', { hour12: false })
    },
  },
})
