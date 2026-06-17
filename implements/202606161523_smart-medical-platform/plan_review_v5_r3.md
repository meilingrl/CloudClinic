# 计划审查报告（v5 r3）

## 审查结果
REJECTED

## 发现
- **[严重]** `/api/ai/stream-sessions/{id}/events` 的 SSE 入口没有被单独排除出网关 JWT 初校验范围。当前任务把“对其他 REST 和 WebSocket 入口做 JWT 签名/过期/基础 claims 初校验”写成统一规则，但技术设计明确要求 AI SSE 通过 `streamAccessToken` 授权，网关只做 trace 和路由，不应要求普通用户 JWT。若不修正，浏览器 EventSource 连接会在网关层被拦截，AI 流式链路无法按需求工作。
- **[一般]** `/ws/notifications` 的握手认证没有明确要求支持 `access_token` query、`Authorization` 和 `Sec-WebSocket-Protocol` 三种入口。需求和技术设计都要求这三种方式至少保留其一组兼容实现，尤其是 `access_token`，否则浏览器侧 WebSocket 连接会受限于客户端能力，容易把通知通道做成不可用或不可测试的实现。

## 修改要求
- 对 SSE 路由补充明确豁免或专用认证规则：`/api/ai/stream-sessions/{id}/events` 不使用普通用户 JWT 初校验，改为按 `streamAccessToken` 规则放行到 `ai-service`。
- 对 `/ws/notifications` 补充明确的握手取 token 规则与测试契约，至少覆盖 `access_token` query，并保留 `Authorization` 与 `Sec-WebSocket-Protocol` 兼容路径。
