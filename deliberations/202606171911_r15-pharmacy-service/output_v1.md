# R15 pharmacy-service 执行摘要

## 完成的计划轮次

- 已完成 `implements/202606161523_smart-medical-platform/plan.md` 中的 `R15 PASSED pharmacy-service 骨架 + 发药`。
- 下一步应从 `R16 NEW medical-record-service 骨架 + 病历 + 病案归档` 继续。

## 关键变更范围

- 新增 `backend-services/pharmacy-service/` Maven 子模块，端口 `8110`，schema `his_pharmacy`。
- 实现待发药队列、配药、发药：
  - 内部 `POST /api/internal/pharmacy/prescription-paid-events` 只接收 `PrescriptionPaidEvent` 等价 apply。
  - 按 `prescriptionId` 幂等创建 `WAITING` 发药单和药品快照。
  - 外部 `/api/pharmacy/**` 支持队列查询、本人发药单查询、配药和发药。
  - 状态流转为 `WAITING/PREPARING -> PREPARED -> DISPENSED`，非法流转拒绝。
  - 发药完成写入 Outbox `DispenseCompletedEvent`。
- 新服务具备独立 Flyway schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox/Idempotency/Audit 基础表。
- `api-gateway` 既有配置已覆盖 `/api/pharmacy/**` 路由与 OpenAPI 聚合，本轮未改动网关。
- 新增 R15 过程文档：
  - `task_v15.md`
  - `detail_v15.md`
  - `code_v15.md`
  - `test_v15.md`
  - `verify_v15.md`
- 更新 `plan.md`，将 R15 标记为 `PASSED` 并记录 R16 继续入口。

## 验证命令与结果

```bash
cd /root/work/backend-services
mvn -pl pharmacy-service -am test -DskipITs
```

- Reactor：`backend-services`、`common-lib-core`、`common-lib`、`pharmacy-service` 全部 `SUCCESS`。
- `pharmacy-service` 测试：11 通过、0 失败、0 错误、0 跳过。
- 总构建结果：`BUILD SUCCESS`。

## 提交哈希与推送状态

- 提交：`9864c6f feat: add pharmacy service`
- 推送：已推送到 `origin/202606161523_smart-medical-platform`
