# 详细设计（v1）

## 概述
本轮设计修复 api-gateway 对患者兼容登录和注册入口的匿名访问配置，使 `POST /api/patient/login` 与 `POST /api/patient/register` 在网关认证过滤器中作为 public path 放行，同时保持 `/api/patient/info` 等患者资料接口仍需 JWT。设计范围仅覆盖 api-gateway 的配置、默认属性和过滤器单元测试，不改造认证模型、路由规则、patient-service 控制器或路径匹配算法。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/api-gateway/src/main/resources/application.yml | 修改 | 在 `cloudclinic.gateway.auth.public-paths` 显式配置中加入患者兼容登录和注册路径，保证正式配置经网关放行匿名入口。 |
| backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java | 修改 | 在未显式配置时的默认 `publicPaths` 中加入同一组患者兼容入口，保证测试、默认启动和外部配置缺省场景行为一致。 |
| backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java | 修改 | 补充患者兼容 public path 放行和患者资料接口仍需认证的单元测试。 |

## 类型定义

### GatewayAuthProperties
**形态**：class
**包路径**：`com.neusoft.cloudclinic.gateway.auth`
**职责**：承载 `cloudclinic.gateway.auth` 配置，并为网关认证过滤器提供 public path、SSE、WebSocket 相关认证策略参数。

现有类型签名保持不变：

```java
@ConfigurationProperties(prefix = "cloudclinic.gateway.auth")
public class GatewayAuthProperties
```

**字段规格**：
| 字段 | 类型 | 设计要求 |
|------|------|----------|
| `private List<String> publicPaths` | `java.util.List<java.lang.String>` | 默认列表必须包含 `/api/patient/login` 与 `/api/patient/register`，位置放在 `/api/auth/refresh` 之后或同一 auth public path 分组附近。 |
| `private String streamEventsPattern` | `java.lang.String` | 保持现状，不调整。 |
| `private String streamAccessTokenParam` | `java.lang.String` | 保持现状，不调整。 |
| `private String notificationWebSocketPath` | `java.lang.String` | 保持现状，不调整。 |
| `private String sessionControlWebSocketPath` | `java.lang.String` | 保持现状，不调整。 |

**公开接口**：
| 方法签名 | 行为 |
|---------|------|
| `public List<String> getPublicPaths()` | 返回包含默认 public paths 或配置绑定后的 public paths。 |
| `public void setPublicPaths(List<String> publicPaths)` | 保持 Spring Boot 配置绑定入口语义不变。 |
| `public String getStreamEventsPattern()` | 保持现状。 |
| `public void setStreamEventsPattern(String streamEventsPattern)` | 保持现状。 |
| `public String getStreamAccessTokenParam()` | 保持现状。 |
| `public void setStreamAccessTokenParam(String streamAccessTokenParam)` | 保持现状。 |
| `public String getNotificationWebSocketPath()` | 保持现状。 |
| `public void setNotificationWebSocketPath(String notificationWebSocketPath)` | 保持现状。 |
| `public String getSessionControlWebSocketPath()` | 保持现状。 |
| `public void setSessionControlWebSocketPath(String sessionControlWebSocketPath)` | 保持现状。 |

**构造方式**：继续使用无参构造，由字段初始化器填充默认值；Spring Boot 通过 `@ConfigurationProperties` 绑定覆盖字段。

**类型关系**：被 `GatewayAuthenticationFilter` 和 `SessionControlAuthWebFilter` 构造注入使用。本轮不新增继承、接口实现或组合关系。

### GatewayAuthenticationFilterTest
**形态**：JUnit 5 test class
**包路径**：`com.neusoft.cloudclinic.gateway.filter`
**职责**：验证 `GatewayAuthenticationFilter` 在 public path、SSE bypass、缺失 token、有效 token 和 WebSocket token 场景下的行为。

现有类型签名保持不变：

```java
class GatewayAuthenticationFilterTest
```

