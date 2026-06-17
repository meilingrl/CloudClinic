# 代码审查报告（v7 r1）

## 审查结果
REJECTED

## 发现

- **[严重]** `backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilter.java:42` — auth-service 的 JWT filter 没有跳过 `/api/auth/internal/patient/**`。虽然 `AuthSecurityConfig` 将该路径 `permitAll`，但 filter 仍会对 `/api/auth/internal/patient/login` 执行用户 JWT 解析；patient-service 按设计发送的是 service token，缺少用户 `accountId`，会在到达 `InternalPatientAuthController` 之前被拒绝，导致患者登录 BFF 主链路不可用。
- **[严重]** `backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/application/PatientInternalLoginService.java:33` — 内部患者登录没有复用现有公开登录的账号状态、角色启用、患者角色语义和 refresh token 签发逻辑。当前实现只校验用户名、密码和 patientId，然后直接生成 access token，`refreshToken` 固定为 `null`；禁用/锁定账号、非患者账号或无效默认角色仍可能通过，且响应不符合设计中“字段语义与公开登录响应一致、复用现有账号认证和 token 签发能力”的要求。
- **[一般]** `backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/application/PatientApplicationService.java:37`、`backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/application/PreConsultationApplicationService.java:70`、`backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/application/PreConsultationApplicationService.java:125`、`backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/application/PreConsultationApplicationService.java:208` — 设计要求注册、预问诊创建、分诊完成、绑定更新时至少创建本地 outbox 占位事件，eventType 分别为 `PatientRegistered`、`PatientPreConsultationCreated`、`PatientTriageCompleted`、`PatientPreConsultationBound`；当前源码只创建了 outbox 表，业务路径没有注入或写入 `OutboxEventRepository`，后续服务无法基于事件衔接。
- **[一般]** `/root/work/implements/202606161523_smart-medical-platform/code_v7.md` — 用户指定的实现报告文件不存在，交付物缺少本轮实现报告，无法对照实现报告确认实现范围、已知限制与验证结果。

## 修改要求（仅 REJECTED 时）

1. 在 auth-service 的 JWT filter 中显式跳过 `/api/auth/internal/patient/**`，确保该内部端点只由 `ServiceTokenGuard` 校验 service token 的 audience=`auth-service`、scope=`auth.patient.login` 后进入业务逻辑；同时补齐相关安全测试，覆盖 service token 能到达 controller、用户 JWT filter 不提前拒绝。
2. 重构 `PatientInternalLoginService`，复用或抽取 `AuthApplicationService.login` 中的账号状态校验、默认角色校验、角色启用校验、access token 与 refresh token 签发逻辑；额外增加患者登录语义校验，至少保证账号为 ACTIVE、具备患者身份/角色、patientId 绑定一致，并返回非空且语义一致的 refresh token。
3. 在 patient-service 注册、预问诊创建、分诊完成、绑定更新事务内写入本地 outbox 占位事件，使用设计指定的 eventType，并确保 common outbox repository 在 `his_patient` schema 下可用。
4. 补交 `code_v7.md`，说明本轮实际改动、验证结果、已知限制和与详细设计的对应关系。
