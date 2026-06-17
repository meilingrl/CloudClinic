# 设计审查报告（v7_fix r1）

## 审查结果
REJECTED

## 发现

### [一般] PatientApplicationServiceTest 的 Mock 列表缺少 `OutboxEventRepository`，且 `PatientOutboxEventPublisher` 不可直接 Mock

**问题**：设计第190行声明 Mock 为 `PatientProfileRepository`、`PreConsultationSessionRepository`、`PatientOutboxEventPublisher`，被测实例为 `new PatientApplicationService(patientProfileRepository, sessionRepository, outboxEventPublisher)`。但生产代码中 `PatientOutboxEventPublisher` 是包私有类（`class PatientOutboxEventPublisher`，无 `public` 修饰符），且其构造函数也是包私有的。测试类位于 `com.neusoft.cloudclinic.patient.application` 包中，虽然在同一包内可以访问，但 `PatientOutboxEventPublisher` 内部依赖 `OutboxEventRepository` 和 `ObjectMapper`。若直接 `@Mock PatientOutboxEventPublisher`，`@ExtendWith(MockitoExtension.class)` 可以 mock 接口/类，但 Mockito mock 包私有类的行为在不同版本间可能不一致。更稳健的做法是将 Mock 改为 `OutboxEventRepository` 和 `ObjectMapper`，然后构造真实的 `PatientOutboxEventPublisher` 实例，或确认 Mockito 能正确 mock 此包私有类。

**为什么是问题**：coder 如果按设计直接 `@Mock PatientOutboxEventPublisher`，由于该类是包私有且非 final，Mockito 应能 mock 它，但 verify 调用时方法签名 `publish(String, String, Long, Long, String, Map)` 是包私有的，`verify` 能否正常工作取决于 Mockito 版本和测试类是否在同一包内。当前设计在同一包内，风险可控但不够明确。

**期望修正方向**：显式说明 `PatientOutboxEventPublisher` 是包私有类，测试在同一包内可以 mock 和 verify；或改为 mock `OutboxEventRepository` + `ObjectMapper` 并构造真实 `PatientOutboxEventPublisher` 实例。

---

### [一般] PatientApplicationServiceTest `registerPublishesOutboxEvent` 的 verify 签名与生产代码不匹配

**问题**：设计第199行声明 `verify outboxEventPublisher.publish("PatientRegistered", "PatientProfile", any(), any(), eq("patient.registered"), any())` 被调用。但生产代码 `PatientApplicationService.register()` 第68行实际调用为 `outboxEventPublisher.publish("PatientRegistered", "PatientProfile", profile.getId(), profile.getVersion(), "patient.registered", payload(...))`。其中第4个参数 `profile.getVersion()` 在 mock `save` 返回带 id 的 profile 时，其 `version` 取决于 `BaseEntity` 的 JPA `@Version` 初始值（通常为 0 或 null）。设计使用 `any()` 匹配该参数是安全的，但第3个参数 `profile.getId()` 也是 `any()` 匹配，整体 verify 签名6个参数与生产代码一致，没有问题。然而第199行 verify 的第3和第4个参数使用 `any()` 而非更精确的匹配，虽然可接受，但应注意到 `profile.getVersion()` 在 save 后可能为 null（JPA `@Version` 在持久化前为 null），导致 `aggregateVersion` 参数为 null。这在 `PatientOutboxEventPublisher.publish` 中会变为 0，是正确行为，但测试应意识到这一点。

**为什么是问题**：此发现较轻微，verify 使用 `any()` 可以工作，但设计应明确 `profile.getVersion()` 在 save 后可能为 null 的场景。

**期望修正方向**：在测试行为描述中明确 mock `save` 返回的 profile 的 `version` 值（如设为 `0L` 或 `1L`），使 coder 对 verify 预期值有清晰认知。

---

### [一般] PreConsultationApplicationServiceTest 缺少 `PreConsultationBindingRepository` 的 Mock 和被测实例构造参数不完整

