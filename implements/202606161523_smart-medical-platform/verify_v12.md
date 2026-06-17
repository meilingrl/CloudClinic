# R12 验证记录

## 验证命令

```bash
cd /root/work/backend-services
mvn -pl medical-tech-service -am test -DskipITs
```

## 结果

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`medical-tech-service` 全部 SUCCESS。
- `common-lib-core`：190 tests，0 failures，0 errors，0 skipped。
- `common-lib`：184 tests，0 failures，0 errors，0 skipped。
- `medical-tech-service`：9 tests，0 failures，0 errors，0 skipped。
- BUILD SUCCESS。

## 说明

本轮未改动 `api-gateway`，因为现有网关配置和测试已预置 `/api/medical-tech/**` 路由与 medical-tech OpenAPI 聚合项。
