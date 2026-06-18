# 测试审查报告（v3 r3）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` — “非患者角色”测试没有隔离 `activeRole` 校验：`listForCurrentPatientRejectsNonPatientRole` 和 `payForCurrentPatientRejectsNonPatientBeforeRepositoryLookup` 都使用 `staffUser("DOCTOR")`，而该 helper 同时把 `patientId` 设为 `null`。如果实现只检查 `patientId == null`、完全遗漏 `activeRole == PATIENT` 校验，这些测试仍会通过，无法证明详细设计要求的“当前活动角色不是 PATIENT 时返回 FORBIDDEN，且不查账单”。报告声称覆盖了非患者角色，但当前断言实际与“缺少 patientId”场景重叠。
- **[轻微]** `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java` — 我执行 `mvn -pl billing-service -Dtest=BillingJwtAuthenticationFilterTest,BillingSecurityConfigTest,BillingControllerTest,BillingApplicationServiceTest test` 时，`bearerPrefixWithoutTokenReturnsAuthRequired` 失败，当前实现把精确值 `Authorization: Bearer` 放行到了后续链路。该用例本身符合详细设计的空 Bearer 契约，失败说明测试能捕获实现偏差，不应删除或放松；这里作为执行记录，不构成本轮测试驳回原因。

## 修改要求（仅 REJECTED 时）
1. 在 `BillingApplicationServiceTest` 的患者侧服务方法测试中补充能隔离活动角色的测试数据和断言。至少应构造 `activeRole != "PATIENT"` 但 `patientId` 非空的 `CurrentUserInfo`，分别覆盖 `listForCurrentPatient`、`getForCurrentPatient` 和 `payForCurrentPatient`，断言抛出 `BusinessException(ErrorCode.FORBIDDEN)`，并断言列表不调用 `findByPatientIdOrderByCreatedAtDesc(...)`，详情/支付不调用 `findById(...)`、不保存 payment、不发布 outbox。
2. 可保留现有 `patientUser(null)` 缺少 patientId 用例，但不要用 `staffUser("DOCTOR")` 且 `patientId == null` 来声称覆盖 activeRole 边界；这两个条件必须分开测，才能防止实现遗漏角色校验仍通过测试。
