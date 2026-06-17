# R18 ops-service 执行结果

## 完成轮次

R18 PASSED ops-service 骨架。

## 关键变更

- 新增 `backend-services/ops-service/` Maven 子模块并接入父工程。
- 实现 8114 端口 MVC 服务，包含 health、Knife4j、JWT 当前用户解析、内部 service-token guard。
- 实现配置化服务列表 `cloudclinic.ops.targets`，覆盖已完成业务服务。
- 实现 Outbox、Inbox、Dead-letter 聚合查询入口：
  - `/api/ops/events/outbox`
  - `/api/ops/events/inbox`
  - `/api/ops/events/dead-letters`
  - `/api/internal/ops/events/outbox`
  - `/api/internal/ops/events/inbox`
  - `/api/internal/ops/events/dead-letters`
- 实现 replay/skip 运维命令透传：
  - `/api/ops/events/{stream}/{eventId}/replay`
  - `/api/ops/events/{stream}/{eventId}/skip`
  - `/api/internal/ops/events/{stream}/{eventId}/replay`
  - `/api/internal/ops/events/{stream}/{eventId}/skip`
- `ops-service` 不引入 JPA/Flyway，不查询业务 schema，不持有业务事实；通过 RestClient + service token 调用各服务后续补齐的内部运维端点。
- 下游不可用或目标禁用时返回 `DEGRADED`/`DISABLED` 聚合结果。
- 更新 R18 计划与 `task_v18.md`、`detail_v18.md`、`code_v18.md`、`test_v18.md`、`verify_v18.md`。

## 验证结果

命令：

```bash
mvn -pl ops-service -am test -DskipITs
```

结果：通过。

- `common-lib-core`：190 tests，0 failures，0 errors
- `ops-service`：10 tests，0 failures，0 errors

## 提交与推送

- 实现提交：`41605de feat: add ops service`
- 推送状态：已推送到 `202606161523_smart-medical-platform`

## 下一轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R19 NEW 退款、退药、发票、日结补齐` 继续。
