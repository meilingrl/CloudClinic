# 测试审查报告（v5 r1）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/RouteConfigurationTest.java:15` — 设计要求验证 `spring.cloud.gateway.server.webflux.routes` 绑定生效，但测试只读取 `application.yml` 并做字符串包含断言，无法发现 YAML 层级错误、属性绑定失败、谓词格式错误或实际 `RouteDefinition` 未加载的问题。
- **[一般]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ActuatorExposureTest.java:15` — 设计要求验证 `/actuator/health` 可访问且 `/actuator/gateway/**` 和其他 actuator 端点未对外暴露；当前测试只扫描配置文本，不能证明运行时端点暴露边界正确。
- **[一般]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/openapi/OpenApiAggregationControllerTest.java:19` — 设计要求覆盖 swagger-config 的 14 个下游文档分组 URL 以及下游不可用时返回 `DOWNSTREAM_UNAVAILABLE`，当前测试只构造单个服务分组，并且未覆盖已配置服务的下游拉取成功/失败路径。
- **[一般]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java:15` — 设计要求验证 `api-gateway` runtime/test classpath 不包含 MVC/Tomcat/JPA/Flyway/DB 等禁用依赖；当前测试只扫描 `pom.xml` 的直接依赖声明，无法发现传递依赖污染或测试 classpath 污染。
- **[轻微]** `implements/202606161523_smart-medical-platform/test_v5.md:13` — 测试报告声称本轮仅新增两个 auth 测试文件，但实现报告和项目中已有多组 v5 相关网关契约测试。报告范围与实际测试资产不一致，降低审查和后续维护时对覆盖面的可追踪性。

## 修改要求（仅 REJECTED 时）
- `RouteConfigurationTest`：改为启动 WebFlux Gateway 测试上下文或使用 Spring Boot 绑定结果，断言实际 `RouteDefinitionLocator` / 路由配置中包含全部 REST route、兼容 Path 谓词和 `/ws/notifications` 的 `ws://notification-service:8113/ws/notifications`，并证明旧键未参与绑定。
- `ActuatorExposureTest`：改为运行时集成测试，用 `WebTestClient` 断言 `/actuator/health` 可访问，`/actuator/gateway/**` 及未授权的其他 actuator 端点不可访问或不存在。
- `OpenApiAggregationControllerTest`：补齐 14 个设计要求的服务分组 URL 断言；为已配置服务提供可控 WebClient/本地 HTTP 服务，覆盖下游文档成功透传和下游不可用时 `DOWNSTREAM_UNAVAILABLE` 响应。
- `ApiGatewayDependencyIsolationTest`：增加基于 Maven dependency tree、enforcer 执行结果或运行时 classpath 枚举的断言，覆盖 runtime/test classpath 的禁用依赖，而不仅是直接 POM 文本。
