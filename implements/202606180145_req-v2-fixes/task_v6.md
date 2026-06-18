# 任务指令（v6）

## 动作
NEW

## 任务描述
修复 billing-service 外部退款审批、驳回和人工关闭入口的收费员/管理员授权边界，并将操作人事实绑定到当前 JWT。预期修改：

- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`

本轮范围限定为外部 REST 退款处理入口：

- `POST /api/billing/refunds/{refundId}/approve`
- `POST /api/billing/refunds/{refundId}/reject`
- `POST /api/billing/refunds/{refundId}/manual-close`

发票开具、发票列表、发票重打、日结生成、日结查询和日结确认的收费员/管理员授权后续单独拆分。

## 选择理由
v3 到 v5 已完成 billing-service 的 JWT 接入、账单患者读写本人校验和患者退款申请/列表本人校验。当前剩余的同一资金事实源高风险缺口是退款审批、驳回和人工关闭入口仍只要求任意已认证用户即可调用，并继续使用请求体中的 `operatorId` 作为操作人事实。

退款处理会推进 `RefundRecord` 状态、账单退款金额与账单状态，并发布 `RefundSucceededEvent`、`RefundRejectedEvent` 或 `RefundManuallyClosedEvent`。它应只允许当前登录角色为 `CASHIER` 或 `ADMIN` 的账号操作；患者、医生、护士、其他角色、空当前用户或缺失账号 ID 不得读取退款记录、不得修改账单、不得发布退款事件。

## 任务上下文
需求要求 billing-service 外部 REST 接口从匿名或参数驱动访问改为已认证访问；患者只能操作本人账单和费用；收费员和管理员才能处理退款审批、发票、日结等工作台动作。凡是影响资金、费用和事件链路的能力，必须由服务端权限校验和服务端事实推进，不能依赖前端传入的布尔值或操作人字段。

本轮应建立退款处理工作台的最小授权闭环：

1. 外部 `BillingController` 的退款审批、驳回和人工关闭方法必须接收 `@CurrentUser CurrentUserInfo currentUser`。
2. 外部 Controller 必须调用带当前用户的服务方法，例如 `approveRefundForOperator(...)`、`rejectRefundForOperator(...)`、`closeFailedRefundForOperator(...)`，不得继续直接调用遗留无当前用户方法。
3. 服务层必须新增并复用收费员/管理员校验，例如 `requireBillingOperator(CurrentUserInfo currentUser)`。
4. 允许角色限定为当前 JWT 的 `activeRole` 为 `CASHIER` 或 `ADMIN`；`currentUser == null`、`accountId == null`、`activeRole` 不是上述角色时抛出 `BusinessException(ErrorCode.FORBIDDEN)`。
5. 授权失败必须发生在任何 `RefundRecordRepository`、`ChargeBillRepository` 或 `BillingOutboxEventPublisher` 访问前。
6. 授权通过后复用现有退款审批、驳回和人工关闭业务规则，保持退款状态冲突、账单状态更新和事件发布契约。
7. 外部操作人事实应来自当前 JWT，例如使用 `String.valueOf(currentUser.getAccountId())` 写入 `RefundRecord.operatorId`；请求体中的 `operatorId` 不得作为外部授权或操作人事实。
8. `ApproveRefundRequest.simulateFailure`、`ApproveRefundRequest.note`、`RejectRefundRequest.rejectReason`、`CloseRefundRequest.reason` 和 `CloseRefundRequest.allowArchive` 保持既有业务语义。
9. `InternalBillingController` 通过 service token scope 调用的内部退款审批、驳回和人工关闭路径保持现状，不在本轮追加用户 JWT 约束。

## 已有代码上下文
`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java` 已经对 `/api/billing/**` 配置 `.anyRequest().authenticated()`，并由 `BillingJwtAuthenticationFilter` 解析 JWT、写入 `CurrentUserHolder` 和 Spring Security `Authentication`。该配置目前只保证外部 billing 接口有登录态，不区分患者、收费员或管理员角色。

`BillingController` 已在账单列表、账单详情、支付、患者退款申请和患者退款列表中使用 `@CurrentUser CurrentUserInfo`，并分别调用 `listForCurrentPatient(...)`、`getForCurrentPatient(...)`、`payForCurrentPatient(...)`、`applyRefundForCurrentPatient(...)` 和 `listRefundsForCurrentPatient(...)`。但 `approveRefund(...)`、`rejectRefund(...)` 和 `closeRefund(...)` 仍没有当前用户参数。

`BillingApplicationService` 已有 `requirePatientId(CurrentUserInfo)` 与 `requirePatientOwnership(ChargeBill, Long)` 可作为校验顺序参考。现有 `approveRefund(Long, ApproveRefundRequest)`、`rejectRefund(Long, RejectRefundRequest)` 和 `closeFailedRefund(Long, CloseRefundRequest)` 会读取退款、校验退款状态、读取账单、更新退款与账单状态并发布对应事件，但没有当前用户授权校验。

`ApproveRefundRequest`、`RejectRefundRequest` 和 `CloseRefundRequest` 都包含 `operatorId` 字段；该字段当前被服务层直接写入退款记录。外部接口整改后，操作人事实应来自 `CurrentUserInfo.accountId`，而不是客户端请求体。

`InternalBillingController` 的退款处理入口受 `ServiceTokenGuard.requireScope(...)` 保护，并继续调用无当前用户的遗留服务方法；该内部路径应保持不变，避免破坏服务间调用。

`BillingControllerTest` 当前测试患者入口的当前用户绑定，`CurrentUserResolverConfig.TEST_USER` 是 `PATIENT`。本轮需要为 `CASHIER` 或 `ADMIN` 增加测试用户并验证退款处理外部入口调用带当前用户的新服务方法，且不再调用遗留无当前用户服务方法。

`BillingApplicationServiceTest` 当前已有 `refundCanSucceedRejectOrManuallyCloseAndPublishesEvents` 覆盖遗留无当前用户退款处理成功路径；该测试可继续保留。需要新增带当前用户的退款审批、驳回和人工关闭测试，覆盖允许角色、拒绝角色、空当前用户、缺失账号 ID、授权失败无副作用，以及外部操作人来自当前账号 ID。
