# 详细设计（v6）

## 概述
本轮设计修复 `billing-service` 外部退款审批、驳回和人工关闭入口的收费员/管理员授权边界，并将外部操作人事实绑定到当前 JWT。范围限定为外部 REST 入口：

- `POST /api/billing/refunds/{refundId}/approve`
- `POST /api/billing/refunds/{refundId}/reject`
- `POST /api/billing/refunds/{refundId}/manual-close`

实现后，外部 `BillingController` 必须通过 `@CurrentUser CurrentUserInfo currentUser` 获取当前登录主体，并调用服务层新增的操作员绑定方法。服务层必须先校验当前用户 `activeRole` 为 `CASHIER` 或 `ADMIN` 且 `accountId` 存在，再读取退款、账单或发布事件。授权失败返回 `FORBIDDEN`，且不得访问 `RefundRecordRepository`、`ChargeBillRepository` 或 `BillingOutboxEventPublisher`。授权通过后复用既有退款审批、驳回和人工关闭业务规则，但写入 `RefundRecord.operatorId` 的外部操作人必须来自 `String.valueOf(currentUser.getAccountId())`，不得使用请求体中的 `operatorId`。

本轮不修改 `InternalBillingController` 的 service-token 内部路径，不移除 `approveRefund(Long, ApproveRefundRequest)`、`rejectRefund(Long, RejectRefundRequest)` 和 `closeFailedRefund(Long, CloseRefundRequest)` 这类内部或遗留服务方法；不调整发票开具、发票列表、发票重打、日结生成、日结查询和日结确认入口的收费员/管理员授权。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java` | 修改 | 为外部退款审批、驳回和人工关闭 Controller 方法增加 `@CurrentUser CurrentUserInfo currentUser` 参数，并改调操作员绑定服务方法。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java` | 修改 | 新增收费员/管理员授权校验；新增外部操作员绑定退款处理方法；抽取或复用退款处理核心逻辑，保持内部遗留路径现有语义。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 修改 | 补充外部退款处理入口绑定当前用户并调用新服务方法的测试；验证不再调用遗留无当前用户方法。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 修改 | 补充服务层操作员角色授权、账号 ID 完整性、授权失败无副作用、请求体 operatorId 被忽略和既有业务规则复用测试。 |

## 类型定义

### BillingController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.billing.controller`  
**职责**：暴露 billing-service 外部 REST API；本轮将退款处理工作台动作绑定到当前认证收费员或管理员。

**构造方式**：
| 构造器签名 | 说明 |
|-----------|------|
| `public BillingController(BillingApplicationService billingApplicationService)` | 保持不变。 |

**本轮调整公开接口**：
| 方法签名 | 路由 | 行为 |
|---------|------|------|
| `public Result<RefundResponse> approveRefund(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long refundId, @Valid @RequestBody(required = false) ApproveRefundRequest request)` | `POST /api/billing/refunds/{refundId}/approve` | 调用 `billingApplicationService.approveRefundForOperator(currentUser, refundId, request)`。 |
| `public Result<RefundResponse> rejectRefund(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long refundId, @Valid @RequestBody RejectRefundRequest request)` | `POST /api/billing/refunds/{refundId}/reject` | 调用 `billingApplicationService.rejectRefundForOperator(currentUser, refundId, request)`。 |
| `public Result<RefundResponse> closeRefund(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long refundId, @Valid @RequestBody CloseRefundRequest request)` | `POST /api/billing/refunds/{refundId}/manual-close` | 调用 `billingApplicationService.closeFailedRefundForOperator(currentUser, refundId, request)`。 |

**保持不变接口**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `list(...)`、`get(...)`、`pay(...)`、`applyRefund(...)`、`listRefunds(...)` | 保持 v3-v5 已完成的患者当前用户绑定行为。 |
| `issueInvoice(...)`、`listInvoices(...)`、`reprintInvoice(...)`、`createSettlement(...)`、`getSettlement(...)`、`confirmSettlement(...)` | 本轮不调整授权和服务方法，后续任务单独处理。 |

