# 详细设计（v7）

## 概述
本轮设计修复 `billing-service` 外部发票开具、发票列表和发票重打入口的收费员/管理员授权边界，并将发票开具与重打的审计事实绑定到当前 JWT 对应账号。范围限定为外部 REST 入口：

- `POST /api/billing/charge-bills/{chargeBillId}/invoices`
- `GET /api/billing/charge-bills/{chargeBillId}/invoices`
- `POST /api/billing/invoices/{invoiceId}/reprint`

实现后，外部 `BillingController` 必须通过 `@CurrentUser CurrentUserInfo currentUser` 获取当前登录主体，并调用服务层新增的 `ForOperator` 方法。服务层新增方法的第一步必须调用既有 `requireBillingOperator(CurrentUserInfo currentUser)`，只允许 `activeRole` 为 `CASHIER` 或 `ADMIN` 且 `accountId` 非空；校验失败抛 `BusinessException(ErrorCode.FORBIDDEN)`，且不得读取账单、读取发票或发布事件。授权通过后复用既有发票业务规则。

本轮不新增发票显式操作人字段，不新增 Flyway 迁移，不调整 `InvoiceResponse` 字段结构，不调整日结生成、查询、确认入口，也不改变退款、支付和患者账单入口。发票操作人事实复用 `InvoiceRecord` 继承自 `BaseEntity` 的审计字段：开票时 `created_by` 和 `updated_by` 来自 `CurrentUserHolder.get().getAccountId()`；重打时 `updated_by` 更新为当前账号，`created_by` 保持原开票账号。`IssueInvoiceRequest.operatorId` 只保留兼容字段，不得作为授权、开票人或审计事实来源。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java` | 修改 | 为三个外部发票入口增加 `@CurrentUser CurrentUserInfo currentUser` 参数，并改调服务层操作员绑定方法。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java` | 修改 | 新增三个发票 `ForOperator` 方法；复用既有 `requireBillingOperator` 和发票业务逻辑；确保授权在任何发票/账单读取前完成。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 修改 | 补充发票 Controller 入口当前用户绑定、请求体透传和不调用遗留方法的测试。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 修改 | 补充服务层发票操作员授权、授权失败无仓库/事件副作用、请求体 `operatorId` 忽略和既有业务规则复用测试。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingInvoiceAuditingIntegrationTest.java` | 新建 | 使用真实 Spring/JPA 持久化验证 `CurrentUserHolder` 驱动 `InvoiceRecord.createdBy` 和 `updatedBy`，避免仅用 Mockito 捕获实体替代审计链路证明。 |

## 类型定义

### BillingController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.billing.controller`  
**职责**：暴露 billing-service 外部 REST API；本轮将发票开具、发票列表和发票重打入口绑定到当前认证收费员或管理员。

**构造方式**：
| 构造器签名 | 说明 |
|-----------|------|
| `public BillingController(BillingApplicationService billingApplicationService)` | 保持不变。 |

**本轮调整公开接口**：
| 方法签名 | 路由 | 行为 |
|---------|------|------|
| `public Result<InvoiceResponse> issueInvoice(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId, @Valid @RequestBody(required = false) IssueInvoiceRequest request)` | `POST /api/billing/charge-bills/{chargeBillId}/invoices` | 调用 `billingApplicationService.issueInvoiceForOperator(currentUser, chargeBillId, request)`。 |
| `public Result<List<InvoiceResponse>> listInvoices(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId)` | `GET /api/billing/charge-bills/{chargeBillId}/invoices` | 调用 `billingApplicationService.listInvoicesForOperator(currentUser, chargeBillId)`。 |
| `public Result<InvoiceResponse> reprintInvoice(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long invoiceId)` | `POST /api/billing/invoices/{invoiceId}/reprint` | 调用 `billingApplicationService.reprintInvoiceForOperator(currentUser, invoiceId)`。 |

