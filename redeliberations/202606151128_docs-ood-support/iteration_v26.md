# 再审议判定报告（v26）

## 判定结果

RETRY

## 判定理由

组件B诊断报告列出 1 个严重问题和 2 个一般问题；组件B质询报告结论为 LOCATED，且实际轮次 1 小于最大轮次 12，表示审查问题已提前被确认，并非循环耗尽后仍无法定位。根据判定标准，审查报告包含严重或一般等级的问题时，应判定为 RETRY。

## 需要解决的问题（仅 RETRY 时存在）

- **问题描述**：处方 AI 审核在 AI 流式场景绑定和 AI 场景入口矩阵中被声明支持流式，但业务 API 契约仍只定义非流式返回，缺少流式请求、SSE 会话、final 写回、取消与恢复等契约，且缺少处方审核记录落库规则。
- **所在位置**：`AI 流式场景绑定` 与 `AI 场景入口矩阵` 中处方审核相关行；`处方、收费、药房、病历 API` 中 `POST /api/prescriptions/{id}/ai-review`；`AiStreamCompletedEvent` 关键事件表中 `PRESCRIPTION_REVIEW` 相关 consumer 与 final 写回定义。
- **严重程度**：严重
- **改进建议**：为处方审核补齐双模式契约，明确流式请求与响应字段、`AiStreamCompletedEvent(scene=PRESCRIPTION_REVIEW)` payload 必填业务键、`PrescriptionAiReviewRecord` 状态转换、解析失败处理、医生确认前置、高风险通知、幂等键和前端恢复规则。

- **问题描述**：事件覆盖矩阵和通知触发矩阵未完全闭合，部分标记为“通知投递=是”的事件没有对应通知生成规则或合并覆盖说明。
- **所在位置**：`事件目录覆盖矩阵` 中 `TreatmentExecutionRecordCorrectedEvent`、`PrescriptionRefundCompletedEvent` 等行；`关键事件表` 对应 consumer；`WebSocket 通知设计 / 通知触发矩阵`。
- **严重程度**：一般
- **改进建议**：逐项核对所有“通知投递=是”的事件。确需通知的事件应补齐通知类型、目标用户或角色、幂等键、落表字段、WebSocket 和 REST 补拉字段；不需独立通知的事件应将覆盖矩阵改为“否”或明确合并覆盖关系，并同步调整关键事件表 consumer。

- **问题描述**：处置任务完成接口、状态机前置条件和 P0 脚本表达不一致，P0 处置链路实现路径不够直接。
- **所在位置**：`挂号、门诊、医嘱与处置 API` 中处置任务 `accept/complete` 行；`医技与处置状态动作补充 API` 中 `POST /api/treatment/tasks/{taskId}/start`；`核心状态机` 中 `TreatmentExecutionTask` 行；`P0 验收矩阵` 和 `最小验收脚本` 的处置链路描述。
- **严重程度**：一般
- **改进建议**：在处置任务 API 表和 P0 脚本中明确最短路径为 `accept -> start -> complete`，或显式设计 `complete` 支持自动接收/开始并列出状态转换、副作用和审计字段。若坚持三步状态机，应在 `complete` 行补充前置状态 `IN_PROGRESS`、前序必调接口、相关错误码和前端按钮可用状态。
