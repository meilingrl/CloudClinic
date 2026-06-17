# 测试报告（v8）

## 覆盖范围

本轮新增 registration-service 测试：

| 测试类 | 覆盖内容 |
|-------|---------|
| `RegistrationApplicationServiceTest` | 创建挂号并调用 billing/patient 边界、支付成功创建候诊票、叫号状态流转、非法过号拒绝 |
| `BillingServiceClientTest` | billing-service 不可用时返回 `BILL_PENDING` 降级结果 |
| `ServiceTokenGuardTest` | 内部接口 service token audience/scope 校验、缺失 token 拒绝 |

## 验证命令

```bash
mvn -pl registration-service -am test -DskipITs
mvn test -DskipITs
```

## 结果

- `mvn -pl registration-service -am test -DskipITs`：通过。
- `mvn test -DskipITs`：通过。

## 备注

全量测试包含既有 `PatientServiceApplicationTest` 的 1 个跳过项，属于 v7_fix 已记录的外部数据库上下文限制，本轮未新增跳过项。
