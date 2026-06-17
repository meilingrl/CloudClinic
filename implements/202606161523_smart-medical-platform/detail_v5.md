# 详细设计（v5）

## 概述

本轮先将 `backend-services/common-lib-core/` 改造为 WebFlux/Servlet 中立核心库，再创建 `backend-services/api-gateway/`（端口 8080）作为统一入口。`common-lib-core` 只保留 `Result`、`ErrorCode`、`BusinessException`、`JacksonConfig`、`OpenApiConfig`、`JwtTokenProvider`、`ServiceTokenProvider`、`SecurityConstants` 等通用能力；MVC 参数解析器和 MVC 异常处理改为仅在 Servlet Web 应用且 MVC classpath 存在时生效，网关运行时不得加载 `WebMvcConfigurer`、`spring-webmvc`、Tomcat、JPA、Flyway 或数据库驱动。

`api-gateway` 使用 `spring-cloud-starter-gateway-server-webflux`，提供静态服务路由、CORS、traceId、REST/JWT 初校验、`/api/ai/stream-sessions/{id}/events` SSE 特例放行、`/ws/notifications` WebSocket 代理握手初校验、`/ws/session-control` 本地 WebSocket 通道、统一错误响应和 WebFlux 兼容 OpenAPI 聚合入口。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/pom.xml | 修改 | 增加 `<module>api-gateway</module>`；按需增加 `swagger-core.version` / `springdoc.version` 版本属性或依赖管理 |
| backend-services/common-lib-core/pom.xml | 修改 | 移除 `spring-boot-starter-web`、Knife4j WebMVC starter 及任何 MVC/Tomcat/JPA/Flyway/DB 依赖；保留核心所需 Spring/Jackson/JJWT/Validation/OpenAPI model 依赖 |
| backend-services/common-lib-core/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports | 修改 | 注册核心自动配置、MVC 条件自动配置、MVC 异常处理条件自动配置、Jackson/OpenAPI 自动配置 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/JacksonConfig.java | 修改 | 改为可自动装配的中立 JSON 配置 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/OpenApiConfig.java | 修改 | 仅依赖 OpenAPI model 类型，不依赖 Knife4j/Spring MVC UI |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/exception/GlobalExceptionHandler.java | 修改 | 作为 MVC 条件配置下的 advice bean 使用，不在 WebFlux 网关装配 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/exception/CommonMvcExceptionAutoConfiguration.java | 新建 | 仅在 Servlet + MVC classpath 下创建 `GlobalExceptionHandler` |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfiguration.java | 修改 | 仅创建 `JwtTokenProvider`、`ServiceTokenProvider` 与属性绑定，不实现 `WebMvcConfigurer` |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityMvcSupportAutoConfiguration.java | 新建 | 仅在 Servlet + MVC classpath 下创建 `CurrentUserArgumentResolver` 并注册 MVC 参数解析器 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserWebMvcConfigurerFactoryBean.java | 新建 | 在不直接编译依赖 `spring-webmvc` 的前提下，向容器暴露可被 MVC 稳定发现的 `WebMvcConfigurer` 代理 bean |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolver.java | 修改 | 保持 MVC 专属参数解析逻辑，但不得被 WebFlux 自动配置加载 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfigurationTest.java | 修改 | 覆盖核心 provider 创建、无 MVC classpath 下不创建 MVC resolver/configurer |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/CurrentUserWebMvcConfigurerFactoryBeanTest.java | 新建 | 不引入 `spring-webmvc`，通过反射和测试替身接口覆盖 FactoryBean 对象类型、单例代理和 `addArgumentResolvers` 委托 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/exception/CommonMvcExceptionAutoConfigurationTest.java | 新建 | 覆盖无 MVC classpath 时异常处理自动配置不生效 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/config/OpenApiConfigTest.java | 修改 | 覆盖 OpenAPI bean 不依赖 Knife4j WebMVC starter |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/DependencyIsolationTest.java | 新建 | 解析 `common-lib-core/pom.xml`，断言无直接 WebMVC/Tomcat/JPA/Flyway/DB/Knife4j WebMVC starter 依赖 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/CommonLibCoreMvcAutoConfigurationIntegrationTest.java | 新建 | 在已有 MVC 服务模块中验证 common-lib-core MVC 参数解析与异常处理条件装配真实生效，避免 common-lib-core pom 为测试直接声明 `spring-webmvc` |
| backend-services/api-gateway/pom.xml | 新建 | WebFlux Gateway 模块依赖与 banned dependency 构建约束 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ApiGatewayApplication.java | 新建 | Spring Boot WebFlux Gateway 启动类 |
| backend-services/api-gateway/src/main/resources/application.yml | 新建 | 8080、应用名、Gateway routes、CORS、JWT、超时、actuator、OpenAPI 聚合配置 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/support/GatewayExchangeAttributes.java | 新建 | 定义 traceId、claims、原始 token、clientSessionId 等 exchange/handshake attribute key |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java | 新建 | 公开路径、SSE 放行路径、WebSocket 路径和 token query 参数配置 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayJwtClaims.java | 新建 | 网关初校验后的用户 claims 快照 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayTokenExtractor.java | 新建 | 从 query、`Authorization`、`Sec-WebSocket-Protocol` 提取 token |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayJwtVerifier.java | 新建 | 基于 `JwtTokenProvider` 做签名/过期/基础 claims 初校验 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/filter/TraceIdWebFilter.java | 新建 | 对所有 WebFlux exchange 生成/透传 `X-Trace-Id`，覆盖 Gateway route 和本地 handler/controller/actuator |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilter.java | 新建 | REST/SSE/WebSocket 入口认证、放行、claims header 注入 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/support/GatewayErrorWriter.java | 新建 | WebFlux JSON 错误响应写出 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/config/CorsConfig.java | 新建 | `/api/**` 与 `/ws/**` WebFlux CORS 配置 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ws/SessionControlWebSocketConfig.java | 新建 | 本地 `/ws/session-control` WebSocket mapping 与 adapter |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ws/SessionControlAuthWebFilter.java | 新建 | 本地 session-control 握手前 JWT 校验 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ws/SessionControlHandshakeAuthenticator.java | 新建 | 在 WebSocket handler 内从握手 URI/header 重新提取并校验 token，形成可读取的本地认证上下文 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ws/SessionControlWebSocketHandler.java | 新建 | 本地 session-control 通道、心跳和生命周期 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ws/SessionControlSessionRegistry.java | 新建 | `accountId + clientSessionId` 会话注册表 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/ws/SessionControlMessage.java | 新建 | session-control 文本消息 DTO |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/openapi/OpenApiAggregationProperties.java | 新建 | 下游文档分组配置 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/openapi/OpenApiAggregationController.java | 新建 | `/v3/api-docs`、`/v3/api-docs/{service}`、`/v3/api-docs/swagger-config` 聚合入口 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/openapi/DocHtmlController.java | 新建 | WebFlux 兼容 `/doc.html` 入口 |
| backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/**/*.java | 新建 | 依赖隔离、路由、CORS、filter、WebSocket、OpenAPI 聚合契约测试 |

