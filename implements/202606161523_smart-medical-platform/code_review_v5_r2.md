# 代码审查报告（v5 r2）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/` — 详细设计要求新增 `TraceIdLocalEndpointIntegrationTest`、`NotificationWebSocketAuthTest`、`SessionControlWebSocketTest`、`SseStreamAccessTokenBypassTest` 等网关契约测试，但当前实现只覆盖了部分 filter/unit 场景，缺少真实 WebFlux/Gateway/WebSocket 入口的集成级验证。

## 修改要求（仅 REJECTED 时）
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/`：补齐详细设计“测试设计”表中的关键契约测试，至少覆盖：
  - `/ws/session-control` 三种 token 入口、握手前拒绝、handler 从 `HandshakeInfo` URI/header 重新认证、注册/注销、PING/PONG、handler 二次校验失败不注册。
  - `/ws/notifications` 三种 token 入口、无 token/无效 token 握手拒绝、`Authorization` 与账号 header 透传。
  - `/doc.html`、`/v3/api-docs`、`/actuator/health`、`/ws/session-control` 等本地入口均获得 `X-Trace-Id`，且 session-control registry 记录同一 traceId。
  - `/api/ai/stream-sessions/{id}/events` 的真实 route/filter 链不要求普通 JWT、保留 `streamAccessToken`，且不破坏 SSE 响应语义。

当前已有 `GatewayAuthenticationFilterTest`、`TraceIdWebFilterTest`、`SessionControlHandshakeAuthenticatorTest` 只验证了局部对象行为，无法证明上述入口在真实应用上下文中的 HandlerMapping、WebFilter、GlobalFilter、Gateway route、WebSocket 握手协作满足设计要求。