**依赖导入**：
`BillingController` 已导入 `CurrentUser` 和 `CurrentUserInfo`，本轮无需新增安全类型依赖；只调整三个退款处理方法的参数列表和服务调用目标。

### BillingApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：实现 billing 账单、支付、退款、发票和日结应用服务；本轮新增退款处理工作台的外部操作员授权边界。

**现有依赖字段**：保持不变。

| 字段 | 类型 | 本轮用途 |
|------|------|----------|
| `private final RefundRecordRepository refundRecordRepository` | `RefundRecordRepository` | 授权通过后读取并更新退款记录。授权失败前不得访问。 |
| `private final ChargeBillRepository chargeBillRepository` | `ChargeBillRepository` | 授权通过且退款记录读取成功后读取账单并更新账单状态。授权失败前不得访问。 |
| `private final BillingOutboxEventPublisher outboxEventPublisher` | `BillingOutboxEventPublisher` | 授权通过且业务成功后发布退款成功、驳回或人工关闭事件。授权失败时不得调用。 |

**新增公开接口**：
| 方法签名 | 事务 | 行为 |
|---------|------|------|
| `public RefundResponse approveRefundForOperator(CurrentUserInfo currentUser, Long refundId, ApproveRefundRequest request)` | `@Transactional` | 先调用 `requireBillingOperator(currentUser)` 得到当前账号字符串；再复用退款审批核心逻辑；成功、模拟失败路径均将 `RefundRecord.operatorId` 写为当前账号字符串。 |
| `public RefundResponse rejectRefundForOperator(CurrentUserInfo currentUser, Long refundId, RejectRefundRequest request)` | `@Transactional` | 先调用 `requireBillingOperator(currentUser)` 得到当前账号字符串；再复用退款驳回核心逻辑；将 `RefundRecord.operatorId` 写为当前账号字符串。 |
| `public RefundResponse closeFailedRefundForOperator(CurrentUserInfo currentUser, Long refundId, CloseRefundRequest request)` | `@Transactional` | 先调用 `requireBillingOperator(currentUser)` 得到当前账号字符串；再复用失败退款人工关闭核心逻辑；将 `RefundRecord.operatorId` 写为当前账号字符串。 |

**保留公开接口**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `public RefundResponse approveRefund(Long refundId, ApproveRefundRequest request)` | 保留给 `InternalBillingController` 或遗留调用；继续使用请求体 `operatorId` 的现有内部语义；外部 `BillingController` 不得继续调用该方法。 |
| `public RefundResponse rejectRefund(Long refundId, RejectRefundRequest request)` | 保留给 `InternalBillingController` 或遗留调用；继续使用请求体 `operatorId` 的现有内部语义；外部 `BillingController` 不得继续调用该方法。 |
| `public RefundResponse closeFailedRefund(Long refundId, CloseRefundRequest request)` | 保留给 `InternalBillingController` 或遗留调用；继续使用请求体 `operatorId` 的现有内部语义；外部 `BillingController` 不得继续调用该方法。 |

**新增私有方法**：
| 方法签名 | 返回/行为 |
|---------|-----------|
| `private String requireBillingOperator(CurrentUserInfo currentUser)` | 校验 `currentUser != null`、`currentUser.getAccountId() != null` 且 `currentUser.getActiveRole()` 为 `"CASHIER"` 或 `"ADMIN"`；失败抛 `BusinessException(ErrorCode.FORBIDDEN)`；成功返回 `String.valueOf(currentUser.getAccountId())`。 |