**新增测试方法**：
| 方法签名 | 断言目标 |
|---------|----------|
| `void patientLoginBypassesAuthentication()` | 使用 `MockServerHttpRequest.post("/api/patient/login")` 构造匿名请求；执行过滤器后断言 filter chain 被调用，响应状态为 `null`。 |
| `void patientRegisterBypassesAuthentication()` | 使用 `MockServerHttpRequest.post("/api/patient/register")` 构造匿名请求；执行过滤器后断言 filter chain 被调用，响应状态为 `null`。 |
| `void patientInfoStillRequiresAuthentication()` | 使用 `MockServerHttpRequest.get("/api/patient/info")` 构造匿名请求；执行过滤器后断言 filter chain 未被调用，响应状态为 `HttpStatus.UNAUTHORIZED`。 |

**可选测试方法**：
| 方法签名 | 断言目标 |
|---------|----------|
| `void defaultPublicPathsContainPatientCompatEntrypoints()` | 直接断言 `new GatewayAuthProperties().getPublicPaths()` 包含 `/api/patient/login` 与 `/api/patient/register`。该断言可放入当前测试类，避免为单个属性新增 Spring 上下文测试。 |

**构造方式**：沿用现有测试字段：

```java
private final GatewayAuthenticationFilter filter = new GatewayAuthenticationFilter(
        new GatewayAuthProperties(),
        tokenExtractor,
        new GatewayJwtVerifier(jwtTokenProvider),
        new GatewayErrorWriter(new JacksonConfig().objectMapper()));
```

**类型关系**：仅依赖既有 `GatewayAuthenticationFilter`、`GatewayAuthProperties`、`GatewayJwtVerifier`、`GatewayTokenExtractor`、`GatewayErrorWriter`、`MockServerWebExchange` 和 AssertJ。

## 错误处理
本轮不新增错误类型。匿名访问 `/api/patient/info` 时仍由 `GatewayAuthenticationFilter` 在缺失 token 分支调用：

```java
errorWriter.write(exchange, ErrorCode.AUTH_REQUIRED)
```

测试期望响应状态为 `HttpStatus.UNAUTHORIZED`。患者兼容登录和注册命中 public path 时不得写入错误响应，响应状态保持未设置。

## 行为契约
1. `cloudclinic.gateway.auth.public-paths` 显式配置必须包含：
   - `/api/patient/login`
   - `/api/patient/register`
2. `GatewayAuthProperties` 的默认 `publicPaths` 必须包含同样两个路径。
3. `GatewayAuthenticationFilter.filter(...)` 对 `/api/patient/login` 与 `/api/patient/register` 的匿名请求必须走 `isPublicPath(path)` 放行分支，并调用 `GatewayFilterChain.filter(exchange)`。
4. `/api/patient/info` 不得加入 public paths；匿名访问该路径仍满足 `requiresAuthentication(path)`，缺少 token 时返回 `AUTH_REQUIRED` 对应的 401。
5. 本轮不引入 HTTP method 条件。由于当前 `isPublicPath(String path)` 只按路径匹配，设计接受同一路径其他方法也会被 public path 规则放行的既有模型；不在本任务中扩展为 method-aware public path。
6. 本轮不调整 `PathPatternParser`、SSE bypass、通知 WebSocket、JWT header 注入或 service token 行为。

## 依赖关系
- 依赖 Spring Boot `@ConfigurationProperties` 对 `GatewayAuthProperties` 的既有绑定机制。
- 依赖 `GatewayAuthenticationFilter` 的既有 public path 判断链路：`filter(...)` -> `isPublicPath(path)` -> `matches(pattern, path)`。
- 依赖 `GatewayErrorWriter` 与 `ErrorCode.AUTH_REQUIRED` 的既有 401 输出语义。
- 依赖 JUnit 5、AssertJ、Spring `MockServerHttpRequest`、`MockServerWebExchange` 和 Reactor `Mono` 完成单元测试。
- 后续编码验证命令为：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```
