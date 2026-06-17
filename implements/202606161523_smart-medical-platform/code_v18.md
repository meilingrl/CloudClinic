# R18 编码记录

## 关键变更

- 新增 `backend-services/ops-service/` Maven 子模块，并接入父工程 modules。
- 新增 `OpsServiceApplication`、`application.yml`，服务端口为 8114。
- 新增配置化目标服务列表 `OpsTargetProperties`，覆盖已完成业务服务。
- 新增运维聚合 DTO：
  - `OpsEventStream`
  - `OpsDownstreamStatus`
  - `OpsServiceEventResult`
  - `OpsAggregateResponse`
  - `OpsCommandRequest`
  - `OpsCommandResponse`
- 新增 `OpsDownstreamClient`：
  - 按目标服务生成 service token。
  - 调用 outbox、inbox、dead-letter 查询端点。
  - 透传 replay/skip 命令、traceId 和 idempotency key。
  - 下游不可用时返回 degraded。
- 新增 `OpsAggregationService`，负责配置目标聚合和单目标命令路由。
- 新增外部与内部 Controller：
  - `/api/ops/**`
  - `/api/internal/ops/**`
- 新增 JWT 当前用户解析、内部 service-token guard、Knife4j、health 配置。

## 网关

`api-gateway` 既有配置已包含 `ops-service` route 和 OpenAPI 聚合项，本轮未改动网关代码。

## 持久化

本轮未新增数据库 schema、Flyway migration 或 JPA repository。ops-service 不保存业务事实，也不直接查询业务 schema。
