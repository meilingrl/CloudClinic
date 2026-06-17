import { request } from './client'
import { mockLogin, notifications, workItems } from './mock'
import type { AiStreamSession, LoginResponse, NotificationItem, RoleCode, WorkItem } from './types'

export const authApi = {
  login(role: RoleCode, username: string, password: string) {
    return request<LoginResponse>(
      {
        url: role === 'PATIENT' ? '/api/patient/login' : '/api/auth/login',
        method: 'post',
        data: role === 'PATIENT' ? { username, password } : { username, password, loginType: 'STAFF', activeRole: role },
      },
      () => mockLogin(role),
    )
  },
  switchRole(role: RoleCode) {
    return request<LoginResponse>({ url: '/api/auth/switch-role', method: 'post', data: { activeRole: role } }, () => mockLogin(role))
  },
  me() {
    return request<LoginResponse>({ url: '/api/auth/me', method: 'get' }, () => mockLogin('DOCTOR'))
  },
}

export const workspaceApi = {
  list(role: RoleCode): Promise<WorkItem[]> {
    const endpoint: Record<RoleCode, string> = {
      PATIENT: '/api/registration/list',
      DOCTOR: '/api/outpatient/doctor/visit-overviews',
      MEDICAL_TECH: '/api/medical-tech/tasks',
      TREATMENT: '/api/treatment/tasks',
      PHARMACY: '/api/pharmacy/dispense-orders',
      CASHIER: '/api/billing/charge-bills',
      ADMIN: '/api/ops/events/dead-letters',
    }
    return request<WorkItem[]>({ url: endpoint[role], method: 'get' }, () => workItems[role])
  },
  runAction(role: RoleCode, itemId: string, action: string) {
    const endpoints: Record<RoleCode, string> = {
      PATIENT: action === 'pay' ? `/api/billing/charge-bills/${itemId}/pay` : '/api/triage/consult',
      DOCTOR: action === 'ai' ? `/api/outpatient/visit-cases/${itemId}/ai-suggestions` : `/api/outpatient/visit-cases/${itemId}/medical-orders/confirm`,
      MEDICAL_TECH: action === 'ai' ? `/api/medical-tech/tasks/${itemId}/ai-preliminary-reports/generate` : `/api/medical-tech/tasks/${itemId}/final-result`,
      TREATMENT: action === 'complete' ? `/api/treatment/tasks/${itemId}/complete` : `/api/treatment/tasks/${itemId}/execution-records`,
      PHARMACY: action === 'return' ? `/api/pharmacy/dispense-orders/${itemId}/returns` : `/api/pharmacy/dispense-orders/${itemId}/dispense`,
      CASHIER: action === 'invoice' ? `/api/billing/charge-bills/${itemId}/invoices` : `/api/billing/charge-bills/${itemId}/pay`,
      ADMIN: action === 'schedule' ? '/api/catalog/schedule-suggestions' : '/api/ai/knowledge/rag/query',
    }
    return request<{ ok: boolean; action: string; itemId: string }>(
      { url: endpoints[role], method: 'post', data: { action, itemId, remark: 'frontend workspace action' } },
      () => ({ ok: true, action, itemId }),
    )
  },
}

export const notificationApi = {
  pull(cursor?: string) {
    return request<NotificationItem[]>({ url: '/api/notifications/pull', method: 'get', params: { cursor } }, () => notifications)
  },
  markRead(ids: string[]) {
    return request<{ read: number }>({ url: '/api/notifications/read', method: 'patch', data: { ids } }, () => ({ read: ids.length }))
  },
}

export const aiApi = {
  createStream(scene: string, prompt: string) {
    return request<AiStreamSession>(
      { url: '/api/ai/stream-sessions', method: 'post', data: { scene, prompt } },
      () => ({
        sessionNo: `mock-${Date.now()}`,
        sseUrl: '/api/ai/stream-sessions/mock/events',
        streamAccessToken: 'mock-stream-token',
        finalResultUrl: '/api/ai/stream-sessions/mock',
      }),
    )
  },
}
