# 设计审查报告（v5 r2）

## 审查结果
REJECTED

## 发现

- **[一般]** — `TraceIdGlobalFilter` 设计为 Spring Cloud Gateway `GlobalFilter`，只能覆盖匹配 Gateway route 的请求，无法覆盖本轮要求中由本地 WebFlux handler/controller 承载的 `/ws/session-control`、`/doc.html`、`/v3/api-docs`、`/actuator/health` 等非 Gateway route 请求。任务要求“为所有请求生成/透传 `X-Trace-Id`”，且 `SessionControlWebSocketHandler` 还需要将 `traceId` 记录到本地 session；当前设计没有任何 `WebFilter` 或 session-control 握手逻辑保证这些本地入口获得 traceId。

- **[一般]** — `common-lib-core` 的 MVC 条件装配测试设计与依赖隔离约束存在冲突。设计要求 `common-lib-core/pom.xml` 不得出现 `spring-webmvc`，同时 `DependencyIsolationTest` 断言无直接 banned dependencies；但 `SecurityMvcSupportAutoConfigurationTest` 又要求使用真实 `WebMvcConfigurer` 并通过 `getBeansOfType(WebMvcConfigurer.class)` 验证发现和注册行为。若不引入 `spring-webmvc` 测试依赖，该测试无法编译或执行；若引入则违反设计自身和任务的依赖隔离约束。

## 修改要求

- 对 traceId 方案进行修订：将 traceId 生成/透传抽为覆盖所有 WebFlux exchange 的 `WebFilter`，或明确增加本地 `/ws/session-control`、OpenAPI/doc/actuator 入口的 traceId 处理；Gateway route 层仍可保留下游 header 注入，但本地入口必须有可验证契约。

- 修订 MVC 条件装配测试方案：明确如何在不让 `common-lib-core/pom.xml` 直接依赖 `spring-webmvc` 的前提下验证 MVC 条件成立路径，或将真实 MVC 集成验证移动到已有 MVC 服务模块并调整 `common-lib-core` 测试目标；依赖隔离测试需要与该方案保持一致。
