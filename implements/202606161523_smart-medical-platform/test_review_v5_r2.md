# 测试审查报告（v5 r2）

## 审查结果
REJECTED

## 发现
- **[严重]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/RouteConfigurationTest.java` — 当前路由测试无法加载 Spring 上下文，完整验收命令 `mvn -q -pl common-lib-core,auth-service,api-gateway -am test` 失败，测试集不能作为有效门禁。
- **[严重]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java` — classpath 禁用依赖断言误把允许的 `spring-boot-starter-webflux` 命中为禁用的 `spring-boot-starter-web`，导致测试必然失败，依赖隔离测试不可用。
- **[严重]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/auth/GatewayTokenExtractorTest.java` — 空白 query token 用 `%20%20` 构造 URI，但当前提取逻辑返回字面值 `%20%20`，测试执行失败；token 提取契约测试未通过。

## 修改要求（仅 REJECTED 时）
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/RouteConfigurationTest.java:23`：`@SpringBootTest(... webEnvironment = NONE)` 会设置 `spring.main.web-application-type=none`，但 Gateway WebFlux 自动配置仍尝试创建依赖 `ServerProperties` 的 Netty 配置 bean，导致 `No qualifying bean of type 'org.springframework.boot.autoconfigure.web.ServerProperties'`。应改为能稳定加载 WebFlux Gateway 配置的测试上下文，或用 `ApplicationContextRunner` 显式导入必要自动配置/属性 bean，确保该测试可执行并真实验证 `GatewayProperties` 与 `RouteDefinitionLocator`。
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java:16` 与 `:60`：用裸字符串 `doesNotContain("spring-boot-starter-web")` 会匹配合法依赖 `spring-boot-starter-webflux`。应按 Maven artifact 边界解析 classpath 或匹配路径片段 `/spring-boot-starter-web/`、artifact 文件名边界，避免误杀 WebFlux starter，同时继续禁止真正的 MVC/Tomcat/JPA/Flyway/DB 依赖。
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/auth/GatewayTokenExtractorTest.java:60`：测试期望空白 query token 被判空，但当前用 `URI.create(...access_token=%20%20)` 调用 URI 重载时未验证 URL 解码后的空白语义，执行结果为包含 `%20%20`。应修正测试或实现，使 `access_token` query 参数按 WebFlux/URI 契约正确解码、trim 并拒绝空白 token；修正后必须重新运行完整测试命令通过。