**保持不变接口**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `list(...)`、`get(...)`、`pay(...)`、`applyRefund(...)`、`listRefunds(...)` | 保持既有患者当前用户绑定行为。 |
| `approveRefund(...)`、`rejectRefund(...)`、`closeRefund(...)` | 保持 v6 已完成的收费员/管理员当前用户绑定行为。 |
| `createSettlement(...)`、`getSettlement(...)`、`confirmSettlement(...)` | 本轮不调整授权和服务方法，后续任务单独处理。 |

**依赖导入**：
`BillingController` 已导入 `CurrentUser`、`CurrentUserInfo`、`InvoiceResponse` 和 `IssueInvoiceRequest`；本轮只调整三个发票方法参数列表和服务调用目标。

### BillingApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：实现 billing 账单、支付、退款、发票和日结应用服务；本轮新增发票工作台外部操作员授权边界。

**现有依赖字段**：保持不变。

| 字段 | 类型 | 本轮用途 |
|------|------|----------|
| `private final ChargeBillRepository chargeBillRepository` | `ChargeBillRepository` | 授权通过后读取收费单并校验开票状态。授权失败前不得访问。 |
| `private final InvoiceRecordRepository invoiceRecordRepository` | `InvoiceRecordRepository` | 授权通过后查询、创建或更新发票记录。授权失败前不得访问。 |
| `private final BillingOutboxEventPublisher outboxEventPublisher` | `BillingOutboxEventPublisher` | 本轮发票方法不新增事件发布；授权失败时也不得发生任何 outbox 交互。 |

**新增公开接口**：
| 方法签名 | 事务 | 行为 |
|---------|------|------|
| `public InvoiceResponse issueInvoiceForOperator(CurrentUserInfo currentUser, Long chargeBillId, IssueInvoiceRequest request)` | `@Transactional` | 第一行调用 `requireBillingOperator(currentUser)`；授权通过后复用 `issueInvoice(chargeBillId, request)` 的业务规则。不得读取或写入 `request.operatorId()` 作为审计事实。 |
| `public List<InvoiceResponse> listInvoicesForOperator(CurrentUserInfo currentUser, Long chargeBillId)` | `@Transactional(readOnly = true)` | 第一行调用 `requireBillingOperator(currentUser)`；授权通过后复用 `listInvoices(chargeBillId)` 的查询规则。列表查询不产生新的审计写入。 |
| `public InvoiceResponse reprintInvoiceForOperator(CurrentUserInfo currentUser, Long invoiceId)` | `@Transactional` | 第一行调用 `requireBillingOperator(currentUser)`；授权通过后复用 `reprintInvoice(invoiceId)` 的业务规则。更新发票实体后由 JPA Auditing 将 `updatedBy` 写为 `CurrentUserHolder` 当前账号。 |

**保留公开接口**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `public InvoiceResponse issueInvoice(Long chargeBillId, IssueInvoiceRequest request)` | 保留给内部、遗留或测试调用；保持现有业务语义：读取账单，要求状态为 `PAID` 或 `REFUNDED`，已有 `ISSUED` 发票则返回已有发票，否则创建新发票。 |
| `public List<InvoiceResponse> listInvoices(Long chargeBillId)` | 保留给内部、遗留或测试调用；保持现有按 `chargeBillId` 倒序查询语义。 |
| `public InvoiceResponse reprintInvoice(Long invoiceId)` | 保留给内部、遗留或测试调用；保持现有业务语义：只允许 `ISSUED` 发票重打，递增 `printedCount` 并更新 `lastPrintedAt`。 |

