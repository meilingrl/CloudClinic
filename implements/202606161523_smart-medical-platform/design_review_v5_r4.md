# 设计审查报告（v5 r4）

## 审查结果
REJECTED

## 发现

- **[严重]** — `application.yml` 设计将 `management.endpoints.web.exposure.include` 设置为 `health,gateway`，但网关设计明确“不使用 Spring Security”，且认证过滤器只覆盖 Gateway route 或本地 session-control 入口，不能保护 Actuator 本地端点。这会使 `/actuator/gateway/**` 在网关上公开暴露。任务只要求 actuator health，并且公开放行清单也只包含 `/actuator/health`；公开 Gateway actuator 端点会暴露路由信息，且在支持写操作配置不当时可能成为路由变更入口，不符合统一入口的安全边界。

## 修改要求（仅 REJECTED 时）

- 移除 `management.endpoints.web.exposure.include=health,gateway` 中的 `gateway`，本轮只暴露 `health`；如果确实需要 Gateway actuator 诊断能力，必须在设计中补充明确的管理端口/内网绑定/认证授权方案，并补充测试证明除 `/actuator/health` 外的 actuator 端点不会被浏览器或外部调用者公开访问。
