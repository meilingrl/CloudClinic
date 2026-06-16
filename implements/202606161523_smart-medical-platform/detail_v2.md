# 详细设计（v2）

## 概述

在 `common-lib-core` 的 `com.neusoft.cloudclinic.common.security` 包中创建安全基础设施类型：JwtProperties、JwtTokenProvider、ServiceTokenProperties、ServiceTokenProvider、CurrentUser 注解、CurrentUserHolder、CurrentUserArgumentResolver、SecurityConstants。同时修复 ErrorCodeTest 断言。所有类型放在 common-lib-core（无 JPA），确保 api-gateway（WebFlux）和业务服务（Spring MVC）均可引用。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/common-lib-core/pom.xml | 修改 | 添加 jjwt-api、jjwt-impl、jjwt-jackson 依赖 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/JwtProperties.java | 新建 | 用户 JWT 配置属性绑定 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/JwtTokenProvider.java | 新建 | 用户 JWT 签发与解析 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/ServiceTokenProperties.java | 新建 | Service Token 配置属性绑定 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/ServiceTokenProvider.java | 新建 | HMAC-SHA256 Service Token 签发与解析 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUser.java | 新建 | 注解，标注 Controller 方法参数 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserHolder.java | 新建 | ThreadLocal 持有当前请求用户信息 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolver.java | 新建 | 从 JWT claims 解析用户信息填充 CurrentUserHolder |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityConstants.java | 新建 | 安全常量（header name、Bearer prefix 等） |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserInfo.java | 新建 | 当前用户信息数据载体 |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfiguration.java | 新建 | 安全包自动配置，激活 @ConfigurationProperties 并注册 ArgumentResolver |
| backend-services/common-lib-core/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports | 新建 | 注册 SecurityAutoConfiguration 为自动配置 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java | 新建 | JWT 签发/解析单元测试 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/ServiceTokenProviderTest.java | 新建 | Service Token 签发/解析单元测试 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolverTest.java | 新建 | CurrentUserArgumentResolver 单元测试 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/api/ErrorCodeTest.java | 修改 | 修正 @DisplayName 从"17"到"18" |

## pom.xml 修改

在 `common-lib-core/pom.xml` 的 `<dependencies>` 中追加：

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <scope>runtime</scope>
</dependency>
```

父 POM 已在 `dependencyManagement` 中管理 jjwt 0.12.6 版本，common-lib-core 无需声明版本号。

## 类型定义

### SecurityConstants
**形态**：class（final，私有构造）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：安全相关常量集中定义

```java
public final class SecurityConstants {
    private SecurityConstants() {}
    
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String X_ACCOUNT_ID = "X-Account-Id";
    public static final String X_ACTIVE_ROLE = "X-Active-Role";
    public static final String X_TENANT = "X-Tenant";
    public static final String X_PERMISSIONS_VERSION = "X-Permissions-Version";
    public static final String X_TRACE_ID = "X-Trace-Id";
    public static final String X_CALLER_SERVICE = "X-Caller-Service";
    public static final String X_SERVICE_SCOPE = "X-Service-Scope";
    public static final int BEARER_PREFIX_LENGTH = 7;
}
```

**公开接口**：仅公开静态常量字段
**构造方式**：私有构造，禁止实例化
**类型关系**：独立工具类

### JwtProperties
**形态**：class（@ConfigurationProperties）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：绑定 `cloudclinic.jwt.*` 配置属性

```java
@ConfigurationProperties(prefix = "cloudclinic.jwt")
public class JwtProperties {
    private String signingSecret;
    private long accessTokenTtlSeconds = 1800L;   // 30 分钟
    private long refreshTokenTtlSeconds = 604800L; // 7 天
    private String issuer = "cloudclinic";
    
