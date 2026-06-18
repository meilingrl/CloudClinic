# 测试报告（v6）

## 概述
已根据 `detail_v6.md` 的行为契约和 `code_v6.md` 的实现说明，核对并补充 billing-service 外部退款审批、驳回和人工关闭入口的测试覆盖。测试聚焦外部 REST 入口当前操作员绑定、服务层 `CASHIER`/`ADMIN` 授权、`accountId` 审计事实来源、请求体 `operatorId` 忽略、授权失败无仓库/事件副作用，以及既有退款业务规则复用。

## 测试文件
| 文件路径 | 覆盖内容 |
|---------|----------|
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 覆盖 `POST /api/billing/refunds/{refundId}/approve`、`POST /api/billing/refunds/{refundId}/reject` 和 `POST /api/billing/refunds/{refundId}/manual-close` 绑定 `@CurrentUser CurrentUserInfo`、传递 `refundId` 和请求体，并调用新增 `ForOperator` 服务方法；断言外部入口不再调用遗留无当前用户服务方法。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 覆盖 `approveRefundForOperator(...)`、`rejectRefundForOperator(...)` 和 `closeFailedRefundForOperator(...)` 的收费员/管理员成功路径、当前账号 ID 写入、模拟失败、请求体业务字段保留、授权失败前置拦截、`activeRole` 优先于 `roles` 集合、状态冲突无账单查询/事件发布，以及遗留内部方法保持可用。 |

## 新增覆盖
1. 外部退款审批入口使用当前操作员调用 `approveRefundForOperator(currentUser, refundId, request)`，不再调用 `approveRefund(refundId, request)`。
2. 外部退款驳回入口使用当前操作员调用 `rejectRefundForOperator(currentUser, refundId, request)`，不再调用 `rejectRefund(refundId, request)`。
3. 外部退款人工关闭入口使用当前操作员调用 `closeFailedRefundForOperator(currentUser, refundId, request)`，不再调用 `closeFailedRefund(refundId, request)`。
4. 收费员 `CASHIER` 和管理员 `ADMIN` 均可执行外部退款处理，写入的 `RefundRecord.operatorId` 来自 `String.valueOf(currentUser.getAccountId())`。
5. 请求体中的 `operatorId="client"` 不作为外部操作人事实；审批、驳回和人工关闭均验证最终操作人来自当前账号 ID。
6. `ApproveRefundRequest.simulateFailure=true` 时退款置为 `FAILED`、设置 `processedAt`、写入当前账号操作人，不增加账单退款金额，不发布 `RefundSucceededEvent`。
7. `RejectRefundRequest.rejectReason` 继续写入 `RefundRecord.rejectReason`，并发布 `RefundRejectedEvent`。
8. `CloseRefundRequest.reason` 和 `allowArchive` 继续写入人工关闭字段，并发布 `RefundManuallyClosedEvent`。
9. `currentUser == null`、非收费/管理员 `activeRole`、`accountId == null` 时返回 `FORBIDDEN`，且不查询退款仓库、不查询账单仓库、不发布 outbox 事件。
10. 当 `activeRole` 不是 `CASHIER`/`ADMIN` 时，即使 `roles` 集合包含 `CASHIER` 也必须返回 `FORBIDDEN`，验证授权依据为 `activeRole`。
11. 审批和驳回继续要求退款状态为 `APPLIED` 或 `PROCESSING`；状态冲突时不查询账单、不发布事件。
12. 人工关闭继续只允许 `FAILED` 状态；状态冲突时不查询账单、不发布事件。
13. 遗留 `approveRefund(...)`、`rejectRefund(...)` 和 `closeFailedRefund(...)` 仍通过既有测试覆盖，保持内部/service-token 路径兼容。

## 执行结果
已执行并通过：

```bash
cd /root/work/backend-services
mvn -pl billing-service clean test -Dtest=BillingControllerTest,BillingApplicationServiceTest
```

结果：Tests run: 56, Failures: 0, Errors: 0, Skipped: 0。

已执行并通过：

```bash
cd /root/work/backend-services
mvn -pl billing-service test
```

结果：Tests run: 76, Failures: 0, Errors: 0, Skipped: 0。

说明：首次未带 `clean` 的定向测试在 `testCompile` 阶段命中了陈旧 `target/classes`，看不到源码中新增的 `ForOperator` 方法；执行 `clean` 后主类重新编译，相关测试和模块全量测试均通过。
