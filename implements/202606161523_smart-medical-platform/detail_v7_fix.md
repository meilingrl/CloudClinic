# 详细设计（v7_fix）

## 概述

本轮为 v7 RETRY，不改动生产代码。核心交付物是 `patient-service` 和 `auth-service` 的完整测试套件。设计基于 `detail_v7.md` 和现有生产源码，为每个测试文件、测试类、测试方法提供精确到方法签名的实现级规格，确保 coder 可直接编写测试代码。

**测试是本轮唯一的交付物。** 生产代码 62 个 Java 源文件（patient-service）+ 4 个 Java 源文件（auth-service 内部患者登录）均已完整实现，不做任何改动。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/PatientServiceApplicationTest.java | 新建 | Spring 上下文加载验证 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/PatientCompatControllerTest.java | 新建 | 注册/登录/info 路径绑定与验证 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/PatientProfileControllerTest.java | 新建 | profile GET/PUT 路径绑定与验证 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/PreConsultationControllerTest.java | 新建 | 预问诊创建/追加/查询/分诊路径绑定与验证 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/TriageCompatControllerTest.java | 新建 | 兼容分诊路径绑定与验证 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/InternalPatientControllerTest.java | 新建 | 内部绑定/摘要 + service token guard |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/application/PatientApplicationServiceTest.java | 新建 | 注册唯一性/UNBOUND/DTO无密码/profile version冲突/info不替代auth/me |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/application/PatientLoginApplicationServiceTest.java | 新建 | 手机号查患者→authUsername→service token调auth/不自签token/未绑定拒绝/DISABLED拒绝 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/application/PreConsultationApplicationServiceTest.java | 新建 | 多轮追问状态流转/triage成功降级持久化/匿名兼容分诊/绑定读模型更新 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/infrastructure/auth/AuthServiceClientTest.java | 新建 | 请求体/URL/service token/X-Trace-Id/错误映射 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/infrastructure/catalog/CatalogClientTest.java | 新建 | 正常解析/异常降级 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/infrastructure/ai/MockDegradedPreConsultationAiClientTest.java | 新建 | 稳定aiRecordId/DEGRADED/推荐快照/紧急程度推断 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/PatientJwtAuthenticationFilterTest.java | 新建 | shouldNotFilter/有效JWT/无效token/过期token |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/ServiceTokenGuardTest.java | 新建 | 缺失/错误/有效/scope不匹配 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/CurrentUserHolderCleanupFilterTest.java | 新建 | finally清理验证 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/JsonAuthenticationEntryPointTest.java | 新建 | 返回AUTH_REQUIRED JSON |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/PatientAuthenticationTokenTest.java | 新建 | 构造/getPrincipal/getCredentials/authorities映射 |
| backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/config/PatientSecurityConfigTest.java | 新建 | /actuator/health匿名/OpenAPI分组 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/InternalPatientAuthControllerTest.java | 新建 | 无service token/错误audience/缺少scope/成功路径 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/PatientInternalLoginServiceTest.java | 新建 | 成功/密码错误/禁用/非患者角色/绑定冲突/角色未启用 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/dto/InternalPatientLoginRequestTest.java | 新建 | DTO字段读写验证 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/dto/InternalPatientLoginResponseTest.java | 新建 | DTO字段读写验证 |

## 测试框架与约定

### 依赖

- `spring-boot-starter-test`（JUnit 5 + Mockito + AssertJ + Spring Test）
- `spring-security-test`
- 已在 `patient-service/pom.xml` 和 `auth-service/pom.xml` 中声明

### 测试模式

- **Controller 测试**：使用 `@WebMvcTest(XxxController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration` + 内部 `CurrentUserResolverConfig`，参考 `AuthControllerTest` 模式。`@MockBean` 注入 application service，MockMvc 验证 HTTP 路径绑定、请求体验证和 `Result` 包装。
- **Application service 测试**：使用 `@ExtendWith(MockitoExtension.class)` + `@Mock` 注入 repository 和下游 client，参考 `AuthApplicationServiceTest` 模式。直接调用 service 方法，AssertJ 断言返回值和异常。
- **Infrastructure client 测试**：使用 `@ExtendWith(MockitoExtension.class)` + `@Mock` 模拟 `RestClient`、`ServiceTokenProvider`、`ObjectMapper`，直接调用 client 方法。
- **Security 组件测试**：直接构造被测实例（`new XxxFilter(...)`），使用 `MockHttpServletRequest`/`MockHttpServletResponse`，参考 `AuthJwtAuthenticationFilterTest` 模式。不启动 Spring 上下文。
- **DTO 测试**：直接构造 DTO 实例，AssertJ 断言 getter 返回构造时传入的值。
- **Maven 模块接入测试**：`@SpringBootTest` 验证上下文加载。

### CurrentUserResolverConfig 模板

Controller 测试需要注册自定义 `@CurrentUser` 参数解析器。模板如下：

```java
@TestConfiguration
static class CurrentUserResolverConfig implements WebMvcConfigurer {
    static final String USER_TOKEN = "Bearer user-token";
    static final CurrentUserInfo TEST_USER = new CurrentUserInfo(
            1L, "PATIENT", Set.of("PATIENT"), 100L, null, null, null, "default", 0L, 0L);

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.hasParameterAnnotation(CurrentUser.class)
                        && parameter.getParameterType().equals(CurrentUserInfo.class);
            }

            @Override
            public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                    NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
                HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
                if (request == null || !USER_TOKEN.equals(request.getHeader("Authorization"))) {
                    return null;
                }
                return TEST_USER;
            }
        });
    }
}
```

### PatientOutboxEventPublisher Mock 策略

`PatientOutboxEventPublisher` 是包私有类（`class PatientOutboxEventPublisher`，无 `public` 修饰符），其构造函数也是包私有的。内部依赖 `OutboxEventRepository` 和 `ObjectMapper`。

**Mock 方案**：Mock `OutboxEventRepository` 和 `ObjectMapper`，构造真实的 `PatientOutboxEventPublisher` 实例。这样 verify `outboxEventRepository.save(any())` 即可确认 outbox 事件写入，且 `ObjectMapper` 可用于序列化验证。此方案比直接 `@Mock PatientOutboxEventPublisher` 更稳健，避免包私有类 mock 的兼容性风险。

---

## patient-service 测试详细规格

### PatientServiceApplicationTest

**包路径**：`com.neusoft.cloudclinic.patient`  
**测试风格**：`@SpringBootTest`  
**职责**：验证 Spring 上下文可成功加载

| 方法签名 | 行为 |
|---------|------|
| `void contextLoads()` | `@SpringBootTest` 注解的测试类，空方法体；Spring 上下文加载不抛异常即通过 |

**注意**：此测试需要 MySQL 数据库连接。若 CI 环境无数据库，可使用 `@Disabled` 或改为验证 `ApplicationContext` 非空。

---

### PatientCompatControllerTest

**包路径**：`com.neusoft.cloudclinic.patient.controller`  
**测试风格**：`@WebMvcTest(PatientCompatController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration`  
**MockBean**：`PatientApplicationService`、`PatientLoginApplicationService`  
**ContextConfiguration classes**：`PatientCompatController.class`、`GlobalExceptionHandler.class`、`CurrentUserResolverConfig.class`

| 方法签名 | 行为 |
|---------|------|
| `void registerBindsPostBodyAndWrapsResult()` | POST `/api/patient/register`，body=`{"realName":"张三","phone":"13800000001"}`；mock `patientApplicationService.register(any())` 返回 `PatientRegisterResponse(1L, "P20260617...", ProfileStatus.INCOMPLETE, AccountBindingStatus.UNBOUND, null)`；断言 `status().isOk()`、`jsonPath("$.code").value("SUCCESS")`、`jsonPath("$.data.patientId").value(1)`、`jsonPath("$.data.accountBindingStatus").value("UNBOUND")`；verify `patientApplicationService.register(any())` 被调用 |
| `void registerValidationFailureReturnsValidationError()` | POST `/api/patient/register`，body=`{"realName":"","phone":""}`；断言 `status().isBadRequest()`、`jsonPath("$.code").value("VALIDATION_FAILED")`；verifyNoInteractions `patientApplicationService` |
| `void loginBindsPostBodyAndWrapsResult()` | POST `/api/patient/login`，body=`{"username":"13800000001","password":"pass"}`；mock `patientLoginApplicationService.login(any())` 返回含 `accessToken` 的 `PatientLoginResponse`；断言 `status().isOk()`、`jsonPath("$.data.accessToken").isNotEmpty()` |
| `void loginValidationFailureReturnsValidationError()` | POST `/api/patient/login`，body=`{"username":"","password":""}`；断言 `status().isBadRequest()`、`jsonPath("$.code").value("VALIDATION_FAILED")` |
| `void infoBindsCurrentUserAndWrapsResult()` | GET `/api/patient/info`，header `Authorization: Bearer user-token`；mock `patientApplicationService.getInfo(TEST_USER)` 返回 `PatientInfoResponse`；断言 `status().isOk()`、`jsonPath("$.code").value("SUCCESS")` |
| `void infoWithoutCurrentUserReturnsAuthRequired()` | GET `/api/patient/info`，无 Authorization header；断言 `status().isUnauthorized()`、`jsonPath("$.code").value("AUTH_REQUIRED")` |

