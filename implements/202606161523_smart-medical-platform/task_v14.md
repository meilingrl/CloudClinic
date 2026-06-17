# R14 任务：prescription-service 骨架 + 处方 + AI审核

## 目标

创建 `prescription-service`（端口 `8108`，schema `his_prescription`），实现处方草稿、处方明细、AI 审核记录、处方确认、撤回、支付读模型与支付成功派生事件。

## 范围

- 新增 Maven 子模块 `backend-services/prescription-service/`。
- 沿用 Spring MVC + Spring Data JPA + Flyway + Knife4j + common-lib 模式。
- 提供正式入口 `/api/prescriptions/**` 与兼容入口：
  - `POST /api/prescription/create`
  - `POST /api/prescription/check`
  - `GET /api/prescription/list`
- 内部入口 `POST /api/internal/prescription/payment-succeeded-events` 使用 service token guard。
- 处方确认前必须存在与当前处方版本匹配的 `PrescriptionAiReviewRecord(reviewStatus=READY_FOR_CONFIRM)`。
- 处方支付成功 apply 后写入 Outbox `PrescriptionPaidEvent`，供 R15 `pharmacy-service` 消费。

## 非目标

- 本轮不直接调用真实 `billing-service` HTTP 建单；确认处方时生成 `UNPAID` 支付读模型并通过 `PrescriptionConfirmedEvent` 保留 billing 建单边界。
- 处方模板数据仍归属 `catalog-service`，本轮只保存 `templateId` 应用引用。
