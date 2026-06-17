# 测试报告（v9）

## 覆盖范围

本轮新增 billing-service 测试：

| 测试类 | 覆盖内容 |
|-------|---------|
| `BillingApplicationServiceTest` | 收费单创建、业务键幂等、模拟支付、重复支付拒绝、Outbox 事件发布调用 |
| `ServiceTokenGuardTest` | 内部接口 service token audience/scope 校验、缺失 token 拒绝 |

## 验证命令

```bash
mvn -pl billing-service -am test -DskipITs
mvn test -DskipITs
```

## 结果

- `mvn -pl billing-service -am test -DskipITs`：通过。
- `mvn test -DskipITs`：通过。

## 备注

全量测试包含既有 `PatientServiceApplicationTest` 的 1 个跳过项，属于 v7_fix 已记录的外部数据库上下文限制，本轮未新增跳过项。
