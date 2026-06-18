# R3: 医技、处置、处方、药房、退款、发票、日结和医嘱支付事件链路

审查时间：2026-06-18 01:17:12 UTC

### 审查范围

- `docs/2_design.md`
- `backend-services/medical-tech-service/src/main/java/**`
- `backend-services/medical-tech-service/src/main/resources/db/migration/**`
- `backend-services/medical-tech-service/src/test/java/**`
- `backend-services/treatment-service/src/main/java/**`
- `backend-services/treatment-service/src/main/resources/db/migration/**`
- `backend-services/treatment-service/src/test/java/**`
- `backend-services/prescription-service/src/main/java/**`
- `backend-services/prescription-service/src/main/resources/db/migration/**`
- `backend-services/prescription-service/src/test/java/**`
- `backend-services/pharmacy-service/src/main/java/**`
- `backend-services/pharmacy-service/src/main/resources/db/migration/**`
- `backend-services/pharmacy-service/src/test/java/**`
- `backend-services/billing-service/src/main/java/**`
- `backend-services/billing-service/src/main/resources/db/migration/**`
- `backend-services/billing-service/src/test/java/**`

### 发现

#### [严重] billing 外部收费、退款、发票和日结接口全部匿名开放

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java:20`
- **描述**：`BillingSecurityConfig` 对 `/api/internal/billing/**` 以外的请求执行 `.anyRequest().permitAll()`，而 `BillingController` 暴露了按 `patientId` 查询费用、支付、申请/审批/驳回/关闭退款、开票、重打发票和日结确认等外部接口。任何未登录调用方都可以构造 `patientId` 或 `refundId` 操作他人费用和退款，违反设计中的网关统一入口、下游方法级授权、患者只能访问本人数据以及收费员/管理员角色隔离要求。
- **建议**：billing-service 接入 JWT 过滤器并将外部接口改为 authenticated；按患者、收费员、管理员角色做方法级授权，患者查询必须取当前 token 的 patientId，退款审批/日结/发票操作必须限制收费员或管理员；内部接口继续使用 service token scope。

#### [严重] Outbox 只落库不投递，R3 的 billing -> prescription -> pharmacy 链路不会自动发生

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingOutboxEventPublisher.java:31`
- **描述**：各服务的 Outbox publisher 只生成 `OutboxEvent` 并保存为 `NEW`，审查范围内没有看到针对 `PaymentSucceededEvent`、`PrescriptionPaidEvent`、`RefundSucceededEvent` 等事件的消费者/Inbox handler 或轮询投递器。对应业务侧只有 `/api/internal/.../payment-succeeded-events` 和 `/api/internal/pharmacy/prescription-paid-events` 这类手工内部 HTTP 入口。结果是 billing 支付成功后不会自动触发 prescription 生成 `PrescriptionPaidEvent`，pharmacy 也不会自动创建待发药记录；医技和处置任务也同样依赖外部人为调用。
- **建议**：实现 Outbox dispatcher + Inbox handler，按事件类型和 businessType 路由到医技、处置、处方、药房消费者；消费者必须先写 Inbox 去重，再在同一事务内推进本地状态和派生事件。P0 应断言事件进入 Outbox、被消费、Inbox 成功和下游状态变化。

#### [严重] 医技和处置任务创建后没有发布 TaskCreated 事件

- **位置**：`backend-services/medical-tech-service/src/main/java/com/neusoft/cloudclinic/medicaltech/application/MedicalTechApplicationService.java:200`
- **描述**：`createTask` 只保存 `MedicalTechTask` 并返回响应，没有发布 `MedicalTechTaskCreatedEvent`。`TreatmentApplicationService.createTask` 同样只保存 `TreatmentTask`，没有发布 `TreatmentTaskCreatedEvent`。这两个事件是设计文档规定的医嘱链路最小依赖事件和 P0 必测事件；缺失会导致 outpatient、medical-record、notification 等读模型无法得知执行任务已创建。
- **建议**：在医技/处置消费 `PaymentSucceededEvent` 并创建任务的同一事务中写入对应 Created 事件 Outbox，payload 至少包含 taskId、orderId/medicalOrderId、orderType/taskType、visitCaseId、patientId、chargeBillId、paymentRecordId 和任务状态；补充 Created 事件测试。

#### [严重] PaymentSucceededEvent payload 不足以驱动医技/处置任务创建

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java:374`
- **描述**：billing 发布的 `PaymentSucceededEvent` payload 只有 paymentRecordId、chargeBillId、businessType、businessId、patientId、amount、paymentNo、paidAt。医技/处置消费者 DTO 却需要 medicalOrderId、visitCaseId、registrationId、itemId、itemName 等订单快照字段；当前实现只能在测试中手工构造这些字段，真实 billing 事件无法让执行侧创建完整任务，也无法满足设计要求的事件 payload 必要快照。
- **建议**：收费单创建时保存医嘱/处方必要业务快照，支付事件中携带执行侧所需字段；或者由消费者用 businessId 幂等查询本服务读模型补齐，但不能依赖前端或手工内部 API 注入字段。为 billing 支付事件到医技/处置创建任务增加契约测试。

#### [严重] 退款成功后的执行侧取消和处方退款闭环缺失

- **位置**：`backend-services/medical-tech-service/src/main/java/com/neusoft/cloudclinic/medicaltech/controller/InternalMedicalTechController.java:28`
- **描述**：医技、处置、处方、药房内部 Controller 只暴露支付成功或处方已支付入口，没有任何 `RefundSucceededEvent`/`RefundManuallyClosedEvent` 消费入口。`medical-tech-service` 没有将未开始任务置为 `CANCELLED` 并发布 `MedicalTechTaskCancelledEvent`；`treatment-service` 没有根据退款状态取消未开始任务或进入人工处理；`pharmacy-service` 没有在处方未发药退款后发布 `DispenseCancelledEvent`；`prescription-service` 也没有消费 `DispenseCancelledEvent` 后发布 `PrescriptionRefundCompletedEvent`。这会使退款事实停留在 billing，执行侧、处方侧和病案 blocking 均无法闭合。
- **建议**：为 `RefundSucceededEvent` 和必要的 `RefundManuallyClosedEvent` 建立 Inbox handler；按任务状态推进取消、人工处理或财务说明，并发布设计中要求的 `MedicalTechTaskCancelledEvent`、`TreatmentCancelledEvent`、`DispenseCancelledEvent`、`PrescriptionRefundCompletedEvent`。

#### [严重] 药房退药完成可绕过 billing 退款事实

- **位置**：`backend-services/pharmacy-service/src/main/java/com/neusoft/cloudclinic/pharmacy/application/PharmacyApplicationService.java:139`
- **描述**：`requestReturn` 只本地创建退药记录并发布 `PharmacyReturnRequestedEvent`，没有按设计以 service token 同步调用 billing 退款申请 API 创建 `RefundRecord`。随后 `completeReturn` 直接接受请求体里的 `refundRecordId`，将退药记录置为 `RETURNED` 并发布 `PharmacyReturnCompletedEvent`，没有校验该退款是否由 billing 产生、是否成功、金额是否匹配或是否属于同一 chargeBill。这样药房可以自行宣告退药退款完成，破坏“支付与退款事实只能由 billing-service 产生”的事实源边界。
- **建议**：退药申请时由 pharmacy 以 service token 调用 billing refund apply，保存返回的 refundRecordId；退药完成只能由 billing 的退款成功/人工关闭事件驱动或至少强校验 billing 退款终态后执行；`PharmacyReturnCompletedEvent` payload 应包含 billing 退款事实状态和金额。

#### [严重] 未支付处方撤回实现与设计路径相反，且不发布 PrescriptionWithdrawnEvent

- **位置**：`backend-services/prescription-service/src/main/java/com/neusoft/cloudclinic/prescription/application/PrescriptionApplicationService.java:146`
- **描述**：`withdraw` 只允许 `DRAFT` 状态撤回，测试也明确 `CONFIRMED` 会被拒绝；但设计要求未支付处方在确认后可撤回，并区分无收费单本地撤回、存在未支付收费单时同步调用 billing 取消未支付收费单后撤回。当前实现既不支持 `CONFIRMED/WAIT_PAY` 未支付撤回，也不调用 billing 取消未支付收费单，更没有发布 `PrescriptionWithdrawnEvent`，会导致已确认但未支付处方无法按设计取消并清理费用。
- **建议**：将撤回状态机改为支持已确认未支付处方；按是否存在未支付 chargeBill 执行本地撤回或同步取消收费单；成功后发布带 `withdrawPath` 的 `PrescriptionWithdrawnEvent`，失败时保留原状态并返回可重试信息。

#### [严重] 高风险处方 AI 审核缺少人工旁路约束

- **位置**：`backend-services/prescription-service/src/main/java/com/neusoft/cloudclinic/prescription/application/PrescriptionApplicationService.java:122`
- **描述**：确认处方只校验 AI 审核记录属于当前处方版本且状态为 `READY_FOR_CONFIRM`，`ConfirmPrescriptionRequest` 只有 `aiReviewRecordId`。`CreateAiReviewRequest` 允许直接提交任意 `riskLevel` 和原始结果，但高风险记录在确认时不要求 `manualOverrideReason`、药师/管理员说明或任何人工旁路字段。设计要求高风险必须填写人工说明，且确认只能绑定当前版本已完成或可人工确认的审核记录。
- **建议**：在审核记录中保存 aiRecordId/finalVersion、风险等级和人工说明字段；确认接口对 HIGH/CRITICAL 风险强制要求 manualOverrideReason 或配置化审批引用，并将该说明写入事件 payload 和审计记录。

#### [一般] 日结汇总和事件覆盖不完整

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java:342`
- **描述**：`createNewSettlement` 只汇总当天支付和 `SUCCEEDED` 退款，`invoiceCount` 固定写 0；确认日结只发布 `SettlementLockedEvent`。设计中还要求发票汇总、人工关闭退款的归档口径、差异调整、导出审计以及 `SettlementAdjustmentConfirmedEvent`、`SettlementExportedEvent` 等完整交付事件。当前实现会让日结金额、发票数和后续审计事件不可信。
- **建议**：补齐发票统计、退款/人工关闭口径、差异调整和导出聚合；分别在确认调整和导出动作中发布对应事件，并增加日结含发票、退款、差异调整的测试。

#### [一般] 幂等键表存在但 R3 主命令未使用

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/dto/CreateChargeBillRequest.java:9`
- **描述**：只有建单 DTO 带 `idempotencyKey` 字段，但 `BillingApplicationService.createChargeBill` 实际按 `businessType + businessId` 去重，没有读写 `idempotency_record`；支付、退款、发药、退药、医技结果、处置完成、AI 审核等设计要求必须携带 `Idempotency-Key` 的接口均未在 Controller 或 Application Service 中处理幂等记录。重复请求无法返回原响应快照，部分接口只能抛状态冲突，事件重放也没有统一业务幂等键。
- **建议**：在通用过滤器或应用服务层接入 `IdempotencyRecordRepository`，按动作和业务键校验请求哈希、保存响应快照；支付、退款、发药、退药、任务完成和 AI 审核接口都应显式要求 `Idempotency-Key` 并覆盖重复请求测试。

### 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 8 |
| 一般 | 2 |
| 轻微 | 0 |

### 总评

R3 切片当前只具备部分单服务用例和事件落 Outbox 的雏形，核心跨服务状态推进尚未闭合。最主要风险是支付事件、处方支付派生、药房发药、退款取消和退药退款均缺少可靠消费链路与 Inbox 幂等，且 billing 外部接口匿名开放会直接造成费用和退款越权。需要优先修复事件投递/消费、退款事实源边界和 billing 授权，再补齐任务创建事件、处方撤回、AI 高风险确认和日结审计测试。