    // getter/setter（Lombok @Data 或手写）
}
```

**公开接口**：
- `String getSigningSecret()`
- `void setSigningSecret(String signingSecret)`
- `long getAccessTokenTtlSeconds()`
- `void setAccessTokenTtlSeconds(long accessTokenTtlSeconds)`
- `long getRefreshTokenTtlSeconds()`
- `void setRefreshTokenTtlSeconds(long refreshTokenTtlSeconds)`
- `String getIssuer()`
- `void setIssuer(String issuer)`

**构造方式**：Spring 属性绑定，默认构造
**类型关系**：被 JwtTokenProvider 持有

### JwtTokenProvider
**形态**：class
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：用户 JWT 签发与解析

```java
public class JwtTokenProvider {
    private final JwtProperties jwtProperties;
    
    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }
    
    public String generateAccessToken(Long accountId, String activeRole, 
            java.util.Set<String> roles, Long patientId, Long staffId, 
            Long departmentId, Long profileId, String tenant, 
            long permissionsVersion, long tokenVersion);
    
    public Jws<Claims> parseToken(String token);
    
    public Claims parseClaims(String token);
    
    public boolean validateToken(String token);
    
    public Long getAccountId(Claims claims);
    public String getActiveRole(Claims claims);
    public java.util.Set<String> getRoles(Claims claims);
    public Long getPatientId(Claims claims);
    public Long getStaffId(Claims claims);
    public Long getDepartmentId(Claims claims);
    public Long getProfileId(Claims claims);
    public String getTenant(Claims claims);
    public long getPermissionsVersion(Claims claims);
    public long getTokenVersion(Claims claims);
    
    private javax.crypto.SecretKey getSigningKey();
}
```

**公开接口**：
- `generateAccessToken(Long accountId, String activeRole, Set<String> roles, Long patientId, Long staffId, Long departmentId, Long profileId, String tenant, long permissionsVersion, long tokenVersion): String` — 签发 access token，设置 iss=jwtProperties.issuer、iat=now、exp=now+accessTokenTtlSeconds（秒），claims 含上述全部字段，roles 存为 JSON array，patientId/staffId/departmentId/profileId 可为 null 时省略 claim
- `parseToken(String token): Jws<Claims>` — 完整解析含签名校验，签名无效或过期抛 JwtException
- `parseClaims(String token): Claims` — 解析并返回 claims body
- `validateToken(String token): boolean` — 校验签名和过期，合法返回 true，否则 false
- `getAccountId(Claims): Long` — 从 claims 取 "accountId"
- `getActiveRole(Claims): String` — 从 claims 取 "activeRole"
- `getRoles(Claims): Set<String>` — 从 claims 取 "roles" 并转为 Set
- `getPatientId(Claims): Long` — 从 claims 取 "patientId"，不存在返回 null
- `getStaffId(Claims): Long` — 从 claims 取 "staffId"，不存在返回 null
- `getDepartmentId(Claims): Long` — 从 claims 取 "departmentId"，不存在返回 null
- `getProfileId(Claims): Long` — 从 claims 取 "profileId"，不存在返回 null
- `getTenant(Claims): String` — 从 claims 取 "tenant"
- `getPermissionsVersion(Claims): long` — 从 claims 取 "permissionsVersion"
- `getTokenVersion(Claims): long` — 从 claims 取 "tokenVersion"

**构造方式**：由 SecurityAutoConfiguration 构造并注册为 Bean
**类型关系**：依赖 JwtProperties；使用 jjwt 0.12.x API（Jwts.builder()、Jwts.parser()、SecretKey、Keys.hmacShaKeyFor()）

JWT claims 结构：
- `iss` = jwtProperties.issuer
- `iat` = 签发时间（秒 epoch）
- `exp` = iat + accessTokenTtlSeconds（秒）
- `accountId` = Long
- `activeRole` = String
- `roles` = JSON array of String
- `patientId` = Long（nullable，null 时不放入 claims）
- `staffId` = Long（nullable，null 时不放入 claims）
- `departmentId` = Long（nullable，null 时不放入 claims）
- `profileId` = Long（nullable，null 时不放入 claims）
- `tenant` = String
- `permissionsVersion` = long
- `tokenVersion` = long

签名方式：HMAC-SHA256，密钥 = jwtProperties.signingSecret 经 Base64 解码或 UTF-8 编码后通过 `Keys.hmacShaKeyFor()` 生成 SecretKey。

### ServiceTokenProperties
**形态**：class（@ConfigurationProperties）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：绑定 `cloudclinic.service-token.*` 配置属性

```java
@ConfigurationProperties(prefix = "cloudclinic.service-token")
public class ServiceTokenProperties {
    private String secret;
    private long ttlSeconds = 300L;  // 默认 5 分钟
    private long allowedClockSkewSeconds = 30L;
    private String issuer = "cloudclinic";
    