## 类型定义

### common-lib-core pom
**形态**：Maven module descriptor（修改）
**包路径**：不适用
**职责**：消除 core 对 Servlet/MVC/数据库的传递依赖。

**依赖契约**：
- 移除：`spring-boot-starter-web`、`knife4j-openapi3-jakarta-spring-boot-starter`。
- 不得出现：`spring-webmvc`、`spring-boot-starter-tomcat`、`tomcat-embed-*`、`spring-boot-starter-data-jpa`、`flyway-*`、`mysql-connector-j`、任意业务数据库驱动。
- 允许保留或新增：`spring-boot-autoconfigure`、`spring-context`、`spring-web`、`spring-boot-starter-validation`、`spring-boot-starter-json` 或等价 Jackson 依赖、`io.swagger.core.v3:swagger-models-jakarta`、`jjwt-*`、`jakarta.servlet-api` optional。
- `jakarta.servlet-api` 如用于编译 `CurrentUserArgumentResolver`，必须 `<optional>true</optional>`，不得向 `api-gateway` 传递。
- `common-lib-core/pom.xml` 的 main/test 依赖均不得直接声明 `spring-webmvc`；真实 MVC 装配路径由 `auth-service` 集成测试验证。

### SecurityAutoConfiguration
**形态**：class（修改）
**包路径**：`com.neusoft.cloudclinic.common.security`
**职责**：仅装配 JWT 与 service-token 核心能力，不包含 MVC 接口。

**类型签名定义**：
`public class SecurityAutoConfiguration`

**公开接口**：
- `public JwtTokenProvider jwtTokenProvider(JwtProperties jwtProperties)`
- `public ServiceTokenProvider serviceTokenProvider(ServiceTokenProperties serviceTokenProperties)`

**构造方式**：Spring Boot auto-configuration 创建。
**类型关系**：不再实现 `WebMvcConfigurer`，不再依赖 `HandlerMethodArgumentResolver`。

### SecurityMvcSupportAutoConfiguration
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.common.security`
**职责**：在 Servlet + MVC 条件满足时创建并注册 `CurrentUserArgumentResolver`。

**类型签名定义**：
`public class SecurityMvcSupportAutoConfiguration`

**公开接口**：
- `public CurrentUserArgumentResolver currentUserArgumentResolver(JwtTokenProvider jwtTokenProvider)`
- `public CurrentUserWebMvcConfigurerFactoryBean currentUserWebMvcConfigurer(CurrentUserArgumentResolver resolver)`

**构造方式**：Spring Boot auto-configuration 创建。
**类型关系**：
- `@ConditionalOnWebApplication(type = SERVLET)`
- `@ConditionalOnClass(name = {"org.springframework.web.servlet.config.annotation.WebMvcConfigurer", "jakarta.servlet.http.HttpServletRequest"})`
- `currentUserWebMvcConfigurer(...)` 返回 `CurrentUserWebMvcConfigurerFactoryBean`，不得返回 `Object`。
- 源文件中不得 import 或直接引用 `WebMvcConfigurer` 类型；MVC 接口通过 class name 在运行期解析。
- `FactoryBean#getObjectType()` 必须返回 MVC classpath 中的 `org.springframework.web.servlet.config.annotation.WebMvcConfigurer` 接口类型，使 Spring MVC 通过 `getBeansOfType(WebMvcConfigurer.class)` / `List<WebMvcConfigurer>` 能稳定发现该 bean。
- `common-lib-core` 自身测试不得直接 import `WebMvcConfigurer`；需要按类型发现真实 MVC bean 的断言放到 `auth-service`，因为 `auth-service` 已合法依赖 `spring-boot-starter-web`。

