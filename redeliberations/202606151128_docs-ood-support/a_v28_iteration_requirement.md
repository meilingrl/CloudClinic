根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

### 1. 核心收费同步命令缺少可编码 API 契约

- 问题描述：上一轮设计已将挂号收费创建、未支付退号取消收费单、处方未支付撤回取消收费单固定为服务间同步命令，并将其作为避免双路径写入、保证 P0 主流程一致性的关键机制。但最小可编码 API 契约中仍没有定义 `billing-service` 的创建收费单与取消未支付收费单命令路径、请求 DTO、响应 DTO、幂等键、service scope、状态冲突错误码和事件副作用。
- 严重程度：严重
- 改进建议：补充 `billing-service` 服务间写 API。建议至少定义 `POST /internal/billing/charge-bills` 与 `POST /internal/billing/charge-bills/{id}/cancel-unpaid` 或等价受控路径。创建收费单请求应覆盖 `businessType`、`businessId`、`visitCaseId`、`patientId`、`itemSnapshots`、`amount`、`sourceService`、`sourceCommandId`、幂等键、金额冲突处理；响应应覆盖 `chargeBillId`、`status`、`paymentUrl`、`createdEventId`。取消未支付收费单应定义前置状态、取消原因、来源命令、返回状态、`ChargeBillCancelledEvent` 副作用和 `BILL_PAID`、`BILL_SETTLED`、`BILL_CANCELLED` 等错误码。同步更新 Feign scope、P0 脚本、关键事件表和 `ChargeBill` 状态机动作绑定。

### 2. P0 处方主链路与处方确认 AI 审核前置条件不一致

- 问题描述：领域抽象和处方确认接口要求处方确认前必须存在与当前处方版本匹配的 AI 审核记录，高风险还需要人工说明。但 P0 验收矩阵和最小验收脚本仍只描述“处方确认、支付、发药”，没有要求在 P0 处方链路中先调用 `POST /api/prescriptions/{id}/ai-review`，也没有明确 P0 是否允许启用人工旁路。
- 严重程度：严重
- 改进建议：统一 P0 处方链路前置。建议将 P0 处方链路固定为“创建处方草稿 -> 调用非流式或 mock 流式 AI 审核并生成 `PrescriptionAiReviewRecord(READY_FOR_CONFIRM)` -> 医生确认处方 -> 支付 -> 发药”。若允许 P0 使用人工旁路，必须定义配置项、确认请求字段、错误码、审计字段和病案/答辩说明，并保证不削弱最终交付中处方 AI 审核必做的约束。

### 3. `PrescriptionAiReviewRecord` 缺少状态枚举与状态机闭合

- 问题描述：上一轮新增了 `PrescriptionAiReviewRecord`，并在行为契约和 API 中使用 `GENERATING`、`READY_FOR_CONFIRM`、`PARSE_FAILED_REVIEWABLE`、`CANCELLED`、`FAILED_RETRYABLE` 等状态，但唯一状态枚举表和跨服务事实源状态表未为该对象建立独立状态行，也没有完整定义允许动作、前置条件、终态、重复审核、处方明细变更后旧审核记录失效或 supersede 的规则。
- 严重程度：一般
- 改进建议：新增 `PrescriptionAiReviewRecord` 状态表。明确 `reviewStatus` 或 `status` 的唯一枚举，说明 `parseStatus` 是否为独立字段；补齐从 `GENERATING` 到 `READY_FOR_CONFIRM`、`PARSE_FAILED_REVIEWABLE`、`FAILED_RETRYABLE`、`CANCELLED`、`SUPERSEDED` 等状态的转换；定义处方版本变化时旧审核记录如何失效，医生确认后如何写 `doctorDecision` 或 `confirmedPrescriptionId`，以及确认接口接受和拒绝的审核状态。

### 4. 影像 AI 分析记录状态口径未纳入统一状态模型，接口字段不足