**现有私有方法复用**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `private String requireBillingOperator(CurrentUserInfo currentUser)` | 继续校验 `currentUser != null`、`accountId != null`，且 `activeRole` 为 `"CASHIER"` 或 `"ADMIN"`；失败抛 `BusinessException(ErrorCode.FORBIDDEN)`；成功返回 `String.valueOf(accountId)`。发票 `ForOperator` 方法必须先调用它。 |
| `private ChargeBill requireBill(Long chargeBillId)` | 只能在 `issueInvoiceForOperator(...)` 授权通过后间接调用。 |
| `private InvoiceRecord requireInvoice(Long invoiceId)` | 只能在 `reprintInvoiceForOperator(...)` 授权通过后间接调用。 |
| `private InvoiceResponse createInvoice(ChargeBill bill)` | 继续创建 `InvoiceRecord`，设置 `invoiceNo`、`chargeBillId`、`status=ISSUED`、`issuedAt`、`printedCount=1`、`lastPrintedAt=issuedAt`，并调用 `invoiceRecordRepository.save(invoice)`；不新增操作人字段。 |
| `private InvoiceResponse toInvoiceResponse(InvoiceRecord invoice)` | 保持现有响应字段结构，不暴露 `createdBy` 或 `updatedBy`。 |

**方法调用关系**：
| 调用方 | 调用链 |
|-------|--------|
| `BillingController.issueInvoice(...)` | `issueInvoiceForOperator(currentUser, chargeBillId, request)` -> `requireBillingOperator(currentUser)` -> `issueInvoice(chargeBillId, request)` -> `requireBill(chargeBillId)` -> 既有开票规则。 |
| `BillingController.listInvoices(...)` | `listInvoicesForOperator(currentUser, chargeBillId)` -> `requireBillingOperator(currentUser)` -> `listInvoices(chargeBillId)` -> `invoiceRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(chargeBillId)`。 |
| `BillingController.reprintInvoice(...)` | `reprintInvoiceForOperator(currentUser, invoiceId)` -> `requireBillingOperator(currentUser)` -> `reprintInvoice(invoiceId)` -> `requireInvoice(invoiceId)` -> 既有重打规则。 |

**审计事实约束**：
| 场景 | 审计落点 | 事实来源 |
|------|----------|----------|
| 外部开票新建 `InvoiceRecord` | `invoice_record.created_by`、`invoice_record.updated_by` | `JpaAutoConfiguration.auditorAware()` 从 `CurrentUserHolder.get().getAccountId()` 返回的账号字符串。 |
| 外部开票命中已有 `ISSUED` 发票 | 不产生新审计写入 | 返回已有发票；不得修改该发票的 `updatedBy`。 |
| 外部重打 `ISSUED` 发票 | `invoice_record.updated_by` | 当前请求 `CurrentUserHolder` 中的账号字符串。 |
| 外部重打已有发票 | `invoice_record.created_by` | 保持原开票账号；不得被重打账号覆盖。 |

服务层不得为了审计而读取 `IssueInvoiceRequest.operatorId()`，也不得在 `InvoiceRecord` 上新增 `issuedBy`、`lastPrintedBy`、`operatorId` 等字段。正常 HTTP 请求链路依赖 `BillingJwtAuthenticationFilter` 在进入 Controller 前设置 `CurrentUserHolder`；直接调用服务层的测试必须自行设置并清理 `CurrentUserHolder`。

### IssueInvoiceRequest
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.billing.dto`  
**职责**：承载开票请求体兼容字段。

**现有签名**：
| 类型签名 | 本轮约束 |
|---------|----------|
| `public record IssueInvoiceRequest(String operatorId)` | 字段保持不变。外部 REST 路径不得使用 `operatorId` 作为授权、开票人、重打人、审计事实或 JPA 审计上下文；Controller 只将 DTO 原样传给服务层。 |

### InvoiceRecord
**形态**：JPA entity  
**包路径**：`com.neusoft.cloudclinic.billing.domain`  
**职责**：持久化发票记录；本轮复用继承审计字段记录开票和重打操作人事实。

**现有类型关系**：
| 类型签名 | 类型关系 |
|---------|----------|
| `public class InvoiceRecord extends BaseEntity` | 继承 `BaseEntity.id`、`createdAt`、`updatedAt`、`createdBy`、`updatedBy`、`version`。 |

**本轮字段约束**：
| 字段 | 映射 | 本轮约束 |
|------|------|----------|
| `BaseEntity.createdBy` | `@CreatedBy @Column(name = "created_by", updatable = false, length = 64)` | 开票创建时由 JPA Auditing 写入当前账号；重打时保持不变。 |
| `BaseEntity.updatedBy` | `@LastModifiedBy @Column(name = "updated_by", length = 64)` | 开票创建时为当前账号；重打更新时变更为当前重打账号。 |
| `invoiceNo`、`chargeBillId`、`status`、`issuedAt`、`printedCount`、`lastPrintedAt` | 现有列 | 保持现有业务含义。 |

本轮不修改实体字段、getter、setter 或表结构。

### InvoiceResponse
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.billing.dto`  
**职责**：返回发票视图。

