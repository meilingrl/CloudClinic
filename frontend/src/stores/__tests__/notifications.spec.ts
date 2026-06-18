import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { TestWebSocket } from '@/test/setup'

const notificationApi = {
  pull: vi.fn(),
  markRead: vi.fn(),
}

vi.mock('@/api/modules', () => ({
  notificationApi,
}))

vi.mock('@/api/client', () => ({
  gatewayWebSocketUrl: (path: string) => `ws://gateway.test${path}`,
}))

async function loadStore() {
  const module = await import('../notifications')
  return module.useNotificationStore()
}

describe('notification websocket and cursor catch-up contract', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    setActivePinia(createPinia())
    notificationApi.pull.mockReset()
    notificationApi.markRead.mockReset()
  })

  it('connects to the gateway websocket URL and pulls missed messages on open', async () => {
    localStorage.setItem('clinic.accessToken', 'token 1')
    notificationApi.pull.mockResolvedValueOnce({
      nextCursor: '42',
      hasMore: false,
      notifications: [{ id: '42', title: 't', content: 'c', topic: 'user:7', read: false, cursor: '42', createdAt: 'now' }],
    })

    const store = await loadStore()
    store.connect()
    TestWebSocket.instances[0].open()
    await Promise.resolve()

    expect(TestWebSocket.instances[0].url).toBe('ws://gateway.test/ws/notifications?access_token=token%201')
    expect(notificationApi.pull).toHaveBeenCalledWith(undefined)
    expect(store.cursor).toBe('42')
  })

  it('pulls by cursor and reconnects after websocket close', async () => {
    localStorage.setItem('clinic.accessToken', 'token-1')
    notificationApi.pull.mockResolvedValue({
      nextCursor: '99',
      hasMore: false,
      notifications: [],
    })

    const store = await loadStore()
    store.cursor = '42'
    store.connect()
    TestWebSocket.instances[0].close()
    await vi.advanceTimersByTimeAsync(3000)

    expect(notificationApi.pull).toHaveBeenCalledWith('42')
    expect(TestWebSocket.instances.length).toBe(2)
    expect(store.reconnecting).toBe(true)
  })
})
