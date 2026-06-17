# R18 任务记录：ops-service 骨架

## 目标

创建 `ops-service`（8114），提供 Outbox、Inbox、Dead-letter 聚合查看，以及 replay/skip 运维命令入口。

## 约束

- 不拥有业务事实。
- 不跨 schema 查询业务库。
- 通过配置的目标服务列表和 service token 调用各服务内部运维端点。
- 保持 Spring MVC + Knife4j + common-lib-core 安全模式；网关仍是唯一 WebFlux 服务。
- 下游端点尚未统一补齐时，ops-service 侧提供客户端、DTO、降级/空结果策略和自身入口。

## 覆盖行为

- 服务列表配置解析。
- 使用 service token 调用目标服务 outbox/inbox/dead-letter/replay/skip 端点。
- 下游不可用时返回 degraded 聚合结果。
- replay/skip 命令透传 traceId 和 idempotency key。
- service token guard 与安全跳过规则。