### CurrentUserWebMvcConfigurerFactoryBean
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.common.security`
**职责**：以 `FactoryBean` 形式创建 `WebMvcConfigurer` 动态代理，避免 common-lib-core 直接依赖 `spring-webmvc`，同时保证 MVC 容器按类型发现配置器。

**类型签名定义**：
`public final class CurrentUserWebMvcConfigurerFactoryBean implements FactoryBean<Object>`

**字段**：
- `private final CurrentUserArgumentResolver resolver`
- `private final Class<?> webMvcConfigurerType`

**公开接口**：
- `public CurrentUserWebMvcConfigurerFactoryBean(CurrentUserArgumentResolver resolver)`
- `public Object getObject()`
- `public Class<?> getObjectType()`
- `public boolean isSingleton()`

**行为契约**：
- 构造函数通过 `ClassUtils.forName("org.springframework.web.servlet.config.annotation.WebMvcConfigurer", getClass().getClassLoader())` 解析 MVC 接口；解析失败抛 `IllegalStateException`，但该类只会在 `@ConditionalOnClass` 满足时创建。
- `getObjectType()` 返回 `webMvcConfigurerType`，不得返回 `Object.class`、`null` 或代理实现类。
- `getObject()` 返回 `Proxy.newProxyInstance(...)` 创建的单例代理，代理接口仅包含 `webMvcConfigurerType`。
- 代理方法 `addArgumentResolvers(List<?> resolvers)` 将当前 `CurrentUserArgumentResolver` 追加到入参列表。
- 代理需处理 `toString`、`equals`、`hashCode`；其他 `void` 默认方法返回 `null`，其他基本类型返回对应零值，引用类型返回 `null`。
- 该 bean 在 MVC 服务中应能被 `BeanFactory.getBeansOfType(webMvcConfigurerType)` 发现，并在 MVC 初始化时进入 `DelegatingWebMvcConfiguration#setConfigurers(...)`。
- 为便于无 `spring-webmvc` 单元测试，构造逻辑拆出包内可见构造函数 `CurrentUserWebMvcConfigurerFactoryBean(CurrentUserArgumentResolver resolver, String webMvcConfigurerClassName)`，生产构造函数仍固定传入 Spring MVC 接口全名；测试只使用本地替身接口类名，不在 pom 中引入 MVC。

### CommonMvcExceptionAutoConfiguration
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.common.exception`
**职责**：只在 Servlet + MVC 条件下注册 MVC 统一异常处理。

**类型签名定义**：
`public class CommonMvcExceptionAutoConfiguration`

**公开接口**：
- `public GlobalExceptionHandler globalExceptionHandler()`

**构造方式**：Spring Boot auto-configuration 创建。
**类型关系**：
- `@ConditionalOnWebApplication(type = SERVLET)`
- `@ConditionalOnClass(name = "org.springframework.web.servlet.DispatcherServlet")`
- `@ConditionalOnMissingBean(GlobalExceptionHandler.class)`

### OpenApiConfig
**形态**：class（修改）
**包路径**：`com.neusoft.cloudclinic.common.config`
**职责**：提供通用 OpenAPI model bean，不引入 Knife4j WebMVC UI。

**类型签名定义**：
`public class OpenApiConfig`

**公开接口**：
- `public OpenAPI cloudClinicOpenAPI()`

**构造方式**：Spring Boot auto-configuration 创建。
**类型关系**：仅依赖 `io.swagger.v3.oas.models.OpenAPI`、`io.swagger.v3.oas.models.info.Info`。

### ApiGatewayApplication
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway`
**职责**：启动 WebFlux Gateway。

**类型签名定义**：
`public class ApiGatewayApplication`

**公开接口**：
- `public static void main(String[] args)`

**构造方式**：`SpringApplication.run(ApiGatewayApplication.class, args)`。
**类型关系**：`@SpringBootApplication`；不启用 Servlet、JPA、Flyway、数据库扫描。

### GatewayExchangeAttributes
**形态**：final class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.support`
**职责**：统一定义 WebFlux exchange attributes，避免 filter 间使用散落字符串。

**类型签名定义**：
`public final class GatewayExchangeAttributes`

**公开常量**：
- `public static final String TRACE_ID`
- `public static final String JWT_CLAIMS`
- `public static final String RAW_TOKEN`
- `public static final String CLIENT_SESSION_ID`

**构造方式**：私有构造函数，禁止实例化。
**类型关系**：`TraceIdWebFilter` 写入 `TRACE_ID`；`GatewayAuthenticationFilter` 和 `SessionControlAuthWebFilter` 读取 `TRACE_ID` 并写入认证相关 attributes；`SessionControlAuthWebFilter` 还可写入 `JWT_CLAIMS`、`RAW_TOKEN`、`CLIENT_SESSION_ID` 供同一 exchange 内日志、测试或后续 filter 使用。
**边界说明**：这些常量用于同一个 `ServerWebExchange` 内的 filter 间传递。`/ws/session-control` handler 不依赖 `ServerWebExchange` attributes 自动进入 `HandshakeInfo.attributes`；handler 侧认证上下文由 `SessionControlHandshakeAuthenticator` 从 `HandshakeInfo` 的 URI 与 headers 重新构造。

### GatewayAuthProperties
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.auth`
**职责**：承载网关认证路径规则。

**类型签名定义**：
`public class GatewayAuthProperties`

**字段**：
- `private List<String> publicPaths`
- `private String streamEventsPattern`
- `private String streamAccessTokenParam`
- `private String notificationWebSocketPath`
- `private String sessionControlWebSocketPath`

**公开接口**：全字段 getter/setter。
**构造方式**：`@ConfigurationProperties(prefix = "cloudclinic.gateway.auth")`。

### GatewayJwtClaims
**形态**：record（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.auth`
**职责**：网关初校验后的 claims 快照。

**类型签名定义**：
`public record GatewayJwtClaims(Long accountId, String activeRole, Set<String> roles, Long patientId, Long staffId, Long departmentId, Long profileId, String tenant, long permissionsVersion, long tokenVersion, Instant expiresAt)`

**公开接口**：record accessor。
**构造方式**：由 `GatewayJwtVerifier` 从 `Claims` 构造。
**类型关系**：只表达 token 内容，不查询账号状态。

### GatewayTokenExtractor
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.auth`
**职责**：统一 token 提取规则。

**类型签名定义**：
`public class GatewayTokenExtractor`

**公开接口**：
- `public Optional<String> extract(ServerHttpRequest request)`
- `public Optional<String> extract(URI uri, HttpHeaders headers)`
- `public Optional<String> extractFromAccessTokenQuery(ServerHttpRequest request)`
- `public Optional<String> extractFromAccessTokenQuery(URI uri)`
- `public Optional<String> extractFromAuthorization(ServerHttpRequest request)`
- `public Optional<String> extractFromAuthorization(HttpHeaders headers)`
- `public Optional<String> extractFromWebSocketProtocol(ServerHttpRequest request)`
- `public Optional<String> extractFromWebSocketProtocol(HttpHeaders headers)`
- `public String toBearerValue(String token)`

