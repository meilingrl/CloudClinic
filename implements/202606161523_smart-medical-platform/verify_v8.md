# 验证报告（v8）

## 结果

PASSED

## 验证命令与结果

### registration-service 轮次验证

执行目录：`/root/work/backend-services`

实际命令：

```bash
mvn -pl registration-service -am test -DskipITs
```

结果：

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`registration-service`
- registration-service 新增测试：7 通过、0 失败、0 跳过
- 总体：BUILD SUCCESS

### 后端全量验证

执行目录：`/root/work/backend-services`

实际命令：

```bash
mvn test -DskipITs
```

结果：

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`auth-service`、`catalog-service`、`patient-service`、`registration-service`、`api-gateway`
- registration-service：7 通过、0 失败、0 跳过
- patient-service：121 运行、0 失败、1 跳过
- api-gateway：50 通过、0 失败、0 跳过
- 总体：BUILD SUCCESS

## 结论

R8 `registration-service` 已完成可编译、可测试的挂号候诊服务骨架；后续 R9 可继续实现 `billing-service` 并接入当前挂号建单与支付成功应用路径。
