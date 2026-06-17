# 设计审查报告（v4 r2）

## 审查结果
REJECTED

## 发现

- **[一般]** 内部端点的缺失 service token 错误契约不可实现。`InternalAuthController` 三个方法都使用 `@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization`，Spring MVC 默认要求该 header 必须存在；当请求缺少 `Authorization` 时，请求会在进入方法和 `ServiceTokenGuard.requireScope(...)` 前抛出 `MissingRequestHeaderException`。当前公共 `GlobalExceptionHandler` 没有专门处理该异常，会落入通用异常处理并返回 `INTERNAL_ERROR`，而设计要求 service token 缺失返回 `SERVICE_AUTH_REQUIRED`，且测试设计明确覆盖“service token 缺失”。

- **[一般]** `bindAccountRoles` 对 JWT claim 相关字段变更缺少 token 失效策略。设计允许内部入口修改 `patientId`、`staffId`、`departmentId`、`profileId`、`tenant`，这些字段都是 access token claim，但行为契约只在角色集合或默认角色变化时递增 `permissionsVersion`。如果仅发生员工/患者/科室/租户绑定变化，旧 access token 的 `tokenVersion` 和 `permissionsVersion` 仍然有效，`AuthJwtAuthenticationFilter` 会继续接受携带旧身份上下文的 token，导致后续服务读取到过期的账号绑定信息。

## 修改要求

1. 将内部端点的 `Authorization` header 设计为可缺省输入，例如 `@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)`，确保缺失、格式错误、过期、scope 不足都统一进入 `ServiceTokenGuard` 或明确异常映射，并按设计返回 `SERVICE_AUTH_REQUIRED` / `SERVICE_TOKEN_EXPIRED` / `SERVICE_SCOPE_DENIED`。

2. 明确 `bindAccountRoles` 对所有会进入 JWT claim 的账号绑定字段的变更处理。至少在 `patientId`、`staffId`、`departmentId`、`profileId`、`tenant` 变化时递增 `tokenVersion` 以使旧 access token 失效；如果这些变更也影响权限快照或缓存键，则同步说明是否递增 `permissionsVersion` 和是否写 `PermissionChangedEvent`。
