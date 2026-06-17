# 实现报告（v9）

## 概述

已完成 `billing-service` Maven 子模块，覆盖收费单创建、收费明细、模拟支付、支付成功事件占位、退款/发票/日结基础表、Flyway schema/seed、Knife4j、service-token 安全基础能力和 focused 单元测试。

## 文件变更清单

| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | `backend-services/pom.xml` | 增加 `billing-service` Maven 子模块 |
| 新建 | `backend-services/billing-service/pom.xml` | 新服务依赖与构建插件 |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/BillingServiceApplication.java` | 服务启动类 |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/*` | Knife4j 与安全配置 |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/*` | service token guard 和上下文清理 |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/domain/*` | 收费单、收费明细、支付、退款、发票、日结实体和状态枚举 |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/repository/*` | 收费单、明细和支付 JPA Repository |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/dto/*` | 建单、支付和响应 DTO |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/*` | 收费支付应用服务和 Outbox 事件发布器 |
| 新建 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/*` | 内部收费接口和基础 REST 接口 |
| 新建 | `backend-services/billing-service/src/main/resources/application.yml` | 服务运行配置 |
| 新建 | `backend-services/billing-service/src/main/resources/db/migration/V1_0_0__billing_schema.sql` | 业务表和公共表 |
| 新建 | `backend-services/billing-service/src/main/resources/db/migration/V1_1_0__billing_seed_demo.sql` | 演示收费单和收费明细 |
| 新建 | `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/**` | 应用服务与 service token guard 测试 |

## 关键接口

- `POST /api/internal/billing/charge-bills`
- `POST /api/internal/billing/charge-bills/{chargeBillId}/pay`
- `GET /api/billing/charge-bills`
- `GET /api/billing/charge-bills/{chargeBillId}`
- `POST /api/billing/charge-bills/{chargeBillId}/pay`

## 事件

已通过 `OutboxEvent` 记录以下事件占位：

- `ChargeBillCreatedEvent`
- `PaymentSucceededEvent`

## 设计偏差说明

本轮没有实现退款、发票补打、日结生成和锁定完整流程；这些能力仍按计划留在 R19。当前只提供基础实体和 schema，使后续轮次可以在同一服务内继续扩展。