- 问题描述：影像 AI 分析设计使用 `ImageAiAnalysisRecord(GENERATING)`、`READY_FOR_REVIEW`、`PARSE_FAILED_REVIEWABLE`、`DEGRADED_READY_FOR_REVIEW` 等状态或前置条件，但核心抽象、唯一状态枚举表和跨服务事实源状态表没有形成完整状态模型。影像分析 API 的流式响应缺少 `streamStatusUrl`、`finalResultUrl` 等恢复字段；复核接口也没有明确 `reviewAction` 枚举、版本字段、overlay 调整后的状态与采纳到最终报告的映射。
- 严重程度：一般
- 改进建议：补充 `ImageAiAnalysisRecord` 状态枚举和状态机，至少覆盖 `GENERATING`、`READY_FOR_REVIEW`、`PARSE_FAILED_REVIEWABLE`、`DEGRADED_READY_FOR_REVIEW`、`ADOPTED`、`MODIFIED_ADOPTED`、`REJECTED`、`SUPERSEDED` 或等价闭合状态。统一流式响应字段，补齐 `streamStatusUrl`、`finalResultUrl`、`overlayStatus`、`version`。复核接口明确 `reviewAction=ADOPT/MODIFY/REJECT`、`editedFinding`、`overlayAdjustment`、`reason`、`version`、`adoptedResultDraftId` 或 `adoptedToReport` 的语义和错误码，并同步前端 store、归档资料和通知子矩阵。

## 历史迭代回顾

### 已解决的问题

- Spring AI 替换旧 HTTP Client、Prompt/RAG、AI 流式基础框架、WebSocket 通知、AI 排班、影像 AI 分析、微服务拆分等最初的大块能力缺失已不再作为本轮核心问题出现，说明主体能力边界已经建立。
- 患者/挂号/门诊/医嘱/处置/处方/收费/药房/病历病案/通知/运维等接口从早期“端点清单不足”逐步补齐为较完整的 API、状态、事件、归档与前端映射体系，本轮不再要求全量重写接口体系。
- 需求兼容路径、网关路由、P0 事件口径、通知来源字段、权限变更通知口径、Outbox/Inbox 状态、P0 READY 数据条件、工程实施里程碑等历史反复问题已基本收敛，本轮只需避免在新增修订中重新引入双路径或状态口径冲突。
- 处方 AI 审核的双模式契约、检查/检验 AI 初步报告双模式、处置任务 P0 执行顺序等上一轮前的问题已有部分推进，本轮重点转为“处方确认前置与 P0 脚本一致性”和“审核记录自身状态闭合”。

### 持续存在的问题

- 跨服务写入路径必须保持唯一：历史中多次出现挂号收费、未支付退号、处方撤回、退药退款等同步命令与事件消费双路径并存的问题。本轮收费命令缺口是该类问题的延续，修订时必须明确唯一默认路径和补偿策略，不得重新同时保留“同步调用”和“事件创建/取消”两套可验收主路径。
- 状态枚举、状态机、API 返回、事件副作用、归档映射必须引用同一状态口径。历史中状态不闭合问题曾涉及 `Registration`、`RefundRecord`、`TreatmentExecutionTask`、`MedicalRecordDraft`、`ScheduleSuggestionDraft` 等对象；本轮集中在 `PrescriptionAiReviewRecord` 和 `ImageAiAnalysisRecord`，需要补到唯一状态枚举表和跨服务事实源状态表。
- P0 最短脚本与完整交付能力边界必须清晰。历史中 P0 与最终交付、事件清单与最小脚本多次不一致；本轮 P0 处方链路必须显式包含 AI 审核前置，或者明确可配置人工旁路及其审计约束。
- AI 流式 final 写回和业务记录绑定需要按场景闭合。历史中病历、排班、影像、处方审核等多次出现 final 写回路径、恢复字段、幂等仲裁和通知规则不足；本轮修订处方 AI 审核记录和影像 AI 分析记录时需要同步处理流式 completion、解析失败、重复 final、取消和恢复查询。

### 新发现的问题

- `billing-service` 核心服务间建单与取消未支付收费单 API 未纳入最小可编码契约。该问题虽然与历史“双路径收费”问题同源，但本轮的新增焦点是：既然设计已决定使用同步命令，就必须给出可直接编码的内部 API、DTO、scope、错误码和事件副作用。
- P0 处方主链路没有显式调用处方 AI 审核，与处方确认接口的 AI 审核记录前置条件冲突。该问题会直接导致 P0 脚本执行失败或实现者绕过审核约束。
- `PrescriptionAiReviewRecord` 新增后没有被纳入统一状态模型。该对象已经成为处方确认前置的核心事实源，不能只在 API 描述中局部出现状态名。
- `ImageAiAnalysisRecord` 的复核、overlay、流式恢复和采纳映射字段仍不足。该能力属于最终完整交付必做项，需要形成与其他 AI 场景一致的状态、接口、前端和归档契约。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v27_copy_from_v26.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
