<template>
  <div class="layout-shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark">云</span>
        <span class="brand-name">智慧云脑诊疗平台</span>
      </div>
      <el-menu class="nav-menu" :default-active="String($route.name)" router>
        <el-menu-item
          v-for="item in navigationItems"
          :key="item.routeName"
          :index="item.routeName"
          :route="{ name: item.routeName }"
        >
          <el-icon><Grid /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <section class="main-shell">
      <header class="topbar">
        <div>
          <p class="eyebrow">当前工作台</p>
          <h1>{{ activeRoleLabel }}</h1>
        </div>
        <div class="user-box">
          <el-tag effect="plain">{{ activeRoleLabel }}</el-tag>
          <span class="user-name">{{ authStore.user?.displayName }}</span>
          <el-button :icon="SwitchButton" @click="logout">退出</el-button>
        </div>
      </header>
      <main class="content">
        <router-view />
      </main>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRouter } from "vue-router";
import { Grid, SwitchButton } from "@element-plus/icons-vue";
import type { NavigationItem, UserRole } from "@/api/types";
import { useAuthStore } from "@/stores/auth";

const router = useRouter();
const authStore = useAuthStore();

const roleLabels: Record<UserRole, string> = {
  PATIENT: "患者工作台",
  DOCTOR: "门诊医生工作台",
  MEDICAL_TECH: "医技工作台",
  PHARMACY: "药房工作台",
  ADMIN: "管理工作台"
};

const allItems: NavigationItem[] = [
  { label: "患者工作台", routeName: "patient-workspace", role: "PATIENT" },
  { label: "门诊医生工作台", routeName: "doctor-workspace", role: "DOCTOR" },
  { label: "医技工作台", routeName: "medical-tech-workspace", role: "MEDICAL_TECH" },
  { label: "药房工作台", routeName: "pharmacy-workspace", role: "PHARMACY" },
  { label: "管理工作台", routeName: "admin-workspace", role: "ADMIN" }
];

const navigationItems = computed(() =>
  allItems.filter((item) => item.role === authStore.activeRole)
);

const activeRoleLabel = computed(() => {
  const activeRole = authStore.activeRole;
  return activeRole ? roleLabels[activeRole] : "未登录";
});

function logout() {
  authStore.logout();
  router.push({ name: "login" });
}
</script>

<style scoped>
.layout-shell {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  min-height: 100vh;
  background: #eef3f8;
}

.sidebar {
  border-right: 1px solid #d7e0ea;
  background: #14213d;
  color: #fff;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 64px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.brand-mark {
  display: inline-grid;
  width: 32px;
  height: 32px;
  place-items: center;
  border-radius: 8px;
  background: #2a9d8f;
  font-weight: 700;
}

.brand-name {
  font-weight: 650;
  line-height: 1.35;
}

.nav-menu {
  border-right: 0;
  background: transparent;
}

.nav-menu :deep(.el-menu-item) {
  color: #dfe8f2;
}

.nav-menu :deep(.el-menu-item.is-active),
.nav-menu :deep(.el-menu-item:hover) {
  background: rgba(42, 157, 143, 0.18);
  color: #fff;
}

.main-shell {
  min-width: 0;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  min-height: 64px;
  padding: 0 24px;
  border-bottom: 1px solid #dce5ee;
  background: #fff;
}

.topbar h1,
.eyebrow {
  margin: 0;
}

.topbar h1 {
  color: #172033;
  font-size: 18px;
}

.eyebrow {
  color: #718098;
  font-size: 12px;
}

.user-box {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.user-name {
  max-width: 160px;
  overflow: hidden;
  color: #34445e;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.content {
  padding: 24px;
}

@media (max-width: 800px) {
  .layout-shell {
    grid-template-columns: 1fr;
  }

  .sidebar {
    border-right: 0;
  }

  .brand {
    min-height: 56px;
  }

  .topbar {
    align-items: flex-start;
    padding: 16px;
  }

  .content {
    padding: 16px;
  }
}
</style>
