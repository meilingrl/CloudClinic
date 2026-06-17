# 任务指令（v5）

## 动作
NEW

## 任务描述
创建 `api-gateway`（端口 8080）服务骨架，使用 Spring Cloud Gateway Server WebFlux 作为统一入口。本轮必须先处理 `common-lib-core` 的 WebFlux/Servlet 依赖隔离，再创建网关模块，避免 WebFlux Gateway 与 Spring MVC/Servlet classpath 冲突。包含：

1. 改造 `backend-services/common-lib-core/` 为 WebFlux/Servlet 中立核心库：
   - `common-lib-core/pom.xml` 不得直接依赖 `spring-boot-starter-web`、`spring-webmvc`、Tomcat、Knife4j WebMVC UI、JPA、Flyway 或数据库驱动
   - 保留可被 servlet 服务和 WebFlux 服务共同复用的 `Result`、`ErrorCode`、`BusinessException`、`JacksonConfig`、`JwtTokenProvider`、`ServiceTokenProvider`、`SecurityConstants` 等核心能力
   - 将 `GlobalExceptionHandler`、`CurrentUserArgumentResolver`、`SecurityAutoConfiguration` 中所有 Spring MVC 专属依赖改为条件装配，或拆分为仅在 MVC classpath 与 servlet web application 下生效的配置；不得让 WebFlux 网关启动时加载 MVC `WebMvcConfigurer` / `HandlerMethodArgumentResolver`
   - `OpenApiConfig` 不得依赖 Knife4j WebMVC UI starter；如需保留 `OpenAPI` bean，应只依赖 swagger model/API 级别类型，或移到各 MVC 服务本地配置
   - 修正 common-lib-core 现有测试，使其同时覆盖核心能力可用、MVC 自动配置仅在 MVC 条件下生效、无 MVC classpath 时核心自动配置可用
2. 创建 Maven 模块 `backend-services/api-gateway/`，父工程注册该模块。网关依赖 `common-lib-core`、`spring-cloud-starter-gateway-server-webflux`、WebFlux/actuator/test/openapi 聚合所需的 WebFlux 兼容依赖；不得引入 `spring-boot-starter-web`、`spring-webmvc`、Tomcat、JPA、Flyway 或业务数据库依赖
3. Spring Boot 启动类 `ApiGatewayApplication`
4. `application.yml`：端口 8080、应用名、Gateway 静态 routes、CORS、JWT、长连接超时、actuator health、Knife4j/OpenAPI 聚合配置
5. 路由转发：`/api/auth/**` 到 auth；`/api/catalog/**`、`/api/doctor/**` 到 catalog；`/api/patient/**`、`/api/triage/**` 到 patient；`/api/registrations/**`、`/api/registration/**` 到 registration；`/api/outpatient/**` 到 outpatient；`/api/medical-tech/**` 到 medical-tech；`/api/treatment/**` 到 treatment；`/api/prescriptions/**`、`/api/prescription/**` 到 prescription；`/api/billing/**` 到 billing；`/api/pharmacy/**` 到 pharmacy；`/api/medical-records/**`、`/api/medical-record/**`、`/api/case-archives/**` 到 medical-record；`/api/ai/**` 到 ai；`/api/notifications/**` 到 notification；`/api/ops/**` 到 ops
6. WebSocket route：`/ws/notifications` 优先代理到 `ws://notification-service:8113/ws/notifications`；握手阶段网关需从 `access_token` query、`Authorization` 或 `Sec-WebSocket-Protocol` 提取用户 JWT，完成签名/过期/基础 claims 初校验、traceId 注入和账号 header 透传后再转发，且保留原始 token 供 `notification-service` 二次校验
7. 本地 WebSocketHandler：`/ws/session-control` 由网关本地承载，不转发、不落通知表、不进入服务发现；支持从 `access_token` query、`Authorization` 或 `Sec-WebSocket-Protocol` 提取 token，校验 JWT 后绑定 `accountId + clientSessionId`，支持 PING/PONG 心跳和基础 session 生命周期
8. Gateway WebFlux filter：为所有请求生成/透传 `X-Trace-Id`；公开放行 `/actuator/health`、`/doc.html`、`/webjars/**`、`/v3/api-docs/**`、`/api/auth/login`、`/api/auth/refresh`；对其他 REST 和 WebSocket 入口做 JWT 签名/过期/基础 claims 初校验，但 `/api/ai/stream-sessions/{id}/events` SSE 读取入口不得要求普通用户 JWT，必须按 `streamAccessToken` 规则放行到 `ai-service`，由 `ai-service` 校验 session、owner、scene、businessObject、expiresAt 和只读 scope
9. 下游 header 透传：保留 `Authorization`，并注入/透传 `X-Trace-Id`、`X-Account-Id`、`X-Active-Role`、`X-Tenant`、`X-Permissions-Version`
10. CORS 配置：网关作为唯一浏览器 CORS 入口，允许前端本地开发域名访问 `/api/**` 与 `/ws/**`
11. Knife4j/OpenAPI 聚合入口：提供网关文档入口与下游服务 `/v3/api-docs` 地址配置，至少覆盖 auth/catalog/patient/registration/outpatient/medical-tech/treatment/prescription/billing/pharmacy/medical-record/ai/notification/ops。实现必须使用 WebFlux 兼容方案，不得通过 Knife4j WebMVC starter 把 MVC 依赖带入网关
12. 统一错误响应：JWT 缺失/无效/过期、WebSocket 握手失败返回 common-lib-core `Result`/`ErrorCode` 风格 JSON 或标准 close status
13. 单元测试覆盖：common-lib-core 依赖隔离与条件装配、api-gateway 依赖隔离、路由配置契约、CORS 配置、traceId filter、JWT filter 放行/拒绝/claims header 注入、`/api/ai/stream-sessions/{id}/events` 不要求普通用户 JWT 且按 `streamAccessToken` 透传到 ai-service、`/ws/session-control` token 提取与握手拒绝、`/ws/notifications` route URI、`/ws/notifications` 从 `access_token` query / `Authorization` / `Sec-WebSocket-Protocol` 三种入口提取 token 并拒绝无效握手、OpenAPI 聚合配置
14. 硬性验收：必须有测试或构建期断言证明 `api-gateway` runtime/test classpath 不包含 `spring-boot-starter-web`、`spring-webmvc`、`spring-boot-starter-tomcat`/Tomcat、JPA/Flyway/数据库依赖；同时证明 `common-lib-core` 对网关不传递上述依赖

