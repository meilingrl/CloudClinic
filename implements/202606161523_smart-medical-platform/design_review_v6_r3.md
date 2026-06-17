# 设计审查报告（v6 r3）

## 审查结果
REJECTED

## 发现

- **[一般]** 内部 `reserve-preview` 端点的缺失 service token 错误契约不可稳定实现。`InternalScheduleController` 的方法签名写为 `@RequestHeader("Authorization") String authorization`，Spring MVC 默认 `required=true`，当后续服务漏传 `Authorization` 时，请求会在进入 Controller 和 `ServiceTokenGuard.requireScope(...)` 前抛出 `MissingRequestHeaderException`。当前公共 `GlobalExceptionHandler` 没有专门映射该异常，会落入通用异常处理返回 `INTERNAL_ERROR`，而设计的错误处理要求 service token 缺失返回 `SERVICE_AUTH_REQUIRED`。同类问题在既有 auth-service 设计和实现中已通过 `@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)` 规避，catalog 设计应保持一致。

## 修改要求（仅 REJECTED 时）

- 将 `InternalScheduleController.reservePreview` 的 `Authorization` header 设计为可缺省输入，例如 `@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization`，确保缺失、空白、非 Bearer、过期和 scope 不足都进入 `ServiceTokenGuard.requireScope(...)` 或有明确异常映射，并按 `SERVICE_AUTH_REQUIRED` / `SERVICE_TOKEN_EXPIRED` / `SERVICE_SCOPE_DENIED` 等 service-token 错误返回。
- 同步补充 `InternalScheduleControllerTest` 的 MockMvc 覆盖：缺失 `Authorization` header 时不被 Spring MVC 提前拦截，必须调用 `ServiceTokenGuard.requireScope(null, "catalog.schedule.reserve-preview")` 并返回 `SERVICE_AUTH_REQUIRED`。
