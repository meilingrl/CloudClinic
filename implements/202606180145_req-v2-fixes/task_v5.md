# 任务指令（v5）

## 动作
NEW

## 任务描述
修复 billing-service 患者侧退款申请和退款列表入口的当前用户绑定与本人账单归属校验。

预期修改范围：
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java`
- `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java`

本轮只处理患者侧退款申请和退款列表：
- `POST /api/billing/charge-bills/{chargeBillId}/refunds`
- `GET /api/billing/charge-bills/{chargeBillId}/refunds`

退款审批、退款驳回、退款人工关闭、发票、发票重打、日结生成和日结确认的收费员/管理员角色授权，留给后续任务拆分，不在本轮混入。

## 选择理由
v3/v4 已完成 billing-service 外部账单列表、详情和支付入口的 JWT 认证、`@CurrentUser` 绑定、患者本人校验和空 Bearer 边界修复，收费账单患者侧主读写路径已经可验证。

但同一患者账单域内，退款申请和退款列表仍然只按路径 `chargeBillId` 访问，服务层只校验账单支付状态、退款状态和金额，不校验当前用户是否为患者本人。继续推进更大的退款审批、发票、日结或事件链路前，应先把患者可直接触发的退款入口收敛到服务端 JWT 事实，避免任意已认证用户通过猜测账单 ID 申请或读取他人退款记录。

## 任务上下文
需求文档要求：
- billing-service 外部 REST 接口必须从匿名或参数驱动访问改为已认证访问。
- 患者只能查询或操作本人账单、费用、通知和取药相关信息。
- 凡是影响资金、费用和患者隐私的能力，必须由服务端事实和服务端权限校验推进，不能依赖客户端传入的布尔值或业务 ID。
- 退款和退药必须遵守 billing 事实源边界，任何服务不能自行宣告退款完成。

审查结论指出：
- billing 公共 REST 接口曾缺少用户鉴权和本人/角色校验。
- 退款审批、发票、日结等资金相关接口需要按患者、收费员、管理员角色隔离。
- R3 任务已先修复患者账单列表、详情和支付入口；本轮继续处理患者可触达的退款申请和退款列表，角色工作台接口后续拆分。

本轮行为要求：
1. `BillingController.applyRefund(...)` 增加 `@CurrentUser CurrentUserInfo currentUser` 参数，并调用新的患者绑定服务方法。
2. `BillingController.listRefunds(...)` 增加 `@CurrentUser CurrentUserInfo currentUser` 参数，并调用新的患者绑定服务方法。
3. `BillingApplicationService` 新增或调整患者侧退款方法，例如：
   - `applyRefundForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId, ApplyRefundRequest request)`
   - `listRefundsForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId)`
4. 患者侧退款方法必须复用现有 `requirePatientId(currentUser)` 与 `requirePatientOwnership(bill, patientId)` 契约。
5. 当前用户为空、activeRole 不是 `PATIENT`、`patientId` 缺失时，应返回 `FORBIDDEN`，并且不应查询或写入退款记录。
6. 账单不存在时保持 `NOT_FOUND`。
7. 账单属于其他患者时返回 `FORBIDDEN`，不得保存 `RefundRecord`，不得发布退款事件。
8. 自己的账单退款申请仍保持既有业务规则：仅 `PAID` 或 `REFUNDING` 可申请；存在待处理退款时冲突；退款金额不得超过剩余可退金额；成功后创建 `RefundRecord`、账单置为 `REFUNDING`、发布 `RefundAppliedEvent`。
9. 自己的账单退款列表应先校验账单存在和归属，再按 `chargeBillId` 返回退款记录；不得允许患者通过他人 `chargeBillId` 读取退款记录。
10. 不要求本轮移除原有内部或遗留服务方法，但外部 Controller 不应继续直接调用不带当前用户的患者退款入口。

## 已有代码上下文
`BillingSecurityConfig` 已将外部请求改为 authenticated，并注册：
- `BillingJwtAuthenticationFilter`
- `JsonAuthenticationEntryPoint`
- `CurrentUserHolderCleanupFilter`

`BillingController` 现状：
- `list(@CurrentUser CurrentUserInfo currentUser)` 已调用 `listForCurrentPatient(currentUser)`。
- `get(@CurrentUser CurrentUserInfo currentUser, Long chargeBillId)` 已调用 `getForCurrentPatient(currentUser, chargeBillId)`。
- `pay(@CurrentUser CurrentUserInfo currentUser, Long chargeBillId, PayChargeBillRequest request)` 已调用 `payForCurrentPatient(currentUser, chargeBillId, request)`。
- `applyRefund(Long chargeBillId, ApplyRefundRequest request)` 当前没有 `@CurrentUser`。
- `listRefunds(Long chargeBillId)` 当前没有 `@CurrentUser`。

`BillingApplicationService` 现有可复用方法：
- `private Long requirePatientId(CurrentUserInfo currentUser)`：要求当前用户为 `PATIENT` 且存在 `patientId`，否则抛 `BusinessException(ErrorCode.FORBIDDEN)`。
- `private void requirePatientOwnership(ChargeBill bill, Long currentPatientId)`：账单 `patientId` 与当前患者不一致时抛 `FORBIDDEN`。
- `getForCurrentPatient(...)` 和 `payForCurrentPatient(...)` 已体现先取当前患者、再取账单、再校验归属的模式。

`BillingApplicationService.applyRefund(Long chargeBillId, ApplyRefundRequest request)` 当前流程：
- `requireBill(chargeBillId)`
- 校验账单状态为 `PAID` 或 `REFUNDING`
- 校验没有 `APPLIED` 或 `PROCESSING` 待处理退款
- 校验申请金额不超过剩余可退金额
- 查询最近一次支付记录
- 创建 `RefundRecord`
- 设置 `refund.patientId = bill.patientId`
- 设置 `refund.operatorId = request.operatorId`
- 设置账单状态为 `REFUNDING`
- 发布 `RefundAppliedEvent`

`BillingApplicationService.listRefunds(Long chargeBillId)` 当前直接查询：
- `refundRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(chargeBillId)`

测试现状：
- `BillingControllerTest` 已覆盖账单列表忽略 `patientId` 查询参数、详情和支付都绑定 `@CurrentUser`。
- `BillingApplicationServiceTest` 已覆盖患者账单列表、详情、支付的本人校验与越权拒绝。
- `refundCanSucceedRejectOrManuallyCloseAndPublishesEvents` 已覆盖既有退款正向流程，但没有患者本人归属边界。

建议验收命令：

```bash
cd /root/work/backend-services
mvn -pl billing-service -Dtest=BillingControllerTest,BillingApplicationServiceTest test
mvn -pl billing-service test
```