**现有签名**：
| 类型签名 | 本轮约束 |
|---------|----------|
| `public record InvoiceResponse(Long id, String invoiceNo, Long chargeBillId, InvoiceStatus status, LocalDateTime issuedAt, Integer printedCount, LocalDateTime lastPrintedAt, Long version)` | 保持不变；不新增 `createdBy` 或 `updatedBy`。 |

### BillingControllerTest
**形态**：JUnit 5 `@WebMvcTest` test class  
**包路径**：`com.neusoft.cloudclinic.billing.controller`  
**职责**：验证 Controller 参数绑定和服务方法选择。

**新增导入**：
| 类型 | 用途 |
|------|------|
| `com.neusoft.cloudclinic.billing.domain.InvoiceStatus` | 构造发票响应。 |
| `com.neusoft.cloudclinic.billing.dto.InvoiceResponse` | mock 服务层返回。 |
| `com.neusoft.cloudclinic.billing.dto.IssueInvoiceRequest` | `argThat` 校验开票请求体。 |

**复用测试配置**：
| 成员 | 类型 | 用途 |
|------|------|------|
| `CurrentUserResolverConfig.CASHIER_TOKEN` | `String` | 发票入口收费员测试请求头。 |
| `CurrentUserResolverConfig.CASHIER_USER` | `CurrentUserInfo` | `accountId=1001L`、`activeRole="CASHIER"` 的当前用户。 |
| `CurrentUserResolverConfig.ADMIN_TOKEN` | `String` | 至少一个管理员可访问用例。 |
| `CurrentUserResolverConfig.ADMIN_USER` | `CurrentUserInfo` | `accountId=1002L`、`activeRole="ADMIN"` 的当前用户。 |