**建议抽取或调整私有方法**：
| 方法签名 | 返回/行为 |
|---------|-----------|
| `private RefundResponse approveRefundWithOperator(Long refundId, ApproveRefundRequest request, String operatorId, boolean preserveExistingOperatorWhenMissing)` | 承载原 `approveRefund(...)` 中读取退款、校验待处理状态、读取账单、模拟失败、退款成功、账单状态更新、事件发布和响应映射逻辑。`operatorId` 为外部当前账号字符串时必须覆盖请求体 `operatorId`；遗留方法传入请求体操作人并允许 `request == null` 时保持原有操作人保留语义。 |
| `private RefundResponse rejectRefundWithOperator(Long refundId, RejectRefundRequest request, String operatorId)` | 承载原 `rejectRefund(...)` 中读取退款、校验待处理状态、读取账单、写入驳回原因、账单状态回 `PAID`、事件发布和响应映射逻辑。 |
| `private RefundResponse closeFailedRefundWithOperator(Long refundId, CloseRefundRequest request, String operatorId)` | 承载原 `closeFailedRefund(...)` 中读取退款、校验 `FAILED` 状态、读取账单、写入人工关闭原因、`allowArchive`、账单状态回 `PAID`、事件发布和响应映射逻辑。 |

如果编码时选择不抽取上述三个私有方法，也必须保证公开遗留方法与新增 `ForOperator` 方法共享同一业务规则，且不得复制出语义差异。

**现有私有方法复用**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `private RefundRecord requireRefund(Long refundId)` | 只能在 `requireBillingOperator(currentUser)` 成功后由外部操作员绑定方法间接调用。 |
| `private ChargeBill requireBill(Long chargeBillId)` | 只能在外部授权通过并读取到退款记录后调用。 |
| `private void requireRefundPending(RefundRecord refund)` | 原样复用；审批和驳回仍只允许 `APPLIED` 或 `PROCESSING`。 |
| `private void publishRefund(String eventType, String routingKey, RefundRecord refund, ChargeBill bill)` | 原样复用；事件类型、routing key、payload 结构保持不变。 |
| `private RefundResponse toRefundResponse(RefundRecord refund)` | 原样复用。 |

**方法调用关系**：
| 调用方 | 调用链 |
|-------|--------|
| `BillingController.approveRefund(...)` | `approveRefundForOperator(currentUser, refundId, request)` -> `requireBillingOperator(currentUser)` -> `approveRefundWithOperator(refundId, request, currentAccountId, false)` |
| `BillingController.rejectRefund(...)` | `rejectRefundForOperator(currentUser, refundId, request)` -> `requireBillingOperator(currentUser)` -> `rejectRefundWithOperator(refundId, request, currentAccountId)` |
| `BillingController.closeRefund(...)` | `closeFailedRefundForOperator(currentUser, refundId, request)` -> `requireBillingOperator(currentUser)` -> `closeFailedRefundWithOperator(refundId, request, currentAccountId)` |
| `InternalBillingController.approveRefund(...)` | 保持调用 `approveRefund(refundId, request)` -> 内部/遗留审批逻辑。 |
| `InternalBillingController.rejectRefund(...)` | 保持调用 `rejectRefund(refundId, request)` -> 内部/遗留驳回逻辑。 |
| `InternalBillingController.closeRefund(...)` | 保持调用 `closeFailedRefund(refundId, request)` -> 内部/遗留人工关闭逻辑。 |

### ApproveRefundRequest
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.billing.dto`  
**职责**：承载退款审批请求体。

**现有签名**：
| 类型签名 | 本轮约束 |
|---------|----------|
| `public record ApproveRefundRequest(String operatorId, String note, Boolean simulateFailure)` | 字段保持不变。外部 REST 路径不得使用 `operatorId` 作为授权或操作人事实；`simulateFailure` 和 `note` 保持既有语义。内部 service-token 路径继续保持现有请求体语义。 |

### RejectRefundRequest
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.billing.dto`  
**职责**：承载退款驳回请求体。

**现有签名**：
| 类型签名 | 本轮约束 |
|---------|----------|
| `public record RejectRefundRequest(@NotBlank String rejectReason, String operatorId)` | 字段保持不变。外部 REST 路径只使用 `rejectReason` 作为业务驳回原因；不得使用 `operatorId` 作为授权或操作人事实。内部 service-token 路径继续保持现有请求体语义。 |

