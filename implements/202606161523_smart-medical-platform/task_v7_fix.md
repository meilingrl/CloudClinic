# 任务指令（v7_fix）

## 动作
RETRY

## 任务描述
在 v7 已完成的生产代码基础上，为 `patient-service` 和 `auth-service` 补齐完整测试套件。

**patient-service 测试**（`backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/`）：
1. **Controller 测试**：`PatientCompatControllerTest`（注册/登录/info 路径绑定与验证）、`PatientProfileControllerTest`（profile GET/PUT）、`PreConsultationControllerTest`（创建/追加/查询/分诊）、`TriageCompatControllerTest`（兼容分诊）、`InternalPatientControllerTest`（绑定注册/就诊、摘要读取 + service token guard）
2. **Application service 测试**：`PatientApplicationServiceTest`（注册唯一性、UNBOUND 状态、DTO 无 password 字段、profile version 冲突、getInfo 不替代 auth/me）、`PatientLoginApplicationServiceTest`（手机号查患者→authUsername→service token 调 auth 内部端点、不自签 token、未绑定拒绝、DISABLED 状态拒绝）、`PreConsultationApplicationServiceTest`（多轮追问状态流转 COLLECTING→AI_CHAT_RUNNING→TRIAGE_READY/DEGRADED_COMPLETED、triage 成功/降级持久化、匿名兼容分诊隐式创建会话、绑定读模型更新、registrationId/visitCaseId 非空校验）
3. **Auth client 测试**：`AuthServiceClientTest`（请求体包含 authUsername/password/patientId、URL 为 `/api/auth/internal/patient/login`、service token 含 caller=patient-service/audience=auth-service/scope=auth.patient.login、X-Trace-Id 传递、service-token 401/403→SERVICE_AUTH_REQUIRED、用户认证失败→AUTH_REQUIRED、400/404→STATE_CONFLICT、5xx/超时→DOWNSTREAM_UNAVAILABLE、不创建 token 不保存密码）
4. **Catalog/AI 降级测试**：`CatalogClientTest`（正常解析 data 数组和 records/content/items/list 包装、异常/空响应降级为空列表）、`MockDegradedPreConsultationAiClientTest`（返回稳定 aiRecordId 前缀 mock-ai-、AiCallStatus.DEGRADED、推荐快照和持久化降级原因、紧急程度推断）
5. **Security 测试**：`PatientJwtAuthenticationFilterTest`（shouldNotFilter 跳过文档/health/内部/注册/登录、POST /api/triage/consult 不跳过但允许匿名、有效 JWT 写入 CurrentUserHolder/SecurityContextHolder、无效 token 返回 401、过期 token 返回 TOKEN_EXPIRED）、`ServiceTokenGuardTest`（缺失/错误→SERVICE_AUTH_REQUIRED、有效→校验 audience=patient-service 和 scope、scope 不匹配→SERVICE_SCOPE_DENIED）、`CurrentUserHolderCleanupFilterTest`（finally 中清理 CurrentUserHolder 和 SecurityContextHolder）、`JsonAuthenticationEntryPointTest`（返回 AUTH_REQUIRED JSON）、`PatientAuthenticationTokenTest`（构造、getPrincipal、getCredentials、authorities 映射）
6. **Knife4j/health 测试**：`PatientSecurityConfigTest`（/actuator/health 可匿名访问、OpenAPI 分组包含"患者入口兼容接口"和"智能分诊兼容接口"）
7. **Maven 模块接入测试**：`PatientServiceApplicationTest`（SpringContext 加载验证）

**auth-service 内部患者登录测试**（`backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/`）：
1. `InternalPatientAuthControllerTest`：无 service token 拒绝、错误 audience 拒绝、缺少 auth.patient.login scope 拒绝、成功路径
2. `PatientInternalLoginServiceTest`：成功复用现有认证+token 签发、密码错误→AUTH_REQUIRED、账号禁用→STATE_CONFLICT、非患者角色→FORBIDDEN、绑定审计冲突→STATE_CONFLICT、角色未启用→STATE_CONFLICT、返回 PATIENT 角色+refresh token
3. `InternalPatientLoginRequestTest`/`InternalPatientLoginResponseTest`：DTO 字段读写验证

预期文件路径：
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/**/*.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**/*Patient*Login*.java`

## 选择理由
v7 生产代码已完成（62 个 Java 源文件），但测试代码完全缺失（`patient-service/src/test/java` 目录不存在），导致代码审议超限 BLOCKED。详细设计明确要求测试作为交付物（见 detail_v7.md 测试设计部分），coder 必须编写测试。本轮 RETRY 重点补齐测试。

## 任务上下文
- 详细设计 `detail_v7.md` 的"测试设计"部分明确列出：Maven 模块接入、Flyway/Repository、Controller、Application service、Auth client、Auth-service 内部登录、Catalog/AI 降级、Security、Knife4j/health 测试
- 计划文件 `plan.md` 的 R7 NEW 任务也要求"单元与切片测试覆盖 controller、application service、repository/Flyway、auth client、catalog/ai 降级、security 跳过规则、service token guard、Knife4j/health 和模块接入"
- 生产代码已完整实现：PatientCompatController、PatientProfileController、PreConsultationController、TriageCompatController、InternalPatientController、PatientApplicationService、PatientLoginApplicationService、PreConsultationApplicationService、AuthServiceClient、CatalogClient、MockDegradedPreConsultationAiClient、PatientJwtAuthenticationFilter、ServiceTokenGuard、CurrentUserHolderCleanupFilter、JsonAuthenticationEntryPoint、PatientAuthenticationToken、PatientSecurityConfig、Knife4jConfig、RestClientConfig、PatientOutboxEventPublisher 及所有 domain/dto/repository 类
- auth-service 生产代码已完整实现：InternalPatientAuthController、PatientInternalLoginService、InternalPatientLoginRequest、InternalPatientLoginResponse

## 已有代码上下文
- patient-service 生产代码 62 个 Java 文件全部位于 `backend-services/patient-service/src/main/java/`
- auth-service 内部患者登录 4 个文件：`InternalPatientAuthController.java`、`PatientInternalLoginService.java`、`InternalPatientLoginRequest.java`、`InternalPatientLoginResponse.java`
- auth-service 已有测试 15 个文件可作为模式参考（如 `AuthControllerTest` 使用 `@WebMvcTest` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration` + 自定义 `CurrentUserResolverConfig`；`AuthApplicationServiceTest` 使用 `@ExtendWith(MockitoExtension.class)` + `@Mock`）
- patient-service 的 pom.xml 已包含 `spring-boot-starter-test` 和 `spring-security-test` 依赖
- common-lib-core 提供 `Result`、`ErrorCode`、`BusinessException`、`JwtTokenProvider`、`ServiceTokenProvider`、`CurrentUserInfo`、`CurrentUserHolder`、`@CurrentUser`

## RETRY 说明
v7 因代码审议超限（12轮）被 BLOCKED。核心原因是 coder 拒绝编写测试代码（错误地声称有"不要修改测试文件"的用户约束）。实际上 coder 指令说的是"不添加未要求的注释、公开成员、辅助方法、日志、缓存、测试代码"，但详细设计明确要求了测试交付（`backend-services/patient-service/src/test/java/...` 和 `backend-services/auth-service/src/test/java/.../*Patient*Login*.java`），所以测试是设计要求的交付物，coder 必须编写。本轮必须创建测试文件并通过 `mvn -pl patient-service,auth-service -am test -DskipITs`。