**新增测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void issueInvoiceBindsCurrentOperatorBillIdAndBody() throws Exception` | `POST /api/billing/charge-bills/99/invoices` 携带 `CASHIER_TOKEN` 和 `{"operatorId":"client"}` 后返回成功；verify 调用 `issueInvoiceForOperator(eq(CASHIER_USER), eq(99L), argThat(request -> "client".equals(request.operatorId())))`；verify 不调用 `issueInvoice(eq(99L), any())`。 |
| `void listInvoicesBindsCurrentOperatorAndBillId() throws Exception` | `GET /api/billing/charge-bills/99/invoices` 携带 `CASHIER_TOKEN` 后返回成功；verify 调用 `listInvoicesForOperator(CASHIER_USER, 99L)`；verify 不调用 `listInvoices(99L)`。 |
| `void reprintInvoiceBindsCurrentOperatorAndInvoiceId() throws Exception` | `POST /api/billing/invoices/301/reprint` 携带 `CASHIER_TOKEN` 后返回成功；verify 调用 `reprintInvoiceForOperator(CASHIER_USER, 301L)`；verify 不调用 `reprintInvoice(301L)`。 |
| `void adminCanAccessInvoiceEndpoint() throws Exception` | 至少选取开票、列表或重打其中一个入口，携带 `ADMIN_TOKEN` 后 verify 对应 `ForOperator` 方法接收 `ADMIN_USER`。 |

**新增测试辅助方法**：
| 方法签名 | 返回 |
|---------|------|
| `private InvoiceResponse invoice(Long id, Long chargeBillId)` | 返回 `InvoiceStatus.ISSUED`、`printedCount=1`、`lastPrintedAt` 非空的测试发票响应。 |

### BillingApplicationServiceTest
**形态**：JUnit 5 Mockito service unit test class  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：验证服务层发票操作员授权、授权失败无副作用和既有发票业务规则复用。该类不作为 JPA Auditing 的唯一证明。

**新增导入**：
| 类型 | 用途 |
|------|------|
| `com.neusoft.cloudclinic.billing.domain.InvoiceStatus` | 构造发票状态。 |

**新增或复用测试辅助方法**：
| 方法签名 | 返回/行为 |
|---------|-----------|
| `private CurrentUserInfo billingOperator(String role, Long accountId)` | 返回 `activeRole=role`、`roles=Set.of(role)`、`accountId=accountId` 的测试用户；`patientId` 可为 `null`。 |
| `private CurrentUserInfo staffUser(String role, Long accountId)` | 可选；用于构造 `PATIENT`、`DOCTOR`、`NURSE` 等非收费角色。 |
| `private InvoiceRecord issuedInvoice(Long id, Long chargeBillId)` | 返回 `status=ISSUED`、`printedCount=1`、`lastPrintedAt` 非空的发票实体。 |
| `private InvoiceRecord invoiceWithStatus(Long id, Long chargeBillId, InvoiceStatus status)` | 返回指定状态的发票实体。 |

**新增成功路径测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void issueInvoiceForOperatorAllowsCashierAndCreatesInvoice()` | 使用 `billingOperator("CASHIER", 1001L)`，请求体 `operatorId="client"`；账单 `PAID`，不存在 `ISSUED` 发票；调用成功后创建发票，`chargeBillId=99L`，`printedCount=1`；verify 按既有规则调用 `chargeBillRepository.findById(99L)`、`invoiceRecordRepository.findFirstByChargeBillIdAndStatus(99L, InvoiceStatus.ISSUED)` 和 `invoiceRecordRepository.save(any(InvoiceRecord.class))`。 |
| `void issueInvoiceForOperatorAllowsAdminAndReturnsExistingInvoice()` | 使用 `billingOperator("ADMIN", 1002L)`；账单 `PAID`，已有 `ISSUED` 发票；返回已有发票；verify 不调用 `invoiceRecordRepository.save(any())`。 |
| `void listInvoicesForOperatorAllowsCashierAndReturnsInvoices()` | 使用收费员；verify 调用 `invoiceRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(99L)` 并返回响应列表。 |
| `void reprintInvoiceForOperatorAllowsCashierAndUpdatesPrintFields()` | 使用收费员；已有 `ISSUED` 发票；调用成功后 `printedCount` 递增，`lastPrintedAt` 更新为非空且不早于原值。 |

