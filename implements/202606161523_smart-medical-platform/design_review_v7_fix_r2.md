# 设计审查报告（v7_fix r2）

## 审查结果
APPROVED

## 发现

### [轻微] PatientCompatControllerTest `infoWithoutCurrentUserReturnsAuthRequired` 断言 401 不准确

设计第 125 行：`void infoWithoutCurrentUserReturnsAuthRequired()` 断言 `status().isUnauthorized()`。在 `@WebMvcTest(addFilters = false)` 模式下，安全过滤器被禁用。请求到达 Controller 时，`@CurrentUser` 参数由测试内部 `CurrentUserResolverConfig` 解析——当 Authorization header 不匹配 `USER_TOKEN` 时，`resolveArgument` 返回 `null`，Controller 调用 `patientApplicationService.getInfo(null)`，`PatientApplicationService.loadCurrentProfile(null)` 抛出 `BusinessException(ErrorCode.AUTH_REQUIRED)`，`GlobalExceptionHandler` 将其映射为 `HttpStatus.UNAUTHORIZED`（401）。因此断言 401 是正确的。此发现不影响正确性，仅标注行为路径供 coder 注意：401 来自 `GlobalExceptionHandler` 而非 Spring Security filter。

### [轻微] PatientApplicationServiceTest `registerRejectsDuplicateIdDocument` 使用 `ID_CARD` 常量需确保 import

设计第 207 行：`mock existsByIdDocumentTypeAndIdDocumentNo(ID_CARD, "110101199001011234")`。生产代码 `PatientProfileRepository.existsByIdDocumentTypeAndIdDocumentNo` 接受 `IdDocumentType` 枚举，`IdDocumentType.ID_CARD` 存在。coder 需正确 import `IdDocumentType`，不影响正确性。

### [轻微] PreConsultationApplicationServiceTest `compatConsultWithJwtCreatesSessionAndTriages` mock 链较复杂

设计第 266 行：`compatConsult(TEST_USER, ...)` 内部依次调用 `requirePatient` → `triage(currentUser, sessionId)` → `triage` 内部又调用 `aiClient.triage`、`catalogClient.listDepartments`、`catalogClient.listDoctors`、`triageResultRepository.save`、`sessionRepository.save` 等。测试需要 mock 的依赖较多。设计已列出完整 Mock 列表，coder 需确保所有必要 mock 均已设置，否则会因 `NullPointerException` 导致测试失败。不影响设计正确性，但实现复杂度较高。

### [轻微] PreConsultationApplicationServiceTest `appendMessageTransitionsStatusToAiChatRunning` 断言状态为 DEGRADED_COMPLETED

设计第 259 行：`appendMessage` 断言 session status 变为 `DEGRADED_COMPLETED`。生产代码 `PreConsultationApplicationService.appendMessage` 第 118 行：`session.setStatus(aiResponse.aiCallStatus() == AiCallStatus.DEGRADED ? PreConsultationStatus.DEGRADED_COMPLETED : PreConsultationStatus.TRIAGE_READY)`。当 mock `aiClient.askFollowUp` 返回 `AiCallStatus.DEGRADED` 时，status 应为 `DEGRADED_COMPLETED`，与设计一致。但设计方法名暗示测试的是 "transitions to AI_CHAT_RUNNING"，而实际断言的是最终状态 `DEGRADED_COMPLETED`。方法名略有误导，不影响正确性。

### [轻微] AuthServiceClientTest `loginPatientServiceTokenAuthFailureMapsToServiceAuthRequired` mock 方式

设计第 316 行：mock `RestClientResponseException` with statusCode=401 and body=`{"code":"SERVICE_AUTH_REQUIRED"}`；同时 mock `objectMapper.readTree(...)` 返回含 `SERVICE_AUTH_REQUIRED` 的 JsonNode。生产代码 `AuthServiceClient.mapAuthError` 直接使用 `objectMapper.readTree(e.getResponseBodyAsString())` 解析异常体。在 mock `RestClientResponseException` 时，需确保 `e.getResponseBodyAsString()` 返回包含 `"SERVICE_AUTH_REQUIRED"` 的 JSON 字符串。不需要单独 mock `objectMapper.readTree`，因为被测实例使用的是真实 `ObjectMapper`（非 mock）。设计要求 mock `objectMapper.readTree` 可能导致混淆——coder 应使用 `new ObjectMapper()` 作为被测实例的 ObjectMapper，并让 `RestClientResponseException.getResponseBodyAsString()` 返回正确的 JSON 即可。不影响最终行为，但实现时需注意。

