# 详细设计（v3）

## 概述
本轮设计修复 `billing-service` 公共收费账单患者入口的认证与本人校验边界。范围限定在患者侧账单列表、账单详情和支付三个入口，以及这些入口依赖的 billing 本地 JWT 认证过滤器、JSON 认证失败响应和应用服务患者归属校验。

实现后，`/api/billing/**` 公共业务接口默认需要认证；`/api/internal/billing/**`、Swagger/Knife4j/WebJar 文档资源和 `/actuator/health` 继续由 Spring Security 放行，内部接口仍由 `ServiceTokenGuard` 在控制器内校验 service token scope。患者侧账单列表不再接收或信任 query `patientId`；账单详情和支付必须用当前 JWT 中的 `patientId` 与 `ChargeBill.patientId` 做服务端归属校验。缺少患者身份、当前活动角色不是 `PATIENT` 或访问他人账单时返回 `FORBIDDEN`；患者身份访问不存在账单时返回 `NOT_FOUND`；未登录或无效用户 JWT 由 security 层返回 `AUTH_REQUIRED`，过期 JWT 返回 `TOKEN_EXPIRED`。

本轮不设计收费员/管理员退款审批、发票、日结的完整角色授权，不改变内部建单、内部支付、退款、发票、日结和 outbox 领域行为。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java` | 修改 | 接入 billing JWT filter 与 JSON authentication entry point；将非文档、非健康检查、非内部 billing 的请求改为 authenticated；注册新增 security bean。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilter.java` | 新建 | 解析公共接口 Bearer JWT，构造 `CurrentUserInfo`，写入 `CurrentUserHolder` 和 `SecurityContextHolder`；对空 Bearer、非法和过期 token 输出 JSON 错误。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/BillingAuthenticationToken.java` | 新建 | 将 `CurrentUserInfo` 包装为 Spring Security 已认证 principal，并从 roles 生成 `ROLE_` authorities。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/JsonAuthenticationEntryPoint.java` | 新建 | Spring Security 未认证入口的 JSON 响应，返回 `Result.failure(ErrorCode.AUTH_REQUIRED)`。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java` | 修改 | 患者账单列表、详情、支付入口接收 `@CurrentUser CurrentUserInfo`，不再使用客户端 `patientId` 决定数据范围。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java` | 修改 | 新增患者侧列表、详情和支付方法；校验 `activeRole=PATIENT`、`patientId` 非空和账单归属；保留现有内部 `pay(Long, PayChargeBillRequest)` 等业务方法。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java` | 新建 | 覆盖 bypass path、合法 JWT 写入上下文、非法 JWT、空 Bearer 和过期 JWT。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfigTest.java` | 新建 | 覆盖公共 billing API 未登录返回 `AUTH_REQUIRED`、内部/文档/健康检查放行、filter chain 包含 billing JWT filter。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 新建 | 覆盖患者本人列表、详情、支付绑定 `@CurrentUser` 并调用患者侧应用服务方法；列表入口不再要求 query `patientId`。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 修改 | 补充患者本人读取/支付、跨患者读取/支付、非患者身份、缺少 patientId、账单不存在和跨患者支付无 payment/outbox 的服务层测试；调整旧支付测试覆盖内部支付方法。 |

## 类型定义

### BillingSecurityConfig
**形态**：Spring `@Configuration` class  
**包路径**：`com.neusoft.cloudclinic.billing.config`  
**职责**：定义 billing-service 的无状态 servlet security filter chain 和本地 security bean。

**公开接口**：
| 方法签名 | 说明 |
|---------|------|
| `public SecurityFilterChain billingSecurityFilterChain(HttpSecurity http, BillingJwtAuthenticationFilter jwtFilter, JsonAuthenticationEntryPoint entryPoint, CurrentUserHolderCleanupFilter cleanupFilter) throws Exception` | 配置 CSRF 禁用、STATELESS session、JSON authentication entry point、路径授权、cleanup filter 和 JWT filter。 |
| `public CurrentUserHolderCleanupFilter currentUserHolderCleanupFilter()` | 保留现有 cleanup filter bean。 |
| `public BillingJwtAuthenticationFilter billingJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper)` | 新增 billing JWT filter bean。 |
| `public JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint(ObjectMapper objectMapper)` | 新增 JSON authentication entry point bean。 |

