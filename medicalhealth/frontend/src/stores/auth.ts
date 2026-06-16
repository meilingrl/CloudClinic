import { defineStore } from "pinia";
import type { AuthUser, LoginForm, UserRole } from "@/api/types";

const TOKEN_KEY = "cloudclinic.token";
const USER_KEY = "cloudclinic.user";

const workspaceByRole: Record<UserRole, string> = {
  PATIENT: "/workspace/patient",
  DOCTOR: "/workspace/doctor",
  MEDICAL_TECH: "/workspace/medical-tech",
  PHARMACY: "/workspace/pharmacy",
  ADMIN: "/workspace/admin"
};

function readStoredUser(): AuthUser | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) {
    return null;
  }
  try {
    return JSON.parse(raw) as AuthUser;
  } catch {
    localStorage.removeItem(USER_KEY);
    return null;
  }
}

export const useAuthStore = defineStore("auth", {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || "",
    user: readStoredUser() as AuthUser | null
  }),
  getters: {
    isAuthenticated: (state) => Boolean(state.token && state.user),
    activeRole: (state): UserRole | null => state.user?.activeRole || null,
    workspaceEntry: (state): string => state.user?.workspaceEntry || "/login"
  },
  actions: {
    async login(form: LoginForm): Promise<void> {
      const token = `mock-token-${form.role.toLowerCase()}-${Date.now()}`;
      const user: AuthUser = {
        accountId: Date.now(),
        displayName: form.username,
        roles: [form.role],
        activeRole: form.role,
        workspaceEntry: workspaceByRole[form.role]
      };
      this.token = token;
      this.user = user;
      localStorage.setItem(TOKEN_KEY, token);
      localStorage.setItem(USER_KEY, JSON.stringify(user));
    },
    logout(): void {
      this.token = "";
      this.user = null;
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    },
    restore(): void {
      this.token = localStorage.getItem(TOKEN_KEY) || "";
      this.user = readStoredUser();
    },
    switchRole(role: UserRole): void {
      if (!this.user || !this.user.roles.includes(role)) {
        return;
      }
      this.user = {
        ...this.user,
        activeRole: role,
        workspaceEntry: workspaceByRole[role]
      };
      localStorage.setItem(USER_KEY, JSON.stringify(this.user));
    }
  }
});
