# OOD 设计质量审查报告（第 8 轮，v2）

## 审查结论

待审查 OOD 已响应本轮硬约束，整体采用微服务作为实际落地形态，不再以模块化单体作为主架构；Spring AI、RAG、流式响应、WebSocket、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板和病案归档等必做范围也均已纳入设计。当前仍存在的主要问题不是范围完全缺失，而是若干关键协作点在接口、事件、状态语义或运维入口上仍不够闭合，会影响后续直接编码、跨服务联调和异常场景处理。

## 问题 1：医技 AI 初步报告复核被流程引用，但缺少独立复核 API 与状态流转契约

- 问题描述：文档将 `AiPreliminaryReport` 定义为检查/检验 AI 初步报告复核对象，并说明医技人员可采纳、修改或拒绝 AI 结果；AI 流式场景绑定和入口矩阵也把“AI 初步报告复核接口”列为最终落库确认路径之一。但最小可编码 API 中只定义了 `POST /api/medical-tech/tasks/{taskId}/ai-preliminary-report` 生成接口和 `POST /api/medical-tech/tasks/{taskId}/results` 最终结果保存接口，没有给出 `AiPreliminaryReport` 的详情查询、复核提交、采纳到结果草稿、修改后采纳、拒绝原因、版本控制和权限校验接口。实现者仍无法稳定编码 `reviewStatus` 如何从待复核流转到已采纳/已修改/已拒绝，也无法判断 AI 报告与 `ExaminationResult`、`LabTestResult` 的采纳映射如何落库。
- 所在位置：`a_v8_design_v1.md` 第 182 行 `AiPreliminaryReport`；第 306-312 行检查/检验 AI 初步报告与影像分析行为；第 456 行 AI 初步报告生成 API；第 459 行最终结果保存 API；第 649-650 行 AI 流式场景绑定；第 665-666 行 AI 场景入口矩阵。
- 严重程度：严重
- 改进建议：补充医技 AI 初步报告复核接口组，例如 `GET /api/medical-tech/ai-preliminary-reports/{reportId}`、`POST /api/medical-tech/ai-preliminary-reports/{reportId}/review`、`POST /api/medical-tech/tasks/{taskId}/result-drafts/from-ai-report`。明确 `reviewAction=ADOPT/MODIFY/REJECT`、`editedText`、`reason`、`version`、`adoptedResultDraftId`、`reviewedBy`、`reviewedAt`、状态枚举、幂等键、权限和对最终结果草稿/读模型的副作用。

## 问题 2：医技任务取消缺少跨服务事件契约，订单退款取消闭环仍不够明确

- 问题描述：医技任务取消 API 声明在 `PENDING` 或 `ACCEPTED` 状态、退款成功或授权人工触发时可取消，并“发布任务取消读模型事件”；病案归档边界也把医技 `CANCELLED` 作为需要确认取消原因和退款状态的状态。但异步事件边界和关键事件表没有定义 `MedicalTechTaskCancelledEvent` 或等价跨服务事件，`MedicalTechTask` 状态机也只列出创建和完成事件。由于检查/检验订单事实源在 `outpatient-service`，医技任务取消后如何把 `ExaminationOrder`/`LabTestOrder` 推进到 `CANCELLED` 或 `REFUNDED`、如何让 `medical-record-service` 获得可归档资料，目前只能依赖未命名的“读模型事件”或同步查询，跨服务联调路径不够可编码。
- 所在位置：`a_v8_design_v1.md` 第 34 行 `medical-tech-service` 职责；第 102 行医嘱 Saga 退款说明；第 443 行医技任务取消 API；第 574 行 `MedicalTechTask` 状态机；第 611-623 行关键事件表中医技相关事件；第 680-681 行病案资料完成判定；第 705 行医技取消归档映射。
- 严重程度：一般
- 改进建议：明确医技任务取消的跨服务传播方式。建议新增 `MedicalTechTaskCancelledEvent`，由 `medical-tech-service` 发布，消费者包括 `outpatient-service`、`medical-record-service`、`notification-service`，payload 至少包含 `taskId`、`orderId`、`orderType`、`visitCaseId`、`refundRecordId`、`cancelReason`、`cancelledAt`。若不新增事件，则需明确 `outpatient-service` 和 `medical-record-service` 只能通过同步查询读取取消状态，并补充对应查询接口、重试策略和归档检查规则。

