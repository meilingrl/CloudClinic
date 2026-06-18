# 详细设计（v5）

## 概述
本轮设计修复 `billing-service` 患者侧退款申请和退款列表入口的当前用户绑定与本人账单归属校验。范围限定为外部 REST 入口：

- `POST /api/billing/charge-bills/{chargeBillId}/refunds`
- `GET /api/billing/charge-bills/{chargeBillId}/refunds`

实现后，外部 `BillingController` 必须通过 `@CurrentUser CurrentUserInfo currentUser` 获取当前登录主体，并调用患者绑定服务方法。服务层必须先复用 `requirePatientId(currentUser)` 校验当前用户为 `PATIENT` 且存在 `patientId`，再查询账单并复用 `requirePatientOwnership(bill, patientId)` 校验账单归属。当前用户为空、非患者角色或缺少 `patientId` 时返回 `FORBIDDEN`，且不得查询或写入退款记录；账单不存在时保持 `NOT_FOUND`；账单属于其他患者时返回 `FORBIDDEN`，且不得保存 `RefundRecord`、不得发布退款事件、不得返回他人退款列表。

本轮不修改退款审批、退款驳回、退款人工关闭、发票、发票重打、日结生成和日结确认等收费员/管理员工作台入口；不移除 `applyRefund(Long, ApplyRefundRequest)` 与 `listRefunds(Long)` 这类内部或遗留服务方法；不改变退款申请金额、账单状态、待处理退款冲突、支付记录读取、事件 payload 和响应 DTO 的既有业务规则。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java` | 修改 | 为患者侧退款申请和退款列表 Controller 方法增加 `@CurrentUser CurrentUserInfo currentUser` 参数，并改调患者绑定服务方法。 |
| `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java` | 修改 | 新增患者侧退款申请和退款列表服务方法；复用现有患者身份与账单归属校验；将原有退款申请业务规则抽取为接收已校验 `ChargeBill` 的私有方法，避免复制状态和事件逻辑。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 修改 | 补充 Controller 层退款申请和退款列表绑定当前用户的测试，并断言不再调用无当前用户的外部患者退款入口。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 修改 | 补充服务层患者侧退款申请和退款列表的本人账单、非患者、缺失 patientId、空当前用户、账单不存在、他人账单越权和无副作用测试。 |

## 类型定义

### BillingController
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.billing.controller`  
**职责**：暴露 billing-service 外部 REST API，将患者侧账单、支付和退款请求绑定到当前认证用户。

**构造方式**：
| 构造器签名 | 说明 |
|-----------|------|
| `public BillingController(BillingApplicationService billingApplicationService)` | 保持不变。 |

**本轮调整公开接口**：
| 方法签名 | 路由 | 行为 |
|---------|------|------|
| `public Result<RefundResponse> applyRefund(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId, @Valid @RequestBody ApplyRefundRequest request)` | `POST /api/billing/charge-bills/{chargeBillId}/refunds` | 调用 `billingApplicationService.applyRefundForCurrentPatient(currentUser, chargeBillId, request)`。 |
| `public Result<List<RefundResponse>> listRefunds(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId)` | `GET /api/billing/charge-bills/{chargeBillId}/refunds` | 调用 `billingApplicationService.listRefundsForCurrentPatient(currentUser, chargeBillId)`。 |

**保持不变接口**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `public Result<List<ChargeBillResponse>> list(@CurrentUser CurrentUserInfo currentUser)` | 保持调用 `listForCurrentPatient(currentUser)`。 |
| `public Result<ChargeBillResponse> get(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId)` | 保持调用 `getForCurrentPatient(currentUser, chargeBillId)`。 |
| `public Result<PaymentResponse> pay(@CurrentUser CurrentUserInfo currentUser, @PathVariable Long chargeBillId, @Valid @RequestBody PayChargeBillRequest request)` | 保持调用 `payForCurrentPatient(currentUser, chargeBillId, request)`。 |
| `approveRefund(...)`、`rejectRefund(...)`、`closeRefund(...)`、`issueInvoice(...)`、`listInvoices(...)`、`reprintInvoice(...)`、`createSettlement(...)`、`getSettlement(...)`、`confirmSettlement(...)` | 本轮不调整授权和服务方法，后续任务单独处理。 |

