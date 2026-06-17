# 详细设计（v6）

## 概述

本轮创建 `backend-services/catalog-service/` Maven 子模块，端口 `8102`，独立 schema 为 `his_catalog`。服务作为基础资料和正式排班事实源，交付科室、员工/医生档案、医生扩展档案、正式排班、药品目录、检查/检验/处置项目、处方模板、兼容医生入口、排班可用性校验入口、员工账号绑定/停用联动，以及 AI 排班草案占位入口。

`catalog-service` 使用 Spring MVC + Spring Data JPA + Flyway + Validation + Actuator + Knife4j/OpenAPI + MySQL，依赖 `common-lib-core` 与 `common-lib`，不得引入 WebFlux Gateway 依赖。所有业务表只在 `his_catalog` 内持久化；调用 `auth-service` 仅通过 service token REST 协作，不跨 schema join，不直接写 auth 表。`CurrentUserHolder` 由全路径清理过滤器兜底，避免跳过 JWT 解析路径后残留线程上下文。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/pom.xml | 修改 | 增加 `<module>catalog-service</module>` |
| backend-services/catalog-service/pom.xml | 新建 | 声明 catalog 依赖、测试依赖和 Spring Boot 插件，禁止 WebFlux/Gateway 依赖 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/CatalogServiceApplication.java | 新建 | Spring Boot 启动类，显式扫描 catalog 与 common-lib 的 JPA 实体和 Repository，并注册 `AuthClientProperties` |
| backend-services/catalog-service/src/main/resources/application.yml | 新建 | 端口、应用名、MySQL/Flyway/JPA、JWT、service token、auth-service base-url、actuator 配置 |
| backend-services/catalog-service/src/main/resources/db/migration/V1_0_0__catalog_schema.sql | 新建 | 创建业务表与公共表 |
| backend-services/catalog-service/src/main/resources/db/migration/V1_1_0__catalog_seed_demo.sql | 新建 | 写入 P0 演示科室、医生、排班、药品、项目和处方模板 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/config/Knife4jConfig.java | 新建 | catalog OpenAPI 信息与分组元数据 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/config/CatalogSecurityConfig.java | 新建 | MVC SecurityFilterChain，JWT 当前用户解析，放行文档和 health |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/security/CurrentUserHolderCleanupFilter.java | 新建 | 所有请求统一清理 `CurrentUserHolder` 与 `SecurityContextHolder`，防止线程复用污染 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/security/CatalogJwtAuthenticationFilter.java | 新建 | 解析用户 JWT，写入 `SecurityContext` 与 `CurrentUserHolder` |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/security/CatalogAuthenticationToken.java | 新建 | 承载 `CurrentUserInfo` 的认证 token |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/security/JsonAuthenticationEntryPoint.java | 新建 | 未认证 JSON 错误响应 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/security/ServiceTokenGuard.java | 新建 | 内部接口 service token audience/scope 校验 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/config/AuthClientProperties.java | 新建 | `services.auth.base-url` 配置绑定 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/infrastructure/auth/AuthServiceClient.java | 新建 | 调用 auth-service 内部账号绑定/停用接口 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/infrastructure/auth/AuthServiceClientConfig.java | 新建 | MVC `RestClient` 与超时配置 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/infrastructure/auth/dto/*.java | 新建 | 与 auth-service 请求字段兼容的 DTO |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/domain/*.java | 新建 | 目录与排班 JPA 实体、枚举 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/repository/*.java | 新建 | JPA Repository 与查询方法 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/*.java | 新建 | Department、Staff/Doctor、Schedule、Medicine、MedicalItem、PrescriptionTemplate、AI schedule 占位用例 |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/dto/*.java | 新建 | HTTP 请求/响应 DTO、兼容医生 DTO、内部排班校验 DTO |
| backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/controller/*.java | 新建 | `/api/catalog/**`、`/api/doctor/**` 与 `/api/internal/catalog/**` Controller |
| backend-services/catalog-service/src/test/java/com/neusoft/cloudclinic/catalog/**/*.java | 新建 | schema/seed、Repository、Service、Controller、auth client、OpenAPI、health、依赖隔离和 Maven 模块测试 |
| backend-services/catalog-service/src/test/java/com/neusoft/cloudclinic/catalog/security/CatalogJwtAuthenticationFilterTest.java | 新建 | 覆盖用户 JWT 正常解析、无效 token 拒绝，以及内部 catalog 路径和文档/health 路径跳过 `shouldNotFilter` |
| backend-services/catalog-service/src/test/java/com/neusoft/cloudclinic/catalog/security/CurrentUserHolderCleanupFilterTest.java | 新建 | 覆盖所有请求结束时清理 `CurrentUserHolder`，包括 JWT 跳过路径和异常路径 |
| backend-services/catalog-service/src/test/java/com/neusoft/cloudclinic/catalog/controller/InternalScheduleControllerTest.java | 新建 | 覆盖 `reserve-preview` 携带 service token 时不被用户 JWT 过滤器拦截，由 `ServiceTokenGuard` 校验 audience/scope |

## 类型定义

### catalog-service pom
**形态**：Maven module descriptor  
**包路径**：不适用  
**职责**：声明普通 MVC/JPA 业务服务依赖。

**依赖契约**：
- 必须依赖：`com.neusoft:common-lib-core`、`com.neusoft:common-lib`、`spring-boot-starter-web`、`spring-boot-starter-data-jpa`、`spring-boot-starter-security`、`spring-boot-starter-validation`、`spring-boot-starter-actuator`、`org.flywaydb:flyway-core`、`org.flywaydb:flyway-mysql`、`com.mysql:mysql-connector-j`、`com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter`、`spring-boot-starter-test`、`spring-security-test`。
- 不得依赖：`spring-cloud-starter-gateway-server-webflux`、`spring-boot-starter-webflux`、`spring-cloud-gateway-*`。
- 构建插件：`spring-boot-maven-plugin`。

### CatalogServiceApplication
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog`  
**职责**：启动 catalog-service。

**类型签名定义**：`public class CatalogServiceApplication`

**公开接口**：
- `public static void main(String[] args)`

**构造方式**：`SpringApplication.run(CatalogServiceApplication.class, args)`。  
**类型关系**：
- `@SpringBootApplication`
- `@EnableConfigurationProperties(AuthClientProperties.class)`
- `@EntityScan({"com.neusoft.cloudclinic.catalog.domain", "com.neusoft.cloudclinic.common.domain"})`
- `@EnableJpaRepositories({"com.neusoft.cloudclinic.catalog.repository", "com.neusoft.cloudclinic.common.repository"})`
- 通过 `common-lib` 自动配置启用 JPA auditing。

**扫描契约**：
- 必须扫描 `com.neusoft.cloudclinic.common.domain`，使 `OutboxEvent`、`OutboxDelivery`、`InboxEvent`、`IdempotencyRecord`、`OperationAudit` 等公共实体在 catalog 的 `EntityManagerFactory` 中注册。
- 必须扫描 `com.neusoft.cloudclinic.common.repository`，使 `OutboxEventRepository`、`OutboxDeliveryRepository`、`InboxEventRepository`、`IdempotencyRecordRepository`、`OperationAuditRepository` 在 catalog 服务内可注入。
- 不得只依赖 `@SpringBootApplication` 默认包扫描，因为 catalog 包路径不会覆盖 `common-lib` 的 sibling package。

### CatalogSecurityConfig
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.config`  
**职责**：配置 MVC 无状态安全链。