    // getter/setter（Lombok @Data 或手写）
}
```

**公开接口**：
- `String getSecret()`
- `void setSecret(String secret)`
- `long getTtlSeconds()`
- `void setTtlSeconds(long ttlSeconds)`
- `long getAllowedClockSkewSeconds()`
- `void setAllowedClockSkewSeconds(long allowedClockSkewSeconds)`
- `String getIssuer()`
- `void setIssuer(String issuer)`

**构造方式**：Spring 属性绑定，默认构造
**类型关系**：被 ServiceTokenProvider 持有

### ServiceTokenProvider
**形态**：class
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：HMAC-SHA256 Service Token 签发与校验

```java
public class ServiceTokenProvider {
    private final ServiceTokenProperties serviceTokenProperties;
    
    public ServiceTokenProvider(ServiceTokenProperties serviceTokenProperties) {
        this.serviceTokenProperties = serviceTokenProperties;
    }
    
    public String generateToken(String callerService, String targetService, 
            String scope, String traceId, String tenant);
    
    public Jws<Claims> parseAndValidate(String token, String expectedAudience);
    
    public void validateScope(Claims claims, String requiredScope);
    
    public Claims parseClaims(String token);
    
    private javax.crypto.SecretKey getSigningKey();
}
```

**公开接口**：
- `generateToken(String callerService, String targetService, String scope, String traceId, String tenant): String` — 签发 service token，设置 iss=serviceTokenProperties.issuer、sub=callerService、aud=targetService、scope、traceId、tenant、iat=now、exp=now+ttlSeconds
- `parseAndValidate(String token, String expectedAudience): Jws<Claims>` — 完整解析含签名校验，校验 audience 是否包含 expectedAudience、校验过期（容许 allowedClockSkewSeconds），校验失败抛 JwtException
- `validateScope(Claims claims, String requiredScope): void` — 校验 claims 中 scope 是否等于 requiredScope 或以 requiredScope 为前缀（支持 `服务.资源.*` 通配），不匹配抛 BusinessException(SERVICE_SCOPE_DENIED)
- `parseClaims(String token): Claims` — 解析并返回 claims body

**构造方式**：由 SecurityAutoConfiguration 构造并注册为 Bean
**类型关系**：依赖 ServiceTokenProperties、ErrorCode；使用 jjwt 0.12.x API

Service Token claims 结构：
- `iss` = serviceTokenProperties.issuer
- `sub` = callerService
- `aud` = targetService（单值 String）
- `scope` = String（格式 `服务.资源.动作`）
- `traceId` = String
- `tenant` = String
- `iat` = 签发时间（秒 epoch）
- `exp` = iat + ttlSeconds

签名方式：HMAC-SHA256，密钥 = serviceTokenProperties.secret 经 `Keys.hmacShaKeyFor()` 生成 SecretKey。

### CurrentUserInfo
**形态**：class
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：当前请求用户信息数据载体，存入 CurrentUserHolder

```java
public class CurrentUserInfo {
    private Long accountId;
    private String activeRole;
    private java.util.Set<String> roles;
    private Long patientId;
    private Long staffId;
    private Long departmentId;
    private Long profileId;
    private String tenant;
    private long permissionsVersion;
    private long tokenVersion;
    