---

### PatientProfileControllerTest

**包路径**：`com.neusoft.cloudclinic.patient.controller`  
**测试风格**：`@WebMvcTest(PatientProfileController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration`  
**MockBean**：`PatientApplicationService`  
**ContextConfiguration classes**：`PatientProfileController.class`、`GlobalExceptionHandler.class`、`CurrentUserResolverConfig.class`

| 方法签名 | 行为 |
|---------|------|
| `void getProfileBindsCurrentUserAndWrapsResult()` | GET `/api/patient/profile`，header `Authorization: Bearer user-token`；mock `patientApplicationService.getProfile(TEST_USER)` 返回 `PatientProfileResponse(100L, "P2026...", "张三", ...)`；断言 `status().isOk()`、`jsonPath("$.data.patientId").value(100)` |
| `void getProfileWithoutCurrentUserReturnsAuthRequired()` | GET `/api/patient/profile`，无 Authorization header；断言 `status().isUnauthorized()` |
| `void updateProfileBindsCurrentUserAndBodyAndWrapsResult()` | PUT `/api/patient/profile`，header `Authorization: Bearer user-token`，body=`{"realName":"李四","phone":"13800000002"}`；mock `patientApplicationService.updateProfile(eq(TEST_USER), any())` 返回 `PatientProfileResponse`；断言 `status().isOk()`、`jsonPath("$.data.realName").value("李四")` |
| `void updateProfileValidationFailureReturnsValidationError()` | PUT `/api/patient/profile`，header `Authorization: Bearer user-token`，body=`{"realName":"","phone":""}`；断言 `status().isBadRequest()`、`jsonPath("$.code").value("VALIDATION_FAILED")` |

---

### PreConsultationControllerTest

**包路径**：`com.neusoft.cloudclinic.patient.controller`  
**测试风格**：`@WebMvcTest(PreConsultationController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration`  
**MockBean**：`PreConsultationApplicationService`  
**ContextConfiguration classes**：`PreConsultationController.class`、`GlobalExceptionHandler.class`、`CurrentUserResolverConfig.class`

| 方法签名 | 行为 |
|---------|------|
| `void createBindsCurrentUserAndBodyAndWrapsResult()` | POST `/api/patient/pre-consultations`，header `Authorization: Bearer user-token`，body=`{"chiefComplaint":"头痛"}`；mock `preConsultationApplicationService.createSession(eq(TEST_USER), any())` 返回 `PreConsultationSessionResponse`；断言 `status().isOk()`、`jsonPath("$.code").value("SUCCESS")` |
| `void appendMessageBindsPathAndBodyAndWrapsResult()` | POST `/api/patient/pre-consultations/1/messages`，header `Authorization: Bearer user-token`，body=`{"content":"持续三天"}`；mock `preConsultationApplicationService.appendMessage(eq(TEST_USER), eq(1L), any())` 返回 session response；断言 `status().isOk()` |
| `void getSessionBindsPathAndWrapsResult()` | GET `/api/patient/pre-consultations/1`，header `Authorization: Bearer user-token`；mock `preConsultationApplicationService.getSession(TEST_USER, 1L)` 返回 session response；断言 `status().isOk()` |
| `void triageBindsPathAndWrapsResult()` | POST `/api/patient/pre-consultations/1/triage`，header `Authorization: Bearer user-token`；mock `preConsultationApplicationService.triage(TEST_USER, 1L)` 返回 `TriageResultResponse`；断言 `status().isOk()`、`jsonPath("$.data.departmentName").isNotEmpty()` |

---

### TriageCompatControllerTest

**包路径**：`com.neusoft.cloudclinic.patient.controller`  
**测试风格**：`@WebMvcTest(TriageCompatController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration`  
**MockBean**：`PreConsultationApplicationService`  
**ContextConfiguration classes**：`TriageCompatController.class`、`GlobalExceptionHandler.class`、`CurrentUserResolverConfig.class`

| 方法签名 | 行为 |
|---------|------|
| `void consultBindsBodyAndWrapsResult()` | POST `/api/triage/consult`，body=`{"chiefComplaint":"发热","symptomDescription":"咳嗽三天"}`；mock `preConsultationApplicationService.compatConsult(isNull(), any())` 返回 `TriageResultResponse`；断言 `status().isOk()`、`jsonPath("$.data.departmentName").isNotEmpty()` |
| `void consultWithJwtBindsCurrentUser()` | POST `/api/triage/consult`，header `Authorization: Bearer user-token`，body=`{"chiefComplaint":"发热"}`；mock `preConsultationApplicationService.compatConsult(eq(TEST_USER), any())` 返回 `TriageResultResponse`；断言 `status().isOk()`；verify `preConsultationApplicationService.compatConsult(eq(TEST_USER), any())` 被调用 |

---

### InternalPatientControllerTest

**包路径**：`com.neusoft.cloudclinic.patient.controller`  
**测试风格**：`@WebMvcTest(InternalPatientController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration`  
**MockBean**：`PreConsultationApplicationService`、`ServiceTokenGuard`  
**ContextConfiguration classes**：`InternalPatientController.class`、`GlobalExceptionHandler.class`

**重要**：`InternalPatientController` 的 `@RequestHeader("Authorization")` 默认 `required=true`。当请求缺少 Authorization header 时，Spring MVC 在参数绑定阶段返回 400，Controller 方法和 `ServiceTokenGuard` 均不会被调用。因此缺少 header 的测试应断言 400，而非 SERVICE_AUTH_REQUIRED。`ServiceTokenGuard.requireScope(null, ...)` 的行为由 `ServiceTokenGuardTest` 单独覆盖。

| 方法签名 | 行为 |
|---------|------|
| `void bindRegistrationRequiresServiceTokenGuard()` | POST `/api/internal/patient/pre-consultations/bind-registration`，header `Authorization: Bearer svc-token`，body=`{"sessionId":1,"registrationId":100}`；mock `serviceTokenGuard.requireScope("Bearer svc-token", "patient.preconsultation.bind")` 返回 mock Claims（subject=`"registration-service"`）；mock `preConsultationApplicationService.bindRegistration(any(), eq("registration-service"))` 返回 session response；断言 `status().isOk()`；verify `serviceTokenGuard.requireScope` 被调用 |
| `void bindRegistrationRejectsMissingAuthorization()` | POST `/api/internal/patient/pre-consultations/bind-registration`，无 Authorization header；断言 `status().isBadRequest()`（Spring MVC 参数绑定失败，`@RequestHeader("Authorization") required=true`） |
| `void bindVisitRequiresServiceTokenGuard()` | POST `/api/internal/patient/pre-consultations/bind-visit`，header `Authorization: Bearer svc-token`，body=`{"sessionId":1,"visitCaseId":200}`；同上模式验证 scope 为 `patient.preconsultation.bind` |
| `void getSummaryByRegistrationRequiresSummaryReadScope()` | GET `/api/internal/patient/pre-consultations/registrations/100/summary`，header `Authorization: Bearer svc-token`；mock `serviceTokenGuard.requireScope("Bearer svc-token", "patient.summary.read")`；mock `preConsultationApplicationService.getDoctorInitialSummaryByRegistration(100L)` 返回 `InternalDoctorInitialSummaryResponse`；断言 `status().isOk()` |
| `void getSummaryByVisitCaseRequiresSummaryReadScope()` | GET `/api/internal/patient/pre-consultations/visit-cases/200/summary`，header `Authorization: Bearer svc-token`；mock `serviceTokenGuard.requireScope("Bearer svc-token", "patient.summary.read")`；mock `preConsultationApplicationService.getDoctorInitialSummaryByVisitCase(200L)` 返回 summary；断言 `status().isOk()` |

