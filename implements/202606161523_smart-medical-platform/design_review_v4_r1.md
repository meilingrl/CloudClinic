# 设计审查报告（v4 r1）

## 审查结果
REJECTED

## 发现

- **[严重]** AuthSecurityConfig 设计会让受保护端点不可用。设计中为 auth-service 引入 `spring-boot-starter-security`，并配置除 `/api/auth/login`、`/api/auth/refresh` 等公开路径外都需要 `authenticated()`，但没有设计任何 JWT `Filter`、`AuthenticationProvider` 或 `AuthenticationManager` 将 `Authorization: Bearer ...` 转成 Spring Security 的已认证主体。现有 `CurrentUserArgumentResolver` 是 MVC 参数解析器，只有请求进入 Controller 后才会解析 JWT，不能满足 Spring Security 过滤链的认证判定。因此 `/api/auth/switch-role`、`/api/auth/logout`、`/api/auth/me`、`/api/auth/permissions` 会在到达 Controller 前被安全链拦截，核心接口无法工作。

- **[一般]** PermissionChangedEvent 的触发用例没有落到可实现的接口或服务方法。任务要求 `AuthApplicationService` 覆盖“权限变更触发 PermissionChangedEvent”，设计也描述了角色权限绑定变更或账号角色绑定变更时递增 `permissionsVersion` 并写 Outbox，但 `AuthApplicationService` 的公开方法只有登录、切换角色、刷新、退出、当前用户和权限查询；Controller 也没有账号绑定、账号禁用、角色权限调整或内部 service-token 调用入口。后续编码无法从设计中实现一个会真实触发该事件的业务路径。

- **[一般]** JWT claims 对 `expiresAt` 的需求没有设计闭环。任务摘录要求用户 JWT claims 至少包含 `expiresAt`，但设计完全依赖现有 `JwtTokenProvider.generateAccessToken(...)`，该方法只设置标准 `exp`，没有名为 `expiresAt` 的业务 claim；设计也没有要求改造 common-lib-core 或说明以 `exp` 替代 `expiresAt`。这会导致生成的 token 不满足任务声明的 claims 契约。

- **[轻微]** `PermissionChangedEventPayload.accountId` 被设计为 `String`，而当前 `UserAccount.accountId`、`CurrentUserInfo.accountId` 和 `JwtTokenProvider` 均使用 `Long`。这不一定导致编译失败，但事件 payload 与领域模型类型不一致，后续消费者需要额外约定序列化格式。

## 修改要求

1. 为 auth-service 的受保护接口补充明确可编码的 JWT 认证方案：要么设计 `OncePerRequestFilter`/认证 token，把 Bearer JWT 验证后写入 `SecurityContext`；要么不要用 `authenticated()` 拦截这些接口，改由 `@CurrentUser` 解析结果和业务校验负责认证失败处理。无论选哪种方案，都必须说明无 token、无效 token、过期 token 的错误返回。

2. 补齐 PermissionChangedEvent 的真实触发入口和方法签名。至少明确本任务要实现哪些内部方法或 service-token 端点用于账号角色绑定、账号禁用、角色权限绑定变更，并说明这些路径如何递增 `permissionsVersion`、撤销 refresh token、写入 Outbox；如果当前任务只预留 payload，则需要从本任务的核心完成标准中移除“触发”表述。

3. 明确 JWT `expiresAt` 契约：修改 `JwtTokenProvider` 以增加 `expiresAt` claim，或在设计中明确以标准 `exp` claim 作为等价字段并同步调整任务验收口径。

4. 统一 `PermissionChangedEventPayload.accountId` 与领域模型的 `Long accountId` 类型，或在设计中说明事件协议选择字符串化 ID 的原因和转换边界。
