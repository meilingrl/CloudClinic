# 代码审查报告（v6 r6）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/dto/StaffRequest.java`、`backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java` — 设计要求“绑定账号时 `authAccountId/roles/defaultRole` 必填”，但当前 DTO 仅校验 `staffNo/name/staffRole/departmentId`，`bindAccountIfNeeded(...)` 也只判断 `authAccountId` 是否为空；当请求携带 `authAccountId` 但缺少 `roles` 或 `defaultRole` 时，服务会直接构造不完整的 `BindAccountRolesCommand` 调用 auth-service，而不是在 catalog 边界返回参数校验错误。

## 修改要求
- `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/dto/StaffRequest.java` 或 `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java`：补齐条件校验。只要请求携带 `authAccountId`，就必须要求 `roles` 非空且 `defaultRole` 非空白，缺失时返回 `BusinessException(ErrorCode.VALIDATION_FAILED, ...)` 或等价的 Bean Validation 失败；不得向 auth-service 发送字段不完整的绑定请求。
- `backend-services/catalog-service/src/test/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationServiceTest.java` 或对应 Controller 校验测试：补充员工/医生创建或更新时携带 `authAccountId` 但缺少 `roles/defaultRole` 的用例，断言返回校验失败且不会调用 `AuthServiceClient.bindAccountRoles(...)`。
