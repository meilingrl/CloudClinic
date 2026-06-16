<template>
  <section class="workspace-page">
    <div class="workspace-header">
      <div>
        <h2 class="workspace-title">医技工作台</h2>
        <p class="workspace-subtitle">当前聚合检查、检验与结果录入占位入口，后续接入任务流和 AI 初步报告。</p>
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
const modules = ["检查任务", "检验任务", "AI 初步报告", "结果录入"];
</script>
