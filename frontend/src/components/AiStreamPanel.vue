<script setup lang="ts">
import { ref } from 'vue'
import { MagicStick, VideoPause, Refresh } from '@element-plus/icons-vue'
import { useAiStream } from '@/composables/useAiStream'

const props = defineProps<{
  scene: string
  placeholder: string
}>()

const prompt = ref('')
const { streaming, content, error, start, stop } = useAiStream()
</script>

<template>
  <section class="ai-panel">
    <div class="panel-head">
      <div>
        <h3>AI 流式辅助</h3>
        <p>{{ props.scene }}</p>
      </div>
      <div class="button-row">
        <el-button :icon="MagicStick" type="primary" :loading="streaming" @click="start(props.scene, prompt)">
          生成
        </el-button>
        <el-button :icon="VideoPause" :disabled="!streaming" @click="stop">停止</el-button>
        <el-button :icon="Refresh" @click="prompt = ''">清空</el-button>
      </div>
    </div>
    <el-input v-model="prompt" type="textarea" :rows="4" :placeholder="props.placeholder" />
    <pre class="stream-output">{{ content || '等待生成 AI 分段结果，最终结果会按后端 finalResultUrl 写回业务草稿或建议记录。' }}</pre>
    <el-alert v-if="error" type="warning" :closable="false" :title="error" />
  </section>
</template>
