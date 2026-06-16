<template>
  <section class="workspace-page">
    <div class="workspace-header">
      <div>
        <h2 class="workspace-title">门诊医生工作台</h2>
        <p class="workspace-subtitle">当前保留接诊、诊断、医嘱和病历书写入口，等待后续门诊业务闭环接入。</p>
      </div>
      <el-tag type="success">骨架占位</el-tag>
    </div>
    <div class="module-grid">
      <article v-for="module in modules" :key="module" class="module-card">
        <h3>{{ module }}</h3>
        <p>模块接口与业务流程待后续实现。</p>
      </article>
    </div>
  </section>
</template>

<script setup lang="ts">
const modules = ["候诊队列", "初诊", "AI 辅助", "医嘱", "处方", "病历"];
</script>
