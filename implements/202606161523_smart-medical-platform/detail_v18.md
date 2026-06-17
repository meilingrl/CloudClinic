# R18 详细设计：ops-service 骨架

## 模块边界

`ops-service` 是运维聚合服务，不定义业务领域实体，不接入 JPA/Flyway，不读取各业务库 schema。所有事件运维数据都通过目标服务内部端点聚合，目标服务由 `cloudclinic.ops.targets` 配置。

## 接口

- `GET /api/ops/events/outbox`
- `GET /api/ops/events/inbox`
- `GET /api/ops/events/dead-letters`
- `POST /api/ops/events/{stream}/{eventId}/replay`
- `POST /api/ops/events/{stream}/{eventId}/skip`
- `GET /api/internal/ops/events/outbox`
- `GET /api/internal/ops/events/inbox`
- `GET /api/internal/ops/events/dead-letters`
- `POST /api/internal/ops/events/{stream}/{eventId}/replay`
- `POST /api/internal/ops/events/{stream}/{eventId}/skip`

## 下游约定

默认目标路径为 `/api/internal/{serviceSegment}/ops/{stream}`，其中 `serviceSegment` 默认去掉 `-service` 后缀；特殊服务可配置 `ops-base-path`。replay/skip 命令路径为 `/{stream}/{eventId}/{action}`。

## 安全

外部 `/api/ops/**` 使用 JWT 当前用户解析；内部 `/api/internal/ops/**` 在 Spring Security 放行后由 `ServiceTokenGuard` 校验 audience=`ops-service` 与 scope。ops-service 调下游时使用 audience=`targetService` 的 service token，并保留 `X-Trace-Id`、`Idempotency-Key`。

## 降级

目标服务未启用返回 `DISABLED`；下游异常或响应不可用返回 `DEGRADED`，聚合响应顶层 `degraded=true`。正常响应 unwrap `Result.data` 后透传为 JsonNode，避免 ops-service 持有业务事实结构。
