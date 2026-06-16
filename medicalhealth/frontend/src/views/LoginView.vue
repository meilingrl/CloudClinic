<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="login-copy">
        <p class="eyebrow">CloudClinic</p>
        <h1>智慧云脑诊疗平台</h1>
        <p>基础工程骨架已接入角色工作台、路由守卫和本地模拟登录态。</p>
      </div>

      <el-form
        ref="formRef"
        class="login-form"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="submit"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" autocomplete="username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            autocomplete="current-password"
            placeholder="请输入密码"
            show-password
            type="password"
          />
        </el-form-item>
        <el-form-item label="登录角色" prop="role">
          <el-select v-model="form.role" class="role-select">
            <el-option
              v-for="item in roleOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-button class="login-button" native-type="submit" type="primary" :loading="submitting">
          登录
        </el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import type { FormInstance, FormRules } from "element-plus";
import type { LoginForm, UserRole } from "@/api/types";
import { useAuthStore } from "@/stores/auth";

const router = useRouter();
const authStore = useAuthStore();
const formRef = ref<FormInstance>();
const submitting = ref(false);

const form = reactive<LoginForm>({
  username: "demo",
  password: "demo",
  role: "PATIENT"
});

const roleOptions: Array<{ label: string; value: UserRole }> = [
  { label: "患者", value: "PATIENT" },
  { label: "门诊医生", value: "DOCTOR" },
  { label: "医技医生", value: "MEDICAL_TECH" },
  { label: "药房人员", value: "PHARMACY" },
  { label: "管理员", value: "ADMIN" }
];

const rules: FormRules<LoginForm> = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
  role: [{ required: true, message: "请选择登录角色", trigger: "change" }]
};

async function submit() {
  if (!formRef.value) {
    return;
  }
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }
  submitting.value = true;
  try {
    await authStore.login(form);
    await router.push(authStore.workspaceEntry);
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 24px;
  background:
    linear-gradient(135deg, rgba(42, 157, 143, 0.16), rgba(247, 127, 0, 0.10)),
    #eef3f8;
}

.login-panel {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  gap: 32px;
  width: min(920px, 100%);
  padding: 32px;
  border: 1px solid #d9e4ee;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 20px 55px rgba(25, 42, 72, 0.12);
}

.login-copy {
  align-self: center;
}

.eyebrow {
  margin: 0 0 10px;
  color: #2a9d8f;
  font-weight: 700;
}

.login-copy h1 {
  margin: 0;
  color: #172033;
  font-size: 32px;
  line-height: 1.2;
}

.login-copy p:last-child {
  max-width: 440px;
  margin: 16px 0 0;
  color: #63738c;
  line-height: 1.7;
}

.login-form {
  padding: 8px 0;
}

.role-select,
.login-button {
  width: 100%;
}

@media (max-width: 760px) {
  .login-panel {
    grid-template-columns: 1fr;
    gap: 20px;
    padding: 24px;
  }

  .login-copy h1 {
    font-size: 26px;
  }
}
</style>
