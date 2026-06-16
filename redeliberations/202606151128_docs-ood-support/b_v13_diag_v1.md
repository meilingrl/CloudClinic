# 质量审查报告

## 问题 1：未支付退号的收费单取消仍存在两条默认路径，跨服务写入边界不唯一

- 问题描述：文档已明确挂号收费单创建不再由 `RegistrationCreatedEvent` 异步触发，但未支付退号时仍同时保留“registration-service 通过 service token 同步调用 billing-service 取消收费单”和“billing-service 消费 RegistrationCancelledEvent 后取消收费单”两种路径。关键事件表也把 `RegistrationCancelledEvent` 的 consumer 设为 `billing-service`，并说明未支付取消可触发或确认收费单取消。这会让实现方无法判断收费单取消事实到底由同步命令完成，还是由退号事件异步完成；如果两者同时实现，可能出现取消请求和事件消费并发、错误死信、重复发布 `ChargeBillCancelledEvent` 或前端状态短暂不一致。
- 所在位置：关键行为契约“挂号、收费与候诊”中退号说明；“挂号、门诊、医嘱与处置 API”中 `POST /api/registrations/{registrationId}/cancel-requests`；事件契约关键事件表中的 `RegistrationCancelledEvent` 与 `ChargeBillCancelledEvent`。
- 严重程度：严重。
- 改进建议：固定未支付退号的唯一默认路径。例如规定 `registration-service` 同步调用 `billing-service` 的“取消未支付收费单”命令，成功后再发布 `RegistrationCancelledEvent`，且 `billing-service` 不消费该事件做写操作；或者规定退号只发布事件、前端进入取消处理中，待 `ChargeBillCancelledEvent` 回写后闭合。无论选择哪种，都需要同步修改退号 API 响应语义、事件 consumer、幂等键、失败补偿和 `ChargeBillCancelledEvent` 触发点。

## 问题 2：AI 流式会话由业务服务创建但前端直连 ai-service，授权与所有权校验仍不够可编码

- 问题描述：预问诊分诊和 AI 排班均要求业务服务先创建业务对象，再返回 `/api/ai/stream-sessions/{id}/events` 供前端直连；同时 `streamAccessToken` 被标为“可选”。但文档没有明确当没有 `streamAccessToken` 时，`ai-service` 如何用普通 JWT 判断调用者是否有权读取由 `patient-service` 或 `catalog-service` 创建的流式会话，也没有定义 `AiStreamSession.owner`、业务对象授权快照、服务间授权委托或网关校验规则。实现方可能只能在 `ai-service` 中反查业务服务，或错误地放宽为“登录即可读 sessionId”，前者增加跨服务强耦合，后者存在越权风险。
- 所在位置：“AI 能力与 Spring AI”中 `AiStreamSession`；“患者资料与预问诊 API”中分诊流式返回；“AI 排班 API”中 `POST /api/catalog/schedule-suggestions`；“AI 流式、Prompt 与 RAG API”中 `POST /api/ai/stream-sessions` 和 `GET /api/ai/stream-sessions/{id}/events`。
- 严重程度：严重。
- 改进建议：将流式会话访问授权做成明确契约。建议固定 `streamAccessToken` 为流式直连必返字段，包含 sessionId、ownerAccountId、scene、businessObjectType、businessObjectId、expiresAt 和只读 scope，由 `ai-service` 或网关校验；若不使用专用 token，则必须定义 `AiStreamSession.ownerAccountId/ownerRole/createdByService` 字段、业务服务创建时传入的授权快照，以及 `ai-service` 校验患者本人、管理员、医生/医技授权和服务 token 的具体规则。

## 问题 3：退号人工处理分支缺少闭合接口和最终状态规则

