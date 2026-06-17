# 代码审查报告（v6 r3）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationService.java` — `updateDoctor(...)` 接收继承自 `StaffRequest` 的完整 `DoctorRequest`，但只调用 `apply(...)` 更新本地 staff/doctor 字段，没有在 `authAccountId` 非空时执行账号绑定同步，也没有校验账号是否已绑定其他员工。设计要求员工/医生绑定 auth 账号时本地员工事实先持久化再调用 auth-service；创建医生路径已调用 `bindAccountIfNeeded(..., doctor.getId(), traceId)`，更新医生路径静默忽略同一 DTO 中的绑定字段，会导致管理端通过医生更新接口绑定/重绑账号时本地 `authAccountId` 和 auth-service 角色同步均不发生。
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/infrastructure/auth/AuthServiceClientConfig.java` — `RestClient` 只设置了 `baseUrl`，没有配置连接超时和读取超时。详细设计将该配置类定义为“MVC `RestClient` 与超时配置”，并要求连接异常和超时映射为 `DOWNSTREAM_UNAVAILABLE`；当前实现没有超时边界，auth-service 卡住时 catalog 管理接口可能长时间阻塞，无法按契约进入可重试失败状态。

## 修改要求
- 在 `StaffApplicationService.updateDoctor(...)` 更新 `DoctorProfile` 后，对 `request.getAuthAccountId()` 非空的场景调用与创建医生一致的绑定流程，并传入当前 `doctorProfileId` 作为 `BindAccountRolesCommand.profileId`；同时补充测试覆盖医生更新时绑定账号、重复账号冲突、auth-service 失败时记录绑定失败状态。
- 在 `AuthServiceClientConfig` 中为 `RestClient` 配置明确的连接和读取超时，并保留 `AuthServiceClient` 将超时/连接异常映射为 `BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE)` 的行为；补充 `AuthServiceClient` 单元测试覆盖 token audience/scope、请求头、请求体字段和 4xx/5xx/超时异常映射。