### CloseRefundRequest
**形态**：record  
**包路径**：`com.neusoft.cloudclinic.billing.dto`  
**职责**：承载失败退款人工关闭请求体。

**现有签名**：
| 类型签名 | 本轮约束 |
|---------|----------|
| `public record CloseRefundRequest(@NotBlank String reason, String operatorId, Boolean allowArchive)` | 字段保持不变。外部 REST 路径只使用 `reason` 和 `allowArchive` 的业务语义；不得使用 `operatorId` 作为授权或操作人事实。内部 service-token 路径继续保持现有请求体语义。 |

### BillingControllerTest
**形态**：JUnit 5 `@WebMvcTest` test class  
**包路径**：`com.neusoft.cloudclinic.billing.controller`  
**职责**：验证 Controller 参数绑定和服务方法选择。

**新增或调整测试配置**：
| 成员 | 类型 | 用途 |
|------|------|------|
| `static final String CASHIER_TOKEN` | `String` | 用于外部退款处理工作台测试请求头。 |
| `static final CurrentUserInfo CASHIER_USER` | `CurrentUserInfo` | `accountId=1001L`、`activeRole="CASHIER"`、`roles=Set.of("CASHIER")` 的当前用户。 |
| `static final String ADMIN_TOKEN` | `String` | 可选；用于覆盖管理员入口绑定。 |
| `static final CurrentUserInfo ADMIN_USER` | `CurrentUserInfo` | `accountId=1002L`、`activeRole="ADMIN"`、`roles=Set.of("ADMIN")` 的当前用户。 |

`CurrentUserResolverConfig.resolveArgument(...)` 应按 Authorization header 返回患者、收费员或管理员测试用户；既有 `USER_TOKEN` 与 `TEST_USER` 保持不变，避免影响 v3-v5 测试。

**新增导入**：
| 类型 | 用途 |
|------|------|
| `com.neusoft.cloudclinic.billing.dto.ApproveRefundRequest` | `argThat` 校验审批请求体。 |
| `com.neusoft.cloudclinic.billing.dto.RejectRefundRequest` | `argThat` 校验驳回请求体。 |
| `com.neusoft.cloudclinic.billing.dto.CloseRefundRequest` | `argThat` 校验人工关闭请求体。 |

