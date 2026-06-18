# 实现计划

任务描述：基于全项目并行代码审查结果，补齐智慧云脑诊疗平台在网关认证、安全边界、真实事件链路、服务事实源、前端真实失败处理、验收可信度、部署和仓库治理方面的关键交付缺口。
项目根目录：/root/work

---

## R1 NEW 网关放行患者兼容登录与注册入口
任务：修复 api-gateway 对患者兼容登录和注册入口的匿名访问配置，并补充网关认证过滤测试；预期修改 `backend-services/api-gateway/src/main/resources/application.yml`、`backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java`、`backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java`，必要时补充配置绑定测试。
选择理由：这是 R1 审查中阻断真实患者入口的严重问题，且属于后续患者注册/登录、患者资料读取、挂号与收费主链路的入口前置条件。先修复网关 public-path 边界，可以让患者兼容登录按设计经网关进入 patient-service，再由 patient-service 通过 service token 调 auth-service，而不是被网关误判为缺失 JWT。
上下文：`cloudclinic.gateway.auth.public-paths` 当前只包含 `/api/auth/login` 与 `/api/auth/refresh` 等路径；`GatewayAuthenticationFilter` 对所有 `/api/**` 默认要求 JWT；`PatientCompatController` 已提供 `POST /api/patient/register`、`POST /api/patient/login` 和受保护的 `GET /api/patient/info`；审查报告 `reviews/202606180112_full_project_parallel_review/review_v1.md` 明确指出 `/api/patient/login` 和 `/api/patient/register` 需作为匿名患者兼容入口经网关访问。

---

## R2 FAILED 网关放行患者兼容登录与注册入口
结果：v1 已修改 api-gateway public paths 默认值、正式配置和过滤器测试，但 Runner 使用正式命令 `mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test` 验证失败。
原因：Maven Enforcer 的 `DependencyConvergence` 在 `api-gateway` 模块失败，`common-lib-core` 经 Knife4j/Springdoc 链路传递引入 `org.webjars:swagger-ui:5.10.3`，而 `api-gateway` 直接依赖 `org.webjars:swagger-ui:${swagger-ui.version}` 即 `5.32.2`，导致未跳过 Enforcer 的正式验证无法进入测试执行。

## R2 RETRY 修复 api-gateway swagger-ui 依赖收敛
任务：修复 `api-gateway` 的 `org.webjars:swagger-ui` 依赖收敛冲突，使 `cd /root/work/backend-services && mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test` 不跳过 Enforcer 即可执行并通过；预期修改 `backend-services/pom.xml` 和/或 `backend-services/api-gateway/pom.xml`，必要时补充 Maven 依赖树验证说明。
选择理由：该构建门禁阻断 v1 网关患者兼容入口修复的正式验收；在继续推进更大的认证、事件链路和验收整改前，应先恢复目标模块的可验证性，避免后续所有 api-gateway 任务都只能依赖绕过 Enforcer 的结果。
上下文：根 POM 定义 `swagger-ui.version=5.32.2`，但 `knife4j-openapi3-jakarta-spring-boot-starter:4.5.0` 通过 `springdoc-openapi-starter-webmvc-ui:2.3.0` 传递 `org.webjars:swagger-ui:5.10.3`；`api-gateway/pom.xml` 又直接声明 `org.webjars:swagger-ui:${swagger-ui.version}`。`api-gateway` 的本地 Enforcer 已禁止传递 Knife4j 进入 WebFlux 网关，但依赖收敛规则仍会检查反应堆内 `common-lib-core` 的传递链路。

---

## R3 PASSED 修复 api-gateway swagger-ui 依赖收敛
结果：v2 在 `backend-services/api-gateway/pom.xml` 的 `common-lib-core` 依赖下增加传递依赖排除，阻断 stale 本地 `common-lib-core` POM 可能带入的 Servlet MVC、Tomcat、Knife4j、Springdoc WebMVC UI 和重复 Swagger UI，同时保留网关直接 `org.webjars:swagger-ui:${swagger-ui.version}` 依赖。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test` 通过 9 个用例；额外执行 `mvn -pl api-gateway -Dtest=ApiGatewayDependencyIsolationTest test` 通过 4 个用例；Enforcer 的依赖收敛、上界依赖和 api-gateway bannedDependencies 均通过。

## R3 NEW 收费账单患者读写入口接入 JWT 与本人校验
任务：修复 billing-service 公共收费账单列表、详情和支付入口的认证与患者本人边界；预期新增 billing JWT 认证过滤器、认证 token 与 JSON entry point，修改 `BillingSecurityConfig`、`BillingController` 和 `BillingApplicationService` 中账单列表/详情/支付的调用契约，并补充安全与应用服务测试。退款审批、发票和日结的收费员/管理员角色授权留给后续任务拆分。
选择理由：R1/R2 审查均指出 billing 公共 REST 接口未鉴权且按客户端 `patientId` 决定数据范围，属于资金和患者费用事实源的严重越权面。网关患者入口和 api-gateway 验证性已修复后，应优先把收费账单最核心的患者可见与支付路径改为服务端 JWT 事实驱动，为后续退款、发票、日结和主链路支付事件整改建立安全前置条件。
上下文：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java` 当前对 `/api/billing/**` 使用 `.anyRequest().permitAll()`，只注册 `CurrentUserHolderCleanupFilter`；`BillingController.list(@RequestParam Long patientId)` 信任请求参数，`get` 和 `pay` 不接收 `@CurrentUser`；`BillingApplicationService.listByPatient(Long)`、`get(Long)`、`pay(Long, PayChargeBillRequest)` 未校验账单 `patientId` 与当前 JWT 的 `patientId` 一致。其他服务已有可复用模式，例如 `RegistrationSecurityConfig`/`RegistrationJwtAuthenticationFilter` 和 `OutpatientSecurityConfig`/`OutpatientJwtAuthenticationFilter` 使用 `JwtTokenProvider` 解析 JWT、写入 `CurrentUserHolder` 与 Spring Security `Authentication`，缺失 token 由 Spring Security entry point 返回 `AUTH_REQUIRED`，非法或过期 token 由 filter 返回 `AUTH_REQUIRED`/`TOKEN_EXPIRED`。