---

### PatientApplicationServiceTest

**包路径**：`com.neusoft.cloudclinic.patient.application`  
**测试风格**：`@ExtendWith(MockitoExtension.class)` + `@Mock`  
**Mock**：`PatientProfileRepository`、`PreConsultationSessionRepository`、`OutboxEventRepository`、`ObjectMapper`  
**被测实例**：`new PatientApplicationService(patientProfileRepository, sessionRepository, new PatientOutboxEventPublisher(outboxEventRepository, objectMapper))`

**说明**：`PatientOutboxEventPublisher` 是包私有类，内部依赖 `OutboxEventRepository` 和 `ObjectMapper`。测试类在同一包内可以访问。通过 mock `OutboxEventRepository` 和 `ObjectMapper` 并构造真实 `PatientOutboxEventPublisher` 实例，verify `outboxEventRepository.save(any())` 即可确认 outbox 事件写入，比直接 mock 包私有类更稳健。mock `objectMapper.writeValueAsString(any())` 返回 `"{}"` 以避免序列化异常。

| 方法签名 | 行为 |
|---------|------|
| `void registerCreatesUnboundProfile()` | 调用 `register(new PatientRegisterRequest("张三", "13800000001", Gender.MALE, null, null, null, null, null, null))`；mock `existsByPhone` 返回 false；mock `save` 返回带 id=1L、version=0L 的 profile；断言返回 `PatientRegisterResponse` 的 `accountBindingStatus == UNBOUND`、`bindingFailureReason == null` |
| `void registerRejectsDuplicatePhone()` | mock `existsByPhone("13800000001")` 返回 true；断言 `assertThatThrownBy(() -> service.register(request)).isInstanceOf(BusinessException.class).extracting("errorCode").isEqualTo(ErrorCode.STATE_CONFLICT)` |
| `void registerRejectsDuplicateIdDocument()` | mock `existsByPhone` 返回 false；mock `existsByIdDocumentTypeAndIdDocumentNo(ID_CARD, "110101199001011234")` 返回 true；断言抛 `STATE_CONFLICT` |
| `void registerDoesNotIncludePasswordInDTO()` | 构造 `PatientRegisterRequest` 不含 password 字段（record 无此字段）；验证 mock `save` 的 `PatientProfile` 参数无 password 相关属性设置；验证 `outboxEventRepository.save(any())` 被调用 |
| `void registerPublishesOutboxEvent()` | mock 正常注册路径；mock `save` 返回带 id=1L、version=0L 的 profile（明确设置 version=0L，因为 JPA `@Version` 在持久化前为 null，`PatientOutboxEventPublisher.publish` 内部将 null 转为 0）；verify `outboxEventRepository.save(argThat(event -> event.getEventType().equals("PatientRegistered") && event.getAggregateType().equals("PatientProfile") && "patient.registered".equals(event.getRoutingKey())))` 被调用 |
| `void getProfileReturnsCurrentPatientProfile()` | mock `findById(100L)` 返回完整 profile；调用 `getProfile(TEST_USER)`；断言返回 `PatientProfileResponse` 的 `patientId == 100L` |
| `void getProfileRejectsMissingPatientId()` | 调用 `getProfile(new CurrentUserInfo(1L, "PATIENT", Set.of("PATIENT"), null, null, null, null, "default", 0L, 0L))`；断言抛 `AUTH_REQUIRED` |
| `void updateProfileSucceedsWithMatchingVersion()` | mock `findById(100L)` 返回 version=1 的 profile；mock `findByPhone` 返回 `Optional.empty()`；调用 `updateProfile(TEST_USER, new PatientProfileUpdateRequest("李四", null, null, "13800000001", null, null, null, null, null, null, 1L))`；断言返回更新后的 profile |
| `void updateProfileRejectsVersionMismatch()` | mock `findById(100L)` 返回 version=2 的 profile；调用 `updateProfile(TEST_USER, new PatientProfileUpdateRequest("李四", null, null, "13800000001", null, null, null, null, null, null, 1L))`；断言抛 `STATE_CONFLICT` |
| `void getInfoReturnsPatientInfoWithPreConsultationHint()` | mock `findById(100L)` 返回 profile；mock `findFirstByPatientIdOrderByCreatedAtDesc(100L)` 返回 `Optional.of(session)`；调用 `getInfo(TEST_USER)`；断言返回 `PatientInfoResponse` 的 `recentPreConsultation` 非空 |
| `void getInfoDoesNotReturnAuthData()` | 调用 `getInfo(TEST_USER)`；断言返回的 `PatientInfoResponse` 不包含 `accessToken`、`refreshToken`、`activeRole`、`permissionsVersion` 字段（record 定义无此字段） |
| `void getInfoRejectsMissingPatientId()` | 调用 `getInfo(currentUserWithoutPatientId)`；断言抛 `AUTH_REQUIRED` |

**辅助常量**：
```java
private static final CurrentUserInfo TEST_USER = new CurrentUserInfo(
        1L, "PATIENT", Set.of("PATIENT"), 100L, null, null, null, "default", 0L, 0L);
```

---

### PatientLoginApplicationServiceTest

**包路径**：`com.neusoft.cloudclinic.patient.application`  
**测试风格**：`@ExtendWith(MockitoExtension.class)` + `@Mock`  
**Mock**：`PatientProfileRepository`、`AuthServiceClient`  
**被测实例**：`new PatientLoginApplicationService(patientProfileRepository, authServiceClient)`

| 方法签名 | 行为 |
|---------|------|
| `void loginSucceedsForBoundPatient()` | mock `findByPhone("13800000001")` 返回 BOUND+ACTIVE+authUsername="patient_user"的 profile；mock `authServiceClient.loginPatient(any(), any())` 返回 `AuthLoginResponse("access","refresh","Bearer",3600,"PATIENT",Set.of("PATIENT"),0,0)`；调用 `login(new PatientLoginRequest("13800000001", "pass"))`；断言返回 `PatientLoginResponse` 的 `accessToken=="access"`、`patientId==100L`、`activeRole=="PATIENT"` |
| `void loginUsesAuthUsernameNotPhone()` | mock profile 的 `authUsername="patient_user"`；verify `authServiceClient.loginPatient(argThat(req -> req.authUsername().equals("patient_user")), any())`；验证请求体使用 `authUsername` 而非手机号 |
| `void loginRejectsNonexistentPhone()` | mock `findByPhone("13800009999")` 返回 `Optional.empty()`；断言抛 `AUTH_REQUIRED` |
| `void loginRejectsDisabledPatient()` | mock profile 的 `status=DISABLED`；断言抛 `STATE_CONFLICT` |
| `void loginRejectsUnboundPatient()` | mock profile 的 `accountBindingStatus=UNBOUND`；断言抛 `STATE_CONFLICT`，异常 message 含 "尚未绑定账号" |
| `void loginRejectsNullAuthAccountId()` | mock profile 的 `authAccountId=null`、`accountBindingStatus=BOUND`；断言抛 `STATE_CONFLICT` |
| `void loginRejectsBlankAuthUsername()` | mock profile 的 `authUsername=""`、`accountBindingStatus=BOUND`、`authAccountId=1L`；断言抛 `STATE_CONFLICT` |
| `void loginReturnsTokensExactlyFromAuthClient()` | mock `authServiceClient.loginPatient(any(), any())` 返回 `AuthLoginResponse("access-token-x","refresh-token-y","Bearer",3600,"PATIENT",Set.of("PATIENT"),1,2)`；调用 `login(request)`；断言返回的 `PatientLoginResponse` 的 `accessToken=="access-token-x"`、`refreshToken=="refresh-token-y"`、`tokenType=="Bearer"`、`expiresIn==3600`、`activeRole=="PATIENT"`、`permissionsVersion==1`、`tokenVersion==2`，各字段值完全来自 `authServiceClient.loginPatient(...)` 的返回值，不经过任何本地变换 |
| `void loginPassesPatientIdToAuthClient()` | verify `authServiceClient.loginPatient(argThat(req -> req.patientId().equals(100L)), any())` |

---

### PreConsultationApplicationServiceTest

