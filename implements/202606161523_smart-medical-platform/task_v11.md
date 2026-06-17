# R11 任务说明：outpatient-service 骨架 + VisitCase基础 + 初诊 + 诊断

## 目标

创建 `outpatient-service`（8105），完成挂号支付后的就诊主索引 `VisitCase`，并在同一服务内实现初诊记录、诊断记录、AI 诊断/医嘱建议草稿和医生确认医嘱后发布 `MedicalOrderConfirmedEvent`。

## 范围

- 新增 Maven 子模块 `backend-services/outpatient-service`。
- 独立 schema：`his_outpatient`。
- MVC + JPA + Flyway + Knife4j + common-lib。
- JWT 当前用户解析、内部 service-token guard、health、Outbox/Inbox 基础表。
- 内部入口应用 `RegistrationPaidEvent` 等价请求并按 `registrationId` 幂等创建 `VisitCase`。
- 患者/医生查询 `VisitCase` 与 `VisitOverview`。
- 初诊记录保存、诊断记录保存。
- AI 建议只保存草稿，不确认医嘱。
- 医生确认医嘱后写入 Outbox `MedicalOrderConfirmedEvent`。

## 非目标

- 不接入真实消息队列 consumer。
- 不直接调用 ai-service 或 billing-service。
- 不实现检查/检验/处置执行任务；后续 R12/R13 继续。