## 问题 3：处置执行记录更正仍停留在“更正事件”占位，缺少事件或接口契约

- 问题描述：`TreatmentExecutionRecord` 状态机允许从执行事实进入 `CORRECTED` 或 `VOIDED_BY_CORRECTION`，发布事件写为 `TreatmentCompletedEvent` 或“更正事件”；病案归档资料清单也允许处置记录追加补充说明。但文档没有定义处置执行记录更正接口、状态流转字段、版本关系、操作者权限，也没有在异步事件边界或关键事件表中定义具体的处置记录更正事件。由于处置执行记录会进入 `outpatient-service` 读模型和 `medical-record-service` 归档资料，缺少更正契约会导致归档后补充、医生端查看最新有效处置记录、跨服务读模型刷新都无法直接实现。
- 所在位置：`a_v8_design_v1.md` 第 190 行 `TreatmentExecutionRecord`；第 576 行 `TreatmentExecutionRecord` 状态机；第 638 行关于跨服务事件和本地事件命名约束；第 682 行处置记录归档资料；第 699-702 行处置归档边界。
- 严重程度：一般
- 改进建议：补齐处置执行记录更正设计。至少新增 `POST /api/treatment/execution-records/{recordId}/corrections` 或等价接口，明确 `correctedSummary`、`materialsUsed`、`correctionReason`、`operatorId`、`version`、`newRecordId`、`voidedRecordId`。如果更正会影响门诊读模型和病案补充，应定义 `TreatmentExecutionRecordCorrectedEvent`；如果仅服务内使用，应按文档规则命名为 `LocalTreatmentExecutionRecordCorrectedEvent`，并说明 `medical-record-service` 通过何种查询获得最新有效版本。

## 问题 4：Outbox/Inbox 失败会阻塞归档和联调，但缺少可落地的运维 API

- 问题描述：文档多处要求 Outbox/Inbox 失败可由管理端查看、重放或标记跳过，病案归档边界还规定影响当前 visit 的 `DEAD_LETTERED` 为 blocking，并给出 `ops.event.dlq` 跳转引用。但最小 API 契约没有提供失败事件列表、死信查询、按 visit 或业务对象筛选、payload 脱敏查看、重放、标记跳过或处理日志查询接口。这样归档检查虽然能返回 blocking item，但管理端没有标准页面/API 可处理，联调排错也缺少统一操作路径。
- 所在位置：`a_v8_design_v1.md` 第 112 行 Outbox/Inbox 失败处理；第 707 行归档边界中的 `ops.event.dlq`；第 755 行错误处理策略；第 817-819 行 Outbox 默认实现；第 363-561 行最小 API 契约未包含运维事件接口。
- 严重程度：一般
- 改进建议：新增运维/联调 API，可放在管理端或各服务内部接口中，例如 `GET /api/ops/events/outbox`、`GET /api/ops/events/inbox`、`GET /api/ops/events/dead-letters`、`POST /api/ops/events/{eventId}/replay`、`POST /api/ops/events/{eventId}/skip`。字段至少包含 `eventId`、`eventType`、`sourceService`、`handlerName`、`businessId`、`visitCaseId`、`status`、`retryCount`、`lastError`、`payloadView`、`operatorId`、`operationAudit`，并明确权限、脱敏和重放幂等规则。

## 问题 5：`SettlementRecord` 将导出作为主状态终态，与“导出后仍可作废”的规则存在状态语义冲突