- 问题描述：文档说明已接诊、已进入 `IN_VISIT` 或已产生后续医嘱的挂号不能自动取消，只能进入 `MANUAL_REVIEW_REQUIRED` 并由管理员写入处理结论；唯一状态枚举也把 `MANUAL_REVIEW_REQUIRED` 作为非终态。但 API 契约没有提供挂号人工处理详情、处理结论提交、恢复原状态或最终取消/不可取消的接口，也没有说明人工闭合后是否发布 `RegistrationCancelledEvent`、是否影响 `QueueTicket`、是否允许病案归档或仅作为 warning。这样实现方无法完成从申请到最终状态闭合的编码。
- 所在位置：“挂号、收费与候诊”退号说明；`POST /api/registrations/{registrationId}/cancel-requests` 和 `GET /api/registrations/{registrationId}`；“唯一状态枚举表”和 `Registration` 跨服务事实源状态表。
- 严重程度：一般。
- 改进建议：补充挂号退号人工处理模型与接口，例如 `POST /api/registrations/{registrationId}/cancel-manual-reviews/{id}/resolve` 或同等接口，定义结论枚举、操作者、原因、财务引用、是否取消挂号、是否恢复候诊/就诊状态、是否允许归档、发布事件和错误码。状态机中应列明 `MANUAL_REVIEW_REQUIRED -> CANCELLED/PAID/QUEUED/VISITING/COMPLETED` 等允许转移，以及病案归档对该分支的 blocking/warning 规则。

## 问题 4：日结调整领域字段与 API 契约不一致，锁定后差异调整难以实现

- 问题描述：领域模型把 `SettlementAdjustment` 设计为包含 `sourceSettlementId`、`effectiveSettlementId`、`businessDate` 和 `adjustmentApplyMode`，用于表达锁定前回写、锁定后进入下一未锁定日结或仅审计等规则；关键事件表也要求事件 payload 携带这些字段。但创建和确认调整的 API 仍只围绕 `settlementId`、金额、方向和来源引用设计，响应也只返回 `settlementId`，没有让调用方指定或看到 `sourceSettlementId/effectiveSettlementId/businessDate/adjustmentApplyMode`。这会导致收费员工作台、导出 DTO 和事件消费者无法稳定判断调整应计入哪个日结。
- 所在位置：“处方、收费、发票、日结与药房”中 `SettlementAdjustment`；“发票与日结 API”中的 `POST /api/billing/settlements/{id}/adjustments` 与 `POST /api/billing/settlement-adjustments/{adjustmentId}/confirm`；事件契约中的 `SettlementAdjustmentConfirmedEvent`。
- 严重程度：一般。
- 改进建议：补齐调整创建/确认 DTO。创建请求应明确 `sourceSettlementId`、`businessDate`、`adjustmentApplyMode`、可选 `effectiveSettlementId` 或由服务端返回的计算结果；确认响应应返回上述字段、是否已参与汇总、目标日结状态和后续动作。事件 payload、日结详情和导出明细需使用同一字段口径。

## 问题 5：影像 AI 分析的流式 completion 绑定方式仍依赖模糊的“场景归属业务服务”

- 问题描述：影像分析流式模式要求 final 中的 overlay 由 `medical-tech-service` 写回 `ImageAiAnalysisRecord`，但 `AiStreamCompletedEvent` 在关键事件表中的消费者写成“场景归属业务服务”，没有列出具体路由字段、订阅方、幂等写回键和失败重试策略。由于同一个事件还服务病历、排班、分诊等多个场景，缺少明确 consumer 规则会让各业务服务无法判断自己是否应消费某个 completion，也无法可靠处理 overlay final 解析失败、重复 final、业务记录缺失或 analysisId 与 sessionId 绑定缺失的情况。
- 所在位置：“检查、检验、AI 初步报告与影像分析”中影像 AI 分析流式说明；“AI 流式场景绑定”；事件契约关键事件表中的 `AiStreamCompletedEvent`。
- 严重程度：一般。
- 改进建议：为 `AiStreamCompletedEvent` 增加按场景的消费者矩阵。至少明确 `IMAGE_ANALYSIS` 由 `medical-tech-service` 消费，payload 必须包含 `analysisId` 或通过 `businessObjectType=IMAGE_ATTACHMENT + sessionId` 可唯一查询到 `ImageAiAnalysisRecord`；写回幂等键、重复 completion 处理、记录缺失重试/死信、overlay 解析失败状态和通知副作用也应写入事件契约。
