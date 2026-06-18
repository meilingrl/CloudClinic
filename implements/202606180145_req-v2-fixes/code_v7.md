# 实现报告（v7）

## 概述
实现了 billing-service 外部发票开具、发票列表、发票重打入口的收费员/管理员当前用户绑定。Controller 三个发票入口改为接收 `@CurrentUser CurrentUserInfo` 并调用服务层新增 `ForOperator` 方法；服务层新增三个授权包装方法，第一步调用既有 `requireBillingOperator(currentUser)`，授权通过后复用遗留发票业务规则。补充了 Controller 参数绑定测试、Service 授权/业务规则测试，以及真实 Spring/JPA 审计集成测试。

## 文件变更清单
| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java` | 三个外部发票入口增加 `@CurrentUser CurrentUserInfo currentUser` 参数，并改调 `issueInvoiceForOperator`、`listInvoicesForOperator`、`reprintInvoiceForOperator`。 |
| 修改 | `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java` | 新增三个发票 `ForOperator` 方法，均先执行 `requireBillingOperator(currentUser)`，再复用既有发票方法。 |
| 修改 | `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 新增发票入口当前用户绑定、请求体透传、管理员访问和不调用遗留方法的 Controller 测试。 |
| 修改 | `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 新增发票操作员授权成功/失败、无副作用、`operatorId` 忽略、未支付账单冲突、退款后账单允许开票、非 `ISSUED` 发票禁止重打等服务层测试。 |
| 新建 | `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingInvoiceAuditingIntegrationTest.java` | 使用真实 Spring/JPA/Flyway/H2 验证 `CurrentUserHolder` 写入 `InvoiceRecord.createdBy` 和 `updatedBy`，并验证重打时保留 `createdBy`、更新 `updatedBy`。 |

## 编译验证
已执行：

```bash
mvn -pl billing-service test
```

结果：BUILD SUCCESS；测试总数 95，Failures 0，Errors 0，Skipped 0。

## 设计偏差说明
无偏差。未新增 DTO、实体字段或 Flyway 迁移；未调整日结、退款、支付、患者账单入口；`IssueInvoiceRequest.operatorId` 仅作为兼容请求体透传，不作为授权或审计事实来源。
