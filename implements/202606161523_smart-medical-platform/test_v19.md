# R19 测试记录

## 覆盖范围

- billing 退款申请、成功、驳回、失败人工关闭及对应 Outbox 事件。
- billing 发票开具和日结生成事件。
- pharmacy 已发药后退药申请、退药完成及对应 Outbox 事件。
- treatment 执行记录更正、旧记录作废、新记录确认、人工闭合及对应 Outbox 事件。
- 三服务原有 service token guard / JWT 跳过规则测试继续保留并通过。

## 验证命令

```bash
mvn -pl billing-service,pharmacy-service,treatment-service -am test -DskipITs
```

## 结果

- common-lib-core：190 tests passed。
- common-lib：184 tests passed。
- billing-service：10 tests passed。
- treatment-service：11 tests passed。
- pharmacy-service：12 tests passed。
