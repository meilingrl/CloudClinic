# R1: 认证、网关、公共库、安全、服务间 token、权限缓存、前端认证入口

审查时间：2026-06-18 01:15:43 UTC

### 审查范围

- `docs/2_design.md`
- `backend-services/api-gateway/**`
- `backend-services/auth-service/**`
- `backend-services/common-lib/**`
- `backend-services/common-lib-core/**`
- `backend-services/*-service/**/SecurityConfig.java`
- `backend-services/*-service/**/ServiceTokenGuard.java`
- `backend-services/*-service/**/JwtAuthenticationFilter.java`
- `backend-services/patient-service/**` 中患者兼容登录相关实现
- `backend-services/billing-service/**`、`backend-services/notification-service/**` 中鉴权边界抽样
- `frontend/src/stores/auth.ts`
- `frontend/src/api/client.ts`
- `frontend/src/api/modules.ts`

### 发现

#### [严重] 网关未放行患者兼容登录入口，`POST /api/patient/login` 无法按设计匿名登录

- **位置**：`backend-services/api-gateway/src/main/resources/application.yml:98`
- **描述**：网关公共路径只配置了 `/api/auth/login` 和 `/api/auth/refresh`，`GatewayAuthenticationFilter` 对所有 `/api/**` 默认要求 JWT。设计要求 `POST /api/patient/login` 作为患者兼容登录入口经网关匿名访问 patient BFF，再由 BFF 用 service token 调 auth-service；当前请求会在网关层先返回 `AUTH_REQUIRED`，patient-service 的 `/api/patient/login` 控制器不可达。`/api/patient/register` 也存在同类网关放行缺口。
- **建议**：将 `POST /api/patient/login`、`POST /api/patient/register` 加入网关 public paths，并增加网关集成测试覆盖匿名患者登录、登录后 `/api/patient/info` 与 `/api/auth/me` 的完整链路。

#### [严重] 前端 API 在后端 5xx/网络失败时回落 mock，可绕过真实认证和真实业务断言

- **位置**：`frontend/src/api/client.ts:20`
- **描述**：`request` 对所有网络错误和 5xx 返回 `fallback()`，而 `authApi.login/switchRole/me` 的 fallback 是 `mockLogin`，工作台操作 fallback 直接返回 `{ ok: true }`。当 auth-service 或网关不可用、超时或返回 500 时，前端会把 mock access token 写入登录态，形成“认证成功”的假象，也会掩盖验收脚本对真实事件、权限和状态推进的失败。
- **建议**：生产路径移除默认 fallback；如需教学演示 mock，应由显式 `VITE_ENABLE_MOCK=true` 控制，并禁止认证、支付、退款、权限变更等安全敏感接口 fallback 成功。

