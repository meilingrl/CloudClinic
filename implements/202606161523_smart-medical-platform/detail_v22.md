# R22 设计细化：完整前端页面

## 工程结构

- `frontend/src/api`：Axios client、真实 API path 映射、mock fallback 和通用类型。
- `frontend/src/stores`：`auth`、`workspace`、`notifications` 三类 Pinia store。
- `frontend/src/router`：登录页和工作台路由，基于本地 token 做前端守卫。
- `frontend/src/views`：登录页与统一角色工作台。
- `frontend/src/components`：通知中心和 AI 流式面板。

## API 边界

前端只访问网关路径：

- 认证：`/api/auth/login`、`/api/auth/switch-role`、患者兼容 `/api/patient/login`。
- 患者：`/api/triage/consult`、`/api/registration/list`、`/api/billing/charge-bills/{id}/pay`。
- 医生：`/api/outpatient/doctor/visit-overviews`、`/api/outpatient/visit-cases/{id}/ai-suggestions`、`/api/outpatient/visit-cases/{id}/medical-orders/confirm`。
- 医技：`/api/medical-tech/tasks`、AI 初报和最终结果接口。
- 处置：`/api/treatment/tasks`、执行记录、闭合接口。
- 药房：`/api/pharmacy/dispense-orders`、发药、退药接口。
- 收费：`/api/billing/charge-bills`、支付、发票接口。
- 管理：`/api/catalog/schedule-suggestions`、`/api/ai/knowledge/rag/query`、`/api/ops/events/dead-letters`。
- 通知：`/ws/notifications`、`/api/notifications/pull`、`/api/notifications/read`。
- AI 流式：`/api/ai/stream-sessions` 与返回的 SSE URL。

## 交互策略

- 首屏登录后直接进入工作台，不提供营销落地页。
- 工作台使用侧边导航、角色切换、指标卡、表格、详情抽屉、操作按钮、通知弹层和 AI 流式面板。
- 后端未启动时，Axios 对 5xx/网络错误使用 mock fallback，确保前端可独立构建和演示；4xx 仍向上抛出，避免吞掉认证/参数错误。
- WebSocket 断开后自动延时重连，并先通过游标 REST 补拉。
