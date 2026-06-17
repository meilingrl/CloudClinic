# R20 验证记录

## 验证命令

```bash
cd /root/work/backend-services
mvn -pl ai-service,medical-tech-service,catalog-service -am test -DskipITs
```

## 验证结果

通过，Reactor 结果：

- `backend-services`：SUCCESS
- `common-lib-core`：SUCCESS
- `common-lib`：SUCCESS
- `catalog-service`：SUCCESS，41 tests
- `medical-tech-service`：SUCCESS，10 tests
- `ai-service`：SUCCESS，9 tests

本轮未改动 `api-gateway`，无需额外覆盖网关测试。
