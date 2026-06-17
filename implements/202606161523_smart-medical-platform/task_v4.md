# 任务指令（v4）

## 动作
NEW

## 任务描述
创建 auth-service（端口 8101）服务骨架，实现认证授权核心功能。包含：
1. Maven 模块 `backend-services/auth-service/`，依赖 common-lib，端口 8101
2. Flyway migration：`his_auth` schema 的完整 DDL（user_account、role_definition、permission_definition、role_permission_binding、refresh_token + 公共表 outbox_event/outbox_delivery/inbox_event/idempotency_record/operation_audit）
3. Domain 层：UserAccount（聚合根，含 accountId/username/passwordHash/accountStatus/defaultRole/tokenVersion/permissionsVersion）、AccountStatus 枚举、RoleDefinition（角色定义）、RoleType 枚举、PermissionDefinition（权限点）、PermissionType 枚举、RolePermissionBinding、RefreshToken
4. Repository 层：UserAccountRepository、RoleDefinitionRepository、PermissionDefinitionRepository、RolePermissionBindingRepository、RefreshTokenRepository
5. Application Service 层：AuthApplicationService（登录、角色切换、refresh、logout、当前用户/权限查询、权限变更触发 PermissionChangedEvent）
6. Controller 层：AuthController（POST /api/auth/login、switch-role、refresh、logout；GET /api/auth/me、/permissions）
7. DTO 层：LoginRequest/LoginResponse/SwitchRoleRequest/SwitchRoleResponse/RefreshRequest/RefreshResponse/CurrentUserResponse/PermissionResponse
8. Event 层：PermissionChangedEvent payload、Outbox 写入
9. Knife4j 配置、application.yml（端口 8101、MySQL his_auth、JWT 配置引用 common-lib）
10. Spring Boot Application 主类 AuthServiceApplication
11. Flyway seed：7 个角色（PATIENT/DOCTOR/MEDICAL_TECH/TREATMENT/PHARMACIST/CASHIER/ADMIN）+ 对应权限点 + 演示用户账号
12. 单元测试覆盖：UserAccount 状态机、RoleDefinition/PermissionDefinition 枚举、AuthApplicationService 登录/切换/refresh/logout 核心路径、Controller 请求/响应契约

预期文件路径：`backend-services/auth-service/`

## 选择理由
auth-service 是所有服务鉴权依赖的上游，必须尽早完成。它不依赖业务服务，其他服务依赖它校验 token。依赖 R2 的 security 包（JwtTokenProvider/JwtProperties/CurrentUserInfo/ServiceTokenProvider）和 R3 的 JPA 基础设施（BaseEntity/OutboxEvent/EventEnvelope 等）。

## 任务上下文

### 需求摘录
- auth-service（8101）负责账号、登录、JWT 签发、角色切换、服务间 token、角色授权、权限缓存和权限变更事件
- JWT claims 至少包含 accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion/expiresAt
- 多角色账号通过 POST /api/auth/switch-role 切换角色获得新 access token 和权限快照
- 刷新/退出/当前账号/权限读取分别由 POST /api/auth/refresh、POST /api/auth/logout、GET /api/auth/me、GET /api/auth/permissions 承担
- 角色变更后 auth-service 增加 permissionsVersion，网关和业务服务的权限缓存按版本失效
- PermissionChangedEvent 是 P0 必测事件
- 服务间调用使用 HMAC JWT service token，默认 TTL 5 分钟

### 设计摘录（2_design.md）
- UserAccount 是认证聚合根，承担登录凭据、账号状态、默认角色和 token 失效版本，属于 auth-service
- RoleDefinition 是角色定义实体，承担角色编码、角色名称、启停和角色类型
- PermissionDefinition 是权限点实体，承担菜单、操作和服务 scope 的权限语义
- RolePermissionBinding 与 PermissionDefinition 协作支撑前端路由守卫、后端方法级授权和服务间鉴权
- 员工/账号协作由 catalog-service 以 service token 调用 auth-service，scope 固定为 auth.account.bind/rebind/disable
- 角色或账号绑定成功导致权限快照变化时由 auth-service 发布 PermissionChangedEvent
- 员工停用由 catalog-service 调用 auth-service 禁用账号、撤销刷新令牌和发布 PermissionChangedEvent

### 技术设计摘录（3_technical_design.md）
- Spring Boot 3.5.15 + Spring MVC（spring-boot-starter-web）
- MySQL 8.x，独立 schema his_auth
- Flyway 迁移，每服务独立 migration
- 所有业务表统一含 id/created_at/updated_at/created_by/updated_by/version
- 公共表：outbox_event/outbox_delivery/inbox_event/idempotency_record/operation_audit
- Knife4j 4.5.0 每服务独立文档
- 用户 JWT claims：accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion/expiresAt
- service token claims：iss/sub=callerService/aud=targetService/scope/traceId/tenant/iat/exp

## 已有代码上下文

### common-lib-core 安全包（已实现）
- `JwtTokenProvider`：签发和解析用户 JWT，claims 包含 accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion
- `JwtProperties`：JWT 配置（signingSecret/issuer/accessTokenTtlSeconds/refreshTokenTtlSeconds）
- `ServiceTokenProvider`：签发和校验服务间 HMAC JWT，claims 包含 iss/sub/aud/scope/traceId/tenant/iat/exp
- `ServiceTokenProperties`：service token 配置（secret/ttlSeconds/allowedClockSkewSeconds）
- `CurrentUserInfo`：当前用户信息载体，10 个字段与 JWT claims 一一对应
- `CurrentUserHolder`：ThreadLocal 存取 CurrentUserInfo
- `CurrentUserArgumentResolver`：Spring MVC 参数解析器，从 CurrentUserHolder 获取用户
- `CurrentUser`：注解，标记 Controller 方法参数
- `SecurityAutoConfiguration`：注册 JwtTokenProvider/ServiceTokenProvider/CurrentUserArgumentResolver
- `SecurityConstants`：HTTP 头常量（AUTHORIZATION/X-Trace-Id 等）

### common-lib JPA 基础设施（已实现）
- `BaseEntity`：@MappedSuperclass，id/createdAt/updatedAt/createdBy/updatedBy/version
- `OutboxEvent` + `OutboxStatus`：Outbox 事件实体和状态枚举
- `OutboxDelivery` + `DeliveryStatus`：投递明细实体和状态枚举
- `InboxEvent` + `InboxStatus`：Inbox 事件实体和状态枚举
- `IdempotencyRecord` + `IdempotencyStatus`：幂等记录实体和状态枚举
- `OperationAudit`：操作审计实体
- `EventEnvelope<T>`：统一事件信封泛型
- 5 个 Repository 接口
- `JpaAutoConfiguration`：JPA 审计自动配置（AuditorAware 从 CurrentUserHolder 获取用户）

### common-lib API 包（已实现）
- `Result<T>`：统一响应结构（code/message/data/traceId/timestamp）
- `ErrorCode`：24 个错误码枚举
- `ErrorDetail`：错误详情（service/stage/reason/retryable/requiredAction）
- `PageRequest`/`PageResult`：分页 DTO
- `BusinessException`：业务异常
- `GlobalExceptionHandler`：全局异常处理

### 父 POM 版本
- Spring Boot 3.5.15、Spring Cloud 2025.0.3、Spring AI 1.1.8、Knife4j 4.5.0、jjwt 0.12.6
- Java 17