**授权路径契约**：
| 路径 | Spring Security 行为 |
|------|----------------------|
| `/swagger-ui.html`、`/swagger-ui/**`、`/v3/api-docs/**`、`/doc.html`、`/webjars/**`、`/knife4j/**` | `permitAll()`，JWT filter 不解析用户 token。 |
| `/actuator/health` | `permitAll()`，JWT filter 不解析用户 token。 |
| `/api/internal/billing/**` | `permitAll()`，JWT filter 不解析用户 token；控制器继续用 `ServiceTokenGuard` 校验内部 token。 |
| 其他请求，包括 `/api/billing/**` | `authenticated()`。无认证上下文时由 `JsonAuthenticationEntryPoint` 返回 `AUTH_REQUIRED`。 |

**类型关系**：
- 依赖 `BillingJwtAuthenticationFilter` 建立 `SecurityContextHolder` 认证。
- 依赖 `CurrentUserHolderCleanupFilter` 在请求结束后清理 `CurrentUserHolder` 与 `SecurityContextHolder`。
- 依赖 common-lib-core 自动配置的 `CurrentUserArgumentResolver` 支持控制器 `@CurrentUser CurrentUserInfo` 参数。

### BillingJwtAuthenticationFilter
**形态**：class，extends `org.springframework.web.filter.OncePerRequestFilter`  
**包路径**：`com.neusoft.cloudclinic.billing.security`  
**职责**：对 billing 公共业务请求解析用户 JWT，建立当前用户上下文；对认证格式错误直接输出统一 JSON 失败响应。

**字段**：
| 字段 | 类型 | 说明 |
|------|------|------|
| `private static final String BEARER_PREFIX` | `String` | 固定为 `"Bearer "`。 |
| `private final JwtTokenProvider jwtTokenProvider` | `JwtTokenProvider` | 解析 JWT claims 并提取当前用户字段。 |
| `private final ObjectMapper objectMapper` | `ObjectMapper` | 写出 `Result.failure(...)` JSON。 |

**构造方式**：
| 构造器签名 | 说明 |
|-----------|------|
| `public BillingJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper)` | 由 `BillingSecurityConfig` 注册。 |

**公开/覆写接口**：
| 方法签名 | 说明 |
|---------|------|
| `protected boolean shouldNotFilter(HttpServletRequest request)` | 对 `/api/internal/billing/**`、文档资源和 `/actuator/health` 返回 `true`。 |
| `protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException` | 解析 Bearer token，写入当前用户上下文，或返回认证错误。 |

**JWT claims 到 CurrentUserInfo 映射**：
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

**认证失败契约**：
| 场景 | 处理 |
|------|------|
| `Authorization` 缺失或不以 `"Bearer "` 开头 | 不直接写响应，继续 filter chain；受保护路径最终由 `JsonAuthenticationEntryPoint` 返回 `AUTH_REQUIRED`。 |
| `Authorization: Bearer` 或 trim 后 token 为空 | 直接返回 `ErrorCode.AUTH_REQUIRED`，不继续 filter chain。 |
| `jwtTokenProvider.parseClaims(token)` 抛出 `ExpiredJwtException` | 直接返回 `ErrorCode.TOKEN_EXPIRED`，不继续 filter chain。 |
| `jwtTokenProvider.parseClaims(token)` 抛出 `JwtException` 或 `IllegalArgumentException` | 直接返回 `ErrorCode.AUTH_REQUIRED`，不继续 filter chain。 |
| JWT 合法 | 创建 `CurrentUserInfo`，调用 `CurrentUserHolder.set(currentUser)`，并设置 `SecurityContextHolder.getContext().setAuthentication(new BillingAuthenticationToken(currentUser))` 后继续 filter chain。 |

**响应格式**：
| 字段 | 值 |
|------|----|
| HTTP status | `errorCode.httpStatus().value()` |
| encoding | `UTF-8` |
| content type | `application/json` |
| body | `Result.failure(errorCode)` |

