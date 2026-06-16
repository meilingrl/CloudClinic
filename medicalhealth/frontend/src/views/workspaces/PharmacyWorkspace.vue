<template>
  <section class="workspace-page">
    <div class="workspace-header">
      <div>
        <h2 class="workspace-title">药房工作台</h2>
        <p class="workspace-subtitle">当前展示发药、退药和库存入口占位，后续对接处方与收费状态。</p>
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
const modules = ["待发药", "发药确认", "退药", "库存"];
</script>
