import { ref } from 'vue'
import { aiApi } from '@/api/modules'

export function useAiStream() {
  const streaming = ref(false)
  const content = ref('')
  const error = ref('')
  let eventSource: EventSource | undefined

  async function start(scene: string, prompt: string) {
    streaming.value = true
    content.value = ''
    error.value = ''
    try {
      const session = await aiApi.createStream(scene, prompt)
      if (session.streamAccessToken === 'mock-stream-token') {
        await mockStream(prompt)
        return
      }
      const url = `${session.sseUrl}?streamAccessToken=${encodeURIComponent(session.streamAccessToken)}`
      eventSource = new EventSource(url)
      eventSource.onmessage = (event) => {
        content.value += event.data
      }
      eventSource.onerror = () => {
        eventSource?.close()
        streaming.value = false
        error.value = 'AI 流式连接中断，已保留当前片段。'
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'AI 流式会话创建失败'
      streaming.value = false
    }
  }

  async function mockStream(prompt: string) {
    const chunks = [
      'AI 已读取当前业务上下文。\n',
      `输入摘要：${prompt || '当前角色工作台任务'}。\n`,
      '建议：保持人工复核，确认收费、医嘱、处方、执行和归档状态一致。\n',
      'RAG 命中：常见门诊流程规则、处方审核规则、病案归档检查项。',
    ]
    for (const chunk of chunks) {
      await new Promise((resolve) => window.setTimeout(resolve, 260))
      content.value += chunk
    }
    streaming.value = false
  }

  function stop() {
    eventSource?.close()
    streaming.value = false
  }

  return { streaming, content, error, start, stop }
}
