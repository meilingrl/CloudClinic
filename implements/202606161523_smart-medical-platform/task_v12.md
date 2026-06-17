# R12 任务说明：medical-tech-service 骨架 + 检查检验执行

## 目标

创建 `medical-tech-service`（8106），完成检查/检验执行任务、最终结果、AI 初步报告复核，并在最终结果确认后写入 `MedicalTechTaskCompletedEvent` Outbox。

## 范围

- 新增 Maven 子模块 `backend-services/medical-tech-service`。
- 独立 schema：`his_medical_tech`。
- Spring MVC + JPA + Flyway + Knife4j + common-lib。
- JWT 当前用户解析、内部 service-token guard、health、Outbox/Inbox/Idempotency/Audit 基础表。
- 内部入口应用 `PaymentSucceededEvent` 等价请求，按 `paymentRecordId`/`chargeBillId` 幂等创建检查或检验任务。
- 检查任务流转：`accept -> start -> complete -> final-result`。
- 检验任务流转：`sample-collect -> accept -> start -> complete -> final-result`。
- AI 初步报告保存与人工复核，不直接改变任务执行状态。
- 最终结果确认后写入 Outbox `MedicalTechTaskCompletedEvent`。

## 非目标

- 不接入真实消息队列 consumer。
- 不直接调用 outpatient-service、billing-service 或 ai-service。
- 不实现影像 AI 分析、结果更正和附件管理；后续 R20 继续补齐。