**新增测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void approveRefundBindsCurrentOperatorRefundIdAndBody() throws Exception` | `POST /api/billing/refunds/201/approve` 携带 `CASHIER_TOKEN` 后返回成功；verify 调用 `approveRefundForOperator(eq(CASHIER_USER), eq(201L), argThat(...))`；请求体可包含 `operatorId="client"`，Controller 仍只负责原样传 DTO；verify 不调用 `approveRefund(eq(201L), any())`。 |
| `void rejectRefundBindsCurrentOperatorRefundIdAndBody() throws Exception` | `POST /api/billing/refunds/202/reject` 携带 `CASHIER_TOKEN` 后返回成功；verify 调用 `rejectRefundForOperator(eq(CASHIER_USER), eq(202L), argThat(...))`；`argThat` 校验 `rejectReason` 和请求体 `operatorId` 透传；verify 不调用 `rejectRefund(eq(202L), any())`。 |
| `void closeRefundBindsCurrentOperatorRefundIdAndBody() throws Exception` | `POST /api/billing/refunds/203/manual-close` 携带 `CASHIER_TOKEN` 后返回成功；verify 调用 `closeFailedRefundForOperator(eq(CASHIER_USER), eq(203L), argThat(...))`；`argThat` 校验 `reason`、`allowArchive` 和请求体 `operatorId` 透传；verify 不调用 `closeFailedRefund(eq(203L), any())`。 |

**可复用测试辅助方法**：
| 方法签名 | 返回 |
|---------|------|
| `private RefundResponse refundWithStatus(Long id, RefundStatus status)` | 返回指定 `id` 与状态的测试退款响应，其余字段复用现有 `refund()` 默认值。 |

### BillingApplicationServiceTest
**形态**：JUnit 5 service unit test class  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：验证服务层收费员/管理员授权、操作人事实来源、既有退款业务规则复用和授权失败无副作用。

**新增测试辅助方法**：
| 方法签名 | 返回/行为 |
|---------|-----------|
| `private CurrentUserInfo billingOperator(String role, Long accountId)` | 返回 `activeRole=role`、`roles=Set.of(role)`、`accountId=accountId` 的测试用户；`patientId` 可为 `null`。 |
| `private CurrentUserInfo userWithRole(String role, Long accountId)` | 可选；用于构造 `PATIENT`、`DOCTOR`、`NURSE` 等非收费角色。 |
| `private ChargeBill paidBillWithRefundedAmount(String paidAmount, String refundedAmount)` | 可选；用于审批成功后验证全额或部分退款账单状态。 |

**新增成功路径测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void approveRefundForOperatorAllowsCashierUsesCurrentAccountIdAndPublishesEvent()` | 使用 `billingOperator("CASHIER", 1001L)`，请求体 `operatorId="client"`；退款 `APPLIED`，账单 `PAID`；调用成功后退款状态为 `SUCCEEDED`，`refund.getOperatorId()` 为 `"1001"`，账单退款金额和状态按既有规则更新，发布 `RefundSucceededEvent`。 |
| `void approveRefundForOperatorAllowsAdminAndUsesCurrentAccountId()` | 使用 `billingOperator("ADMIN", 1002L)`；验证管理员同样可审批，且 `operatorId` 为 `"1002"`。 |
| `void approveRefundForOperatorSimulateFailureUsesCurrentAccountIdWithoutOutbox()` | 请求体 `simulateFailure=true` 且 `operatorId="client"`；调用成功后退款状态为 `FAILED`，`processedAt` 已设置，`operatorId` 为当前账号字符串；不发布 `RefundSucceededEvent`，保持既有模拟失败语义。 |
| `void rejectRefundForOperatorUsesCurrentAccountIdAndPublishesEvent()` | 使用收费员或管理员；请求体 `operatorId="client"`、`rejectReason="资料不符"`；调用成功后退款状态为 `REJECTED`，`rejectReason` 保持请求体业务值，`operatorId` 为当前账号字符串，账单状态回 `PAID`，发布 `RefundRejectedEvent`。 |
| `void closeFailedRefundForOperatorUsesCurrentAccountIdAndPublishesEvent()` | 使用收费员或管理员；请求体 `operatorId="client"`、`reason="线下处理"`、`allowArchive=true`；调用成功后退款状态为 `MANUAL_CLOSED`，`manualCloseReason` 和 `allowArchive` 保持请求体业务值，`operatorId` 为当前账号字符串，账单状态回 `PAID`，发布 `RefundManuallyClosedEvent`。 |