    // 全参构造、getter
}
```

**公开接口**：
- 所有字段 getter 方法
- `CurrentUserInfo(Long accountId, String activeRole, Set<String> roles, Long patientId, Long staffId, Long departmentId, Long profileId, String tenant, long permissionsVersion, long tokenVersion)` — 全参构造

**构造方式**：全参构造
**类型关系**：被 CurrentUserHolder 持有；从 JwtTokenProvider 解析的 Claims 构建

### CurrentUser
**形态**：annotation（@Target.PARAMETER, @Retention.RUNTIME）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：标注在 Controller 方法参数上，指示 Spring MVC 注入当前用户信息

```java
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface CurrentUser {
}
```

**公开接口**：无属性注解
**构造方式**：Java 注解
**类型关系**：被 CurrentUserArgumentResolver 识别

### CurrentUserHolder
**形态**：class（final，私有构造）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：ThreadLocal 持有当前请求的 CurrentUserInfo

```java
public final class CurrentUserHolder {
    private static final ThreadLocal<CurrentUserInfo> HOLDER = new ThreadLocal<>();
    
    private CurrentUserHolder() {}
    
    public static void set(CurrentUserInfo userInfo);
    public static CurrentUserInfo get();
    public static void clear();
}
```

**公开接口**：
- `static void set(CurrentUserInfo userInfo)` — 设置当前线程用户信息
- `static CurrentUserInfo get()` — 获取当前线程用户信息，未设置返回 null
- `static void clear()` — 清除当前线程用户信息

**构造方式**：私有构造，禁止实例化
**类型关系**：被 CurrentUserArgumentResolver 调用；业务服务通过 CurrentUserHolder.get() 获取用户信息

### CurrentUserArgumentResolver
**形态**：class（实现 HandlerMethodArgumentResolver）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：从 JWT claims 解析用户信息填充 CurrentUserHolder

```java
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {
    private final JwtTokenProvider jwtTokenProvider;
    
    public CurrentUserArgumentResolver(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }
    
    @Override
    public boolean supportsParameter(MethodParameter parameter);
    
    @Override
    public Object resolveArgument(MethodParameter parameter, 
            ModelAndViewContainer mavContainer, 
            NativeWebRequest webRequest, 
            WebDataBinderFactory binderFactory);
}
```

**公开接口**：
- `supportsParameter(MethodParameter parameter): boolean` — 当参数标注 @CurrentUser 且类型为 CurrentUserInfo 时返回 true
- `resolveArgument(MethodParameter, ModelAndViewContainer, NativeWebRequest, WebDataBinderFactory): Object` — 从 request 的 Authorization header 提取 Bearer token，调用 jwtTokenProvider.parseClaims() 解析 claims，构建 CurrentUserInfo 并设置到 CurrentUserHolder，返回 CurrentUserInfo；解析失败或 token 无效返回 null（不抛异常，由网关负责初校验）

**构造方式**：由 SecurityAutoConfiguration 构造并注册为 Bean；SecurityAutoConfiguration 通过 WebMvcConfigurer.addArgumentResolvers 自动注册
**类型关系**：实现 HandlerMethodArgumentResolver；依赖 JwtTokenProvider、CurrentUser 注解、CurrentUserHolder、CurrentUserInfo、SecurityConstants

### SecurityAutoConfiguration
**形态**：class（@Configuration、@EnableConfigurationProperties）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：安全包自动配置，激活 ConfigurationProperties Bean、创建 Provider Bean、注册 CurrentUserArgumentResolver

```java
@Configuration
@EnableConfigurationProperties({JwtProperties.class, ServiceTokenProperties.class})
public class SecurityAutoConfiguration implements WebMvcConfigurer {
    
    private final CurrentUserArgumentResolver currentUserArgumentResolver;
    
    public SecurityAutoConfiguration(CurrentUserArgumentResolver currentUserArgumentResolver) {
        this.currentUserArgumentResolver = currentUserArgumentResolver;
    }
    
