# 任务指令（v2）

## 动作
NEW

## 任务描述
在 common-lib-core 中创建 security 包，包含以下类型：

1. **JwtProperties** — 用户 JWT 配置属性（signingSecret、accessTokenTtl、refreshTokenTtl、issuer），通过 `cloudclinic.jwt.*` 前缀绑定
2. **JwtTokenProvider** — 用户 JWT 签发与解析，claims 含 accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion/expiresAt，使用 jjwt 0.12.x
3. **ServiceTokenProperties** — Service Token 配置属性（secret、ttlSeconds、allowedClockSkewSeconds、issuer），通过 `cloudclinic.service-token.*` 前缀绑定
4. **ServiceTokenProvider** — HMAC-SHA256 JWT 签发与解析，claims 含 iss/sub=callerService/aud=targetService/scope/traceId/tenant/iat/exp，默认 TTL 5 分钟
5. **CurrentUser** — 注解，标注在 Controller 方法参数上，用于注入当前用户信息
6. **CurrentUserHolder** — ThreadLocal 持有者，存储当前请求的 CurrentUserInfo
7. **CurrentUserArgumentResolver** — HandlerMethodArgumentResolver 实现，从 JWT claims 解析并填充 CurrentUserInfo 到 CurrentUserHolder
8. **SecurityConstants** — 安全常量（Authorization header name、Bearer prefix、各内部 header name、traceId header 等）

同时修复 v1 遗留问题：ErrorCodeTest.allConstantsPresent 断言 hasSize(17) 改为 hasSize(18)。

预期文件路径：`backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/**`

## 选择理由
- security 包依赖 R1 的 ErrorCode（SERVICE_AUTH_REQUIRED、SERVICE_SCOPE_DENIED、SERVICE_TOKEN_EXPIRED 等错误码），必须在 R1 完成后实现
- 后续所有服务的认证鉴权（auth-service 签发、api-gateway 校验、业务服务方法级授权、Feign 拦截器携带 service token）都依赖本包
- security 包放在 common-lib-core（无 JPA 依赖），因为 api-gateway（WebFlux）也需要使用 JwtTokenProvider 做 JWT 初校验，不能引入 JPA
- 独立任务可分阶段验证 JWT 签发/解析逻辑和 service token HMAC 签名/校验

## 任务上下文

### 用户 JWT claims（摘自 2_design.md 和 3_technical_design.md）
- accountId、activeRole、roles、patientId、staffId、departmentId、profileId、tenant、permissionsVersion、tokenVersion、expiresAt
- 多角色账号通过 switch-role 获得新 access token 和权限快照
- 刷新、退出、当前账号和权限读取分别由 POST /api/auth/refresh、logout、GET /api/auth/me、GET /api/auth/permissions 承担

### Service Token claims（摘自 2_design.md）
- iss（签发者，固定为 cloudclinic 或配置值）
- sub=callerService（调用方服务名）
- aud=targetService（目标服务名）
- scope（权限范围，格式 服务.资源.动作）
- traceId
- tenant
- iat、exp（默认 TTL 5 分钟）
- Feign 拦截器统一附带 Authorization: Bearer {serviceToken}、X-Trace-Id、X-Caller-Service、X-Service-Scope
- 目标服务校验 audience、scope、过期时间和 traceId

### CurrentUser 机制
- 网关向下游透传 X-Account-Id、X-Active-Role、X-Tenant、X-Permissions-Version
- CurrentUserArgumentResolver 从 JWT claims 解析用户信息，填充到 CurrentUserHolder
- 业务服务仍需做方法级授权和资源归属校验，不能只信任网关 header

### 密钥安全
- JWT_SIGNING_SECRET、SERVICE_TOKEN_SECRET 通过环境变量注入
- 禁止在代码中硬编码密钥

## 已有代码上下文

### R1 已完成
- `backend-services/pom.xml` — 父POM，jjwt 0.12.6 已在 dependencyManagement 中
- `backend-services/common-lib-core/pom.xml` — 依赖 spring-boot-starter-web、validation、lombok、knife4j、test
- `backend-services/common-lib/` — 继承 core，添加 JPA
- ErrorCode 枚举含 18 个常量（含 SERVICE_AUTH_REQUIRED、SERVICE_SCOPE_DENIED、SERVICE_TOKEN_EXPIRED）
- Result<T>、ErrorDetail、BusinessException、GlobalExceptionHandler 已实现
- common-lib-core 无 JPA 依赖，可被 api-gateway（WebFlux）安全引用

### 需新增 jjwt 依赖到 common-lib-core
- common-lib-core 当前 pom.xml 不含 jjwt 依赖
- 需添加 jjwt-api（compile）、jjwt-impl（runtime）、jjwt-jackson（runtime）三个依赖

## RETRY 说明（不适用）
