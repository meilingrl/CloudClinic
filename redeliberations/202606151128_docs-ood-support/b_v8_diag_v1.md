# OOD 设计质量审查报告（第 8 轮）

## 审查结论

待审查 OOD 已整体转向微服务实际落地形态，并对 Spring AI、RAG、流式响应、WebSocket、影像 AI、AI 排班、费用/发票/日结、处置、处方模板和病案归档等必做能力给出了较多设计。但从后续直接编码和跨服务联调角度看，仍存在若干会导致实现歧义或联调缺口的问题，主要集中在事件契约一致性、状态机与 API 前置条件一致性、AI 结果复核闭环和运维/归档接口可编码性。

## 问题 1：事件目录、状态机和关键事件表仍不一致，部分跨服务事件缺少关键事件契约

- 问题描述：文档在异步事件边界中列出了 `AiStreamCompletedEvent`、`PromptTemplatePublishedEvent`、`KnowledgeIndexReadyEvent`、`ScheduleSuggestionAppliedEvent`、`SettlementGeneratedEvent`、`SettlementLockedEvent`、`SettlementAdjustmentConfirmedEvent`、`SettlementExportedEvent`、`PermissionChangedEvent`、`NotificationRequestedEvent` 等事件，并在关键事件表中补齐了它们；但仍有跨服务或状态机发布事件未进入关键事件表。典型包括 `ChargeBill` 状态机声明发布 `ChargeBillCreatedEvent`，关键事件表有该事件，但异步事件边界清单未列出；`Registration` 状态机声明发布 `RegistrationCancelledEvent`，关键事件表有该事件，但异步事件边界清单列出；`MedicalTechTask` 状态机声明发布 `MedicalTechTaskCreatedEvent`，关键事件表有该事件，但异步事件边界清单列出。更严重的是 `TreatmentExecutionRecord` 状态机声明可发布“更正事件”，`ExaminationOrder`/`LabTestOrder` 补偿语义也提到结果更正，但关键事件表没有医技结果更正、处置执行记录更正或病案补充相关事件契约。文档又要求“状态机中列为发布事件的名称必须出现在关键事件表”，导致设计自身约束未完全满足。
- 所在位置：`a_v8_design_v1.md` 第 94 行异步事件边界；第 576 行 `TreatmentExecutionRecord` 状态机；第 638 行关于状态机事件必须出现在关键事件表的约束；第 604-636 行关键事件表。
- 严重程度：严重
- 改进建议：建立唯一事件目录并与状态机、关键事件表逐项对齐。对确认为跨服务的事件补入关键事件表，至少明确 producer、topic、consumer、payload、幂等键、乱序处理和读模型更新；对仅服务内使用的事件统一改名为 `Local...Event`。补齐医技结果更正、处置执行记录更正、病案补充资料更新等会影响 `medical-record-service` 归档资料的事件，或明确这些更正只能通过同步查询读取且不会发布跨服务事件。

## 问题 2：医技 AI 初步报告“复核接口”被多处引用，但最小 API 只给了生成接口，缺少采纳/修改/拒绝的可编码契约

- 问题描述：文档明确 `AiPreliminaryReport` 有人工复核状态，检查/检验 AI 初步报告需要由医技人员采纳、修改或拒绝后才能影响最终报告；AI 流式场景绑定和入口矩阵也把“AI 初步报告复核接口”作为业务确认入口之一。但最小可编码 API 中只有 `POST /api/medical-tech/tasks/{taskId}/ai-preliminary-report` 生成接口，以及最终结果保存接口，没有定义 `AiPreliminaryReport` 的详情、复核、采纳到结果草稿、拒绝原因、修改内容、版本控制和权限校验接口。下游实现者无法判断 AI 初步报告的 `reviewStatus` 如何流转、如何与最终 `ExaminationResult`/`LabTestResult` 建立采纳映射。
- 所在位置：`a_v8_design_v1.md` 第 182 行 `AiPreliminaryReport` 抽象；第 308-310 行医技人员复核说明；第 456 行 AI 初步报告生成 API；第 649-650 行 AI 流式场景绑定；第 665-666 行 AI 场景入口矩阵。
- 严重程度：严重
- 改进建议：新增医技 AI 初步报告复核 API，例如 `GET /api/medical-tech/ai-preliminary-reports/{reportId}`、`POST /api/medical-tech/ai-preliminary-reports/{reportId}/review`、`POST /api/medical-tech/tasks/{taskId}/result-drafts/from-ai-report`。明确 `reviewAction=ADOPT/MODIFY/REJECT`、`editedText`、`reason`、`version`、`adoptedResultDraftId`、`reviewedBy`、`reviewedAt`、状态枚举和事件/读模型副作用。

## 问题 3：医技取消与检查/检验订单退款取消的跨服务闭环不足