    @Bean
    public JwtTokenProvider jwtTokenProvider(JwtProperties jwtProperties) {
        return new JwtTokenProvider(jwtProperties);
    }
    
    @Bean
    public ServiceTokenProvider serviceTokenProvider(ServiceTokenProperties serviceTokenProperties) {
        return new ServiceTokenProvider(serviceTokenProperties);
    }
    
    @Bean
    public CurrentUserArgumentResolver currentUserArgumentResolver(JwtTokenProvider jwtTokenProvider) {
        return new CurrentUserArgumentResolver(jwtTokenProvider);
    }
    
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(currentUserArgumentResolver);
    }
}
```

**公开接口**：
- 作为 Spring Boot AutoConfiguration 自动激活，消费方引入 common-lib-core 即自动生效
- 通过 `@EnableConfigurationProperties` 激活 JwtProperties 和 ServiceTokenProperties
- 通过 `@Bean` 方法注册 JwtTokenProvider、ServiceTokenProvider、CurrentUserArgumentResolver
- 通过 `WebMvcConfigurer.addArgumentResolvers` 注册 CurrentUserArgumentResolver

**构造方式**：Spring Boot 自动配置机制实例化
**类型关系**：组合 JwtProperties、ServiceTokenProperties、JwtTokenProvider、ServiceTokenProvider、CurrentUserArgumentResolver

自动配置注册文件 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 内容：
```
com.neusoft.cloudclinic.common.security.SecurityAutoConfiguration
```

## 错误处理

- JwtTokenProvider.parseToken/parseClaims：签名无效或过期抛出 jjwt 的 JwtException（ExpiredJwtException、MalformedJwtException、SignatureException 等），调用方自行决定是否捕获转换
- ServiceTokenProvider.parseAndValidate：签名无效或过期抛 JwtException；audience 不匹配抛 BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)；scope 不匹配抛 BusinessException(ErrorCode.SERVICE_SCOPE_DENIED)；token 过期抛 BusinessException(ErrorCode.SERVICE_TOKEN_EXPIRED)
- CurrentUserArgumentResolver.resolveArgument：token 解析失败时不抛异常，返回 null，由调用方做 null 检查
- 密钥相关异常（Keys.hmacShaKeyFor 失败）：在构造时抛出 IllegalStateException，fail-fast

## 行为契约

### JwtTokenProvider
- **前置条件**：jwtProperties.signingSecret 非空且长度满足 HMAC-SHA256 要求（≥256 bit）
- **后置条件**：generateAccessToken 返回的 token 可被同一实例 parseToken 完整解析
- **状态变化**：无状态变化，纯函数式操作
- **调用顺序**：先设置 JwtProperties 再创建 JwtTokenProvider

### ServiceTokenProvider
- **前置条件**：serviceTokenProperties.secret 非空且长度满足 HMAC-SHA256 要求
- **后置条件**：generateToken 返回的 token 可被同一实例 parseAndValidate 完整解析和校验
- **状态变化**：无状态变化
- **调用顺序**：先设置 ServiceTokenProperties 再创建 ServiceTokenProvider

### CurrentUserHolder
- **前置条件**：set 前 ThreadLocal 为空或旧值
- **后置条件**：set 后 get 返回设置值；clear 后 get 返回 null
- **状态变化**：每次请求开始 set，请求结束 clear
- **调用顺序**：filter/interceptor 中 set → 业务代码中 get → afterCompletion 中 clear

### CurrentUserArgumentResolver
- **前置条件**：Authorization header 存在且格式为 `Bearer {token}`
- **后置条件**：CurrentUserHolder.get() 返回解析后的 CurrentUserInfo
- **状态变化**：设置 CurrentUserHolder 的 ThreadLocal
- **调用顺序**：resolveArgument 内部先 set 到 Holder，Controller 方法参数直接接收返回值

## 依赖关系

### 依赖的已有类型
- `com.neusoft.cloudclinic.common.api.ErrorCode` — SERVICE_AUTH_REQUIRED、SERVICE_SCOPE_DENIED、SERVICE_TOKEN_EXPIRED
- `com.neusoft.cloudclinic.common.exception.BusinessException` — 抛出业务异常
- `io.jsonwebtoken.*`（jjwt-api 0.12.x）— Jwts、Claims、Jws、JwtException 等
- `javax.crypto.SecretKey` — HMAC 签名密钥
- Spring Framework — @Configuration、@EnableConfigurationProperties、@ConfigurationProperties、@Bean、HandlerMethodArgumentResolver、NativeWebRequest、WebMvcConfigurer 等

### 暴露给后续任务的公开接口
- `JwtTokenProvider.generateAccessToken()` — auth-service 签发 access token
- `JwtTokenProvider.parseToken()/parseClaims()/validateToken()` — 网关初校验、业务服务二次校验
- `ServiceTokenProvider.generateToken()` — Feign 拦截器签发 service token
- `ServiceTokenProvider.parseAndValidate()` — 目标服务校验 service token
- `ServiceTokenProvider.validateScope()` — 方法级 service scope 校验
- `CurrentUserHolder.get()` — 业务服务获取当前用户信息
- `CurrentUser` 注解 — Controller 参数标注
- `SecurityConstants` — header name 常量
- `SecurityAutoConfiguration` — 自动配置（消费方无需手动激活）

### 向后兼容
- ErrorCode 枚举已有 18 个常量（含 SERVICE_AUTH_REQUIRED、SERVICE_SCOPE_DENIED、SERVICE_TOKEN_EXPIRED、CAPABILITY_NOT_READY），无需新增
- ErrorCodeTest.allConstantsPresent 已断言 hasSize(18)，无需修改断言值；display name 仍为"17"属于 R1 遗留的文本疏漏，本任务同步修正 display name 为"18"

## 配置属性约定

```yaml
cloudclinic:
  jwt:
    signing-secret: ${JWT_SIGNING_SECRET:default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256}
    access-token-ttl-seconds: 1800    # 30 分钟
    refresh-token-ttl-seconds: 604800 # 7 天
    issuer: cloudclinic
  service-token:
    secret: ${SERVICE_TOKEN_SECRET:default-dev-service-token-secret-key-at-least-256-bits-long}
    ttl-seconds: 300              # 5 分钟
    allowed-clock-skew-seconds: 30
    issuer: cloudclinic
