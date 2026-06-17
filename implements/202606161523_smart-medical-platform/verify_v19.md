# R19 验证记录

## 命令

```bash
cd /root/work/backend-services
mvn -pl billing-service,pharmacy-service,treatment-service -am test -DskipITs
```

## 结果

通过。Reactor summary：

- backend-services SUCCESS
- common-lib-core SUCCESS
- common-lib SUCCESS
- billing-service SUCCESS
- treatment-service SUCCESS
- pharmacy-service SUCCESS

## 备注

本轮未改动 `api-gateway`，无需额外运行网关相关测试。