**问题**：设计第241行声明 Mock 列表包含 `PreConsultationBindingRepository`，被测实例为 `new PreConsultationApplicationService(patientProfileRepository, sessionRepository, messageRepository, triageResultRepository, bindingRepository, catalogClient, aiClient, objectMapper, outboxEventPublisher)`。这与生产代码构造函数签名完全一致（9个参数）。但设计中 mock `ObjectMapper` 和 `PatientOutboxEventPublisher` 同样面临包私有类 mock 问题（与发现1相同）。

**为什么是问题**：与发现1同类问题，但 `PreConsultationApplicationService` 的 `ObjectMapper` 是 `com.fasterxml.jackson.databind.ObjectMapper`（公开类），mock 无问题。`PatientOutboxEventPublisher` 同上。核心问题一致：mock 包私有类不够稳健。

**期望修正方向**：同发现1的修正方向。

---

### [一般] InternalPatientControllerTest 对 `ServiceTokenGuard` 的 mock 方式与 Controller 实际使用方式不一致

**问题**：设计第173行声明 MockBean 为 `PreConsultationApplicationService` 和 `ServiceTokenGuard`。生产代码 `InternalPatientController` 的构造函数接收 `PreConsultationApplicationService` 和 `ServiceTokenGuard`。Controller 方法 `bindRegistration` 调用 `serviceTokenGuard.requireScope(authorization, "patient.preconsultation.bind")`，其中 `authorization` 来自 `@RequestHeader("Authorization")`。

设计第178行声明测试 `bindRegistrationRequiresServiceTokenGuard`：mock `serviceTokenGuard.requireScope("Bearer svc-token", "patient.preconsultation.bind")` 返回 mock Claims。但这里的关键问题是：`@RequestHeader("Authorization")` 在请求没有 Authorization header 时会传入 `null`，而非抛异常。设计第179行 `bindRegistrationRejectsMissingServiceToken` 测试 mock `serviceTokenGuard.requireScope(null, "patient.preconsultation.bind")` 抛 `BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)`，这是正确的。

然而，`@WebMvcTest(InternalPatientController.class)` + `@AutoConfigureMockMvc(addFilters = false)` + `@ContextConfiguration` 的配置下，`@RequestHeader("Authorization")` 是 **required** by default（`required=true`）。当请求不携带 Authorization header 时，Spring MVC 会返回 400 而非将 `null` 传给 Controller 方法。这意味着 `bindRegistrationRejectsMissingServiceToken` 测试中，mock `serviceTokenGuard.requireScope(null, ...)` 永远不会被调用，因为 Spring 会在参数绑定时就返回 400。

**为什么是问题**：`@RequestHeader("Authorization")` 默认 `required=true`，缺少 header 时 Spring 返回 400，Controller 方法和 ServiceTokenGuard 不会被调用。测试期望的行为（ServiceTokenGuard 抛 SERVICE_AUTH_REQUIRED）不会发生。

**期望修正方向**：
1. 将 Controller 的 `@RequestHeader("Authorization")` 改为 `@RequestHeader(value = "Authorization", required = false)`，使缺少 header 时传入 null；或
2. 修改测试：缺少 Authorization header 时断言返回 400（参数缺失），而非 SERVICE_AUTH_REQUIRED；同时将 `serviceTokenGuard.requireScope(null, ...)` 的测试移到 `ServiceTokenGuardTest` 中单独覆盖。

由于本轮不改动生产代码，选项2更合适。需更新 `InternalPatientControllerTest` 中 `bindRegistrationRejectsMissingServiceToken` 的预期行为：缺少 Authorization header 时返回 400（参数绑定失败），而非 SERVICE_AUTH_REQUIRED。

---

### [一般] CatalogClientTest 的被测实例构造参数缺少 `CatalogClientProperties`

