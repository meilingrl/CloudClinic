# 测试报告（v5）

## 概述
已根据 `detail_v5.md` 的行为契约和 `code_v5.md` 的实现说明，核对 billing-service 患者侧退款申请与退款列表入口的测试覆盖。测试聚焦外部 REST 入口当前用户绑定、服务层患者身份校验、本人账单归属校验、既有退款业务规则复用和越权无副作用约束。

## 测试文件
| 文件路径 | 覆盖内容 |
|---------|----------|
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 覆盖 `POST /api/billing/charge-bills/{chargeBillId}/refunds` 和 `GET /api/billing/charge-bills/{chargeBillId}/refunds` 绑定 `@CurrentUser CurrentUserInfo`、传递 `chargeBillId` 和请求体，并调用患者绑定服务方法；断言外部患者入口不再调用无当前用户的 `applyRefund(Long, ApplyRefundRequest)` 与 `listRefunds(Long)`。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 覆盖 `applyRefundForCurrentPatient(...)` 与 `listRefundsForCurrentPatient(...)` 的本人成功路径、空当前用户、非患者角色、缺失 `patientId`、账单不存在、他人账单越权、无退款/支付/事件副作用，以及本人退款沿用既有状态冲突规则。 |

## 覆盖契约
1. 外部患者退款申请入口使用当前认证用户调用 `applyRefundForCurrentPatient(currentUser, chargeBillId, request)`，不再调用遗留 `applyRefund(chargeBillId, request)`。
2. 外部患者退款列表入口使用当前认证用户调用 `listRefundsForCurrentPatient(currentUser, chargeBillId)`，不再调用遗留 `listRefunds(chargeBillId)`。
3. 患者侧退款申请先校验当前用户为患者且具备 `patientId`，再查询账单并校验账单归属，最后复用既有退款创建规则。
4. 患者侧退款列表先校验当前用户为患者且具备 `patientId`，再查询账单并校验账单归属，最后按 `chargeBillId` 查询退款记录。
5. `currentUser == null`、`activeRole != PATIENT` 或 `patientId == null` 时返回 `FORBIDDEN`，且不查询账单、不访问退款仓库、不访问支付仓库、不发布退款事件。
6. 当前用户合法但账单不存在时返回 `NOT_FOUND`，且不查询或保存退款记录、不访问支付仓库、不发布事件。
7. 他人账单退款申请返回 `FORBIDDEN`，不保存 `RefundRecord`，不查询最近支付记录，不发布 `RefundAppliedEvent`，账单状态保持不变。
8. 他人账单退款列表返回 `FORBIDDEN`，不得调用 `findByChargeBillIdOrderByCreatedAtDesc(...)` 读取他人退款记录。
9. 本人账单退款申请成功创建 `APPLIED` 退款记录，退款 `patientId` 来自账单，账单状态置为 `REFUNDING`，并发布 `RefundAppliedEvent`。
10. 本人账单退款申请继续沿用既有业务失败规则，例如非可退款账单状态返回 `STATE_CONFLICT`，且不保存退款、不发布事件。
11. 本人账单退款列表先完成账单存在性和归属校验，再按 `chargeBillId` 降序查询并映射退款响应。

## 执行说明
本角色按 `verifier.md` 只负责编写和核对测试，不负责运行测试；未执行 Maven 测试命令。
