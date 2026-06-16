根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. **处方 AI 审核声明支持流式，但业务 API 契约仍只定义了非流式返回**
   - 所在位置：`AI 流式场景绑定` 与 `AI 场景入口矩阵` 中处方审核相关行；`处方、收费、药房、病历 API` 中 `POST /api/prescriptions/{id}/ai-review`；`AiStreamCompletedEvent` 关键事件表中虽列出 `PRESCRIPTION_REVIEW` consumer，但缺少处方审核 final 写回业务键和审核记录落库契约。
   - 严重程度：严重
   - 改进建议：为处方审核补齐双模式契约。请求中加入 `streamMode/clientRequestId` 等字段；流式响应返回 `aiStreamSessionId/sseUrl/streamAccessToken/streamStatusUrl/finalResultUrl/reviewStatus=GENERATING`；定义 `AiStreamCompletedEvent(scene=PRESCRIPTION_REVIEW)` 的 payload 必填字段，例如 `prescriptionId`、`reviewRecordId` 或可唯一反查的业务键；明确 final 写回为 `PrescriptionAiReviewRecord` 的状态转换、解析失败状态、医生确认前置、高风险通知触发、幂等键和前端恢复规则。

2. **事件覆盖矩阵与通知触发矩阵未完全闭合，部分标记为“通知投递=是”的事件没有通知生成规则**
   - 所在位置：`事件目录覆盖矩阵` 中 `TreatmentExecutionRecordCorrectedEvent`、`PrescriptionRefundCompletedEvent` 等行；`关键事件表` 对应事件 consumer；`WebSocket 通知设计 / 通知触发矩阵`。
   - 严重程度：一般
   - 改进建议：逐项核对所有“通知投递=是”的事件。对确实需要通知的事件，在通知触发矩阵补齐通知类型、目标用户/角色、幂等键、落表字段、WebSocket 和 REST 补拉字段；对不需要独立通知的事件，将覆盖矩阵改为“否”或在矩阵中明确其被哪条通知合并覆盖，并同步调整关键事件表 consumer。

3. **处置任务完成接口与状态机前置条件不一致，P0 处置链路实现路径不够直接**
   - 所在位置：`挂号、门诊、医嘱与处置 API` 中处置任务 `accept/complete` 行；`医技与处置状态动作补充 API` 中 `POST /api/treatment/tasks/{taskId}/start`；`核心状态机` 中 `TreatmentExecutionTask` 行；`P0 验收矩阵` 和 `最小验收脚本` 的处置链路描述。
   - 严重程度：一般
   - 改进建议：在处置任务 API 表和 P0 脚本中明确处置最短路径是 `accept -> start -> complete`，或者显式设计 `complete` 支持自动接收/开始并列出状态转换、副作用和审计字段。若坚持三步状态机，应在 `complete` 行补充前置 `IN_PROGRESS`、前序必调接口、相关错误码和前端按钮可用状态。

## 历史迭代回顾

- 已解决的问题：第 25 轮反馈中的退药退款建单唯一路径、检查/检验 AI 初步报告流式双模式、支付发票响应、阶段服务骨架与 P0/最终验收口径，在第 26 轮审查中未再作为主要问题出现，说明上一轮产出已有较明确回应。本轮修改时应避免回退这些已收敛口径。
- 持续存在的问题：通知投递闭合问题在第 20 轮、第 23 轮和第 26 轮反复出现，需重点处理。应以“通知触发矩阵是唯一通知生成清单”为约束，逐项核对事件覆盖矩阵、关键事件表 consumer、通知触发矩阵、REST 补拉和未读数语义，消除所有“通知投递=是但无触发规则”的残留项。
- 新发现的问题：处方 AI 审核流式双模式契约在本轮被明确指出仍缺业务 API 级请求/响应、SSE 会话、final 写回和审核记录落库规则；处置任务最短执行路径在本轮被明确指出未在主 API 与 P0 脚本中直连表达。这两个问题应作为本轮新增修订重点，和既有 AI 流式、状态机、P0 验收章节保持一致。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v26_copy_from_v25.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
