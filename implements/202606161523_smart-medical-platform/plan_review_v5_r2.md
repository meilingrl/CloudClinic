# 计划审查报告（v5 r2）

## 审查结果
REJECTED

## 发现
- **[严重]** — `task_v5.md` 要求 `api-gateway` 依赖 `common-lib-core` 且不得引入 `spring-boot-starter-web`/MVC/JPA，但当前 `common-lib-core` 的 POM 直接依赖 `spring-boot-starter-web` 和 Knife4j WebMVC UI，并且自动配置 `SecurityAutoConfiguration` 实现 `WebMvcConfigurer`、引用 `HandlerMethodArgumentResolver`。按当前任务边界只创建 `backend-services/api-gateway/` 时，Gateway WebFlux 模块会通过 `common-lib-core` 传递引入 servlet/MVC 依赖，违反任务自身的依赖隔离要求，并且可能触发 Spring Cloud Gateway WebFlux 与 MVC classpath 冲突，导致网关无法启动或测试无法满足“无 MVC”契约。

## 修改要求（仅 REJECTED 时）
- 修正 `api-gateway` 任务对 `common-lib-core` 的依赖策略：要么在本轮任务中明确允许并要求先改造 `common-lib-core` 为 WebFlux/Servlet 中立的核心库（例如拆出 MVC 参数解析和 WebMVC OpenAPI 配置、按条件自动配置），要么在 `api-gateway` POM 中明确排除传递的 Web/MVC/Knife4j WebMVC 依赖并补充可启动的 JWT/Jackson/OpenAPI 替代配置。任务文件还应把依赖隔离测试写成硬性验收，确保 `api-gateway` classpath 不包含 `spring-boot-starter-web`、`spring-webmvc`、Tomcat、JPA/Flyway/数据库依赖。
