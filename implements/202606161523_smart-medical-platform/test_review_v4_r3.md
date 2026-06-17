# 测试审查报告（v4 r3）

## 审查结果
REJECTED

## 发现

- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/InternalAuthControllerTest.java` — 测试通过直接调用 Controller 方法来验证缺失 `Authorization` header 能进入 `ServiceTokenGuard`，无法覆盖 Spring MVC 对 `@RequestHeader(required = false)` 的真实绑定行为。即使生产代码把 `required = false` 改回默认 required，当前测试仍会通过，但运行时请求会被 MVC 提前拦截，偏离 `detail_v4.md` 中“缺失 header 必须进入 ServiceTokenGuard 并返回 SERVICE_AUTH_REQUIRED”的契约。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/AuthControllerTest.java`、`backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/InternalAuthControllerTest.java` — HTTP 边界测试均为普通对象直接调用，未验证 `@RequestMapping` / HTTP 方法 / `@Valid` / `@RequestHeader` / `@PathVariable` 等 MVC 契约。设计要求控制器提供用户侧和内部维护 HTTP API，并由 Bean Validation + 全局异常处理返回 `VALIDATION_FAILED`；当前测试无法发现路径、方法、请求体校验或参数绑定层面的回归。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilterTest.java` — 仅单测了 `AuthJwtAuthenticationFilter` 自身，未覆盖 `AuthSecurityConfig` 的 `SecurityFilterChain` 装配契约：permitAll 路径、其他请求 authenticated、stateless、csrf/httpBasic/formLogin/logout 禁用、以及过滤器被注册到 `UsernamePasswordAuthenticationFilter` 前。过滤器逻辑正确并不等价于运行时安全链正确，安全链配置回归时当前测试可能全部通过。

## 修改要求（仅 REJECTED 时）

- 对 `InternalAuthControllerTest`：改用 `@WebMvcTest(InternalAuthController.class)` 或等价 MockMvc 测试，发起真实 HTTP 请求覆盖三个内部端点缺失 `Authorization` header 的路径，断言请求不会被 Spring MVC 提前拦截，并由 `ServiceTokenGuard.requireScope(null, ...)` 产生 `SERVICE_AUTH_REQUIRED`。
- 对 Controller HTTP 契约：为 `AuthController`、`InternalAuthController` 增加 MockMvc 层测试，覆盖设计中的 URL、HTTP 方法、请求体校验失败、PathVariable/RequestHeader 绑定、Result 包装与错误码映射。
- 对 `AuthSecurityConfig`：增加安全链装配测试，验证公开端点和内部端点 permitAll、受保护 `/api/auth/**` 端点无 token 返回 `AUTH_REQUIRED`、非 API 端点/其他请求按设计进入 authenticated 规则，并确认 csrf/httpBasic/formLogin/logout 禁用及 JWT 过滤器生效。
