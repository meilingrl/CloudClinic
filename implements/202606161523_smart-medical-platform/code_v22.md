# R22 代码记录

## 新增前端工程

- 新建 `frontend/` Vite + Vue 3 + TypeScript 工程。
- 安装并配置 Element Plus、Element Plus Icons、Axios、Vue Router、Pinia、`vue-tsc`。
- 新增 Vite dev proxy：`/api` 到 `http://localhost:8080`，`/ws` 到 `ws://localhost:8080`。

## 页面与状态

- `LoginView.vue`：统一登录入口，支持七类角色演示账号。
- `WorkspaceView.vue`：统一工作台壳，按角色展示不同标题、业务模块、表格数据和操作按钮。
- `NotificationCenter.vue`：WebSocket 连接状态、通知列表、游标补拉、全部已读。
- `AiStreamPanel.vue`：创建 AI 流式会话，支持 EventSource 与 mock 分段降级。
- `auth` store：登录、角色切换、本地会话恢复、退出。
- `workspace` store：角色待办加载和动作执行。
- `notifications` store：WebSocket `/ws/notifications`、断线补拉、已读写回。

## API client

- `src/api/client.ts` 统一 Axios 封装，自动携带 JWT、traceId 和幂等键。
- `src/api/modules.ts` 按认证、工作台、通知、AI 流式组织真实 API 路径。
- `src/api/mock.ts` 提供七类角色的演示数据和通知 fallback。