**新增授权失败测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void issueInvoiceForOperatorRejectsNullCurrentUserBeforeRepositoryLookup()` | `currentUser=null` 抛 `FORBIDDEN`；verify 不调用 `chargeBillRepository.findById(any())`、`invoiceRecordRepository.findFirstByChargeBillIdAndStatus(any(), any())`、`invoiceRecordRepository.save(any())`；verify `outboxEventPublisher` 无交互。 |
| `void issueInvoiceForOperatorRejectsNonBillingRoleBeforeRepositoryLookup()` | `activeRole="PATIENT"` 或 `"DOCTOR"` 抛 `FORBIDDEN`；不得读取账单、发票或保存。 |
| `void issueInvoiceForOperatorRejectsMissingAccountIdBeforeRepositoryLookup()` | `activeRole="CASHIER"` 但 `accountId=null` 抛 `FORBIDDEN`；不得读取账单、发票或保存。 |
| `void listInvoicesForOperatorRejectsUnauthorizedBeforeRepositoryLookup()` | 至少覆盖空当前用户、非收费角色或缺失账号 ID 中一种；抛 `FORBIDDEN`；不得调用 `invoiceRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(any())`。 |
| `void reprintInvoiceForOperatorRejectsUnauthorizedBeforeRepositoryLookup()` | 至少覆盖空当前用户、非收费角色或缺失账号 ID 中一种；抛 `FORBIDDEN`；不得调用 `invoiceRecordRepository.findById(any())`。 |

**新增业务规则复用测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void issueInvoiceForOperatorIgnoresRequestOperatorIdForAuthorizationAndKeepsRule()` | 当前用户为 `CASHIER/1001`，请求体 `operatorId="client"`；验证授权不依赖请求体字段，开票业务照常执行；该单元测试只证明不读取请求体作为授权，审计持久化由集成测试证明。 |
| `void issueInvoiceForOperatorRejectsUnpaidBillWithStateConflict()` | 授权通过但账单状态不是 `PAID` 或 `REFUNDED` 时抛 `STATE_CONFLICT`；可读取账单，不得查询已有发票或保存发票。 |
| `void issueInvoiceForOperatorKeepsRefundedBillAllowed()` | 授权通过且账单状态为 `REFUNDED` 时允许开票。 |
| `void reprintInvoiceForOperatorRejectsNonIssuedInvoice()` | 授权通过但发票状态不是 `ISSUED` 时抛 `STATE_CONFLICT`；不得改变 `printedCount` 或 `lastPrintedAt`。 |

**既有测试调整**：
| 现有测试 | 调整 |
|---------|------|
| `invoiceAndSettlementFlow` | 将发票基础成功路径与日结基础路径拆成独立测试，或保留该测试但改为继续调用遗留 `issueInvoice(99L, new IssueInvoiceRequest("cashier"))`，确保本轮新增授权测试不会误改日结断言。 |
| v3-v6 患者账单、支付、退款申请、退款列表和退款处理测试 | 保持不变。 |

### BillingInvoiceAuditingIntegrationTest
**形态**：JUnit 5 `@SpringBootTest` integration test class  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：使用真实 Spring Data JPA、Flyway/H2 和 `JpaAutoConfiguration.auditorAware()` 验证发票审计列由 `CurrentUserHolder` 当前账号写入。

**测试配置**：
| 注解/成员 | 取值/用途 |
|----------|-----------|
| `@SpringBootTest(classes = BillingServiceApplication.class, properties = {...})` | 复用 `BillingServiceApplicationTest` 的 H2 配置：`jdbc:h2:mem:billing-invoice-audit-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1`、`spring.jpa.hibernate.ddl-auto=validate`、`spring.main.allow-bean-definition-overriding=true`。 |
| `@Autowired BillingApplicationService billingApplicationService` | 调用真实服务方法。 |
| `@Autowired ChargeBillRepository chargeBillRepository` | 准备 `PAID` 账单事实。 |
| `@Autowired InvoiceRecordRepository invoiceRecordRepository` | 持久化后重新读取发票实体并断言审计字段。 |
| `@BeforeEach` / `@AfterEach` | 删除测试数据并调用 `CurrentUserHolder.clear()`，避免审计上下文污染其他测试。 |

**测试辅助方法**：
| 方法签名 | 返回/行为 |
|---------|-----------|
| `private CurrentUserInfo billingOperator(long accountId, String role)` | 返回 `accountId`、`activeRole=role`、`roles=Set.of(role)` 的当前用户。 |
| `private ChargeBill persistPaidBill(long businessId)` | 保存 `status=PAID`、`paidAmount=totalAmount`、`businessType=REGISTRATION`、唯一 `billNo` 和唯一 `businessId` 的账单。 |

