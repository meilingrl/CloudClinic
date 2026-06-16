export interface ApiResponse<T> {
  code: string;
  message: string;
  data: T;
  traceId: string | null;
  timestamp: string;
}

export type UserRole = "PATIENT" | "DOCTOR" | "MEDICAL_TECH" | "PHARMACY" | "ADMIN";

export interface AuthUser {
  accountId: number | null;
  displayName: string;
  roles: UserRole[];
  activeRole: UserRole;
  workspaceEntry: string;
}

export interface LoginForm {
  username: string;
  password: string;
  role: UserRole;
}

export interface NavigationItem {
  label: string;
  routeName: string;
  role: UserRole;
}
