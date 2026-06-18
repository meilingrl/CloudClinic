# 测试审查报告（v7 r1）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingInvoiceAuditingIntegrationTest.java` — 缺少“已有 `ISSUED` 发票再次开票不得产生审计更新”的真实 JPA 覆盖。详细设计明确要求外部开票命中已有 `ISSUED` 发票时“不产生新审计写入，返回已有发票，不得修改该发票的 `updatedBy`”。当前审计集成测试只覆盖新建发票的 `createdBy/updatedBy` 和重打更新 `updatedBy`（第 56-93 行）；服务单元测试仅用 Mockito 验证未调用 `save`（`BillingApplicationServiceTest.java` 第 763-776 行）。这不能证明真实 JPA 持久化上下文下没有发生脏检查更新：如果实现误改了托管 `InvoiceRecord` 的任意字段但不显式 `save`，Mockito 测试仍可能通过，而 JPA 会在事务提交时更新审计列，违背设计契约。

## 修改要求（仅 REJECTED 时）
- 在 `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingInvoiceAuditingIntegrationTest.java` 增加集成测试覆盖已有发票幂等开票路径。建议流程：先在 `CurrentUserHolder` 为账号 `1001` 时对已支付账单调用 `issueInvoiceForOperator(...)` 创建发票并重新读取，记录 `id`、`createdBy`、`updatedBy`、`printedCount`、`lastPrintedAt`；再将 `CurrentUserHolder` 切换为账号 `1002`，对同一账单再次调用 `issueInvoiceForOperator(...)`；最后重新读取发票并断言返回同一发票、没有新增发票记录、`createdBy` 仍为 `"1001"`、`updatedBy` 仍为 `"1001"`，且打印相关字段未被开票幂等路径修改。该测试必须通过真实 Spring/JPA 生命周期验证，不能只依赖 Mockito 的 `save` 调用次数。