**类型签名定义**：`public class CatalogSecurityConfig`

**公开接口**：
- `public SecurityFilterChain catalogSecurityFilterChain(HttpSecurity http, CatalogJwtAuthenticationFilter jwtFilter, JsonAuthenticationEntryPoint entryPoint) throws Exception`
- `public CurrentUserHolderCleanupFilter currentUserHolderCleanupFilter()`
- `public CatalogJwtAuthenticationFilter catalogJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper)`
- `public JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint(ObjectMapper objectMapper)`

**行为契约**：
- 放行：`/swagger-ui.html`、`/swagger-ui/**`、`/v3/api-docs/**`、`/doc.html`、`/webjars/**`、`/knife4j/**`、`/actuator/health`、`/api/internal/catalog/**`。
- 其他 `/api/catalog/**` 与 `/api/doctor/**` 默认要求用户 JWT。
- 禁用 csrf、httpBasic、formLogin、logout，session 策略为 `STATELESS`。
- `/api/internal/catalog/**` 由 `ServiceTokenGuard` 在 Controller 内校验 service token audience/scope，不使用用户 JWT。
- 内部排班校验入口 `POST /api/internal/catalog/schedules/{id}/reserve-preview` 必须落入 `/api/internal/catalog/**` 放行规则，由 Controller 显式校验 service token；不得要求用户 JWT。
- `CatalogJwtAuthenticationFilter` 必须通过 `shouldNotFilter` 或等价逻辑与上述放行路径保持一致，尤其必须跳过 `/api/internal/catalog/**`，避免 `Authorization: Bearer {serviceToken}` 被当作用户 JWT 提前拒绝。
- `CurrentUserHolderCleanupFilter` 必须在所有请求上执行，且处于 `CatalogJwtAuthenticationFilter` 之前和/或之后的兜底位置，使用 `try/finally` 清理 `CurrentUserHolder` 与 `SecurityContextHolder`，覆盖 JWT 跳过路径、内部 service token 路径和异常中断路径。

