# R19 设计细节

## billing-service

新增 `RefundRecordRepository`、`InvoiceRecordRepository`、`SettlementRecordRepository` 和退款/发票/日结 DTO。退款以 `RefundRecord` 为事实，申请只允许已支付收费单，审核成功累计 `ChargeBill.refundedAmount`，全额退款进入 `REFUNDED`，部分退款回到 `PAID`；驳回回到 `PAID`；人工关闭只允许 `FAILED` 退款并发布人工关闭事实。

发票以 `InvoiceRecord` 表达模拟发票号、开票状态、打印次数和最后打印时间。同一收费单已有 `ISSUED` 发票时开票接口幂等返回既有发票。日结按自然日汇总支付与成功退款，生成后可确认，确认接口发布 `SettlementLockedEvent`。

## pharmacy-service

新增 `PharmacyReturnRecord` 与 `PharmacyReturnStatus`。退药申请只允许 `DispenseStatus.DISPENSED` 且未有退药状态的发药单；发药事实不回滚，只把 `DispenseOrder.returnStatus` 从 `NONE` 推进到 `RETURN_REQUESTED`、`RETURNED`。退药申请和完成分别发布 `PharmacyReturnRequestedEvent` 与 `PharmacyReturnCompletedEvent`。

## treatment-service

新增 `TreatmentExecutionRecordStatus` 与 `TreatmentManualReviewRecord`。更正执行记录时只允许更正已完成任务的有效记录，旧记录标记 `VOIDED_BY_CORRECTION`，新记录为 `CONFIRMED` 并发布 `TreatmentExecutionRecordCorrectedEvent`。人工处理闭合要求任务已开始或已完成，闭合后任务进入 `MANUAL_CLOSED`，发布 `TreatmentManualReviewResolvedEvent`。
