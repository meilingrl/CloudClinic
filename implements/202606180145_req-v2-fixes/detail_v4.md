# 详细设计（v4）

## 概述
本轮设计修复 `billing-service` JWT 认证过滤器对空 Bearer 认证头的识别缺陷。范围限定为 `BillingJwtAuthenticationFilter` 的 Authorization 头解析逻辑，以及必要时补强 `BillingJwtAuthenticationFilterTest` 中对空 Bearer 的断言。

实现后，`Authorization: Bearer`、`Authorization: Bearer `、`Authorization: Bearer    ` 以及 Bearer 前缀后 `trim()` 为空的请求，都必须由过滤器直接返回 `AUTH_REQUIRED`，不得继续调用后续 `FilterChain`，也不得调用 `jwtTokenProvider.parseClaims(...)`。缺失 `Authorization` 或不属于 Bearer 认证方案的请求继续进入后续 Spring Security 流程，保持由 `JsonAuthenticationEntryPoint` 返回 `AUTH_REQUIRED` 的既有契约。

本轮不改变 billing 公共接口授权策略、不调整患者账单本人校验、不修改 JWT claims 到 `CurrentUserInfo` 的映射、不改变内部接口、文档资源和健康检查的 bypass 契约。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilter.java` | 修改 | 将 Bearer 方案识别与 token 提取分离；对 Bearer 方案但 token 缺失或 trim 后为空的请求直接写出 `AUTH_REQUIRED`。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java` | 修改 | 保留并必要时补强空 Bearer 测试，覆盖精确 `Authorization: Bearer` 不继续 filter chain 且不解析 JWT。 |

## 类型定义

### BillingJwtAuthenticationFilter
**形态**：class，extends `org.springframework.web.filter.OncePerRequestFilter`  
**包路径**：`com.neusoft.cloudclinic.billing.security`  
**职责**：对 billing 公共业务请求解析用户 JWT，建立当前用户上下文；对 Bearer 认证格式错误直接输出统一 JSON 失败响应。

**字段调整**：
| 字段 | 类型 | 要求 |
|------|------|------|
| `private static final String BEARER_SCHEME` | `String` | 新增或替换原 `BEARER_PREFIX`，固定值为 `"Bearer"`，用于识别认证方案本身。 |
| `private final JwtTokenProvider jwtTokenProvider` | `JwtTokenProvider` | 保持不变，用于解析非空 JWT。 |
| `private final ObjectMapper objectMapper` | `ObjectMapper` | 保持不变，用于写出 `Result.failure(...)` JSON。 |

**构造方式**：
| 构造器签名 | 说明 |
|-----------|------|
| `public BillingJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper)` | 保持不变，由 `BillingSecurityConfig` 注册。 |

**公开/覆写接口**：
| 方法签名 | 说明 |
|---------|------|
| `protected boolean shouldNotFilter(HttpServletRequest request)` | 保持 v3 契约：内部 billing、文档资源和 `/actuator/health` 不解析用户 JWT。 |
| `protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException` | 调整 Authorization 头解析流程；其余 JWT 解析、上下文写入和异常映射保持不变。 |

**新增私有方法契约**：
| 方法签名 | 返回/行为 |
|---------|-----------|
| `private boolean isBearerAuthorization(String authorization)` | 当 `authorization` 精确等于 `"Bearer"`，或以 `"Bearer"` 后跟至少一个空白字符的形式开始时返回 `true`；`authorization == null` 返回 `false`；`"Basic xxx"`、`"Token xxx"`、`"BearerToken"`、`"bearer xxx"` 返回 `false`。大小写策略保持现有大写 `Bearer` 语义，不新增大小写不敏感行为。 |
| `private String extractBearerToken(String authorization)` | 仅在 `isBearerAuthorization(authorization)` 为 `true` 后调用；返回 `authorization.substring(BEARER_SCHEME.length()).trim()`。对精确 `"Bearer"` 返回空字符串，对 `"Bearer "` 或 `"Bearer    "` 返回空字符串，对 `"Bearer access-token"` 返回 `"access-token"`。 |
| `private void writeFailure(HttpServletResponse response, ErrorCode errorCode) throws IOException` | 保持现有签名和响应格式不变。 |