**问题**：设计第297行声明被测实例为 `new CatalogClient(catalogRestClient, properties, objectMapper)`。这与生产代码 `CatalogClient` 的构造函数 `CatalogClient(@Qualifier("catalogRestClient") RestClient catalogRestClient, CatalogClientProperties properties, ObjectMapper objectMapper)` 一致。但设计第296行声明 Mock 为 `RestClient`（`@Qualifier("catalogRestClient")` mock 为 `catalogRestClient`）、`CatalogClientProperties`、`ObjectMapper`。

实际生产代码中 `CatalogClient` 的 `listDepartments` 和 `listDoctors` 方法并没有使用 `properties` 参数（构造函数接收但未存储为字段——等一下，让我再检查）。生产代码第22行 `this.restClient = catalogRestClient;` 未保存 `properties`。`properties` 在构造函数中被接收但未使用。Mock 它是必要的（构造函数需要），但不会被调用。这没有问题。

然而更关键的是：`CatalogClient.fetchList` 方法使用 `restClient.get().uri(path).header("X-Trace-Id", ...).retrieve().body(String.class)` 的链式调用。要 mock 这个链式调用，需要 mock `RestClient.RequestHeadersUriSpec`、`RestClient.ResponseSpec` 等中间类型。设计未说明如何 mock RestClient 的链式调用（与 `AuthServiceClientTest` 不同，后者设计第274行有说明）。`CatalogClient` 使用 `String.class` 作为 body 类型而非 `JsonNode.class`，mock 方式会不同。

**为什么是问题**：coder 缺少 `CatalogClient` RestClient mock 的具体指导，可能导致实现困难或错误的 mock 方式。

**期望修正方向**：在 `CatalogClientTest` 规格中补充 RestClient 链式调用的 mock 模式说明，参考 `AuthServiceClientTest` 的做法。

---

### [一般] PatientSecurityConfigTest 的实现方案不可行

**问题**：设计第420-429行声明 `PatientSecurityConfigTest` 使用 `@WebMvcTest` + `@AutoConfigureMockMvc`（启用 filters）验证安全配置。但 `PatientSecurityConfig` 依赖 `PatientJwtAuthenticationFilter`、`JsonAuthenticationEntryPoint`、`CurrentUserHolderCleanupFilter` 三个 bean，而 `PatientJwtAuthenticationFilter` 又依赖 `JwtTokenProvider` 和 `ObjectMapper`。`@WebMvcTest` 只加载 web 层和特定配置，不加载 `PatientSecurityConfig` 这类 `@Configuration` 类中的 bean 定义（除非显式 include）。

`actuatorHealthAccessibleWithoutAuth` 测试需要完整的安全链才能验证匿名路径配置，这需要 `@SpringBootTest` + `@AutoConfigureMockMvc` 或显式 include security config。但 `@SpringBootTest` 需要数据库连接，设计第101行也指出此问题。

`openApiGroupsIncludePatientCompat` 和 `openApiGroupsIncludeTriageCompat` 测试验证 `GroupedOpenApi` bean，这些 bean 由 `Knife4jConfig` 定义，在 `@WebMvcTest` 中不会被加载。

设计第429行的备选方案提到了这些困难，但未给出明确可行的方案。

**为什么是问题**：coder 拿到这个设计后可能无法写出可运行的测试，需要反复试错。

**期望修正方向**：
1. `actuatorHealthAccessibleWithoutAuth`：使用 `@WebMvcTest` + `@ContextConfiguration` 显式包含 `PatientSecurityConfig.class` + mock `JwtTokenProvider` 和 `ObjectMapper`；或改为 `@SpringBootTest` + `@AutoConfigureMockMvc`（需数据库）。
2. OpenAPI 分组测试：改为直接验证 `Knife4jConfig` 的 `@Bean` 方法返回值的 `getGroup()` 是否匹配预期字符串，不使用 `@WebMvcTest`。

---

### [轻微] TriageCompatControllerTest `consultWithJwtBindsCurrentUser` 的 verify 方式不够精确

