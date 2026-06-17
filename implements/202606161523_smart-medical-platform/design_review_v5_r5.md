# 设计审查报告（v5 r5）

## 审查结果
REJECTED

## 发现

- **[严重]** — `application.yml` 设计将 Gateway 路由配置写为 `spring.cloud.gateway.server.webflux.routes`，但本项目锁定的 Spring Cloud 2025.0.3 / Spring Cloud Gateway 4.3.x 仍使用 `spring.cloud.gateway.routes` 作为 WebFlux Gateway 路由绑定前缀。按当前设计实现后，所有 REST 与 WebSocket route 都可能无法被框架绑定，导致 `/api/**`、`/ws/notifications` 等统一入口不可用，直接阻塞本轮核心目标。

## 修改要求

- 修正 Gateway WebFlux 路由配置前缀为当前依赖栈实际支持的配置键，并同步调整 `application.yml` 设计、路由配置测试和相关构建/契约说明。若决定升级到使用 `spring.cloud.gateway.server.webflux.*` 前缀的 Gateway 版本，必须同时明确父工程 Spring Cloud BOM、starter artifact 和与 Spring Boot 3.5.15 的兼容性依据，避免实现阶段出现路由未绑定或依赖不可解析问题。