**行为契约**：
- 提取优先级：`access_token` query > `Authorization: Bearer ...` > `Sec-WebSocket-Protocol`。
- `Sec-WebSocket-Protocol` 支持逗号分隔值；可识别 `Bearer <token>`、`bearer.<token>`、`access_token.<token>` 与原始 JWT 字符串。
- 返回 token 时去除 Bearer 前缀和首尾空白；空白 token 返回 `Optional.empty()`。

### GatewayJwtVerifier
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.auth`
**职责**：执行 JWT 签名、过期和基础 claims 初校验。

**类型签名定义**：
`public class GatewayJwtVerifier`

**公开接口**：
- `public GatewayJwtClaims verify(String token)`

**构造方式**：
- `public GatewayJwtVerifier(JwtTokenProvider jwtTokenProvider)`

**行为契约**：
- `JwtTokenProvider.parseClaims(token)` 成功即完成签名与标准过期校验。
- `accountId`、`activeRole`、`tenant` 缺失时抛 `BusinessException(ErrorCode.AUTH_REQUIRED)`。
- token 过期映射 `ErrorCode.TOKEN_EXPIRED`；其他解析错误映射 `ErrorCode.AUTH_REQUIRED`。
- 不校验账号禁用、tokenVersion/permissionsVersion 当前值，留给下游业务服务二次校验。

### TraceIdWebFilter
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.filter`
**职责**：生成或透传 `X-Trace-Id`，覆盖所有 WebFlux exchange。

**类型签名定义**：
`public class TraceIdWebFilter implements WebFilter, Ordered`

**公开接口**：
- `public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain)`
- `public int getOrder()`

**行为契约**：
- 若请求已有非空 `X-Trace-Id`，原样透传。
- 若缺失，生成 UUID 字符串。
- 将 traceId 写入 `GatewayExchangeAttributes.TRACE_ID`、mutated request header 与 response header。
- 对 Gateway route 请求，下游看到同一 `X-Trace-Id`；对本地 `/ws/session-control`、`/doc.html`、`/v3/api-docs/**`、`/actuator/health` 等非 Gateway route 请求，handler/controller/actuator 也可读取同一 traceId。
- WebSocket 握手成功时，traceId 通过 mutated request header `X-Trace-Id` 进入 `WebSocketSession.getHandshakeInfo().getHeaders()`；不得依赖 `ServerWebExchange` attributes 自动复制为 handshake attributes。
- order 必须早于认证 filter。