### BillingAuthenticationToken
**形态**：class，extends `org.springframework.security.authentication.AbstractAuthenticationToken`  
**包路径**：`com.neusoft.cloudclinic.billing.security`  
**职责**：将 `CurrentUserInfo` 暴露为 Spring Security principal。

**字段**：
| 字段 | 类型 | 说明 |
|------|------|------|
| `private final CurrentUserInfo principal` | `CurrentUserInfo` | 当前登录用户。 |

**构造方式**：
| 构造器签名 | 说明 |
|-----------|------|
| `public BillingAuthenticationToken(CurrentUserInfo principal)` | 从 `principal.getRoles()` 生成 `ROLE_{role}` authorities；构造后调用 `setAuthenticated(true)`。 |

**公开接口**：
| 方法签名 | 返回 |
|---------|------|
| `public Object getCredentials()` | 空字符串 `""`。 |
| `public CurrentUserInfo getPrincipal()` | 构造时传入的 `CurrentUserInfo`。 |

**类型关系**：由 `BillingJwtAuthenticationFilter` 创建并写入 `SecurityContextHolder`。

### JsonAuthenticationEntryPoint
**形态**：class，implements `org.springframework.security.web.AuthenticationEntryPoint`  
**包路径**：`com.neusoft.cloudclinic.billing.security`  
**职责**：当 Spring Security 发现受保护请求没有认证上下文时，返回 JSON 认证失败响应。

**字段**：
| 字段 | 类型 | 说明 |
|------|------|------|
| `private final ObjectMapper objectMapper` | `ObjectMapper` | 序列化 `Result.failure(ErrorCode.AUTH_REQUIRED)`。 |

**构造方式**：
| 构造器签名 | 说明 |
|-----------|------|
| `public JsonAuthenticationEntryPoint(ObjectMapper objectMapper)` | 由 `BillingSecurityConfig` 注册。 |

**公开接口**：
| 方法签名 | 说明 |
|---------|------|
| `public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException` | 设置 `401`、`UTF-8`、`application/json`，写出 `Result.failure(ErrorCode.AUTH_REQUIRED)`。 |

### BillingController
**形态**：Spring `@RestController`  
**包路径**：`com.neusoft.cloudclinic.billing.controller`  
**职责**：提供 billing 公共 REST 接口；本轮只改变患者账单列表、详情、支付三个入口的认证上下文传递方式。

**修改后的患者侧公开接口**：
| HTTP | 方法签名 | 应用服务调用 |
|------|----------|--------------|
| `GET /api/billing/charge-bills` | `public Result<List<ChargeBillResponse>> list(@CurrentUser CurrentUserInfo currentUser)` | `billingApplicationService.listForCurrentPatient(currentUser)` |
| `GET /api/billing/charge-bills/{chargeBillId}` | `public Result<ChargeBillResponse> get(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId)` | `billingApplicationService.getForCurrentPatient(currentUser, chargeBillId)` |
| `POST /api/billing/charge-bills/{chargeBillId}/pay` | `public Result<PaymentResponse> pay(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId, @Valid @RequestBody PayChargeBillRequest request)` | `billingApplicationService.payForCurrentPatient(currentUser, chargeBillId, request)` |

**移除的患者侧接口入参**：
| 原位置 | 移除内容 | 原因 |
|--------|----------|------|
| `GET /api/billing/charge-bills` | `@RequestParam Long patientId` | 患者数据范围必须来自当前 JWT `CurrentUserInfo.patientId`，不能由客户端 query 参数决定。 |

**保持不变的接口**：`applyRefund`、`listRefunds`、`approveRefund`、`rejectRefund`、`manual-close`、`issueInvoice`、`listInvoices`、`reprintInvoice`、`settlements` 系列方法签名和应用服务调用本轮不改；它们会因 `BillingSecurityConfig` 改为 authenticated 而需要登录，但本轮不做收费员/管理员角色授权设计。

### BillingApplicationService
**形态**：Spring `@Service`  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：维护 billing 领域行为；本轮新增患者侧账单访问边界，保留内部服务调用和既有资金事件行为。