**依赖导入**：
`BillingController` 已有 `CurrentUser`、`CurrentUserInfo`、`ApplyRefundRequest`、`RefundResponse` 和 `List` 导入，本轮无需新增类型依赖，只调整方法参数与服务调用目标。

### BillingApplicationService
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：实现 billing 账单、支付、退款、发票和日结应用服务；本轮新增患者本人退款访问边界。

**现有依赖字段**：保持不变。

| 字段 | 类型 | 本轮用途 |
|------|------|----------|
| `private final ChargeBillRepository chargeBillRepository` | `ChargeBillRepository` | 根据 `chargeBillId` 查询账单事实源，用于存在性和患者归属校验。 |
| `private final PaymentRecordRepository paymentRecordRepository` | `PaymentRecordRepository` | 自己账单申请退款时保持既有最近支付记录查询。 |
| `private final RefundRecordRepository refundRecordRepository` | `RefundRecordRepository` | 自己账单申请退款时检查待处理退款并保存记录；自己账单退款列表时查询记录。 |
| `private final BillingOutboxEventPublisher outboxEventPublisher` | `BillingOutboxEventPublisher` | 自己账单退款申请成功时保持发布 `RefundAppliedEvent`。 |

**新增公开接口**：
| 方法签名 | 事务 | 行为 |
|---------|------|------|
| `public RefundResponse applyRefundForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId, ApplyRefundRequest request)` | `@Transactional` | 先调用 `requirePatientId(currentUser)`；再调用 `requireBill(chargeBillId)`；再调用 `requirePatientOwnership(bill, patientId)`；通过后复用原有退款申请业务规则创建退款。 |
| `public List<RefundResponse> listRefundsForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId)` | `@Transactional(readOnly = true)` | 先调用 `requirePatientId(currentUser)`；再调用 `requireBill(chargeBillId)`；再调用 `requirePatientOwnership(bill, patientId)`；通过后调用 `refundRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(chargeBillId)` 并映射为 `RefundResponse`。 |

**保留公开接口**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `public RefundResponse applyRefund(Long chargeBillId, ApplyRefundRequest request)` | 保留给 `InternalBillingController` 或遗留调用；应委托同一私有退款创建方法，保持原有无当前用户语义和业务规则。外部患者 Controller 不得继续调用该方法。 |
| `public List<RefundResponse> listRefunds(Long chargeBillId)` | 保留现有直接按 `chargeBillId` 查询语义；外部患者 Controller 不得继续调用该方法。 |
| `public PaymentResponse payForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId, PayChargeBillRequest request)` | 保持不变，作为本轮患者校验顺序参考。 |
| `public ChargeBillResponse getForCurrentPatient(CurrentUserInfo currentUser, Long chargeBillId)` | 保持不变，作为本轮账单存在性和归属校验顺序参考。 |

**新增或调整私有方法**：
| 方法签名 | 返回/行为 |
|---------|-----------|
| `private RefundResponse applyRefundToBill(ChargeBill bill, ApplyRefundRequest request)` | 新增；承载原 `applyRefund(Long, ApplyRefundRequest)` 中账单状态校验、待处理退款检查、剩余可退金额校验、最近支付记录查询、`RefundRecord` 创建、账单状态置为 `REFUNDING`、`RefundAppliedEvent` 发布和 `RefundResponse` 映射逻辑。方法入参 `bill` 必须已经由调用方完成存在性查询；患者侧调用方还必须已完成本人归属校验。 |

**现有私有方法复用**：
| 方法签名 | 本轮约束 |
|---------|----------|
| `private Long requirePatientId(CurrentUserInfo currentUser)` | 原样复用；`currentUser == null`、`currentUser.getPatientId() == null` 或 `activeRole` 不是 `"PATIENT"` 时抛出 `BusinessException(ErrorCode.FORBIDDEN)`。患者侧退款新方法必须最先调用它。 |
| `private void requirePatientOwnership(ChargeBill bill, Long currentPatientId)` | 原样复用；账单 `patientId` 与当前患者不一致时抛出 `BusinessException(ErrorCode.FORBIDDEN)`。 |
| `private ChargeBill requireBill(Long chargeBillId)` | 原样复用；账单不存在时抛出 `BusinessException(ErrorCode.NOT_FOUND)`。 |
| `private RefundResponse toRefundResponse(RefundRecord refund)` | 原样复用。 |
| `private void publishRefund(String eventType, String routingKey, RefundRecord refund, ChargeBill bill)` | 原样复用。 |

