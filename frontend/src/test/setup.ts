import { afterEach, vi } from 'vitest'

Object.defineProperty(globalThis, 'crypto', {
  value: {
    randomUUID: vi.fn(() => '00000000-0000-4000-8000-000000000001'),
  },
  configurable: true,
})

class TestWebSocket {
  static OPEN = 1
  static instances: TestWebSocket[] = []
  readyState = 0
  onopen: (() => void) | null = null
  onmessage: ((event: MessageEvent<string>) => void) | null = null
  onclose: (() => void) | null = null

  constructor(public url: string) {
    TestWebSocket.instances.push(this)
  }

  open() {
    this.readyState = TestWebSocket.OPEN
    this.onopen?.()
  }

  message(data: unknown) {
    this.onmessage?.({ data: JSON.stringify(data) } as MessageEvent<string>)
  }

  close() {
    this.readyState = 3
    this.onclose?.()
  }
}

class TestEventSource {
  static instances: TestEventSource[] = []
  onmessage: ((event: MessageEvent<string>) => void) | null = null
  onerror: (() => void) | null = null
  private listeners = new Map<string, (event: MessageEvent<string>) => void>()

  constructor(public url: string) {
    TestEventSource.instances.push(this)
  }

  addEventListener(type: string, listener: EventListener) {
    this.listeners.set(type, listener as (event: MessageEvent<string>) => void)
  }

  emit(type: string, data: string) {
    this.listeners.get(type)?.({ data } as MessageEvent<string>)
  }

  close = vi.fn()
}

Object.assign(globalThis, {
  WebSocket: TestWebSocket,
  EventSource: TestEventSource,
})

afterEach(() => {
  localStorage.clear()
  vi.clearAllMocks()
  TestWebSocket.instances.length = 0
  TestEventSource.instances.length = 0
})

export { TestEventSource, TestWebSocket }
