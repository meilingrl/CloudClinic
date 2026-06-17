# R14 代码记录

## 变更范围

- `backend-services/pom.xml`：新增 `prescription-service` Maven 子模块。
- `backend-services/prescription-service/pom.xml`：新增处方服务依赖。
- `backend-services/prescription-service/src/main/java/com/neusoft/cloudclinic/prescription/**`：
  - `PrescriptionServiceApplication`：扫描本服务和 common-lib JPA 实体/仓库。
  - `domain`：处方、明细、AI 审核记录、支付读模型与状态枚举。
  - `repository`：处方、明细、AI 审核、支付读模型 JPA Repository。
  - `dto`：创建草稿、AI 审核、确认、支付 apply、响应 DTO。
  - `application`：`PrescriptionApplicationService` 与 Outbox 发布器。
  - `controller`：正式入口、兼容入口和内部支付 apply 入口。
  - `security/config`：JWT filter、service token guard、Knife4j、安全链。
- `backend-services/prescription-service/src/main/resources/**`：
  - `application.yml`：端口 `8108`、schema `his_prescription`、JWT/service-token 配置。
  - Flyway migration：处方业务表、公共 Outbox/Inbox/Idempotency/Audit 表和演示 seed。
- `backend-services/prescription-service/src/test/java/**`：
  - 应用服务行为测试。
  - Spring Boot/H2/Flyway/JPA 装配测试。
  - service-token guard 与 JWT 跳过规则测试。

## 关键行为

- `createDraft` 保存处方草稿和药品明细，计算总金额。
- `createOrUpdateAiReview` 生成或更新 `READY_FOR_CONFIRM` 审核记录，绑定当前处方版本。
- `confirm` 强制校验当前版本 READY 审核记录，成功后绑定审核记录、生成支付读模型并写入 `PrescriptionConfirmedEvent`。
- `withdraw` 仅允许撤回草稿，并废弃未绑定 READY 审核记录。
- `applyPaymentSucceeded` 幂等接收 `PaymentSucceededEvent(PRESCRIPTION)` 等价请求，更新支付读模型并写入 `PrescriptionPaidEvent`。

## 网关

`api-gateway` 已在既有配置中包含 `/api/prescriptions/**` 和 `/api/prescription/**` 到 `prescription-service:8108` 的路由及 OpenAPI 聚合，本轮未改动网关。
