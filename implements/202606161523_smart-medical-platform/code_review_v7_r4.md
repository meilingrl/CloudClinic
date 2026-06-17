# 代码审查报告（v7 r4）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/patient-service/src/test/java` — 详细设计明确要求新增 patient-service 的 controller、service、repository/Flyway、auth/catalog/ai 降级、安全、Knife4j/health、依赖隔离和 Maven 模块测试，但当前 `patient-service/src/test` 下没有任何测试源码，无法证明本轮新增患者服务的核心接口、安全链路、迁移脚本和 outbox 行为符合设计。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth` — 详细设计要求新增内部患者登录 Controller/Application/Security/DTO 成功、拒绝和错误映射测试；当前仅存在既有 `AuthJwtAuthenticationFilterTest`，未覆盖 `InternalPatientAuthController` 与 `PatientInternalLoginService` 的患者内部登录语义、service token scope、refresh token 签发、患者身份一致性和角色启用校验。

## 修改要求（仅 REJECTED 时）
- 在 `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient` 下补齐设计要求的测试集合，至少覆盖患者注册/profile、登录 BFF、预问诊创建/追问/分诊/绑定、内部摘要接口、outbox 写入、Flyway 表结构、下游 client 降级、安全配置、Knife4j/health、依赖隔离和父 Maven 模块装配。
- 在 `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth` 下补齐内部患者登录专用测试，覆盖 controller service-token 拒绝/放行、application 账号状态/密码/患者身份/患者角色/角色启用校验、refresh token 非空签发、DTO validation 与错误映射。