- 问题描述：文档已单独定义 `SettlementExportRecord`，并说明日结导出只是只读快照和审计事实，导出后日结仍可按管理员权限作废。但核心状态机仍把 `EXPORTED` 与 `LOCKED`、`VOIDED` 并列为 `SettlementRecord` 终态。这样实现者会不清楚导出后主日结状态到底是 `LOCKED` 还是 `EXPORTED`，`POST /api/billing/settlements/{id}/void` 对已导出的日结应以前置 `LOCKED` 还是 `EXPORTED` 校验，也不清楚多次导出是否不断改变主状态。
- 所在位置：`a_v8_design_v1.md` 第 212-216 行 `SettlementRecord` 与 `SettlementExportRecord` 抽象；第 332 行日结导出后仍可作废规则；第 497-502 行日结导出/作废 API；第 581 行 `SettlementRecord` 状态机。
- 严重程度：一般
- 改进建议：将导出彻底从 `SettlementRecord` 主状态中拆出。`SettlementRecord` 主状态建议保留 `DRAFT/GENERATED/DIFFERENCE_PENDING/CONFIRMED/LOCKED/RECALCULATED/VOIDED`，导出通过 `SettlementExportRecord`、`exportCount`、`lastExportedAt` 或派生查询体现，不改变主状态。若坚持保留 `EXPORTED`，则需明确 `VOIDED` 可从 `EXPORTED` 转移，调整作废 API 前置状态和错误码，并说明重复导出如何处理状态。

## 问题 6：病案归档边界映射仍未覆盖所有核心资料项的关键终态/异常态

- 问题描述：文档新增了病案归档资料清单和边界状态映射，但映射表重点覆盖退款、处置、退药、医技取消/更正、Outbox/Inbox、AI 和通知。资料清单中仍有若干核心资料项的状态没有统一映射到 blocking、warning 或 pass，例如挂号与候诊的 `Registration.CANCELLED`、`QueueTicket.CANCELLED/FINISHED`，检查/检验订单的 `CANCELLED/REFUNDING/REFUNDED` 与医技任务 `CANCELLED` 组合，处方的 `WITHDRAWN/REFUNDING/REFUNDED`，发药的 `CANCELLED/RETURNED`，正式病历缺失或 `CaseArchive.SUPPLEMENTED`。这些状态并非文档完全未提，但归档检查实现仍需要开发者自行推断组合条件，容易造成不同服务读模型下归档判断不一致。
- 所在位置：`a_v8_design_v1.md` 第 336-338 行病历病案归档原则；第 569-583 行核心状态机；第 675-689 行病案归档资料清单；第 693-709 行归档边界状态映射。
- 严重程度：一般
- 改进建议：把归档边界状态映射扩展为覆盖所有归档资料项的矩阵。至少为挂号/候诊、检查订单、检验订单、处方、发药、正式病历和 `CaseArchive` 自身列出 `currentStatus -> blocking/warning/pass`、`requiredStatus`、`actionHint`、`jumpRef` 和归档后补充规则。对组合条件单独说明，例如“挂号取消且未形成 visit”“检查订单已退款且医技任务已取消”“处方已退款且未发药”“发药已退药完成”。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一轮报告的问题 1 对 `ChargeBillCreatedEvent` 等事件清单存在事实错误和自相矛盾表述。 | 质询成立。本版已删除“`ChargeBillCreatedEvent` 未出现在异步事件边界”等错误指控，并重新核对异步事件边界、状态机和关键事件表。当前仅保留已能由原文支撑的缺口：医技任务取消缺少明确跨服务事件契约，以及处置执行记录更正仍以“更正事件”占位。 |
| 上一轮报告把已列出事件和缺失事件混为一类，结论与证据不自洽。 | 质询成立。本版将事件相关问题拆分为“医技取消传播缺口”和“处置记录更正契约缺口”，不再用已对齐事件支撑“不一致”结论，并分别说明可选择新增跨服务事件或明确同步查询/本地事件替代路径。 |
| 后续关于事件契约、归档、运维死信的问题需重新校验依赖关系。 | 已重新校验。归档和运维问题不再依赖上一版错误事件清单，而是基于文档中 `DEAD_LETTERED` 会阻塞归档、`ops.event.dlq` 跳转、管理端可重放但最小 API 缺失这一独立证据；归档映射问题也基于资料清单和状态机覆盖不足重新表述。 |
