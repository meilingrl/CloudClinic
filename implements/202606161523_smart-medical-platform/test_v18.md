# R18 测试记录

## 新增测试

- `OpsTargetPropertiesTest`
  - 覆盖服务列表配置解析、默认 `opsBasePath` 推导和显式禁用。
- `OpsDownstreamClientTest`
  - 覆盖使用 service token 调用 outbox endpoint。
  - 覆盖下游不可用返回 `DEGRADED`。
  - 覆盖 replay 透传 `X-Trace-Id` 与 `Idempotency-Key`。
  - 覆盖 skip scope 选择。
- `ServiceTokenGuardTest`
  - 覆盖 audience/scope 校验。
  - 覆盖 JWT filter 对 `/api/internal/ops/**`、health、文档路径跳过，对 `/api/ops/**` 不跳过。
- `OpsAggregationServiceTest`
  - 覆盖任一目标降级时聚合响应 `degraded=true`。
- `OpsServiceApplicationTest`
  - 覆盖 Spring Boot context load、health/Knife4j/security 基础 bean 装配。

## 未覆盖项

各业务服务自身 `/api/internal/{service}/ops/**` 端点尚待后续轮次补齐，本轮按任务约束仅在 ops-service 侧提供聚合客户端、DTO、降级和入口。
