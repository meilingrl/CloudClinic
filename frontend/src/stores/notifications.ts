import { defineStore } from 'pinia'
import { gatewayWebSocketUrl } from '@/api/client'
import { notificationApi } from '@/api/modules'
import type { NotificationItem } from '@/api/types'

interface NotificationState {
  items: NotificationItem[]
  connected: boolean
  reconnecting: boolean
  cursor?: string
  socket?: WebSocket
}

export const useNotificationStore = defineStore('notifications', {
  state: (): NotificationState => ({ items: [], connected: false, reconnecting: false }),
  getters: {
    unreadCount: (state) => state.items.filter((item) => !item.read).length,
  },
  actions: {
    async pull() {
      const response = await notificationApi.pull(this.cursor)
      const merged = new Map(this.items.map((item) => [item.id, item]))
      response.notifications.forEach((item) => merged.set(item.id, item))
      this.items = Array.from(merged.values()).sort((a, b) => b.cursor.localeCompare(a.cursor))
      this.cursor = response.nextCursor ? String(response.nextCursor) : (this.items[0]?.cursor ?? this.cursor)
    },
    connect() {
      const token = localStorage.getItem('clinic.accessToken')
      if (!token || this.socket?.readyState === WebSocket.OPEN) return
      const url = gatewayWebSocketUrl(`/ws/notifications?access_token=${encodeURIComponent(token)}`)
      this.socket = new WebSocket(url)
      this.socket.onopen = () => {
        this.connected = true
        this.reconnecting = false
        void this.pull()
      }
      this.socket.onmessage = (event) => {
        const item = JSON.parse(event.data) as NotificationItem
        this.items.unshift(item)
        this.cursor = item.cursor
      }
      this.socket.onclose = () => {
        this.connected = false
        this.reconnecting = true
        window.setTimeout(() => {
          void this.pull()
          this.connect()
        }, 3000)
      }
    },
    async markRead(ids: string[]) {
      const updated = await notificationApi.markRead(ids)
      const byId = new Map(updated.map((item) => [item.id, item]))
      this.items = this.items.map((item) => byId.get(item.id) ?? item)
    },
    close() {
      this.socket?.close()
      this.socket = undefined
    },
  },
})
