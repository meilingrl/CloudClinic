# R15 代码记录

## 变更范围

- `backend-services/pom.xml`：新增 `pharmacy-service` Maven 子模块。
- `backend-services/pharmacy-service/pom.xml`：新增药房服务依赖。
- `backend-services/pharmacy-service/src/main/java/com/neusoft/cloudclinic/pharmacy/**`：
  - `PharmacyServiceApplication`：扫描本服务和 common-lib JPA 实体/仓库。
  - `domain`：`DispenseOrder`、`DispenseItem`、`DispenseStatus`。
  - `repository`：发药单和发药明细 JPA Repository。
  - `dto`：`PrescriptionPaidEvent` apply、配药、发药和响应 DTO。
  - `application`：`PharmacyApplicationService` 与 Outbox 发布器。
  - `controller`：药房端队列/配药/发药入口和内部事件 apply 入口。
  - `security/config`：JWT filter、service token guard、Knife4j、安全链。
- `backend-services/pharmacy-service/src/main/resources/**`：
  - `application.yml`：端口 `8110`、schema `his_pharmacy`、JWT/service-token 配置。
  - Flyway migration：发药业务表、公共 Outbox/Inbox/Idempotency/Audit 表和演示 seed。
- `backend-services/pharmacy-service/src/test/java/**`：
  - 应用服务行为测试。
  - Spring Boot/H2/Flyway/JPA 装配测试。
  - service-token guard 与 JWT 跳过规则测试。

## 关键行为

- `applyPrescriptionPaid` 幂等处理 `PrescriptionPaidEvent` 等价请求，按 `prescriptionId` 创建 `WAITING` 发药单和药品明细快照。
- `queue` 查询待发药队列，默认排除已发药记录，支持按状态过滤。
- `prepare` 将发药单配药到 `PREPARED`。
- `complete` 将已配药发药单流转到 `DISPENSED`，并写入 `DispenseCompletedEvent` Outbox。

## 网关

`api-gateway` 既有配置已包含 `/api/pharmacy/**` 到 `pharmacy-service:8110` 的路由及 OpenAPI 聚合，本轮未改动网关。
