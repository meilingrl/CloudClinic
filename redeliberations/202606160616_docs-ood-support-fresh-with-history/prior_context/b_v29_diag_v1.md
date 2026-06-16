# OOD 设计质量审查报告（第 29 轮）

## 问题 1：`NotificationRequestedEvent` 的幂等键模板仍存在多套口径

- 问题描述：文档已经为 `NotificationRequestedPayload` 建立了事件来源/动作来源 XOR 规则，并声明事件来源通知的默认 `dedupeKey` 为 `{sourceEventId}:{notificationType}`，动作来源通知的默认 `dedupeKey` 为 `{sourceService}:{sourceActionId/sourceCommandId}:{notificationType}`，且通知服务再按 `dedupeKey + target` 展开投递去重。但 AI 高风险与病案可归档提醒在不同章节仍使用不同模板：AI 高风险在负载示例中写为 `{sourceEventId}:AI_HIGH_RISK`，在高风险生产者矩阵和关键事件表中又写为 `aiRisk:{aiRecordId}:{riskLevel}:{target}`，通知触发矩阵中还写成 `sourceEventId + aiRecordId + riskLevel + target`；病案可归档提醒在负载示例中写为 `medical-record-service:{sourceActionId}:CASE_ARCHIVE_READY`，通知触发矩阵中又写成 `visitCaseId + sourceActionId/sourceCommandId + target + CASE_ARCHIVE_READY`。这些模板有的包含 target，有的不包含 target，与“通知服务再按 `dedupeKey + target` 去重”的总规则冲突。实现团队若分别按不同表编码，会导致同一通知重复落表、去重键不可预测，或契约测试只校验“有 dedupeKey”但无法校验具体值。
- 所在位置：`通知` 核心抽象中的 `NotificationRequestedPayload`；`处方、收费、发票、日结与药房 / AI 高风险通知生产者矩阵`；`事件契约/关键事件表` 中 `AiHighRiskDetectedEvent` 和 `NotificationRequestedEvent`；`WebSocket 通知设计` 中 `NotificationRequestedPayload` 最小示例与通知触发矩阵的“AI 高风险提醒”“病案可归档/已归档”行。
- 严重程度：高。
- 改进建议：把所有显式 `NotificationRequestedEvent` 的 `dedupeKey` 统一为一套可编码规则，并删除矩阵中的旧模板。建议固定为：事件来源通知一律 `dedupeKey={sourceEventId}:{notificationType}`，动作来源通知一律 `dedupeKey={sourceService}:{sourceActionId或sourceCommandId}:{notificationType}`；target 只由 `notification-service` 在投递展开时附加，不进入生产方 `dedupeKey`。同步更新 AI 高风险、病案可归档提醒、关键事件表、通知触发矩阵、P0 脚本断言和契约测试样例。

## 问题 2：门诊 AI 辅助诊断/医嘱建议的流式接口字段弱于全局流式契约

- 问题描述：全局流式契约要求业务流式创建响应返回可恢复、可取消、可查询 final 的会话信息，并且多个场景已统一使用 `aiStreamSessionId`、`sseUrl`、`streamAccessToken`、`streamStatusUrl` 和 `finalResultUrl`。但门诊 AI 辅助诊断与检查/检验/处置建议两个前端优先入口的流式响应只写了 `sessionId`、`aiRecordId`、`sseUrl`、`streamAccessToken`，没有同步给出 `aiStreamSessionId` 命名、状态查询 URL、最终结果 URL、完成后的建议草稿查询 URL或 final 写回后的业务读取契约。该缺口会影响医生端在页面刷新、SSE 断线或模型完成后恢复建议内容，也会让前端不知道应通过 AI final 查询接口、业务建议详情接口还是就诊概览读取最终建议。
- 所在位置：`挂号、门诊、医嘱与处置 API` 中 `POST /api/outpatient/visits/{visitCaseId}/ai-diagnosis` 与 `POST /api/outpatient/visits/{visitCaseId}/ai-order-suggestions`；`AI 流式、Prompt 与 RAG API`；`AI 流式场景绑定` 和 `AI 场景入口矩阵` 中辅助诊断、医嘱建议两行。
- 严重程度：中。
- 改进建议：将两个门诊 AI 入口的流式响应补齐到与处方审核、病历生成、医技 AI 报告等场景一致的字段集：`aiStreamSessionId`、`sseUrl`、`streamAccessToken`、`streamStatusUrl`、`finalResultUrl`、`suggestionId` 或 `suggestionDraftId`、`reviewStatus/generationStatus`、`availableActions`。同时明确 `AiStreamCompletedEvent(scene=DIAGNOSTIC_ASSIST/ORDER_SUGGESTION)` 由 `outpatient-service` 写回哪类建议草稿、重复 final 和解析失败如何处理、前端恢复时调用哪个业务详情接口。

## 问题 3：最终完整交付验收矩阵没有显式覆盖“所有声明流式场景”的验收闭包

- 问题描述：文档在 P0 验收矩阵中声明“完整交付覆盖取消、补拉、状态、final 和所有声明流式场景”，并在 AI 流式场景绑定中列出预问诊/分诊、辅助诊断、医嘱建议、处方审核、病历生成、检查初步报告、检验初步报告、影像 AI 分析和 AI 医生排班均支持流式或可流式。但最终完整交付验收矩阵只显式要求医技 AI 初步报告的双模式、影像 AI 的非流式或流式分析、AI 排班草案生成，以及 P0 主流程基线持续通过；没有单独验收预问诊/分诊、辅助诊断、医嘱建议、处方审核、病历生成等声明流式场景的取消、断线补拉、状态查询、final 查询和业务 final 写回。这会让“所有声明流式场景”停留在设计章节，缺少最终验收约束。
- 所在位置：`P0 验收矩阵` 的“AI 流式通用能力”；`AI 流式场景绑定`；`AI 场景入口矩阵`；`最终完整交付验收矩阵`。
- 严重程度：中。
- 改进建议：在最终完整交付验收矩阵中新增“AI 流式全场景闭包”项，逐项列出需要最终验收的流式场景及最低断言：创建响应字段完整、SSE 能收到 `final/done`、取消幂等、断线后可按 sequence 补拉、状态和 final 查询可用、业务服务完成 final 写回、前端可从业务详情恢复结果。若部分场景只要求 P0 以外验收，也应明确哪些场景必须双模式，哪些场景允许仅 mock 流式但仍需真实持久化会话和 final 写回。