**方法调用关系**：
| 调用方 | 调用链 |
|-------|--------|
| `BillingController.applyRefund(...)` | `applyRefundForCurrentPatient(currentUser, chargeBillId, request)` -> `requirePatientId(currentUser)` -> `requireBill(chargeBillId)` -> `requirePatientOwnership(bill, patientId)` -> `applyRefundToBill(bill, request)` |
| `InternalBillingController.applyRefund(...)` | 保持调用 `applyRefund(chargeBillId, request)` -> `requireBill(chargeBillId)` -> `applyRefundToBill(bill, request)` |
| `BillingController.listRefunds(...)` | `listRefundsForCurrentPatient(currentUser, chargeBillId)` -> `requirePatientId(currentUser)` -> `requireBill(chargeBillId)` -> `requirePatientOwnership(bill, patientId)` -> `refundRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(chargeBillId)` |

### BillingControllerTest
**形态**：JUnit 5 `@WebMvcTest` test class  
**包路径**：`com.neusoft.cloudclinic.billing.controller`  
**职责**：验证 Controller 参数绑定和服务方法选择。

**新增导入**：
| 类型 | 用途 |
|------|------|
| `com.neusoft.cloudclinic.billing.domain.RefundStatus` | 构造 `RefundResponse` 测试数据。 |
| `com.neusoft.cloudclinic.billing.dto.ApplyRefundRequest` | `argThat` 校验退款申请请求体。 |
| `com.neusoft.cloudclinic.billing.dto.RefundResponse` | 构造退款响应测试数据。 |