预期文件路径：`backend-services/common-lib-core/`、`backend-services/api-gateway/`

## 选择理由
api-gateway 是前端统一入口，后续 catalog、patient、registration、billing、notification 等服务都依赖它进行统一路由、CORS、JWT 初校验、长连接代理和文档聚合。上一轮已完成 auth-service 与 JWT claims 格式，本轮可以基于 `JwtTokenProvider` 完成网关入口层。

当前 `common-lib-core` 仍直接携带 Spring MVC 与 Knife4j WebMVC UI 依赖，并且 `SecurityAutoConfiguration` 实现 `WebMvcConfigurer`。如果只创建 `api-gateway`，WebFlux Gateway 会通过 `common-lib-core` 传递引入 servlet/MVC 依赖，违反网关技术约束并存在启动冲突风险。因此本轮必须把 common-lib-core 调整为 WebFlux/Servlet 中立，再实现 api-gateway。

## 任务上下文

### 需求摘录
- 前端只访问 `api-gateway`，REST、SSE、WebSocket、Knife4j 聚合入口、JWT 登录、角色路由和服务级 API 文档均经网关统一暴露
- `api-gateway` 使用 Spring Cloud Gateway Server WebFlux，不能使用 Gateway Server Web MVC 代理 WebSocket
- CORS 统一由网关处理
- `/ws/notifications` 由网关代理到 `notification-service`
- `/ws/session-control` 由网关本地 WebFlux WebSocketHandler 承载，不转发到 `notification-service`
- 网关向下游透传 `Authorization`、`X-Trace-Id`、`X-Account-Id`、`X-Active-Role`、`X-Tenant`、`X-Permissions-Version`
- SSE `/api/ai/stream-sessions/{id}/events` 通过 `/api/ai/**` 路由到 ai-service，浏览器 EventSource 使用 `?streamAccessToken=...` 读取授权；网关只做 trace、限流和路由，不以普通用户 JWT 作为 SSE 读取授权，不得改写响应体或破坏 `text/event-stream`

### 设计摘录（2_design.md / 3_technical_design.md）
- 网关 route 使用路径前缀路由，兼容路径也必须显式配置：`/api/doctor/**`、`/api/registration/**`、`/api/triage/**`、`/api/prescription/**`、`/api/medical-record/**`
- `/ws/notifications` route 目标 URI 使用 `ws://notification-service:8113/ws/notifications`
- `/ws/notifications` 握手认证需兼容 `access_token` query、`Authorization` 和 `Sec-WebSocket-Protocol`；网关做初步 JWT 校验，`notification-service` 仍需二次校验，不得只信任透传 header
- `/ws/session-control` 本地 handler mapping 优先级高于任何 gateway route
- `/ws/session-control` 握手 URL 固定为 `/ws/session-control?access_token=...`，也允许 `Authorization` 或 `Sec-WebSocket-Protocol` 传 token
- session-control 消息 schema 后续需支持 `type`、`messageId`、`accountId`、`permissionsVersion`、`tokenVersion`、`reason`、`issuedAt`、`dedupeKey`、`traceId`、`payload`；本轮至少建立通道、认证、心跳和 session 生命周期
- 长连接配置：SSE/WebSocket response/read timeout 30 分钟或更高；WebSocket route 保留 `Upgrade`、`Connection`、`Sec-WebSocket-*` 头

## 已有代码上下文