**认证分支契约**：
| 场景 | 处理 |
|------|------|
| `Authorization` 缺失 | 调用 `filterChain.doFilter(request, response)`；不调用 `jwtTokenProvider.parseClaims(...)`；由后续 Spring Security 处理未认证。 |
| `Authorization` 不属于 Bearer 认证方案，如 `Basic abc`、`Token abc`、`BearerToken abc`、`bearer abc` | 调用 `filterChain.doFilter(request, response)`；不调用 `jwtTokenProvider.parseClaims(...)`；保持既有非 Bearer 行为。 |
| `Authorization: Bearer` | `extractBearerToken(...)` 得到空字符串；直接 `writeFailure(response, ErrorCode.AUTH_REQUIRED)`；不继续 filter chain；不调用 `jwtTokenProvider.parseClaims(...)`。 |
| `Authorization: Bearer ` 或 `Authorization: Bearer    ` | `extractBearerToken(...)` trim 后为空；直接返回 `AUTH_REQUIRED`；不继续 filter chain；不调用 `jwtTokenProvider.parseClaims(...)`。 |
| `Authorization: Bearer access-token` | 使用 `"access-token"` 调用 `jwtTokenProvider.parseClaims(token)`；后续合法、过期、非法 JWT 行为保持 v3 契约。 |
| `Authorization: Bearer    access-token   ` | 使用 trim 后的 `"access-token"` 调用 `jwtTokenProvider.parseClaims(token)`。 |

**JWT claims 到 CurrentUserInfo 映射**：保持 v3 设计不变。

| CurrentUserInfo 字段 | JwtTokenProvider 方法 |
|----------------------|----------------------|
| `accountId` | `getAccountId(Claims claims)` |
| `activeRole` | `getActiveRole(Claims claims)` |
| `roles` | `getRoles(Claims claims)` |
| `patientId` | `getPatientId(Claims claims)` |
| `staffId` | `getStaffId(Claims claims)` |
| `departmentId` | `getDepartmentId(Claims claims)` |
| `profileId` | `getProfileId(Claims claims)` |
| `tenant` | `getTenant(Claims claims)` |
| `permissionsVersion` | `getPermissionsVersion(Claims claims)` |
| `tokenVersion` | `getTokenVersion(Claims claims)` |

### BillingJwtAuthenticationFilterTest
**形态**：JUnit 5 test class  
**包路径**：`com.neusoft.cloudclinic.billing.security`  
**职责**：验证 billing JWT filter 的 bypass、Bearer 解析、错误响应和合法 JWT 上下文写入契约。

**现有测试保留**：
| 方法签名 | 本轮要求 |
|---------|----------|
| `void internalDocumentationAndHealthPathsBypassUserJwtParsing() throws Exception` | 保持通过，确认 bypass 路径不解析 JWT。 |
| `void missingAuthorizationContinuesToSpringSecurityEntryPoint() throws Exception` | 保持通过，确认缺失认证头继续链路。 |
| `void blankBearerReturnsAuthRequired() throws Exception` | 保持通过，确认 `Authorization: Bearer ` 返回 `AUTH_REQUIRED`。 |
| `void bearerPrefixWithoutTokenReturnsAuthRequired() throws Exception` | 必须通过，确认精确 `Authorization: Bearer` 返回 `AUTH_REQUIRED`、`called == false`、不调用 `parseClaims(...)`。 |
| `void invalidUserJwtReturnsAuthRequired() throws Exception` | 保持通过。 |
| `void expiredUserJwtReturnsTokenExpired() throws Exception` | 保持通过。 |
| `void validUserJwtWritesCurrentUserAndSecurityContext() throws Exception` | 保持通过。 |

