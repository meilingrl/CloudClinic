# 详细设计（v9）

## 概述

本轮创建 `backend-services/billing-service/`。服务作为收费支付事实源，负责接收上游业务服务的收费单创建命令，保存收费单和费用明细，执行教学场景下的模拟支付，并通过 Outbox 记录 `ChargeBillCreatedEvent` 与 `PaymentSucceededEvent`。

服务端口为 `8109`，schema 为 `his_billing`。服务使用 Spring MVC、Spring Data JPA、Flyway、Validation、Actuator、Knife4j、MySQL，依赖 `common-lib-core` 与 `common-lib`。公共 Outbox/Inbox/Idempotency/Audit 表与收费业务表位于同一 schema。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/pom.xml` | 修改 | 增加 `billing-service` 子模块 |
| `backend-services/billing-service/pom.xml` | 新建 | 声明业务服务依赖和 Spring Boot 插件 |
| `BillingServiceApplication.java` | 新建 | 启动类，扫描本服务与 common-lib 实体和 Repository |
| `application.yml` | 新建 | 端口、数据源、Flyway、JPA、JWT、service token |
| `db/migration/*.sql` | 新建 | 业务表、公共表和演示 seed |
| `config/*` | 新建 | Knife4j 与安全链配置 |
| `security/*` | 新建 | service token guard 和上下文清理 |
| `domain/*` | 新建 | 收费单、收费明细、支付、退款、发票、日结实体和枚举 |
| `repository/*` | 新建 | JPA Repository 查询 |
| `dto/*` | 新建 | 建单、支付和响应 DTO |
| `application/*` | 新建 | 收费支付用例编排和 Outbox 事件写入 |
| `controller/*` | 新建 | 内部接口和基础 REST 接口 |
| `src/test/java/**` | 新建 | 应用服务和 service token guard 测试 |

## 领域模型

### ChargeBill

收费单聚合根，字段包括：

- `billNo`
- `businessType`
- `businessId`
- `patientId`
- `totalAmount`
- `paidAmount`
- `refundedAmount`
- `status`
- `paidAt`
- `sourceService`

状态枚举 `ChargeBillStatus`：

- `UNPAID`
- `PAID`
- `CANCELLED`
- `REFUNDING`
- `REFUNDED`

业务类型枚举 `BillingBusinessType`：

- `REGISTRATION`
- `EXAMINATION`
- `LAB_TEST`
- `TREATMENT`
- `PRESCRIPTION`

### ChargeItem

收费明细实体，字段包括：

- `chargeBillId`
- `itemName`
- `unitPrice`
- `quantity`
- `amount`
- `businessSource`
- `refundable`

### PaymentRecord

模拟支付事实实体，字段包括：

- `paymentNo`
- `chargeBillId`
- `amount`
- `paymentMethod`
- `status`
- `paidAt`
- `operatorSource`

## 用例设计

### 创建收费单

1. 内部接口校验 service token audience=`billing-service`，scope=`billing.charge.create`。
2. 根据 `businessType + businessId` 查询已有收费单。
3. 已存在则返回原 `chargeBillId` 和状态，保证上游重试幂等。
4. 不存在则创建 `ChargeBill(UNPAID)` 和一条 `ChargeItem`。
5. 写入 `ChargeBillCreatedEvent` Outbox。

### 模拟支付

1. 查询收费单。
2. 仅允许 `UNPAID` 收费单支付。
3. 创建 `PaymentRecord(SUCCEEDED)`。
4. 将收费单推进为 `PAID`，记录实收金额和支付时间。
5. 写入 `PaymentSucceededEvent` Outbox。

## 安全设计

- `/api/internal/billing/**` 不走用户 JWT，必须由 `ServiceTokenGuard` 校验。
- 非内部的 `/api/billing/**` 当前作为教学基础入口保留，后续收费员/患者权限接入统一 JWT 过滤器时补强。
- 请求结束统一清理上下文，避免线程复用污染。

## 设计偏差

本轮按计划只完成第一阶段收费能力。`RefundRecord`、`InvoiceRecord`、`SettlementRecord` 已建实体和表，为 R19 做结构预留；退款、发票补打、日结生成/锁定等完整状态机不在本轮展开。
