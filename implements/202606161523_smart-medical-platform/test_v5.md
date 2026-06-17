# 测试报告（v5）

## 修订说明（TR=3）

- 采纳 `test_review_v5_r2.md` 关于路由测试上下文、网关依赖隔离 classpath 判断和空白 query token 用例的意见。
- `RouteConfigurationTest` 使用真实 WebFlux 随机端口测试上下文加载 Gateway 自动配置，继续验证 `GatewayProperties` 与 `RouteDefinitionLocator` 的路由绑定。
- `ApiGatewayDependencyIsolationTest` 将 runtime/test classpath 断言改为按 classpath 条目文件名边界判断 artifact，避免将合法的 `spring-boot-starter-webflux` 误判为禁用的 `spring-boot-starter-web`。
- `GatewayTokenExtractorTest` 使用 `MockServerHttpRequest.queryParam("access_token", "  ")` 表达 WebFlux 已解析 query 参数下的空白 token 语义，验证 trim 后返回 empty。
- 覆写原 `test_v5.md`，未创建新版本号文件。
- 本轮仅修改测试代码与测试报告，未修改 `src/main` 生产源码。

## 输入

- 详细设计：`/root/work/implements/202606161523_smart-medical-platform/detail_v5.md`
- 实现报告：`/root/work/implements/202606161523_smart-medical-platform/code_v5.md`
- 项目根目录：`/root/work`
- 审查文件：`/root/work/implements/202606161523_smart-medical-platform/test_review_v5_r2.md`

## 测试编写范围

新增或修订测试文件：

- `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/DependencyIsolationTest.java`
- `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/exception/CommonMvcExceptionAutoConfigurationTest.java`
- `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfigurationTest.java`
- `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/CurrentUserWebMvcConfigurerFactoryBeanTest.java`
- `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/config/OpenApiConfigTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/CommonLibCoreMvcAutoConfigurationIntegrationTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/RouteConfigurationTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ActuatorExposureTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/TraceIdLocalEndpointIntegrationTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/SseStreamAccessTokenBypassTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/NotificationWebSocketAuthTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/config/CorsConfigTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/TraceIdWebFilterTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/auth/GatewayTokenExtractorTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/auth/GatewayJwtVerifierTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ws/SessionControlSessionRegistryTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ws/SessionControlHandshakeAuthenticatorTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ws/SessionControlWebSocketTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/openapi/OpenApiAggregationControllerTest.java`
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/openapi/DocHtmlControllerTest.java`

## 覆盖契约

- `common-lib-core` 中立化：覆盖 core POM 禁用 WebMVC/Tomcat/JPA/Flyway/DB/Knife4j WebMVC starter 直接依赖；覆盖无 MVC classpath 下 security provider 正常创建且 MVC resolver/configurer 与异常 advice 不装配；覆盖 FactoryBean 对象类型、单例代理和 `addArgumentResolvers` 委托；覆盖 OpenAPI bean 仅依赖 Swagger model。
- `auth-service` MVC 集成：在已有 MVC 服务 classpath 下验证 `CurrentUserArgumentResolver`、可按 `WebMvcConfigurer` 类型发现的代理和 `GlobalExceptionHandler` 条件装配真实生效。
- `api-gateway` 路由配置：通过 Spring Boot WebFlux Gateway 测试上下文验证 `spring.cloud.gateway.server.webflux.routes` 实际绑定到 `GatewayProperties` 与 `RouteDefinitionLocator`；覆盖 14 个 REST route 的 URI/Path 谓词、`/ws/notifications` 的 `ws://notification-service:8113/ws/notifications` 路由，并断言旧 `spring.cloud.gateway.routes` 键未参与配置。
- `api-gateway` 依赖隔离：覆盖 POM 直接依赖与 surefire test/runtime classpath；断言 WebMVC、Tomcat、JPA、Hibernate、Flyway、MySQL、Knife4j WebMVC 关键 artifact/class 均不存在。
- `api-gateway` Actuator：运行时使用 `WebTestClient` 验证 `/actuator/health` 可访问，`/actuator/gateway/**`、`/actuator/env`、`/actuator/metrics` 不对外暴露。
- `api-gateway` traceId 与认证 filter：覆盖所有本地 HTTP 入口 traceId 响应、REST JWT 初校验、公开路径放行、SSE events 特例放行、下游认证 header 注入、错误响应。
- `api-gateway` token/JWT：覆盖 `GatewayTokenExtractor` 的 query、Authorization、`Sec-WebSocket-Protocol` 三类入口及优先级；覆盖 `GatewayJwtVerifier` 的 claims 映射、缺失 claims、过期和非法 token 错误映射。
- `api-gateway` WebSocket：覆盖 `/ws/notifications` 三种 token 入口和握手前拒绝；覆盖本地 `/ws/session-control` 握手认证、clientSessionId、会话注册/注销、心跳消息和关闭生命周期。
- `api-gateway` CORS：覆盖 REST 方法、本地开发源、WebSocket 协议 header、trace/account header 暴露。
- `api-gateway` OpenAPI 聚合：覆盖 `/v3/api-docs/swagger-config` 的 14 个下游文档分组 URL；覆盖网关自身 OpenAPI JSON；覆盖未知服务 `NOT_FOUND`；通过本地 HTTP 服务覆盖已配置服务下游文档成功透传和下游不可用时 `DOWNSTREAM_UNAVAILABLE`。
- `api-gateway` 文档入口：覆盖 `/doc.html` 302 到 `/swagger-ui/doc.html`、静态文档页可访问并加载 `/v3/api-docs/swagger-config`、Swagger UI WebJar 静态资源可访问。

## 验证结果

已执行被审查点名的定向测试：

```bash
cd /root/work/backend-services
mvn -q -pl api-gateway -am -Dtest='RouteConfigurationTest,ApiGatewayDependencyIsolationTest,GatewayTokenExtractorTest' -Dsurefire.failIfNoSpecifiedTests=false test
```

结果：通过。

已执行完整验收命令：

```bash
cd /root/work/backend-services
mvn -q -pl common-lib-core,auth-service,api-gateway -am test
```

结果：通过。