- 问题描述：状态机允许 `MedicalTechTask` 在未开始前取消，API 也提供 `POST /api/medical-tech/tasks/{taskId}/cancel`，但该接口只说明发布“任务取消读模型事件”，关键事件表没有对应取消事件；病案归档边界状态映射把医技 `CANCELLED` 作为 warning，并要求确认取消原因和退款状态。由于检查/检验订单事实源在 `outpatient-service`，医技任务取消后如何把 `ExaminationOrder`/`LabTestOrder` 从 `TASK_CREATED` 或 `REFUNDING` 推进到 `CANCELLED/REFUNDED`、如何让 `medical-record-service` 得到可归档资料，缺少明确的跨服务事件或同步回写路径。
- 所在位置：`a_v8_design_v1.md` 第 102 行医嘱 Saga 退款说明；第 443 行医技任务取消 API；第 574 行 `MedicalTechTask` 状态机；第 619 行关键事件表仅定义完成事件；第 680-681 行病案资料完成判定；第 705 行医技取消归档映射。
- 严重程度：一般
- 改进建议：为医技任务取消补充明确契约。建议新增 `MedicalTechTaskCancelledEvent`，由 `medical-tech-service` 发布，消费者包括 `outpatient-service`、`medical-record-service`、`notification-service`，payload 至少包含 `taskId`、`orderId`、`orderType`、`visitCaseId`、`refundRecordId`、`cancelReason`、`cancelledAt`。同时补充 `outpatient-service` 对检查/检验订单取消和退款成功的状态更新规则，避免病案归档只能看到任务取消而看不到订单闭合。

## 问题 4：归档边界映射仍覆盖不足，部分状态机终态没有明确 blocking/warning/pass 规则

- 问题描述：文档新增了病案归档资料清单和边界状态映射，但映射表只覆盖退款、处置、退药、医技取消/更正、Outbox/Inbox、AI 和通知。核心资料项中的挂号候诊、检查/检验订单、处方、发药、正式病历等状态机存在多个终态或异常态，例如 `Registration.CANCELLED`、`QueueTicket.CANCELLED/FINISHED`、`ExaminationOrder.REFUNDING/REFUNDED/CANCELLED`、`Prescription.WITHDRAWN/REFUNDING/REFUNDED`、`DispenseRecord.CANCELLED/RETURN_REQUESTED/RETURNED`、`CaseArchive.SUPPLEMENTED`，没有统一映射到 blocking、warning 或 pass。实现归档检查时仍需开发者自行推断多服务状态组合，容易造成同一病例在不同服务读模型下判断不一致。
- 所在位置：`a_v8_design_v1.md` 第 336-338 行病历病案归档原则；第 675-689 行病案归档资料清单；第 693-709 行归档边界状态映射；第 569-583 行核心状态机。
- 严重程度：一般
- 改进建议：扩展归档边界状态映射为覆盖所有归档资料项的矩阵。至少为挂号/候诊、检查订单、检验订单、处方、发药、正式病历、CaseArchive 自身列出 `currentStatus -> blocking/warning/pass`、`requiredStatus`、`actionHint`、`jumpRef` 和归档后补充规则。对组合条件单独说明，例如“处方已退款且未发药”“检查订单退款成功且任务取消”“挂号取消但未形成就诊主索引”等。

## 问题 5：运维事件重放/死信处理被归档和联调依赖，但缺少管理端或内部 API 契约

- 问题描述：文档多处要求 Outbox/Inbox 失败可由管理端查看、重放或标记跳过，并且病案归档检查必须把影响当前 visit 的 `DEAD_LETTERED` 视为 blocking。但最小 API 契约没有提供事件失败查询、按业务对象筛选死信、重放、标记跳过、查看 payload 或处理结果的接口。这样归档检查虽然会返回 `ops.event.dlq` 之类 jumpRef，但前端和管理端没有可落地的目标页面/API，联调期间也缺少处理失败事件的标准操作路径。
- 所在位置：`a_v8_design_v1.md` 第 110-112 行 Outbox/Inbox 与死信说明；第 707 行归档映射使用 `ops.event.dlq`；第 755 行错误处理要求管理端查看失败事件并重放；第 817-819 行 Outbox 默认实现与状态；第 358-561 行最小 API 契约未包含运维事件接口。
- 严重程度：一般
- 改进建议：新增运维/联调 API 契约，可放在管理端或各服务内部接口中，例如 `GET /api/ops/events/outbox`、`GET /api/ops/events/inbox`、`GET /api/ops/events/dead-letters`、`POST /api/ops/events/{eventId}/replay`、`POST /api/ops/events/{eventId}/skip`。字段至少包含 `eventId`、`eventType`、`sourceService`、`handlerName`、`businessId`、`visitCaseId`、`status`、`retryCount`、`lastError`、`payload` 脱敏视图、`operatorId` 和审计记录，并明确权限与重放幂等规则。

## 问题 6：`SettlementRecord` 状态机把 `EXPORTED` 作为终态，与“锁定后仍可导出/作废”的业务规则存在状态语义冲突

- 问题描述：收费日结行为说明中，日结锁定后允许导出，导出后日结仍可按管理员权限作废；这意味着导出是审计副事实或附属记录，不应把日结主状态推进到不能再作废的终态。但核心状态机把 `EXPORTED` 与 `LOCKED`、`VOIDED` 并列为 `SettlementRecord` 终态，并把导出列为允许动作。这会让实现者不清楚导出后主日结状态到底是 `LOCKED` 还是 `EXPORTED`，以及 `POST /api/billing/settlements/{id}/void` 对已导出的日结是否前置 `LOCKED` 还是 `EXPORTED`。
- 所在位置：`a_v8_design_v1.md` 第 332 行导出后仍可作废规则；第 500-502 行日结导出/作废 API；第 581 行 `SettlementRecord` 状态机。
- 严重程度：一般
- 改进建议：将导出从 `SettlementRecord` 主状态中拆出为 `SettlementExportRecord` 的独立状态或 `exported=true/exportCount` 派生属性。`SettlementRecord` 主终态建议保留 `LOCKED`、`VOIDED`，导出不改变主状态；若保留 `EXPORTED`，则需明确 `VOIDED` 可从 `EXPORTED` 转移，并调整作废 API 的前置状态和错误码。