**新增授权失败测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void approveRefundForOperatorRejectsNullCurrentUserBeforeRepositoryLookup()` | 调用审批外部方法传 `currentUser=null` 抛 `FORBIDDEN`；verify `refundRecordRepository.findById(any())`、`chargeBillRepository.findById(any())` 从未调用；verify `outboxEventPublisher` 无交互。 |
| `void approveRefundForOperatorRejectsNonBillingRoleBeforeRepositoryLookup()` | 使用 `activeRole="PATIENT"` 或 `"DOCTOR"` 抛 `FORBIDDEN`；不得读取退款、账单或发布事件。 |
| `void approveRefundForOperatorRejectsMissingAccountIdBeforeRepositoryLookup()` | 使用 `activeRole="CASHIER"` 但 `accountId=null` 抛 `FORBIDDEN`；不得读取退款、账单或发布事件。 |
| `void rejectRefundForOperatorRejectsUnauthorizedBeforeRepositoryLookup()` | 至少覆盖空当前用户、非收费角色或缺失账号 ID 中一种；抛 `FORBIDDEN`；不得读取退款、账单或发布事件。 |
| `void closeFailedRefundForOperatorRejectsUnauthorizedBeforeRepositoryLookup()` | 至少覆盖空当前用户、非收费角色或缺失账号 ID 中一种；抛 `FORBIDDEN`；不得读取退款、账单或发布事件。 |

**新增业务规则复用测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void approveRefundForOperatorKeepsExistingStateConflictRules()` | 授权通过但退款状态不是 `APPLIED` 或 `PROCESSING` 时抛 `STATE_CONFLICT`；不得读取账单、不得发布成功事件。 |
| `void rejectRefundForOperatorKeepsExistingStateConflictRules()` | 授权通过但退款状态不是 `APPLIED` 或 `PROCESSING` 时抛 `STATE_CONFLICT`；不得读取账单、不得发布驳回事件。 |
| `void closeFailedRefundForOperatorKeepsExistingFailedOnlyRule()` | 授权通过但退款状态不是 `FAILED` 时抛 `STATE_CONFLICT`；不得读取账单、不得发布人工关闭事件。 |

**既有测试保持**：
| 现有测试 | 调整 |
|---------|------|
| `refundCanSucceedRejectOrManuallyCloseAndPublishesEvents` | 保持使用遗留 `approveRefund(...)`、`rejectRefund(...)` 和 `closeFailedRefund(...)`，验证内部/遗留退款处理流程仍可用；如因私有方法抽取导致断言需要微调，只允许调整为等价语义。 |
| v3-v5 患者账单、支付、退款申请和退款列表测试 | 保持不变。 |

## 错误处理
本轮复用已有 `BusinessException` 和 `ErrorCode`，不新增错误码。

| 场景 | 错误码 | HTTP 语义 | 仓库/事件副作用 |
|------|--------|-----------|----------------|
| `currentUser == null` | `FORBIDDEN` | 403 | 不查询 `RefundRecordRepository`；不查询 `ChargeBillRepository`；不发布退款事件。 |
| `currentUser.getAccountId() == null` | `FORBIDDEN` | 403 | 同上。 |
| `activeRole` 不是 `"CASHIER"` 或 `"ADMIN"` | `FORBIDDEN` | 403 | 同上。 |
| 当前用户合法但 `refundId` 不存在 | `NOT_FOUND` | 404 | 可查询 `RefundRecordRepository.findById(refundId)`；不得查询账单；不得发布事件。 |
| 审批或驳回时退款状态不是 `APPLIED` 或 `PROCESSING` | `STATE_CONFLICT` | 409 | 可查询退款；不得查询账单；不得发布事件。 |
| 人工关闭时退款状态不是 `FAILED` | `STATE_CONFLICT` | 409 | 可查询退款；不得查询账单；不得发布事件。 |
| 当前用户合法且业务成功 | 无 | 200 | 按既有规则更新退款和账单，发布对应退款事件；`operatorId` 必须来自当前账号 ID。 |

`BillingController` 不直接捕获上述异常，继续由全局异常处理输出统一 `Result.failure(...)` 响应。

