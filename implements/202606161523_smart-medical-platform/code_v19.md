# R19 代码记录

## billing-service

- 扩展 `RefundRecord`、`InvoiceRecord`、`SettlementRecord` 字段与状态。
- 新增退款、发票、日结 DTO 和 Repository。
- 扩展 `BillingApplicationService`，实现退款、发票和日结用例及 Outbox 事件。
- 扩展 `BillingController` 与 `InternalBillingController`，提供外部工作台入口和内部 service-token 退款入口。
- 新增 `V1_2_0__billing_refund_invoice_settlement.sql`。

## pharmacy-service

- 新增 `PharmacyReturnRecord`、`PharmacyReturnStatus`、退药 DTO 和 Repository。
- 扩展 `DispenseOrder` 增加 `returnStatus`。
- 扩展 `PharmacyApplicationService` 与 `PharmacyController`，实现退药申请、完成和查询。
- 新增 `V1_2_0__pharmacy_return.sql`。

## treatment-service

- 新增 `TreatmentExecutionRecordStatus`、`TreatmentManualReviewRecord`、更正/人工闭合 DTO 和 Repository。
- 扩展 `TreatmentExecutionRecord` 与 `TreatmentTaskStatus`。
- 扩展 `TreatmentApplicationService` 与 `TreatmentController`，实现执行记录更正、人工闭合和查询。
- 新增 `V1_2_0__treatment_correction_manual_review.sql`。

## 测试

- 扩展三服务应用服务测试，覆盖 R19 新状态流转和事件发布。
- 保留既有 service token guard 测试；新增内部退款入口仍复用 billing service token guard。