```

密钥通过环境变量注入，禁止硬编码。开发环境提供默认值仅用于本地调试。

## 修订说明（v2 r1)
| 审查意见 | 修改措施 |
|---------|---------|
| BEARER_PREFIX_LENGTH 类型为 String，应改为 int | 改为 `public static final int BEARER_PREFIX_LENGTH = 7;` |
| JwtProperties 与 ServiceTokenProperties TTL 时间单位不一致 | 统一为秒：JwtProperties 字段改名为 `accessTokenTtlSeconds`（默认 1800）和 `refreshTokenTtlSeconds`（默认 604800），yaml key 同步更新 |
| ConfigurationProperties 激活机制缺失，运行时 Bean 注入失败 | 新增 `SecurityAutoConfiguration`（@Configuration + @EnableConfigurationProperties），注册 JwtTokenProvider/ServiceTokenProvider/CurrentUserArgumentResolver 为 @Bean，实现 WebMvcConfigurer 自动注册 ArgumentResolver，通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 暴露为自动配置；JwtTokenProvider 和 ServiceTokenProvider 去掉 @Component 改由 AutoConfiguration 创建 |
| ErrorCodeTest display name "17" 与断言 hasSize(18) 不一致 | 本任务同步修正 display name 为"18"，加入文件规划表 |
| expiresAt claim 与标准 exp 重复 | 删除自定义 `expiresAt` claim 和 `getExpiresAt()` 方法，业务代码直接使用 `Claims.getExpiration()` 获取过期时间 |