**包路径**：`com.neusoft.cloudclinic.patient.application`  
**测试风格**：`@ExtendWith(MockitoExtension.class)` + `@Mock`  
**Mock**：`PatientProfileRepository`、`PreConsultationSessionRepository`、`PreConsultationMessageRepository`、`TriageResultRepository`、`PreConsultationBindingRepository`、`CatalogClient`、`PreConsultationAiClient`、`ObjectMapper`、`OutboxEventRepository`  
**被测实例**：`new PreConsultationApplicationService(patientProfileRepository, sessionRepository, messageRepository, triageResultRepository, bindingRepository, catalogClient, aiClient, objectMapper, new PatientOutboxEventPublisher(outboxEventRepository, objectMapper))`

**说明**：与 `PatientApplicationServiceTest` 相同策略，通过 mock `OutboxEventRepository` + `ObjectMapper` 构造真实 `PatientOutboxEventPublisher`。mock `objectMapper.writeValueAsString(any())` 返回 `"{}"`。

| 方法签名 | 行为 |
|---------|------|
| `void createSessionCreatesAndPublishesEvent()` | mock `requirePatient` 路径（findById 返回 profile）；mock `sessionRepository.save` 返回带 id 的 session；调用 `createSession(TEST_USER, new CreatePreConsultationSessionRequest("头痛", null, null, null))`；断言返回 `PreConsultationSessionResponse` 的 `status==CREATED` 或 `COLLECTING`；verify `outboxEventRepository.save(argThat(event -> "PatientPreConsultationCreated".equals(event.getEventType())))` |
| `void appendMessageTransitionsStatusToAiChatRunning()` | mock `findById` 返回 status=COLLECTING 的 session；mock `countBySessionId` 返回 1；mock `aiClient.askFollowUp(any())` 返回 `AiFollowUpResponse("追问", "summary", "mock-ai-1", "rag", "v1", AiCallStatus.DEGRADED, "degraded")`；调用 `appendMessage(TEST_USER, 1L, new AppendPreConsultationMessageRequest("持续三天"))`；断言 session 的 status 变为 `DEGRADED_COMPLETED` |
| `void appendMessageTransitionsToTriageReadyOnSuccess()` | mock `aiClient.askFollowUp(any())` 返回 `AiFollowUpResponse` 的 `aiCallStatus=SUCCEEDED`；断言 session status 变为 `TRIAGE_READY` |
| `void appendMessageRejectsClosedSession()` | mock session 的 `status=CLOSED`；断言抛 `STATE_CONFLICT` |
| `void getSessionReturnsOwnedSession()` | mock profile 和 session 的 patientId 匹配；调用 `getSession(TEST_USER, 1L)`；断言返回非空 |
| `void triagePersistsResultAndPublishesEvent()` | mock session + profile + `aiClient.triage(any())` 返回 `AiTriageResponse(1L, "全科", List.of(...), "reason", TriageUrgency.MEDIUM, "门诊", "summary", "mock-ai-1", "rag", "v1", AiCallStatus.DEGRADED, "degraded")`；mock `triageResultRepository.save` 返回带 id 的 result；调用 `triage(TEST_USER, 1L)`；断言返回 `TriageResultResponse` 的 `departmentName=="全科"`、`aiCallStatus==DEGRADED`；verify `outboxEventRepository.save(argThat(event -> "PatientTriageCompleted".equals(event.getEventType())))` |
| `void triageSuccessSetsTriageCompleted()` | mock `aiClient.triage(any())` 返回 `aiCallStatus=SUCCEEDED`；断言 session status 变为 `TRIAGE_COMPLETED` |
| `void triageDegradedSetsDegradedCompleted()` | mock `aiClient.triage(any())` 返回 `aiCallStatus=DEGRADED`；断言 session status 变为 `DEGRADED_COMPLETED` |
| `void compatConsultWithJwtCreatesSessionAndTriages()` | mock `findById` 返回 session；mock `triage` 路径（需要 mock profile、aiClient、catalogClient 等）；调用 `compatConsult(TEST_USER, new TriageConsultRequest(null, "发热", "咳嗽", null, null))`；断言返回 `TriageResultResponse` |
| `void compatConsultWithoutJwtCreatesAnonymousSession()` | 调用 `compatConsult(null, new TriageConsultRequest(null, "发热", null, null, null))`；mock `sessionRepository.save` 返回临时 session；mock `aiClient.triage(any())`；断言 session 的 `patientId==null` |
| `void bindRegistrationUpdatesSessionAndPublishesEvent()` | mock `findById(1L)` 返回 session；mock `bindingRepository.save` 返回 binding；调用 `bindRegistration(new BindPreConsultationRequest(1L, 100L, null), "registration-service")`；断言 session `registrationId==100L`、`status==BOUND_REGISTRATION`；verify `outboxEventRepository.save(argThat(event -> "PatientPreConsultationBound".equals(event.getEventType())))` |
| `void bindRegistrationRejectsNullRegistrationId()` | 调用 `bindRegistration(new BindPreConsultationRequest(1L, null, null), "registration-service")`；断言抛 `VALIDATION_FAILED` |
| `void bindVisitUpdatesSessionAndPublishesEvent()` | 同上模式，验证 `visitCaseId`、`status==BOUND_VISIT` |
| `void bindVisitRejectsNullVisitCaseId()` | 调用 `bindVisit(new BindPreConsultationRequest(1L, null, null), "outpatient-service")`；断言抛 `VALIDATION_FAILED` |
| `void getDoctorInitialSummaryByRegistrationReturnsSummary()` | mock `sessionRepository.findByRegistrationId(100L)` 返回 session；调用 `getDoctorInitialSummaryByRegistration(100L)`；断言返回 `InternalDoctorInitialSummaryResponse` 的 `sessionId` 匹配 |
| `void getDoctorInitialSummaryByRegistrationRejectsNotFound()` | mock `findByRegistrationId(999L)` 返回 `Optional.empty()`；断言抛 `NOT_FOUND` |
| `void getDoctorInitialSummaryByVisitCaseReturnsSummary()` | 同上模式 |
| `void compatConsultSessionIdNonEmptyValidation()` | 调用 `compatConsult(TEST_USER, new TriageConsultRequest(999L, "发热", null, null, null))`；mock `findById(999L)` 返回 `Optional.empty()`；断言抛 `NOT_FOUND` |

---

### AuthServiceClientTest

**包路径**：`com.neusoft.cloudclinic.patient.infrastructure.auth`  
**测试风格**：`@ExtendWith(MockitoExtension.class)` + `@Mock`  
**Mock**：`RestClient`（`authRestClient`）、`ServiceTokenProvider`、`ObjectMapper`  
**被测实例**：`new AuthServiceClient(authRestClient, serviceTokenProvider, objectMapper)`

**RestClient 链式调用 Mock 模式**：

`AuthServiceClient.loginPatient` 使用 `authRestClient.post().uri(...).header(...).header(...).body(...).retrieve().body(JsonNode.class)` 链式调用。Mock 模式如下：

```java
// 1. Mock 链式调用中间对象
RestClient.RequestBodyUriSpec uriSpec = mock(RestClient.RequestBodyUriSpec.class);
RestClient.RequestBodySpec bodySpec = mock(RestClient.RequestBodySpec.class);
RestClient.RequestHeadersSpec<?> headersSpec = mock(RestClient.RequestHeadersSpec.class);
RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

// 2. 设置链式调用返回
when(authRestClient.post()).thenReturn(uriSpec);
when(uriSpec.uri("/api/auth/internal/patient/login")).thenReturn(bodySpec);
when(bodySpec.header(eq(HttpHeaders.AUTHORIZATION), anyString())).thenReturn(bodySpec);
when(bodySpec.header(eq(SecurityConstants.X_TRACE_ID), anyString())).thenReturn(bodySpec);
when(bodySpec.body(any(AuthServiceClient.AuthLoginRequest.class))).thenReturn(headersSpec);
when(headersSpec.retrieve()).thenReturn(responseSpec);

// 3. Mock 响应
JsonNode responseNode = objectMapper.readTree("{\"code\":\"SUCCESS\",\"data\":{\"accessToken\":\"access\",...}}");
when(responseSpec.body(JsonNode.class)).thenReturn(responseNode);
```