### CatalogJwtAuthenticationFilter
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.security`  
**职责**：从用户 JWT 构造 `CurrentUserInfo`。

**类型签名定义**：`public class CatalogJwtAuthenticationFilter extends OncePerRequestFilter`

**公开接口**：
- `public CatalogJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper)`
- `protected boolean shouldNotFilter(HttpServletRequest request)`
- `protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException`

**行为契约**：
- `shouldNotFilter(...)` 对 `/api/internal/catalog/**`、`/swagger-ui.html`、`/swagger-ui/**`、`/v3/api-docs/**`、`/doc.html`、`/webjars/**`、`/knife4j/**`、`/actuator/health` 返回 `true`；这些路径不得解析 `Authorization` 中的 service token 或其他非用户 token。
- 从 `Authorization: Bearer ...` 读取 token；缺失时直接放行给 Spring Security 决策。
- 使用 `JwtTokenProvider.parseClaims` 校验签名和过期时间。
- 将 `accountId`、`activeRole`、`roles`、`patientId`、`staffId`、`departmentId`、`profileId`、`tenant`、`permissionsVersion`、`tokenVersion` 写入 `CurrentUserInfo`。
- 成功时创建 `CatalogAuthenticationToken`，写入 `SecurityContextHolder` 和 `CurrentUserHolder`。
- 请求结束仍可 `CurrentUserHolder.clear()`，但覆盖跳过路径和异常路径的兜底清理由 `CurrentUserHolderCleanupFilter` 保证。
- 对未跳过路径，token 无效时返回 `Result.failure(ErrorCode.AUTH_REQUIRED)`，HTTP 状态为 `401`。

### CurrentUserHolderCleanupFilter
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.security`  
**职责**：全请求链路兜底清理线程上下文。

**类型签名定义**：`public class CurrentUserHolderCleanupFilter extends OncePerRequestFilter`

**公开接口**：
- `public CurrentUserHolderCleanupFilter()`
- `protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException`

**行为契约**：
- 不做路径跳过，所有请求都必须进入该过滤器。
- 在 `filterChain.doFilter(...)` 前后都可调用 `CurrentUserHolder.clear()`，但至少必须在 `finally` 中清理一次。
- 同步清理 `SecurityContextHolder.clearContext()`，避免线程池复用导致用户态和认证态串线。
- 该过滤器不解析 token、不写入认证信息，只负责清场。

### CatalogAuthenticationToken
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.security`  
**职责**：让 Spring Security 持有当前用户。

**类型签名定义**：`public final class CatalogAuthenticationToken extends AbstractAuthenticationToken`

**字段**：
- `private final CurrentUserInfo principal`

**公开接口**：
- `public CatalogAuthenticationToken(CurrentUserInfo principal)`
- `public Object getCredentials()`
- `public CurrentUserInfo getPrincipal()`

**行为契约**：authorities 由 `principal.getRoles()` 映射为 `ROLE_{role}`，构造后 `setAuthenticated(true)`。

### ServiceTokenGuard
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.security`  
**职责**：为后续内部 catalog 接口提供 service token 校验。

**类型签名定义**：`public class ServiceTokenGuard`

**公开接口**：
- `public ServiceTokenGuard(ServiceTokenProvider serviceTokenProvider)`
- `public Claims requireScope(String authorization, String requiredScope)`

**行为契约**：
- 接收 `null`、空白或非 `Bearer ` 前缀的 `Authorization`，统一抛 `BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)`。
- 调用 `serviceTokenProvider.parseAndValidate(token, "catalog-service")` 校验 audience。
- 调用 `serviceTokenProvider.validateScope(claims, requiredScope)` 校验 scope。

### AuthClientProperties
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.config`  
**职责**：绑定 auth-service 地址。

**类型签名定义**：`public class AuthClientProperties`

**字段**：
- `private String baseUrl = "http://auth-service:8101"`

**公开接口**：getter/setter。  
**构造方式**：`@ConfigurationProperties(prefix = "services.auth")`，并由 `CatalogServiceApplication` 通过 `@EnableConfigurationProperties(AuthClientProperties.class)` 显式注册为 Spring Bean。

**注册契约**：`AuthServiceClientConfig` 仅依赖已注入的 `AuthClientProperties`，不得再假设扫描包路径会自动生效；默认 `services.auth.base-url=http://auth-service:8101` 必须可在无额外配置时绑定成功。

### AuthServiceClient
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.infrastructure.auth`  
**职责**：使用 service token 调用 auth-service 内部接口。

**类型签名定义**：`public class AuthServiceClient`

**公开接口**：
- `public AuthServiceClient(RestClient restClient, ServiceTokenProvider serviceTokenProvider)`
- `public void bindAccountRoles(Long accountId, BindAccountRolesCommand command, String traceId)`
- `public void disableAccount(Long accountId, DisableAccountCommand command, String traceId)`

**类型关系**：
- `AuthServiceClientConfig` 创建 `RestClient`，baseUrl 为 `services.auth.base-url`。
- 生成 token 时 `callerService="catalog-service"`，`targetService="auth-service"`，tenant 来自 command。

**行为契约**：
- `bindAccountRoles` 调用 `PUT /api/internal/auth/accounts/{accountId}/roles`，scope 为 `auth.account.bind`。
- `disableAccount` 调用 `POST /api/internal/auth/accounts/{accountId}/disable`，scope 为 `auth.account.disable`。
- 请求头包含 `Authorization: Bearer {serviceToken}`、`X-Trace-Id`、`X-Caller-Service: catalog-service`、`X-Service-Scope`。
- 2xx 且响应 `code=SUCCESS` 视为成功；4xx 映射为不可重试业务失败；5xx、连接异常和超时映射为 `BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE)`。

### BindAccountRolesCommand
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.infrastructure.auth.dto`  
**职责**：与 auth-service `BindAccountRolesRequest` 字段兼容。

**类型签名定义**：`public record BindAccountRolesCommand(Set<String> roles, String defaultRole, Long staffId, Long departmentId, Long profileId, String tenant)`

### DisableAccountCommand
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.infrastructure.auth.dto`  
**职责**：与 auth-service `DisableAccountRequest` 字段兼容。

**类型签名定义**：`public record DisableAccountCommand(String reason, String tenant)`

### Department
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：科室基础资料。

**类型签名定义**：`public class Department extends BaseEntity`

**字段**：
- `private String code`
- `private String name`
- `private DepartmentType departmentType`
- `private String location`
- `private Boolean triageEnabled`
- `private String triageKeywords`
- `private String description`
- `private Integer sortOrder`
- `private CatalogStatus status`

**公开接口**：全字段 getter/setter。

**JPA 映射**：
- `@Entity`
- `@Table(name = "department", uniqueConstraints = @UniqueConstraint(name = "uk_department_code", columnNames = "code"), indexes = {@Index(name = "idx_department_status_sort", columnList = "status, sort_order"), @Index(name = "idx_department_type", columnList = "department_type")})`
- `code` 长度 32 非空；`name` 长度 128 非空；`triage_keywords` 为 `TEXT`。

### DepartmentType
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`CLINICAL`、`MEDICAL_TECH`、`PHARMACY`、`TREATMENT`、`ADMIN`

### CatalogStatus
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`ENABLED`、`DISABLED`

### StaffProfile
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：员工业务档案和 auth 账号绑定状态。

**类型签名定义**：`public class StaffProfile extends BaseEntity`

**字段**：
- `private String staffNo`
- `private String name`
- `private StaffRole staffRole`
- `private Long departmentId`
- `private String departmentName`
- `private String title`
- `private String phone`
- `private StaffStatus status`
- `private Long authAccountId`
- `private AccountBindingStatus accountBindingStatus`
- `private String bindingFailureReason`
- `private String tenant`

**公开接口**：全字段 getter/setter。

**JPA 映射**：
- `@Entity`
- `@Table(name = "staff_profile", uniqueConstraints = {@UniqueConstraint(name = "uk_staff_profile_staff_no", columnNames = "staff_no"), @UniqueConstraint(name = "uk_staff_profile_auth_account", columnNames = "auth_account_id")}, indexes = {@Index(name = "idx_staff_profile_department", columnList = "department_id"), @Index(name = "idx_staff_profile_role_status", columnList = "staff_role, status"), @Index(name = "idx_staff_profile_auth_account", columnList = "auth_account_id")})`
- `auth_account_id` 可空但业务上同一非空账号只能绑定一个员工；数据库层通过唯一约束兜底并发绑定/重试，应用层再做预校验以返回更可读的业务错误。MySQL 允许多个 `NULL`，不影响绑定事实的一对一约束。

### StaffRole
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`DOCTOR`、`NURSE`、`CASHIER`、`PHARMACIST`、`MEDICAL_TECHNICIAN`、`TREATMENT_OPERATOR`、`ADMIN`

### StaffStatus
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`ACTIVE`、`INACTIVE`

### AccountBindingStatus
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`UNBOUND`、`BOUND`、`ACCOUNT_BIND_FAILED`、`AUTH_TIMEOUT_RETRYABLE`、`PERMISSION_SYNC_FAILED`

### DoctorProfile
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：医生扩展档案。

**类型签名定义**：`public class DoctorProfile extends BaseEntity`

**字段**：
- `private Long staffId`
- `private String specialty`
- `private String introduction`
- `private BigDecimal registrationFee`
- `private Integer consultationCapacity`
- `private Boolean canRegister`

**公开接口**：全字段 getter/setter。

**JPA 映射**：
- `@Entity`
- `@Table(name = "doctor_profile", uniqueConstraints = @UniqueConstraint(name = "uk_doctor_profile_staff_id", columnNames = "staff_id"), indexes = {@Index(name = "idx_doctor_profile_can_register", columnList = "can_register")})`
- `staff_id` 非空，引用 `staff_profile.id` 但不强制跨实体级联删除。

### DoctorSchedule
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：正式排班和号源快照。

**类型签名定义**：`public class DoctorSchedule extends BaseEntity`

**字段**：
- `private Long doctorProfileId`
- `private Long staffId`
- `private String doctorName`
- `private Long departmentId`
- `private String departmentName`
- `private LocalDate scheduleDate`
- `private ScheduleTimeSlot timeSlot`
- `private Integer totalQuota`
- `private Integer remainingQuota`
- `private BigDecimal registrationFee`
- `private ScheduleStatus status`
- `private String source`

**公开接口**：全字段 getter/setter。

**JPA 映射**：
- `@Entity`
- `@Table(name = "doctor_schedule", uniqueConstraints = @UniqueConstraint(name = "uk_doctor_schedule_doctor_dept_date_slot", columnNames = {"doctor_profile_id", "department_id", "schedule_date", "time_slot"}), indexes = {@Index(name = "idx_doctor_schedule_available", columnList = "department_id, schedule_date, status"), @Index(name = "idx_doctor_schedule_doctor_date", columnList = "doctor_profile_id, schedule_date")})`
- 使用继承自 `BaseEntity` 的 `version` 作为乐观锁版本字段。

### ScheduleTimeSlot
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`MORNING`、`AFTERNOON`、`EVENING`

### ScheduleStatus
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`OPEN`、`SUSPENDED`、`FULL`、`CANCELLED`

### MedicineCatalog
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：药品目录。

**类型签名定义**：`public class MedicineCatalog extends BaseEntity`

**字段**：
- `private String medicineCode`
- `private String genericName`
- `private String tradeName`
- `private String specification`
- `private String dosageForm`
- `private String unit`
- `private BigDecimal price`
- `private String stockUnit`
- `private CatalogStatus status`

**JPA 映射**：`@Table(name = "medicine_catalog", uniqueConstraints = @UniqueConstraint(name = "uk_medicine_catalog_code", columnNames = "medicine_code"), indexes = @Index(name = "idx_medicine_catalog_status", columnList = "status"))`。

### MedicalItem
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：检查、检验、处置统一项目目录。

**类型签名定义**：`public class MedicalItem extends BaseEntity`

**字段**：
- `private String itemCode`
- `private String name`
- `private MedicalItemType itemType`
- `private BigDecimal price`
- `private Long executionDepartmentId`
- `private String executionDepartmentName`
- `private String sampleRequirement`
- `private String bodyPart`
- `private String treatmentInstruction`
- `private CatalogStatus status`

**JPA 映射**：`@Table(name = "medical_item", uniqueConstraints = @UniqueConstraint(name = "uk_medical_item_code", columnNames = "item_code"), indexes = {@Index(name = "idx_medical_item_type_status", columnList = "item_type, status"), @Index(name = "idx_medical_item_execution_department", columnList = "execution_department_id")})`。

### MedicalItemType
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`EXAMINATION`、`LAB_TEST`、`TREATMENT`

### PrescriptionTemplate
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：处方模板头。

**类型签名定义**：`public class PrescriptionTemplate extends BaseEntity`

**字段**：
- `private String templateCode`
- `private String name`
- `private TemplateScope scope`
- `private Long departmentId`
- `private Long doctorProfileId`
- `private String description`
- `private CatalogStatus status`

**JPA 映射**：`@Table(name = "prescription_template", uniqueConstraints = @UniqueConstraint(name = "uk_prescription_template_code", columnNames = "template_code"), indexes = {@Index(name = "idx_prescription_template_scope", columnList = "scope, department_id, doctor_profile_id"), @Index(name = "idx_prescription_template_status", columnList = "status")})`。

### PrescriptionTemplateItem
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`  
**职责**：处方模板药品明细。

**类型签名定义**：`public class PrescriptionTemplateItem extends BaseEntity`

**字段**：
- `private Long templateId`
- `private Long medicineId`
- `private String medicineCode`
- `private String medicineName`
- `private String specification`
- `private String dosageForm`
- `private BigDecimal unitPrice`
- `private BigDecimal quantity`
- `private String unit`
- `private String dosage`
- `private String frequency`
- `private String usageMethod`
- `private Integer days`
- `private Integer sortOrder`

**JPA 映射**：`@Table(name = "prescription_template_item", indexes = {@Index(name = "idx_template_item_template", columnList = "template_id"), @Index(name = "idx_template_item_medicine", columnList = "medicine_id")})`。

### TemplateScope
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.catalog.domain`

**枚举值**：`PUBLIC`、`DEPARTMENT`、`DOCTOR`

## Repository 设计

### DepartmentRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface DepartmentRepository extends JpaRepository<Department, Long>`

**公开接口**：
- `Optional<Department> findByCode(String code)`
- `boolean existsByCode(String code)`
- `List<Department> findByStatusOrderBySortOrderAscNameAsc(CatalogStatus status)`
- `Page<Department> findByStatus(CatalogStatus status, Pageable pageable)`

### StaffProfileRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface StaffProfileRepository extends JpaRepository<StaffProfile, Long>, JpaSpecificationExecutor<StaffProfile>`

**公开接口**：
- `Optional<StaffProfile> findByStaffNo(String staffNo)`
- `Optional<StaffProfile> findByAuthAccountId(Long authAccountId)`
- `boolean existsByStaffNo(String staffNo)`
- `boolean existsByAuthAccountIdAndIdNot(Long authAccountId, Long id)`
- `List<StaffProfile> findByStaffRoleAndStatus(StaffRole staffRole, StaffStatus status)`

### DoctorProfileRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long>, JpaSpecificationExecutor<DoctorProfile>`

**公开接口**：
- `Optional<DoctorProfile> findByStaffId(Long staffId)`
- `boolean existsByStaffId(Long staffId)`

### DoctorScheduleRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long>, JpaSpecificationExecutor<DoctorSchedule>`

**公开接口**：
- `boolean existsByDoctorProfileIdAndDepartmentIdAndScheduleDateAndTimeSlot(Long doctorProfileId, Long departmentId, LocalDate scheduleDate, ScheduleTimeSlot timeSlot)`
- `List<DoctorSchedule> findByDepartmentIdAndScheduleDateBetweenAndStatus(Long departmentId, LocalDate startDate, LocalDate endDate, ScheduleStatus status)`
- `List<DoctorSchedule> findByDoctorProfileIdAndScheduleDateBetween(Long doctorProfileId, LocalDate startDate, LocalDate endDate)`
- `@Lock(LockModeType.OPTIMISTIC) Optional<DoctorSchedule> findWithLockById(Long id)`

### MedicineCatalogRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface MedicineCatalogRepository extends JpaRepository<MedicineCatalog, Long>, JpaSpecificationExecutor<MedicineCatalog>`

**公开接口**：
- `Optional<MedicineCatalog> findByMedicineCode(String medicineCode)`
- `boolean existsByMedicineCode(String medicineCode)`

### MedicalItemRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface MedicalItemRepository extends JpaRepository<MedicalItem, Long>, JpaSpecificationExecutor<MedicalItem>`

**公开接口**：
- `Optional<MedicalItem> findByItemCode(String itemCode)`
- `boolean existsByItemCode(String itemCode)`
- `List<MedicalItem> findByItemTypeAndStatus(MedicalItemType itemType, CatalogStatus status)`

### PrescriptionTemplateRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface PrescriptionTemplateRepository extends JpaRepository<PrescriptionTemplate, Long>, JpaSpecificationExecutor<PrescriptionTemplate>`

**公开接口**：
- `Optional<PrescriptionTemplate> findByTemplateCode(String templateCode)`
- `boolean existsByTemplateCode(String templateCode)`

### PrescriptionTemplateItemRepository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.catalog.repository`

**类型签名定义**：`public interface PrescriptionTemplateItemRepository extends JpaRepository<PrescriptionTemplateItem, Long>`

**公开接口**：
- `List<PrescriptionTemplateItem> findByTemplateIdOrderBySortOrderAsc(Long templateId)`

## DTO 与接口设计

### DepartmentRequest
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**字段**：`code`、`name`、`departmentType`、`location`、`triageEnabled`、`triageKeywords`、`description`、`sortOrder`、`status`。  
**校验**：创建时 `code/name/departmentType` 必填；`sortOrder` 缺省为 `0`；`status` 缺省为 `ENABLED`。

### DepartmentResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record DepartmentResponse(Long id, String code, String name, DepartmentType departmentType, String location, Boolean triageEnabled, String triageKeywords, String description, Integer sortOrder, CatalogStatus status, Long version)`

### DoctorSummaryResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record DoctorSummaryResponse(Long doctorProfileId, Long staffId, String staffNo, String doctorName, Long departmentId, String departmentName, String title, String specialty, BigDecimal registrationFee, Integer consultationCapacity, Boolean canRegister, StaffStatus status, List<ScheduleSnapshotResponse> availableSchedules)`

### DoctorDetailResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record DoctorDetailResponse(Long doctorProfileId, Long staffId, String staffNo, String doctorName, Long departmentId, String departmentName, String title, String phone, String specialty, String introduction, BigDecimal registrationFee, Integer consultationCapacity, Boolean canRegister, StaffStatus status, List<ScheduleSnapshotResponse> schedules)`

**安全约束**：不得返回 `authAccountId`、`bindingFailureReason`。

### DoctorCompatListResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record DoctorCompatListResponse(Long doctorId, String doctorName, Long departmentId, String departmentName, String title, String specialty, BigDecimal registrationFee, Boolean canRegister, List<ScheduleSnapshotResponse> availableSchedules)`

### ScheduleSnapshotResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record ScheduleSnapshotResponse(Long scheduleId, Long doctorProfileId, Long staffId, String doctorName, Long departmentId, String departmentName, LocalDate scheduleDate, ScheduleTimeSlot timeSlot, Integer totalQuota, Integer remainingQuota, BigDecimal registrationFee, ScheduleStatus status, Long version)`

### ScheduleRequest
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**字段**：`doctorProfileId`、`departmentId`、`scheduleDate`、`timeSlot`、`totalQuota`、`remainingQuota`、`registrationFee`、`status`。  
**校验**：创建时 `doctorProfileId/departmentId/scheduleDate/timeSlot/totalQuota` 必填；`totalQuota >= 0`；`remainingQuota` 为空时等于 `totalQuota`；`remainingQuota <= totalQuota`。

### ReservePreviewRequest
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**字段**：
- `@NotNull private Long patientId`
- `private Long registrationId`
- `private String tenant`

### ReservePreviewResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record ReservePreviewResponse(Boolean available, String unavailableReason, ScheduleSnapshotResponse schedule, DepartmentResponse department, DoctorSummaryResponse doctor)`

**行为约束**：本轮不扣减 `remainingQuota`，只返回排班快照和可挂号判断。

### StaffRequest
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**字段**：`staffNo`、`name`、`staffRole`、`departmentId`、`title`、`phone`、`status`、`authAccountId`、`roles`、`defaultRole`、`tenant`。  
**校验**：创建时 `staffNo/name/staffRole/departmentId` 必填；绑定账号时 `authAccountId/roles/defaultRole` 必填。

### DoctorRequest
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**字段**：继承 staff 请求语义并增加 `specialty`、`introduction`、`registrationFee`、`consultationCapacity`、`canRegister`。  
**校验**：`staffRole` 固定为 `DOCTOR`；`registrationFee >= 0`；`consultationCapacity >= 0`。

### StaffResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record StaffResponse(Long id, String staffNo, String name, StaffRole staffRole, Long departmentId, String departmentName, String title, String phone, StaffStatus status, Long authAccountId, AccountBindingStatus accountBindingStatus, String bindingFailureReason, String tenant, Long version)`

### MedicineResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record MedicineResponse(Long id, String medicineCode, String genericName, String tradeName, String specification, String dosageForm, String unit, BigDecimal price, String stockUnit, CatalogStatus status, Long version)`

### MedicalItemResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record MedicalItemResponse(Long id, String itemCode, String name, MedicalItemType itemType, BigDecimal price, Long executionDepartmentId, String executionDepartmentName, String sampleRequirement, String bodyPart, String treatmentInstruction, CatalogStatus status, Long version)`

### PrescriptionTemplateSummaryResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record PrescriptionTemplateSummaryResponse(Long id, String templateCode, String name, TemplateScope scope, Long departmentId, Long doctorProfileId, CatalogStatus status, Long version)`

### PrescriptionTemplateDetailResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record PrescriptionTemplateDetailResponse(Long id, String templateCode, String name, TemplateScope scope, Long departmentId, Long doctorProfileId, String description, CatalogStatus status, Long version, List<PrescriptionTemplateItemResponse> items)`

### PrescriptionTemplateItemResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**类型签名定义**：`public record PrescriptionTemplateItemResponse(Long id, Long medicineId, String medicineCode, String medicineName, String specification, String dosageForm, BigDecimal unitPrice, BigDecimal quantity, String unit, String dosage, String frequency, String usageMethod, Integer days, Integer sortOrder)`

### ScheduleSuggestionCreateRequest
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.dto`

**字段**：`departmentId`、`startDate`、`endDate`、`doctorProfileIds`、`constraints`、`stream`。  
**本轮行为**：Controller 接收该 DTO 后返回 `BusinessException(ErrorCode.CAPABILITY_NOT_READY)`；为最终 `/api/catalog/schedule-suggestions` 路径保留文档和测试。

## Application Service 设计

### DepartmentApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.application`

**公开接口**：
- `public List<DepartmentResponse> listDepartments(CatalogStatus status)`
- `@Transactional public DepartmentResponse createDepartment(DepartmentRequest request, CurrentUserInfo operator)`
- `@Transactional public DepartmentResponse updateDepartment(Long id, DepartmentRequest request, CurrentUserInfo operator)`

**行为契约**：
- 创建时 `code` 唯一，不唯一抛 `STATE_CONFLICT`。
- 更新时不存在抛 `NOT_FOUND`。
- 停用科室不删除历史资料，只将 `status=DISABLED`。

### StaffApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.application`

**公开接口**：
- `public PageResult<StaffResponse> listStaff(StaffRole role, StaffStatus status, Long departmentId, PageRequest pageRequest)`
- `public StaffResponse getStaff(Long id)`
- `@Transactional public StaffResponse createStaff(StaffRequest request, CurrentUserInfo operator, String traceId)`
- `@Transactional public StaffResponse updateStaff(Long id, StaffRequest request, CurrentUserInfo operator, String traceId)`
- `@Transactional public StaffResponse disableStaff(Long id, String reason, CurrentUserInfo operator, String traceId)`
- `@Transactional public DoctorDetailResponse createDoctor(DoctorRequest request, CurrentUserInfo operator, String traceId)`
- `@Transactional public DoctorDetailResponse updateDoctor(Long doctorProfileId, DoctorRequest request, CurrentUserInfo operator, String traceId)`

**行为契约**：
- 创建或更新员工时校验 `departmentId` 存在且启用。
- `authAccountId` 非空时校验未绑定其他员工。
- 绑定账号成功后保存 `accountBindingStatus=BOUND`。
- auth-service 返回 4xx 业务失败时保存 `ACCOUNT_BIND_FAILED` 与失败摘要；超时或 5xx 保存 `AUTH_TIMEOUT_RETRYABLE`，接口返回当前员工资料与失败状态，不回滚员工本地事实。
- 员工停用先在本地设置 `status=INACTIVE`；若有 `authAccountId`，调用 `disableAccount`。停用调用失败时保留员工停用事实并记录 `PERMISSION_SYNC_FAILED` 或 `AUTH_TIMEOUT_RETRYABLE`。
- 医生创建必须同时创建 `StaffProfile(staffRole=DOCTOR)` 与 `DoctorProfile`。
- 停用医生后后续新增排班被拒绝；已有未来 `OPEN` 排班本轮不自动扣减或取消，只在查询中可继续按状态展示。

### DoctorQueryService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.application`

**公开接口**：
- `public List<DoctorSummaryResponse> listDoctors(Long departmentId, Boolean canRegister, LocalDate startDate, LocalDate endDate)`
- `public DoctorDetailResponse getDoctor(Long doctorProfileId)`
- `public DoctorDetailResponse getDoctorByStaffId(Long staffId)`
- `public List<DoctorCompatListResponse> listDoctorCompat(Long departmentId, LocalDate date)`
- `public DoctorDetailResponse getDoctorCompat(Long doctorId)`

**行为契约**：
- `canRegister=true` 时只返回 `DoctorProfile.canRegister=true` 且 `StaffProfile.status=ACTIVE` 的医生。
- 兼容 `doctorId` 等价于 `doctorProfileId`；如果未找到可尝试按 `staffId` 查询，仍未找到抛 `NOT_FOUND`。

### ScheduleApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.application`

**公开接口**：
- `public List<ScheduleSnapshotResponse> findAvailableSchedules(Long departmentId, Long doctorProfileId, LocalDate startDate, LocalDate endDate)`
- `@Transactional public ScheduleSnapshotResponse createSchedule(ScheduleRequest request, CurrentUserInfo operator)`
- `@Transactional public ScheduleSnapshotResponse updateSchedule(Long id, ScheduleRequest request, CurrentUserInfo operator)`
- `public ReservePreviewResponse reservePreview(Long scheduleId, ReservePreviewRequest request)`

**行为契约**：
- 查询可挂号排班只返回 `status=OPEN` 且 `remainingQuota > 0`，日期范围必填；未传 `endDate` 时等于 `startDate`；最大范围为 31 天。
- 创建排班校验医生存在、员工状态为 `ACTIVE`、医生 `canRegister=true`、科室存在且启用。
- 创建和更新都校验 `doctorProfileId + departmentId + scheduleDate + timeSlot` 唯一。
- `remainingQuota` 不能小于 `0` 或大于 `totalQuota`。
- `reservePreview` 不修改排班；当排班不存在、非 `OPEN`、剩余号源为 `0`、医生不可挂号或科室停用时 `available=false` 并返回原因。

### CatalogQueryService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.application`

**公开接口**：
- `public PageResult<MedicineResponse> listMedicines(String keyword, CatalogStatus status, PageRequest pageRequest)`
- `public PageResult<MedicalItemResponse> listMedicalItems(MedicalItemType itemType, String keyword, CatalogStatus status, PageRequest pageRequest)`
- `public PageResult<PrescriptionTemplateSummaryResponse> listPrescriptionTemplates(TemplateScope scope, Long departmentId, Long doctorProfileId, CatalogStatus status, PageRequest pageRequest)`
- `public PrescriptionTemplateDetailResponse getPrescriptionTemplate(Long id)`

**行为契约**：
- 默认只查启用资料；管理端可显式传 `status`。
- 处方模板详情返回模板和按 `sortOrder` 排序的药品明细快照。

### ScheduleSuggestionApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.application`

**公开接口**：
- `public Object createScheduleSuggestion(ScheduleSuggestionCreateRequest request, CurrentUserInfo operator)`

**行为契约**：本轮固定抛 `BusinessException(ErrorCode.CAPABILITY_NOT_READY)`，保留最终路径与 Knife4j 文档。

## Controller 设计

### DepartmentController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/catalog/departments`

**公开接口**：
- `@GetMapping public Result<List<DepartmentResponse>> list(@RequestParam(required = false) CatalogStatus status)`
- `@PostMapping public Result<DepartmentResponse> create(@RequestBody @Valid DepartmentRequest request, @CurrentUser CurrentUserInfo currentUser)`
- `@PutMapping("/{id}") public Result<DepartmentResponse> update(@PathVariable Long id, @RequestBody @Valid DepartmentRequest request, @CurrentUser CurrentUserInfo currentUser)`

### DoctorController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/catalog/doctors`

**公开接口**：
- `@GetMapping public Result<List<DoctorSummaryResponse>> list(@RequestParam(required = false) Long departmentId, @RequestParam(required = false) Boolean canRegister, @RequestParam(required = false) LocalDate startDate, @RequestParam(required = false) LocalDate endDate)`
- `@GetMapping("/{id}") public Result<DoctorDetailResponse> detail(@PathVariable Long id)`

### DoctorCompatController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/doctor`

**公开接口**：
- `@GetMapping("/list") public Result<List<DoctorCompatListResponse>> listCompat(@RequestParam(required = false) Long departmentId, @RequestParam(required = false) LocalDate date)`
- `@GetMapping("/detail") public Result<DoctorDetailResponse> detailCompat(@RequestParam(name = "doctorId") Long doctorId)`

**行为契约**：只做字段别名适配，不复制业务流程。

### ScheduleController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/catalog/schedules`

**公开接口**：
- `@GetMapping("/available") public Result<List<ScheduleSnapshotResponse>> available(@RequestParam(required = false) Long departmentId, @RequestParam(required = false) Long doctorProfileId, @RequestParam LocalDate startDate, @RequestParam(required = false) LocalDate endDate)`
- `@PostMapping public Result<ScheduleSnapshotResponse> create(@RequestBody @Valid ScheduleRequest request, @CurrentUser CurrentUserInfo currentUser)`
- `@PutMapping("/{id}") public Result<ScheduleSnapshotResponse> update(@PathVariable Long id, @RequestBody @Valid ScheduleRequest request, @CurrentUser CurrentUserInfo currentUser)`

**行为契约**：对外用户 API 不暴露 reserve-preview 写入式入口；排班快照和可用性校验由内部 service-token Controller 提供，避免后续 `registration-service` 通过 service token 调用时被用户 JWT 规则拦截。

### InternalScheduleController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/internal/catalog/schedules`

**公开接口**：
- `@PostMapping("/{id}/reserve-preview") public Result<ReservePreviewResponse> reservePreview(@PathVariable Long id, @RequestBody @Valid ReservePreviewRequest request, @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization)`

**构造方式**：构造注入 `ScheduleApplicationService` 与 `ServiceTokenGuard`。

**行为契约**：
- 调用业务服务前执行 `serviceTokenGuard.requireScope(authorization, "catalog.schedule.reserve-preview")`。
- `Authorization` 缺失、空白、非 Bearer、过期或 scope 不足都必须进入 `ServiceTokenGuard` 统一处理，不得由 Spring MVC 在 Controller 入参绑定阶段提前抛 `MissingRequestHeaderException`。
- service token audience 必须为 `catalog-service`。
- 该入口仅做排班快照和可用性校验，不扣减 `doctor_schedule.remaining_quota`，供后续 `registration-service` 创建挂号前调用。
- `ReservePreviewRequest.tenant` 为空时可从 service token claims 的 `tenant` 补齐；两者都为空时按默认租户处理。

### StaffController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/catalog/staff`

**公开接口**：
- `@GetMapping public Result<PageResult<StaffResponse>> list(@RequestParam(required = false) StaffRole role, @RequestParam(required = false) StaffStatus status, @RequestParam(required = false) Long departmentId, PageRequest pageRequest)`
- `@GetMapping("/{id}") public Result<StaffResponse> detail(@PathVariable Long id)`
- `@PostMapping public Result<StaffResponse> create(@RequestBody @Valid StaffRequest request, @CurrentUser CurrentUserInfo currentUser, @RequestHeader(value = "X-Trace-Id", required = false) String traceId)`
- `@PutMapping("/{id}") public Result<StaffResponse> update(@PathVariable Long id, @RequestBody @Valid StaffRequest request, @CurrentUser CurrentUserInfo currentUser, @RequestHeader(value = "X-Trace-Id", required = false) String traceId)`
- `@PostMapping("/{id}/disable") public Result<StaffResponse> disable(@PathVariable Long id, @RequestBody DisableStaffRequest request, @CurrentUser CurrentUserInfo currentUser, @RequestHeader(value = "X-Trace-Id", required = false) String traceId)`

### DoctorManagementController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/catalog/staff/doctors`

**公开接口**：
- `@PostMapping public Result<DoctorDetailResponse> createDoctor(@RequestBody @Valid DoctorRequest request, @CurrentUser CurrentUserInfo currentUser, @RequestHeader(value = "X-Trace-Id", required = false) String traceId)`
- `@PutMapping("/{doctorProfileId}") public Result<DoctorDetailResponse> updateDoctor(@PathVariable Long doctorProfileId, @RequestBody @Valid DoctorRequest request, @CurrentUser CurrentUserInfo currentUser, @RequestHeader(value = "X-Trace-Id", required = false) String traceId)`

### CatalogItemController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`

**公开接口**：
- `@GetMapping("/api/catalog/medicines") public Result<PageResult<MedicineResponse>> listMedicines(...)`
- `@GetMapping("/api/catalog/medical-items") public Result<PageResult<MedicalItemResponse>> listMedicalItems(...)`
- `@GetMapping("/api/catalog/prescription-templates") public Result<PageResult<PrescriptionTemplateSummaryResponse>> listTemplates(...)`
- `@GetMapping("/api/catalog/prescription-templates/{id}") public Result<PrescriptionTemplateDetailResponse> templateDetail(@PathVariable Long id)`

### ScheduleSuggestionController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.catalog.controller`  
**基础路径**：`/api/catalog/schedule-suggestions`

**公开接口**：
- `@PostMapping public Result<Object> create(@RequestBody @Valid ScheduleSuggestionCreateRequest request, @CurrentUser CurrentUserInfo currentUser)`

**行为契约**：本轮返回统一 `CAPABILITY_NOT_READY` 错误。

## Flyway 设计

### V1_0_0__catalog_schema.sql
**形态**：SQL migration  
**职责**：创建 `his_catalog` schema 与表。

**表清单**：
- `department`
- `staff_profile`
- `doctor_profile`
- `doctor_schedule`
- `medicine_catalog`
- `medical_item`
- `prescription_template`
- `prescription_template_item`
- `outbox_event`
- `outbox_delivery`
- `inbox_event`
- `idempotency_record`
- `operation_audit`

**业务约束契约**：
- `staff_profile.staff_no` 建立 `uk_staff_profile_staff_no` 唯一约束。
- `staff_profile.auth_account_id` 建立 `uk_staff_profile_auth_account` 唯一约束；该列允许 `NULL`，但非空账号 id 在数据库层只能出现一次。
- `doctor_schedule` 建立 `uk_doctor_schedule_doctor_dept_date_slot(doctor_profile_id, department_id, schedule_date, time_slot)` 唯一约束。

**公共表契约**：公共表字段和索引必须与 `common-lib` 中 `OutboxEvent`、`OutboxDelivery`、`InboxEvent`、`IdempotencyRecord`、`OperationAudit` 的 JPA 映射兼容，字段名、枚举列长度、唯一约束名和索引名与 auth-service migration 保持一致。

### V1_1_0__catalog_seed_demo.sql
**形态**：SQL migration  
**职责**：写入演示数据。

**种子数据契约**：
- 科室至少 3 个：内科、外科、检验科或检查科。
- 至少 2 名 `ACTIVE` 且 `can_register=true` 医生，写入 `auth_account_id` 演示值或保留可绑定字段。
- 未来 7 天为上述医生写入若干 `OPEN` 排班，`remaining_quota > 0`。
- 至少 3 个药品。
- 至少 1 个 `EXAMINATION`、1 个 `LAB_TEST`、1 个 `TREATMENT` 项目。
- 至少 1 个 `PUBLIC` 处方模板，至少包含 1 条模板药品明细。
- migration 应使用固定业务编码和 `INSERT ... SELECT ... WHERE NOT EXISTS` 或唯一编码幂等插入方式，避免重复 seed 破坏本地调试。

## 错误处理

- 业务错误统一抛 `BusinessException`。
- 资源不存在：`ErrorCode.NOT_FOUND`。
- 唯一约束、状态不允许、排班重复、号源不可用：`ErrorCode.STATE_CONFLICT`。
- 参数校验：`ErrorCode.VALIDATION_FAILED`，由 common-lib-core MVC 异常处理返回。
- auth-service 调用不可用或超时：`ErrorCode.DOWNSTREAM_UNAVAILABLE`，同时更新员工绑定状态为可重试失败。
- AI 排班占位入口：`ErrorCode.CAPABILITY_NOT_READY`。
- service token 缺失、audience 错误或 scope 不足：`SERVICE_AUTH_REQUIRED`、`SERVICE_SCOPE_DENIED`、`SERVICE_TOKEN_EXPIRED`。

## 行为契约

- `catalog-service` 不扣减真实挂号号源；本轮内部 `POST /api/internal/catalog/schedules/{id}/reserve-preview` 只做后续 `registration-service` 创建挂号前的快照和可用性校验。
- 正式排班唯一键为 `doctor_profile_id + department_id + schedule_date + time_slot`；并使用 `BaseEntity.version` 保留乐观锁能力。
- 目录启停不删除历史数据；后续业务订单只能保存快照，不直接依赖当前目录值。
- 员工/医生绑定 auth 账号时，本地员工事实先持久化，再调用 auth-service；失败不得删除员工，而是记录绑定失败状态。`auth_account_id` 的并发绑定冲突必须由 `uk_staff_profile_auth_account` 数据库唯一约束兜底，应用层预校验只作为友好错误优化。
- 员工停用时本地状态为事实源；auth-service 禁用失败时记录可重试状态，便于后续补偿。
- 所有请求结束后必须清理 `CurrentUserHolder`；即使请求命中文档、health 或 `/api/internal/catalog/**` 的 JWT 跳过逻辑，也不得继承上一请求用户上下文。
- 兼容 `/api/doctor/**` 仅做 DTO 字段别名，业务查询仍复用 `DoctorQueryService`。
- 所有创建/更新类接口在本轮可先不实现完整幂等重放，但必须保留 `idempotency_record` 表；Controller 可接受 `Idempotency-Key` 头但不强制所有管理接口必填。

## 依赖关系

- 依赖 `common-lib-core`：`Result`、`PageRequest`、`PageResult`、`ErrorCode`、`BusinessException`、`JwtTokenProvider`、`ServiceTokenProvider`、`SecurityConstants`、`CurrentUser`、`CurrentUserInfo`、Jackson/OpenAPI/MVC 参数解析自动配置。
- 依赖 `common-lib`：`BaseEntity`、公共 Outbox/Inbox/Idempotency/Audit 实体与 Repository、JPA 自动配置。
- 调用 `auth-service`：`PUT /api/internal/auth/accounts/{accountId}/roles` 与 `POST /api/internal/auth/accounts/{accountId}/disable`。
- 暴露给后续服务：科室、医生、可挂号排班、药品、医技/处置项目、处方模板详情、内部排班 reserve-preview 快照。
- 后续 `registration-service` 调用 catalog 内部排班校验时，使用 `ServiceTokenProvider` 签发 `targetService="catalog-service"` 的 service token，scope 为 `catalog.schedule.reserve-preview`，调用 `POST /api/internal/catalog/schedules/{id}/reserve-preview`。

## 测试设计

| 测试类 | 类型 | 覆盖点 |
|-------|------|-------|
| CatalogModuleDependencyIsolationTest | 单元 | `catalog-service/pom.xml` 不包含 WebFlux/Gateway 依赖，包含 MVC/JPA/Flyway/Knife4j/MySQL |
| CatalogFlywaySchemaTest | 集成 | Flyway migration 可在测试数据库执行，公共表字段兼容 common-lib JPA，`staff_profile.auth_account_id` 存在数据库级唯一约束 |
| CatalogJpaScanIntegrationTest | 集成 | `CatalogServiceApplication` 扫描 catalog/common 实体与 Repository，公共 outbox/inbox/idempotency/audit Repository 可注入 |
| CatalogSeedDemoTest | 集成 | seed 后至少 3 科室、2 可挂号医生、未来 7 天排班、3 药品、3 类项目、1 公共模板 |
| DepartmentRepositoryTest | JPA | code 唯一、启停排序查询 |
| DoctorScheduleRepositoryTest | JPA | 排班唯一约束、可挂号查询、乐观锁读取 |
| DepartmentApplicationServiceTest | 单元 | 创建、更新、停用和重复 code 错误 |
| StaffApplicationServiceTest | 单元 | 员工/医生创建、账号绑定成功、绑定失败状态、停用调用 auth-service，并发/重复 `authAccountId` 绑定映射为 `STATE_CONFLICT` |
| ScheduleApplicationServiceTest | 单元 | 创建排班、重复排班冲突、剩余号源校验、reserve-preview 不扣减 |
| CatalogItemQueryServiceTest | 单元 | 药品、项目、处方模板过滤和详情明细 |
| CatalogControllerTest | MVC | `/api/catalog/**` 主要接口统一 Result、参数校验、JWT 访问 |
| CatalogJwtAuthenticationFilterTest | 单元 | `shouldNotFilter` 跳过 `/api/internal/catalog/**`、文档和 health；普通 `/api/catalog/**` 路径仍解析用户 JWT；无效用户 JWT 返回 `AUTH_REQUIRED` |
| CurrentUserHolderCleanupFilterTest | 单元 | 任意请求后都清理线程上下文，覆盖跳过 JWT、内部 service token 与异常中断路径 |
| InternalScheduleControllerTest | MVC | `/api/internal/catalog/schedules/{id}/reserve-preview` 携带 service token 时不被 `CatalogJwtAuthenticationFilter` 拦截；缺失 `Authorization` header 时不被 Spring MVC 提前拦截，必须调用 `ServiceTokenGuard.requireScope(null, "catalog.schedule.reserve-preview")` 并返回 `SERVICE_AUTH_REQUIRED`；有效 audience/scope 可访问；scope 不足由 `ServiceTokenGuard` 返回 `SERVICE_SCOPE_DENIED` 或对应 service token 错误；用户 JWT 缺失不影响内部调用 |
| DoctorCompatControllerTest | MVC | `/api/doctor/list`、`/api/doctor/detail` 字段兼容 |
| AuthServiceClientTest | 单元 | service token 的 audience/scope/headers 和 auth 请求字段兼容 |
| CatalogOpenApiTest | MVC | `/v3/api-docs` 与 `/doc.html` 可访问，接口分组包含 catalog 与 doctor 兼容路径 |
| CatalogHealthTest | MVC | `/actuator/health` 可匿名访问 |
| CatalogAuthClientPropertiesTest | 单元 | `services.auth.base-url` 默认值可绑定，`CatalogServiceApplication` 注册后 `AuthServiceClientConfig` 可注入 |
| CatalogMavenBuildTest | 构建 | `mvn -q -pl catalog-service -am test` 可通过 |

## 修订说明（v6 r1)
| 审查意见 | 修改措施 |
|---------|---------|
| 设计没有明确让 `catalog-service` 扫描 `common-lib` 的公共实体和 Repository，导致公共表虽然创建但 JPA 实体和仓库不可用。 | 在 `CatalogServiceApplication` 规格中补充 `@EntityScan({"com.neusoft.cloudclinic.catalog.domain", "com.neusoft.cloudclinic.common.domain"})` 与 `@EnableJpaRepositories({"com.neusoft.cloudclinic.catalog.repository", "com.neusoft.cloudclinic.common.repository"})`，并明确公共实体、公共 Repository 的扫描契约；测试设计新增 `CatalogJpaScanIntegrationTest`。 |
| `reserve-preview` 被设计在 `/api/catalog/**` 用户 JWT 路径下，与后续 `registration-service` 使用 service token 调用的内部协作不一致。 | 将排班可用性校验改为内部入口 `POST /api/internal/catalog/schedules/{id}/reserve-preview`，由 `ServiceTokenGuard` 校验 audience=`catalog-service` 和 scope=`catalog.schedule.reserve-preview`；`ScheduleController` 不再暴露该写入式用户入口，并补充安全规则、依赖契约和 MVC 测试覆盖。 |

## 修订说明（v6 r2)
| 审查意见 | 修改措施 |
|---------|---------|
| `CatalogJwtAuthenticationFilter` 与内部 service-token 接口设计冲突，会导致 `/api/internal/catalog/schedules/{id}/reserve-preview` 携带 service token 时在进入 Controller 前被用户 JWT 解析逻辑返回 `AUTH_REQUIRED`。 | 在 `CatalogSecurityConfig` 中明确用户 JWT 过滤器必须与内部放行路径保持一致；在 `CatalogJwtAuthenticationFilter` 公开接口和行为契约中新增 `shouldNotFilter(HttpServletRequest)`，要求跳过 `/api/internal/catalog/**`、文档和 health 路径，不解析这些路径的 `Authorization`。 |
| 原测试契约没有覆盖 filter 级别跳过，可能只验证 `permitAll` 而漏掉 service token 被 filter 预先拒绝的问题。 | 在文件规划和测试设计中新增 `CatalogJwtAuthenticationFilterTest`，并强化 `InternalScheduleControllerTest`：携带 service token 调用 `reserve-preview` 必须到达 Controller，由 `ServiceTokenGuard` 返回成功或 service token scope 错误。 |

## 修订说明（v6 r3)
| 审查意见 | 修改措施 |
|---------|---------|
| `InternalScheduleController.reservePreview` 的 `Authorization` header 设计为必填，Spring MVC 会在缺失 header 时先抛 `MissingRequestHeaderException`，导致无法稳定返回 `SERVICE_AUTH_REQUIRED`。 | 将方法签名改为 `@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization`，并在 `ServiceTokenGuard` 行为契约中明确接收 `null`、空白和非 Bearer 值统一抛 `SERVICE_AUTH_REQUIRED`，确保缺失 header 也进入同一错误路径。 |
| 测试没有显式覆盖缺失 `Authorization` header 的内部预校验路径。 | 强化 `InternalScheduleControllerTest` 设计，明确缺失 header 时不得被 MVC 提前拦截，必须调用 `ServiceTokenGuard.requireScope(null, "catalog.schedule.reserve-preview")` 并返回 `SERVICE_AUTH_REQUIRED`。 |

## 修订说明（v6 r4)
| 审查意见 | 修改措施 |
|---------|---------|
| `AuthClientProperties` 仅定义为 `@ConfigurationProperties(prefix = "services.auth")`，但设计没有明确其注册方式，`AuthServiceClientConfig` 依赖该属性时 Spring 容器可能不会创建 bean。 | 在 `CatalogServiceApplication` 类型关系中显式加入 `@EnableConfigurationProperties(AuthClientProperties.class)`，并在 `AuthClientProperties` 规格里写明由启动类注册；同时补充默认 `services.auth.base-url=http://auth-service:8101` 必须可直接绑定的契约。 |
| 测试设计未覆盖默认属性绑定和 `AuthServiceClientConfig` 注入路径。 | 新增 `CatalogAuthClientPropertiesTest` 测试契约，验证默认 `services.auth.base-url` 可绑定且 `AuthServiceClientConfig` 可注入。 |

## 修订说明（v6 r5）
| 审查意见 | 修改措施 |
|---------|---------|
| `staff_profile.auth_account_id` 只靠应用层前置校验，数据库层没有明确唯一防重约束，无法在并发绑定或重试时稳定阻止重复账号绑定。 | 将 `StaffProfile` 的 JPA 映射与 Flyway schema 一并补成 `uk_staff_profile_auth_account(auth_account_id)` 唯一约束，保留应用层预校验作为友好错误返回，但最终一致性由数据库唯一约束兜底。 |
| `CatalogJwtAuthenticationFilter` 对内部、文档和 health 路径直接 `shouldNotFilter`，设计里没有一个始终执行的清理点，线程复用时可能残留旧的 `CurrentUserHolder`。 | 新增 `CurrentUserHolderCleanupFilter`，要求其对所有请求都执行并在 `finally` 中清理 `CurrentUserHolder` 与 `SecurityContextHolder`，作为 JWT 跳过路径和异常路径的统一兜底。 |