**新增测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void applyRefundBindsCurrentUserBillIdAndBody() throws Exception` | `POST /api/billing/charge-bills/99/refunds` 携带测试 Authorization 后返回成功；verify 调用 `applyRefundForCurrentPatient(eq(TEST_USER), eq(99L), argThat(...))`；`argThat` 校验 `amount == 5.00`、`reason == "退费"`、`operatorId == "patient"`；verify 不调用 `applyRefund(eq(99L), any())`。 |
| `void listRefundsBindsCurrentUserAndBillId() throws Exception` | `GET /api/billing/charge-bills/99/refunds` 携带测试 Authorization 后返回成功；verify 调用 `listRefundsForCurrentPatient(TEST_USER, 99L)`；verify 不调用 `listRefunds(99L)`。 |

**新增测试辅助方法**：
| 方法签名 | 返回 |
|---------|------|
| `private RefundResponse refund()` | 返回 `id=201L`、`chargeBillId=99L`、`patientId=7L`、`amount=5.00`、`status=RefundStatus.APPLIED` 的测试退款响应。 |

**既有测试保持**：
账单列表、账单详情和支付入口当前用户绑定测试保持不变，继续验证 v3/v4 已完成契约。

### BillingApplicationServiceTest
**形态**：JUnit 5 service unit test class  
**包路径**：`com.neusoft.cloudclinic.billing.application`  
**职责**：验证服务层患者身份、本人账单归属、退款业务规则复用和无副作用约束。

**新增测试方法**：
| 方法签名 | 断言 |
|---------|------|
| `void applyRefundForCurrentPatientCreatesRefundForOwnBillAndPublishesEvent()` | 账单 `patientId=7L` 且状态 `PAID`；调用 `applyRefundForCurrentPatient(patientUser(7L), 99L, request)` 成功返回 `APPLIED`；保存 `RefundRecord`；账单状态变为 `REFUNDING`；发布 `RefundAppliedEvent`。 |
| `void applyRefundForCurrentPatientRejectsNullCurrentUserBeforeRepositoryLookup()` | 调用 `applyRefundForCurrentPatient(null, 99L, request)` 抛 `FORBIDDEN`；verify `chargeBillRepository.findById(any())` 从未调用；verify `refundRecordRepository`、`paymentRecordRepository` 和 `outboxEventPublisher` 无交互或无写入。 |
| `void applyRefundForCurrentPatientRejectsNonPatientBeforeRepositoryLookup()` | 使用 `staffUserWithPatientId("DOCTOR", 7L)` 调用时抛 `FORBIDDEN`；不得查询账单，不得写退款，不得发布事件。 |
| `void applyRefundForCurrentPatientRejectsMissingPatientIdBeforeRepositoryLookup()` | 使用 `patientUser(null)` 调用时抛 `FORBIDDEN`；不得查询账单，不得写退款，不得发布事件。 |
| `void applyRefundForCurrentPatientReturnsNotFoundForMissingBill()` | 当前用户合法，`chargeBillRepository.findById(99L)` 返回空；抛 `NOT_FOUND`；不得查询或保存退款记录，不得发布事件。 |
| `void applyRefundForCurrentPatientRejectsOtherPatientBillWithoutRefundOrOutbox()` | 账单 `patientId=8L`；当前患者 `patientId=7L`；抛 `FORBIDDEN`；不得调用 `refundRecordRepository.save(...)`；不得发布 `RefundAppliedEvent`；账单状态保持原状态。 |
| `void applyRefundForCurrentPatientKeepsExistingRefundBusinessRulesForOwnBill()` | 对本人账单覆盖至少一个既有业务失败规则，例如账单状态 `UNPAID` 时抛 `STATE_CONFLICT`，并断言不保存退款、不发布事件。 |
| `void listRefundsForCurrentPatientReturnsOwnBillRefunds()` | 账单 `patientId=7L`；退款列表含 `patientId=7L` 记录；调用成功返回列表；verify 先通过账单查询后按 `chargeBillId` 调用 `findByChargeBillIdOrderByCreatedAtDesc(99L)`。 |
| `void listRefundsForCurrentPatientRejectsNullCurrentUserBeforeRepositoryLookup()` | 空当前用户抛 `FORBIDDEN`；不得查询账单；不得查询退款列表。 |
| `void listRefundsForCurrentPatientRejectsNonPatientBeforeRepositoryLookup()` | 非患者角色抛 `FORBIDDEN`；不得查询账单；不得查询退款列表。 |
| `void listRefundsForCurrentPatientRejectsMissingPatientIdBeforeRepositoryLookup()` | 患者角色但缺失 `patientId` 抛 `FORBIDDEN`；不得查询账单；不得查询退款列表。 |
| `void listRefundsForCurrentPatientReturnsNotFoundForMissingBill()` | 当前用户合法但账单不存在时抛 `NOT_FOUND`；不得查询退款列表。 |
| `void listRefundsForCurrentPatientRejectsOtherPatientBillWithoutRefundLookup()` | 账单属于其他患者时抛 `FORBIDDEN`；不得调用 `refundRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(...)`。 |

**可调整既有测试**：
| 现有测试 | 调整 |
|---------|------|
| `refundCanSucceedRejectOrManuallyCloseAndPublishesEvents` | 可保持使用 `applyRefund(99L, request)`，验证内部/遗留退款流程仍然可用；也可仅补充患者侧新测试，不强制改动该测试。 |

## 错误处理
本轮复用已有 `BusinessException` 和 `ErrorCode`，不新增错误码。

| 场景 | 错误码 | HTTP 语义 | 仓库/事件副作用 |
|------|--------|-----------|----------------|
| `currentUser == null` | `FORBIDDEN` | 403 | 不查询 `ChargeBillRepository`；不查询或保存 `RefundRecordRepository`；不查询 `PaymentRecordRepository`；不发布退款事件。 |
| `activeRole` 不是 `"PATIENT"` | `FORBIDDEN` | 403 | 同上。 |
| `currentUser.getPatientId() == null` | `FORBIDDEN` | 403 | 同上。 |
| 当前用户合法但 `chargeBillId` 不存在 | `NOT_FOUND` | 404 | 可查询 `ChargeBillRepository.findById(chargeBillId)`；不得查询或保存退款记录；不得发布退款事件。 |
| 当前用户合法但账单 `patientId` 与当前患者不一致 | `FORBIDDEN` | 403 | 可查询账单；不得查询退款列表；不得保存退款记录；不得查询最近支付记录；不得发布退款事件。 |
| 本人账单状态不是 `PAID` 或 `REFUNDING` | `STATE_CONFLICT` | 409 | 保持既有退款规则；不得保存退款记录；不得发布退款事件。 |
| 本人账单存在 `APPLIED` 或 `PROCESSING` 待处理退款 | `STATE_CONFLICT` | 409 | 保持既有退款规则；不得保存新的退款记录；不得发布新的退款事件。 |
| 本人账单申请金额超过剩余可退金额 | `STATE_CONFLICT` | 409 | 保持既有退款规则；不得保存退款记录；不得发布退款事件。 |

`BillingController` 不直接捕获上述异常，继续由全局异常处理输出统一 `Result.failure(...)` 响应。

## 行为契约
1. 外部患者退款申请入口必须绑定 `@CurrentUser`，不得再调用 `BillingApplicationService.applyRefund(Long, ApplyRefundRequest)`。
2. 外部患者退款列表入口必须绑定 `@CurrentUser`，不得再调用 `BillingApplicationService.listRefunds(Long)`。
3. 患者侧服务方法的校验顺序必须为：当前用户患者身份 -> 账单存在性 -> 账单本人归属 -> 退款业务规则或退款列表查询。
4. 当前用户为空、非患者角色或缺失 `patientId` 时，必须在任何账单、退款、支付仓库访问前失败。
5. 账单不存在时保持 `NOT_FOUND`，不得因为缺少退款记录而返回空列表或其他错误。
6. 账单属于其他患者时返回 `FORBIDDEN`；退款申请不得保存 `RefundRecord`、不得修改账单状态、不得发布 `RefundAppliedEvent`；退款列表不得读取或返回他人退款记录。
7. 自己账单退款申请必须保持既有规则：仅 `PAID` 或 `REFUNDING` 可申请；存在 `APPLIED` 或 `PROCESSING` 待处理退款时冲突；退款金额不得超过 `paidAmount - refundedAmount`；成功后创建 `RefundRecord`、设置 `patientId = bill.patientId`、账单置为 `REFUNDING`、发布 `RefundAppliedEvent`。
8. 自己账单退款列表必须先确认账单存在和归属，再按 `chargeBillId` 降序返回退款记录；不需要额外信任客户端传入 patientId，也不新增查询参数。
9. `ApplyRefundRequest.operatorId` 本轮保持既有字段语义，不用于鉴权事实；鉴权事实只来自 `CurrentUserInfo`。
10. `InternalBillingController` 通过 service token 调用的内部退款申请路径保持现状，不在本轮追加患者 JWT 约束。
11. 退款审批、驳回、人工关闭、发票和日结接口即使仍在同一 `BillingController` 中，也不在本轮改变授权行为，避免扩大任务范围。

## 依赖关系
- 依赖 `com.neusoft.cloudclinic.common.security.CurrentUser` 和 `CurrentUserInfo` 作为 Controller 当前用户注入机制。
- 依赖 `BillingJwtAuthenticationFilter`、`CurrentUserHolderCleanupFilter` 和 MVC 参数解析器在运行时提供当前用户；本轮不修改这些组件。
- 依赖 `BillingApplicationService.requirePatientId(...)` 判断患者角色和 `patientId` 完整性。
- 依赖 `BillingApplicationService.requirePatientOwnership(...)` 判断账单 `patientId` 与当前患者一致。
- 依赖 `ChargeBillRepository.findById(Long)` 作为账单存在性和归属事实源。
- 依赖 `RefundRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(Long)` 返回退款列表。
- 依赖 `RefundRecordRepository.findFirstByChargeBillIdAndStatusIn(Long, Collection<RefundStatus>)` 保持待处理退款冲突校验。
- 依赖 `PaymentRecordRepository.findFirstByChargeBillIdOrderByPaidAtDesc(Long)` 保持退款记录与最近支付记录的关联。
- 依赖 `BillingOutboxEventPublisher.publish(...)` 保持 `RefundAppliedEvent` 发布契约。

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
1. `BillingControllerTest` 证明 `applyRefund(...)` 和 `listRefunds(...)` 均绑定 `@CurrentUser` 并调用患者绑定服务方法。
2. `BillingApplicationServiceTest` 证明患者侧退款申请和退款列表均复用当前用户患者身份校验与本人账单归属校验。
3. 当前用户为空、非患者角色或缺失 `patientId` 时返回 `FORBIDDEN`，且无账单查询、退款查询、退款保存或事件发布副作用。
4. 账单不存在时返回 `NOT_FOUND`。
5. 他人账单退款申请和退款列表均返回 `FORBIDDEN`，且不写入退款、不发布退款事件、不读取他人退款记录。
6. 自己账单退款申请和退款列表保持既有业务成功路径和失败规则。