**新增患者侧公开接口**：
| 方法签名 | 事务 | 说明 |
|---------|------|------|
| `public List<ChargeBillResponse> listForCurrentPatient(CurrentUserInfo currentUser)` | `@Transactional(readOnly = true)` | 校验当前用户为患者后，使用 JWT 中的 `patientId` 调用 `chargeBillRepository.findByPatientIdOrderByCreatedAtDesc(patientId)`。 |
| `public ChargeBillResponse getForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId)` | `@Transactional(readOnly = true)` | 校验当前用户为患者；查询账单；不存在返回 `NOT_FOUND`；存在但 `ChargeBill.patientId` 不等于当前 `patientId` 返回 `FORBIDDEN`；本人账单返回 DTO。 |
| `public PaymentResponse payForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId, PayChargeBillRequest request)` | `@Transactional` | 校验当前用户为患者；查询账单；不存在返回 `NOT_FOUND`；跨患者返回 `FORBIDDEN`；本人账单复用既有支付状态变更、payment 创建和 outbox 发布逻辑。 |

**保留的内部/通用公开接口**：
| 方法签名 | 本轮要求 |
|---------|----------|
| `public CreateChargeBillResult createChargeBill(CreateChargeBillRequest request, String sourceService)` | 保持现有内部建单幂等和 outbox 行为不变。 |
| `public PaymentResponse pay(Long chargeBillId, PayChargeBillRequest request)` | 保持现有内部支付入口，供 `InternalBillingController` 在 service token scope 校验后调用；不做患者 JWT 归属校验。 |
| `public RefundResponse applyRefund(Long chargeBillId, ApplyRefundRequest request)` 等退款方法 | 保持现有行为不变。 |
| `public InvoiceResponse issueInvoice(Long chargeBillId, IssueInvoiceRequest request)` 等发票方法 | 保持现有行为不变。 |
| `public SettlementResponse createSettlement(CreateSettlementRequest request)` 等日结方法 | 保持现有行为不变。 |

**新增/调整的私有方法契约**：
| 方法签名 | 说明 |
|---------|------|
| `private Long requirePatientId(CurrentUserInfo currentUser)` | 当 `currentUser == null`、`currentUser.getPatientId() == null` 或 `!"PATIENT".equals(currentUser.getActiveRole())` 时抛出 `new BusinessException(ErrorCode.FORBIDDEN)`；否则返回 `currentUser.getPatientId()`。 |
| `private void requirePatientOwnership(ChargeBill bill, Long currentPatientId)` | 当 `!currentPatientId.equals(bill.getPatientId())` 时抛出 `new BusinessException(ErrorCode.FORBIDDEN)`。 |
| `private PaymentResponse payBill(ChargeBill bill, PayChargeBillRequest request)` | 承载既有支付领域行为：状态校验、`PaymentRecord` 创建、`ChargeBill` paid 字段更新、`PaymentSucceededEvent` outbox 发布和 response 构造。 |

**方法调用关系**：
| 入口 | 调用顺序 |
|------|----------|
| `listForCurrentPatient` | `requirePatientId(currentUser)` -> `findByPatientIdOrderByCreatedAtDesc(patientId)` -> `toChargeBillResponse` |
| `getForCurrentPatient` | `requirePatientId(currentUser)` -> `findById(chargeBillId)` -> `requirePatientOwnership(bill, patientId)` -> `toChargeBillResponse` |
| `payForCurrentPatient` | `requirePatientId(currentUser)` -> `findById(chargeBillId)` -> `requirePatientOwnership(bill, patientId)` -> `payBill(bill, request)` |
| `pay` | `findById(chargeBillId)` -> `payBill(bill, request)` |

