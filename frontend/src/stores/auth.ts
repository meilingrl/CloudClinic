import { defineStore } from 'pinia'
import { authApi } from '@/api/modules'
import type { LoginResponse, RoleCode } from '@/api/types'

interface AuthState {
  profile?: LoginResponse
  restored: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({ restored: false }),
  getters: {
    isAuthenticated: (state) => Boolean(state.profile?.accessToken || localStorage.getItem('clinic.accessToken')),
    activeRole: (state): RoleCode => state.profile?.activeRole ?? (localStorage.getItem('clinic.role') as RoleCode) ?? 'PATIENT',
    roles: (state): RoleCode[] => state.profile?.roles ?? ['PATIENT', 'DOCTOR', 'MEDICAL_TECH', 'TREATMENT', 'PHARMACY', 'CASHIER', 'ADMIN'],
    displayName: (state) => state.profile?.displayName ?? localStorage.getItem('clinic.displayName') ?? '演示账号',
  },
  actions: {
    restore() {
      if (this.restored) return
      const token = localStorage.getItem('clinic.accessToken')
      const role = localStorage.getItem('clinic.role') as RoleCode | null
      if (token && role) {
        this.profile = {
          accessToken: token,
          activeRole: role,
          roles: ['PATIENT', 'DOCTOR', 'MEDICAL_TECH', 'TREATMENT', 'PHARMACY', 'CASHIER', 'ADMIN'],
          accountId: localStorage.getItem('clinic.accountId') ?? 'local',
          displayName: localStorage.getItem('clinic.displayName') ?? '演示账号',
        }
      }
      this.restored = true
    },
    persist(profile: LoginResponse) {
      this.profile = profile
      localStorage.setItem('clinic.accessToken', profile.accessToken)
      localStorage.setItem('clinic.role', profile.activeRole)
      localStorage.setItem('clinic.accountId', profile.accountId)
      localStorage.setItem('clinic.displayName', profile.displayName)
    },
    async login(role: RoleCode, username: string, password: string) {
      const profile = await authApi.login(role, username, password)
      this.persist(profile)
    },
    async switchRole(role: RoleCode) {
      const profile = await authApi.switchRole(role)
      this.persist(profile)
    },
    logout() {
      this.profile = undefined
      localStorage.removeItem('clinic.accessToken')
      localStorage.removeItem('clinic.role')
      localStorage.removeItem('clinic.accountId')
      localStorage.removeItem('clinic.displayName')
    },
  },
})
