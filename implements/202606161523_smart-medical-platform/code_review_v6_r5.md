# 代码审查报告（v6 r5）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java` — `updateDoctor(...)` 更新医生关联的 `StaffProfile.staffNo` 时没有执行与 `updateStaff(...)` 一致的员工编号重复校验。若请求把医生编号改成其他员工已有的 `staff_no`，代码会先修改实体并继续执行账号绑定流程，最终依赖数据库 `uk_staff_profile_staff_no` 在事务 flush/commit 时抛出数据完整性异常；该异常没有在业务层映射为设计要求的 `ErrorCode.STATE_CONFLICT`，接口会返回非预期错误，并且可能已经对 auth-service 发起了绑定同步。

## 修改要求
- `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java`：在 `updateDoctor(Long doctorProfileId, DoctorRequest request, ...)` 中，取得关联 `StaffProfile` 后、调用 `apply(...)` 和 `bindAccountIfNeeded(...)` 前，按 `updateStaff(...)` 的方式使用 `staffRepository.findByStaffNo(request.getStaffNo())` 排除当前 staff id 并在重复时抛 `BusinessException(ErrorCode.STATE_CONFLICT, "员工编号已存在")`。同时补充 `StaffApplicationServiceTest` 覆盖医生更新时 `staffNo` 与其他员工冲突的场景，断言不会调用 `AuthServiceClient.bindAccountRoles(...)`。