**问题**：设计第165行声明 "verify 传入的 `currentUser` 非空"。但 `TriageCompatController.consult` 方法直接调用 `preConsultationApplicationService.compatConsult(currentUser, request)`。在 `@WebMvcTest` + `CurrentUserResolverConfig` 模式下，当请求携带 `Authorization: Bearer user-token` 时，`CurrentUserResolverConfig` 返回 `TEST_USER`。要 verify `currentUser` 非空，需要 verify `preConsultationApplicationService.compatConsult(eq(TEST_USER), any())` 或 `argThat(currentUser -> currentUser != null)`。设计描述不够精确。

**为什么是问题**：轻微——coder 可根据上下文推断正确的 verify 方式。

**期望修正方向**：将 verify 描述改为 `verify preConsultationApplicationService.compatConsult(eq(TEST_USER), any())` 或明确使用 `argThat` 匹配器。

---

### [轻微] PatientJwtAuthenticationFilterTest `shouldNotFilterDoesNotSkipTriageConsult` 的断言方式

**问题**：设计第350行声明 "断言 `shouldNotFilter` 返回 false"。生产代码 `shouldNotFilter` 是 `protected` 方法，不能直接在测试中调用（不同包的测试类无法访问）。测试需要通过 `doFilter` 间接验证。设计第351行 `triageConsultAllowsAnonymousWithoutToken` 已覆盖了此行为（无 token 时 filter chain 继续执行），第350行的测试可能是冗余的或需要使用反射。

**为什么是问题**：轻微——可通过间接测试或反射实现，但设计应明确实现方式。

**期望修正方向**：移除 `shouldNotFilterDoesNotSkipTriageConsult` 单独测试，其行为已被 `triageConsultAllowsAnonymousWithoutToken` 覆盖；或明确说明使用反射调用 `shouldNotFilter`。

---

### [轻微] AuthServiceClientTest 中 `loginPatientDoesNotCreateToken` 和 `loginPatientDoesNotSavePassword` 的验证方式

**问题**：设计第287-288行声明 "验证返回的 token 完全来自下游响应解析，不调用 `jwtTokenProvider` 或任何 token 生成逻辑" 和 "验证不调用任何 repository 的 save 方法"。但 `AuthServiceClient` 类不依赖 `JwtTokenProvider` 或任何 repository——它只依赖 `RestClient`、`ServiceTokenProvider` 和 `ObjectMapper`。因此 "不调用 `jwtTokenProvider`" 的验证没有意义（`AuthServiceClient` 根本没有这个依赖）。"不调用任何 repository 的 save 方法" 同理——`AuthServiceClient` 不依赖任何 repository。

**为什么是问题**：轻微——这些验证声明指向不存在的依赖，coder 会困惑。

**期望修正方向**：将这两个测试改为验证 `AuthServiceClient.loginPatient` 的返回值完全由 `objectMapper.convertValue(response.get("data"), AuthLoginResponse.class)` 解析而来，不经过任何本地变换。可断言返回的 `AuthLoginResponse` 各字段值与 mock RestClient 返回的 JSON `data` 节点解析结果一致。

---

### [轻微] PatientInternalLoginServiceTest 的辅助方法 `activePatientAccount()` 缺少 `hasRole` 方法依赖

**问题**：设计第480-494行声明的 `activePatientAccount()` 辅助方法设置 `account.setRoles(Set.of("PATIENT"))`。生产代码 `PatientInternalLoginService.ensurePatientIdentity` 调用 `account.hasRole(PATIENT_ROLE)`。`UserAccount.hasRole` 方法检查 roles set 是否包含指定角色。辅助方法设置了 roles，`hasRole("PATIENT")` 应返回 true。但辅助方法未设置 `account.setPatientId(100L)`——等一下，设计第488行有 `account.setPatientId(100L)`。OK 这没问题。