### [轻微] CatalogClientTest 被测实例使用真实 ObjectMapper

设计第 352 行明确标注"被测实例的 ObjectMapper 必须是真实的（new ObjectMapper()），不能 mock"。这与 AuthServiceClientTest 形成对比——AuthServiceClientTest 的设计列了 Mock: ObjectMapper，但 `AuthServiceClient.loginPatient` 内部也使用了 `objectMapper.convertValue` 和 `objectMapper.readTree`。coder 应确保 AuthServiceClientTest 也使用真实 ObjectMapper（至少 `convertValue` 和 `readTree` 需要真实解析），仅在 `writeValueAsString` 被 `PatientOutboxEventPublisher` 调用时才 mock。设计第 284 行 Mock 列表中的 `ObjectMapper` 与第 321 行 `objectMapper.convertValue(response.get("data"), AuthLoginResponse.class)` 存在潜在冲突——若 ObjectMapper 被 mock，`convertValue` 需额外设置返回值。建议 coder 在 AuthServiceClientTest 中使用真实 ObjectMapper，仅 mock RestClient 链。

### [轻微] PatientSecurityConfigTest actuator/health 测试需要完整 Spring 上下文 Bean

设计第 481-492 行：`@ContextConfiguration(classes = {PatientSecurityConfig.class, PatientJwtAuthenticationFilter.class, JsonAuthenticationEntryPoint.class, CurrentUserHolderCleanupFilter.class, PatientSecurityConfigTest.MockConfig.class})`。`PatientSecurityConfig` 的 `patientSecurityFilterChain` Bean 方法参数包括 `PatientJwtAuthenticationFilter`、`JsonAuthenticationEntryPoint`、`CurrentUserHolderCleanupFilter`，这些已包含在 classes 中。`MockConfig` 提供 `JwtTokenProvider` 和 `ObjectMapper` Bean。但 `PatientSecurityConfig` 还声明了 `currentUserHolderCleanupFilter()`、`patientJwtAuthenticationFilter(JwtTokenProvider, ObjectMapper)` 和 `jsonAuthenticationEntryPoint(ObjectMapper)` 三个 `@Bean` 方法，这会与 classes 列表中显式包含的类产生 Bean 定义冲突（同一类型既通过 `@Configuration` 的 `@Bean` 方法创建，又通过组件扫描创建）。解决方案是在 `@ContextConfiguration` 中只包含 `PatientSecurityConfig.class`（它会通过 `@Bean` 方法创建 filter/entryPoint 实例），同时 `MockConfig` 提供 `JwtTokenProvider` 和 `ObjectMapper`，不再显式列出 filter/entryPoint 类。coder 实现时需调整，不影响设计意图。

### [轻微] CurrentUserHolderCleanupFilterTest 清理 SecurityContextHolder

设计第 443 行：`cleanupClearsSecurityContextHolderAfterNormalProcessing`。生产代码 `CurrentUserHolderCleanupFilter.doFilterInternal` 的 finally 块调用 `SecurityContextHolder.clearContext()`。设计要求在 doFilter 后断言 `SecurityContextHolder.getContext().getAuthentication() == null`，这与生产代码一致。但注意 `SecurityContextHolder.clearContext()` 清除的是 `SecurityContext`，`getContext()` 返回的不再是同一个对象，需要使用 `assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull()`。正确，仅标注。

### [轻微] Knife4jConfig 测试独立文件建议

设计第 524 行推荐将 OpenAPI 分组测试独立为 `Knife4jConfigTest.java`，文件路径调整为 `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/config/Knife4jConfigTest.java`。这不在"文件规划"表（第 30 行只列了 `PatientSecurityConfigTest.java`），但设计正文明确推荐独立文件。coder 应创建独立文件。不影响正确性，仅标注文件规划表与正文建议不一致。