| 方法签名 | 行为 |
|---------|------|
| `void loginPatientSendsCorrectRequestBody()` | mock `serviceTokenProvider.generateToken("patient-service", "auth-service", "auth.patient.login", any(), any())` 返回 `"svc-token"`；mock RestClient 链式调用返回 `{"code":"SUCCESS","data":{"accessToken":"access","refreshToken":"refresh","tokenType":"Bearer","expiresIn":3600,"activeRole":"PATIENT","roles":["PATIENT"],"permissionsVersion":0,"tokenVersion":0}}`；调用 `loginPatient(new AuthLoginRequest("patient_user", "pass", 100L), "trace-123")`；verify `bodySpec.body(argThat(req -> ((AuthLoginRequest)req).authUsername().equals("patient_user") && ((AuthLoginRequest)req).password().equals("pass") && ((AuthLoginRequest)req).patientId().equals(100L)))` |
| `void loginPatientCallsCorrectUrl()` | verify `uriSpec.uri("/api/auth/internal/patient/login")` 被调用 |
| `void loginPatientIncludesServiceTokenHeader()` | verify `bodySpec.header(HttpHeaders.AUTHORIZATION, "Bearer svc-token")` 被调用 |
| `void loginPatientIncludesTraceIdHeader()` | verify `bodySpec.header(SecurityConstants.X_TRACE_ID, "trace-123")` 被调用 |
| `void loginPatientServiceTokenAuthFailureMapsToServiceAuthRequired()` | mock RestClient `retrieve().body(JsonNode.class)` 抛 `RestClientResponseException` with statusCode=401 and body=`{"code":"SERVICE_AUTH_REQUIRED"}`；mock `objectMapper.readTree(...)` 返回含 `SERVICE_AUTH_REQUIRED` 的 JsonNode；断言抛 `BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)` |
| `void loginPatientUserAuthFailureMapsToAuthRequired()` | mock RestClient 抛 `RestClientResponseException` with statusCode=401 and body=`{"code":"AUTH_REQUIRED"}`；断言抛 `BusinessException(ErrorCode.AUTH_REQUIRED)` |
| `void loginPatientStateConflictMapsToStateConflict()` | mock RestClient 抛 `RestClientResponseException` with body=`{"code":"STATE_CONFLICT"}`；断言抛 `BusinessException(ErrorCode.STATE_CONFLICT)` |
| `void loginPatient5xxMapsToDownstreamUnavailable()` | mock RestClient 抛 `RestClientResponseException` with statusCode=500 and body=`{"code":"INTERNAL_ERROR"}`；断言抛 `BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE)` |
| `void loginPatientNetworkErrorMapsToDownstreamUnavailable()` | mock RestClient 抛 `RestClientException("connection refused")`；断言抛 `BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE)` |
| `void loginPatientReturnsExactlyParsedAuthResponse()` | mock RestClient 链式调用返回包含完整字段的 JSON `{"code":"SUCCESS","data":{"accessToken":"access-x","refreshToken":"refresh-y","tokenType":"Bearer","expiresIn":3600,"activeRole":"PATIENT","roles":["PATIENT"],"permissionsVersion":3,"tokenVersion":5}}`；调用 `loginPatient(request, traceId)`；断言返回的 `AuthLoginResponse` 的 `accessToken=="access-x"`、`refreshToken=="refresh-y"`、`tokenType=="Bearer"`、`expiresIn==3600`、`activeRole=="PATIENT"`、`roles==Set.of("PATIENT")`、`permissionsVersion==3`、`tokenVersion==5`——所有字段完全来自 `objectMapper.convertValue(response.get("data"), AuthLoginResponse.class)` 解析，不经过任何本地变换 |

---

### CatalogClientTest

**包路径**：`com.neusoft.cloudclinic.patient.infrastructure.catalog`  
**测试风格**：`@ExtendWith(MockitoExtension.class)` + `@Mock`  
**Mock**：`RestClient`（`catalogRestClient`）、`CatalogClientProperties`、`ObjectMapper`  
**被测实例**：`new CatalogClient(catalogRestClient, properties, objectMapper)`

**RestClient 链式调用 Mock 模式**：

`CatalogClient.fetchList` 使用 `restClient.get().uri(path).header("X-Trace-Id", ...).retrieve().body(String.class)` 链式调用。Mock 模式如下：

```java
// 1. Mock 链式调用中间对象
RestClient.RequestHeadersUriSpec<?> uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
RestClient.RequestHeadersSpec<?> headersSpec = mock(RestClient.RequestHeadersSpec.class);
RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

// 2. 设置链式调用返回
when(catalogRestClient.get()).thenReturn(uriSpec);
when(uriSpec.uri(anyString())).thenReturn(headersSpec);
when(headersSpec.header(eq("X-Trace-Id"), anyString())).thenReturn(headersSpec);
when(headersSpec.retrieve()).thenReturn(responseSpec);

// 3. Mock 响应（body 类型为 String.class）
when(responseSpec.body(String.class)).thenReturn(jsonResponseBody);
```

**注意**：`CatalogClient` 内部使用 `objectMapper.readTree(response)` + `objectMapper.readerForListOf(type).readValue(listNode)` 解析响应，所以被测实例的 `ObjectMapper` 必须是真实的（`new ObjectMapper()`），不能 mock。

| 方法签名 | 行为 |
|---------|------|
| `void listDepartmentsParsesDataArray()` | mock RestClient 返回 `{"code":"SUCCESS","data":[{"departmentId":1,"name":"内科","description":"内科","triageKeywords":"发热"}]}`；调用 `listDepartments(null)`；断言返回 list size=1、第一个元素的 `name=="内科"` |
| `void listDepartmentsParsesRecordsWrapper()` | mock RestClient 返回 `{"code":"SUCCESS","data":{"records":[{"departmentId":1,"name":"内科","description":"内科","triageKeywords":"发热"}]}}`；断言返回 list size=1 |
| `void listDepartmentsParsesContentWrapper()` | mock body 使用 `content` 包装；断言解析成功 |
| `void listDepartmentsParsesItemsWrapper()` | mock body 使用 `items` 包装；断言解析成功 |
| `void listDepartmentsParsesListWrapper()` | mock body 使用 `list` 包装；断言解析成功 |
| `void listDepartmentsReturnsEmptyOnException()` | mock RestClient 抛 `RestClientException`；调用 `listDepartments(null)`；断言返回空列表 |
| `void listDepartmentsReturnsEmptyOnNullResponse()` | mock RestClient 返回 null body；断言返回空列表 |
| `void listDoctorsParsesDataArray()` | 同 listDepartments 模式，使用 doctor 数据 |
| `void listDoctorsReturnsEmptyOnException()` | 同上 |

---

### MockDegradedPreConsultationAiClientTest

**包路径**：`com.neusoft.cloudclinic.patient.infrastructure.ai`  
**测试风格**：直接构造 `new MockDegradedPreConsultationAiClient()`  
**被测实例**：`MockDegradedPreConsultationAiClient client = new MockDegradedPreConsultationAiClient()`

| 方法签名 | 行为 |
|---------|------|
| `void askFollowUpReturnsStableAiRecordIdPrefix()` | 调用 `client.askFollowUp(new AiFollowUpRequest(1L, 100L, "v1", List.of()))`；断言 `aiRecordId` 以 `"mock-ai-"` 开头 |
| `void askFollowUpReturnsDegradedStatus()` | 断言 `aiCallStatus == AiCallStatus.DEGRADED` |
| `void askFollowUpReturnsConversationSummary()` | 断言 `conversationSummary` 非空 |
| `void triageReturnsStableAiRecordIdPrefix()` | 调用 `client.triage(new AiTriageRequest(1L, 100L, "头痛", null, null, null, List.of(), List.of(), List.of()))`；断言 `aiRecordId` 以 `"mock-ai-"` 开头 |
| `void triageReturnsDegradedStatus()` | 断言 `aiCallStatus == AiCallStatus.DEGRADED` |
| `void triageReturnsRecommendedDepartment()` | 断言 `departmentName == "全科门诊"` |
| `void triageReturnsRecommendedDoctorSnapshot()` | 断言 `recommendedDoctors` list size=1，`doctorName=="张医生"` |
| `void triageReturnsDegradedReason()` | 断言 `degradedReason` 非空 |
| `void triageInfersEmergencyUrgency()` | 使用 `chiefComplaint="胸痛"` 调用 triage；断言 `urgency == TriageUrgency.EMERGENCY` |
| `void triageInfersHighUrgency()` | 使用 `chiefComplaint="高热"` 调用 triage；断言 `urgency == TriageUrgency.HIGH` |
| `void triageInfersMediumUrgency()` | 使用 `chiefComplaint="发热"` 调用 triage；断言 `urgency == TriageUrgency.MEDIUM` |
| `void triageInfersLowUrgency()` | 使用 `chiefComplaint="头痛"` 调用 triage；断言 `urgency == TriageUrgency.LOW` |

---

