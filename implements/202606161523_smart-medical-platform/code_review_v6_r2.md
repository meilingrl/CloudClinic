# 代码审查报告（v6 r2）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java` — `updateDoctor` 没有校验 `DoctorRequest.staffRole` 必须为 `DOCTOR`，且复用 `apply(...)` 会把医生对应的 `StaffProfile.staffRole` 更新为请求中的任意角色，违反详细设计中“`DoctorRequest` 校验：`staffRole` 固定为 `DOCTOR`”和“医生创建必须同时创建 `StaffProfile(staffRole=DOCTOR)` 与 `DoctorProfile`”的医生档案一致性契约。
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java` — 医生创建带 `authAccountId` 时先通过 `createStaff(...)` 调用 auth-service 绑定账号，但此时 `DoctorProfile` 尚未创建，`BindAccountRolesCommand.profileId` 被固定传 `null`。auth-service 会把该 `profileId` 持久化到账号身份字段，导致医生账号 JWT/当前用户信息缺失医生 `profileId`，不满足设计中 `BindAccountRolesCommand(... profileId ...)` 与用户 JWT 写入 `profileId` 的契约。

## 修改要求
- `StaffApplicationService.updateDoctor(...)`：在更新医生前与 `createDoctor(...)` 一样校验 `request.getStaffRole() == StaffRole.DOCTOR`，或强制以 `DOCTOR` 写入员工角色；不得允许医生扩展档案关联的员工被更新为非医生角色。补充单元测试覆盖非 `DOCTOR` 角色更新被拒绝。
- `StaffApplicationService.createDoctor(...)` / 账号绑定流程：调整医生账号绑定顺序或补偿同步方式，确保创建医生并拿到 `DoctorProfile.id` 后，调用 auth-service 的 `BindAccountRolesCommand.profileId` 传入实际医生 profile id。补充测试验证医生绑定账号时发送给 `AuthServiceClient` 的 `profileId` 不为 `null` 且等于创建的 `DoctorProfile.id`。
