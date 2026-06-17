# 设计审查报告（v5 r3）

## 审查结果
REJECTED

## 发现
- **[严重]** — `/ws/session-control` 的认证数据传递机制不可实现。设计要求 `TraceIdWebFilter`、`SessionControlAuthWebFilter` 将 `TRACE_ID`、`JWT_CLAIMS`、`RAW_TOKEN`、`CLIENT_SESSION_ID` 写入 `ServerWebExchange` attributes，然后 `SessionControlWebSocketHandler` 从 `WebSocketSession.getHandshakeInfo().getAttributes()` 读取。但 Spring WebFlux 的 WebSocket 握手不会自动把 `ServerWebExchange` attributes 复制进 `HandshakeInfo.attributes`；默认握手属性来自 WebSession 属性筛选或自定义握手服务。按当前设计实现后，本地 WebSocket handler 很可能拿不到 claims、traceId 和 clientSessionId，导致已通过握手前校验的连接在 handler 中无法绑定 `accountId + clientSessionId`，也无法满足 session 生命周期与 traceId 记录契约。

## 修改要求
- 针对 `/ws/session-control` 明确可落地的认证上下文传递方案：例如在自定义 `HandshakeWebSocketService` / `RequestUpgradeStrategy` / `WebSocketHandler` 包装层中显式把 exchange attributes 转入握手属性，或让 `SessionControlWebSocketHandler` 在 `HandshakeInfo` 的 URI/header 中重新提取并校验 token。修订后的设计必须说明 traceId、claims、raw token、clientSessionId 的来源、传递边界和测试方式，并补充集成测试证明 handler 实际能读取这些值并完成注册/注销。
