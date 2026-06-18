import { gatewayUrl, request } from './client'
import { mockLogin, notifications, workItems } from './mock'
import type {
  AuthMeResponse,
  AiStreamSession,
  LoginResponse,
  NotificationItem,
  PermissionResponse,
  PatientLoginResponse,
  PatientInfoResponse,
  RoleCode,
  WorkItem,
} from './types'

interface NotificationResponse {
  notificationId: number | string
  cursor: number | string
  title: string
  content: string
  status: 'UNREAD' | 'READ' | string
  primaryTopic?: string
  topics?: string[]
  readAt?: string | null
  createdAt: string
}

interface CursorPullResponse {
  nextCursor?: number | string
  hasMore: boolean
  notifications: NotificationResponse[]
}

function toNotificationItem(item: NotificationResponse): NotificationItem {
  return {
    id: String(item.notificationId),
    title: item.title,
    content: item.content,
    topic: item.primaryTopic ?? item.topics?.[0] ?? '',
    read: item.status === 'READ' || Boolean(item.readAt),
    cursor: String(item.cursor),
    createdAt: item.createdAt,
  }
}

function mockNotificationResponse(item: NotificationItem): NotificationResponse {
  return {
    notificationId: item.id,
    cursor: item.cursor,
    title: item.title,
    content: item.content,
    status: item.read ? 'READ' : 'UNREAD',
    primaryTopic: item.topic,
    readAt: item.read ? item.createdAt : null,
    createdAt: item.createdAt,
  }
}

function mockRoleFromStorage(): RoleCode {
  const role = localStorage.getItem('clinic.role') as RoleCode | null
  return role ?? 'DOCTOR'
}

export const authApi = {
  login(payload: { username: string; password: string; loginType?: 'STAFF' | 'PATIENT'; activeRole?: RoleCode }) {
    return request<LoginResponse>(
      {
        url: '/api/auth/login',
        method: 'post',
        data: payload,
      },
      () => mockLogin(payload.activeRole ?? 'DOCTOR'),
    )
  },
  switchRole(role: RoleCode) {
    return request<LoginResponse>({ url: '/api/auth/switch-role', method: 'post', data: { activeRole: role } }, () => mockLogin(role))
  },
  me() {
    return request<AuthMeResponse>({ url: '/api/auth/me', method: 'get' }, () => {
      const session = mockLogin(mockRoleFromStorage())
      return {
        accountId: session.accountId ?? 'local-account',
        username: session.username ?? 'demo',
        activeRole: session.activeRole,
        roles: session.roles,
        patientId: session.patientId,
        staffId: session.staffId,
        departmentId: session.departmentId,
        profileId: session.profileId,
        tenant: session.tenant,
        accountStatus: session.accountStatus,
        permissionsVersion: session.permissionsVersion ?? 1,
        tokenVersion: session.tokenVersion ?? 0,
      }
    })
  },
  permissions() {
    return request<PermissionResponse>({ url: '/api/auth/permissions', method: 'get' }, () => {
      const session = mockLogin(mockRoleFromStorage())
      return {
        activeRole: session.activeRole,
        permissions: session.permissions ?? ['auth.me', 'auth.permissions'],
        permissionsVersion: session.permissionsVersion ?? 1,
      }
    })
  },
  logout() {
    return request<void>({ url: '/api/auth/logout', method: 'post' })
  },
}

export const patientCompatApi = {
  login(username: string, password: string) {
    return request<PatientLoginResponse>(
      { url: '/api/patient/login', method: 'post', data: { username, password } },
      () => ({
        ...mockLogin('PATIENT'),
        patientId: 'P20260617001',
        profileStatus: 'COMPLETE',
        profileCompletionHints: [],
      }),
    )
  },
  info() {
    return request<PatientInfoResponse>({ url: '/api/patient/info', method: 'get' })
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
    return request<CursorPullResponse>(
      { url: '/api/notifications/pull', method: 'get', params: { afterCursor: cursor } },
      () => ({
        nextCursor: notifications[0]?.cursor,
        hasMore: false,
        notifications: notifications.map(mockNotificationResponse),
      }),
    )
      .then((response) => ({
        nextCursor: response.nextCursor,
        hasMore: response.hasMore,
        notifications: response.notifications.map(toNotificationItem),
      }))
  },
  markRead(ids: string[]) {
    const notificationIds = ids.map((id) => Number(id))
    return request<NotificationResponse[]>(
      { url: '/api/notifications/read', method: 'patch', data: { notificationIds } },
      () => notifications.filter((item) => ids.includes(item.id)).map((item) => ({
        ...mockNotificationResponse(item),
        status: 'READ',
        readAt: new Date().toISOString(),
      })),
    ).then((items) => items.map(toNotificationItem))
  },
}

export const aiApi = {
  createStream(scene: string, prompt: string) {
    return request<AiStreamSession>(
      { url: '/api/ai/stream-sessions', method: 'post', data: { scene, prompt } },
      () => ({
        streamSessionNo: `mock-${Date.now()}`,
        status: 'OPEN',
        sseUrl: gatewayUrl('/api/ai/stream-sessions/mock/events'),
        streamAccessToken: 'mock-stream-token',
      }),
    )
  },
  streamStatus(sessionNo: string) {
    return request<AiStreamSession>({ url: `/api/ai/stream-sessions/${sessionNo}`, method: 'get' })
  },
}
