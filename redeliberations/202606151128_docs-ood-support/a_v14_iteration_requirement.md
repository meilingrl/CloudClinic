根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B质询报告结论为 LOCATED，当前质量审查报告中的 5 个问题均应视为可信反馈并优先修复。

1. **未支付退号的收费单取消仍存在两条默认路径，跨服务写入边界不唯一**
   - 所在位置：关键行为契约“挂号、收费与候诊”中退号说明；“挂号、门诊、医嘱与处置 API”中 `POST /api/registrations/{registrationId}/cancel-requests`；事件契约关键事件表中的 `RegistrationCancelledEvent` 与 `ChargeBillCancelledEvent`。
   - 严重程度：严重。
   - 改进建议：固定未支付退号的唯一默认路径。建议选择一种并在全文保持一致：
     - 由 `registration-service` 同步调用 `billing-service` 的取消未支付收费单命令，成功后再发布 `RegistrationCancelledEvent`，且 `billing-service` 不消费该事件执行收费单取消写操作；
     - 或退号只发布事件、前端进入取消处理中，待 `ChargeBillCancelledEvent` 回写后闭合。
     无论选择哪种，都需要同步修改退号 API 响应语义、事件 consumer、幂等键、失败补偿和 `ChargeBillCancelledEvent` 触发点。

2. **AI 流式会话由业务服务创建但前端直连 `ai-service`，授权与所有权校验仍不够可编码**
   - 所在位置：“AI 能力与 Spring AI”中 `AiStreamSession`；“患者资料与预问诊 API”中分诊流式返回；“AI 排班 API”中 `POST /api/catalog/schedule-suggestions`；“AI 流式、Prompt 与 RAG API”中 `POST /api/ai/stream-sessions` 和 `GET /api/ai/stream-sessions/{id}/events`。
   - 严重程度：严重。
   - 改进建议：将流式会话访问授权做成明确契约。建议固定 `streamAccessToken` 为流式直连必返字段，包含 `sessionId`、`ownerAccountId`、`scene`、`businessObjectType`、`businessObjectId`、`expiresAt` 和只读 scope，由 `ai-service` 或网关校验；若不使用专用 token，则必须定义 `AiStreamSession.ownerAccountId/ownerRole/createdByService` 字段、业务服务创建时传入的授权快照，以及 `ai-service` 校验患者本人、管理员、医生/医技授权和服务 token 的具体规则。

3. **退号人工处理分支缺少闭合接口和最终状态规则**
   - 所在位置：“挂号、收费与候诊”退号说明；`POST /api/registrations/{registrationId}/cancel-requests` 和 `GET /api/registrations/{registrationId}`；“唯一状态枚举表”和 `Registration` 跨服务事实源状态表。
   - 严重程度：一般。
   - 改进建议：补充挂号退号人工处理模型与接口，例如 `POST /api/registrations/{registrationId}/cancel-manual-reviews/{id}/resolve` 或同等接口，定义结论枚举、操作者、原因、财务引用、是否取消挂号、是否恢复候诊/就诊状态、是否允许归档、发布事件和错误码。状态机中应列明 `MANUAL_REVIEW_REQUIRED -> CANCELLED/PAID/QUEUED/VISITING/COMPLETED` 等允许转移，以及病案归档对该分支的 blocking/warning 规则。

4. **日结调整领域字段与 API 契约不一致，锁定后差异调整难以实现**
   - 所在位置：“处方、收费、发票、日结与药房”中 `SettlementAdjustment`；“发票与日结 API”中的 `POST /api/billing/settlements/{id}/adjustments` 与 `POST /api/billing/settlement-adjustments/{adjustmentId}/confirm`；事件契约中的 `SettlementAdjustmentConfirmedEvent`。
   - 严重程度：一般。
   - 改进建议：补齐调整创建/确认 DTO。创建请求应明确 `sourceSettlementId`、`businessDate`、`adjustmentApplyMode`、可选 `effectiveSettlementId` 或由服务端返回的计算结果；确认响应应返回上述字段、是否已参与汇总、目标日结状态和后续动作。事件 payload、日结详情和导出明细需使用同一字段口径。

5. **影像 AI 分析的流式 completion 绑定方式仍依赖模糊的“场景归属业务服务”**
   - 所在位置：“检查、检验、AI 初步报告与影像分析”中影像 AI 分析流式说明；“AI 流式场景绑定”；事件契约关键事件表中的 `AiStreamCompletedEvent`。
   - 严重程度：一般。
   - 改进建议：为 `AiStreamCompletedEvent` 增加按场景的消费者矩阵。至少明确 `IMAGE_ANALYSIS` 由 `medical-tech-service` 消费，payload 必须包含 `analysisId` 或通过 `businessObjectType=IMAGE_ATTACHMENT + sessionId` 可唯一查询到 `ImageAiAnalysisRecord`；写回幂等键、重复 completion 处理、记录缺失重试/死信、overlay 解析失败状态和通知副作用也应写入事件契约。

## 历史迭代回顾

- 已解决的问题：
  - 初期关于 Spring AI 替代旧 HTTP Client、WebSocket 通知、Prompt/RAG 工程化、微服务拆分说明、基础资料维护、收费/发票/日结主流程、医技复核、退药、病案归档资料来源、查询 API 矩阵、服务间鉴权默认方案、网关代理路径、AI 排班草案查询与恢复等问题，当前反馈未再提及，可视为已经基本收敛。
  - 第 11 轮指出的挂号收费单创建路径同步/异步矛盾，当前反馈已不再指出创建路径问题，但未支付退号取消收费单路径仍保留类似的“双路径”风险，需要在退号分支中彻底消除。
  - 第 12 轮指出的 AI 排班流式字段、预问诊分诊 sessionId 混淆、`ScheduleSuggestionAppliedEvent` 消费方问题，当前反馈未再提及，可视为本轮无需重复处理。

- 持续存在的问题：
  - 事件目录、状态机、API 副作用和关键事件表的一致性从第 5、6、9、11 轮持续出现。本轮仍以 `RegistrationCancelledEvent`、`ChargeBillCancelledEvent`、`AiStreamCompletedEvent` 为具体表现，修复时必须同步核对 producer、consumer、payload、幂等键、失败处理和状态机副作用。
  - 退号流程从第 12 轮开始被指出“闭环不够可编码”，第 13 轮进一步定位到未支付退号双路径和人工处理闭合缺口。本轮应重点把未支付、已支付、已接诊/已产生后续医嘱人工处理三个分支分别闭合。
  - 日结调整规则从第 9 轮“来源日结/生效日结/业务日期/应用模式语义冲突”延续到第 13 轮“领域字段与 API 契约不一致”。本轮应统一领域模型、API、事件、日结详情和导出明细字段口径。
  - AI 流式场景绑定从第 3、5、11、12 轮持续出现。本轮需同时解决两个剩余细节：直连 `ai-service` 的访问授权，以及 `AiStreamCompletedEvent` 按场景写回的消费者矩阵。

- 新发现的问题：
  - `streamAccessToken` 被标为可选时，业务服务创建 AI 流式会话而前端直连 `ai-service` 的授权委托模型不完整，存在越权读取或跨服务反查耦合风险。
  - 挂号退号进入 `MANUAL_REVIEW_REQUIRED` 后缺少处理详情、处理结论提交、恢复原状态或最终取消/不可取消的接口与归档规则。
  - 影像 AI 分析的流式 completion 未明确 `IMAGE_ANALYSIS` 具体 consumer、绑定字段和 overlay 写回失败策略。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v13_copy_from_v12.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
