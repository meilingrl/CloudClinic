import { ref } from 'vue'
import { aiApi } from '@/api/modules'
import { gatewayUrl } from '@/api/client'

export function useAiStream() {
  const streaming = ref(false)
  const content = ref('')
  const error = ref('')
  const status = ref<'idle' | 'running' | 'completed' | 'error' | 'cancelled'>('idle')
  let eventSource: EventSource | undefined

  async function start(scene: string, prompt: string) {
    streaming.value = true
    content.value = ''
    error.value = ''
    status.value = 'running'
    try {
      const session = await aiApi.createStream(scene, prompt)
      if (session.streamAccessToken === 'mock-stream-token') {
        await mockStream(prompt)
        return
      }
      const url = gatewayUrl(session.sseUrl)
      eventSource = new EventSource(url)
      eventSource.onmessage = (event) => {
        content.value += event.data
      }
      eventSource.addEventListener('chunk', (event) => {
        content.value += (event as MessageEvent<string>).data
      })
      eventSource.addEventListener('final', (event) => {
        content.value += (event as MessageEvent<string>).data
      })
      eventSource.addEventListener('complete', (event) => {
        const finalResult = (event as MessageEvent<string>).data
        if (finalResult) {
          content.value = finalResult
        }
        finish('completed')
      })
      eventSource.onerror = () => {
        void refreshFinalResult(session.streamSessionNo)
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'AI 流式会话创建失败'
      streaming.value = false
      status.value = 'error'
    }
  }

  async function refreshFinalResult(sessionNo: string) {
    try {
      const latest = await aiApi.streamStatus(sessionNo)
      if (latest.finalResult) {
        content.value = latest.finalResult
      }
      if (latest.status === 'COMPLETED') {
        finish('completed')
        return
      }
      if (latest.status === 'FAILED') {
        error.value = 'AI 流式会话已失败。'
      } else {
        error.value = 'AI 流式连接中断，最终结果尚未完成。'
      }
      finish('error')
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'AI 流式连接中断，最终结果补拉失败'
      finish('error')
    }
  }

  function finish(nextStatus: 'completed' | 'error' | 'cancelled') {
    eventSource?.close()
    eventSource = undefined
    streaming.value = false
    status.value = nextStatus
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
    finish('completed')
  }

  function stop() {
    finish('cancelled')
  }

  return { streaming, content, error, status, start, stop }
}
