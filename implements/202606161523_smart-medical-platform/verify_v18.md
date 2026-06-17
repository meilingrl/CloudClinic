# R18 验证记录

## 命令

```bash
mvn -pl ops-service -am test -DskipITs
```

## 结果

- 结果：通过
- Reactor：
  - `common-lib-core`：190 tests，0 failures，0 errors
  - `ops-service`：10 tests，0 failures，0 errors

## 说明

本轮未修改 `api-gateway`，因为路由与 OpenAPI 聚合已存在并覆盖 `ops-service`。