### GatewayAuthenticationFilter
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.filter`
**职责**：对 REST 与 Gateway 代理 WebSocket 入口做统一初校验和 header 注入。

**类型签名定义**：
`public class GatewayAuthenticationFilter implements GlobalFilter, Ordered`

**公开接口**：
- `public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain)`
- `public int getOrder()`

**构造方式**：
- `public GatewayAuthenticationFilter(GatewayAuthProperties properties, GatewayTokenExtractor tokenExtractor, GatewayJwtVerifier jwtVerifier, GatewayErrorWriter errorWriter)`

**行为契约**：
- 放行：`/actuator/health`、`/doc.html`、`/webjars/**`、`/v3/api-docs/**`、`/api/auth/login`、`/api/auth/refresh`。
- SSE 特例：`GET /api/ai/stream-sessions/{id}/events` 不要求普通用户 JWT，不解析 `Authorization`；保留 `streamAccessToken` query 并直接转发到 `ai-service`。
- 其他 `/api/**` 请求必须有有效用户 JWT。
- `/ws/notifications` 握手必须有有效用户 JWT，支持 query、Authorization、Sec-WebSocket-Protocol 三种入口。
- 有效 token 后从 `GatewayExchangeAttributes.TRACE_ID` 读取 traceId，向下游注入/透传：`Authorization`、`X-Trace-Id`、`X-Account-Id`、`X-Active-Role`、`X-Tenant`、`X-Permissions-Version`。
- 当 token 来源不是 `Authorization` 时，额外向下游注入 `Authorization: Bearer {token}`，同时保留原 query/protocol header。
- 无 token/无效 token/过期 token 使用 `GatewayErrorWriter` 输出 `Result` 风格 JSON；WebSocket 握手失败在升级前返回对应 HTTP 状态。

### GatewayErrorWriter
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.support`
**职责**：WebFlux 环境下写统一 JSON 错误响应。

**类型签名定义**：
`public class GatewayErrorWriter`

**公开接口**：
- `public Mono<Void> write(ServerWebExchange exchange, ErrorCode errorCode)`
- `public Mono<Void> write(ServerWebExchange exchange, ErrorCode errorCode, String message)`

**构造方式**：
- `public GatewayErrorWriter(ObjectMapper objectMapper)`

**行为契约**：
- HTTP status 使用 `errorCode.httpStatus()`。
- `Content-Type` 为 `application/json;charset=UTF-8`。
- body 为 `Result.failure(...)` 序列化结果。

### CorsConfig
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.config`
**职责**：网关唯一浏览器 CORS 入口。

**公开接口**：
- `public CorsWebFilter corsWebFilter()`

**行为契约**：
- 匹配 `/api/**` 与 `/ws/**`。
- 允许本地开发源：`http://localhost:5173`、`http://127.0.0.1:5173`、`http://localhost:3000`、`http://127.0.0.1:3000`。
- 允许方法：`GET`、`POST`、`PUT`、`PATCH`、`DELETE`、`OPTIONS`。
- 允许 headers：`Authorization`、`Content-Type`、`X-Trace-Id`、`X-Active-Role`、`X-Tenant`、`X-Permissions-Version`、`Sec-WebSocket-Protocol`。
- 暴露 headers：`X-Trace-Id`、`X-Account-Id`、`X-Active-Role`、`X-Tenant`、`X-Permissions-Version`。

### SessionControlAuthWebFilter
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：在 `/ws/session-control` WebSocket 升级前完成 JWT 校验。

**类型签名定义**：
`public class SessionControlAuthWebFilter implements WebFilter, Ordered`

**公开接口**：
- `public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain)`
- `public int getOrder()`

**构造方式**：
- `public SessionControlAuthWebFilter(GatewayAuthProperties properties, GatewayTokenExtractor tokenExtractor, GatewayJwtVerifier jwtVerifier, GatewayErrorWriter errorWriter)`

**行为契约**：
- 仅处理 path 为 `/ws/session-control` 的请求。
- 非 WebSocket upgrade 请求返回 `ErrorCode.VALIDATION_FAILED`。
- token 缺失/无效/过期在握手前返回 `Result` JSON。
- 校验成功后将 `GatewayJwtClaims`、原始 token、`clientSessionId`、`traceId` 写入 exchange attributes，仅供同一 exchange 内测试、日志或后续 filter 使用。
- 校验成功后必须 mutate request headers：确保 `X-Trace-Id` 存在；当 token 来源不是 `Authorization` 时补入 `Authorization: Bearer {token}`。这些 headers 会进入 `HandshakeInfo.getHeaders()`，供 handler 内重新认证时读取。
- 不要求、也不得假定 `ServerWebExchange` attributes 会自动复制到 `HandshakeInfo.attributes`。

### SessionControlHandshakeAuthenticator
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：在本地 WebSocket handler 内基于真实握手信息重新构造认证上下文，解决 exchange attributes 不进入 `HandshakeInfo` 的边界问题。

**类型签名定义**：
`public class SessionControlHandshakeAuthenticator`

**公开接口**：
- `public SessionControlHandshakeContext authenticate(WebSocketSession session)`
- `public String resolveClientSessionId(URI uri)`
- `public String resolveTraceId(HttpHeaders headers)`

**构造方式**：
- `public SessionControlHandshakeAuthenticator(GatewayTokenExtractor tokenExtractor, GatewayJwtVerifier jwtVerifier)`

**行为契约**：
- `authenticate(...)` 只读取 `session.getHandshakeInfo().getUri()` 与 `session.getHandshakeInfo().getHeaders()`，不读取 `HandshakeInfo.attributes` 中的 claims/raw token/clientSessionId。
- token 来源与握手前 filter 一致：`access_token` query > `Authorization` > `Sec-WebSocket-Protocol`。
- 使用 `GatewayJwtVerifier.verify(token)` 在 handler 内再次完成签名、过期和基础 claims 校验；失败时由 `SessionControlWebSocketHandler` 关闭连接，close status 使用 policy violation 或 not acceptable，并且不注册 session。
- `clientSessionId` 来源为 URI query 参数 `clientSessionId`；缺失时生成 UUID。
- `traceId` 来源为握手 headers 中的 `X-Trace-Id`；缺失时生成 UUID 作为兜底并用于本地 session 记录。
- raw token 保留在 context 中仅供当前 handler 生命周期使用，不写入 registry，不记录日志。

### SessionControlHandshakeContext
**形态**：record（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：handler 内可直接读取的本地 WebSocket 认证上下文。

**类型签名定义**：
`public record SessionControlHandshakeContext(GatewayJwtClaims claims, String rawToken, String clientSessionId, String traceId)`

### SessionControlWebSocketConfig
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：注册本地 WebSocket handler，优先级高于 Gateway route。

**公开接口**：
- `public HandlerMapping sessionControlHandlerMapping(SessionControlWebSocketHandler handler)`
- `public WebSocketHandlerAdapter webSocketHandlerAdapter()`

**行为契约**：
- mapping path 固定 `/ws/session-control`。
- mapping order 小于 Gateway route mapping order，确保本地承载，不转发到服务发现或 notification-service。

### SessionControlWebSocketHandler
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：承载本地 session-control 长连接。

**类型签名定义**：
`public class SessionControlWebSocketHandler implements WebSocketHandler`

**公开接口**：
- `public Mono<Void> handle(WebSocketSession session)`

**构造方式**：
- `public SessionControlWebSocketHandler(SessionControlSessionRegistry registry, SessionControlHandshakeAuthenticator authenticator, ObjectMapper objectMapper)`

**行为契约**：
- 调用 `SessionControlHandshakeAuthenticator.authenticate(session)` 从 `HandshakeInfo` 的 URI/header 重新提取 token、校验 JWT 并取得 `GatewayJwtClaims`、raw token、`clientSessionId` 与 traceId。
- 不从 `HandshakeInfo.attributes` 读取 claims/raw token/clientSessionId，不依赖 WebFlux 把 exchange attributes 复制到 handshake attributes。
- 连接建立后注册 `accountId + clientSessionId`。
- 会话对象需携带 `traceId`，便于后续权限控制消息、握手失败和断线日志关联。
- 支持文本 JSON 消息：`PING` 返回 `PONG`；未知类型返回 `ERROR` 后保持连接。
- 支持 WebSocket ping frame，响应 pong frame。
- 连接关闭、异常或取消时注销 session。
- 不写通知表，不访问数据库，不转发到任何下游。

### SessionControlSessionRegistry
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：维护本地 session-control 会话生命周期。

**公开接口**：
- `public void register(SessionControlSession session)`
- `public void unregister(Long accountId, String clientSessionId)`
- `public Optional<SessionControlSession> find(Long accountId, String clientSessionId)`
- `public List<SessionControlSession> findByAccountId(Long accountId)`
- `public int size()`

**类型关系**：内部使用 `ConcurrentHashMap<String, SessionControlSession>`，key 为 `{accountId}:{clientSessionId}`。

### SessionControlSession
**形态**：record（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：本地 session-control 会话快照。

**类型签名定义**：
`public record SessionControlSession(Long accountId, String clientSessionId, String activeRole, String tenant, long permissionsVersion, long tokenVersion, Instant connectedAt, String traceId)`

### SessionControlMessage
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.ws`
**职责**：session-control 文本消息 schema。

**字段**：
- `private String type`
- `private String messageId`
- `private Long accountId`
- `private Long permissionsVersion`
- `private Long tokenVersion`
- `private String reason`
- `private Instant issuedAt`
- `private String dedupeKey`
- `private String traceId`
- `private Map<String, Object> payload`

**公开接口**：全字段 getter/setter。

### OpenApiAggregationProperties
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.openapi`
**职责**：定义网关文档聚合分组。

**类型签名定义**：
`public class OpenApiAggregationProperties`

**字段**：
- `private List<ServiceDoc> services`

**嵌套类型**：
`public static class ServiceDoc`

**ServiceDoc 字段**：
- `private String name`
- `private String displayName`
- `private String url`

**公开接口**：全字段 getter/setter。
**构造方式**：`@ConfigurationProperties(prefix = "cloudclinic.openapi")`。

### OpenApiAggregationController
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.openapi`
**职责**：提供 WebFlux OpenAPI 聚合入口。

**公开接口**：
- `public Mono<Map<String, Object>> swaggerConfig()`
- `public Mono<ResponseEntity<String>> gatewayApiDocs()`
- `public Mono<ResponseEntity<String>> serviceApiDocs(String service)`

**HTTP 契约**：
- `GET /v3/api-docs/swagger-config`：返回 `urls`，每项包含 `name`、`url=/v3/api-docs/{service}`。
- `GET /v3/api-docs`：返回网关自身 OpenAPI JSON。
- `GET /v3/api-docs/{service}`：使用 WebClient 拉取配置的下游 `url`，透传 JSON；下游不可用时返回 `ErrorCode.DOWNSTREAM_UNAVAILABLE` 风格响应。

**构造方式**：
- `public OpenApiAggregationController(OpenApiAggregationProperties properties, WebClient.Builder webClientBuilder, ObjectMapper objectMapper, OpenAPI openAPI)`

### DocHtmlController
**形态**：class（新建）
**包路径**：`com.neusoft.cloudclinic.gateway.openapi`
**职责**：提供 `/doc.html` 入口。

**公开接口**：
- `public Mono<Void> docHtml(ServerWebExchange exchange)`

**HTTP 契约**：
- `GET /doc.html` 返回 302 到 Knife4j WebFlux 兼容 UI 静态资源地址，或转发到 classpath 静态资源中的 `doc.html`。
- 实现不得依赖 Knife4j WebMVC starter。

## application.yml 设计

### 基础配置
- `server.port=8080`
- `spring.application.name=api-gateway`
- `spring.main.web-application-type=reactive`
- `management.endpoints.web.exposure.include=health`
- `management.endpoint.health.probes.enabled=true`
- `cloudclinic.jwt.*` 与 auth-service 使用同一签名配置键。

### Gateway routes
使用 Spring Cloud Gateway Server WebFlux 的路由绑定键 `spring.cloud.gateway.server.webflux.routes`（与当前 `spring-cloud-starter-gateway-server-webflux` / Spring Cloud 2025.0.3 / Gateway 4.3.5 兼容），不得回退到旧版兼容键 `spring.cloud.gateway.routes`。

| route id | uri | Path |
|---------|-----|------|
| auth-service | `http://auth-service:8101` | `/api/auth/**` |
| catalog-service | `http://catalog-service:8102` | `/api/catalog/**`, `/api/doctor/**` |
| patient-service | `http://patient-service:8103` | `/api/patient/**`, `/api/triage/**` |
| registration-service | `http://registration-service:8104` | `/api/registrations/**`, `/api/registration/**` |
| outpatient-service | `http://outpatient-service:8105` | `/api/outpatient/**` |
| medical-tech-service | `http://medical-tech-service:8106` | `/api/medical-tech/**` |
| treatment-service | `http://treatment-service:8107` | `/api/treatment/**` |
| prescription-service | `http://prescription-service:8108` | `/api/prescriptions/**`, `/api/prescription/**` |
| billing-service | `http://billing-service:8109` | `/api/billing/**` |
| pharmacy-service | `http://pharmacy-service:8110` | `/api/pharmacy/**` |
| medical-record-service | `http://medical-record-service:8111` | `/api/medical-records/**`, `/api/medical-record/**`, `/api/case-archives/**` |
| ai-service | `http://ai-service:8112` | `/api/ai/**` |
| notification-service | `http://notification-service:8113` | `/api/notifications/**` |
| ops-service | `http://ops-service:8114` | `/api/ops/**` |
| notification-websocket | `ws://notification-service:8113/ws/notifications` | `/ws/notifications` |

### 超时配置
- 全局 HTTP client `response-timeout` 不低于 30 分钟。
- WebSocket route metadata 配置 `response-timeout=-1` 或不低于 30 分钟。
- 保留 `Upgrade`、`Connection`、`Sec-WebSocket-*` header，认证 filter 不删除这些 header。

### OpenAPI 聚合配置
`cloudclinic.openapi.services` 至少包含：
`auth`、`catalog`、`patient`、`registration`、`outpatient`、`medical-tech`、`treatment`、`prescription`、`billing`、`pharmacy`、`medical-record`、`ai`、`notification`、`ops`，每项 url 指向 `http://{service-name}:{port}/v3/api-docs`。

## 错误处理

- 网关不使用 MVC `GlobalExceptionHandler`。
- REST 与 WebSocket 握手阶段错误由 `GatewayErrorWriter` 写出 `Result` JSON。
- JWT 缺失：`ErrorCode.AUTH_REQUIRED`，HTTP 401。
- JWT 过期：`ErrorCode.TOKEN_EXPIRED`，HTTP 401。
- JWT 签名无效或 claims 不完整：`ErrorCode.AUTH_REQUIRED`，HTTP 401。
- 下游 OpenAPI 不可用：`ErrorCode.DOWNSTREAM_UNAVAILABLE`，HTTP 503。
- `/ws/session-control` 已升级后的错误使用标准 WebSocket close status；无效消息返回 `ERROR` 类型消息，不关闭连接。

## 行为契约

- `common-lib-core` 构建产物不得向 `api-gateway` 传递 Servlet/MVC/Tomcat/JPA/Flyway/DB/Knife4j WebMVC starter。
- `api-gateway` runtime/test classpath 不得包含 `spring-boot-starter-web`、`spring-webmvc`、`spring-boot-starter-tomcat`、`tomcat-embed-*`、`spring-boot-starter-data-jpa`、`hibernate-core`、`flyway-*`、`mysql-connector-j`。
- Actuator 只暴露 `/actuator/health`；不得暴露 `/actuator/gateway/**` 或其他 actuator 端点，除非后续任务另行设计管理端口、内网绑定和认证授权方案。
- `TraceIdWebFilter` 必须先于 Gateway 认证 filter 与 session-control 认证 filter 执行。
- 所有请求都必须获得同一 `X-Trace-Id` request/response header；所有下游请求必须带 `X-Trace-Id`；本地 `/ws/session-control` session 必须记录该 traceId。
- `/ws/session-control` 的握手前认证 filter 负责在升级前返回 `Result` JSON；handler 内仍必须基于 `HandshakeInfo` URI/header 重新校验 token 并构造 context，避免依赖 exchange attributes 到 handshake attributes 的隐式传递。
- 公开路径不得要求用户 JWT。
- `/api/ai/stream-sessions/{id}/events` 不得因为缺少 `Authorization` 被网关拒绝，不得改写响应体或破坏 `text/event-stream`。
- `/ws/notifications` 必须由 Gateway route 转发到 `ws://notification-service:8113/ws/notifications`，不能由本地 handler 处理。
- `/ws/session-control` 必须由本地 handler 处理，不能进入 Gateway route。
- `/ws/notifications` 和 `/ws/session-control` 均支持 `access_token` query、`Authorization`、`Sec-WebSocket-Protocol` 三种 token 入口。
- WebSocket token 校验通过后，`Authorization` 与账号 header 必须透传给 `/ws/notifications` 下游；`/ws/session-control` 只在本地 registry 记录，不透传。

## 依赖关系

- `api-gateway` 依赖 `common-lib-core`，不依赖 `common-lib`。
- `api-gateway` 依赖 `spring-cloud-starter-gateway-server-webflux`、`spring-boot-starter-actuator`、WebFlux 测试依赖、Knife4j UI 静态资源或 WebFlux 兼容 OpenAPI 依赖。
- `api-gateway` 不使用 Spring Security；JWT 初校验由自定义 WebFlux filter 完成。
- `GatewayJwtVerifier` 复用 `JwtTokenProvider`，`GatewayErrorWriter` 复用 `Result`/`ErrorCode`。
- auth-service 继续显式依赖 MVC/JPA/Flyway/Knife4j WebMVC starter；common-lib-core 解耦后不得影响 auth-service 现有认证接口、`@CurrentUser` 参数解析和测试契约。

## 测试设计

| 测试文件 | 覆盖点 |
|---------|--------|
| common-lib-core `DependencyIsolationTest` | pom 无直接 banned dependencies |
| common-lib-core `SecurityAutoConfigurationTest` | 无 MVC classpath 时核心 provider 可创建，MVC resolver/configurer 不创建 |
| common-lib-core `CurrentUserWebMvcConfigurerFactoryBeanTest` | 不引入 `spring-webmvc`；用测试替身接口反射验证 `getObjectType()`、代理单例、`addArgumentResolvers(List<?>)` 委托和 Object 方法 |
| common-lib-core `CommonMvcExceptionAutoConfigurationTest` | 无 MVC classpath 时不创建 MVC 异常处理 bean，配合 auth-service 集成测试验证正向条件 |
| common-lib-core `OpenApiConfigTest` | OpenAPI bean 只依赖 model 类型 |
| auth-service `CommonLibCoreMvcAutoConfigurationIntegrationTest` | 在 MVC classpath 下启动最小 context；`CurrentUserArgumentResolver` 创建；`getBeansOfType(WebMvcConfigurer.class)` 可发现 common-lib-core FactoryBean 代理；调用 `addArgumentResolvers` 能注册 resolver；`GlobalExceptionHandler` 在 MVC 条件下创建；`CommonMvcExceptionAutoConfiguration` 正向装配可见 |
| api-gateway `ApiGatewayDependencyIsolationTest` | runtime/test classpath 无 MVC/Tomcat/JPA/Flyway/DB，且 common-lib-core 不传递这些依赖 |
| api-gateway `RouteConfigurationTest` | 所有 REST route、兼容路径和 `/ws/notifications` URI，并断言 `spring.cloud.gateway.server.webflux.routes` 绑定生效 |
| api-gateway `CorsConfigTest` | `/api/**`、`/ws/**` 本地开发域 CORS |
| api-gateway `TraceIdWebFilterTest` | route 与非 route 请求均生成/透传 traceId，请求和响应 header 一致，exchange attribute 可读 |
| api-gateway `TraceIdLocalEndpointIntegrationTest` | `/doc.html`、`/v3/api-docs`、`/actuator/health`、`/ws/session-control` 握手均获得 `X-Trace-Id`；session-control registry 记录 traceId |
| api-gateway `ActuatorExposureTest` | `application.yml` 只暴露 `health`，`/actuator/health` 可访问，`/actuator/gateway/**` 和其他 actuator 端点未对外暴露 |
| api-gateway `GatewayAuthenticationFilterTest` | 公开放行、无 token 拒绝、无效/过期 token、claims header 注入 |
| api-gateway `SseStreamAccessTokenBypassTest` | `/api/ai/stream-sessions/{id}/events` 不要求普通 JWT，保留 `streamAccessToken` |
| api-gateway `NotificationWebSocketAuthTest` | `/ws/notifications` 三种 token 入口、无效握手拒绝、Authorization/header 透传 |
| api-gateway `SessionControlHandshakeAuthenticatorTest` | 直接构造 WebSocketSession/HandshakeInfo，验证从 URI/header 三入口提取 token、读取 `X-Trace-Id`、解析 `clientSessionId`、不依赖 handshake attributes |
| api-gateway `SessionControlWebSocketTest` | `/ws/session-control` 三种 token 入口、握手拒绝、handler 实际读取 `HandshakeInfo` URI/header 后注册/注销、PING/PONG、无效 handler 二次校验不注册 |
| api-gateway `OpenApiAggregationControllerTest` | swagger-config 分组、14 个下游文档 url、下游不可用错误 |

## 修订说明（v5 r2）
| 审查意见 | 修改措施 |
|---------|---------|
| `SecurityMvcSupportAutoConfiguration.currentUserWebMvcConfigurer(...)` 返回类型为 `Object`，Spring MVC 按 `WebMvcConfigurer` 类型收集配置器时可能无法稳定发现该 bean，导致 `@CurrentUser` 参数解析器不生效 | 将设计改为新增 `CurrentUserWebMvcConfigurerFactoryBean`，`SecurityMvcSupportAutoConfiguration.currentUserWebMvcConfigurer(...)` 返回该明确类型；`FactoryBean#getObjectType()` 返回运行期解析到的 `org.springframework.web.servlet.config.annotation.WebMvcConfigurer` 接口，代理对象处理 `addArgumentResolvers(List<?>)` 并注册 `CurrentUserArgumentResolver`；测试契约补充 `getBeansOfType(WebMvcConfigurer.class)` 可发现并注册 resolver |

## 修订说明（v5 r3）
| 审查意见 | 修改措施 |
|---------|---------|
| `TraceIdGlobalFilter` 只能覆盖匹配 Gateway route 的请求，无法覆盖 `/ws/session-control`、`/doc.html`、`/v3/api-docs`、`/actuator/health` 等本地 WebFlux 入口 | 将 traceId 方案改为 `TraceIdWebFilter implements WebFilter, Ordered`，在所有 WebFlux exchange 上生成/透传 `X-Trace-Id`，写入 request/response header 和 `GatewayExchangeAttributes.TRACE_ID`；`GatewayAuthenticationFilter` 从该 attribute 注入下游 header；`SessionControlAuthWebFilter` 与 `SessionControlWebSocketHandler` 将 traceId 带入本地 session；测试补充 route 与非 route、本地文档/actuator/session-control 入口的 traceId 契约 |
| `common-lib-core` 设计禁止直接依赖 `spring-webmvc`，但测试又要求真实 `WebMvcConfigurer` 类型，存在依赖隔离冲突 | 保持 `common-lib-core/pom.xml` main/test 依赖均不直接声明 `spring-webmvc`；core 模块只通过 `CurrentUserWebMvcConfigurerFactoryBeanTest` 用反射和测试替身接口验证 FactoryBean 行为；真实 MVC classpath 下的 `getBeansOfType(WebMvcConfigurer.class)`、resolver 注册和 MVC 异常处理集成验证移动到已合法依赖 `spring-boot-starter-web` 的 `auth-service` 测试 `CommonLibCoreMvcAutoConfigurationIntegrationTest` |

## 修订说明（v5 r4）
| 审查意见 | 修改措施 |
|---------|---------|
| `/ws/session-control` 设计依赖 `ServerWebExchange` attributes 自动复制到 `HandshakeInfo.attributes`，WebFlux 默认握手不保证该行为，handler 可能拿不到 claims、traceId 和 clientSessionId | 取消 handler 对 handshake attributes 中认证数据的依赖；新增 `SessionControlHandshakeAuthenticator` 与 `SessionControlHandshakeContext`，handler 从 `HandshakeInfo.getUri()` 和 `HandshakeInfo.getHeaders()` 重新提取 token、二次校验 JWT、解析 `clientSessionId`，并从 `X-Trace-Id` header 读取 traceId；`SessionControlAuthWebFilter` 仍负责升级前 JSON 拒绝，并在成功时 mutate request header 传递 `Authorization` 与 `X-Trace-Id`；补充测试要求证明 handler 实际能从 URI/header 获取上下文并完成注册/注销 |

## 修订说明（v5 r5）
| 审查意见 | 修改措施 |
|---------|---------|
| `application.yml` 暴露 `management.endpoints.web.exposure.include=health,gateway`，在网关不使用 Spring Security 且过滤器不保护 Actuator 本地端点的前提下，会公开 `/actuator/gateway/**` 路由信息和潜在管理能力 | 将基础配置修订为 `management.endpoints.web.exposure.include=health`，行为契约明确本轮只暴露 `/actuator/health`，不得暴露 `/actuator/gateway/**` 或其他 actuator 端点；新增 `ActuatorExposureTest` 测试契约验证配置与外部访问边界 |

## 修订说明（v5 r6）
| 审查意见 | 修改措施 |
|---------|---------|
| `application.yml` 的 Gateway 路由绑定键与当前 Spring Cloud Gateway Server WebFlux 依赖栈的兼容性依据不够明确，且审查要求修正路由配置契约 | 明确采用 `spring.cloud.gateway.server.webflux.routes` 作为 WebFlux Gateway 的路由绑定键，并在设计中绑定到 `spring-cloud-starter-gateway-server-webflux` / Spring Cloud 2025.0.3 / Gateway 4.3.5；根据 Gateway 4.3.5 配置元数据，旧键 `spring.cloud.gateway.routes` 的 replacement 为 `spring.cloud.gateway.server.webflux.routes`；同步把 `RouteConfigurationTest` 调整为验证该键的绑定生效，避免实现阶段误回退到旧键 |