#### [严重] billing 公共 REST 接口缺少用户鉴权和本人/角色校验，任意已登录用户可越权查询或推进收费退款

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java:20`
- **描述**：billing 安全配置对 `.anyRequest().permitAll()` 放行，公共 `BillingController` 也没有 `@CurrentUser` 参数或角色/本人校验。例如 `GET /api/billing/charge-bills?patientId=...` 直接信任请求参数，支付、退款审批、发票、日结确认等写接口也未绑定收费员/患者/管理员权限。即便经网关带 JWT，业务服务仍无法阻止患者读取他人账单或普通角色调用收费员接口。
- **建议**：billing 公共 API 改为 authenticated，接入 JWT 过滤器和 `@CurrentUser`；按 activeRole、patientId/staffId、收费员/管理员权限分别校验列表、支付、退款审批、发票和日结操作。内部 `/api/internal/billing/**` 保留 service token scope 校验。

#### [严重] notification REST 接口以 `accountId` 请求参数决定数据归属，存在跨账号通知读取和已读越权

- **位置**：`backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/controller/NotificationController.java:27`
- **描述**：`/api/notifications`、`/pull`、`/read` 都从 query 参数读取 `accountId`，没有 `@CurrentUser`，安全配置也对 `.anyRequest().permitAll()` 放行。经网关访问时，网关只校验 JWT 并透传请求，不会约束 query 中的 `accountId` 必须等于 token accountId，因此任意登录用户可以拉取或标记他人通知。
- **建议**：通知 REST 改为 authenticated，控制器只使用 `CurrentUserInfo.accountId` 作为数据归属；管理员代查另建受控接口并校验权限。补充“携带 A 用户 JWT 查询 B 用户 accountId 返回 FORBIDDEN”的测试。

#### [严重] 网关和业务服务未按 `permissionsVersion/tokenVersion` 拒绝旧 token，权限变更后旧 JWT 仍可访问非 auth 服务

- **位置**：`backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayJwtVerifier.java:20`
- **描述**：网关只解析 JWT 签名、过期时间和基础 claims，不校验 `permissionsVersion`/`tokenVersion` 是否仍是账号最新版本；多数业务服务 JWT filter 也只是解析 claims 后放入 `CurrentUserHolder`。auth-service 自身会在 `AuthJwtAuthenticationFilter` 比对数据库版本，但非 auth 路由不会经过该逻辑。角色变更、账号禁用或权限绑定变更后，旧 access token 在过期前仍可访问业务服务，违背设计中“权限缓存按版本失效，旧 token 可被拒绝或要求刷新”的要求。
- **建议**：在网关实现账号版本校验缓存/内省机制，消费 `PermissionChangedEvent` 或调用 auth-service 校验 tokenVersion/permissionsVersion；业务服务至少在高风险写接口二次校验版本或依赖统一网关校验，并补充旧 token 被拒绝的网关与业务测试。

#### [一般] authStore 从 localStorage 推断登录态和全量角色，未通过 refresh/me/permissions 恢复权限事实

- **位置**：`frontend/src/stores/auth.ts:13`
- **描述**：`restore()` 只要本地有 token 和 role 就构造 profile，并硬编码所有角色；getter 在无 profile 时也返回所有角色和默认演示账号。设计要求 authStore 只能通过 login/refresh/me/permissions/switch-role/logout 恢复登录态和权限快照，不能从本地缓存推断权限事实。当前前端路由和菜单会在未校验 token 是否过期、账号是否禁用、权限版本是否失效的情况下展示所有工作台入口。
- **建议**：本地只持久化必要 token；启动时调用 `/api/auth/me` 和 `/api/auth/permissions`，401/403/权限版本过期时清理会话；角色列表和权限点只使用服务端响应。实现 refresh token 持久化和自动刷新逻辑。

#### [一般] 前端 logout 未调用后端 `/api/auth/logout`，refresh token 不会被撤销

- **位置**：`frontend/src/stores/auth.ts:49`
- **描述**：`logout()` 仅删除 localStorage；`authApi` 也没有 refresh、permissions、logout 方法。后端已经实现 `POST /api/auth/logout` 撤销刷新令牌，但前端退出不会触发，导致已签发 refresh token 继续有效，不符合 refresh/logout/me/permissions 的认证入口设计。
- **建议**：补齐 `authApi.refresh/logout/permissions`，退出时先调用 `/api/auth/logout`，失败也本地清理；登录时持久化 refresh token，并在 access token 过期或权限版本过期时走 refresh 或强制重新登录。

#### [一般] service token 校验未验证 `traceId` claim 与 `X-Trace-Id` 请求头一致

- **位置**：`backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/ServiceTokenProvider.java:48`
- **描述**：`ServiceTokenProvider.parseAndValidate` 只校验签名、exp 和 aud，`ServiceTokenGuard.requireScope` 只校验 scope。设计要求目标服务校验签名、aud、exp、scope 和 traceId 一致性；虽然调用方会同时发送 token claim 与 `X-Trace-Id` header，但目标端没有接收 header 参与校验，无法发现跨请求 token 复用或审计 trace 被替换。
- **建议**：将 `ServiceTokenGuard.requireScope` 扩展为接收 `X-Trace-Id`，统一校验 claims.traceId 与请求头一致；缺失或不一致返回 `SERVICE_AUTH_REQUIRED` 或专用错误码。所有内部控制器和测试同步更新。

#### [一般] `/api/auth/login` DTO 不支持 `loginType/activeRole`，正式患者登录与登录即选角色契约缺失

- **位置**：`backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/dto/LoginRequest.java:5`
- **描述**：设计要求正式 `POST /api/auth/login(loginType=PATIENT)` 与患者兼容入口 DTO 同构，多角色账号可按请求角色登录或随后切换。当前 `LoginRequest` 只有 username/password，`AuthApplicationService.login` 总是使用账号默认角色；前端对 staff 登录发送的 `activeRole` 字段会被后端忽略，正式 auth-service 患者登录入口也无法表达 `loginType=PATIENT`。
- **建议**：扩展 LoginRequest 增加 `loginType` 和可选 `activeRole`，服务端校验请求角色属于账号且角色启用；支持 `loginType=PATIENT` 签发 PATIENT token，并确保响应与 `/api/patient/login` 字段同构。

### 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 5 |
| 一般 | 4 |
| 轻微 | 0 |

### 总评

R1 范围内已经具备 JWT 签发、refresh/logout/me/permissions、患者 BFF 调 auth-service、service token aud/scope 和网关 WebSocket 认证等基础骨架，但安全边界尚未闭合。最需要优先处理的是网关患者登录兼容入口不可达、前端 mock fallback 掩盖真实认证、billing/notification 公共接口越权，以及权限版本变更后旧 token 在非 auth 服务继续可用。修复后应补充以网关为入口的端到端认证、角色切换、权限失效、患者兼容登录和跨账号越权测试。