但设计第473行 `loginPatientIdMismatchThrowsStateConflict` 声明 "mock account 的 `patientId=200L`，request 的 `patientId=100L`；断言抛 `STATE_CONFLICT`"。生产代码 `ensurePatientIdentity` 第97-99行：`if (patientId == null || !patientId.equals(account.getPatientId()))` 抛 STATE_CONFLICT。这与设计一致。

然而设计第472行 `loginNonPatientRoleThrowsForbidden` 声明 "mock account 的 roles 不含 PATIENT、`patientId=null`；断言抛 `FORBIDDEN`"。生产代码第94-96行：`if (!account.hasRole(PATIENT_ROLE) || account.getPatientId() == null)` 抛 FORBIDDEN。这与设计一致。

**为什么是问题**：此发现经检查后无问题，属于轻微确认项。

**期望修正方向**：无需修改。

## 修改要求

### 问题1：PatientApplicationServiceTest / PreConsultationApplicationServiceTest 中 `PatientOutboxEventPublisher` 的 mock 方式不明确

**问题是什么**：`PatientOutboxEventPublisher` 是包私有类，设计声明 `@Mock PatientOutboxEventPublisher`，但未说明包私有类 mock 的可行性和 verify 包私有方法的注意事项。

**为什么是问题**：coder 可能遇到 Mockito mock 包私有类的兼容性问题，或在 verify 包私有 `publish` 方法时遇到困难。

**期望的修正方向**：在测试规格中显式说明 `PatientOutboxEventPublisher` 是包私有类，测试类在同一包内可以正常 mock 和 verify；或改为 mock `OutboxEventRepository` + `ObjectMapper` 并构造真实实例。

### 问题2：InternalPatientControllerTest 中缺少 Authorization header 的测试预期不正确

**问题是什么**：`@RequestHeader("Authorization")` 默认 `required=true`，缺少 header 时 Spring MVC 返回 400，Controller 方法和 ServiceTokenGuard 不会被调用。设计预期 ServiceTokenGuard 抛 SERVICE_AUTH_REQUIRED。

**为什么是问题**：测试断言与 Spring MVC 参数绑定行为不一致，测试会失败。

**期望的修正方向**：修改 `bindRegistrationRejectsMissingServiceToken` 测试的预期行为：缺少 Authorization header 时断言返回 400（参数绑定失败），而非 SERVICE_AUTH_REQUIRED。同时确保 `ServiceTokenGuardTest` 已覆盖 `requireScope(null, ...)` 的行为。

### 问题3：PatientSecurityConfigTest 缺少明确可行的实现方案

**问题是什么**：`@WebMvcTest` 不会自动加载 `PatientSecurityConfig` 和 `Knife4jConfig` 的 bean 定义，actuator health 和 OpenAPI 分组测试无法在当前方案下运行。

**为什么是问题**：coder 无法按设计写出可运行的测试。

**期望的修正方向**：为 actuator health 测试指定显式 `@ContextConfiguration` 包含 `PatientSecurityConfig.class` + mock 依赖方案；为 OpenAPI 分组测试改为直接验证 `Knife4jConfig` bean 方法返回值（不使用 `@WebMvcTest`）。

### 问题4：AuthServiceClientTest 中 `loginPatientDoesNotCreateToken` / `loginPatientDoesNotSavePassword` 的验证对象不存在

**问题是什么**：设计声明验证 "不调用 `jwtTokenProvider` 或任何 token 生成逻辑" 和 "不调用任何 repository 的 save 方法"，但 `AuthServiceClient` 不依赖 `JwtTokenProvider` 或任何 repository。

**为什么是问题**：验证声明指向不存在的依赖，coder 无法实现。

**期望的修正方向**：将这两个测试改为验证 `loginPatient` 返回值完全来自下游响应解析，不经过本地变换。断言返回的 `AuthLoginResponse` 各字段值与 mock RestClient 返回的 JSON data 节点解析结果一致。
