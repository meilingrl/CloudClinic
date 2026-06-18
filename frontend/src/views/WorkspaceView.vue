<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Box, Coin, DocumentChecked, Finished, FirstAidKit, Histogram, House, Operation, Refresh, Select, Switch, Tickets } from '@element-plus/icons-vue'
import AiStreamPanel from '@/components/AiStreamPanel.vue'
import NotificationCenter from '@/components/NotificationCenter.vue'
import { roleOptions } from '@/api/mock'
import type { RoleCode, WorkItem } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import { useWorkspaceStore } from '@/stores/workspace'

const auth = useAuthStore()
const workspace = useWorkspaceStore()
const router = useRouter()
const activeModule = ref('primary')
const drawerVisible = ref(false)
const detail = ref<WorkItem>()

const roleMeta: Record<RoleCode, { title: string; subtitle: string; icon: unknown; modules: string[]; actions: Array<{ key: string; label: string; type?: 'primary' | 'success' | 'warning' }> }> = {
  PATIENT: { title: '患者工作台', subtitle: '注册登录、资料、预问诊、分诊、挂号、缴费、通知', icon: House, modules: ['预问诊', '挂号候诊', '缴费通知'], actions: [{ key: 'triage', label: 'AI 分诊', type: 'primary' }, { key: 'pay', label: '模拟支付', type: 'success' }] },
  DOCTOR: { title: '医生工作台', subtitle: '候诊接诊、VisitCase、初诊、诊断、医嘱、处方、病历', icon: FirstAidKit, modules: ['候诊接诊', '诊断医嘱', '处方病历'], actions: [{ key: 'ai', label: 'AI 建议', type: 'primary' }, { key: 'confirm', label: '确认医嘱', type: 'success' }] },
  MEDICAL_TECH: { title: '医技工作台', subtitle: '检查检验任务、AI 初步报告、影像分析、最终结果', icon: Histogram, modules: ['检查任务', '检验任务', 'AI 报告'], actions: [{ key: 'ai', label: '生成初报', type: 'primary' }, { key: 'complete', label: '写最终结果', type: 'success' }] },
  TREATMENT: { title: '处置工作台', subtitle: '处置任务、执行记录、更正、人工处理闭合', icon: Operation, modules: ['待执行', '执行记录', '闭合处理'], actions: [{ key: 'record', label: '记执行', type: 'primary' }, { key: 'complete', label: '闭合', type: 'success' }] },
  PHARMACY: { title: '药房工作台', subtitle: '待发药、配药、发药、退药', icon: Box, modules: ['待发药', '配药发药', '退药'], actions: [{ key: 'dispense', label: '发药', type: 'success' }, { key: 'return', label: '退药', type: 'warning' }] },
  CASHIER: { title: '收费员工作台', subtitle: '收费单、支付、退款、发票、日结', icon: Coin, modules: ['收费支付', '退款发票', '日结'], actions: [{ key: 'pay', label: '收款', type: 'success' }, { key: 'invoice', label: '发票', type: 'primary' }] },
  ADMIN: { title: '管理工作台', subtitle: '基础资料、排班、AI 排班、知识库、运维事件聚合', icon: Tickets, modules: ['基础资料', 'AI 排班', '知识库运维'], actions: [{ key: 'schedule', label: 'AI 排班', type: 'primary' }, { key: 'rag', label: 'RAG 查询', type: 'success' }] },
}

const meta = computed(() => roleMeta[auth.activeRole])
const statusCounts = computed(() => {
  const high = workspace.items.filter((item) => item.priority === 'high').length
  const money = workspace.items.reduce((sum, item) => sum + (item.amount ?? 0), 0)
  return [
    { label: '待办', value: workspace.items.length, icon: DocumentChecked },
    { label: '高优先级', value: high, icon: Finished },
    { label: '金额', value: `¥${money}`, icon: Coin },
  ]
})

onMounted(() => {
  void workspace.load(auth.activeRole)
})

watch(() => auth.activeRole, (role) => {
  activeModule.value = 'primary'
  void workspace.load(role)
})

