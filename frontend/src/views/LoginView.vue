<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Lock, User, Switch } from '@element-plus/icons-vue'
import { roleOptions } from '@/api/mock'
import { useAuthStore } from '@/stores/auth'
import type { RoleCode } from '@/api/types'

const auth = useAuthStore()
const router = useRouter()
const role = ref<RoleCode>('DOCTOR')
const username = ref('doctor_demo')
const password = ref('demo123456')
const loading = ref(false)

function applyRole(value: RoleCode) {
  role.value = value
  username.value = roleOptions.find((item) => item.code === value)?.account ?? 'demo'
}

async function submit() {
  loading.value = true
  try {
    await auth.login(role.value, username.value, password.value)
    await router.push('/workspace')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-shell">
    <section class="login-panel">
      <div class="brand-block">
        <h1>东软智慧云脑诊疗平台</h1>
        <p>统一角色入口</p>
      </div>
      <el-segmented :model-value="role" :options="roleOptions.map((item) => ({ label: item.label, value: item.code }))" @change="(value: string | number | boolean) => applyRole(value as RoleCode)" />
      <el-form label-position="top" class="login-form" @submit.prevent="submit">
        <el-form-item label="账号">
          <el-input v-model="username" :prefix-icon="User" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="password" :prefix-icon="Lock" type="password" autocomplete="current-password" show-password />
        </el-form-item>
        <el-button :icon="Switch" type="primary" native-type="submit" :loading="loading">进入工作台</el-button>
      </el-form>
    </section>
  </main>
</template>