### 父工程
- `backend-services/pom.xml` 已有模块：`common-lib-core`、`common-lib`、`auth-service`
- 版本已统一：Spring Boot 3.5.15、Spring Cloud 2025.0.3、Spring AI 1.1.8、Knife4j 4.5.0、Java 17

### common-lib-core 当前状态与可复用能力
- `common-lib-core/pom.xml` 当前直接依赖 `spring-boot-starter-web` 与 `knife4j-openapi3-jakarta-spring-boot-starter`，会传递 `spring-webmvc`、Tomcat、Knife4j WebMVC UI；本轮必须移除或隔离这类传递依赖
- `SecurityAutoConfiguration` 当前实现 `WebMvcConfigurer`，引用 `HandlerMethodArgumentResolver`；本轮必须改为 MVC 条件装配或拆出 MVC 专属配置，确保 WebFlux 网关不加载 MVC 配置
- `CurrentUserArgumentResolver` 当前是 MVC 参数解析器；应只在 MVC 应用中装配，不应成为 WebFlux 网关必需类型
- `GlobalExceptionHandler` 当前面向 MVC 异常处理；应只在 MVC 条件下生效，网关自身错误响应由 WebFlux filter/handler 实现
- `JwtTokenProvider`：可解析/校验用户 JWT，提取 accountId、activeRole、roles、patientId、staffId、departmentId、profileId、tenant、permissionsVersion、tokenVersion、expiresAt
- `JwtProperties`：`cloudclinic.jwt` 配置绑定
- `SecurityConstants`：统一安全相关 header 常量
- `Result<T>`、`ErrorCode`、`ErrorDetail`：统一错误响应结构
- `JacksonConfig`：Java Time JSON 序列化配置

### auth-service 已完成
- `POST /api/auth/login`、`POST /api/auth/refresh` 为公开入口，其他 `/api/auth/**` 需要用户 JWT
- access token claims 已包含 `expiresAt`
- 演示账号、角色和权限种子数据已通过 Flyway 提供
- auth-service 是 Spring MVC + JPA 服务；common-lib-core 解耦后必须保证 auth-service 相关测试仍能通过，必要时 auth-service 显式补充 MVC/OpenAPI 依赖

## RETRY 说明（仅 RETRY 时）
不适用。

## 修订说明（v5 r1）
| 审查意见 | 修改措施 |
|---------|---------|
| `plan.md` 中 auth-service 和 api-gateway 的轮次状态不一致，出现 `R4 NEW auth-service` 残留以及重复的 `R5 PASSED auth-service` / `R5 NEW api-gateway` 记录 | 已将 auth-service 对齐为唯一的 `R4 PASSED auth-service 骨架 + 认证授权`，保留唯一的 `R5 NEW api-gateway 骨架（WebFlux + 路由 + CORS + JWT初校验 + Knife4j聚合）`，并移除末尾重复的 `R5` 记录，使当前 `task_v5.md` 与计划状态一一对应 |

## 修订说明（v5 r2）
| 审查意见 | 修改措施 |
|---------|---------|
| `api-gateway` 要求依赖 `common-lib-core` 且不得引入 MVC/JPA，但 `common-lib-core` 当前直接依赖 `spring-boot-starter-web`、Knife4j WebMVC UI，并有 MVC 自动配置，导致 WebFlux Gateway 可能传递引入 servlet/MVC 依赖并启动冲突 | 将本轮任务边界修订为先改造 `common-lib-core` 为 WebFlux/Servlet 中立核心库，再创建 `api-gateway`；明确要求移除或条件隔离 MVC/Knife4j WebMVC 依赖，MVC 参数解析和 MVC 异常处理只在 MVC 条件下装配 |
| 任务缺少依赖隔离硬性验收 | 新增硬性验收：必须有测试或构建期断言证明 `api-gateway` classpath 不包含 `spring-boot-starter-web`、`spring-webmvc`、Tomcat、JPA、Flyway、数据库依赖，并证明 `common-lib-core` 不向网关传递这些依赖 |

## 修订说明（v5 r3）
| 审查意见 | 修改措施 |
|---------|---------|
| `/api/ai/stream-sessions/{id}/events` SSE 入口未排除普通用户 JWT 初校验，可能拦截浏览器 EventSource 按 `streamAccessToken` 建立的 AI 流式读取连接 | 将 Gateway filter 规则修订为：SSE 读取入口不要求普通用户 JWT，按 `streamAccessToken` 规则放行到 `ai-service`，由 `ai-service` 校验 session、owner、scene、businessObject、expiresAt 和只读 scope；同步补充测试契约 |
| `/ws/notifications` 握手认证未明确三种取 token 入口，可能导致浏览器 WebSocket 通道不可用或不可测试 | 将 `/ws/notifications` route 修订为支持从 `access_token` query、`Authorization`、`Sec-WebSocket-Protocol` 提取用户 JWT，网关初校验后转发并保留 token 供 `notification-service` 二次校验；同步补充握手拒绝和三入口覆盖测试 |