### PatientJwtAuthenticationFilterTest

**包路径**：`com.neusoft.cloudclinic.patient.security`  
**测试风格**：直接构造被测实例，参考 `AuthJwtAuthenticationFilterTest` 模式  
**被测实例**：`new PatientJwtAuthenticationFilter(jwtTokenProvider, objectMapper)`  
**objectMapper**：`new ObjectMapper().registerModule(new JavaTimeModule())`

**说明**：`shouldNotFilter` 是 `protected` 方法，不同包的测试类无法直接调用。通过 `doFilter` 间接验证：若 `shouldNotFilter` 返回 true，filter 直接调用 `filterChain.doFilter` 而不解析 JWT；若返回 false，filter 会尝试解析 JWT。`POST /api/triage/consult` 的匿名放行行为已由 `triageConsultAllowsAnonymousWithoutToken` 覆盖，无需单独测试 `shouldNotFilter` 返回值。

| 方法签名 | 行为 |
|---------|------|
| `void shouldNotFilterSkipsRegister()` | 构造 `MockHttpServletRequest("POST", "/api/patient/register")`；调用 `filter.doFilter(request, response, filterChain)`；断言 filter chain 被执行（verify `filterChain.doFilter` 被调用）、不调用 `jwtTokenProvider` |
| `void shouldNotFilterSkipsLogin()` | 同上，路径 `/api/patient/login` |
| `void shouldNotFilterSkipsInternalPatient()` | 同上，路径 `/api/internal/patient/pre-consultations/bind-registration` |
| `void shouldNotFilterSkipsSwagger()` | 同上，路径 `/swagger-ui.html`、`/v3/api-docs/...`、`/doc.html`、`/webjars/...`、`/knife4j/...` |
| `void shouldNotFilterSkipsHealth()` | 同上，路径 `/actuator/health` |
| `void triageConsultAllowsAnonymousWithoutToken()` | 构造 POST `/api/triage/consult` 请求，无 Authorization header；调用 `filter.doFilter(request, response, filterChain)`；断言 filter chain 继续执行（不返回 401），且不调用 `jwtTokenProvider.parseClaims` |
| `void validJwtWritesCurrentUserHolderAndSecurityContext()` | 构造 GET `/api/patient/info` 请求，header `Authorization: Bearer valid-token`；mock `jwtTokenProvider.parseClaims("valid-token")` 返回 claims；mock 各 get 方法返回 CurrentUserInfo 字段值；在 filter chain 中断言 `CurrentUserHolder.get().getAccountId()==1L`、`SecurityContextHolder.getContext().getAuthentication() instanceof PatientAuthenticationToken` |
| `void invalidTokenReturns401AuthRequired()` | 构造请求，header `Authorization: Bearer invalid`；mock `jwtTokenProvider.parseClaims("invalid")` 抛 `JwtException`；断言 response status 为 AUTH_REQUIRED 对应的 HTTP 状态码、body 含 `"AUTH_REQUIRED"` |
| `void expiredTokenReturnsTokenExpired()` | 构造请求，mock `parseClaims` 抛 `ExpiredJwtException`；断言 response status 和 body 含 `"TOKEN_EXPIRED"` |

---

### ServiceTokenGuardTest

**包路径**：`com.neusoft.cloudclinic.patient.security`  
**测试风格**：`@ExtendWith(MockitoExtension.class)` + `@Mock`  
**Mock**：`ServiceTokenProvider`  
**被测实例**：`new ServiceTokenGuard(serviceTokenProvider)`

| 方法签名 | 行为 |
|---------|------|
| `void missingAuthorizationThrowsServiceAuthRequired()` | 调用 `requireScope(null, "patient.preconsultation.bind")`；断言抛 `BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)` |
| `void blankAuthorizationThrowsServiceAuthRequired()` | 调用 `requireScope("  ", "patient.preconsultation.bind")`；同上 |
| `void nonBearerAuthorizationThrowsServiceAuthRequired()` | 调用 `requireScope("Basic abc", "patient.preconsultation.bind")`；同上 |
| `void blankTokenThrowsServiceAuthRequired()` | 调用 `requireScope("Bearer  ", "patient.preconsultation.bind")`；同上 |
| `void validTokenWithCorrectScopeReturnsClaims()` | mock `serviceTokenProvider.parseAndValidate("token", "patient-service")` 返回 `Jws<Claims>`；mock `serviceTokenProvider.validateScope(...)` 无异常；调用 `requireScope("Bearer token", "patient.preconsultation.bind")`；断言返回非空 Claims |
| `void invalidTokenThrowsServiceAuthRequired()` | mock `parseAndValidate` 抛异常；断言抛 `SERVICE_AUTH_REQUIRED` |
| `void scopeMismatchThrowsServiceScopeDenied()` | mock `parseAndValidate` 返回有效 Jws；mock `validateScope` 抛异常（如 `BusinessException(ErrorCode.SERVICE_SCOPE_DENIED)`）；断言抛出对应异常 |

**注意**：`ServiceTokenGuard` 调用 `serviceTokenProvider.parseAndValidate(token, "patient-service")`，校验 audience 为 `patient-service`。若 `validateScope` 内部抛 `SERVICE_SCOPE_DENIED`，guard 会传播该异常。

---

### CurrentUserHolderCleanupFilterTest

**包路径**：`com.neusoft.cloudclinic.patient.security`  
**测试风格**：直接构造 `new CurrentUserHolderCleanupFilter()`

| 方法签名 | 行为 |
|---------|------|
| `void cleanupClearsCurrentUserHolderAfterNormalProcessing()` | 设置 `CurrentUserHolder.set(TEST_USER)`；构造 filter；调用 `doFilter`，在 filter chain 中断言 `CurrentUserHolder.get()` 非空；doFilter 返回后断言 `CurrentUserHolder.get() == null` |
| `void cleanupClearsSecurityContextHolderAfterNormalProcessing()` | 设置 `SecurityContextHolder.getContext().setAuthentication(token)`；doFilter 后断言 `SecurityContextHolder.getContext().getAuthentication() == null` |
| `void cleanupClearsEvenWhenFilterChainThrows()` | 构造抛 `RuntimeException` 的 filter chain；使用 `assertThatThrownBy(() -> filter.doFilter(...))`；断言异常传播，同时 `CurrentUserHolder.get() == null` 和 `SecurityContextHolder.getContext().getAuthentication() == null` |

---

### JsonAuthenticationEntryPointTest

**包路径**：`com.neusoft.cloudclinic.patient.security`  
**测试风格**：直接构造 `new JsonAuthenticationEntryPoint(objectMapper)`

| 方法签名 | 行为 |
|---------|------|
| `void commenceReturnsAuthRequiredJson()` | 构造 `MockHttpServletRequest` 和 `MockHttpServletResponse`；调用 `entryPoint.commence(request, response, mock(AuthenticationException.class))`；断言 `response.getStatus() == ErrorCode.AUTH_REQUIRED.httpStatus().value()`；断言 response body 含 `"AUTH_REQUIRED"` 且 Content-Type 为 `application/json` |

---

### PatientAuthenticationTokenTest

**包路径**：`com.neusoft.cloudclinic.patient.security`  
**测试风格**：直接构造

| 方法签名 | 行为 |
|---------|------|
| `void constructorSetsPrincipalAndAuthenticated()` | 构造 `new PatientAuthenticationToken(TEST_USER)`；断言 `isAuthenticated() == true`、`getPrincipal() == TEST_USER` |
| `void getCredentialsReturnsEmptyString()` | 断言 `getCredentials()` 返回 `""` |
| `void authoritiesMappedFromRoles()` | 构造 `CurrentUserInfo` 的 `roles=Set.of("PATIENT", "ADMIN")`；断言 `getAuthorities()` 包含 `"ROLE_PATIENT"` 和 `"ROLE_ADMIN"` |
| `void nullRolesYieldsNoAuthorities()` | 构造 `CurrentUserInfo` 的 `roles=null`；断言 `getAuthorities()` 为空或 null |

---

### PatientSecurityConfigTest

**包路径**：`com.neusoft.cloudclinic.patient.config`  
**测试风格**：分两部分

**第一部分：actuator/health 匿名访问测试**

使用 `@WebMvcTest` + `@AutoConfigureMockMvc`（启用 filters）+ `@ContextConfiguration` 显式包含 `PatientSecurityConfig.class`。

