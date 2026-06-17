# R11 验证记录

## 验证命令

```bash
cd /root/work/backend-services
mvn -pl outpatient-service -am test -DskipITs
```

## 结果

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`outpatient-service` 全部 SUCCESS。
- `common-lib-core`：190 tests，0 failures，0 errors，0 skipped。
- `common-lib`：184 tests，0 failures，0 errors，0 skipped。
- `outpatient-service`：10 tests，0 failures，0 errors，0 skipped。
- BUILD SUCCESS。

## 说明

本轮未改动 `api-gateway`，因为现有网关配置和测试已预置 `/api/outpatient/**` 路由与 outpatient OpenAPI 聚合项。

## v2 复核补充

- 新增 `OutpatientServiceApplicationTest` 后复跑同一命令通过。
- 测试日志确认 Spring Data JPA 扫描到 10 个 repository interfaces，H2 上完成 2 个 Flyway migrations，`OutpatientOutboxEventPublisher` 与 common `OutboxEventRepository` 均可装配。
