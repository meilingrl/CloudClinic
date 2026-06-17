export type RoleCode =
  | 'PATIENT'
  | 'DOCTOR'
  | 'MEDICAL_TECH'
  | 'TREATMENT'
  | 'PHARMACY'
  | 'CASHIER'
  | 'ADMIN'

export interface ApiResult<T> {
  code?: string
  message?: string
  data: T
  traceId?: string
  timestamp?: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken?: string
  activeRole: RoleCode
  roles: RoleCode[]
  accountId: string
  displayName: string
  patientId?: string
  staffId?: string
  departmentId?: string
}

export interface WorkItem {
  id: string
  title: string
  patient?: string
  status: string
  priority?: 'low' | 'normal' | 'high'
  owner?: string
  department?: string
  amount?: number
  updatedAt: string
  summary: string
}

export interface NotificationItem {
  id: string
  title: string
  content: string
  topic: string
  read: boolean
  cursor: string
  createdAt: string
}

export interface AiStreamSession {
  sessionNo: string
  sseUrl: string
  streamAccessToken: string
  finalResultUrl: string
}
