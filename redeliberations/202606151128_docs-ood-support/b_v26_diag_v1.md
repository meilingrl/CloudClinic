# OOD 设计质量审查报告（第 26 轮）

## 发现的问题

### 1. 处方 AI 审核声明支持流式，但业务 API 契约仍只定义了非流式返回

- 问题描述：需求要求 AI 流式响应覆盖病历生成、预问诊、辅助诊断、检查/检验建议或处方审核等场景。待审文档在 AI 流式场景绑定和 AI 场景入口矩阵中把处方审核标为支持流式，但 `POST /api/prescriptions/{id}/ai-review` 的最小 API 契约没有 `streamMode`、`clientRequestId`、`sessionId/aiStreamSessionId`、`sseUrl`、`streamAccessToken`、`streamStatusUrl`、`finalResultUrl`、流式 final 写回规则、取消/补拉恢复规则，也没有说明流式完成后如何生成或更新处方 AI 审核记录。下游前端和 `prescription-service` 无法按该接口直接实现处方审核流式体验，只能实现非流式审核，和文档自身的流式能力矩阵不一致。
- 所在位置：`AI 流式场景绑定` 与 `AI 场景入口矩阵` 中处方审核相关行；`处方、收费、药房、病历 API` 中 `POST /api/prescriptions/{id}/ai-review`；`AiStreamCompletedEvent` 关键事件表中虽列出 `PRESCRIPTION_REVIEW` consumer，但缺少处方审核 final 写回业务键和审核记录落库契约。
- 严重程度：严重
- 改进建议：为处方审核补齐双模式契约。请求中加入 `streamMode/clientRequestId` 等字段；流式响应返回 `aiStreamSessionId/sseUrl/streamAccessToken/streamStatusUrl/finalResultUrl/reviewStatus=GENERATING`；定义 `AiStreamCompletedEvent(scene=PRESCRIPTION_REVIEW)` 的 payload 必填字段，例如 `prescriptionId`、`reviewRecordId` 或可唯一反查的业务键；明确 final 写回为 `PrescriptionAiReviewRecord` 的状态转换、解析失败状态、医生确认前置、高风险通知触发、幂等键和前端恢复规则。

### 2. 事件覆盖矩阵与通知触发矩阵未完全闭合，部分标记为“通知投递=是”的事件没有通知生成规则

- 问题描述：文档规定通知触发矩阵是唯一通知生成清单，并要求事件覆盖矩阵中“通知投递=是”的事件必须在通知触发矩阵逐项出现，或说明被合并覆盖/仅读模型。但事件覆盖矩阵把 `TreatmentExecutionRecordCorrectedEvent`、`PrescriptionRefundCompletedEvent` 等事件标记为通知投递“是”，关键事件表也把 `notification-service` 列为 consumer；通知触发矩阵却没有为这些事件定义通知类型、目标计算、幂等键、落表字段，也没有说明被哪一类通知合并覆盖。实现时 `notification-service` 无法确定这些事件是否需要生成 `NotificationRecord/NotificationDelivery`，以及是否影响未读数和 REST 补拉。
- 所在位置：`事件目录覆盖矩阵` 中 `TreatmentExecutionRecordCorrectedEvent`、`PrescriptionRefundCompletedEvent` 等行；`关键事件表` 对应事件 consumer；`WebSocket 通知设计 / 通知触发矩阵`。
- 严重程度：一般
- 改进建议：逐项核对所有“通知投递=是”的事件。对确实需要通知的事件，在通知触发矩阵补齐通知类型、目标用户/角色、幂等键、落表字段、WebSocket 和 REST 补拉字段；对不需要独立通知的事件，将覆盖矩阵改为“否”或在矩阵中明确其被哪条通知合并覆盖，并同步调整关键事件表 consumer。

### 3. 处置任务完成接口与状态机前置条件不一致，P0 处置链路实现路径不够直接

- 问题描述：状态机将 `TreatmentExecutionTask` 定义为 `PENDING -> ACCEPTED -> IN_PROGRESS -> COMPLETED`，并且补充 API 中提供了 `POST /api/treatment/tasks/{taskId}/start`，前置状态为 `ACCEPTED`。但主处置 API 表中的 `POST /api/treatment/tasks/{taskId}/complete` 只列出 `TASK_NOT_IN_PROGRESS` 错误，没有在同一接口契约中明确必须先调用 `accept` 和 `start`，也没有说明是否允许 `complete` 自动完成接收/开始。P0 脚本又只描述“处置任务创建/完成”，容易让实现者直接从待办调用完成接口，导致状态机和 API 用例脚本不一致。
- 所在位置：`挂号、门诊、医嘱与处置 API` 中处置任务 `accept/complete` 行；`医技与处置状态动作补充 API` 中 `POST /api/treatment/tasks/{taskId}/start`；`核心状态机` 中 `TreatmentExecutionTask` 行；`P0 验收矩阵` 和 `最小验收脚本` 的处置链路描述。
- 严重程度：一般
- 改进建议：在处置任务 API 表和 P0 脚本中明确处置最短路径是 `accept -> start -> complete`，或者显式设计 `complete` 支持自动接收/开始并列出状态转换、副作用和审计字段。若坚持三步状态机，应在 `complete` 行补充前置 `IN_PROGRESS`、前序必调接口、相关错误码和前端按钮可用状态。
