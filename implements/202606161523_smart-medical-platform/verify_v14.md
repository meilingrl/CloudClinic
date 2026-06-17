# R14 验证记录

## 命令

```bash
cd /root/work/backend-services
mvn -pl prescription-service -am test -DskipITs
```

## 结果

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`prescription-service` 全部 `SUCCESS`。
- `prescription-service` 测试：12 通过、0 失败、0 错误、0 跳过。
- 总构建结果：`BUILD SUCCESS`。

## 备注

- 测试生成的 `target/` 构建产物已清理，未纳入提交。