**错误顺序契约**：
| 场景 | 期望错误 |
|------|----------|
| 公共账单接口无 `Authorization` | security entry point 返回 `AUTH_REQUIRED`。 |
| 公共账单接口 `Authorization` 为非法 Bearer 或空 Bearer | `BillingJwtAuthenticationFilter` 返回 `AUTH_REQUIRED`。 |
| 公共账单接口 Bearer token 过期 | `BillingJwtAuthenticationFilter` 返回 `TOKEN_EXPIRED`。 |
| 应用服务患者侧方法收到 `currentUser == null` | `FORBIDDEN`。正常 HTTP 未登录请求应在 security 层先返回 `AUTH_REQUIRED`。 |
| `activeRole` 不是 `PATIENT` | `FORBIDDEN`，不查询账单。 |
| `activeRole` 是 `PATIENT` 但 `patientId == null` | `FORBIDDEN`，不查询账单。 |
| 患者身份访问不存在的 `chargeBillId` | `NOT_FOUND`。 |
| 患者身份访问存在但不属于本人的账单 | `FORBIDDEN`。 |
| 患者本人支付已支付、退款中、已退款或其他非 `UNPAID` 账单 | 保持现有 `STATE_CONFLICT`。 |

**状态变更契约**：
| 场景 | payment/outbox 状态 |
|------|--------------------|
| 患者本人支付 `UNPAID` 账单 | 创建 `PaymentRecord`，账单置为 `PAID`，发布 `PaymentSucceededEvent`。 |
| 跨患者支付 | 抛出 `FORBIDDEN`；不得调用 `paymentRecordRepository.save(...)`；不得调用 `outboxEventPublisher.publish(...)`；不得改变账单状态。 |
| 非患者身份支付 | 抛出 `FORBIDDEN`；不得查询账单、创建 payment 或发布 outbox。 |
| 内部 service token 支付 | `InternalBillingController` 校验 `billing.payment.create` 后继续调用现有 `pay(Long, PayChargeBillRequest)`；本轮不新增患者归属校验。 |

## 错误处理
本轮复用已有错误类型，不新增 `ErrorCode`。

| 错误码 | HTTP 状态 | 使用位置 |
|--------|-----------|----------|
| `AUTH_REQUIRED` | 401 | 未登录受保护路径的 `JsonAuthenticationEntryPoint`；空 Bearer、非法 JWT 的 `BillingJwtAuthenticationFilter`。 |
| `TOKEN_EXPIRED` | 401 | JWT 解析抛出 `ExpiredJwtException`。 |
| `FORBIDDEN` | 403 | 非患者活动角色、缺少 JWT patientId、跨患者账单详情或支付。 |
| `NOT_FOUND` | 404 | 患者身份访问不存在账单。 |
| `STATE_CONFLICT` | 409 | 保持现有支付状态冲突行为。 |

应用服务继续通过 `BusinessException` 抛出业务错误，由 common-lib-core `GlobalExceptionHandler` 转换为 `Result.failure(...)` JSON。security filter 和 entry point 不抛业务异常，直接写出 JSON 响应。

## 行为契约
1. `GET /api/billing/charge-bills` 不再定义 `patientId` query 参数；即使客户端继续传 `?patientId=其他患者`，服务端也只能使用当前 JWT 中的 `patientId` 查询列表。
2. `GET /api/billing/charge-bills/{chargeBillId}` 和 `POST /api/billing/charge-bills/{chargeBillId}/pay` 必须先确认当前用户是 `activeRole=PATIENT` 且 `patientId` 非空，再查询账单并校验账单归属。
3. 患者 A 的合法 JWT 访问患者 B 的账单详情或支付患者 B 的账单时返回 `FORBIDDEN`；支付场景不得创建 `PaymentRecord`，不得发布 `PaymentSucceededEvent`，不得修改患者 B 的账单状态。
4. 患者本人支付路径必须保持现有业务语义：只有 `UNPAID` 可支付，已支付或其他状态继续返回 `STATE_CONFLICT`；成功后 payment、bill paid 字段和 outbox payload 与现有内部支付一致。
5. `/api/internal/billing/**` 继续绕过用户 JWT filter，不能被空用户 JWT 拦截；内部接口的认证边界仍是 `ServiceTokenGuard.requireScope(...)`。
6. `/api/billing/**` 以外的非放行路径也应受 `authenticated()` 保护，避免 `.anyRequest().permitAll()` 继续扩大匿名面。
7. `CurrentUserHolderCleanupFilter` 必须仍在 filter chain 中，保证请求结束后清理 `CurrentUserHolder` 和 `SecurityContextHolder`。
8. 本轮不改变 refund、invoice、settlement 控制器方法的业务授权；它们只因全局 security 配置变化而从匿名变为已登录可达，后续由独立任务补齐收费员/管理员授权。

