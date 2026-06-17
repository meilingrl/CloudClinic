# 详细设计（v7）

## 概述

本轮创建 `backend-services/patient-service/` Maven 子模块，端口 `8103`，独立 schema 为 `his_patient`。服务作为患者侧业务事实源，交付患者档案、患者注册/登录兼容入口、当前患者资料摘要、正式 profile 接口、预问诊会话、多轮 AI 追问、智能分诊结果持久化、推荐科室/医生快照、以及预问诊与后续挂号/就诊绑定读模型基础。

`patient-service` 使用 Spring MVC + Spring Data JPA + Flyway + Validation + Actuator + Knife4j/OpenAPI + MySQL，依赖 `common-lib-core` 与 `common-lib`，不得引入 WebFlux/Gateway 依赖。认证令牌仍由 `auth-service` 唯一签发；`POST /api/patient/register` 只负责创建患者档案，不创建、不绑定 auth 账号，也不直接写 auth schema；`POST /api/patient/login` 只作为 BFF 按手机号定位患者档案、读取档案中已存在的 auth 登录用户名后，以 `patient-service` service token 调用 `auth-service` 内部患者登录/认证端点 `POST /api/auth/internal/patient/login`，不生成 JWT、refresh token 或权限版本。AI 能力通过 `PreConsultationAiClient` 边界预留后续 service-token REST 调用 `ai-service`；本轮默认 `MockDegradedPreConsultationAiClient` 保证接口、持久化和测试可用。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/pom.xml | 修改 | 增加 `<module>patient-service</module>`，位置在 `catalog-service` 之后、`api-gateway` 之前 |
| backend-services/patient-service/pom.xml | 新建 | 声明 patient 依赖、测试依赖和 Spring Boot 插件，禁止 WebFlux/Gateway 依赖 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/PatientServiceApplication.java | 新建 | 启动类，扫描 patient 与 common-lib 实体和 Repository，注册 client properties |
| backend-services/patient-service/src/main/resources/application.yml | 新建 | 端口、应用名、MySQL/Flyway/JPA、JWT、service token、auth/catalog/ai base-url、actuator 配置 |
| backend-services/patient-service/src/main/resources/db/migration/V1_0_0__patient_schema.sql | 新建 | 创建患者、预问诊、分诊、绑定读模型和 common outbox/inbox/idempotency/audit 公共表 |
| backend-services/patient-service/src/main/resources/db/migration/V1_1_0__patient_seed_demo.sql | 新建 | 写入演示患者、预问诊会话、消息、分诊降级结果和 outbox 占位事件 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/config/*.java | 新建 | Knife4j、安全链、RestClient、下游 client properties 配置 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/security/*.java | 新建 | 用户 JWT filter、认证 token、内部 service token guard、全请求清理 filter、JSON entry point |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/domain/*.java | 新建 | 患者档案、预问诊会话、消息、分诊结果、绑定读模型及枚举 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/repository/*.java | 新建 | JPA Repository 与查询方法 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/dto/*.java | 新建 | profile、兼容入口、预问诊、内部接口、下游 client DTO |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/application/*.java | 新建 | 患者档案、BFF 登录、预问诊、分诊、内部绑定/摘要用例 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/infrastructure/auth/*.java | 新建 | 通过 service token 调用 auth-service 内部患者登录/认证端点的 client 边界 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/infrastructure/catalog/*.java | 新建 | 查询 catalog-service 科室/医生快照的 client 边界，失败时允许降级为空快照 |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/infrastructure/ai/*.java | 新建 | `PreConsultationAiClient`、mock/degraded 实现、后续 ai-service REST 边界 DTO |
| backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/controller/*.java | 新建 | 兼容入口、正式 patient profile、预问诊、内部 patient controller |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/**/*.java | 新建 | controller、service、repository/Flyway、auth/catalog/ai 降级、安全、Knife4j/health、依赖隔离和 Maven 模块测试 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/controller/InternalPatientAuthController.java | 新建 | 暴露 patient-service 专用内部患者登录/认证端点，禁止公开路由复用 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/application/PatientInternalLoginService.java | 新建 | 复用 auth-service 现有账号认证和令牌签发能力，增加患者登录语义校验 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/dto/InternalPatientLoginRequest.java | 新建 | 内部患者登录请求 DTO，承载 `authUsername`、`password`、`patientId`、`traceId` |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/dto/InternalPatientLoginResponse.java | 新建 | 内部患者登录响应 DTO，返回 auth-service 生成的 token、role 和版本字段 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/security/InternalServiceTokenGuard.java | 修改/复用 | 为内部患者登录端点校验 service token audience=`auth-service`、scope=`auth.patient.login` |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**/*Patient*Login*.java | 新建 | 覆盖内部患者登录 Controller/Application/Security/DTO 成功、拒绝和错误映射 |

## 类型定义

### patient-service pom
**形态**：Maven module descriptor  
**包路径**：不适用  
**职责**：声明普通 MVC/JPA 业务服务依赖。

**依赖契约**：
- 必须依赖：`com.neusoft:common-lib-core`、`com.neusoft:common-lib`、`spring-boot-starter-web`、`spring-boot-starter-data-jpa`、`spring-boot-starter-security`、`spring-boot-starter-validation`、`spring-boot-starter-actuator`、`org.flywaydb:flyway-core`、`org.flywaydb:flyway-mysql`、`com.mysql:mysql-connector-j`、`com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter`、`spring-boot-starter-test`、`spring-security-test`。
- 不得依赖：`spring-cloud-starter-gateway-server-webflux`、`spring-boot-starter-webflux`、`spring-cloud-gateway-*`。
- 构建插件：`spring-boot-maven-plugin`。

### PatientServiceApplication
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient`  
**职责**：启动 patient-service。

**类型签名定义**：`public class PatientServiceApplication`

**公开接口**：
- `public static void main(String[] args)`

**类型关系**：
- `@SpringBootApplication`
- `@EnableConfigurationProperties({AuthClientProperties.class, CatalogClientProperties.class, AiClientProperties.class})`
- `@EntityScan({"com.neusoft.cloudclinic.patient.domain", "com.neusoft.cloudclinic.common.domain"})`
- `@EnableJpaRepositories({"com.neusoft.cloudclinic.patient.repository", "com.neusoft.cloudclinic.common.repository"})`

**扫描契约**：必须注册 `common-lib` 的 `OutboxEvent`、`OutboxDelivery`、`InboxEvent`、`IdempotencyRecord`、`OperationAudit` 及其 repository，使公共表与 patient 业务表位于同一 `his_patient` schema。

### PatientProfile
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.patient.domain`  
**职责**：患者业务档案与 auth 账号绑定状态。

**类型签名定义**：`public class PatientProfile extends BaseEntity`

**字段**：
- `private String patientNo`
- `private String realName`
- `private Gender gender`
- `private LocalDate birthDate`
- `private String phone`
- `private String email`
- `private IdDocumentType idDocumentType`
- `private String idDocumentNo`
- `private String address`
- `private String emergencyContactName`
- `private String emergencyContactPhone`
- `private PatientStatus status`
- `private ProfileStatus profileStatus`
- `private Long authAccountId`
- `private String authUsername`
- `private AccountBindingStatus accountBindingStatus`
- `private String bindingFailureReason`
- `private LocalDateTime lastLoginAt`

**公开接口**：全字段 getter/setter。

**JPA 映射**：
- `@Entity`
- `@Table(name = "patient_profile", uniqueConstraints = {@UniqueConstraint(name = "uk_patient_no", columnNames = "patient_no"), @UniqueConstraint(name = "uk_patient_phone", columnNames = "phone"), @UniqueConstraint(name = "uk_patient_auth_username", columnNames = "auth_username"), @UniqueConstraint(name = "uk_patient_id_document", columnNames = {"id_document_type", "id_document_no"})}, indexes = {@Index(name = "idx_patient_auth_account", columnList = "auth_account_id"), @Index(name = "idx_patient_status", columnList = "status")})`
- `patient_no` 长度 32 非空；`real_name` 长度 64 非空；`phone` 长度 32 非空；`auth_username` 长度 64，可空但绑定成功后非空；证件号长度 64。
- `PatientProfile` 不声明独立 `@Version` 字段，也不新增 `profile_version` 列；JPA 乐观锁统一使用继承自 `BaseEntity` 的 `version` 字段。对外 DTO 中的 `profileVersion` 映射自 `BaseEntity.version`，业务更新成功后由 JPA 乐观锁版本自增。

### Gender / IdDocumentType / PatientStatus / ProfileStatus / AccountBindingStatus
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.patient.domain`

**枚举值**：
- `Gender`：`MALE`、`FEMALE`、`UNKNOWN`
- `IdDocumentType`：`ID_CARD`、`PASSPORT`、`OTHER`
- `PatientStatus`：`ACTIVE`、`DISABLED`
- `ProfileStatus`：`INCOMPLETE`、`COMPLETE`
- `AccountBindingStatus`：`UNBOUND`、`BOUND`、`AUTH_TIMEOUT_RETRYABLE`、`AUTH_REJECTED`

**状态约束**：
- 本轮 `patient-service` 注册路径只会生成 `UNBOUND`；`BOUND` 仅用于种子数据、历史迁移数据或后续轮次补齐的已绑定患者档案。
- `AUTH_TIMEOUT_RETRYABLE` 与 `AUTH_REJECTED` 保留为兼容状态，用于后续真正接入 auth 绑定流程时表达绑定同步失败；当前轮不由 `patient-service` 写入。

### PreConsultationSession
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.patient.domain`  
**职责**：一次患者预问诊会话主表。

**类型签名定义**：`public class PreConsultationSession extends BaseEntity`

**字段**：
- `private Long patientId`
- `private String sessionNo`
- `private PreConsultationStatus status`
- `private String chiefComplaint`
- `private String symptomDescription`
- `private String medicalHistory`
- `private String visitPurpose`
- `private String conversationSummary`
- `private String promptVersion`
- `private AiCallStatus aiCallStatus`
- `private String aiRecordId`
- `private String aiFailureReason`
- `private String ragHitSummary`
- `private Long recommendedDepartmentId`
- `private String recommendedDepartmentName`
- `private Long recommendedDoctorProfileId`
- `private Long recommendedDoctorStaffId`
- `private String recommendedDoctorName`
- `private String recommendedDoctorTitle`
- `private TriageUrgency urgency`
- `private Long registrationId`
- `private Long visitCaseId`
- `private LocalDateTime boundRegistrationAt`
- `private LocalDateTime boundVisitAt`
- `private LocalDateTime closedAt`

**公开接口**：全字段 getter/setter。

**JPA 映射**：
- `@Entity`
- `@Table(name = "pre_consultation_session", uniqueConstraints = @UniqueConstraint(name = "uk_preconsultation_session_no", columnNames = "session_no"), indexes = {@Index(name = "idx_preconsultation_patient_status", columnList = "patient_id,status"), @Index(name = "idx_preconsultation_registration", columnList = "registration_id"), @Index(name = "idx_preconsultation_visit_case", columnList = "visit_case_id")})`
- 大文本字段 `symptom_description`、`medical_history`、`conversation_summary`、`rag_hit_summary`、`ai_failure_reason` 使用 `TEXT`。

### PreConsultationStatus / AiCallStatus / MessageRole / TriageUrgency
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.patient.domain`

**枚举值**：
- `PreConsultationStatus`：`CREATED`、`COLLECTING`、`AI_CHAT_RUNNING`、`TRIAGE_READY`、`TRIAGE_RUNNING`、`TRIAGE_COMPLETED`、`DEGRADED_COMPLETED`、`BOUND_REGISTRATION`、`BOUND_VISIT`、`CLOSED`
- `AiCallStatus`：`NOT_CALLED`、`RUNNING`、`SUCCEEDED`、`DEGRADED`、`FAILED`
- `MessageRole`：`PATIENT`、`AI`、`SYSTEM`
- `TriageUrgency`：`LOW`、`MEDIUM`、`HIGH`、`EMERGENCY`

### PreConsultationMessage
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.patient.domain`  
**职责**：预问诊多轮对话消息。

**类型签名定义**：`public class PreConsultationMessage extends BaseEntity`

**字段**：
- `private Long sessionId`
- `private MessageRole role`
- `private String content`
- `private Integer turnNo`
- `private String promptVersion`
- `private String aiRecordId`
- `private String ragHitSummary`

**JPA 映射**：
- `@Table(name = "pre_consultation_message", indexes = {@Index(name = "idx_preconsultation_message_session_turn", columnList = "session_id,turn_no")})`
- `content`、`rag_hit_summary` 使用 `TEXT`。

### TriageResult
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.patient.domain`  
**职责**：智能分诊结果与推荐快照。

**类型签名定义**：`public class TriageResult extends BaseEntity`

**字段**：
- `private Long sessionId`
- `private Long patientId`
- `private Long departmentId`
- `private String departmentName`
- `private String departmentReason`
- `private String doctorSnapshotsJson`
- `private String recommendationReason`
- `private TriageUrgency urgency`
- `private String suggestedVisitType`
- `private String summary`
- `private String aiRecordId`
- `private AiCallStatus aiCallStatus`
- `private String promptVersion`
- `private String ragHitSummary`
- `private String degradedReason`

**JPA 映射**：
- `@Table(name = "triage_result", indexes = {@Index(name = "idx_triage_session", columnList = "session_id"), @Index(name = "idx_triage_patient", columnList = "patient_id")})`
- `doctor_snapshots_json`、`recommendation_reason`、`summary`、`rag_hit_summary`、`degraded_reason` 使用 `TEXT`。
- `doctorSnapshotsJson` 由 application service 通过 Jackson 序列化 `List<RecommendedDoctorSnapshot>`，避免新增 JSON column 方言耦合。

### PreConsultationBinding
**形态**：class / JPA entity  
**包路径**：`com.neusoft.cloudclinic.patient.domain`  
**职责**：预问诊与后续挂号/就诊绑定读模型。

**类型签名定义**：`public class PreConsultationBinding extends BaseEntity`

**字段**：
- `private Long sessionId`
- `private Long patientId`
- `private Long registrationId`
- `private Long visitCaseId`
- `private BindingTargetType targetType`
- `private LocalDateTime boundAt`
- `private String boundByService`

**JPA 映射**：
- `@Table(name = "pre_consultation_binding", uniqueConstraints = {@UniqueConstraint(name = "uk_binding_registration", columnNames = "registration_id"), @UniqueConstraint(name = "uk_binding_visit_case", columnNames = "visit_case_id")}, indexes = {@Index(name = "idx_binding_session", columnList = "session_id"), @Index(name = "idx_binding_patient", columnList = "patient_id")})`

### Repository
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.patient.repository`  
**职责**：patient-service 持久化访问。

**接口清单**：
- `public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long>, JpaSpecificationExecutor<PatientProfile>`
  - `Optional<PatientProfile> findByPhone(String phone)`
  - `Optional<PatientProfile> findByAuthAccountId(Long authAccountId)`
  - `boolean existsByPhone(String phone)`
  - `boolean existsByIdDocumentTypeAndIdDocumentNo(IdDocumentType idDocumentType, String idDocumentNo)`
- `public interface PreConsultationSessionRepository extends JpaRepository<PreConsultationSession, Long>, JpaSpecificationExecutor<PreConsultationSession>`
  - `Optional<PreConsultationSession> findFirstByPatientIdOrderByCreatedAtDesc(Long patientId)`
  - `Optional<PreConsultationSession> findByRegistrationId(Long registrationId)`
  - `Optional<PreConsultationSession> findByVisitCaseId(Long visitCaseId)`
  - `List<PreConsultationSession> findByPatientIdOrderByCreatedAtDesc(Long patientId)`
- `public interface PreConsultationMessageRepository extends JpaRepository<PreConsultationMessage, Long>`
  - `List<PreConsultationMessage> findBySessionIdOrderByTurnNoAsc(Long sessionId)`
  - `int countBySessionId(Long sessionId)`
- `public interface TriageResultRepository extends JpaRepository<TriageResult, Long>`
  - `Optional<TriageResult> findFirstBySessionIdOrderByCreatedAtDesc(Long sessionId)`
- `public interface PreConsultationBindingRepository extends JpaRepository<PreConsultationBinding, Long>`
  - `Optional<PreConsultationBinding> findByRegistrationId(Long registrationId)`
  - `Optional<PreConsultationBinding> findByVisitCaseId(Long visitCaseId)`

### DTO
**形态**：record/class  
**包路径**：`com.neusoft.cloudclinic.patient.dto`  
**职责**：HTTP、下游调用和内部接口数据结构。

**请求 DTO**：
- `public record PatientRegisterRequest(@NotBlank String realName, @NotBlank String phone, Gender gender, LocalDate birthDate, IdDocumentType idDocumentType, String idDocumentNo, String address, String emergencyContactName, String emergencyContactPhone)`
- `public record PatientLoginRequest(@NotBlank String username, @NotBlank String password)`
- `public record PatientProfileUpdateRequest(@NotBlank String realName, Gender gender, LocalDate birthDate, @NotBlank String phone, String email, IdDocumentType idDocumentType, String idDocumentNo, String address, String emergencyContactName, String emergencyContactPhone, Long expectedProfileVersion)`
- `public record CreatePreConsultationSessionRequest(String chiefComplaint, String symptomDescription, String medicalHistory, String visitPurpose)`
- `public record AppendPreConsultationMessageRequest(@NotBlank String content)`
- `public record TriageConsultRequest(Long sessionId, String chiefComplaint, String symptomDescription, String medicalHistory, String visitPurpose)`
- `public record BindPreConsultationRequest(@NotNull Long sessionId, Long registrationId, Long visitCaseId)`

**响应 DTO**：
- `public record PatientRegisterResponse(Long patientId, String patientNo, ProfileStatus profileStatus, AccountBindingStatus accountBindingStatus, String bindingFailureReason)`
- `public record PatientLoginResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, String activeRole, Set<String> roles, long permissionsVersion, long tokenVersion, Long patientId, ProfileStatus profileStatus, List<String> profileCompletionHints)`
- `public record PatientInfoResponse(Long patientId, String patientNo, String realName, String phone, PatientStatus status, ProfileStatus profileStatus, AccountBindingStatus accountBindingStatus, Long profileVersion, RecentPreConsultationHint recentPreConsultation, String registrationHint)`
- `public record PatientProfileResponse(Long patientId, String patientNo, String realName, Gender gender, LocalDate birthDate, String phone, String email, IdDocumentType idDocumentType, String idDocumentNo, String address, String emergencyContactName, String emergencyContactPhone, PatientStatus status, ProfileStatus profileStatus, AccountBindingStatus accountBindingStatus, Long profileVersion)`
- `public record PreConsultationSessionResponse(Long sessionId, String sessionNo, Long patientId, PreConsultationStatus status, String chiefComplaint, String symptomDescription, String medicalHistory, String visitPurpose, String conversationSummary, String promptVersion, AiCallStatus aiCallStatus, String aiRecordId, String ragHitSummary, Long registrationId, Long visitCaseId, List<PreConsultationMessageResponse> messages, TriageResultResponse triageResult)`
- `public record PreConsultationMessageResponse(Long messageId, MessageRole role, String content, Integer turnNo, String promptVersion, String aiRecordId, String ragHitSummary)`
- `public record TriageResultResponse(Long sessionId, Long departmentId, String departmentName, List<RecommendedDoctorSnapshot> recommendedDoctors, String reason, TriageUrgency urgency, String suggestedVisitType, String summary, String aiRecordId, AiCallStatus aiCallStatus, String promptVersion, String ragHitSummary)`
- `public record RecommendedDoctorSnapshot(Long doctorProfileId, Long staffId, String doctorName, String title, String specialty, BigDecimal registrationFee, Boolean canRegister)`
- `public record RecentPreConsultationHint(Long sessionId, PreConsultationStatus status, String summary, Long registrationId, Long visitCaseId)`
- `public record InternalDoctorInitialSummaryResponse(Long sessionId, Long patientId, String patientName, String chiefComplaint, String conversationSummary, String triageSummary, String ragHitSummary, TriageUrgency urgency, LocalDateTime updatedAt)`

### PatientSecurityConfig
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.config`  
**职责**：配置 MVC 无状态安全链。

**类型签名定义**：`public class PatientSecurityConfig`

**公开接口**：
- `public SecurityFilterChain patientSecurityFilterChain(HttpSecurity http, PatientJwtAuthenticationFilter jwtFilter, JsonAuthenticationEntryPoint entryPoint) throws Exception`
- `public CurrentUserHolderCleanupFilter currentUserHolderCleanupFilter()`
- `public PatientJwtAuthenticationFilter patientJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper)`
- `public JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint(ObjectMapper objectMapper)`

**行为契约**：
- 放行：`/swagger-ui.html`、`/swagger-ui/**`、`/v3/api-docs/**`、`/doc.html`、`/webjars/**`、`/knife4j/**`、`/actuator/health`、`/api/internal/patient/**`、`POST /api/patient/register`、`POST /api/patient/login`、`POST /api/triage/consult`。
- 要求用户 JWT：`GET /api/patient/info`、`GET /api/patient/profile`、`PUT /api/patient/profile`、`/api/patient/pre-consultations/**`。
- `/api/internal/patient/**` 不解析用户 JWT，由 Controller 调用 `ServiceTokenGuard` 校验 audience=`patient-service` 和 scope。
- 禁用 csrf、httpBasic、formLogin、logout，session 策略为 `STATELESS`。
- `CurrentUserHolderCleanupFilter` 必须覆盖所有请求，`finally` 中清理 `CurrentUserHolder` 与 `SecurityContextHolder`。

### PatientJwtAuthenticationFilter
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.security`  
**职责**：从用户 JWT 构造 `CurrentUserInfo`。

**类型签名定义**：`public class PatientJwtAuthenticationFilter extends OncePerRequestFilter`

**公开接口**：
- `public PatientJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper)`
- `protected boolean shouldNotFilter(HttpServletRequest request)`
- `protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException`

**行为契约**：
- `shouldNotFilter(...)` 必须跳过文档、health、`/api/internal/patient/**`、注册、登录；`POST /api/triage/consult` 不能被无条件跳过，允许匿名请求进入过滤链，若请求头携带 `Authorization: Bearer <user-jwt>` 则应正常解析并写入 `CurrentUserInfo`、`CurrentUserHolder` 与 `SecurityContextHolder`。
- 用户 JWT 成功解析后，将 `accountId`、`activeRole`、`roles`、`patientId`、`staffId`、`departmentId`、`profileId`、`tenant`、`permissionsVersion`、`tokenVersion` 写入 `CurrentUserInfo`、`CurrentUserHolder` 与 `SecurityContextHolder`。
- 无 token 时放行给 Spring Security 决策；无效 token 返回 `Result.failure(ErrorCode.AUTH_REQUIRED)`，HTTP 401。

### PatientAuthenticationToken / ServiceTokenGuard / CurrentUserHolderCleanupFilter
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.security`

**接口**：
- `public final class PatientAuthenticationToken extends AbstractAuthenticationToken`
  - `public PatientAuthenticationToken(CurrentUserInfo principal)`
  - `public Object getCredentials()`
  - `public CurrentUserInfo getPrincipal()`
- `public class ServiceTokenGuard`
  - `public ServiceTokenGuard(ServiceTokenProvider serviceTokenProvider)`
  - `public Claims requireScope(String authorization, String requiredScope)`
- `public class CurrentUserHolderCleanupFilter extends OncePerRequestFilter`
  - `protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException`

**行为契约**：
- `ServiceTokenGuard` 校验 `Authorization: Bearer`，调用 `serviceTokenProvider.parseAndValidate(token, "patient-service")`，再校验 scope。
- 内部绑定接口 required scope 为 `patient.preconsultation.bind`；内部医生初诊摘要读取 required scope 为 `patient.summary.read`。

### AuthServiceClient
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.infrastructure.auth`  
**职责**：通过 HTTP 和 service token 调用 auth-service 内部患者登录/认证入口；登录 token 仍由 auth-service 生成。

**类型签名定义**：`public class AuthServiceClient`

**公开接口**：
- `public AuthServiceClient(RestClient authRestClient, ServiceTokenProvider serviceTokenProvider)`
- `public AuthLoginResponse loginPatient(AuthLoginRequest request, String traceId)`

**DTO**：
- `public record AuthLoginRequest(String authUsername, String password, Long patientId)`
- `public record AuthLoginResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, String activeRole, Set<String> roles, long permissionsVersion, long tokenVersion)`

**行为契约**：
- `loginPatient` 通过 `RestClient` 调用 `POST /api/auth/internal/patient/login`，请求体使用 `AuthLoginRequest(authUsername, password, patientId)`，并携带 `Authorization: Bearer <service-token>` 与 `X-Trace-Id`。
- service token 由 `ServiceTokenProvider` 生成，声明 `caller=patient-service`、`audience=auth-service`、`scope=auth.patient.login`、`exp<=5m`；auth-service 必须校验 audience 和 scope 后才进入患者认证逻辑。
- 调用前由 patient-service 已确认患者存在、`status=ACTIVE`、`accountBindingStatus=BOUND`、`authAccountId != null`、`authUsername` 非空；请求中的 `authUsername` 必须使用患者档案保存值，不得直接透传患者手机号。
- auth-service 返回 `401/403` 表示 service-token 缺失、过期、audience 或 scope 不匹配，patient-service 映射为 `ErrorCode.SERVICE_AUTH_REQUIRED`；返回 `400/404` 表示内部请求语义或账号绑定不一致，映射为登录失败或状态冲突；返回 `401` 且错误语义为用户密码认证失败时映射为登录失败；`429`、`5xx`、网络异常或超时映射为 `ErrorCode.DOWNSTREAM_UNAVAILABLE`。patient-service 不兜底签发 token，也不重试修改认证语义。
- `loginPatient` 不修改 auth-service 响应中的 token、role、permissionsVersion、tokenVersion，只包装为 `PatientLoginResponse` 并追加患者字段。
- 本轮不设计、不过载任何 `auth-service` 账号创建或患者账号绑定接口；`auth-service` 仅新增患者内部登录/认证入口，复用现有账号认证、角色校验和 token 签发能力。若后续需要支持注册即绑定账号，必须单独扩展 `auth-service` 的内部接口、scope、DTO 和测试后再回填本设计。

### Auth-service Internal Patient Login
**形态**：controller/application/security/dto 协作边界  
**包路径**：`com.neusoft.cloudclinic.auth.*`  
**职责**：为 patient-service 提供内部患者登录/认证能力，并保持 token 唯一签发方仍是 auth-service。

**接口契约**：
- `POST /api/auth/internal/patient/login` 只允许 service-token 调用，不在公开登录分组中暴露给浏览器客户端。
- 请求 DTO：`InternalPatientLoginRequest(String authUsername, String password, Long patientId, String traceId)`；`authUsername` 与 `password` 必填，`patientId` 用于审计与患者绑定一致性记录，不作为密码认证替代条件。
- 响应 DTO：`InternalPatientLoginResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, String activeRole, Set<String> roles, long permissionsVersion, long tokenVersion)`；字段语义与公开登录响应一致。
- 安全校验：必须先校验 `Authorization: Bearer <service-token>`，`audience=auth-service`，scope 包含 `auth.patient.login`，caller 记录为 `patient-service`；校验失败不得执行密码认证。
- 应用行为：复用 auth-service 现有用户名/密码认证、账号状态校验、患者角色/权限装配、JWT 与 refresh token 签发逻辑；不得要求 patient-service 提供或写入 auth schema 数据。
- 错误语义：service-token 缺失、过期、audience 或 scope 不匹配返回内部认证失败；用户名不存在、密码错误、账号禁用、非患者角色或账号状态不允许登录返回认证失败；账号与患者绑定审计不一致可返回状态冲突；下游或持久化异常返回 5xx。

### CatalogClient
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.infrastructure.catalog`  
**职责**：读取 catalog-service 公开目录快照辅助分诊。

**类型签名定义**：`public class CatalogClient`

**公开接口**：
- `public List<CatalogDepartmentSnapshot> listDepartments(String traceId)`
- `public List<CatalogDoctorSnapshot> listDoctors(Long departmentId, String traceId)`

**DTO**：
- `public record CatalogDepartmentSnapshot(Long departmentId, String name, String description, String triageKeywords)`
- `public record CatalogDoctorSnapshot(Long doctorProfileId, Long staffId, String doctorName, Long departmentId, String departmentName, String title, String specialty, BigDecimal registrationFee, Boolean canRegister)`

**行为契约**：
- 默认 base-url 为 `http://catalog-service:8102`。
- 查询 `GET /api/catalog/departments` 与 `GET /api/doctor/list?departmentId={id}`；返回 `Result<T>` 的 `data`。
- catalog 不可用时不阻断分诊，返回空列表并由 `PreConsultationApplicationService` 持久化 degraded 说明。

### PreConsultationAiClient
**形态**：interface  
**包路径**：`com.neusoft.cloudclinic.patient.infrastructure.ai`  
**职责**：封装 AI 多轮追问和分诊能力边界。

**类型签名定义**：`public interface PreConsultationAiClient`

**公开接口**：
- `AiFollowUpResponse askFollowUp(AiFollowUpRequest request)`
- `AiTriageResponse triage(AiTriageRequest request)`

**DTO**：
- `public record AiFollowUpRequest(Long sessionId, Long patientId, String promptVersion, List<PreConsultationMessageResponse> messages)`
- `public record AiFollowUpResponse(String answer, String conversationSummary, String aiRecordId, String ragHitSummary, String promptVersion, AiCallStatus aiCallStatus, String degradedReason)`
- `public record AiTriageRequest(Long sessionId, Long patientId, String chiefComplaint, String symptomDescription, String medicalHistory, String visitPurpose, List<PreConsultationMessageResponse> messages, List<CatalogDepartmentSnapshot> departments, List<CatalogDoctorSnapshot> doctors)`
- `public record AiTriageResponse(Long departmentId, String departmentName, List<RecommendedDoctorSnapshot> recommendedDoctors, String reason, TriageUrgency urgency, String suggestedVisitType, String summary, String aiRecordId, String ragHitSummary, String promptVersion, AiCallStatus aiCallStatus, String degradedReason)`

**实现**：
- `MockDegradedPreConsultationAiClient implements PreConsultationAiClient`：本轮默认 bean；根据主诉/症状关键词选择可测试的科室名、医生快照和紧急程度，返回 `AiCallStatus.DEGRADED`、稳定 `aiRecordId` 前缀 `mock-ai-`、`promptVersion="patient-preconsultation-mock-v1"`。
- `AiServiceRestPreConsultationAiClient`：预留实现类，可在后续通过配置启用；调用 `ai-service` 时必须使用 service token，caller=`patient-service`，audience=`ai-service`。

### PatientApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.application`  
**职责**：患者档案注册、查询和更新。

**公开接口**：
- `public PatientRegisterResponse register(PatientRegisterRequest request)`
- `public PatientProfileResponse getProfile(CurrentUserInfo currentUser)`
- `public PatientProfileResponse updateProfile(CurrentUserInfo currentUser, PatientProfileUpdateRequest request)`
- `public PatientInfoResponse getInfo(CurrentUserInfo currentUser)`

**行为契约**：
- `register` 校验手机号和证件唯一；生成 `patientNo`；初始 `status=ACTIVE`；根据必要字段计算 `ProfileStatus`；本轮只创建患者业务档案，`accountBindingStatus` 固定为 `UNBOUND`，`authAccountId`/`authUsername` 为空。
- `register` 入参不包含 `password`；若旧客户端额外传入 `password` 字段，由 Jackson 默认忽略未知字段，不参与任何认证或绑定流程，不得传给任何下游，也不得落库。
- `register` 的响应只表达患者档案创建结果和当前绑定态，不承诺账号可登录；如后续需要绑定 auth 账号，必须由单独的迁移/补绑定流程完成，不在本轮设计范围内。
- `getProfile/updateProfile/getInfo` 必须从 JWT 的 `patientId` 定位本人档案；缺少 `patientId` 抛 `BusinessException(ErrorCode.AUTH_REQUIRED)`；不得用账号资料替代 `/api/auth/me`。
- `updateProfile` 若 `expectedProfileVersion` 非空且与当前 `BaseEntity.version` 不一致，抛 `BusinessException(ErrorCode.STATE_CONFLICT)`；成功后返回由 `BaseEntity.version` 映射的新 `profileVersion`。
- `getInfo` 返回最近预问诊摘要、绑定提示和 profile version，不返回 JWT 权限信息。

### PatientLoginApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.application`  
**职责**：患者登录兼容 BFF。

**公开接口**：
- `public PatientLoginResponse login(PatientLoginRequest request)`

**行为契约**：
- 兼容入口请求参数仍为 `username/password`；`username` 在 patient-service 侧解释为患者手机号，用于查找 `PatientProfile.phone`。找到患者后必须使用该档案的 `authUsername` 构造 `AuthLoginRequest(authUsername, password, patientId)` 调用 `AuthServiceClient.loginPatient(...)`，由该 client 使用 service token 调用 `auth-service` 内部患者登录/认证端点 `POST /api/auth/internal/patient/login`，避免手机号与 auth 用户名不一致导致登录失败，并满足跨服务认证边界。
- 患者不存在、非 `ACTIVE`、`accountBindingStatus != BOUND`、`authAccountId == null` 或 `authUsername` 为空时抛业务异常，不调用 auth-service；其中 `UNBOUND` 返回“患者档案尚未绑定账号”，`AUTH_TIMEOUT_RETRYABLE` 和 `AUTH_REJECTED` 仅作为历史/迁移态提示，不由本轮注册流程产生。
- 调用 `AuthServiceClient.loginPatient(...)` 后只透传 auth token 字段；额外附加 `patientId`、`profileStatus`、`profileCompletionHints`。
- `PatientLoginApplicationService` 不直接拼接下游 URL；下游端点、超时、错误映射和 `X-Trace-Id` 传递都收敛在 `AuthServiceClient`。
- 不生成、不签名、不刷新任何 patient-service 本地 token。

### PreConsultationApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.application`  
**职责**：预问诊会话、多轮追问和分诊。

**公开接口**：
- `public PreConsultationSessionResponse createSession(CurrentUserInfo currentUser, CreatePreConsultationSessionRequest request)`
- `public PreConsultationSessionResponse appendMessage(CurrentUserInfo currentUser, Long sessionId, AppendPreConsultationMessageRequest request)`
- `public PreConsultationSessionResponse getSession(CurrentUserInfo currentUser, Long sessionId)`
- `public TriageResultResponse triage(CurrentUserInfo currentUser, Long sessionId)`
- `public TriageResultResponse compatConsult(CurrentUserInfo currentUser, TriageConsultRequest request)`

**行为契约**：
- `createSession` 要求用户 JWT 且 `patientId` 存在；创建 `PreConsultationSession`、初始患者消息和 `PatientPreConsultationCreated` outbox 占位事件。
- `appendMessage` 校验本人会话且状态不为 `CLOSED`；保存患者消息；调用 `PreConsultationAiClient.askFollowUp`；保存 AI 消息；状态按 `COLLECTING`、`AI_CHAT_RUNNING`、`TRIAGE_READY` 流转；AI 降级时仍保存消息、摘要、`AiCallStatus.DEGRADED`。
- `getSession` 只允许本人读取。
- `triage` 对正式会话执行非流式分诊，持久化 `TriageResult`，同步更新 session 推荐字段、summary、aiRecordId、ragHitSummary；AI 成功为 `TRIAGE_COMPLETED`，降级为 `DEGRADED_COMPLETED`；发布/记录 `PatientTriageCompleted` outbox 占位事件。
- `compatConsult` 对 `POST /api/triage/consult`：若有用户 JWT 使用 JWT patientId；无 JWT 时允许创建 `patientId=null` 的临时会话；无 `sessionId` 时隐式创建会话；非流式返回 `TriageResultResponse`。该入口必须兼容两种认证形态：带 JWT 时绑定到当前患者，不带 JWT 时按匿名临时会话处理。

### InternalPatientApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.application`  
**职责**：后续 registration/outpatient 服务读取和绑定预问诊。

**公开接口**：
- `public PreConsultationSessionResponse bindRegistration(BindPreConsultationRequest request, String callerService)`
- `public PreConsultationSessionResponse bindVisit(BindPreConsultationRequest request, String callerService)`
- `public InternalDoctorInitialSummaryResponse getDoctorInitialSummaryByRegistration(Long registrationId)`
- `public InternalDoctorInitialSummaryResponse getDoctorInitialSummaryByVisitCase(Long visitCaseId)`

**行为契约**：
- Controller 必须先校验 service token；绑定接口 scope=`patient.preconsultation.bind`；摘要读取 scope=`patient.summary.read`。
- `bindRegistration` 要求 `registrationId` 非空；写 `PreConsultationBinding`，更新 session `registrationId`、`boundRegistrationAt`、状态 `BOUND_REGISTRATION`；发布/记录 `PatientPreConsultationBound` outbox 占位事件。
- `bindVisit` 要求 `visitCaseId` 非空；更新 session `visitCaseId`、`boundVisitAt`、状态 `BOUND_VISIT`。
- 摘要读取返回医生初诊所需的主诉、对话摘要、分诊摘要、RAG 命中摘要和紧急程度；不存在时抛 `ErrorCode.NOT_FOUND`。

### Controller
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.patient.controller`

**接口清单**：
- `PatientCompatController`
  - `POST /api/patient/register` → `Result<PatientRegisterResponse> register(@Valid @RequestBody PatientRegisterRequest request)`
  - `POST /api/patient/login` → `Result<PatientLoginResponse> login(@Valid @RequestBody PatientLoginRequest request)`
  - `GET /api/patient/info` → `Result<PatientInfoResponse> info(@CurrentUser CurrentUserInfo currentUser)`
- `PatientProfileController`
  - `GET /api/patient/profile` → `Result<PatientProfileResponse> getProfile(@CurrentUser CurrentUserInfo currentUser)`
  - `PUT /api/patient/profile` → `Result<PatientProfileResponse> updateProfile(@CurrentUser CurrentUserInfo currentUser, @Valid @RequestBody PatientProfileUpdateRequest request)`
- `TriageCompatController`
  - `POST /api/triage/consult` → `Result<TriageResultResponse> consult(@CurrentUser CurrentUserInfo currentUser, @Valid @RequestBody TriageConsultRequest request)`
- `PreConsultationController`
  - `POST /api/patient/pre-consultations` → `Result<PreConsultationSessionResponse> create(...)`
  - `POST /api/patient/pre-consultations/{sessionId}/messages` → `Result<PreConsultationSessionResponse> appendMessage(...)`
  - `GET /api/patient/pre-consultations/{sessionId}` → `Result<PreConsultationSessionResponse> get(...)`
  - `POST /api/patient/pre-consultations/{sessionId}/triage` → `Result<TriageResultResponse> triage(...)`
- `InternalPatientController`
  - `POST /api/internal/patient/pre-consultations/bind-registration` → 校验 `patient.preconsultation.bind`
  - `POST /api/internal/patient/pre-consultations/bind-visit` → 校验 `patient.preconsultation.bind`
  - `GET /api/internal/patient/pre-consultations/registrations/{registrationId}/summary` → 校验 `patient.summary.read`
  - `GET /api/internal/patient/pre-consultations/visit-cases/{visitCaseId}/summary` → 校验 `patient.summary.read`

**OpenAPI 分组契约**：
- `Knife4jConfig` 必须提供 “患者入口兼容接口” 分组，匹配 `/api/patient/register`、`/api/patient/login`、`/api/patient/info`。
- 必须提供 “智能分诊兼容接口” 分组，匹配 `/api/triage/**`。
- 必须提供 “患者档案与预问诊接口” 分组，匹配 `/api/patient/profile` 与 `/api/patient/pre-consultations/**`。
- 必须提供 “患者内部接口” 分组，匹配 `/api/internal/patient/**`。

## 错误处理

- 业务错误使用 `BusinessException(ErrorCode, message)`，由 common 全局异常处理器返回统一 `Result`。
- 未认证用户 JWT 使用 `ErrorCode.AUTH_REQUIRED`；内部 service token 缺失或 scope/audience 不匹配使用 `ErrorCode.SERVICE_AUTH_REQUIRED`。
- 档案、会话、绑定不存在使用 `ErrorCode.NOT_FOUND`；重复手机号/证件/绑定、资料版本不一致和状态不允许操作使用 `ErrorCode.STATE_CONFLICT`；参数语义错误使用 `ErrorCode.VALIDATION_FAILED`。
- auth-service 内部患者登录调用失败：service-token 认证/授权失败映射 `ErrorCode.SERVICE_AUTH_REQUIRED`；患者用户名/密码、账号状态、角色或绑定语义失败映射为登录失败、认证失败或状态冲突；5xx/超时映射 `ErrorCode.DOWNSTREAM_UNAVAILABLE`，且 patient-service 不兜底签发 token。
- catalog/ai 查询失败不阻断兼容分诊；必须持久化 `AiCallStatus.DEGRADED`、`degradedReason` 或 session `aiFailureReason`，并返回可测试的降级结果。

## 行为契约

- 患者资料与认证资料分离：`/api/patient/info`、`/api/patient/profile` 只返回患者业务资料；账号、权限、activeRole 仍由 `/api/auth/me` 表达。
- 患者注册与登录边界：本轮注册只创建患者业务档案，初始 `accountBindingStatus=UNBOUND`，`authAccountId`、`authUsername`、`bindingFailureReason` 均为空；注册接口不接收、不处理、不保存密码，也不调用 auth-service 创建或绑定账号。登录时请求 `username` 先按手机号匹配患者档案，再用档案中的 `authUsername` 和用户输入密码通过 service token 调用 auth-service 内部患者登录/认证端点；JWT、refresh token、role、permissionsVersion、tokenVersion 全部以 auth-service 响应为准。`BOUND` 只来自 seed、历史迁移数据或后续单独实现的账号补绑定流程；`AUTH_TIMEOUT_RETRYABLE`、`AUTH_REJECTED` 只作为历史/迁移兼容状态保留，本轮 patient-service 不写入。
- `CurrentUserHolder` 和 `SecurityContextHolder` 必须在所有请求完成后清理，包括文档、health、兼容匿名分诊、内部 service-token 路径和异常路径。
- `/api/internal/patient/**` 必须完全跳过用户 JWT filter；带 service token 的 `Authorization` 不得被用户 JWT 解析提前拒绝。
- `POST /api/triage/consult` 是非流式接口；无 session 时创建临时预问诊会话；ai-service 未就绪也要返回并持久化推荐科室、推荐医生、理由、紧急程度、摘要、`aiRecordId`。该接口允许匿名访问，但当请求携带用户 JWT 时必须识别并使用其中的 `patientId`，只有未携带 JWT 时才创建 `patientId=null` 的临时会话。
- Outbox/Inbox 公共表与业务表在 `his_patient` schema；至少在注册、预问诊创建、分诊完成、绑定更新时创建本地 outbox 占位事件，eventType 分别为 `PatientRegistered`、`PatientPreConsultationCreated`、`PatientTriageCompleted`、`PatientPreConsultationBound`。

## 依赖关系

- 依赖 `common-lib-core`：`Result`、`ErrorCode`、`BusinessException`、`JwtTokenProvider`、`ServiceTokenProvider`、`CurrentUserInfo`、`CurrentUserHolder`、`@CurrentUser`。
- 依赖 `common-lib`：`BaseEntity`、公共 outbox/inbox/idempotency/audit 实体和 repository。
- 依赖 `auth-service`：通过 HTTP 和 service token 调用本轮纳入规划的 `/api/auth/internal/patient/login`；service token 必须声明 audience=`auth-service`、scope=`auth.patient.login`、caller=`patient-service`，不得跨 schema join 或直接写 auth 表。
- 依赖 `catalog-service`：通过公开目录接口获取科室/医生快照；不可用时降级为空快照。
- 依赖 `ai-service`：本轮只定义 `PreConsultationAiClient` 边界和 REST 预留；默认 mock/degraded 实现可测试。

## 测试设计

- Maven 模块接入测试：父 `pom.xml` 包含 `patient-service`；patient pom 不含 WebFlux/Gateway 依赖。
- Flyway/Repository 测试：`V1_0_0` 可创建所有业务表和 common 表；seed 可查询演示患者、预问诊和降级分诊结果；repository 查询方法覆盖手机号、authAccountId、最近会话、绑定查询。
- Controller 测试：兼容注册/登录/info、profile GET/PUT、预问诊创建/追加/查询/分诊、兼容 triage、内部绑定/摘要接口路径和响应结构。
- Application service 测试：注册唯一性、注册始终创建 `UNBOUND` 患者档案、注册 DTO 不含密码且额外 `password` 字段不得落库或触发下游调用、profile version 冲突、登录 BFF 用手机号查患者但用 `authUsername` 通过 service token 调 auth 内部患者登录端点、不自签 token 且只透传 auth 响应、未绑定患者登录被拒绝、info 不替代 auth/me、多轮追问状态流转、triage 成功/降级持久化、匿名兼容分诊隐式创建会话、绑定读模型更新。
- Auth client 测试：登录请求体为 `authUsername/password/patientId`，调用 `POST /api/auth/internal/patient/login`；确认附加 audience=`auth-service`、scope=`auth.patient.login`、caller=`patient-service` 的 service token 和 `X-Trace-Id`；覆盖 service-token 401/403、用户认证失败、400/404、429/5xx/超时异常映射；patient-service 不创建 token、不保存密码、不声明或调用任何 auth 账号创建、绑定接口或 `auth.patient-account.write` scope。
- Auth-service 内部登录测试：`InternalPatientAuthController` 拒绝无 service token、错误 audience、缺少 `auth.patient.login` scope 和非 `patient-service` caller；成功路径复用 auth-service 现有认证与 token 签发；密码错误、账号禁用、非患者角色、绑定审计冲突分别返回可由 patient-service 映射的错误语义。
- Catalog/AI 降级测试：catalog 不可用仍返回 triage；mock AI 返回稳定 `aiRecordId`、`AiCallStatus.DEGRADED`、推荐快照和持久化降级原因。
- Security 测试：用户 JWT 解析写入 `CurrentUserHolder`；无效 token 返回 401；`/api/internal/patient/**`、文档、health、register、login 在 `shouldNotFilter` 中跳过，`POST /api/triage/consult` 在无 token 时可匿名通过、带 JWT 时必须解析写入 holder；内部接口由 `ServiceTokenGuard` 校验 audience=`patient-service` 与 scope；所有路径结束清理 holder 与 security context。
- Knife4j/health 测试：`/actuator/health` 可匿名访问；OpenAPI 分组包含 “患者入口兼容接口” 和 “智能分诊兼容接口”。

## 修订说明（v7 r1）

| 审查意见 | 修改措施 |
|---------|---------|
| 登录 BFF 只按手机号调用 auth 登录，缺少手机号/`authAccountId` 到 auth 用户名的可实现映射，可能导致已绑定患者仍登录失败。 | 在 `PatientProfile` 增加 `authUsername` 快照；规定登录入口的 `username` 在 patient-service 侧只用于按手机号查患者，调用 auth-service 时必须使用 `authUsername`，且 `BOUND`、`authAccountId`、`authUsername` 均满足才允许调用。 |
| 注册 DTO 包含 `password`，但原设计没有账号创建来源、密码处理和绑定状态流转闭环。 | 调整为本轮 `patient-service` 仅创建患者档案，`password` 作为兼容字段忽略，不进入任何认证或绑定流程；将注册结果固定为 `UNBOUND`，并明确 `BOUND`、`AUTH_TIMEOUT_RETRYABLE`、`AUTH_REJECTED` 只作为历史/迁移态保留，不由本轮服务写入。 |

## 修订说明（v7 r2）

| 审查意见 | 修改措施 |
|---------|---------|
| 注册闭环仍残留依赖当前 auth-service 不存在的“创建并绑定患者账号”内部能力，包括 `createAndBindPatientAccount`、绑定接口和 `auth.patient-account.write` scope，导致后续实现只能调用不存在端点或越界写 auth schema。 | 移除 `AuthServiceClient` 中账号创建/绑定方法和 service-token 账号写入职责；明确本轮 auth-service 只作为 `/api/auth/login` 下游，patient-service 不声明、不调用任何账号创建/绑定接口或 `auth.patient-account.write` scope，也不直接写 auth schema。 |
| 注册与绑定状态流转需要落在当前代码库可实现范围内。 | 将注册契约改为 DTO 不包含 `password`，旧客户端额外 `password` 字段仅按未知字段忽略；注册固定创建 `UNBOUND` 档案且 `authAccountId/authUsername/bindingFailureReason` 为空。`BOUND` 仅来自 seed、历史迁移或后续单独实现的补绑定流程；`AUTH_TIMEOUT_RETRYABLE`、`AUTH_REJECTED` 仅作为兼容状态保留，本轮不写入。 |

## 修订说明（v7 r3）

| 审查意见 | 修改措施 |
|---------|---------|
| `PatientProfile extends BaseEntity` 时又声明 `@Version private Long profileVersion`，与 `BaseEntity.version` 形成两个 JPA version 属性，实体元模型会失败。 | 移除 `PatientProfile` 独立 `profileVersion` 字段和 `profile_version` 列设计，明确只使用继承自 `BaseEntity` 的 `version` 作为 JPA 乐观锁；DTO 的 `profileVersion` 映射自 `BaseEntity.version`，`expectedProfileVersion` 也与该字段比较。 |
| 错误码契约引用当前 `common-lib-core` 不存在的 `ErrorCode.CONFLICT`、`ErrorCode.BAD_REQUEST`，会导致实现编译失败。 | 将版本冲突、重复数据和状态冲突统一改为 `ErrorCode.STATE_CONFLICT`；将参数语义错误改为 `ErrorCode.VALIDATION_FAILED`，不扩展本轮范围去修改 `common-lib-core`。 |

## 修订说明（v7 r4）

| 审查意见 | 修改措施 |
|---------|---------|
| 第四次修订复核继续确认 `PatientProfile` 版本契约不得与 `BaseEntity.version` 冲突。 | 保持 `PatientProfile` 不声明独立 `@Version` 或 `profile_version` 列；所有 profile version 对外字段和并发校验均映射到 `BaseEntity.version`。 |
| 第四次修订复核继续确认错误码必须使用当前 `common-lib-core` 已存在枚举。 | 保持冲突类场景使用 `ErrorCode.STATE_CONFLICT`，参数语义错误使用 `ErrorCode.VALIDATION_FAILED`，不新增 `CONFLICT` 或 `BAD_REQUEST` 依赖。 |

## 修订说明（v7 r5）

| 审查意见 | 修改措施 |
|---------|---------|
| 第五次修订输入文件 `design_review_v7_r5.md` 当前不存在，需基于已有 v7 审查意见继续确保设计可实现。 | 复核并保持注册/登录边界：注册只创建 `UNBOUND` 患者档案，不接收、不保存、不传递密码，不创建或绑定 auth 账号；登录先按手机号定位患者档案，再使用已保存的 `authUsername` 调用 `/api/auth/login`，token 仍完全由 auth-service 签发。 |
| 继续确认错误码和版本字段契约不能回退到不可编译设计。 | 保持 `PatientProfile` 仅使用 `BaseEntity.version` 作为 JPA 乐观锁，DTO `profileVersion` 映射自该字段；保持错误码使用现有 `ErrorCode.STATE_CONFLICT`、`ErrorCode.VALIDATION_FAILED`、`ErrorCode.DOWNSTREAM_UNAVAILABLE` 等真实枚举，不新增 `CONFLICT` 或 `BAD_REQUEST`。 |

## 修订说明（v7 r6）

| 审查意见 | 修改措施 |
|---------|---------|
| `POST /api/patient/login` 的 auth-service 调用边界与任务要求不一致，当前设计缺少 service token、目标 audience/scope、内部患者认证端点和失败映射。 | 将 patient-service 到 auth-service 的登录链路改为 `AuthServiceClient` 通过 service token 调用 `POST /api/auth/internal/patient/login`；明确 `caller=patient-service`、`aud=auth-service`、`scope=auth.patient.login`、`exp=5m`，并补充 401/403/4xx/5xx/超时的映射规则。 |
| 需要保证 JWT、refresh token、activeRole、roles、permissionsVersion、tokenVersion 仍只由 auth-service 生成。 | 保持 patient-service 只做手机号到 `authUsername` 的档案映射和响应包装，不签发、不刷新、不改写任何 token 或权限字段；`PatientLoginApplicationService` 只调用 `AuthServiceClient.loginPatient(...)`，内部 token 注入与校验全部收敛在 client 与 auth-service 内部入口。 |

## 修订说明（v7 r7）

| 审查意见 | 修改措施 |
|---------|---------|
| `POST /api/patient/login` 设计依赖当前代码库不存在的 `POST /api/auth/internal/patient/login`，且本轮文件规划没有纳入 auth-service Controller/Application/Security/DTO/Test 变更，后续实现会调用不存在端点。 | 将 patient-service 登录边界收回到当前 auth-service 已存在的 `POST /api/auth/login`：patient-service 仍先按患者手机号定位档案，再使用档案中的 `authUsername` 与用户输入密码调用公开登录接口；移除本轮设计对 `auth.patient.login` scope、内部患者登录端点和 auth-service 新增变更的依赖。 |
| 需要保证 patient-service 不签发或改写认证令牌，同时让兼容登录落在本轮可实现范围内。 | 保持 JWT、refresh token、activeRole、roles、permissionsVersion、tokenVersion 全部以 auth-service `/api/auth/login` 响应为准；patient-service 只做档案绑定状态校验、手机号到 `authUsername` 的映射、下游错误映射和响应包装。 |

## 修订说明（v7 r8）

| 审查意见 | 修改措施 |
|---------|---------|
| `POST /api/triage/consult` 的认证契约自相矛盾：安全链允许匿名，但 JWT filter 又无条件跳过该路径，导致带 JWT 请求也无法写入 `CurrentUserHolder`，兼容分诊永远走匿名会话。 | 调整为 `POST /api/triage/consult` 允许匿名访问但不被 JWT filter 无条件跳过；`shouldNotFilter(...)` 仅跳过文档、health、内部接口、注册和登录，兼容分诊请求若携带 `Authorization: Bearer <user-jwt>` 必须正常解析并写入 `CurrentUserInfo`、`CurrentUserHolder` 与 `SecurityContextHolder`，无 token 时才进入匿名临时会话逻辑。同步更新 `compatConsult`、行为契约与安全测试说明。 |

## 修订说明（v7 r9）

| 审查意见 | 修改措施 |
|---------|---------|
| `POST /api/patient/login` 的下游调用未满足 internal service-token 边界，设计退回公开 `POST /api/auth/login` 并移除了 `auth.patient.login` 约束。 | 将 patient-service 登录链路收回到 auth-service 内部患者登录/认证端点 `POST /api/auth/internal/patient/login`：`AuthServiceClient` 通过 service token 调用该端点，显式约束 `caller=patient-service`、`audience=auth-service`、`scope=auth.patient.login`、`exp<=5m`，并补充 401/403/400/404/5xx/超时的错误映射。 |
| 当前设计没有把 auth-service 的内部患者登录能力纳入本轮文件规划，后续实现仍可能缺少可落地的控制器、应用服务、安全校验和测试。 | 在同一份设计中追加 `auth-service` 的内部患者登录 Controller/Application/Security/DTO/Test 规划，要求复用现有账号认证与 token 签发逻辑，只增加患者专用内部入口，不改动公开登录契约。 |
