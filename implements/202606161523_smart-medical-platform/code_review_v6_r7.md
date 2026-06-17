# 代码审查报告（v6 r7）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java` — 员工/医生账号绑定在事务提交前调用 auth-service，且只做提交前存在性预校验，未将数据库唯一约束兜底冲突映射为业务冲突。并发绑定同一 `authAccountId` 时，两个事务都可能通过 `existsByAuthAccountIdAndIdNot(...)`，随后都调用 auth-service；其中一个本地事务最终因 `uk_staff_profile_auth_account` 提交失败而回滚，但 auth-service 已被修改，造成跨服务绑定事实不一致，并且该异常会落入通用异常处理返回 `INTERNAL_ERROR`，不符合设计中“唯一约束、状态不允许、排班重复、号源不可用：`ErrorCode.STATE_CONFLICT`”以及“本地员工事实先持久化，再调用 auth-service”的契约。

## 修改要求（仅 REJECTED 时）
- `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java`：调整账号绑定流程，确保本地 `auth_account_id` 唯一约束在调用 auth-service 前已被数据库确认，或将外部调用放到本地事务成功提交之后执行；并将 `uk_staff_profile_auth_account` 等唯一约束冲突稳定映射为 `BusinessException(ErrorCode.STATE_CONFLICT, "账号已绑定其他员工")`。建议补充并发/提交期唯一冲突测试，断言冲突路径不会提前调用 `AuthServiceClient.bindAccountRoles(...)`，且接口返回 `STATE_CONFLICT` 而不是 `INTERNAL_ERROR`。
