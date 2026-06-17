# R13 测试记录

## 覆盖范围

- `PaymentSucceededEvent` / internal apply 幂等创建处置执行任务。
- 非 `TREATMENT` 支付业务类型拒绝。
- 处置任务 `accept -> start -> complete` 状态流转。
- 完成时写入执行记录并写入 Outbox `TreatmentCompletedEvent`。
- 非法状态流转拒绝。
- 执行记录写入与查询。
- service token guard 与内部/文档/health 跳过规则。
- Spring Boot 上下文、Flyway migration 与 JPA validate。

## 验证命令

```bash
mvn -pl treatment-service -am test -DskipITs
```

## 结果

通过。Reactor 覆盖 `backend-services`、`common-lib-core`、`common-lib`、`treatment-service`，总计 383 个测试通过，0 失败，0 跳过。
