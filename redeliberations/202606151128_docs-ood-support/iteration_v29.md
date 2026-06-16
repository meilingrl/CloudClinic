# 再审议判定报告（v29）

## 判定结果

RETRY

## 判定理由

组件B诊断报告列出了 3 个仍需修正的问题，其中包括 1 个高严重程度问题和 2 个中严重程度问题。组件B质询报告结论为 LOCATED，且逐项确认诊断报告证据充分、逻辑完整、改进建议可执行，并未推翻或降级这些问题。

根据判定规则，审查报告包含严重或一般等级问题时应重新运行组件A。诊断报告中的高、中严重程度问题会影响事件契约一致性、流式接口可恢复性以及最终验收闭包，不能按轻微问题处理，因此本轮判定为 RETRY。

## 需要解决的问题（仅 RETRY 时存在）

- **问题描述**：`NotificationRequestedEvent` 的幂等键模板仍存在多套口径。文档总规则与 AI 高风险、病案可归档等场景中的旧模板不一致，部分模板包含 target，部分不包含 target，可能导致同一通知重复落表、去重键不可预测或契约测试无法校验具体值。
- **所在位置**：`通知` 核心抽象中的 `NotificationRequestedPayload`；`处方、收费、发票、日结与药房 / AI 高风险通知生产者矩阵`；`事件契约/关键事件表` 中 `AiHighRiskDetectedEvent` 和 `NotificationRequestedEvent`；`WebSocket 通知设计` 中 `NotificationRequestedPayload` 最小示例与通知触发矩阵的“AI 高风险提醒”“病案可归档/已归档”行。
- **严重程度**：严重
- **改进建议**：统一所有显式 `NotificationRequestedEvent` 的 `dedupeKey` 生成规则。事件来源通知使用 `{sourceEventId}:{notificationType}`，动作来源通知使用 `{sourceService}:{sourceActionId或sourceCommandId}:{notificationType}`；target 仅由 `notification-service` 在投递展开时附加，不进入生产方 `dedupeKey`。同步更新相关矩阵、关键事件表、P0 脚本断言和契约测试样例。

- **问题描述**：门诊 AI 辅助诊断和医嘱建议的流式接口字段弱于全局流式契约，未完整给出可恢复、可取消、可查询状态和 final 的字段与业务读取契约。
- **所在位置**：`挂号、门诊、医嘱与处置 API` 中 `POST /api/outpatient/visits/{visitCaseId}/ai-diagnosis` 与 `POST /api/outpatient/visits/{visitCaseId}/ai-order-suggestions`；`AI 流式、Prompt 与 RAG API`；`AI 流式场景绑定` 和 `AI 场景入口矩阵` 中辅助诊断、医嘱建议两行。
- **严重程度**：一般
- **改进建议**：补齐两个门诊 AI 入口的流式响应字段，包括 `aiStreamSessionId`、`sseUrl`、`streamAccessToken`、`streamStatusUrl`、`finalResultUrl`、`suggestionId` 或 `suggestionDraftId`、`reviewStatus/generationStatus`、`availableActions`。明确 final 完成后写回的建议草稿类型、重复 final 和解析失败处理，以及前端恢复时调用的业务详情接口。

- **问题描述**：最终完整交付验收矩阵没有显式覆盖“所有声明流式场景”的验收闭包，导致部分声明支持流式的场景缺少取消、补拉、状态查询、final 查询和业务 final 写回的最终验收约束。
- **所在位置**：`P0 验收矩阵` 的“AI 流式通用能力”；`AI 流式场景绑定`；`AI 场景入口矩阵`；`最终完整交付验收矩阵`。
- **严重程度**：一般
- **改进建议**：在最终完整交付验收矩阵中新增“AI 流式全场景闭包”项，列出所有需要最终验收的流式场景及最低断言，包括创建响应字段完整、SSE 收到 `final/done`、取消幂等、断线后按 sequence 补拉、状态和 final 查询可用、业务服务完成 final 写回、前端可从业务详情恢复结果。
