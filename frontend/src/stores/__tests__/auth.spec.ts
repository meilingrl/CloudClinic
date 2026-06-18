import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import type { RoleCode } from '@/api/types'

const authApi = {
  login: vi.fn(),
  switchRole: vi.fn(),
  me: vi.fn(),
  permissions: vi.fn(),
  logout: vi.fn(),
}
const patientCompatApi = {
  login: vi.fn(),
  info: vi.fn(),
}

vi.mock('@/api/modules', () => ({
  authApi,
  patientCompatApi,
}))

async function loadStore() {
  const module = await import('../auth')
  return module.useAuthStore()
}

function me(activeRole: RoleCode = 'DOCTOR') {
  return {
    accountId: '7',
    username: 'doctor_demo',
    activeRole,
    roles: [activeRole],
    staffId: '301',
    tenant: 'default',
    accountStatus: 'ACTIVE',
    permissionsVersion: 3,
    tokenVersion: 2,
  }
}

describe('auth store server-fact restore contract', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    Object.values(authApi).forEach((mock) => mock.mockReset())
    Object.values(patientCompatApi).forEach((mock) => mock.mockReset())
  })

  it('restores active role and permissions from /me and /permissions', async () => {
    localStorage.setItem('clinic.accessToken', 'old-token')
    localStorage.setItem('clinic.role', 'PATIENT')
    authApi.me.mockResolvedValueOnce(me('DOCTOR'))
    authApi.permissions.mockResolvedValueOnce({
      activeRole: 'DOCTOR',
      permissions: ['outpatient.visit.read'],
      permissionsVersion: 3,
    })

    const store = await loadStore()
    await store.restore()

    expect(store.profile?.activeRole).toBe('DOCTOR')
    expect(store.profile?.permissions).toEqual(['outpatient.visit.read'])
    expect(store.profile?.permissionsVersion).toBe(3)
    expect(localStorage.getItem('clinic.role')).toBe('DOCTOR')
  })

  it('clears stale local session when restore cannot verify server facts', async () => {
    localStorage.setItem('clinic.accessToken', 'expired-token')
    authApi.me.mockRejectedValueOnce(new Error('unauthorized'))
    authApi.permissions.mockResolvedValueOnce({ activeRole: 'PATIENT', permissions: [], permissionsVersion: 1 })

    const store = await loadStore()
    await store.restore()

    expect(store.isAuthenticated).toBe(false)
    expect(localStorage.getItem('clinic.accessToken')).toBeNull()
  })

  it('uses patient compatibility login only for patient role', async () => {
    patientCompatApi.login.mockResolvedValueOnce({
      accessToken: 'patient-token',
      activeRole: 'PATIENT',
      roles: ['PATIENT'],
      patientId: '1001',
    })
    authApi.me.mockResolvedValueOnce(me('PATIENT'))
    authApi.permissions.mockResolvedValueOnce({ activeRole: 'PATIENT', permissions: ['patient.info'], permissionsVersion: 1 })

    const store = await loadStore()
    await store.login('PATIENT', 'patient_demo', 'password')

    expect(patientCompatApi.login).toHaveBeenCalledWith('patient_demo', 'password')
    expect(authApi.login).not.toHaveBeenCalled()
    expect(store.profile?.activeRole).toBe('PATIENT')
  })

  it('clears local session after logout even when backend logout fails', async () => {
    localStorage.setItem('clinic.accessToken', 'token-1')
    authApi.logout.mockRejectedValueOnce(new Error('network'))

    const store = await loadStore()
    await store.logout()

    expect(localStorage.getItem('clinic.accessToken')).toBeNull()
    expect(store.profile).toBeUndefined()
  })
})
