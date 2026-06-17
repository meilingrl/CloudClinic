import { defineStore } from 'pinia'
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
      const list = await notificationApi.pull(this.cursor)
      const merged = new Map(this.items.map((item) => [item.id, item]))
      list.forEach((item) => merged.set(item.id, item))
      this.items = Array.from(merged.values()).sort((a, b) => b.cursor.localeCompare(a.cursor))
      this.cursor = this.items[0]?.cursor ?? this.cursor
    },
    connect() {
      const token = localStorage.getItem('clinic.accessToken')
      if (!token || this.socket?.readyState === WebSocket.OPEN) return
      const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
      const url = `${protocol}://${window.location.host}/ws/notifications?access_token=${encodeURIComponent(token)}`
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
      await notificationApi.markRead(ids)
      this.items = this.items.map((item) => (ids.includes(item.id) ? { ...item, read: true } : item))
    },
    close() {
      this.socket?.close()
      this.socket = undefined
    },
  },
})