## 依赖关系
- 依赖 `common-lib-core` 中的 `JwtTokenProvider`、`CurrentUserInfo`、`CurrentUserHolder`、`@CurrentUser`、`CurrentUserArgumentResolver`、`ErrorCode`、`Result` 和 `BusinessException`。
- 依赖 `billing-service` 现有 `CurrentUserHolderCleanupFilter` 清理线程上下文。
- 依赖 `ChargeBillRepository.findByPatientIdOrderByCreatedAtDesc(Long patientId)` 和 `ChargeBillRepository.findById(Long chargeBillId)` 获取服务端账单事实。
- 依赖 `BillingApplicationService` 现有 payment 创建和 outbox 发布逻辑；通过私有 `payBill(...)` 复用，避免患者支付和内部支付行为分叉。
- 依赖 Spring Security servlet filter chain、`UsernamePasswordAuthenticationFilter` 之前插入 cleanup filter 和 JWT filter 的既有服务风格。

## 测试设计

### BillingJwtAuthenticationFilterTest
**形态**：JUnit 5 unit test  
**包路径**：`com.neusoft.cloudclinic.billing.security`

**用例**：
| 用例名 | 断言 |
|--------|------|
| `internalDocumentationAndHealthPathsBypassUserJwtParsing` | `/api/internal/billing/**`、文档资源、`/actuator/health` 继续调用 filter chain，且不调用 `jwtTokenProvider.parseClaims(...)`。 |
| `missingAuthorizationContinuesToSpringSecurityEntryPoint` | 缺少 `Authorization` 时 filter 自身不写失败响应，继续 filter chain。 |
| `blankBearerReturnsAuthRequired` | `Authorization: Bearer ` 返回 `AUTH_REQUIRED`，filter chain 不继续。 |
| `invalidUserJwtReturnsAuthRequired` | `JwtException` 返回 `AUTH_REQUIRED`，filter chain 不继续。 |
| `expiredUserJwtReturnsTokenExpired` | `ExpiredJwtException` 返回 `TOKEN_EXPIRED`，filter chain 不继续。 |
| `validUserJwtWritesCurrentUserAndSecurityContext` | 合法 claims 映射为 `CurrentUserInfo`，`CurrentUserHolder.get()` 与 `SecurityContextHolder` 中 authentication 均可见，authentication 类型为 `BillingAuthenticationToken`。 |

### BillingSecurityConfigTest
**形态**：`@WebMvcTest` + `@ContextConfiguration`  
**包路径**：`com.neusoft.cloudclinic.billing.config`

**测试配置**：
| 组件 | 要求 |
|------|------|
| test controller | 定义 `/api/billing/charge-bills`、`/api/internal/billing/ping`、`/actuator/health` 和 `/other` 简单端点。 |
| `@MockBean JwtTokenProvider` | 为合法 token 返回 claims；无 token 场景不需要解析。 |
| `ObjectMapper` | 使用项目默认或测试 bean，确保 JSON 可断言。 |

**用例**：
| 用例名 | 断言 |
|--------|------|
| `publicBillingEndpointWithoutTokenReturnsAuthRequired` | `GET /api/billing/charge-bills` 无 token 返回 401，`$.code == "AUTH_REQUIRED"`。 |
| `validBearerTokenReachesBillingEndpoint` | 合法 Bearer token 访问 `/api/billing/charge-bills` 返回 200，且不创建 session。 |
| `internalAndHealthEndpointsArePermitAll` | `/api/internal/billing/ping` 与 `/actuator/health` 无 token 返回 200。 |
| `otherRequestsRequireAuthenticationAndInteractiveLoginIsDisabled` | `/other` 无 token 返回 `AUTH_REQUIRED`，不出现 Basic 或 form login 重定向响应头。 |
| `securityFilterChainContainsBillingJwtFilter` | `springSecurityFilterChain.getFilters("/api/billing/charge-bills")` 包含 `BillingJwtAuthenticationFilter`，不包含交互式登录过滤器。 |

