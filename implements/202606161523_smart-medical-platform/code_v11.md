# R11 代码记录

## 变更范围

- `backend-services/pom.xml`：新增 `outpatient-service` 模块。
- `backend-services/outpatient-service/pom.xml`：新增服务依赖。
- `backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/**`：
  - 应用启动类，显式扫描 outpatient/common JPA entity 与 repository，确保 common Outbox repository 可装配。
  - domain：VisitCase、InitialConsultationRecord、DiagnosisRecord、AiSuggestionDraft、MedicalOrder 及枚举。
  - repository：业务实体 JPA Repository。
  - application：`OutpatientApplicationService` 与 `OutpatientOutboxEventPublisher`。
  - controller：内部事件 apply 入口与外部门诊 REST。
  - security/config：JWT filter、service-token guard、Knife4j、安全链。
- `backend-services/outpatient-service/src/main/resources/**`：
  - `application.yml`。
  - Flyway schema 与演示 seed。
- `backend-services/outpatient-service/src/test/java/**`：
  - 应用服务行为测试。
  - Spring Boot 上下文装配测试。
  - service-token guard 与 JWT 跳过规则测试。

## 关键行为

- `applyRegistrationPaid` 使用 `registrationId` 查询既有 `VisitCase`，存在则直接返回，避免重复创建。
- `createAiSuggestionDraft` 只保存 `AiSuggestionDraft(DRAFT)`，不触发 Outbox。
- `confirmMedicalOrder` 保存 `MedicalOrder`，将 `VisitCase` 置为 `ORDER_CONFIRMED`，并写入 Outbox `MedicalOrderConfirmedEvent`。
- Flyway 建立业务表与 common-lib 期望的 Outbox/Inbox/Idempotency/Audit 基础表。

## v2 修复

- `OutpatientServiceApplication` 增加 `@EntityScan` 与 `@EnableJpaRepositories`，覆盖 `com.neusoft.cloudclinic.outpatient` 与 `com.neusoft.cloudclinic.common` 的 domain/repository 包，修复 `OutpatientOutboxEventPublisher` 注入 `OutboxEventRepository` 时的服务启动装配缺口。
- `outpatient-service` 测试依赖增加 H2，仅用于本地 Spring Boot 上下文装配测试。
