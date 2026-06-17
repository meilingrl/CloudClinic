# R13 代码记录

## 变更范围

- `backend-services/pom.xml`：新增 `treatment-service` Maven 子模块。
- `backend-services/treatment-service/pom.xml`：新增服务依赖。
- `backend-services/treatment-service/src/main/java/com/neusoft/cloudclinic/treatment/**`：
  - 应用启动类，显式扫描 treatment/common JPA entity 与 repository。
  - domain：`TreatmentTask`、`TreatmentExecutionRecord` 及状态枚举。
  - repository：处置任务、执行记录 JPA Repository。
  - application：`TreatmentApplicationService` 与 `TreatmentOutboxEventPublisher`。
  - controller：内部支付成功事件 apply 入口与外部处置 REST。
  - security/config：JWT filter、service-token guard、Knife4j、安全链。
- `backend-services/treatment-service/src/main/resources/**`：
  - `application.yml`，端口 8107，schema `his_treatment`。
  - Flyway schema 与演示 seed。
- `backend-services/treatment-service/src/test/java/**`：
  - 应用服务行为测试。
  - Spring Boot 上下文装配测试。
  - service-token guard 与 JWT 跳过规则测试。

## 关键行为

- `applyPaymentSucceeded` 仅接受 `businessType=TREATMENT`，使用 `paymentRecordId` 优先、`chargeBillId` 兜底查询既有任务，存在则直接返回。
- P0 状态流转固定为 `CREATED -> ACCEPTED -> IN_PROGRESS -> COMPLETED`。
- `complete` 同一事务内写入 `TreatmentExecutionRecord`，更新任务完成信息，并写入 Outbox `TreatmentCompletedEvent`。
- `createExecutionRecord` 支持执行中或已完成任务追加执行记录，`listExecutionRecords` 支持按任务查询。
- Flyway 建立业务表与 common-lib 期望的 Outbox/Inbox/Idempotency/Audit 基础表。

## 网关

本轮未改动 `api-gateway`。现有网关配置已预置 `/api/treatment/**` 路由与 `treatment` OpenAPI 聚合项。