### BillingControllerTest
**形态**：`@WebMvcTest(BillingController.class)`，使用测试 `WebMvcConfigurer` 提供固定 `@CurrentUser` resolver  
**包路径**：`com.neusoft.cloudclinic.billing.controller`

**用例**：
| 用例名 | 断言 |
|--------|------|
| `listBindsCurrentUserAndDoesNotRequirePatientIdQuery` | `GET /api/billing/charge-bills` 不带 query 也返回成功；verify 调用 `billingApplicationService.listForCurrentPatient(TEST_USER)`。 |
| `listIgnoresClientPatientIdQueryForServiceMethodSelection` | 带 `?patientId=999` 时仍只调用 `listForCurrentPatient(TEST_USER)`，不调用旧 `listByPatient(999L)`。若旧方法被移除，则断言返回成功和患者侧方法调用即可。 |
| `getBindsCurrentUserAndBillId` | `GET /api/billing/charge-bills/99` 调用 `getForCurrentPatient(TEST_USER, 99L)`。 |
| `payBindsCurrentUserBillIdAndBody` | `POST /api/billing/charge-bills/99/pay` 调用 `payForCurrentPatient(TEST_USER, 99L, request)`。 |

### BillingApplicationServiceTest
**形态**：现有 Mockito unit test 扩展  
**包路径**：`com.neusoft.cloudclinic.billing.application`

**新增/调整用例**：
| 用例名 | 断言 |
|--------|------|
| `listForCurrentPatientUsesPatientIdFromCurrentUser` | `patientUser(7L)` 调用时只查询 `findByPatientIdOrderByCreatedAtDesc(7L)`。 |
| `listForCurrentPatientRejectsNonPatientRole` | `activeRole=DOCTOR` 抛 `BusinessException(FORBIDDEN)`，不查询 repository。 |
| `listForCurrentPatientRejectsMissingPatientId` | `activeRole=PATIENT` 但 `patientId=null` 抛 `FORBIDDEN`，不查询 repository。 |
| `getForCurrentPatientReturnsOwnBill` | 本人账单返回 DTO。 |
| `getForCurrentPatientReturnsNotFoundForMissingBill` | 患者身份访问不存在账单抛 `NOT_FOUND`。 |
| `getForCurrentPatientRejectsOtherPatientBill` | 患者 A 访问患者 B 账单抛 `FORBIDDEN`。 |
| `payForCurrentPatientPaysOwnBillAndPublishesPaymentSucceeded` | 本人 `UNPAID` 账单创建 payment、更新状态、发布 outbox。 |
| `payForCurrentPatientRejectsOtherPatientBillWithoutPaymentOrOutbox` | 跨患者支付抛 `FORBIDDEN`；verify `paymentRecordRepository.save(...)` 和 `outboxEventPublisher.publish(...)` 从未调用；账单状态仍为 `UNPAID`。 |
| `payForCurrentPatientRejectsNonPatientBeforeRepositoryLookup` | 非患者身份抛 `FORBIDDEN`，不调用 `chargeBillRepository.findById(...)`。 |
| `payKeepsInternalServiceTokenBehavior` | 现有 `pay(Long, PayChargeBillRequest)` 仍可支付账单，覆盖 `InternalBillingController` 依赖的服务方法。 |

**辅助对象签名**：
| 方法签名 | 返回 |
|---------|------|
| `private CurrentUserInfo patientUser(Long patientId)` | `new CurrentUserInfo(1L, "PATIENT", Set.of("PATIENT"), patientId, null, null, null, "default", 0L, 0L)` |
| `private CurrentUserInfo staffUser(String role)` | `new CurrentUserInfo(2L, role, Set.of(role), null, 10L, null, null, "default", 0L, 0L)` |

## 验证要求
编码完成后至少执行：

```bash
cd /root/work/backend-services
mvn -pl billing-service -Dtest=BillingJwtAuthenticationFilterTest,BillingSecurityConfigTest,BillingControllerTest,BillingApplicationServiceTest test
```

建议再执行 billing-service 模块完整测试：

```bash
cd /root/work/backend-services
mvn -pl billing-service test
```
