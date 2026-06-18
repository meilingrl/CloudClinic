# 任务指令（v8）

## 动作
NEW

## 任务描述
修复 `billing-service` 外部日结生成、日结查询和日结确认入口的收费员/管理员授权边界，并将日结确认人事实绑定到当前 JWT。

预期修改文件：

- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`

本轮范围限定为外部 REST 入口的授权与当前操作人事实绑定：

- `POST /api/billing/settlements`
- `GET /api/billing/settlements/{settlementId}`
- `POST /api/billing/settlements/{settlementId}/confirm`

建议新增服务方法：

- `createSettlementForOperator(CurrentUserInfo currentUser, CreateSettlementRequest request)`
- `getSettlementForOperator(CurrentUserInfo currentUser, Long settlementId)`
- `confirmSettlementForOperator(CurrentUserInfo currentUser, Long settlementId, ConfirmSettlementRequest request)`

三个新增方法必须先调用既有 `requireBillingOperator(CurrentUserInfo currentUser)`，授权通过后再复用既有日结业务规则。`confirmSettlementForOperator(...)` 写入 `SettlementRecord.confirmedBy` 时必须使用当前 JWT 的 `accountId` 字符串，不能使用请求体 `ConfirmSettlementRequest.operatorId`。

本轮不处理日结口径增强、发票金额统计、人工关闭退款口径、差异调整确认、日结导出审计或新增事件类型；这些能力后续单独拆分。

## 选择理由
v7 已完成 billing-service 发票工作台入口的收费员/管理员授权，患者账单、支付、患者退款、退款处理和发票入口的 JWT 事实绑定已经闭合。当前同一资金事实源下仍未处理的是日结生成、查询和确认入口。

日结属于收费和资金审计事实，不能由任意已认证用户生成、读取或确认，也不能继续信任客户端传入的 `operatorId` 作为确认人。先补齐日结入口的收费员/管理员边界，可以完成 billing-service 外部资金工作台核心入口的基础授权闭环，再继续推进日结统计口径和审计事件增强。

## 任务上下文
需求要求 billing-service 的收费、退款审批、发票、日结等工作台动作必须由收费员或管理员执行，且事实来源应来自当前登录账号。费用日结、发票和资金审计属于 billing 事实源，日结需要支持可解释的审计口径，并在后续任务中覆盖发票、退款、人工关闭退款、差异调整和导出。

本轮仅处理日结入口安全边界：

- 外部日结生成必须要求当前用户为 `CASHIER` 或 `ADMIN`。
- 外部日结查询必须要求当前用户为 `CASHIER` 或 `ADMIN`。
- 外部日结确认必须要求当前用户为 `CASHIER` 或 `ADMIN`。
- 当前用户缺失、`activeRole` 不是 `CASHIER`/`ADMIN` 或 `accountId` 缺失时，应抛出 `BusinessException(ErrorCode.FORBIDDEN)`。
- 授权失败必须发生在读取 `SettlementRecordRepository`、读取付款/退款仓库、保存日结或发布 outbox 事件之前。
- `ConfirmSettlementRequest.operatorId` 仅保留兼容字段，不得作为外部确认人、授权依据或审计事实来源。

## 已有代码上下文
`BillingController` 当前三个日结入口仍未绑定当前用户：

- `createSettlement(@Valid @RequestBody CreateSettlementRequest request)` 直接调用 `billingApplicationService.createSettlement(request)`。
- `getSettlement(@PathVariable Long settlementId)` 直接调用 `billingApplicationService.getSettlement(settlementId)`。
- `confirmSettlement(@PathVariable Long settlementId, @Valid @RequestBody(required = false) ConfirmSettlementRequest request)` 直接调用 `billingApplicationService.confirmSettlement(settlementId, request)`。

`BillingApplicationService` 中已有可复用授权方法：

- `requireBillingOperator(CurrentUserInfo currentUser)` 要求 `currentUser != null`、`accountId != null`，且 `activeRole` 为 `CASHIER` 或 `ADMIN`，否则抛 `FORBIDDEN`；成功时返回 `String.valueOf(accountId)`。

现有日结业务方法：

- `createSettlement(CreateSettlementRequest request)` 先按 `settlementDate` 查已有日结，不存在则调用 `createNewSettlement(...)`，后者读取支付和退款记录，保存 `SettlementRecord` 并发布 `SettlementGeneratedEvent`。
- `getSettlement(Long settlementId)` 读取日结并转换响应。
- `confirmSettlement(Long settlementId, ConfirmSettlementRequest request)` 读取日结，要求状态为 `GENERATED`，设置 `CONFIRMED`、`confirmedAt`，当前将 `confirmedBy` 写为 `request == null ? null : request.operatorId()`，并发布 `SettlementLockedEvent`。

`BillingControllerTest` 已有 `CurrentUserResolverConfig.CASHIER_TOKEN`、`ADMIN_TOKEN`、`CASHIER_USER` 和 `ADMIN_USER`，可直接用于日结入口当前用户绑定测试。

`BillingApplicationServiceTest` 已通过 Mockito 覆盖日结基础流程，`invoiceAndSettlementFlow` 当前直接调用遗留 `createSettlement(new CreateSettlementRequest(date))` 并断言 `SettlementGeneratedEvent`。本轮应补充 `ForOperator` 方法的授权成功、授权失败无副作用、确认人忽略请求体 `operatorId` 和既有状态规则复用测试，同时保持遗留方法兼容。

## 测试要求
至少覆盖以下行为：

1. Controller 的 `POST /api/billing/settlements` 使用 `@CurrentUser` 调用 `createSettlementForOperator(currentUser, request)`，并不再调用遗留 `createSettlement(request)`。
2. Controller 的 `GET /api/billing/settlements/{settlementId}` 使用 `@CurrentUser` 调用 `getSettlementForOperator(currentUser, settlementId)`，并不再调用遗留 `getSettlement(settlementId)`。
3. Controller 的 `POST /api/billing/settlements/{settlementId}/confirm` 使用 `@CurrentUser` 调用 `confirmSettlementForOperator(currentUser, settlementId, request)`，并不再调用遗留 `confirmSettlement(settlementId, request)`。
4. `CASHIER` 和 `ADMIN` 均可访问至少一个日结入口。
5. `createSettlementForOperator(...)`、`getSettlementForOperator(...)`、`confirmSettlementForOperator(...)` 在 `currentUser == null`、非收费角色或 `accountId == null` 时抛 `FORBIDDEN`，且不访问相关仓库、不保存日结、不发布 outbox 事件。
6. `confirmSettlementForOperator(...)` 授权通过后将 `SettlementRecord.confirmedBy` 写为当前账号字符串，例如 `"1001"` 或 `"1002"`，并忽略请求体 `operatorId="client"`。
7. `confirmSettlementForOperator(...)` 继续复用既有状态规则：非 `GENERATED` 状态抛 `STATE_CONFLICT`，不得发布 `SettlementLockedEvent`。
8. `createSettlementForOperator(...)` 继续复用既有幂等生成规则：同一 `settlementDate` 已存在时返回已有日结，不重复保存和发布生成事件；不存在时按既有规则创建并发布 `SettlementGeneratedEvent`。

建议验证命令：

```bash
cd /root/work/backend-services && mvn -pl billing-service test
```
