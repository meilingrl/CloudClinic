# R11 测试记录

## 单元测试

新增 `OutpatientApplicationServiceTest` 覆盖：

- `RegistrationPaidEvent` 内部 apply 创建 `VisitCase` 并按 `registrationId` 幂等。
- `VisitCase` 查询与 `VisitOverview` 汇总查询。
- 初诊记录保存。
- 诊断记录保存并记录医生 staffId。
- AI 医嘱建议草稿不发布 `MedicalOrderConfirmedEvent`。
- 医生确认医嘱后发布 Outbox `MedicalOrderConfirmedEvent`。

新增 `ServiceTokenGuardTest` 覆盖：

- service-token guard 接受正确 audience/scope。
- 拒绝错误 audience。
- JWT filter 对内部路径、health/doc 路径跳过，对外部业务路径不跳过。

新增 `OutpatientServiceApplicationTest` 覆盖：

- Spring Boot 上下文可在 H2 MySQL mode 下完成 Flyway migration 与 JPA validate。
- `OutpatientOutboxEventPublisher` 可装配。
- common-lib `OutboxEventRepository` 可装配。
- `OutpatientServiceApplication` 的 JPA repository 扫描覆盖 outpatient 与 common repository 包。

## 命令

```bash
mvn -pl outpatient-service -am test -DskipITs
```

结果：通过。

- `outpatient-service`：10 tests，0 failures，0 errors，0 skipped。
