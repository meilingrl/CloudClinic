import { beforeEach, describe, expect, it, vi } from 'vitest'

const requestMock = vi.fn()

vi.mock('axios', () => ({
  default: {
    create: vi.fn(() => ({
      interceptors: {
        request: {
          use: vi.fn((handler) => {
            ;(globalThis as unknown as { requestInterceptor: (config: Record<string, unknown>) => unknown }).requestInterceptor = handler
          }),
        },
      },
      request: requestMock,
    })),
  },
}))

async function loadClient(mockEnabled = false) {
  vi.resetModules()
  vi.stubEnv('VITE_API_BASE_URL', 'http://gateway.test')
  vi.stubEnv('VITE_ENABLE_MOCKS', mockEnabled ? 'true' : 'false')
  return import('../client')
}

describe('api client live/mock contract', () => {
  beforeEach(() => {
    requestMock.mockReset()
  })

  it('does not fallback on live 5xx or network failures', async () => {
    const { request } = await loadClient(false)
    requestMock.mockRejectedValueOnce({ response: { status: 500 } })

    await expect(request({ url: '/api/test', method: 'get' }, () => ({ ok: true }))).rejects.toMatchObject({
      response: { status: 500 },
    })
  })

  it('uses fallback only when mock mode is explicitly enabled for server failures', async () => {
    const { request } = await loadClient(true)
    requestMock.mockRejectedValueOnce({ response: { status: 503 } })

    await expect(request({ url: '/api/test', method: 'get' }, () => ({ ok: true }))).resolves.toEqual({ ok: true })
  })

  it('keeps client errors live even when mock mode is enabled', async () => {
    const { request } = await loadClient(true)
    requestMock.mockRejectedValueOnce({ response: { status: 403 } })

    await expect(request({ url: '/api/test', method: 'get' }, () => ({ ok: true }))).rejects.toMatchObject({
      response: { status: 403 },
    })
  })

  it('adds auth trace and idempotency headers for writes', async () => {
    await loadClient(false)
    localStorage.setItem('clinic.accessToken', 'token-1')
    const handler = (globalThis as unknown as { requestInterceptor: (config: any) => any }).requestInterceptor

    const config = handler({ method: 'post', headers: {} })

    expect(config.headers.Authorization).toBe('Bearer token-1')
    expect(config.headers['X-Trace-Id']).toBe('00000000-0000-4000-8000-000000000001')
    expect(config.headers['Idempotency-Key']).toBe('00000000-0000-4000-8000-000000000001')
  })

  it('builds websocket URLs from the gateway base URL', async () => {
    const { gatewayWebSocketUrl } = await loadClient(false)

    expect(gatewayWebSocketUrl('/ws/notifications?access_token=t')).toBe(
      'ws://gateway.test/ws/notifications?access_token=t',
    )
  })
})
