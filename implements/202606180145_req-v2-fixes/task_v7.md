# 任务指令（v7）

## 动作
NEW

## 任务描述
修复 billing-service 外部发票开具、发票列表和发票重打入口的收费员/管理员授权边界，并将发票开具与重打的操作人事实绑定到当前 JWT。预期修改：

- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`

本轮覆盖外部发票入口：

- `POST /api/billing/charge-bills/{chargeBillId}/invoices`
- `GET /api/billing/charge-bills/{chargeBillId}/invoices`
- `POST /api/billing/invoices/{invoiceId}/reprint`

日结生成、查询和确认入口的收费员/管理员授权留给后续任务拆分。

本轮不新增发票显式操作人字段，不新增 Flyway 迁移，不调整 `InvoiceResponse` 字段结构。发票操作人事实复用现有审计机制：

- 发票开具：`invoice_record.created_by` 与 `invoice_record.updated_by` 必须由当前 JWT 的 `accountId` 写入。
- 发票重打：`invoice_record.updated_by` 必须由当前 JWT 的 `accountId` 更新。
- 发票列表：只做收费员/管理员授权和查询，不产生新的审计写入。

## 选择理由
患者账单、支付、患者退款和退款处理工作台入口已经完成 JWT 事实绑定；v6 验证通过后，billing-service 中仍暴露在同一外部 Controller 下的资金相关缺口是发票和日结。发票开具、发票查询和发票重打属于收费事实和后续日结口径的一部分，不能允许任意已认证用户仅凭业务 ID 查询或推进，也不能让客户端 `operatorId` 成为服务端审计事实。

本轮先处理发票入口，范围小于同时改动发票和日结，更符合“一次一个任务”的粒度要求；日结的统计口径、确认人绑定和事件审计后续单独处理。

操作人事实选择复用 `BaseEntity.createdBy/updatedBy` 的原因是：`InvoiceRecord` 已继承 `BaseEntity`，`invoice_record` 表已有 `created_by`/`updated_by` 列，`JpaAutoConfiguration` 已通过 `CurrentUserHolder.get().getAccountId()` 提供 JPA Auditing 的审计人。相比新增 `issuedBy`、`lastPrintedBy` 字段和迁移，复用现有审计机制更贴合当前代码结构，也能满足“服务端事实”和“请求体 operatorId 不作为审计事实”的本轮目标。

## 任务上下文
需求要求 billing-service 外部 REST 接口从匿名或参数驱动访问改为已认证访问；患者只能查询或操作本人账单、费用、通知和取药相关信息；收费员和管理员才能处理退款审批、发票、日结等工作台动作。费用日结、发票和资金审计属于 billing 事实源，不能只停留在“能确认日结”的概括能力。

本轮应满足：

1. 外部发票开具、发票列表和发票重打入口必须接收 `@CurrentUser CurrentUserInfo currentUser`。
2. 服务层必须先校验当前用户 `activeRole` 为 `CASHIER` 或 `ADMIN`，且 `accountId` 非空；校验失败抛 `BusinessException(ErrorCode.FORBIDDEN)`。
3. 授权失败必须发生在读取账单、读取发票或发布事件前。
4. 外部开票路径不得使用 `IssueInvoiceRequest.operatorId` 作为授权、开票人或审计事实。
5. 外部开票路径的 `invoice_record.created_by` 和 `invoice_record.updated_by` 必须来自当前 JWT 的 `accountId`，通过 `CurrentUserHolder` + JPA Auditing 写入。
6. 外部重打路径的 `invoice_record.updated_by` 必须来自当前 JWT 的 `accountId`，通过 `CurrentUserHolder` + JPA Auditing 更新；`created_by` 保持原开票人事实。
7. 发票列表和重打只允许收费员或管理员访问；本轮不新增患者本人查发票入口。
8. 既有发票业务规则保持不变：只有 `PAID` 或 `REFUNDED` 账单可开票；已存在 `ISSUED` 发票时返回已有发票；只有 `ISSUED` 发票可重打并递增打印次数。
9. 本轮不调整日结生成、查询、确认接口，也不改动退款、支付和患者账单入口的现有行为。

## 已有代码上下文
`BillingController` 当前发票入口不接收当前用户：

- `issueInvoice(@PathVariable Long chargeBillId, @Valid @RequestBody(required = false) IssueInvoiceRequest request)` 直接调用 `billingApplicationService.issueInvoice(chargeBillId, request)`。
- `listInvoices(@PathVariable Long chargeBillId)` 直接调用 `billingApplicationService.listInvoices(chargeBillId)`。
- `reprintInvoice(@PathVariable Long invoiceId)` 直接调用 `billingApplicationService.reprintInvoice(invoiceId)`。

`BillingApplicationService` 当前已有 v6 可复用授权方法：

- `private String requireBillingOperator(CurrentUserInfo currentUser)`：要求 `currentUser != null`、`accountId != null`，且 `activeRole` 为 `CASHIER` 或 `ADMIN`；失败抛 `FORBIDDEN`，成功返回当前账号字符串。

当前发票服务方法如下：

- `issueInvoice(Long chargeBillId, IssueInvoiceRequest request)`：读取账单，校验账单状态为 `PAID` 或 `REFUNDED`，查询已有 `ISSUED` 发票，不存在则 `createInvoice(bill)`。
- `listInvoices(Long chargeBillId)`：直接按 `chargeBillId` 查询发票列表。
- `reprintInvoice(Long invoiceId)`：读取发票，要求状态为 `ISSUED`，递增 `printedCount` 并更新 `lastPrintedAt`。

`InvoiceRecord` 当前继承 `BaseEntity`，没有显式发票操作人字段：

- `BaseEntity.createdBy` 映射 `created_by`，带 `@CreatedBy`。
- `BaseEntity.updatedBy` 映射 `updated_by`，带 `@LastModifiedBy`。
- `invoice_record` 表已包含 `created_by VARCHAR(64)` 和 `updated_by VARCHAR(64)`。
- `JpaAutoConfiguration.auditorAware()` 从 `CurrentUserHolder.get().getAccountId()` 返回当前审计账号，缺失时返回 `"system"`。

因此本轮设计和编码应明确：外部 HTTP 请求正常经过 `BillingJwtAuthenticationFilter`/`CurrentUserArgumentResolver` 后，`CurrentUserHolder` 中的当前账号就是发票审计事实源；Controller 和服务层不得从 `IssueInvoiceRequest.operatorId` 推导审计人。若单元测试直接调用服务层，需要在测试中显式设置并清理 `CurrentUserHolder`，以验证审计机制输入来自当前 JWT 对应的 `CurrentUserInfo`。

`IssueInvoiceRequest` 当前为 `public record IssueInvoiceRequest(String operatorId)`，本轮不要求删除字段；外部路径不得把该字段作为授权、开票人或审计事实。

`InvoiceResponse` 当前只包含发票 ID、发票号、账单 ID、状态、开具时间、打印次数、最后打印时间和版本。本轮不要求把 `createdBy`/`updatedBy` 暴露到响应 DTO；审计事实以数据库实体审计列为准。

`BillingControllerTest` 已有 `CASHIER_TOKEN`、`ADMIN_TOKEN`、`CASHIER_USER`、`ADMIN_USER` 测试辅助；可继续扩展 Controller 测试，验证三个发票入口调用新增的操作员绑定服务方法，并不再调用遗留无当前用户方法。

`BillingApplicationServiceTest.invoiceAndSettlementFlow` 当前覆盖 `service.issueInvoice(99L, new IssueInvoiceRequest("cashier"))` 与 `service.createSettlement(...)` 的基础成功路径。编码时应将发票授权测试与日结基础测试拆开或补充独立用例，避免本轮发票整改误改日结断言。现有 `BillingApplicationServiceTest` 是 Mockito 单元测试，无法单独证明 JPA Auditing 持久化审计列；若要验证 `created_by/updated_by`，应新增或扩展合适的 JPA/Spring 测试，或在测试中捕获保存的 `InvoiceRecord` 并配合审计机制输入验证设计约束。

## 设计与编码要求

建议新增外部绑定服务方法，并保留遗留方法兼容内部或旧调用：

- `public InvoiceResponse issueInvoiceForOperator(CurrentUserInfo currentUser, Long chargeBillId, IssueInvoiceRequest request)`
- `public List<InvoiceResponse> listInvoicesForOperator(CurrentUserInfo currentUser, Long chargeBillId)`
- `public InvoiceResponse reprintInvoiceForOperator(CurrentUserInfo currentUser, Long invoiceId)`

三个新增方法的第一步必须调用 `requireBillingOperator(currentUser)`，授权通过后再访问 `ChargeBillRepository` 或 `InvoiceRecordRepository`。

外部 Controller 必须改调新增 `ForOperator` 方法：

- `issueInvoice(currentUser, chargeBillId, request)` -> `issueInvoiceForOperator(currentUser, chargeBillId, request)`
- `listInvoices(currentUser, chargeBillId)` -> `listInvoicesForOperator(currentUser, chargeBillId)`
- `reprintInvoice(currentUser, invoiceId)` -> `reprintInvoiceForOperator(currentUser, invoiceId)`

遗留方法保持兼容：

- `issueInvoice(Long chargeBillId, IssueInvoiceRequest request)` 可继续存在，并保持既有业务语义。
- `listInvoices(Long chargeBillId)` 可继续存在，并保持既有业务语义。
- `reprintInvoice(Long invoiceId)` 可继续存在，并保持既有业务语义。

审计绑定要求：

- 不新增 `issuedBy`、`lastPrintedBy`、`operatorId` 等发票字段。
- 不新增 `invoice_record` 表迁移。
- 不修改 `InvoiceResponse` 字段结构。
- 外部路径必须依赖 `CurrentUserHolder`/JPA Auditing 将当前账号写入 `BaseEntity.createdBy/updatedBy`。
- `IssueInvoiceRequest.operatorId` 只能作为兼容字段透传到 DTO，不得传入任何审计上下文，不得写入发票实体字段，不得用于授权判断。

如果编码过程中发现当前请求链路不会在发票服务事务提交前保持 `CurrentUserHolder`，必须优先修复链路或测试配置，使 `BillingJwtAuthenticationFilter`/`CurrentUserArgumentResolver` 到 JPA Auditing 的审计事实链路成立；不得退回使用请求体 `operatorId`。

## 测试要求

Controller 测试应覆盖：

- `POST /api/billing/charge-bills/{chargeBillId}/invoices` 携带 `CASHIER_TOKEN` 后调用 `issueInvoiceForOperator(CASHIER_USER, chargeBillId, request)`，且不调用 `issueInvoice(chargeBillId, request)`。
- `GET /api/billing/charge-bills/{chargeBillId}/invoices` 携带 `CASHIER_TOKEN` 后调用 `listInvoicesForOperator(CASHIER_USER, chargeBillId)`，且不调用 `listInvoices(chargeBillId)`。
- `POST /api/billing/invoices/{invoiceId}/reprint` 携带 `CASHIER_TOKEN` 后调用 `reprintInvoiceForOperator(CASHIER_USER, invoiceId)`，且不调用 `reprintInvoice(invoiceId)`。
- 至少覆盖 `ADMIN_TOKEN` 可访问其中一个发票入口。
- 请求体包含 `operatorId="client"` 时，Controller 只把 DTO 传给服务层，不把该字段作为当前用户或审计事实来源。

服务层单元测试应覆盖：

- `issueInvoiceForOperator(...)` 允许 `CASHIER` 和 `ADMIN`，并在授权通过后复用既有开票规则。
- `listInvoicesForOperator(...)` 只允许 `CASHIER` 和 `ADMIN`，授权失败时不查询 `InvoiceRecordRepository`。
- `reprintInvoiceForOperator(...)` 只允许 `CASHIER` 和 `ADMIN`，授权失败时不查询 `InvoiceRecordRepository`。
- `currentUser == null`、非收费/管理员 `activeRole`、`accountId == null` 时抛 `FORBIDDEN`，并且不读取账单、不读取发票、不发布事件。
- `IssueInvoiceRequest.operatorId="client"` 不参与授权、不参与审计事实、不改变发票业务规则。
- 已存在 `ISSUED` 发票时返回已有发票，不新建重复发票。
- 非 `PAID`/`REFUNDED` 账单开票继续抛 `STATE_CONFLICT`。
- 非 `ISSUED` 发票重打继续抛 `STATE_CONFLICT`。

审计事实测试应覆盖：

- 外部开票路径在 `CurrentUserHolder` 持有 `accountId=1001` 的当前用户时，新建 `InvoiceRecord.createdBy` 和 `updatedBy` 最终为 `"1001"`，即使 `IssueInvoiceRequest.operatorId="client"`。
- 外部重打路径在 `CurrentUserHolder` 持有 `accountId=1002` 的当前用户时，已有 `InvoiceRecord.updatedBy` 最终更新为 `"1002"`，且 `createdBy` 保持原开票账号。
- 测试结束必须清理 `CurrentUserHolder`，避免污染其他用例。

若当前测试层级无法触发真实 JPA Auditing，则设计阶段应增加合适的 JPA/Spring 测试文件；编码阶段不得以 Mockito 仓库捕获实体替代对 `@CreatedBy`/`@LastModifiedBy` 审计链路的唯一证明。

## RETRY 说明（仅 RETRY 时）
不适用。

## 修订说明（v7 r2）
| 审查意见 | 修改措施 |
|---------|---------|
| 任务要求“将开票操作人事实绑定到当前 JWT”，但原任务未明确持久化或审计落点，可能只做角色校验而不证明操作人事实写入。 | 明确本轮不新增显式字段和迁移，复用 `BaseEntity.createdBy/updatedBy`、`invoice_record.created_by/updated_by`、`CurrentUserHolder` 与 JPA Auditing 作为发票开具和重打的审计事实落点。 |
| 如果选择复用审计字段，需要要求设计和测试验证当前账号 ID 能暴露给审计机制，且请求体 `operatorId` 不参与审计事实。 | 新增“设计与编码要求”和“测试要求”：外部开票必须让 `created_by/updated_by` 来自当前 JWT `accountId`，重打必须让 `updated_by` 来自当前 JWT `accountId`，并要求覆盖 `operatorId="client"` 不影响审计事实。 |
| 重打操作是否依赖 `updated_by` 记录当前账号不清晰。 | 明确重打不新增 `lastPrintedBy` 字段，依赖 `invoice_record.updated_by` 记录当前重打账号，且测试需验证 `updatedBy` 更新为当前账号并保留原 `createdBy`。 |
