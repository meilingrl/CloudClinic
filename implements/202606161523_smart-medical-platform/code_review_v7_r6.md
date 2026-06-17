# 代码审查报告（v7 r6）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/infrastructure/auth/AuthServiceClient.java` — 将 auth-service 内部患者登录返回的所有 `401/403` 都映射为 `ErrorCode.SERVICE_AUTH_REQUIRED`，与设计要求不符；用户名/密码认证失败产生的 `401` 应映射为登录失败，而不是 service token 认证失败。
- **[一般]** `backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/infrastructure/catalog/CatalogClient.java` — `fetchList(...)` 调用下游后丢弃响应体并始终返回 `Collections.emptyList()`，未按设计解析 `Result<T>.data`，导致 catalog-service 可用时也无法返回科室/医生快照。
- **[一般]** `backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/application/PreConsultationApplicationService.java` — `bindRegistration(...)` 与 `bindVisit(...)` 未按设计分别校验 `registrationId`、`visitCaseId` 非空，会允许写入 target id 为空的绑定读模型和 outbox 事件。
- **[一般]** `backend-services/patient-service/src/test/java`、`backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**/*Patient*Login*.java` — 详细设计明确要求交付 patient-service controller/service/repository/Flyway/security/依赖隔离等测试，以及 auth-service 内部患者登录 Controller/Application/Security/DTO 测试；当前 patient-service 无测试源码，auth-service 也缺少内部患者登录专用测试。

## 修改要求（仅 REJECTED 时）
- `AuthServiceClient.loginPatient(...)` 需要区分 service-token 鉴权失败和用户密码认证失败。内部接口若因 service token 缺失、过期、audience/scope 不匹配返回 `401/403`，才映射为 `SERVICE_AUTH_REQUIRED`；若 auth-service 返回的错误语义是患者用户名/密码认证失败，应映射为普通登录失败，避免客户端误判为服务间认证故障。
- `CatalogClient.fetchList(...)` 需要解析下游 `Result<T>` 响应中的 `data` 并转换为目标列表。仅在 catalog 不可用、异常或返回不可解析时降级为空列表；不能在成功响应时无条件返回空。
- `PreConsultationApplicationService.bindRegistration(...)` 必须在写入前校验 `request.registrationId()` 非空；`bindVisit(...)` 必须校验 `request.visitCaseId()` 非空。校验失败应抛业务异常，不能写入空目标绑定或发布空 target outbox。
- 按详细设计补齐本轮测试交付：patient-service 的控制器、应用服务、repository/Flyway、安全、Knife4j/health、依赖隔离和降级测试，以及 auth-service 内部患者登录 Controller/Application/Security/DTO 成功、拒绝和错误映射测试。
