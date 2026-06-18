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
  tokenType?: string
  expiresIn?: number
  activeRole: RoleCode
  roles: RoleCode[]
  accountId?: string
  displayName?: string
  username?: string
  patientId?: string | number
  staffId?: string | number
  departmentId?: string | number
  profileId?: string | number
  tenant?: string
  accountStatus?: string
  permissions?: string[]
  permissionsVersion?: number
  tokenVersion?: number
}

export interface AuthMeResponse {
  accountId: string | number
  username: string
  activeRole: RoleCode
  roles: RoleCode[]
  patientId?: string | number
  staffId?: string | number
  departmentId?: string | number
  profileId?: string | number
  tenant?: string
  accountStatus?: string
  permissionsVersion: number
  tokenVersion: number
}

export interface PermissionResponse {
  activeRole: RoleCode
  permissions: string[]
  permissionsVersion: number
}

export interface PatientLoginResponse extends LoginResponse {
  patientId: string | number
  profileStatus?: string
  profileCompletionHints?: string[]
}

export interface PatientInfoResponse {
  patientId: string | number
  patientNo?: string
  realName?: string
  phone?: string
  status?: string
  profileStatus?: string
  accountBindingStatus?: string
  profileVersion?: number
  registrationHint?: string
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
  aiRecordId?: string | number
  aiRecordNo?: string
  streamSessionId?: string | number
  streamSessionNo: string
  status: 'OPEN' | 'COMPLETED' | 'FAILED'
  sseUrl: string
  streamAccessToken: string
  finalResult?: string
  chunks?: Array<{ sequenceNo: number; content: string; finalChunk: boolean }>
}

export interface NotificationPullResponse {
  nextCursor?: string | number
  hasMore: boolean
  notifications: NotificationItem[]
}
