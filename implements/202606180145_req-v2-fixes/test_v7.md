# 测试报告（v7）

## 概述
已根据 `detail_v7.md` 的行为契约和 `code_v7.md` 的实现说明，核对 billing-service 外部发票开具、发票列表和发票重打入口的测试覆盖。测试聚焦外部 REST 入口当前收费员/管理员绑定、服务层 `CASHIER`/`ADMIN` 授权、授权失败前置拦截、既有发票业务规则复用、请求体 `operatorId` 忽略，以及真实 JPA Auditing 基于 `CurrentUserHolder` 写入 `InvoiceRecord.createdBy` 和 `updatedBy` 的行为。

## r1 修订说明
已采纳 `test_review_v7_r1.md` 的审查意见，在真实 Spring/JPA 集成测试中补充已有 `ISSUED` 发票再次开票的幂等路径覆盖，验证该路径不新增发票、不修改审计字段、不修改打印字段。

## 测试文件
| 文件路径 | 覆盖内容 |
|---------|----------|
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 覆盖 `POST /api/billing/charge-bills/{chargeBillId}/invoices`、`GET /api/billing/charge-bills/{chargeBillId}/invoices` 和 `POST /api/billing/invoices/{invoiceId}/reprint` 绑定 `@CurrentUser CurrentUserInfo`、传递路径参数和请求体，并调用新增 `ForOperator` 服务方法；断言外部入口不再调用遗留无当前用户发票方法。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 覆盖 `issueInvoiceForOperator(...)`、`listInvoicesForOperator(...)` 和 `reprintInvoiceForOperator(...)` 的收费员/管理员成功路径、授权失败无仓库/事件副作用、`operatorId` 不参与授权、未支付账单冲突、退款后账单允许开票、已有发票幂等返回、非 `ISSUED` 发票禁止重打，以及遗留发票方法保持可用。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingInvoiceAuditingIntegrationTest.java` | 使用真实 Spring/JPA/Flyway/H2 持久化链路覆盖 `CurrentUserHolder` 驱动 `InvoiceRecord.createdBy` 和 `updatedBy` 写入；验证重复开票命中已有发票时不产生审计更新；验证重打时 `createdBy` 保持原开票账号，`updatedBy` 更新为当前重打账号。 |

## 覆盖契约
1. 外部发票开具入口使用当前操作员调用 `issueInvoiceForOperator(currentUser, chargeBillId, request)`，不再调用遗留 `issueInvoice(chargeBillId, request)`。
2. 外部发票列表入口使用当前操作员调用 `listInvoicesForOperator(currentUser, chargeBillId)`，不再调用遗留 `listInvoices(chargeBillId)`。
3. 外部发票重打入口使用当前操作员调用 `reprintInvoiceForOperator(currentUser, invoiceId)`，不再调用遗留 `reprintInvoice(invoiceId)`。
4. 收费员 `CASHIER` 和管理员 `ADMIN` 均可访问外部发票入口，Controller 测试覆盖收费员路径并至少覆盖一个管理员发票入口。
5. `currentUser == null`、非收费/管理员 `activeRole` 或 `accountId == null` 时返回 `FORBIDDEN`，且不查询账单仓库、不查询发票仓库、不保存发票、不发布 outbox 事件。
6. 发票授权依据为 `CurrentUserInfo.activeRole` 和 `accountId`，不使用请求体 `IssueInvoiceRequest.operatorId`、患者 ID、员工 ID 或 `roles` 集合作为替代授权来源。
7. 外部开票继续只允许 `ChargeBillStatus.PAID` 或 `ChargeBillStatus.REFUNDED` 账单；未支付账单抛 `STATE_CONFLICT`，且不查询已有发票、不保存发票。
8. 外部开票在无 `ISSUED` 发票时创建新发票，断言 `chargeBillId`、`InvoiceStatus.ISSUED`、`printedCount=1` 和 `lastPrintedAt` 非空。
9. 外部开票在已有 `ISSUED` 发票时返回已有发票，且不调用 `invoiceRecordRepository.save(...)` 创建重复发票。
10. 外部发票列表只允许收费员或管理员查询，并按既有 `findByChargeBillIdOrderByCreatedAtDesc(...)` 规则返回响应列表。
11. 外部发票重打只允许 `InvoiceStatus.ISSUED` 发票；非 `ISSUED` 状态抛 `STATE_CONFLICT`，且不改变 `printedCount` 或 `lastPrintedAt`。
12. 外部发票重打成功后递增 `printedCount` 并刷新 `lastPrintedAt`。
13. 真实持久化测试验证开票时 `createdBy` 和 `updatedBy` 均来自当前 `CurrentUserHolder` 账号，且不等于请求体 `operatorId="client"`。
14. 真实持久化测试验证重复开票命中已有 `ISSUED` 发票时返回同一发票、没有新增发票记录、`createdBy` 和 `updatedBy` 均保持原开票账号，且 `printedCount` 与 `lastPrintedAt` 不变。
15. 真实持久化测试验证重打时 `createdBy` 保持原开票账号，`updatedBy` 更新为当前管理员账号，`printedCount` 从 `1` 递增到 `2`。
16. 遗留 `issueInvoice(...)`、`listInvoices(...)` 和 `reprintInvoice(...)` 方法保留，既有 `invoiceAndSettlementFlow` 继续调用遗留开票方法覆盖内部兼容路径。
17. 本轮未新增 `InvoiceRecord`、`IssueInvoiceRequest` 或 `InvoiceResponse` 字段测试断言，符合设计中不改字段结构、不新增迁移的约束。

## 执行说明
已执行针对性测试命令：

```bash
mvn -pl billing-service -Dtest=BillingInvoiceAuditingIntegrationTest test
```

结果：BUILD SUCCESS；`BillingInvoiceAuditingIntegrationTest` 共 3 个用例，Failures 0，Errors 0，Skipped 0。