**可选新增测试**：
| 方法签名 | 断言 |
|---------|------|
| `void whitespaceOnlyBearerTokenReturnsAuthRequired() throws Exception` | `Authorization: Bearer    ` 返回 `AUTH_REQUIRED`；不继续 chain；不调用 `jwtTokenProvider.parseClaims(...)`。 |
| `void nonBearerAuthorizationContinuesToSpringSecurityEntryPoint() throws Exception` | `Authorization: Basic token` 或 `Authorization: BearerToken token` 继续 chain；不调用 `jwtTokenProvider.parseClaims(...)`。仅在现有测试缺少该覆盖时新增。 |

## 错误处理
本轮复用已有错误类型，不新增 `ErrorCode`。

| 错误码 | HTTP 状态 | 使用位置 |
|--------|-----------|----------|
| `AUTH_REQUIRED` | 401 | Bearer 认证方案存在但 token 缺失、为空或 trim 后为空；非法 JWT 仍保持返回该错误。 |
| `TOKEN_EXPIRED` | 401 | JWT 解析抛出 `ExpiredJwtException`，保持 v3 行为。 |

`BillingJwtAuthenticationFilter` 对空 Bearer 不抛异常，直接调用 `writeFailure(response, ErrorCode.AUTH_REQUIRED)` 写出 JSON 响应。响应格式继续为 UTF-8、`application/json`、`Result.failure(errorCode)`，HTTP status 使用 `errorCode.httpStatus().value()`。

## 行为契约
1. Bearer 认证方案识别不得依赖 `"Bearer "` 这个带尾随空格的前缀常量，否则精确 `"Bearer"` 会被误判为非 Bearer。
2. 缺失 `Authorization` 与非 Bearer 认证头必须继续调用后续 filter chain，保持后续 Spring Security entry point 的未认证处理。
3. 只要认证头表示 Bearer 方案，就必须先提取并 trim token；token 为空时立即返回 `AUTH_REQUIRED`。
4. 空 Bearer 分支不得调用 `jwtTokenProvider.parseClaims(...)`，避免把格式错误认证头交给 JWT 解析层。
5. 空 Bearer 分支不得调用 `filterChain.doFilter(...)`，避免受保护接口绕过过滤器错误分支并进入后续链路。
6. 合法 Bearer token、非法 JWT、过期 JWT、JWT claims 映射、`CurrentUserHolder` 和 `SecurityContextHolder` 写入行为保持 v3 契约。
7. `/api/internal/billing/**`、文档资源和 `/actuator/health` 的 `shouldNotFilter(...)` bypass 行为保持不变，即使携带 `Authorization: Bearer` 也不由该用户 JWT filter 处理。

## 依赖关系
- 依赖 Spring Servlet `HttpServletRequest.getHeader("Authorization")` 获取原始认证头。
- 依赖现有 `JwtTokenProvider.parseClaims(String token)` 仅解析非空 Bearer token。
- 依赖现有 `ErrorCode.AUTH_REQUIRED`、`Result.failure(...)` 和 `ObjectMapper` 输出统一 JSON 错误。
- 依赖现有 `BillingJwtAuthenticationFilterTest` 使用 `MockHttpServletRequest`、`MockHttpServletResponse`、`AtomicBoolean` 和 Mockito `verify(..., never()).parseClaims(...)` 断言过滤链行为。

## 验收
编码完成后需至少执行：

```bash
cd /root/work/backend-services
mvn -pl billing-service -Dtest=BillingJwtAuthenticationFilterTest test
```

最终执行：

```bash
cd /root/work/backend-services
mvn -pl billing-service test
```

通过标准：
1. `BillingJwtAuthenticationFilterTest.bearerPrefixWithoutTokenReturnsAuthRequired` 通过。
2. billing-service 全量测试通过。
3. 测试日志中不再出现精确 `Authorization: Bearer` 请求继续调用后续 filter chain 的失败。