```java
@WebMvcTest
@AutoConfigureMockMvc
@ContextConfiguration(classes = {
        PatientSecurityConfig.class,
        PatientJwtAuthenticationFilter.class,
        JsonAuthenticationEntryPoint.class,
        CurrentUserHolderCleanupFilter.class,
        PatientSecurityConfigTest.MockConfig.class
})
```

其中 `MockConfig` 提供 `@Bean JwtTokenProvider`（mock）和 `@Bean ObjectMapper`（`new ObjectMapper()`）。

| 方法签名 | 行为 |
|---------|------|
| `void actuatorHealthAccessibleWithoutAuth()` | GET `/actuator/health`，无 Authorization header；断言 `status().isOk()` 或 `status().isServiceUnavailable()`（不返回 401/403） |

**第二部分：OpenAPI 分组测试**

直接验证 `Knife4jConfig` 的 `@Bean` 方法返回值的 `getGroup()` 是否匹配预期字符串，不使用 `@WebMvcTest`。

```java
@ExtendWith(MockitoExtension.class)
class Knife4jConfigTest {
    private final Knife4jConfig knife4jConfig = new Knife4jConfig();

    @Test
    void patientCompatApiGroup() {
        assertThat(knife4jConfig.patientCompatApi().getGroup()).isEqualTo("患者入口兼容接口");
    }
    // ...
}
```

| 方法签名 | 行为 |
|---------|------|
| `void patientCompatApiGroupMatches()` | 调用 `new Knife4jConfig().patientCompatApi().getGroup()`；断言等于 `"患者入口兼容接口"` |
| `void triageCompatApiGroupMatches()` | 调用 `new Knife4jConfig().triageCompatApi().getGroup()`；断言等于 `"智能分诊兼容接口"` |
| `void patientProfileApiGroupMatches()` | 调用 `new Knife4jConfig().patientProfileApi().getGroup()`；断言等于 `"患者档案与预问诊接口"` |
| `void patientInternalApiGroupMatches()` | 调用 `new Knife4jConfig().patientInternalApi().getGroup()`；断言等于 `"患者内部接口"` |

**文件路径调整**：OpenAPI 分组测试合并到 `PatientSecurityConfigTest.java` 中作为内部测试，或独立为 `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/config/Knife4jConfigTest.java`。推荐独立文件，保持职责单一。

---

## auth-service 测试详细规格

### InternalPatientAuthControllerTest

**包路径**：`com.neusoft.cloudclinic.auth.controller`  
**测试风格**：`@WebMvcTest(InternalPatientAuthController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration`  
**MockBean**：`PatientInternalLoginService`、`ServiceTokenGuard`  
**ContextConfiguration classes**：`InternalPatientAuthController.class`、`GlobalExceptionHandler.class`

**重要**：与 `InternalPatientController` 相同，`@RequestHeader("Authorization")` 默认 `required=true`。缺少 Authorization header 时 Spring MVC 返回 400，Controller 方法和 `ServiceTokenGuard` 不会被调用。缺少 header 的测试应断言 400。`ServiceTokenGuard.requireScope(null, ...)` 的行为由 auth-service 已有的 `ServiceTokenGuardTest` 或 patient-service 的 `ServiceTokenGuardTest` 覆盖。

| 方法签名 | 行为 |
|---------|------|
| `void loginRejectsMissingServiceToken()` | POST `/api/auth/internal/patient/login`，无 Authorization header；断言 `status().isBadRequest()`（Spring MVC 参数绑定失败） |
| `void loginRejectsWrongAudience()` | POST `/api/auth/internal/patient/login`，header `Authorization: Bearer wrong-aud-token`；mock `serviceTokenGuard.requireScope(...)` 抛 `BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)`；断言返回 SERVICE_AUTH_REQUIRED 错误 |
| `void loginRejectsMissingAuthPatientLoginScope()` | 同上模式，scope 不匹配 |
| `void loginSuccessCallsServiceAndReturnsResult()` | POST `/api/auth/internal/patient/login`，header `Authorization: Bearer svc-token`，body=`{"authUsername":"patient_user","password":"pass","patientId":100}`；mock `serviceTokenGuard.requireScope("Bearer svc-token", "auth.patient.login")` 返回 Claims；mock `patientInternalLoginService.login(any())` 返回含 `accessToken` 的 `InternalPatientLoginResponse`；断言 `status().isOk()`、`jsonPath("$.data.accessToken").isNotEmpty()`、`jsonPath("$.data.activeRole").value("PATIENT")` |

---

### PatientInternalLoginServiceTest

**包路径**：`com.neusoft.cloudclinic.auth.application`  
**测试风格**：`@ExtendWith(MockitoExtension.class)` + `@Mock`  
**Mock**：`UserAccountRepository`、`RoleDefinitionRepository`、`RefreshTokenRepository`、`PasswordEncoder`、`JwtTokenProvider`、`JwtProperties`  
**被测实例**：`new PatientInternalLoginService(userAccountRepository, roleDefinitionRepository, refreshTokenRepository, passwordEncoder, jwtTokenProvider, jwtProperties)`

**BeforeEach setup**：
```java
JwtProperties jwtProperties = new JwtProperties();
jwtProperties.setAccessTokenTtlSeconds(1800L);
jwtProperties.setRefreshTokenTtlSeconds(604800L);
service = new PatientInternalLoginService(userAccountRepository, roleDefinitionRepository,
        refreshTokenRepository, passwordEncoder, jwtTokenProvider, jwtProperties);
```

| 方法签名 | 行为 |
|---------|------|
| `void loginSuccessReturnsTokensAndPatientRole()` | mock `findByUsername("patient_user")` 返回 ACTIVE + roles 包含 PATIENT + patientId=100 的 `UserAccount`；mock `passwordEncoder.matches("pass", "hash")` 返回 true；mock `roleDefinitionRepository.findByRoleCode("PATIENT")` 返回 enabled role；mock `refreshTokenRepository.save(any())` 返回参数本身；mock `jwtTokenProvider.generateAccessToken(...)` 返回 `"access-token"`；调用 `service.login(request)` 其中 `request.authUsername="patient_user"`, `request.password="pass"`, `request.patientId=100L`；断言 response 的 `activeRole=="PATIENT"`、`accessToken=="access-token"`、`refreshToken` 非空、`tokenType=="Bearer"` |
| `void loginPasswordMismatchThrowsAuthRequired()` | mock `findByUsername` 返回 account；mock `passwordEncoder.matches` 返回 false；断言抛 `BusinessException(ErrorCode.AUTH_REQUIRED)` |
| `void loginDisabledAccountThrowsStateConflict()` | mock account 的 `accountStatus=DISABLED`；mock `passwordEncoder.matches` 返回 true；断言抛 `STATE_CONFLICT` |
| `void loginNonPatientRoleThrowsForbidden()` | mock account 的 roles 不含 PATIENT、`patientId=null`；断言抛 `FORBIDDEN` |
| `void loginPatientIdMismatchThrowsStateConflict()` | mock account 的 `patientId=200L`，request 的 `patientId=100L`；断言抛 `STATE_CONFLICT` |
| `void loginRoleNotEnabledThrowsStateConflict()` | mock `roleDefinitionRepository.findByRoleCode("PATIENT")` 返回 disabled role 或 empty；断言抛 `STATE_CONFLICT` |
| `void loginReturnsRefreshToken()` | 成功路径断言 response 的 `refreshToken` 非空非空字符串 |
| `void loginReturnsPatientRoleInResponse()` | 成功路径断言 response 的 `activeRole=="PATIENT"` 且 `roles` 包含 `"PATIENT"` |

**辅助方法**：
```java
private UserAccount activePatientAccount() {
    UserAccount account = new UserAccount();
    account.setAccountId(1L);
    account.setUsername("patient_user");
    account.setPasswordHash("hash");
    account.setAccountStatus(AccountStatus.ACTIVE);
    account.setDefaultRole("PATIENT");
    account.setRoles(Set.of("PATIENT"));
    account.setPatientId(100L);
    account.setTenant("default");
    account.setTokenVersion(0L);
    account.setPermissionsVersion(0L);
    return account;
}
```

---

### InternalPatientLoginRequestTest

**包路径**：`com.neusoft.cloudclinic.auth.dto`  
**测试风格**：直接构造 + getter 断言

