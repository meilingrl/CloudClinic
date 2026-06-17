# 实现报告（v5）

## 概述
完成 `common-lib-core` WebFlux/Servlet 中立化改造，新增 `api-gateway` WebFlux 网关模块，并补齐 core、auth-service、gateway 的契约测试。

## 文件变更清单
| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | `backend-services/pom.xml` | 增加 `api-gateway` 模块与 `swagger-models-jakarta`、Swagger UI 版本管理 |
| 修改 | `backend-services/common-lib-core/pom.xml` | 去除 WebMVC/Tomcat/UI/JPA/Flyway/DB 依赖，改用中立依赖 |
| 修改 | `backend-services/common-lib-core/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 注册 core 自动配置 |
| 修改 | `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/JacksonConfig.java` | 调整为自动装配配置 |
| 修改 | `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/OpenApiConfig.java` | 调整为中立 OpenAPI 配置 |
| 修改 | `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/exception/GlobalExceptionHandler.java` | 保留 MVC advice，交由条件自动配置装配 |
| 新建 | `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/exception/CommonMvcExceptionAutoConfiguration.java` | MVC 条件异常处理自动配置 |
| 修改 | `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfiguration.java` | 去除 MVC 相关实现，仅保留核心 provider |
| 新建 | `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityMvcSupportAutoConfiguration.java` | MVC 条件参数解析支持自动配置 |
| 新建 | `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserWebMvcConfigurerFactoryBean.java` | WebMvcConfigurer 代理工厂 |
| 新建 | `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/DependencyIsolationTest.java` | core 依赖隔离校验 |
| 新建 | `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/exception/CommonMvcExceptionAutoConfigurationTest.java` | MVC 异常自动配置负向校验 |
| 新建 | `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/CurrentUserWebMvcConfigurerFactoryBeanTest.java` | FactoryBean 代理行为校验 |
| 修改 | `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfigurationTest.java` | 调整 core security 装配断言 |
| 修改 | `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/config/OpenApiConfigTest.java` | 调整 OpenAPI 配置断言 |
| 新建 | `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/CommonLibCoreMvcAutoConfigurationIntegrationTest.java` | MVC classpath 下真实装配集成验证 |
| 新建 | `backend-services/api-gateway/pom.xml` | 新增 WebFlux Gateway 模块、Swagger UI WebJar 与依赖约束 |
| 新建 | `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ApiGatewayApplication.java` | 网关启动类 |
| 新建 | `backend-services/api-gateway/src/main/resources/application.yml` | 8080、路由、CORS、actuator、OpenAPI 聚合与 token 配置 |
| 新建 | `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/*` | token 提取、JWT 校验、claims 属性 |
| 新建 | `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/filter/*` | traceId 与认证过滤器 |
| 新建 | `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/openapi/*` | OpenAPI 聚合与 doc.html 入口 |
| 新建 | `backend-services/api-gateway/src/main/resources/static/swagger-ui/doc.html` | WebFlux 静态 Swagger UI 文档页 |
| 新建 | `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ws/*` | 本地 session-control WebSocket 通道 |
| 新建 | `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/**/*.java` | 依赖隔离、路由、CORS、filter、WebSocket、OpenAPI 契约测试 |

## 编译验证
`mvn -q -pl common-lib-core,auth-service,api-gateway -am test`

## 设计偏差说明
`SecurityMvcSupportAutoConfiguration.currentUserWebMvcConfigurer(...)` 在实现中使用 `ObjectProvider<CurrentUserArgumentResolver>` 延迟取值，以避免 `JwtTokenProvider` 与 MVC 代理工厂的初始化循环；对外行为保持为返回 `CurrentUserWebMvcConfigurerFactoryBean`，不影响 MVC 类型发现与参数解析结果。

## 修订说明（v5 r1）
| 审查意见 | 修改措施 |
|---------|---------|
| `/doc.html` 跳转到 `/swagger-ui/index.html`，但网关模块没有 Springdoc/Knife4j/WebJar UI 依赖或自带静态资源，目标不可访问。 | 为 `api-gateway` 增加 `org.webjars:swagger-ui` 依赖，新增 `static/swagger-ui/doc.html` 作为 WebFlux 静态 Swagger UI 页面，并将 `/doc.html` 跳转目标改为该静态页面；补充 `/swagger-ui/**` 公开路径。 |
| 缺少 `/doc.html` 跳转目标或转发目标可访问性的集成测试。 | 新增 `DocHtmlControllerTest`，验证 `/doc.html` 302 到 `/swagger-ui/doc.html`、静态文档页可访问且加载 `/v3/api-docs/swagger-config`，并验证 Swagger UI WebJar 静态资源可访问。 |