---

## R4 FAILED 收费账单患者读写入口接入 JWT 与本人校验
结果：v3 已实现 billing-service 公共账单患者入口 JWT 认证、JSON 认证失败响应、患者列表/详情/支付的当前患者绑定和账单归属校验，且大部分安全、控制器和应用服务测试通过。
原因：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service test` 时，`BillingJwtAuthenticationFilterTest.bearerPrefixWithoutTokenReturnsAuthRequired` 失败。`Authorization` 精确等于 `Bearer` 时，当前 `BillingJwtAuthenticationFilter` 使用 `authorization.startsWith("Bearer ")` 判断 Bearer 头，导致该请求被当作缺失或非 Bearer 认证头继续进入后续 filter chain；设计和测试要求空 Bearer 直接返回 `AUTH_REQUIRED`、不调用后续链路且不解析 JWT。

## R4 RETRY 修正 billing JWT 空 Bearer 头处理
任务：修复 `BillingJwtAuthenticationFilter` 对 `Authorization: Bearer`、`Authorization: Bearer ` 和其他空 token Bearer 形式的识别，使其都直接返回 `AUTH_REQUIRED`，不继续 filter chain，不调用 `jwtTokenProvider.parseClaims(...)`；保持缺失 Authorization 或非 Bearer 认证头继续交给 Spring Security entry point 的行为不变。预期修改 `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilter.java`，必要时调整或补充 `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java`，并复跑 `cd /root/work/backend-services && mvn -pl billing-service test`。
选择理由：这是 v3 唯一阻断正式验证的失败点，且属于 billing 公共 API 认证失败语义的边界缺陷。先修复该精确失败，可以让收费账单患者读写入口接入 JWT 与本人校验这一安全前置任务完成，再继续拆分退款、发票、日结等收费员/管理员授权整改。
上下文：`BillingJwtAuthenticationFilter` 当前定义 `BEARER_PREFIX = "Bearer "` 并以 `authorization == null || !authorization.startsWith(BEARER_PREFIX)` 作为继续链路条件；因此 `Authorization: Bearer` 不进入空 token 分支。`BillingJwtAuthenticationFilterTest` 已覆盖 `blankBearerReturnsAuthRequired` 和 `bearerPrefixWithoutTokenReturnsAuthRequired`；失败断言显示后续链路被调用。设计文件 `detail_v3.md` 明确要求 `Authorization: Bearer` 或 trim 后 token 为空时直接返回 `ErrorCode.AUTH_REQUIRED`。

---

## R5 PASSED 修正 billing JWT 空 Bearer 头处理
结果：v4 将 `BillingJwtAuthenticationFilter` 的 Bearer 方案识别与 token 提取拆分，精确 `Authorization: Bearer`、`Authorization: Bearer ` 和 Bearer 后仅空白字符均直接返回 `AUTH_REQUIRED`，不继续 filter chain，也不调用 JWT 解析；同时补强空 Bearer、非 Bearer 和 token trim 测试。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service -am test` 通过 418 个用例，失败 0 个；Enforcer 与 billing-service 全量测试均通过。

## R5 NEW 收费退款患者入口接入本人校验
任务：修复 billing-service 患者侧退款申请和退款列表入口的当前用户绑定与账单归属校验；预期修改 `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`、`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`。退款审批、驳回、人工关闭、发票和日结的收费员/管理员角色授权留给后续任务拆分。
选择理由：账单列表、详情和支付已完成 JWT 与本人校验，但同一 `/api/billing/charge-bills/{chargeBillId}/refunds` 患者退款入口仍只按路径 ID 和请求体推进，任何已认证用户可尝试对他人账单发起退款或读取退款记录。先补齐患者退款入口可以闭合收费账单患者侧读写边界，再继续拆分收费员/管理员工作台权限。
上下文：`BillingController.applyRefund(...)` 和 `listRefunds(...)` 当前不接收 `@CurrentUser`，直接调用 `BillingApplicationService.applyRefund(chargeBillId, request)` 与 `listRefunds(chargeBillId)`；`BillingApplicationService.applyRefund(...)` 通过 `requireBill(chargeBillId)` 读取账单后只校验支付状态、待退款状态和金额，没有校验当前用户是 `PATIENT` 或账单 `patientId` 归属；`listRefunds(...)` 直接按 `chargeBillId` 查询退款记录。v3 已新增可复用的 `requirePatientId(CurrentUserInfo)` 与 `requirePatientOwnership(ChargeBill, Long)`，并在账单列表/详情/支付中形成 `listForCurrentPatient`、`getForCurrentPatient`、`payForCurrentPatient` 模式。

---

