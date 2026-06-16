import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import AppLayout from "@/layouts/AppLayout.vue";
import LoginView from "@/views/LoginView.vue";
import NotFoundView from "@/views/NotFoundView.vue";
import AdminWorkspace from "@/views/workspaces/AdminWorkspace.vue";
import DoctorWorkspace from "@/views/workspaces/DoctorWorkspace.vue";
import MedicalTechWorkspace from "@/views/workspaces/MedicalTechWorkspace.vue";
import PatientWorkspace from "@/views/workspaces/PatientWorkspace.vue";
import PharmacyWorkspace from "@/views/workspaces/PharmacyWorkspace.vue";

const routes: RouteRecordRaw[] = [
  {
    path: "/",
    name: "home",
    redirect: () => {
      const authStore = useAuthStore();
      return authStore.workspaceEntry;
    }
  },
  {
    path: "/login",
    name: "login",
    component: LoginView,
    meta: { guestOnly: true }
  },
  {
    path: "/workspace",
    name: "workspace",
    component: AppLayout,
    meta: { requiresAuth: true },
    redirect: () => {
      const authStore = useAuthStore();
      return authStore.workspaceEntry;
    },
    children: [
      {
        path: "patient",
        name: "patient-workspace",
        component: PatientWorkspace,
        meta: { requiresAuth: true, roles: ["PATIENT"] }
      },
      {
        path: "doctor",
        name: "doctor-workspace",
        component: DoctorWorkspace,
        meta: { requiresAuth: true, roles: ["DOCTOR"] }
      },
      {
        path: "medical-tech",
        name: "medical-tech-workspace",
        component: MedicalTechWorkspace,
        meta: { requiresAuth: true, roles: ["MEDICAL_TECH"] }
      },
      {
        path: "pharmacy",
        name: "pharmacy-workspace",
        component: PharmacyWorkspace,
        meta: { requiresAuth: true, roles: ["PHARMACY"] }
      },
      {
        path: "admin",
        name: "admin-workspace",
        component: AdminWorkspace,
        meta: { requiresAuth: true, roles: ["ADMIN"] }
      }
    ]
  },
  {
    path: "/:pathMatch(.*)*",
    name: "not-found",
    component: NotFoundView
  }
];

export const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to) => {
  const authStore = useAuthStore();
  authStore.restore();

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return { name: "login" };
  }

  if (to.meta.guestOnly && authStore.isAuthenticated) {
    return authStore.workspaceEntry;
  }

  const roles = to.meta.roles as string[] | undefined;
  if (roles?.length && (!authStore.activeRole || !roles.includes(authStore.activeRole))) {
    return authStore.workspaceEntry;
  }

  return true;
});
