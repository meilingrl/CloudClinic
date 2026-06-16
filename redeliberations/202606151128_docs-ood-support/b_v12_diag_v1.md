# OOD 设计质量审查报告（第 12 轮）

## 发现的问题

### 1. AI 排班流式生成的行为契约与 API 响应字段不一致

- 问题描述：文档在“AI 医生排班”行为说明中要求流式模式下先创建 `ScheduleSuggestionDraft(GENERATING)`，再创建 AI 流式会话，并立即返回 `draftId`、`streamSessionId` 和 `aiRecordId`，管理端据此连接 SSE、刷新页面后补拉进度。但“AI 排班 API”里的 `POST /api/catalog/schedule-suggestions` 响应只列出 `draftId`、`status`、`aiRecordId`、`itemCount`、`conflictSummary`，没有 `streamSessionId`、`sseUrl`、`streamAccessToken`、`generationStatus` 或 `readonly/availableActions` 等恢复和订阅所需字段。这样前端无法仅依据该接口完成流式订阅、断线恢复和生成进度展示，实际编码时必须自行推断或额外查询。
- 所在位置：`a_v12_copy_from_v11.md` 的“AI 医生排班”行为契约；“AI 排班 API”中 `POST /api/catalog/schedule-suggestions`。
- 严重程度：一般
- 改进建议：同步修正 `POST /api/catalog/schedule-suggestions` 的响应 DTO。流式模式至少返回 `draftId`、`status/generationStatus`、`aiRecordId`、`streamSessionId`、`sseUrl`、`streamAccessToken` 可选、`draftVersion`、`readonly`、`availableActions`；非流式模式也应明确 `streamSessionId` 为空、明细生成完成或失败状态。并说明前端何时直接连接 SSE、何时通过详情接口恢复。

### 2. 患者预问诊分诊流式接口复用了 `sessionId` 字段，AI 流式会话与预问诊会话标识容易混淆

- 问题描述：`POST /api/patient/pre-consultations/{sessionId}/triage` 的流式响应写为返回 `sessionId`、`aiRecordId`、`sseUrl`。该接口路径中的 `sessionId` 已经表示 `PreConsultationSession`，而 AI 流式通用接口使用的是 `AiStreamSession.sessionId`，SSE URL 又要求 `/api/ai/stream-sessions/{id}/events`。当前字段命名没有明确返回的是预问诊会话 id 还是 AI 流式会话 id，也没有列出 `streamAccessToken`、`lastSequence`、最终结果查询入口。下游前端和 patient-service 编排实现容易把业务会话 id 当作流式会话 id 使用，导致 SSE 订阅路径、补拉和取消接口无法稳定编码。
- 所在位置：`a_v12_copy_from_v11.md` 的“患者资料与预问诊 API”中 `POST /api/patient/pre-consultations/{sessionId}/triage`；“AI 流式、Prompt 与 RAG API”中 `/api/ai/stream-sessions` 与 SSE 规则。
- 严重程度：一般
- 改进建议：将分诊流式响应字段拆清楚，例如 `preConsultationSessionId`、`aiStreamSessionId`、`aiRecordId`、`sseUrl`、`streamAccessToken` 可选、`finalResultUrl` 或 `streamStatusUrl`。同时明确 patient-service 是返回 ai-service 创建的流式会话信息，还是由 patient-service 提供代理 SSE 入口；两种方案只能固定一种默认实现。

### 3. 挂号退号从申请到最终取消的闭环仍不够可编码

- 问题描述：文档为挂号提供了 `POST /api/registrations/{registrationId}/cancel-requests`，响应状态为 `CANCEL_REQUESTED`，并说明未支付直接取消、已支付发起退款；事件表也定义了 `RegistrationCancelledEvent`。但 API 契约没有说明未支付直接取消时是否同步发布 `RegistrationCancelledEvent`、是否调用或等待 `ChargeBillCancelledEvent`；已支付退款成功后，也没有固定由哪个 consumer 在消费 `RefundSucceededEvent(businessType=REGISTRATION)` 时把 `Registration.status` 推进到 `CANCELLED`、取消 `QueueTicket`、发布 `RegistrationCancelledEvent` 和 `QueueChangedEvent`。目前行为说明只笼统说“退款成功后取消候诊票并发布队列变化事件”，缺少唯一写入点、幂等键、失败重试和冲突错误码。实现者仍需要自行补全退号成功、退款驳回、退款失败重试和已接诊人工处理后的状态闭合。
- 所在位置：`a_v12_copy_from_v11.md` 的“挂号、收费与候诊”；“挂号、门诊、医嘱与处置 API”中 `POST /api/registrations/{registrationId}/cancel-requests`；“核心状态机”中 `Registration`；“事件契约/关键事件表”中 `RegistrationCancelledEvent`、`RefundSucceededEvent`、`QueueChangedEvent`。
- 严重程度：严重
- 改进建议：补充退号 Saga 的默认路径和接口/事件副作用。建议明确：未支付退号由 `registration-service` 本地事务写 `Registration=CANCELLED` 并发布 `RegistrationCancelledEvent`，若已创建未支付收费单则通过命令或事件取消收费单；已支付退号由 `billing-service` 发布 `RefundSucceededEvent(REGISTRATION)` 后，`registration-service` 幂等推进 `Registration=CANCELLED`、`QueueTicket=CANCELLED`，再发布 `RegistrationCancelledEvent` 和 `QueueChangedEvent`。同时补充退款驳回、退款失败、已接诊人工处理的状态、查询字段和错误码。

### 4. `ScheduleSuggestionAppliedEvent` 消费方包含 `medical-record-service`，但缺少业务理由和读模型用途

- 问题描述：关键事件表中 `ScheduleSuggestionAppliedEvent` 的 consumers 包含 `registration-service`、`notification-service`、`medical-record-service`。排班草案应用属于目录和号源刷新事实，前文服务职责、病案归档资料清单和病案资料来源策略都没有说明病案服务需要消费排班应用事件。这个消费者关系没有对应读模型字段、归档资料项或业务副作用，容易让实现者误建无用订阅，增加微服务联调和死信治理负担。若该消费关系是为了质量统计或审计，也未定义数据归属和查询用途。
- 所在位置：`a_v12_copy_from_v11.md` 的“事件契约/关键事件表”中 `ScheduleSuggestionAppliedEvent`；“病案归档资料清单”；“病案归档资料来源策略”。
- 严重程度：一般
- 改进建议：若病案归档不依赖排班草案应用，应从 `ScheduleSuggestionAppliedEvent` consumers 中移除 `medical-record-service`，只保留 `registration-service` 和 `notification-service` 等实际消费者。若确实需要病案或质量统计消费，应补充消费目的、读模型字段、失败是否 blocking/warning、重放规则和对应查询入口。

## 整体判断

本版 OOD 已经把微服务作为实际落地架构，并覆盖 Spring AI、RAG、流式响应、WebSocket、影像 AI、AI 排班、Prompt 模板、费用/发票/日结、处置、处方模板和病案归档等必做范围。主要剩余风险不是主架构方向，而是少数长流程的接口响应与行为说明不一致、异常分支闭环不够明确。上述问题修正后，文档对后续编码实现的指导性会更稳定。