## R6 PASSED 收费退款患者入口接入本人校验
结果：v5 已将 billing-service 外部患者退款申请和退款列表入口绑定到 `@CurrentUser CurrentUserInfo`，新增 `applyRefundForCurrentPatient(...)` 与 `listRefundsForCurrentPatient(...)`，并在服务层按当前用户患者身份、账单存在性、本人账单归属顺序校验；内部/遗留退款接口语义保持不变。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service -am test` 通过 433 个用例，失败 0 个；Enforcer、common-lib、common-lib-core 与 billing-service 测试均通过。

## R6 NEW 收费退款处理入口接入收费员/管理员授权
任务：修复 billing-service 外部退款审批、驳回和人工关闭入口的收费员/管理员授权边界，并将操作人事实绑定到当前 JWT；预期修改 `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`、`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`。发票和日结的收费员/管理员授权继续留给后续任务拆分。
选择理由：患者账单、支付和患者退款入口已完成认证与本人边界，但 `/api/billing/refunds/{refundId}/approve`、`/reject`、`/manual-close` 仍只要求任意已认证用户即可推进资金相关状态，并且继续信任请求体中的 `operatorId`。退款审批、驳回和人工关闭直接影响账单退款事实、病案归档 blocking 与后续事件链路，应优先改为服务端当前登录收费员或管理员事实驱动。
上下文：`BillingSecurityConfig` 目前对 `/api/billing/**` 统一 `.anyRequest().authenticated()`，没有区分患者和收费员/管理员；`BillingController.approveRefund(...)`、`rejectRefund(...)`、`closeRefund(...)` 不接收 `@CurrentUser`，直接调用 `BillingApplicationService.approveRefund(refundId, request)`、`rejectRefund(refundId, request)`、`closeFailedRefund(refundId, request)`；服务方法只按退款状态推进并使用请求体 `operatorId` 写入 `RefundRecord.operatorId`。`CurrentUserInfo` 已提供 `accountId`、`activeRole` 和 `roles`；已有角色枚举包含 `CASHIER` 与 `ADMIN`；`InternalBillingController` 仍通过 service token scope 调用遗留服务方法，应保持内部服务路径语义不变。

---

## R7 PASSED 收费退款处理入口接入收费员/管理员授权
结果：v6 已将 billing-service 外部退款审批、驳回和人工关闭入口绑定到 `@CurrentUser CurrentUserInfo`，新增 `approveRefundForOperator(...)`、`rejectRefundForOperator(...)` 与 `closeFailedRefundForOperator(...)`，并在服务层先校验 `activeRole` 为 `CASHIER` 或 `ADMIN` 且 `accountId` 存在；外部路径写入 `RefundRecord.operatorId` 时使用当前账号 ID，遗留内部/service-token 方法继续保留请求体 `operatorId` 语义。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service -am test` 通过 450 个用例，失败 0 个；Enforcer、common-lib-core、common-lib 与 billing-service 测试均通过。

## R7 NEW 收费发票入口接入收费员/管理员授权
任务：修复 billing-service 外部发票开具、发票列表和发票重打入口的收费员/管理员授权边界，并将开票操作人事实绑定到当前 JWT；预期修改 `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`、`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`。日结生成、查询和确认入口的收费员/管理员授权留给后续任务拆分。
选择理由：billing-service 患者账单、支付、患者退款和退款处理工作台入口已完成 JWT 事实绑定，但 `/api/billing/charge-bills/{chargeBillId}/invoices` 与 `/api/billing/invoices/{invoiceId}/reprint` 仍只要求任意已认证用户即可查询、开具或重打发票。发票属于收费事实和后续日结口径的一部分，应先把发票工作台入口限制为当前收费员或管理员，并避免客户端 `operatorId` 成为服务端审计事实。
上下文：`BillingController.issueInvoice(...)`、`listInvoices(...)` 和 `reprintInvoice(...)` 当前不接收 `@CurrentUser`，直接调用 `BillingApplicationService.issueInvoice(chargeBillId, request)`、`listInvoices(chargeBillId)`、`reprintInvoice(invoiceId)`；`IssueInvoiceRequest` 只有 `operatorId` 兼容字段，当前服务方法未校验当前用户角色，也未绑定当前账号事实。v6 已新增可复用的 `requireBillingOperator(CurrentUserInfo)`，仅允许 `activeRole` 为 `CASHIER` 或 `ADMIN` 且 `accountId` 非空，并保证授权失败发生在仓库和 outbox 访问前；Controller 测试中已具备 `CASHIER_TOKEN`、`ADMIN_TOKEN` 和对应 `CurrentUserInfo` 参数解析辅助。

---

## R8 PASSED 收费发票入口接入收费员/管理员授权
结果：v7 已将 billing-service 外部发票开具、发票列表和发票重打入口绑定到 `@CurrentUser CurrentUserInfo`，新增 `issueInvoiceForOperator(...)`、`listInvoicesForOperator(...)` 与 `reprintInvoiceForOperator(...)`，服务层先校验 `activeRole` 为 `CASHIER` 或 `ADMIN` 且 `accountId` 存在，再复用既有发票业务规则；发票审计事实通过真实 JPA Auditing 从 `CurrentUserHolder` 写入 `InvoiceRecord.createdBy` 和 `updatedBy`，请求体 `IssueInvoiceRequest.operatorId` 仅保留兼容字段。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service test` 通过 96 个用例，失败 0 个；Enforcer、Controller 测试、Service 单元测试和 `BillingInvoiceAuditingIntegrationTest` 均通过。

## R8 NEW 收费日结入口接入收费员/管理员授权
任务：修复 billing-service 外部日结生成、日结查询和日结确认入口的收费员/管理员授权边界，并将日结确认人事实绑定到当前 JWT；预期修改 `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`、`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`、`backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`。日结口径增强、发票金额统计、人工关闭退款口径、差异调整确认和导出审计继续留给后续任务拆分。
选择理由：billing-service 患者账单、支付、退款处理和发票工作台入口已完成 JWT 事实绑定，但 `/api/billing/settlements`、`/api/billing/settlements/{settlementId}` 与 `/api/billing/settlements/{settlementId}/confirm` 仍只要求任意已认证用户即可生成、读取或确认日结，并且确认人继续信任请求体 `operatorId`。日结属于资金审计事实，应先把工作台入口限制为当前收费员或管理员，并避免客户端字段成为 `SettlementRecord.confirmedBy` 的事实来源。
上下文：`BillingController.createSettlement(...)`、`getSettlement(...)` 和 `confirmSettlement(...)` 当前不接收 `@CurrentUser`，分别直接调用 `BillingApplicationService.createSettlement(request)`、`getSettlement(settlementId)`、`confirmSettlement(settlementId, request)`；服务层 `confirmSettlement(...)` 在状态为 `GENERATED` 时将 `SettlementRecord.confirmedBy` 写为 `request.operatorId()`。v7 后 `BillingApplicationService` 已有可复用的 `requireBillingOperator(CurrentUserInfo)`，仅允许 `activeRole` 为 `CASHIER` 或 `ADMIN` 且 `accountId` 非空，并要求授权失败发生在仓库和 outbox 访问前；Controller 测试已有 `CASHIER_TOKEN`、`ADMIN_TOKEN` 和对应当前用户解析辅助。

---

## R9 PASSED 收费日结入口接入收费员/管理员授权
结果：v8 已将 billing-service 外部日结生成、日结查询和日结确认入口绑定到 `@CurrentUser CurrentUserInfo`，新增 `createSettlementForOperator(...)`、`getSettlementForOperator(...)` 与 `confirmSettlementForOperator(...)`，服务层先校验 `activeRole` 为 `CASHIER` 或 `ADMIN` 且 `accountId` 存在；日结确认写入 `SettlementRecord.confirmedBy` 时使用当前账号 ID，请求体 `ConfirmSettlementRequest.operatorId` 仅保留兼容字段，遗留内部/应用方法语义保持不变。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service test` 通过 108 个用例，失败 0 个；Enforcer、Controller 测试、Service 单元测试、JWT/安全配置测试和 `BillingInvoiceAuditingIntegrationTest` 均通过。

---

## R10 PASSED 收费日结口径增强、差异调整和导出审计
结果：v9 已增强 billing-service 日结事实口径：发票记录新增 `invoiceAmount` 并在开票时固化账单金额；日结生成按真实 `payment_record`、`refund_record` 和 `invoice_record` 统计支付成功金额/笔数、退款成功金额/笔数、人工关闭退款金额/笔数、发票金额/数量；新增日结差异调整确认和日结导出接口，均绑定当前 `CASHIER`/`ADMIN` JWT 账号，持久化调整金额、调整原因、调整确认人、导出人、导出格式和导出次数；新增 `SettlementAdjustmentConfirmedEvent` 与 `SettlementExportedEvent`，并扩展日结事件 payload 覆盖新增资金和审计字段。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service -am test` 通过 billing 及依赖模块测试，billing-service 115 个用例失败 0 个；随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。`BillingInvoiceAuditingIntegrationTest` 使用 H2 + Flyway 真实迁移和真实 JPA repository 验证 v1.3.0 schema、发票金额、人工关闭退款口径、差异调整确认、日结确认和导出审计持久化。

---

## R11 PASSED 通知外部 REST 接入 JWT 与当前账号归属
结果：v10 已将 notification-service 外部 `/api/notifications`、`/api/notifications/pull` 和 `/api/notifications/read` 从匿名/参数驱动改为用户 JWT 认证访问，新增 notification JWT filter、认证 token 和 JSON entry point；补拉、最新列表和已读操作均通过 `@CurrentUser CurrentUserInfo` 绑定当前账号，客户端传入的 `accountId` 不再作为通知归属事实。内部 `/api/internal/notifications/**`、文档、health 和 `/ws/notifications` 保持放行到既有 service token 或 WebSocket 握手认证边界。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl notification-service -am test` 通过 notification-service 26 个用例，失败 0 个；随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。新增 Controller、SecurityConfig、JWT filter 和应用服务测试覆盖缺 token、空 Bearer、非法/过期 token、当前账号绑定、客户端 `accountId` 忽略、已读越权保护和公开内部/WebSocket 边界。

---

## R12 PASSED 前端默认真实后端失败不静默 mock，并统一网关连接边界
结果：v11 已将前端 API 默认 base URL 指向 api-gateway，只有显式 `VITE_ENABLE_MOCKS=true` 时才允许 5xx/网络失败 fallback 到演示数据；默认 live 场景下登录、工作台、通知和 AI stream 请求失败会直接暴露错误。通知补拉和已读请求改为后端真实契约：`afterCursor`、`notificationIds` 和 `CursorPullResponse`；通知 WebSocket 由 `VITE_API_BASE_URL` 推导网关 `ws/wss` 地址，不再依赖静态站点 host。AI SSE 使用后端返回的完整 `sseUrl`，处理 `chunk`、`final`、`complete`、`error/cancelled` 状态，并在连接中断时通过 stream status 补拉最终结果。工作台动作完成后重新查询后端列表，不再把本地行状态改成动作名作为业务事实。
测试：Runner 执行 `cd /root/work/frontend && npm run build` 通过；随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；最后再次执行 `cd /root/work/frontend && npm run build` 通过。

---

## R13 PASSED 通知投递来源契约和 AI 高风险可信来源限制
结果：v12 已扩展 notification-service 的 `NotificationRequestedEventRequest` 和 `notification_record` 结构，新增 `sourceEventType`、`sourceActionId`、`notificationType` 与 Flyway v1.2.0 迁移。服务层将来源校验从 `sourceEventId/sourceCommandId` 二选一升级为事件来源组和动作来源组互斥：事件来源必须提供 `sourceEventId/sourceEventType/sourceService`，动作来源只能在 `sourceCommandId` 和 `sourceActionId` 中提供一个。新增通知类型规范化，未显式传入时回落到 `businessType` 或 `GENERAL`；`AI_HIGH_RISK` 通知只允许来自 `ai-service` 的 `AiHighRiskDetectedEvent`，拒绝其他服务或动作来源伪造。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl notification-service -am test` 通过 notification-service 30 个用例，失败 0 个；新增应用服务测试覆盖事件来源组不完整、事件/动作组同时出现、动作来源双 ID、AI 高风险非可信来源拒绝和可信 AI 事件创建。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

---

## R14 PASSED 高风险处方 AI 审核确认人工旁路
结果：v13 已将 prescription-service 处方确认从“绑定当前版本 READY_FOR_CONFIRM AI 审核记录即可确认”升级为高风险受控确认：`ConfirmPrescriptionRequest` 新增 `manualOverrideReason` 与 `approvalReference`；处方实体和 Flyway v1.2.0 迁移新增人工旁路说明与审批引用审计字段；确认时若 AI 审核风险等级为 `HIGH` 或 `CRITICAL`，服务端要求至少提供非空人工说明或审批引用，否则在任何状态变更、付款读模型创建和 outbox 发布前失败并保持处方 DRAFT 与 AI 审核 READY_FOR_CONFIRM。确认成功后，旁路字段写入处方审计事实、API 响应和 `PrescriptionConfirmedEvent` payload；事件 payload 同时补充 AI review 记录 ID、版本、风险等级和绑定后的审核状态，便于后续验收断言。
测试：Runner 首次执行 `cd /root/work/backend-services && mvn -pl prescription-service -am test` 时发现 Flyway 迁移中单条 `ALTER TABLE ... ADD COLUMN ..., ADD COLUMN ...` 与 H2 MySQL 模式不兼容；已改为两条兼容迁移语句后复跑通过，prescription-service 15 个用例失败 0 个。新增应用服务测试覆盖低风险无需旁路、高风险缺旁路失败且不发布事件、高风险带人工说明/审批引用成功并写入事件 payload；新增 SpringBootTest 使用真实 H2 + Flyway + JPA repository 验证 v1.2.0 schema 字段可写入并读回。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

---

## R15 PASSED AI 流式完成事件化与病历服务幂等消费
结果：v14 已在 ai-service final chunk 写入最终流式结果的同一事务内发布 `AiStreamCompletedEvent` 到真实 `outbox_event`，事件 envelope、outbox 字段和 payload 包含 AI 记录、流式会话、场景、业务对象、患者、操作人、最终结果、RAG/降级信息、`X-Trace-Id` 和幂等键。medical-record-service 新增 service-token 保护的内部事件应用入口，消费 `AiStreamCompletedEvent(scene=MEDICAL_RECORD_DRAFT)` 时写入真实 `inbox_event`，校验来源、场景和 VISIT 业务对象，按 `eventId` 幂等创建或更新病历草稿，重复事件只返回既有草稿且不重写内容。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl ai-service,medical-record-service -am test` 通过，新增 SpringBootTest 使用真实 H2 + Flyway + JPA repository 验证 AI final chunk 持久化 `AiStreamCompletedEvent` 到 outbox，以及病历服务写入 draft/inbox 并对重复事件保持幂等。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

---

## R16 PASSED 病案归档 blocking 改为服务端事实读模型
结果：v15 已将 medical-record-service 病案归档 blocking 校验从信任客户端 `ArchiveChecklistRequest` 改为读取服务端 `case_archive_readiness` 事实读模型；缺失 readiness 或任一关键事实缺失时默认阻塞归档，客户端 checklist 仅保留通知失败、AI 降级和 RAG 未命中等 warning 确认。新增 service-token 保护的内部 `/api/internal/medical-record/archive-readiness` 写入入口，用于 billing、医技、处置、药房等可信服务上报支付完成、退款中、结果完成、处置完成和发药完成事实；迁移新增 `case_archive_readiness` 表，按 `visit_case_id` 唯一保存事实快照和来源证据。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl medical-record-service -am test` 通过，medical-record-service 18 个用例失败 0 个；新增应用服务测试覆盖客户端 completion 布尔值无法绕过 blocking、缺失事实默认阻塞、readiness 完整后可归档；新增 SpringBootTest 使用真实随机端口、真实 service token、H2 + Flyway + JPA repository 验证内部 readiness HTTP 入口鉴权和持久化。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

---

## 剩余修复计划（R17+）

### R17 PASSED 挂号支付到候诊和 VisitCaseCreatedEvent 闭环
结果：v16 已补齐 `PaymentSucceededEvent(REGISTRATION) -> RegistrationPaidEvent -> VisitCaseCreatedEvent` 的真实服务间推进。billing-service 新增 registration 内部客户端和 outbox dispatcher，仅对 `businessType=REGISTRATION` 的 `PaymentSucceededEvent` 派发支付成功事实；registration-service 幂等消费支付成功事件，创建候诊票并发布包含挂号、患者、医生、科室、账单、候诊票、支付记录和来源事件的 `RegistrationPaidEvent`；registration outbox 继续派发到 outpatient 内部接口；outpatient-service 幂等消费后创建 `VisitCase`，并发布包含 visit case、挂号、医生/科室快照、账单、候诊票、支付记录和来源事件的 `VisitCaseCreatedEvent`。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service,registration-service,outpatient-service -am test` 通过，覆盖 billing/registration/outpatient 及依赖模块；新增真实 H2 + Flyway + JPA/outbox 集成测试验证 registration 支付事件创建候诊票并写出 `RegistrationPaidEvent`、outpatient 挂号已支付事件创建 VisitCase 并写出 `VisitCaseCreatedEvent`，重复事件保持幂等；新增 `MockRestServiceServer` HTTP client 契约测试验证 service token、`X-Trace-Id`、`Idempotency-Key`、JSON 请求体和内部 URL。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

### R18 PASSED 挂号创建接入 catalog 排班号源事实
结果：v17 已将挂号创建事实源切换到 catalog 排班号源。catalog-service 新增内部 `POST /api/internal/catalog/schedules/{id}/reserve` 预占接口，使用服务令牌 scope `catalog.schedule.reserve`，在事务内按排班锁定校验科室、医生、员工和剩余号源，成功后扣减 `remainingQuota` 并返回排班、科室、医生快照。registration-service 创建挂号时只以 `scheduleId`、患者和租户调用 catalog reserve，医生、科室、日期、时段和挂号费全部来自 catalog 快照；前端传入的兼容快照字段不再作为领域事实，catalog 返回不可预约时不落挂号、不创建收费单。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl catalog-service,registration-service -am test` 通过，覆盖 catalog reserve 应用服务、内部接口 service-token guard、JWT bypass、registration 创建服务和 catalog HTTP client 契约；新增 catalog H2 + JPA repository 集成测试验证预占扣减和无号不扣减（该测试禁用 Flyway，因为现有 catalog Flyway DDL 含 MySQL-only schema 语句），新增 registration H2 + Flyway + JPA/outbox 集成测试验证挂号、outbox payload 和 billing 命令均使用 catalog 事实且忽略伪造前端快照。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

### R19 PASSED 门诊与队列读写入口接入角色和归属授权
结果：v18 已将 outpatient 外部门诊详情、按挂号查询、初诊、诊断、AI 建议和医嘱确认入口全部绑定 `@CurrentUser`，服务层按 VisitCase 服务端事实校验归属：患者只能读取本人 VisitCase，医生只能读取和写入本人 profile 对应的 VisitCase，同科室护士可读取但不能写诊疗事实，管理员可读取和写入。registration 队列列表、叫号、过号、重叫、接诊和完成入口全部绑定 `@CurrentUser`，服务层按 QueueTicket 服务端事实校验医生 profile、护士科室或管理员角色，患者和跨医生/跨科室用户不能推进他人队列状态；授权失败发生在状态变更和 outbox 写入前。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl registration-service,outpatient-service -am test` 通过，覆盖 registration/outpatient 及依赖模块；新增 controller 契约测试验证外部入口传递 `@CurrentUser`，新增服务层测试覆盖患者、医生、护士、管理员/越权分支；新增 registration H2 + Flyway + JPA/outbox 集成测试验证队列越权不改变真实 QueueTicket 状态且不写 `QueueChangedEvent`，新增 outpatient H2 + Flyway + JPA 集成测试验证 VisitCase 读写归属和未授权写入不落初诊/医嘱。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

### R20 PASSED 主链路幂等与挂号补偿/退号取消账单路径
结果：v19 已将主链路写入口接入通用幂等记录：挂号创建、billing 支付、队列叫号/过号/重叫/接诊/完成、门诊医嘱确认和退号均强制 `Idempotency-Key`，按业务动作、当前用户/患者归属和请求哈希保存响应快照；相同请求直接回放，不同请求复用同一 key 返回幂等冲突。billing 支付成功路径只创建一条真实支付记录和 outbox，未支付收费单支持内部取消并发布 `ChargeBillCancelledEvent`；挂号创建在 billing 建单失败时保留 `WAIT_PAY_BILL_PENDING` 并保存补偿上下文，内部补偿重试可重新创建收费单；退号在未支付且已有收费单时先取消 billing 收费单，取消失败保持挂号原状态并写入可重试补偿上下文，补偿成功后再完成本地取消。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service,registration-service,outpatient-service -am test` 通过，覆盖 billing/registration/outpatient 及依赖模块；新增 billing H2 + Flyway + JPA/outbox 集成测试验证支付回放、冲突和未支付/已支付账单取消事实，新增 registration H2 + Flyway + JPA/outbox 集成测试验证挂号创建回放/冲突、队列回放、建单补偿重试、退号取消账单失败保留状态与补偿重试，新增 outpatient H2 + Flyway + JPA/outbox 集成测试验证医嘱确认回放/冲突；BillingServiceClient 使用 MockRestServiceServer 验证真实 HTTP client 取消未支付账单契约。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

### R21 PASSED 医嘱支付到医技/处置/处方/药房任务闭环
结果：v20 已扩展 billing-service 收费单订单快照和 `PaymentSucceededEvent` payload，保存并发布医嘱、VisitCase、挂号、项目、医生和科室事实；billing outbox dispatcher 按 `businessType` 将支付成功事件通过 service token 派发到 registration、medical-tech、treatment 和 prescription。medical-tech-service 与 treatment-service 幂等消费 `PaymentSucceededEvent`，创建待执行任务、写入 Inbox 记录，并发布 `MedicalTechTaskCreatedEvent`/`TreatmentTaskCreatedEvent`；prescription-service 幂等消费处方支付事件，更新处方支付读模型和处方状态，发布 `PrescriptionPaidEvent`；新增 prescription outbox dispatcher 将处方、药品明细、支付和就诊快照派发到 pharmacy-service，pharmacy 幂等创建待发药任务并写入 Inbox。registration-service 的建单命令保留旧构造器兼容挂号收费路径。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service,medical-tech-service,treatment-service,prescription-service,pharmacy-service -am test` 通过，覆盖 R21 相关模块和依赖模块；执行 `cd /root/work/backend-services && mvn -pl registration-service -am test` 通过，验证挂号建单 DTO 兼容；随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。补充 H2 + Flyway + JPA/outbox/inbox 集成测试验证 billing 支付事件携带医嘱快照、医技/处置任务创建并发布 TaskCreated、处方支付发布 PrescriptionPaid、药房消费处方支付后创建待发药单；MockRestServiceServer 覆盖 billing 到医技/处置/处方及 prescription 到 pharmacy 的 service-token、`X-Trace-Id`、`Idempotency-Key` 和 JSON 契约。

### R22 PASSED 退款与退药事实源闭环
结果：v21 已补齐 billing 退款终态事实到医技、处置、处方和药房的真实事件闭环。billing-service 扩展退款终态事件 payload，携带 businessType、businessId、chargeBillId、refundId/refundRecordId、patientId、amount、status、sourceService/sourceEventId 和 traceId，并由 outbox dispatcher 按 businessType 将 `RefundSucceededEvent`/`RefundManuallyClosedEvent` 通过 service token 派发到 medical-tech、treatment、prescription、pharmacy。医技、处置、处方、药房均新增内部退款终态消费入口，写入 Inbox 并按 eventId 幂等消费；医技/处置由 billing 退款事实驱动取消待执行任务或进入人工关闭处理并发布本服务状态事件；处方更新支付读模型退款状态并发布处方退款完成/人工关闭事件。药房退药申请改为先调用 billing 创建 `PHARMACY_RETURN` 退款并校验退款业务归属、患者、账单和金额后保存 refundRecordId，退药完成不再由药房直接宣告，而由 billing 退款终态事件驱动完成或人工关闭。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service,medical-tech-service,treatment-service,prescription-service,pharmacy-service -am test` 通过，覆盖 R22 相关模块和依赖模块；随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。补充单元测试、MockRestServiceServer HTTP client 契约测试与 H2 + Flyway + JPA/outbox/inbox 集成测试，验证 billing 退款终态派发、各下游 Inbox 幂等消费、医技/处置/处方退款状态推进、药房退药通过 billing 创建退款并由 billing 终态事件完成。

### R23 PASSED 未支付处方撤回正确路径
结果：v22 已补齐已确认未支付处方撤回的正确资金事实路径。prescription-service 外部撤回入口绑定当前 JWT 用户，仅允许处方归属医生或管理员撤回已确认且未支付处方，并强制 `Idempotency-Key`；同 key 同请求回放原响应，同 key 不同请求体返回幂等冲突。处方已有未支付收费单时，先通过 service token 同步调用 billing-service 内部未支付收费单取消接口，携带 `X-Trace-Id` 与 `Idempotency-Key`；billing 返回 `CANCELLED` 后才将处方推进为 `WITHDRAWN` 并发布 `PrescriptionWithdrawnEvent`，payload 包含 prescriptionId、patientId、visitCaseId、doctorStaffId、chargeBillId、withdrawReason、operatorSource、sourceService、sourceCommandId、traceId 等事实。billing 取消失败、返回非取消终态，或处方尚无 chargeBillId 时，处方保持 `CONFIRMED`，写入可重试补偿上下文和撤回原因，不宣告 billing 取消事实。新增 service-token 保护的内部补偿重试入口，重试成功后再推进处方撤回并发布事件；重复重试已撤回处方幂等返回现状，不重复发布事件。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl billing-service,prescription-service -am test` 通过，billing-service 127 个用例、prescription-service 26 个用例失败 0 个；新增 prescription 应用服务单元测试覆盖允许/禁止撤回状态、billing 取消成功、取消失败保持原状态并记录补偿、无账单补偿、补偿重试成功且重复重试不重复发事件；新增 `MockRestServiceServer` HTTP client 契约测试验证 prescription 调 billing 取消未支付账单的 URL、service-token、`X-Trace-Id`、`Idempotency-Key` 和响应契约；新增 H2 + Flyway + JPA/outbox/idempotency 集成测试验证 v1.4.0 迁移、处方撤回状态、补偿上下文、`PrescriptionWithdrawnEvent`、幂等回放和冲突。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

### R24 PASSED 认证版本失效与 service token traceId 校验
结果：v23 已在 api-gateway 的 JWT 本地验签后增加 auth-service 当前版本校验：网关通过 service token 调用 `POST /api/internal/auth/token-version/validate`，auth-service 按当前账号状态、角色、租户、`permissionsVersion` 和 `tokenVersion` 拒绝旧 token，旧权限版本返回 `PERMISSION_VERSION_EXPIRED`，旧 token 版本返回 `TOKEN_REVOKED`，校验通过后才放行下游。所有服务的 `ServiceTokenGuard` 统一改为校验 service token claim `traceId` 与请求 `X-Trace-Id` 一致，缺失或不一致均按 `SERVICE_AUTH_REQUIRED` 拒绝；内部 controller 均把 `X-Trace-Id` 传入 guard，已有 service-token HTTP client 继续使用同一 traceId 生成 token 并写入请求头。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl auth-service,api-gateway -am test` 通过，auth-service 100 个用例、api-gateway 57 个用例失败 0 个；新增测试覆盖 auth-service token version/permissions version/角色租户失效、内部 token-version validate 入口 scope 与 traceId、网关旧 permissionsVersion 拒绝、service token traceId 行为契约和 ai guard mismatch。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

### R25 PASSED 正式登录类型、activeRole 与前端认证恢复分层
结果：v24 已让 auth-service 的 `POST /api/auth/login` 支持 `loginType` 与登录时选择 `activeRole`：`STAFF` 登录只能选择非 `PATIENT` 的已绑定角色，`PATIENT` 登录只能选择 `PATIENT` 且账号具备患者身份；未传 `activeRole` 时继续兼容账号默认角色，登录选角色不改写默认角色。前端 API 层拆分正式 `authApi` 与患者兼容 `patientCompatApi`，患者兼容登录只走 `/api/patient/login`，正式员工登录走 `/api/auth/login` 并显式携带 `loginType=STAFF` 和 `activeRole`。前端 auth store 不再用本地缓存推断会话事实，启动恢复、登录后和切换角色后均调用 `/api/auth/me` 与 `/api/auth/permissions` 重新组装账号、角色、权限、`permissionsVersion` 与 `tokenVersion`；恢复失败即清理本地会话。退出登录改为先调用 `/api/auth/logout` 触发后端 refresh token 撤销，失败后也清理本地会话。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl auth-service -am test` 通过，auth-service 104 个用例失败 0 个；新增/更新测试覆盖 staff 登录选 activeRole、患者登录类型约束、员工登录拒绝 PATIENT activeRole、未绑定角色拒绝和 controller 绑定 `loginType/activeRole`。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS；执行 `cd /root/work/frontend && npm run build` 通过。

### R26 PASSED Inbox handler 级唯一键与 ops 内部治理端点
结果：v25 已将 common-lib 的 `InboxEvent` JPA 唯一维度从单 `eventId` 改为 `eventId + handlerName`，新增 repository 的 handler 级查询/判重方法，并把 medical-record、medical-tech、treatment、prescription、pharmacy 的事件消费判重改为按 handlerName 独立处理。新增各相关服务 Flyway 迁移，将已有 `inbox_event` 唯一约束切换为 `(event_id, handler_name)`；notification-service 额外补齐通用 outbox_delivery/inbox_event ops 查询所需字段和索引。
结果：新增 common-lib `EventOpsApplicationService` 与 DTO，支持 outbox/inbox/dead-letter 明细查询，以及 handler 级 replay/skip；skip/replay 命令支持 `subscriberService`、`handlerName`、`archiveImpact`、`skipReason`，outbox handler 命令按 `eventId + subscriberService + handlerName` 定位 delivery，inbox 命令按记录及 handlerName 校验后治理。ai-service、medical-record-service、notification-service 新增 service-token 保护的内部 ops controller，路径分别为 `/api/internal/ai/ops`、`/api/internal/medical-record/ops`、`/api/internal/notification/ops`；notification-service 安全配置放行新的内部 ops 路径；ops-service 聚合命令 DTO 已包含新增治理字段并继续透传下游。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl common-lib -Dtest=EventOpsApplicationServiceTest,InboxEventTest test` 通过 49 个用例；执行 `mvn -pl ops-service,notification-service -am test` 通过，ops-service 10 个用例、notification-service 30 个用例失败 0 个；执行 `mvn -pl ai-service,medical-record-service,notification-service -am test` 通过，medical-record-service 19 个用例、ai-service 19 个用例、notification-service 31 个用例失败 0 个，H2 + Flyway 验证 ai/medical-record 新 inbox 复合唯一迁移可执行。

### R27 PASSED ops-service 独立持久化审计
结果：v27 已为 ops-service 补齐独立 `his_ops` 持久化能力。新增 JPA/Flyway/MySQL/H2 依赖、`his_ops` datasource/Flyway 配置和 `V1_0_0__ops_schema.sql`，创建 `ops_query_audit`、`ops_command_audit`、`ops_target_health_snapshot` 三张表；docker-compose 为 ops-service 配置 `SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/his_ops...`。新增 ops-service 本地审计实体、仓库和 `OpsAuditService`，外部 `/api/ops/**` 与内部 `/api/internal/ops/**` 查询 outbox/inbox/dead-letter 时持久化运维查询审计和每个目标服务健康快照，replay/skip 时持久化目标服务、stream、eventId、handler/subscriber、operator/service actor、tenant、traceId、idempotency key、请求 JSON 和下游结果 JSON；现有 REST 响应契约保持不变。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl ops-service -am test` 通过，ops-service 13 个用例失败 0 个；新增 `OpsSchemaMigrationTest` 使用 H2 + Flyway 验证 `his_ops` schema 及三张审计表可迁移，新增 `OpsAuditIntegrationTest` 验证聚合查询写入 query audit/target health snapshot、skip 命令写入 handler 级 command audit。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS。

### R28 PASSED R4/R5 写接口统一幂等
结果：v28 已将 AI 调用、AI 流式会话创建、AI chunk 追加、通知投递、通知已读、病历确认保存、病案归档、ops replay/skip 等写接口统一接入 `Idempotency-Key`。AI、notification、medical-record 和 ops 服务均通过通用 `IdempotencyService` 按动作、业务键、请求哈希和响应快照落表；同 key 同请求回放原响应，同 key 不同请求体返回幂等冲突。notification-service 补充 `V1_3_0__notification_idempotency_record_contract.sql` 将旧幂等表迁移到通用契约，ops-service 补充 `V1_1_0__ops_idempotency.sql` 并在 replay/skip 审计中保留幂等键。
测试：Runner 执行 `cd /root/work/backend-services && mvn -pl ai-service,notification-service,medical-record-service,ops-service -am test` 通过，覆盖 R28 相关服务及依赖模块；新增/更新应用服务和集成测试验证 AI 调用与流式写入回放/冲突、通知投递/已读回放、病历保存/归档回放、ops replay 重复请求不重复写入 command audit。随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS。

### R29 PASSED 验收脚本 strict live 与真实断言
结果：v29 已将 `scripts/p0_acceptance.sh` 和 `scripts/full_flow_acceptance.sh` 默认模式改为 strict live；`MODE=auto` 不再在网关或后端不可用时自动降级为 mock，只有显式 `MODE=mock` 才生成 mock 验收材料。P0 脚本补充管理员登录、ops outbox/inbox/dead-letter 查询断言、通知游标断言、AI final chunk/finalResult 断言和病案归档 readiness blocking 断言；完整流程脚本保持 live 失败即失败；`exception_scenarios.sh` 改为执行真实异常 API 序列并按实际状态输出 PASS/FAIL，网关不可用或返回不符合预期时以非 0 退出。
测试：Runner 执行 `bash -n scripts/p0_acceptance.sh scripts/full_flow_acceptance.sh scripts/exception_scenarios.sh` 语法检查通过；执行 `MODE=mock OUT_DIR=/tmp/cloudclinic-acceptance-test scripts/p0_acceptance.sh` 和 `MODE=mock OUT_DIR=/tmp/cloudclinic-acceptance-test scripts/full_flow_acceptance.sh` 均通过，验证显式 mock 路径仍可生成区分于 live 的材料。

### R30 PASSED Docker 和仓库生成物治理
结果：v30 已新增后端统一多阶段构建 Dockerfile `docker/backend-service.Dockerfile`，通过 `SERVICE_MODULE` 只打包指定服务 JAR 并使用 JRE 运行镜像；新增 `frontend/Dockerfile` 与 `frontend/nginx.conf`，前端构建静态资源后由 nginx 服务，并将 `/api/` 与 `/ws/` 代理到 api-gateway。`docker-compose.yml` 正式模式改为构建服务镜像，不再挂载源码运行 Maven `spring-boot:run`；frontend 通过 `5173:80` 暴露。`.gitignore` 补齐 `target/`、`dist/`、`node_modules/`、coverage、日志、IDE、临时文件和本地 env 文件规则；当前索引未发现已跟踪的 target/dist/node_modules/class/surefire/log 构建产物。
测试：Runner 执行 `docker compose -f docker-compose.yml config` 通过；执行 `git ls-files | rg '(^|/)(target|dist|node_modules)/|\.class$|surefire-reports|\.log$|frontend/dist'` 未发现已跟踪构建产物；随后执行 `cd /root/work/backend-services && mvn test`，18 个后端模块 reactor 全部 SUCCESS，执行 `cd /root/work/frontend && npm run build` 通过。

### R31 PASSED 前端契约测试
结果：v31 已为 frontend 增加 Vitest 测试脚本、`vitest.config.ts` 和测试 setup，覆盖 API client、auth store、notifications store 与 AI stream composable。API client 测试验证 live 模式网络/5xx 错误不静默 fallback、mock 仅显式启用、4xx 仍保持 live 失败语义、认证/trace/幂等头和 gateway WebSocket URL；auth store 测试验证启动恢复调用 `/api/auth/me` 与 `/api/auth/permissions`、恢复失败清理本地会话、患者兼容登录分层和 logout 后端失败时仍清理本地状态；notification 测试验证 gateway WS URL、打开和关闭后的游标补拉；AI stream 测试验证 SSE completed、错误后 finalResult 补拉、显式 mock stream 和 cancel。生产代码中 `logout()` 已改为后端撤销失败也清理本地会话。
测试：Runner 执行 `cd /root/work/frontend && npm install` 更新 `package-lock.json`；执行 `npm run test` 通过 4 个测试文件、15 个用例；执行 `npm run build` 通过。`npm install` 报告 5 个 npm audit 漏洞（3 moderate、1 high、1 critical），未执行强制升级以避免引入与本轮无关的破坏性依赖变更。
