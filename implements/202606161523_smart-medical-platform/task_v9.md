# 任务指令（v9）

## 动作
NEW

## 任务描述
创建 `backend-services/billing-service/` Maven 子模块，端口 `8109`，独立 schema `his_billing`，实现收费单创建、收费明细、模拟支付和支付成功事实发布。

预期文件路径：`backend-services/billing-service/`

必须包含：

- Maven 模块接入父工程，业务服务使用 Spring MVC + Spring Data JPA + Flyway + Validation + Actuator + Knife4j/OpenAPI + MySQL，依赖 `common-lib-core` 与 `common-lib`，不得引入 WebFlux/Gateway 依赖。
- `BillingServiceApplication`、`application.yml`、Flyway schema 与演示 seed。
- 收费单实体 `ChargeBill`，保存业务类型、业务对象、患者、应收金额、实收金额、退款金额、支付状态和来源服务。
- 收费明细实体 `ChargeItem`，保存项目名称、单价、数量、金额、业务来源和可退款标记。
- 支付实体 `PaymentRecord`，保存模拟支付流水、支付方式、金额、支付时间和支付状态。
- 退款、发票、日结基础实体和表结构占位：`RefundRecord`、`InvoiceRecord`、`SettlementRecord`；完整业务流留给 R19。
- 内部 service-token 入口：`POST /api/internal/billing/charge-bills`，scope 为 `billing.charge.create`，供 registration-service 等上游同步建单。
- 内部模拟支付入口：`POST /api/internal/billing/charge-bills/{chargeBillId}/pay`，scope 为 `billing.payment.create`。
- 患者/收费工作台基础查询与模拟支付 REST：`GET /api/billing/charge-bills`、`GET /api/billing/charge-bills/{chargeBillId}`、`POST /api/billing/charge-bills/{chargeBillId}/pay`。
- 写入 Outbox 事件占位：`ChargeBillCreatedEvent`、`PaymentSucceededEvent`。
- 覆盖 security：内部 `/api/internal/billing/**` 由 service token guard 校验，所有请求结束清理 `CurrentUserHolder` 与 `SecurityContextHolder`。
- 单元测试覆盖收费单创建、业务键幂等、模拟支付、重复支付拒绝和 service token guard。

## 选择理由
`billing-service` 是支付/退款事实唯一来源。R8 registration-service 已预留同步建单边界，本轮必须完成真实收费单创建与模拟支付，支撑后续 outpatient、medical-tech、treatment、prescription 和 pharmacy 的状态驱动。

## 任务上下文
第一阶段先完成收费单创建、模拟支付和 `PaymentSucceededEvent`。退款、发票、日结完整流程在计划 R19 补齐，本轮只建立实体和 schema 基础。
