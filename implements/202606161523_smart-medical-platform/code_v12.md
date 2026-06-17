# R12 代码记录

## 变更范围

- `backend-services/pom.xml`：新增 `medical-tech-service` 模块。
- `backend-services/medical-tech-service/pom.xml`：新增服务依赖。
- `backend-services/medical-tech-service/src/main/java/com/neusoft/cloudclinic/medicaltech/**`：
  - 应用启动类，显式扫描 medicaltech/common JPA entity 与 repository。
  - domain：`MedicalTechTask`、`AiPreliminaryReport`、`FinalResult` 及状态枚举。
  - repository：任务、AI 初步报告、最终结果 JPA Repository。
  - application：`MedicalTechApplicationService` 与 `MedicalTechOutboxEventPublisher`。
  - controller：内部支付成功事件 apply 入口与外部医技 REST。
  - security/config：JWT filter、service-token guard、Knife4j、安全链。
- `backend-services/medical-tech-service/src/main/resources/**`：
  - `application.yml`，端口 8106，schema `his_medical_tech`。
  - Flyway schema 与演示 seed。
- `backend-services/medical-tech-service/src/test/java/**`：
  - 应用服务行为测试。
  - Spring Boot 上下文装配测试。
  - service-token guard 与 JWT 跳过规则测试。

## 关键行为

- `applyPaymentSucceeded` 使用 `paymentRecordId` 优先、`chargeBillId` 兜底查询既有任务，存在则直接返回，避免重复创建。
- `LAB_TEST` 必须先 `sample-collect` 才能 `accept`；`EXAMINATION` 不能采样。
- `createAiReport` 与 `reviewAiReport` 只维护 AI 初步报告记录，不触发 Outbox，不完成任务。
- `confirmFinalResult` 仅允许 `COMPLETED` 状态执行，写入唯一 `FinalResult`，将任务置为 `FINAL_RESULT_CONFIRMED`，并写入 Outbox `MedicalTechTaskCompletedEvent`。
- Flyway 建立业务表与 common-lib 期望的 Outbox/Inbox/Idempotency/Audit 基础表。

## 网关

本轮未改动 `api-gateway`。现有网关配置已预置 `/api/medical-tech/**` 路由与 `medical-tech` OpenAPI 聚合项。
