<template>
  <section class="workspace-page">
    <div class="workspace-header">
      <div>
        <h2 class="workspace-title">患者工作台</h2>
        <p class="workspace-subtitle">当前展示患者侧后续能力入口占位，真实预约、支付和病历查询流程将在后续模块接入。</p>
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
const modules = ["AI 预问诊", "挂号", "缴费", "处方", "病历"];
</script>
