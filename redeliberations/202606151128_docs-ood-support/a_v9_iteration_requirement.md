根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告已经被质询报告确认，质询结果为 LOCATED。本轮应优先修复以下问题，并继续遵守用户新增硬约束：整个项目必须使用微服务作为实际落地架构，不得退回模块化单体，也不得只把微服务作为未来拆分说明。

1. **医技 AI 初步报告复核被流程引用，但缺少独立复核 API 与状态流转契约**
   - 严重程度：严重
   - 所在位置：上一轮产出中 `AiPreliminaryReport`、检查/检验 AI 初步报告与影像分析行为、AI 初步报告生成 API、最终结果保存 API、AI 流式场景绑定、AI 场景入口矩阵。
   - 改进建议：补充医技 AI 初步报告复核接口组，例如 `GET /api/medical-tech/ai-preliminary-reports/{reportId}`、`POST /api/medical-tech/ai-preliminary-reports/{reportId}/review`、`POST /api/medical-tech/tasks/{taskId}/result-drafts/from-ai-report`。明确 `reviewAction=ADOPT/MODIFY/REJECT`、`editedText`、`reason`、`version`、`adoptedResultDraftId`、`reviewedBy`、`reviewedAt`、状态枚举、幂等键、权限和对最终结果草稿/读模型的副作用。

2. **医技任务取消缺少跨服务事件契约，订单退款取消闭环仍不够明确**
   - 严重程度：一般
   - 所在位置：上一轮产出中 `medical-tech-service` 职责、医嘱 Saga 退款说明、医技任务取消 API、`MedicalTechTask` 状态机、关键事件表中医技相关事件、病案资料完成判定、医技取消归档映射。
   - 改进建议：明确医技任务取消的跨服务传播方式。建议新增 `MedicalTechTaskCancelledEvent`，由 `medical-tech-service` 发布，消费者包括 `outpatient-service`、`medical-record-service`、`notification-service`，payload 至少包含 `taskId`、`orderId`、`orderType`、`visitCaseId`、`refundRecordId`、`cancelReason`、`cancelledAt`。若不新增事件，则需明确同步查询接口、重试策略和归档检查规则。

3. **处置执行记录更正仍停留在“更正事件”占位，缺少事件或接口契约**
   - 严重程度：一般
   - 所在位置：上一轮产出中 `TreatmentExecutionRecord`、`TreatmentExecutionRecord` 状态机、跨服务事件和本地事件命名约束、处置记录归档资料、处置归档边界。
   - 改进建议：补齐处置执行记录更正设计。至少新增 `POST /api/treatment/execution-records/{recordId}/corrections` 或等价接口，明确 `correctedSummary`、`materialsUsed`、`correctionReason`、`operatorId`、`version`、`newRecordId`、`voidedRecordId`。如果更正会影响门诊读模型和病案补充，应定义 `TreatmentExecutionRecordCorrectedEvent`；如果仅服务内使用，应按文档规则命名为 `LocalTreatmentExecutionRecordCorrectedEvent`，并说明 `medical-record-service` 通过何种查询获得最新有效版本。

4. **Outbox/Inbox 失败会阻塞归档和联调，但缺少可落地的运维 API**
   - 严重程度：一般
   - 所在位置：上一轮产出中 Outbox/Inbox 失败处理、归档边界中的 `ops.event.dlq`、错误处理策略、Outbox 默认实现、最小 API 契约。
   - 改进建议：新增运维/联调 API，可放在管理端或各服务内部接口中，例如 `GET /api/ops/events/outbox`、`GET /api/ops/events/inbox`、`GET /api/ops/events/dead-letters`、`POST /api/ops/events/{eventId}/replay`、`POST /api/ops/events/{eventId}/skip`。字段至少包含 `eventId`、`eventType`、`sourceService`、`handlerName`、`businessId`、`visitCaseId`、`status`、`retryCount`、`lastError`、`payloadView`、`operatorId`、`operationAudit`，并明确权限、脱敏和重放幂等规则。

5. **`SettlementRecord` 将导出作为主状态终态，与“导出后仍可作废”的规则存在状态语义冲突**
   - 严重程度：一般
   - 所在位置：上一轮产出中 `SettlementRecord` 与 `SettlementExportRecord` 抽象、日结导出后仍可作废规则、日结导出/作废 API、`SettlementRecord` 状态机。
   - 改进建议：将导出彻底从 `SettlementRecord` 主状态中拆出。`SettlementRecord` 主状态建议保留 `DRAFT/GENERATED/DIFFERENCE_PENDING/CONFIRMED/LOCKED/RECALCULATED/VOIDED`，导出通过 `SettlementExportRecord`、`exportCount`、`lastExportedAt` 或派生查询体现，不改变主状态。若坚持保留 `EXPORTED`，则需明确 `VOIDED` 可从 `EXPORTED` 转移，调整作废 API 前置状态和错误码，并说明重复导出如何处理状态。

6. **病案归档边界映射仍未覆盖所有核心资料项的关键终态/异常态**
   - 严重程度：一般
   - 所在位置：上一轮产出中病历病案归档原则、核心状态机、病案归档资料清单、归档边界状态映射。
   - 改进建议：把归档边界状态映射扩展为覆盖所有归档资料项的矩阵。至少为挂号/候诊、检查订单、检验订单、处方、发药、正式病历和 `CaseArchive` 自身列出 `currentStatus -> blocking/warning/pass`、`requiredStatus`、`actionHint`、`jumpRef` 和归档后补充规则。对组合条件单独说明，例如“挂号取消且未形成 visit”“检查订单已退款且医技任务已取消”“处方已退款且未发药”“发药已退药完成”。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 替换旧 HTTP Client、AI 流式响应、WebSocket 通知、AI 排班、影像 AI、Prompt/RAG、费用/发票/日结、处置、处方模板、病案归档、微服务实际落地等大范围缺失问题，在上一轮审查中已被确认总体覆盖。候诊事实源、退款闭环、处方支付主路径、医技状态流、退药、基础资料、查询类 API、部署联调等多轮问题也已不再作为当前主要缺陷出现。
- 持续存在的问题：医技 AI 初步报告复核自第 2 轮起多次出现，本轮仍缺少独立复核 API 和状态契约，需重点闭合。事件契约与状态机一致性从第 3 轮起反复出现，本轮集中表现为医技任务取消事件和处置执行记录更正契约。病案归档边界映射从第 3、7、8 轮持续出现，本轮必须扩展为覆盖所有核心资料项的状态矩阵。
- 新发现的问题：Outbox/Inbox 死信会阻塞归档但缺少运维 API；`SettlementRecord` 把导出作为主状态终态与导出后仍可作废规则冲突。这两项应与现有微服务运维、收费日结状态机和最小 API 契约一起修订。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v8_design_v1.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
