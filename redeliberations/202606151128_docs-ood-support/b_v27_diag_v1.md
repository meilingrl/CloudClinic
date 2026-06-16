# v27 质量审查报告

## 问题 1：核心收费同步命令被多处依赖，但缺少可编码 API 契约

- 问题描述：设计将挂号收费创建、未支付退号取消收费单、处方未支付撤回取消收费单都固定为服务间同步命令，并把这些命令作为避免双路径写入和保证 P0 主流程的关键机制。但“最小可编码 API 契约”中只定义了支付、退款、发票、收费单查询等接口，没有定义 `billing-service` 的“创建收费单”与“取消未支付收费单”服务间命令路径、请求 DTO、响应 DTO、幂等键、service scope、状态冲突错误码和事件副作用。实现者无法直接编码 `registration-service`、`outpatient-service`、`prescription-service` 到 `billing-service` 的核心写调用。
- 所在位置：`挂号 Saga`、`处方 Saga`、`挂号、收费与候诊`、`处方、模板、AI 审核、收费与药房` 多处要求同步调用 `billing-service`；`挂号、门诊、医嘱与处置 API`、`处方、收费、药房、病历 API` 和 `发票与日结 API` 未给出对应建单/取消命令；`ChargeBill` 状态机仅说明动作但没有绑定接口。
- 严重程度：严重
- 改进建议：补充 `billing-service` 服务间写 API，例如 `POST /internal/billing/charge-bills` 或受控 `/api/billing/charge-bills`、`POST /internal/billing/charge-bills/{id}/cancel-unpaid`。为挂号、检查、检验、处置、处方建费统一定义 `businessType/businessId/visitCaseId/patientId/itemSnapshots/amount/sourceService/sourceCommandId`、幂等键、金额冲突处理、返回 `chargeBillId/status/paymentUrl/createdEventId`；为未支付取消定义前置状态、取消原因、来源命令、返回 `chargeBillCancelStatus`、`ChargeBillCancelledEvent` 副作用和 `BILL_PAID/BILL_SETTLED/BILL_CANCELLED` 等错误码。同步更新 Feign scope、P0 脚本和关键事件表。

## 问题 2：P0 处方主链路与“处方确认必须绑定 AI 审核记录”的前置条件不一致

- 问题描述：领域抽象和处方确认接口要求处方确认前必须有当前处方版本匹配的 AI 审核记录，高风险还需要人工说明。但 P0 验收矩阵和最小验收脚本只写“处方确认、支付、发药”，没有要求在 P0 处方链路中先调用 `POST /api/prescriptions/{id}/ai-review`，也没有明确 P0 是否启用“允许降级并填写人工旁路原因”的配置。这样会导致 P0 脚本按设计执行到处方确认时缺少 `aiReviewRecordId` 前置，或者实现者为了跑通 P0 绕过处方 AI 审核要求。
- 所在位置：`Prescription` 核心抽象；`处方、模板、AI 审核、收费与药房`；`POST /api/prescriptions/{id}/confirm`；`P0 验收矩阵` 和 `最小验收脚本` 的处方链路描述。
- 严重程度：严重
- 改进建议：统一 P0 处方链路前置。建议将 P0 `处方与药房发药` 触发动作明确为“创建处方草稿 -> 调用非流式或 mock 流式 AI 审核并生成 `PrescriptionAiReviewRecord(READY_FOR_CONFIRM)` -> 医生确认处方 -> 支付 -> 发药”。若允许 P0 使用人工旁路，则必须定义配置项、请求字段、错误码、审计字段和病案/答辩说明，并确保这不削弱最终交付中处方 AI 审核必做的约束。

## 问题 3：`PrescriptionAiReviewRecord` 新增后缺少状态枚举与状态机闭合

- 问题描述：v27 新增了 `PrescriptionAiReviewRecord`，并在行为契约和 API 中使用 `GENERATING`、`READY_FOR_CONFIRM`、`PARSE_FAILED_REVIEWABLE`、`CANCELLED`、`FAILED_RETRYABLE` 等审核状态。但“唯一状态枚举表”和“跨服务事实源状态表”没有为该对象建立独立状态行，也没有完整列出允许动作、前置条件、终态、重复审核、处方明细变更后旧审核记录失效或 supersede 的规则。下游实现数据库枚举、前端筛选、确认接口前置校验和历史审核追溯时仍需自行推断。
- 所在位置：`PrescriptionAiReviewRecord` 核心抽象；`POST /api/prescriptions/{id}/ai-review`；`GET /api/prescriptions/{id}/ai-review-records`；`AiStreamCompletedEvent`；`唯一状态枚举表` 和 `跨服务事实源状态表` 缺少对应条目。
- 严重程度：一般
- 改进建议：在状态章节新增 `PrescriptionAiReviewRecord` 状态表。明确 `reviewStatus` 或 `status` 的唯一枚举、`parseStatus` 是否独立字段、从 `GENERATING` 到 `READY_FOR_CONFIRM/PARSE_FAILED_REVIEWABLE/FAILED_RETRYABLE/CANCELLED/SUPERSEDED` 的转换、处方版本变化时旧审核记录如何失效、医生确认后如何写 `doctorDecision/confirmedPrescriptionId`，以及确认接口接受哪些状态、哪些状态必须重新审核。

## 问题 4：影像 AI 分析记录的状态口径未纳入统一状态模型，且接口字段不足

- 问题描述：影像 AI 分析设计使用 `ImageAiAnalysisRecord(GENERATING)`、`READY_FOR_REVIEW`、`PARSE_FAILED_REVIEWABLE`、`DEGRADED_READY_FOR_REVIEW` 等状态或前置条件，但核心抽象没有定义该对象的完整状态枚举，“唯一状态枚举表”和“跨服务事实源状态表”也没有对应条目。影像分析 API 的流式响应只返回 `analysisId/sessionId/sseUrl/streamAccessToken/reviewStatus`，不像其他流式业务接口那样返回 `streamStatusUrl/finalResultUrl`；复核接口也没有明确 `reviewAction` 枚举、版本字段、overlay 调整后的状态与采纳到最终报告的映射。该能力属于最终完整交付必做项，当前契约仍不足以稳定实现影像分析页面、流式恢复、复核和归档快照。
- 所在位置：`ImageAiAnalysisRecord` 核心抽象；`检查、检验、AI 初步报告与影像分析`；`POST /api/medical-tech/images/{imageId}/analysis`；`POST /api/medical-tech/images/{imageId}/analysis/{analysisId}/review`；`AI 流式场景绑定`；`唯一状态枚举表`。
- 严重程度：一般
- 改进建议：补充 `ImageAiAnalysisRecord` 状态枚举和状态机，至少覆盖 `GENERATING`、`READY_FOR_REVIEW`、`PARSE_FAILED_REVIEWABLE`、`DEGRADED_READY_FOR_REVIEW`、`ADOPTED/MODIFIED_ADOPTED/REJECTED/SUPERSEDED` 或等价闭合状态。统一流式响应字段，补齐 `streamStatusUrl`、`finalResultUrl`、`overlayStatus`、`version`；复核接口明确 `reviewAction=ADOPT/MODIFY/REJECT`、`editedFinding`、`overlayAdjustment`、`reason`、`version`、`adoptedResultDraftId/adoptedToReport` 的语义和错误码，并同步前端 store、归档资料和通知子矩阵。
