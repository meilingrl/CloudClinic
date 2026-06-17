# R13 验证记录

## 命令

```bash
cd /root/work/backend-services
mvn -pl treatment-service -am test -DskipITs
```

## 结果

通过。

```text
Reactor Summary:
backend-services .... SUCCESS
common-lib-core ..... SUCCESS
common-lib .......... SUCCESS
treatment-service ... SUCCESS

treatment-service: Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
Total: 383 tests passed, 0 failures, 0 skipped
BUILD SUCCESS
```

## 说明

本轮未改动 `api-gateway`，无需额外运行网关测试。测试执行过程中生成的 `target/` 构建产物不纳入提交。
