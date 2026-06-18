# 测试审查报告（v3 r2）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java` — 未覆盖 `Authorization: Bearer` 无 token、无尾随空格的契约场景。详细设计明确要求 `Authorization: Bearer` 或 trim 后 token 为空时由 `BillingJwtAuthenticationFilter` 直接返回 `AUTH_REQUIRED` 且不继续 filter chain；现有测试只覆盖 `"Bearer "`，无法发现无尾随空格时被当作缺失/非 Bearer 而继续链路的实现偏差。
- **[一般]** `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` — 缺少对 `getForCurrentPatient` 和 `payForCurrentPatient` 在 `activeRole=PATIENT` 但 `patientId == null` 时的直接覆盖。详细设计要求患者侧列表、详情和支付三个公开方法均在缺少患者身份时返回 `FORBIDDEN` 且详情/支付不得查询账单；现有测试只在列表方法覆盖缺少 `patientId`，无法防止详情或支付方法遗漏该校验后仍访问 repository。

## 修改要求（仅 REJECTED 时）
- 在 `BillingJwtAuthenticationFilterTest` 增加用例：请求公共 billing 路径并设置 `Authorization` 为精确字符串 `"Bearer"`，断言 filter 不调用后续链路、HTTP 状态为 `AUTH_REQUIRED` 对应状态、响应体包含 `AUTH_REQUIRED`，并断言不调用或不成功解析 token。
- 在 `BillingApplicationServiceTest` 增加 `getForCurrentPatient(patientUser(null), ...)` 和 `payForCurrentPatient(patientUser(null), ...)` 用例，断言抛出 `BusinessException(ErrorCode.FORBIDDEN)`；详情和支付均需断言未调用 `chargeBillRepository.findById(...)`，支付还需断言未保存 payment、未发布 outbox。