| 方法签名 | 行为 |
|---------|------|
| `void fieldReadWriteAuthUsername()` | 构造 `InternalPatientLoginRequest req = new InternalPatientLoginRequest()`；`req.setAuthUsername("patient_user")`；断言 `req.getAuthUsername().equals("patient_user")` |
| `void fieldReadWritePassword()` | 同上，password 字段 |
| `void fieldReadWritePatientId()` | 同上，patientId 字段 |
| `void fieldReadWriteTraceId()` | 同上，traceId 字段 |
| `void defaultValuesAreNull()` | 构造空对象；断言所有 getter 返回 null |

---

### InternalPatientLoginResponseTest

**包路径**：`com.neusoft.cloudclinic.auth.dto`  
**测试风格**：直接构造 + getter 断言

| 方法签名 | 行为 |
|---------|------|
| `void fieldReadWriteAccessToken()` | 构造 + setAccessToken + getter 断言 |
| `void fieldReadWriteRefreshToken()` | 同上 |
| `void fieldReadWriteTokenType()` | 同上 |
| `void fieldReadWriteExpiresIn()` | 同上 |
| `void fieldReadWriteActiveRole()` | 同上 |
| `void fieldReadWriteRoles()` | 同上 |
| `void fieldReadWritePermissionsVersion()` | 同上 |
| `void fieldReadWriteTokenVersion()` | 同上 |

---

## 错误处理

与 `detail_v7.md` 完全一致，测试中使用以下 ErrorCode 枚举值断言：

- `AUTH_REQUIRED` — 用户认证失败、缺少 JWT、患者不存在
- `TOKEN_EXPIRED` — JWT 过期
- `SERVICE_AUTH_REQUIRED` — service token 缺失、过期、audience 不匹配
- `SERVICE_SCOPE_DENIED` — service token scope 不匹配
- `STATE_CONFLICT` — 重复手机号/证件、版本冲突、DISABLED 状态、绑定状态不允许
- `VALIDATION_FAILED` — 参数校验失败（@Valid 触发）
- `NOT_FOUND` — 实体不存在
- `FORBIDDEN` — 非患者角色、非本人会话
- `DOWNSTREAM_UNAVAILABLE` — 下游 5xx/超时/网络异常

## 行为契约

- 测试代码是本轮唯一交付物，coder 必须创建 `src/test/java` 目录和所有测试文件
- 测试文件路径必须精确匹配"文件规划"表中的路径
- 测试方法签名必须精确匹配上述各表中的方法签名
- 测试必须通过 `mvn -pl patient-service,auth-service -am test -DskipITs`
- 不改动任何 `src/main/java` 下的生产代码
- Controller 测试使用 `@WebMvcTest` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration` + 内部 `CurrentUserResolverConfig` 模式
- Application service 测试使用 `@ExtendWith(MockitoExtension.class)` + `@Mock` + 直接构造被测实例模式
- `PatientOutboxEventPublisher` 通过 mock `OutboxEventRepository` + `ObjectMapper` 并构造真实实例来测试，verify `outboxEventRepository.save(...)` 确认 outbox 事件写入
- `@RequestHeader("Authorization")` 默认 `required=true`，缺少 header 时 Spring MVC 返回 400（参数绑定失败），Controller 方法和 ServiceTokenGuard 不会被调用；缺少 header 的测试断言 400，`requireScope(null, ...)` 行为由 `ServiceTokenGuardTest` 覆盖
- Security 组件测试使用直接构造被测实例 + `MockHttpServletRequest`/`MockHttpServletResponse` 模式
- `PatientJwtAuthenticationFilter.shouldNotFilter` 是 `protected` 方法，通过 `doFilter` 间接验证，不单独测试返回值
- `PatientSecurityConfigTest` 分两部分：actuator/health 使用 `@WebMvcTest` + 显式 `@ContextConfiguration` 包含 `PatientSecurityConfig.class`；OpenAPI 分组使用直接构造 `Knife4jConfig` 实例验证 `getGroup()` 返回值
- `AuthServiceClientTest` 的 `loginPatientDoesNotCreateToken` / `loginPatientDoesNotSavePassword` 改为验证返回值完全来自下游响应解析（`loginPatientReturnsExactlyParsedAuthResponse`）

## 依赖关系

- 测试依赖生产代码中的所有 controller、service、infrastructure client、security 组件、config 和 domain/dto 类
- 测试依赖 `common-lib-core` 提供的 `Result`、`ErrorCode`、`BusinessException`、`JwtTokenProvider`、`ServiceTokenProvider`、`CurrentUserInfo`、`CurrentUserHolder`、`@CurrentUser`、`GlobalExceptionHandler`
- 测试依赖 `common-lib` 提供的 `BaseEntity`、`OutboxEvent`、`OutboxEventRepository`
- 测试依赖 `spring-boot-starter-test`（JUnit 5 + Mockito + AssertJ）、`spring-security-test`
- auth-service 测试依赖 `auth-service` 已有的 `ServiceTokenGuard`（`com.neusoft.cloudclinic.auth.application.ServiceTokenGuard`，校验 audience=`auth-service`）

## 修订说明（v7_fix r1）

| 审查意见 | 修改措施 |
|---------|---------|
| PatientApplicationServiceTest / PreConsultationApplicationServiceTest 中 `PatientOutboxEventPublisher` 是包私有类，直接 `@Mock` 不够稳健 | 改为 mock `OutboxEventRepository` + `ObjectMapper` 并构造真实 `PatientOutboxEventPublisher` 实例；verify `outboxEventRepository.save(argThat(...))` 确认 outbox 事件写入。Mock 列表和被测实例构造参数相应调整 |
| PatientApplicationServiceTest `registerPublishesOutboxEvent` 的 verify 签名与生产代码不匹配，`profile.getVersion()` 在 save 后可能为 null | 明确 mock `save` 返回的 profile 的 `version=0L`；verify 改为使用 `outboxEventRepository.save(argThat(event -> "PatientRegistered".equals(event.getEventType()) && "PatientProfile".equals(event.getAggregateType()) && "patient.registered".equals(event.getRoutingKey())))` |
| InternalPatientControllerTest 中 `@RequestHeader("Authorization")` 默认 `required=true`，缺少 header 时 Spring MVC 返回 400，ServiceTokenGuard 不会被调用 | 修改 `bindRegistrationRejectsMissingServiceToken` 测试预期：缺少 Authorization header 时断言 `status().isBadRequest()`（参数绑定失败），而非 SERVICE_AUTH_REQUIRED；`ServiceTokenGuard.requireScope(null, ...)` 行为由 `ServiceTokenGuardTest` 独立覆盖 |
| CatalogClientTest 缺少 RestClient 链式调用 mock 指导 | 补充完整的 RestClient 链式调用 Mock 模式说明，包括 `RequestHeadersUriSpec`、`RequestHeadersSpec`、`ResponseSpec` 的 mock 设置；同时明确 `CatalogClient` 内部使用 `objectMapper.readTree` + `readerForListOf` 解析，被测实例的 `ObjectMapper` 必须是真实的 |
| PatientSecurityConfigTest 实现方案不可行，`@WebMvcTest` 不会自动加载 `PatientSecurityConfig` 和 `Knife4jConfig` | actuator/health 测试改为 `@WebMvcTest` + `@ContextConfiguration` 显式包含 `PatientSecurityConfig.class` + mock `JwtTokenProvider` 和 `ObjectMapper`；OpenAPI 分组测试改为直接构造 `Knife4jConfig` 实例验证 `getGroup()` 返回值，不使用 `@WebMvcTest` |
| TriageCompatControllerTest `consultWithJwtBindsCurrentUser` 的 verify 方式不够精确 | 改为 `verify preConsultationApplicationService.compatConsult(eq(TEST_USER), any())` 被调用 |
| PatientJwtAuthenticationFilterTest `shouldNotFilterDoesNotSkipTriageConsult` 中 `shouldNotFilter` 是 `protected` 方法，不能直接调用 | 移除 `shouldNotFilterDoesNotSkipTriageConsult` 单独测试，其行为已被 `triageConsultAllowsAnonymousWithoutToken` 覆盖；所有 shouldNotFilter 测试改为通过 `doFilter` 间接验证 |
| AuthServiceClientTest 中 `loginPatientDoesNotCreateToken` / `loginPatientDoesNotSavePassword` 验证对象不存在（`AuthServiceClient` 不依赖 `JwtTokenProvider` 或 repository） | 将两个测试合并为 `loginPatientReturnsExactlyParsedAuthResponse`：验证返回的 `AuthLoginResponse` 各字段值完全来自 `objectMapper.convertValue(response.get("data"), AuthLoginResponse.class)` 解析，不经过任何本地变换 |