async function switchRole(role: RoleCode) {
  await auth.switchRole(role)
}

function openDetail(item: WorkItem) {
  detail.value = item
  drawerVisible.value = true
}

async function logout() {
  await auth.logout()
  await router.push('/login')
}
</script>

<template>
  <main class="workspace-shell">
    <aside class="side-nav">
      <div class="product-mark">
        <el-icon><component :is="meta.icon" /></el-icon>
        <div>
          <strong>智慧云脑</strong>
          <span>{{ meta.title }}</span>
        </div>
      </div>
      <el-menu :default-active="activeModule" class="module-menu">
        <el-menu-item index="primary" @click="activeModule = 'primary'">
          <el-icon><Tickets /></el-icon>
          <span>业务工作台</span>
        </el-menu-item>
        <el-menu-item index="ai" @click="activeModule = 'ai'">
          <el-icon><Select /></el-icon>
          <span>AI 流式</span>
        </el-menu-item>
        <el-menu-item index="notices" @click="activeModule = 'notices'">
          <el-icon><DocumentChecked /></el-icon>
          <span>通知补拉</span>
        </el-menu-item>
      </el-menu>
      <el-select :model-value="auth.activeRole" class="role-select" @change="(value: string | number | boolean) => switchRole(value as RoleCode)">
        <el-option v-for="item in roleOptions" :key="item.code" :value="item.code" :label="item.label" />
      </el-select>
    </aside>

    <section class="workspace-main">
      <header class="topbar">
        <div>
          <h1>{{ meta.title }}</h1>
          <p>{{ meta.subtitle }}</p>
        </div>
        <div class="topbar-actions">
          <NotificationCenter />
          <el-button :icon="Refresh" @click="workspace.load(auth.activeRole)">刷新</el-button>
          <el-button :icon="Switch" @click="logout">退出</el-button>
        </div>
      </header>

      <section class="metric-grid">
        <div v-for="item in statusCounts" :key="item.label" class="metric-card">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </section>

      <el-tabs v-model="activeModule" class="workspace-tabs">
        <el-tab-pane label="业务工作台" name="primary">
          <div class="toolbar">
            <el-segmented :options="meta.modules" />
            <el-input class="search-input" placeholder="按患者、单号、状态筛选" clearable />
          </div>
          <el-table :data="workspace.items" stripe class="work-table" v-loading="workspace.loading" @row-click="openDetail">
            <el-table-column prop="id" label="单号" width="128" />
            <el-table-column prop="title" label="事项" min-width="150" />
            <el-table-column prop="patient" label="患者" width="110" />
            <el-table-column prop="status" label="状态" min-width="140">
              <template #default="{ row }">
                <el-tag :type="row.priority === 'high' ? 'danger' : 'info'">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="summary" label="摘要" min-width="260" show-overflow-tooltip />
            <el-table-column prop="updatedAt" label="更新时间" width="168" />
            <el-table-column label="操作" width="210" fixed="right">
              <template #default="{ row }">
                <el-button v-for="action in meta.actions" :key="action.key" size="small" :type="action.type" @click.stop="workspace.run(auth.activeRole, row, action.key)">
                  {{ action.label }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="AI 流式展示" name="ai">
          <AiStreamPanel :scene="meta.title" :placeholder="`输入${meta.subtitle}相关上下文`" />
        </el-tab-pane>
        <el-tab-pane label="通知与补拉" name="notices">
          <div class="notice-page">
            <NotificationCenter />
            <p>通知通道使用 `/ws/notifications`，断线后通过 `/api/notifications/pull` 按游标补拉，并支持 `/api/notifications/read` 已读写回。</p>
          </div>
        </el-tab-pane>
      </el-tabs>
    </section>

    <el-drawer v-model="drawerVisible" title="业务详情" size="420px">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="单号">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="事项">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
          <el-descriptions-item label="患者">{{ detail.patient || '无' }}</el-descriptions-item>
          <el-descriptions-item label="负责方">{{ detail.owner || detail.department || '系统' }}</el-descriptions-item>
          <el-descriptions-item label="摘要">{{ detail.summary }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-drawer>
  </main>
</template>
