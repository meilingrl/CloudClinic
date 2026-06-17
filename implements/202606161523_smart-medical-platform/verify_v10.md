# 验证报告（v10）

## 结果

PASSED

## 验证命令与结果

### notification-service 轮次验证

执行目录：`/root/work/backend-services`

实际命令：

```bash
mvn -pl notification-service -am test -DskipITs
```

结果：

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`notification-service`
- notification-service 新增测试：8 通过、0 失败、0 跳过
- 总体：BUILD SUCCESS

### 后端全量验证

执行目录：`/root/work/backend-services`

实际命令：

```bash
mvn test -DskipITs
```

结果：

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`auth-service`、`catalog-service`、`patient-service`、`registration-service`、`billing-service`、`notification-service`、`api-gateway`
- notification-service：8 通过、0 失败、0 跳过
- api-gateway：50 通过、0 失败、0 跳过
- billing-service：7 通过、0 失败、0 跳过
- registration-service：7 通过、0 失败、0 跳过
- patient-service：121 运行、0 失败、1 跳过
- 总体：BUILD SUCCESS

## 结论

R10 `notification-service` 已完成可编译、可测试的基础通知服务和 `/ws/notifications` 服务端通道；后续 R11 可继续实现 `outpatient-service` 骨架、VisitCase 基础、初诊和诊断。
