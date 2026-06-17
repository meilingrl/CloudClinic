# 审议式继续交付输出（v1）

## 已完成的计划轮次

- R9 PASSED：`billing-service` 骨架 + 收费支付。

## 关键变更范围

- 新增 `backend-services/billing-service/` Maven 子模块，并接入 `backend-services/pom.xml`。
- 新增收费支付核心模型：`ChargeBill`、`ChargeItem`、`PaymentRecord`。
- 新增退款、发票、日结基础实体和表：`RefundRecord`、`InvoiceRecord`、`SettlementRecord`，完整业务流保留到 R19。
- 新增内部 service-token 接口：
  - `POST /api/internal/billing/charge-bills`
  - `POST /api/internal/billing/charge-bills/{chargeBillId}/pay`
- 新增基础 REST 接口：
  - `GET /api/billing/charge-bills`
  - `GET /api/billing/charge-bills/{chargeBillId}`
  - `POST /api/billing/charge-bills/{chargeBillId}/pay`
- 新增 Outbox 事件占位：`ChargeBillCreatedEvent`、`PaymentSucceededEvent`。
- 新增 Flyway schema/seed、Knife4j、health、service-token guard、上下文清理和 focused 单元测试。
- 新增 R9 记录文件：`task_v9.md`、`detail_v9.md`、`code_v9.md`、`test_v9.md`、`verify_v9.md`。
- 更新 `plan.md`，追加 R9 PASSED 摘要。

## 验证命令与结果

- `mvn -pl billing-service -am test -DskipITs`：通过，billing-service 新增测试 7 通过、0 失败、0 跳过。
- `mvn test -DskipITs`：通过，后端全量 Reactor 通过；既有 patient-service 仍有 1 个已知跳过项，本轮未新增跳过。

## 提交哈希与推送状态

- R9 实现提交：`1680e75 feat: add billing service`。
- 推送状态：已推送到 `origin/202606161523_smart-medical-platform`。

## 下一步入口

- 下一轮应从 `R10 NEW notification-service 骨架 + WebSocket通知基础` 继续。