## 行为契约
1. 外部退款审批入口必须绑定 `@CurrentUser`，不得再调用 `BillingApplicationService.approveRefund(Long, ApproveRefundRequest)`。
2. 外部退款驳回入口必须绑定 `@CurrentUser`，不得再调用 `BillingApplicationService.rejectRefund(Long, RejectRefundRequest)`。
3. 外部退款人工关闭入口必须绑定 `@CurrentUser`，不得再调用 `BillingApplicationService.closeFailedRefund(Long, CloseRefundRequest)`。
4. 外部操作员服务方法的第一步必须是 `requireBillingOperator(currentUser)`；授权失败必须发生在任何退款仓库、账单仓库或 outbox 访问前。
5. `requireBillingOperator(...)` 只允许 `activeRole` 为 `"CASHIER"` 或 `"ADMIN"`，并要求 `accountId` 非空；不根据 `roles` 集合中是否包含角色来替代 `activeRole` 判断。
6. 外部路径写入 `RefundRecord.operatorId` 时必须使用 `String.valueOf(currentUser.getAccountId())`；请求体中的 `operatorId` 只能作为 DTO 兼容字段存在，不得参与授权、审计事实或外部操作人事实。
7. `ApproveRefundRequest.simulateFailure` 保持既有语义：为 `true` 时将退款置为 `FAILED` 并设置 `processedAt`，不推进账单退款金额，不发布 `RefundSucceededEvent`；外部路径该失败记录的 `operatorId` 仍来自当前账号 ID。
8. `ApproveRefundRequest.note` 保持既有语义；本轮不新增 note 持久化字段或事件 payload。
9. `RejectRefundRequest.rejectReason` 保持既有业务语义，继续写入 `RefundRecord.rejectReason`。
10. `CloseRefundRequest.reason` 与 `CloseRefundRequest.allowArchive` 保持既有业务语义，继续写入 `manualCloseReason` 和 `allowArchive`。
11. 授权通过后，审批、驳回和人工关闭必须保持既有退款状态冲突、账单状态更新、退款金额累计和事件发布契约。
12. 内部 `InternalBillingController` 通过 service token scope 调用的退款审批、驳回和人工关闭路径保持现状，不在本轮追加用户 JWT 约束。
13. 发票和日结相关外部接口即使仍在同一 `BillingController` 中，也不在本轮改变授权行为，避免扩大任务范围。

## 依赖关系
- 依赖 `com.neusoft.cloudclinic.common.security.CurrentUser` 和 `CurrentUserInfo` 作为 Controller 当前用户注入机制。
- 依赖 `BillingJwtAuthenticationFilter`、`CurrentUserHolderCleanupFilter` 和 MVC 参数解析器在运行时提供当前用户；本轮不修改这些组件。
- 依赖 `CurrentUserInfo.getActiveRole()` 判断当前 JWT 活动角色。
- 依赖 `CurrentUserInfo.getAccountId()` 生成外部退款处理操作人事实。
- 依赖 `RefundRecordRepository.findById(Long)` 作为退款记录事实源。
- 依赖 `ChargeBillRepository.findById(Long)` 作为账单事实源。
- 依赖 `BillingOutboxEventPublisher.publish(...)` 保持 `RefundSucceededEvent`、`RefundRejectedEvent` 和 `RefundManuallyClosedEvent` 发布契约。
- 依赖 `InternalBillingController` 继续调用遗留无当前用户服务方法，保持服务间调用兼容性。

## 验收
编码完成后需至少执行：

```bash
cd /root/work/backend-services
mvn -pl billing-service -Dtest=BillingControllerTest,BillingApplicationServiceTest test
```

最终执行：

```bash
cd /root/work/backend-services
mvn -pl billing-service test
```

通过标准：
1. `BillingControllerTest` 证明外部退款审批、驳回和人工关闭入口均绑定 `@CurrentUser` 并调用操作员绑定服务方法。
2. `BillingControllerTest` 证明三个外部入口不再调用遗留无当前用户服务方法。
3. `BillingApplicationServiceTest` 证明 `CASHIER` 与 `ADMIN` 可执行外部退款处理动作。
4. `BillingApplicationServiceTest` 证明空当前用户、非收费/管理员角色、缺失 `accountId` 均返回 `FORBIDDEN`，且不读取退款、不读取账单、不发布事件。
5. `BillingApplicationServiceTest` 证明外部路径写入退款记录的 `operatorId` 来自当前账号 ID，而不是请求体 `operatorId`。
6. `BillingApplicationServiceTest` 证明审批、驳回、人工关闭继续保持既有状态冲突、账单状态更新和事件发布契约。
7. 既有内部/遗留退款处理测试继续通过，证明 `InternalBillingController` 依赖的无当前用户路径未被破坏。
