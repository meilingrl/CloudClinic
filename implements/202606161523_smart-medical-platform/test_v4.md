# 测试报告（v4）

## 输入

- 详细设计：`/root/work/implements/202606161523_smart-medical-platform/detail_v4.md`
- 实现报告：`/root/work/implements/202606161523_smart-medical-platform/code_v4.md`
- 项目根目录：`/root/work`

## 测试编写范围

本轮仅编写/修正测试，未修改 `src/main` 生产源码。

新增/修正测试文件：

- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/AuthApplicationServiceTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/AuthServiceApplicationTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/ServiceTokenGuardTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/config/AuthSecurityConfigTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/AuthControllerTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/InternalAuthControllerTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/domain/RefreshTokenTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilterTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/CurrentUserAuthenticationTokenTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/JsonAuthenticationEntryPointTest.java`

## 覆盖契约

- `AuthApplicationService`：登录成功/密码错误/禁用账号、角色切换成功/非法角色、refresh 成功/过期/撤销/tokenVersion 失效、logout 撤销刷新令牌、权限查询过滤启用权限、账号角色绑定身份字段变化、角色变化写完整 `PermissionChangedEvent` Outbox 契约、账号角色绑定默认角色不在集合/角色不存在/角色禁用拒绝路径、禁用账号写完整 `PermissionChangedEvent` Outbox 契约、角色权限替换写完整 `PermissionChangedEvent` Outbox 契约、角色权限替换角色不存在/角色禁用/权限不存在/权限禁用拒绝路径、权限集合未变化时不删除不保存不写 Outbox。
- `AuthServiceApplication`：启动类 JPA 扫描边界包含 auth/common entity 与 repository；`application.yml` 使用 `cloudclinic.jwt`、`cloudclinic.service-token` 前缀并能绑定创建 `JwtTokenProvider`、`ServiceTokenProvider`；首次建库/Flyway 初始化资源契约包含 `createDatabaseIfNotExist=true`、`create-schemas=true`、`his_auth` schema/default-schema、`CREATE SCHEMA IF NOT EXISTS his_auth` 与 `USE his_auth`。
- `ServiceTokenGuard`：缺失/空白/非 Bearer/空 token 的 `SERVICE_AUTH_REQUIRED`，Bearer token trim，audience=`auth-service` 校验委托，scope 校验委托，过期和 scope 不足错误透传。
- `AuthSecurityConfig`：公开 login/refresh、内部端点 permitAll；受保护 `/api/auth/**` 无 token 返回 `AUTH_REQUIRED`；有效 Bearer token 经过 JWT 过滤器后访问受保护端点；非 API/其他请求按 authenticated 规则返回 `AUTH_REQUIRED`；csrf/httpBasic/formLogin/logout 禁用；安全过滤链包含 `AuthJwtAuthenticationFilter` 且不包含禁用的交互式登录过滤器。
- `AuthController`：MockMvc 覆盖公开 login/refresh URL、HTTP 方法、请求体校验、Result 包装；受保护 switch-role/logout/me/permissions 绑定 `CurrentUserInfo` 中的 accountId/activeRole，currentUser 缺失兜底为 `AUTH_REQUIRED`，请求体校验失败返回 `VALIDATION_FAILED`。
- `InternalAuthController`：MockMvc 覆盖三个内部端点真实 HTTP 绑定；缺失 `Authorization` header 时进入 `ServiceTokenGuard.requireScope(null, ...)` 并返回 `SERVICE_AUTH_REQUIRED`；PathVariable/RequestHeader/请求体绑定正确；三个端点分别使用 `auth.account.bind`、`auth.account.disable`、`auth.permission.bind` scope；请求体校验失败返回 `VALIDATION_FAILED` 且不进入控制器方法。
- `RefreshToken`：可用性、过期/撤销/缺失过期时间边界、revoke 状态转换。
- `AuthJwtAuthenticationFilter`：公开 login/refresh、内部 auth、Swagger/OpenAPI/Knife4j/webjars、health 路径绕过用户 JWT 过滤器；无 token、无效 token、过期 token、账号不存在、账号 DISABLED/LOCKED、tokenVersion 失效、permissionsVersion 失效、有效 token 写入并清理 `CurrentUserHolder` 与 `SecurityContext`。
- `CurrentUserAuthenticationToken`：principal、credentials、authorities、authenticated 状态。
- `JsonAuthenticationEntryPoint`：HTTP 401 JSON `AUTH_REQUIRED` 响应。

## 编译检查

根据 `test_review_v4_r1.md` 审查反馈，修正
`backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/JsonAuthenticationEntryPointTest.java`：

- 测试用 `ObjectMapper` 注册 `JavaTimeModule`，匹配生产环境对 `Result.timestamp` 的序列化要求。
- `Content-Type` 断言改为 JSON media type 兼容判断，避免因 charset 参数导致契约外失败。

根据 `test_review_v4_r2.md` 审查反馈，修正：

- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilterTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/AuthApplicationServiceTest.java`

修正内容：

- 补充 `AuthJwtAuthenticationFilter.shouldNotFilter(...)` 的放行范围验证，覆盖公开端点、内部端点、文档端点和 health。
- 补充账号不存在返回 `AUTH_REQUIRED`、账号 `DISABLED`/`LOCKED` 返回 `STATE_CONFLICT` 的过滤器错误映射。
- 补充 `bindAccountRoles` 默认角色不在集合、角色不存在、角色禁用拒绝路径。
- 补充 `replaceRolePermissions` 角色不存在、角色禁用、权限不存在、权限禁用拒绝路径。
- 补充权限集合未变化时不删除绑定、不保存绑定、不查询受影响账号、不写 Outbox 的幂等短路验证。

根据 `test_review_v4_r3.md` 审查反馈，修正：

- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/AuthControllerTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/InternalAuthControllerTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/config/AuthSecurityConfigTest.java`

修正内容：

- 将用户侧控制器测试改为 MockMvc 层测试，覆盖 `/api/auth/login`、`/api/auth/refresh`、`/api/auth/switch-role`、`/api/auth/logout`、`/api/auth/me`、`/api/auth/permissions` 的 URL、HTTP 方法、请求体校验、`@CurrentUser` 参数绑定、Result 包装与错误码映射。
- 将内部控制器测试改为 MockMvc 层测试，覆盖 `/api/internal/auth/accounts/{accountId}/roles`、`/api/internal/auth/accounts/{accountId}/disable`、`/api/internal/auth/roles/{roleCode}/permissions` 的真实 `@RequestHeader(required = false)`、`@PathVariable`、`@Valid` 绑定行为。
- 补充三个内部端点缺失 `Authorization` header 的真实 HTTP 请求测试，断言 Spring MVC 不提前拦截，且由 `ServiceTokenGuard.requireScope(null, ...)` 返回 `SERVICE_AUTH_REQUIRED`。
- 新增 `AuthSecurityConfigTest`，覆盖 `SecurityFilterChain` 装配契约：公开端点和内部端点放行、受保护 auth 端点无 token 由 JWT 过滤器返回 `AUTH_REQUIRED`、有效 token 可通过 JWT 过滤器访问受保护端点、其他请求进入 authenticated 规则、csrf/httpBasic/formLogin/logout 禁用、JWT 过滤器已注册。

根据 `test_review_v4_r4.md` 审查反馈，修正：

- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/AuthApplicationServiceTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/AuthServiceApplicationTest.java`

修正内容：

- 对 `bindAccountRoles` 角色变化、`disableAccount`、`replaceRolePermissions` 写事件路径捕获 `OutboxEvent`，断言 `eventType`、`eventVersion`、`topic`、`routingKey`、`aggregateType`、`aggregateId`、`aggregateVersion`、`status`、`retryCount`。
- 反序列化 `payloadJson`，断言 `EventEnvelope` 的事件标识、事件类型、版本、producer、tenant、operator、business、aggregateVersion、idempotencyKey，以及 `PermissionChangedEventPayload.accountId/affectedRoles/oldPermissionsVersion/newPermissionsVersion/reason`。
- 新增启动与配置资源契约测试，覆盖 `AuthServiceApplication` 的 `@EntityScan`/`@EnableJpaRepositories` 扫描边界，`application.yml` 的 `cloudclinic.jwt`/`cloudclinic.service-token` 绑定与 Provider 创建，Flyway 首次建库初始化配置与 SQL 片段。

已执行完整单元测试：

```bash
cd /root/work/backend-services
mvn -pl auth-service -am test
```

结果：BUILD SUCCESS。

- `common-lib-core`：183 个测试通过，Failures: 0，Errors: 0，Skipped: 0。
- `common-lib`：184 个测试通过，Failures: 0，Errors: 0，Skipped: 0。
- `auth-service`：67 个测试通过，Failures: 0，Errors: 0，Skipped: 0。

## 审查反馈处理

- 已修正 `JsonAuthenticationEntryPointTest` 直接使用未注册 `JavaTimeModule` 的 `ObjectMapper` 导致运行期序列化失败的问题。
- 已修正 `test_review_v4_r2.md` 指出的 JWT 过滤器放行范围、账号不存在/非 ACTIVE 错误映射、内部权限维护拒绝路径和幂等短路覆盖缺口。
- 已修正 `test_review_v4_r3.md` 指出的 Controller 直接调用无法覆盖 MVC 绑定契约、安全链装配未覆盖的问题。
- 已修正 `test_review_v4_r4.md` 指出的 `PermissionChangedEvent` Outbox 跨服务契约断言不足，以及启动扫描、配置前缀、首次建库/Flyway 初始化契约未覆盖的问题。
- 已按审查要求执行 `cd /root/work/backend-services && mvn -pl auth-service -am test`，确认 auth-service 及依赖模块测试全部通过。