**测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void issueInvoiceForOperatorPersistsCreatedByAndUpdatedByFromCurrentUserHolder()` | 设置 `CurrentUserHolder` 为 `accountId=1001` 的收费员；调用 `issueInvoiceForOperator(billingOperator(1001, "CASHIER"), billId, new IssueInvoiceRequest("client"))`；通过 `invoiceRecordRepository.findById(response.id())` 重新读取发票；断言 `createdBy` 为 `"1001"`、`updatedBy` 为 `"1001"`，且不等于 `"client"`。 |
| `void reprintInvoiceForOperatorUpdatesUpdatedByAndKeepsCreatedBy()` | 先在 `CurrentUserHolder` 为 `1001` 时开票并重新读取发票；再将 `CurrentUserHolder` 改为 `1002` 的管理员并调用 `reprintInvoiceForOperator(billingOperator(1002, "ADMIN"), invoiceId)`；重新读取后断言 `createdBy` 仍为 `"1001"`，`updatedBy` 为 `"1002"`，`printedCount` 从 `1` 递增为 `2`。 |

该集成测试不得通过反射直接写 `createdBy` 或 `updatedBy`；必须通过真实持久化生命周期触发 `@CreatedBy` 和 `@LastModifiedBy`。

## 错误处理
本轮复用已有 `BusinessException` 和 `ErrorCode`，不新增错误码。

| 场景 | 错误码 | HTTP 语义 | 仓库/事件副作用 |
|------|--------|-----------|----------------|
| `currentUser == null` | `FORBIDDEN` | 403 | 不查询 `ChargeBillRepository`；不查询 `InvoiceRecordRepository`；不保存发票；不发布事件。 |
| `currentUser.getAccountId() == null` | `FORBIDDEN` | 403 | 同上。 |
| `activeRole` 不是 `"CASHIER"` 或 `"ADMIN"` | `FORBIDDEN` | 403 | 同上。 |
| 当前用户合法但 `chargeBillId` 不存在 | `NOT_FOUND` | 404 | 可查询 `ChargeBillRepository.findById(chargeBillId)`；不得查询已有发票或保存发票。 |
| 当前用户合法但开票账单状态不是 `PAID` 或 `REFUNDED` | `STATE_CONFLICT` | 409 | 可查询账单；不得查询已有发票或保存发票。 |
| 当前用户合法且已有 `ISSUED` 发票 | 无 | 200 | 返回已有发票；不得新建重复发票；不得因列表或命中已有发票产生审计更新。 |
| 当前用户合法且无已有 `ISSUED` 发票 | 无 | 200 | 新建发票；`created_by` 和 `updated_by` 由当前 `CurrentUserHolder` 账号写入。 |
| 当前用户合法但 `invoiceId` 不存在 | `NOT_FOUND` | 404 | 可查询 `InvoiceRecordRepository.findById(invoiceId)`；不得保存发票。 |
| 当前用户合法但发票状态不是 `ISSUED` | `STATE_CONFLICT` | 409 | 可查询发票；不得递增打印次数或更新最后打印时间。 |
| 当前用户合法且重打成功 | 无 | 200 | 递增打印次数、更新最后打印时间；`updated_by` 由当前 `CurrentUserHolder` 账号写入，`created_by` 保持原值。 |

`BillingController` 不直接捕获上述异常，继续由全局异常处理输出统一 `Result.failure(...)` 响应。

## 行为契约
1. 外部发票开具入口必须绑定 `@CurrentUser CurrentUserInfo currentUser`，不得继续调用 `BillingApplicationService.issueInvoice(Long, IssueInvoiceRequest)`。
2. 外部发票列表入口必须绑定 `@CurrentUser CurrentUserInfo currentUser`，不得继续调用 `BillingApplicationService.listInvoices(Long)`。
3. 外部发票重打入口必须绑定 `@CurrentUser CurrentUserInfo currentUser`，不得继续调用 `BillingApplicationService.reprintInvoice(Long)`。
4. 三个新增发票 `ForOperator` 方法的第一步必须是 `requireBillingOperator(currentUser)`；授权失败必须发生在任何账单仓库、发票仓库或 outbox 访问前。
5. `requireBillingOperator(...)` 只允许 `activeRole` 为 `"CASHIER"` 或 `"ADMIN"`，并要求 `accountId` 非空；不根据请求体 `operatorId`、患者 ID、员工 ID 或 `roles` 集合替代 `activeRole` 判断。
6. 外部开票不得使用 `IssueInvoiceRequest.operatorId` 作为授权、开票人或审计事实；请求体 `operatorId="client"` 时，持久化审计列仍必须来自当前 JWT 对应账号。
7. 外部开票继续只允许 `ChargeBillStatus.PAID` 或 `ChargeBillStatus.REFUNDED` 账单；其他状态抛 `STATE_CONFLICT`。
8. 外部开票继续保持幂等式返回：同一账单已有 `InvoiceStatus.ISSUED` 发票时返回已有发票，不创建重复发票。
9. 新建发票继续设置 `InvoiceStatus.ISSUED`、`issuedAt`、`printedCount=1`、`lastPrintedAt=issuedAt`。
10. 外部发票列表只允许收费员或管理员查询；本轮不新增患者本人查发票入口，也不做患者归属放行。
11. 外部发票列表不产生新的审计写入，不修改发票 `updatedBy`。
12. 外部发票重打继续只允许 `InvoiceStatus.ISSUED` 发票；非 `ISSUED` 状态抛 `STATE_CONFLICT`。
13. 外部发票重打成功后必须递增 `printedCount` 并刷新 `lastPrintedAt`；JPA Auditing 必须将 `updatedBy` 更新为当前账号，且不得覆盖 `createdBy`。
14. 遗留 `issueInvoice(...)`、`listInvoices(...)` 和 `reprintInvoice(...)` 方法保留，业务语义不变，供内部、旧调用或基础业务测试使用。
15. 日结生成、查询和确认入口保持现状，本轮不得引入收费员/管理员授权或操作人绑定改动。
16. `InvoiceRecord`、`IssueInvoiceRequest` 和 `InvoiceResponse` 的字段结构保持不变，不新增迁移。
17. 直接调用服务层的审计测试必须显式设置并清理 `CurrentUserHolder`；正常 HTTP 运行路径依赖 `BillingJwtAuthenticationFilter` 设置 `CurrentUserHolder`。

## 依赖关系
- 依赖 `com.neusoft.cloudclinic.common.security.CurrentUser` 和 `CurrentUserInfo` 作为 Controller 当前用户注入机制。
- 依赖 `BillingJwtAuthenticationFilter` 在真实 HTTP 请求中把 JWT 解析结果写入 `CurrentUserHolder`。
- 依赖 `CurrentUserHolderCleanupFilter` 在请求结束后清理 `CurrentUserHolder`。
- 依赖 `JpaAutoConfiguration.auditorAware()` 从 `CurrentUserHolder.get().getAccountId()` 提供 `@CreatedBy` 和 `@LastModifiedBy` 审计账号。
- 依赖 `BaseEntity.createdBy` 和 `BaseEntity.updatedBy` 映射 `invoice_record.created_by` 与 `invoice_record.updated_by`。
- 依赖 `ChargeBillRepository.findById(Long)` 作为开票账单事实源。
- 依赖 `InvoiceRecordRepository.findFirstByChargeBillIdAndStatus(Long, InvoiceStatus)` 判断同账单已有有效发票。
- 依赖 `InvoiceRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(Long)` 查询发票列表。
- 依赖 `InvoiceRecordRepository.findById(Long)` 作为重打发票事实源。
- 依赖 `InvoiceRecordRepository.save(InvoiceRecord)` 触发新建发票的 JPA 审计写入。
- 依赖 `BillingApplicationService` 事务边界触发重打发票实体变更检测和 `updatedBy` 更新。
