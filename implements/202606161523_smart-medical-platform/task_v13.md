# R13 任务说明：treatment-service 骨架 + 处置执行

## 目标

创建 `treatment-service`（8107），完成门诊非药品处置执行任务、执行记录，并在处置完成后写入 `TreatmentCompletedEvent` Outbox。

## 范围

- 新增 Maven 子模块 `backend-services/treatment-service`。
- 独立 schema：`his_treatment`。
- Spring MVC + JPA + Flyway + Knife4j + common-lib。
- JWT 当前用户解析、内部 service-token guard、health、Outbox/Inbox/Idempotency/Audit 基础表。
- 内部入口应用 `PaymentSucceededEvent` 等价请求，按 `paymentRecordId`/`chargeBillId` 幂等创建处置执行任务。
- 处置任务 P0 流转：`accept -> start -> complete`。
- 执行记录写入与查询。
- 完成后写入 Outbox `TreatmentCompletedEvent`。

## 非目标

- 不接入真实消息队列 consumer。
- 不直接调用 outpatient-service、billing-service 或 catalog-service。
- 不实现退款后取消、执行记录更正和人工处理闭合；后续 R19 继续补齐。
