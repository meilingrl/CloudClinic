<template>
  <section class="workspace-page">
    <div class="workspace-header">
      <div>
        <h2 class="workspace-title">管理工作台</h2>
        <p class="workspace-subtitle">当前保留基础资料、模板与权限配置入口，后续接入完整管理维护能力。</p>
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
const modules = ["科室", "医生", "药品", "项目", "模板", "权限"];
</script>
