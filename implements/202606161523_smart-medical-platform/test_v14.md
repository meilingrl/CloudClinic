# R14 测试记录

## 覆盖项

- 创建处方草稿与处方明细，并校验总金额。
- AI 审核记录创建/更新为 `READY_FOR_CONFIRM`，覆盖兼容 `POST /api/prescription/check` 所需请求体字段。
- 无匹配 READY 审核记录时拒绝确认，错误消息包含 `AI_REVIEW_REQUIRED`。
- 处方确认后绑定审核记录，创建 `UNPAID` 支付读模型，并写入 `PrescriptionConfirmedEvent`。
- 已确认处方不能撤回。
- 内部支付成功 apply 后更新支付读模型为 `PAID`，并写入 Outbox `PrescriptionPaidEvent`。
- 非 `PRESCRIPTION` 支付业务类型被拒绝。
- service token guard 校验 audience/scope，JWT filter 跳过内部、health、文档路径。
- H2 + Flyway + JPA 装配测试验证业务表和 common-lib Repository 可装配。

## 测试文件

- `backend-services/prescription-service/src/test/java/com/neusoft/cloudclinic/prescription/application/PrescriptionApplicationServiceTest.java`
- `backend-services/prescription-service/src/test/java/com/neusoft/cloudclinic/prescription/application/PrescriptionServiceApplicationTest.java`
- `backend-services/prescription-service/src/test/java/com/neusoft/cloudclinic/prescription/security/ServiceTokenGuardTest.java`
