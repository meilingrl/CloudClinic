# 任务指令（v10）

## 动作
NEW

## 任务描述
创建 `backend-services/notification-service/` Maven 子模块，端口 `8113`，独立 schema `his_notification`，实现基础通知落表、已读、游标补拉、topic 分发和 `/ws/notifications` WebSocket 通道。

预期文件路径：`backend-services/notification-service/`

必须包含：

- Maven 模块接入父工程，业务服务使用 Spring MVC + Spring Data JPA + Flyway + Validation + Actuator + Knife4j/OpenAPI + MySQL，依赖 `common-lib-core` 与 `common-lib`，不得引入 WebFlux/Gateway 依赖。
- `NotificationServiceApplication`、`application.yml`、Flyway schema 与演示 seed。
- 通知实体 `NotificationRecord`，保存来源事件/命令、来源服务、目标账号/角色/科室/就诊、标题、内容、严重级别、业务引用、已读状态和游标 id。
- 通知投递实体 `NotificationDelivery`，保存通知与 topic 分发关系。
- 通知游标实体 `NotificationCursor`，保存账号最后已读/已见游标。
- 内部 service-token 入口：`POST /api/internal/notifications/events/notification-requested`，scope 为 `notification.publish`，用于接收 `NotificationRequestedEvent` 等价命令。
- 用户侧基础查询与已读 REST：`GET /api/notifications`、`GET /api/notifications/pull`、`PATCH /api/notifications/read`。
- `/ws/notifications` Servlet WebSocket endpoint：支持 query `access_token`、`Authorization: Bearer` 和 `Sec-WebSocket-Protocol: bearer.{token}`，握手解析用户 JWT，按 `user:{id}`、`role:{role}`、`department:{id}` topic 推送。
- 通知来源 XOR 校验：`sourceEventId` 与 `sourceCommandId` 必须且只能出现一个。
- 覆盖 security：内部 `/api/internal/notifications/**` 由 service token guard 校验，WebSocket 握手由 JWT 校验，所有 HTTP 请求结束清理 `CurrentUserHolder` 与 `SecurityContextHolder`。
- 单元测试覆盖通知请求落表/幂等/topic 推送、来源 XOR 校验、已读归属校验、service token guard、WebSocket 握手认证。

## 选择理由
`notification-service` 是 P0 验收中 `/ws/notifications` 通道和通知补拉能力的事实源。R5 已完成网关 `/ws/notifications` 代理和握手初校验，本轮必须补齐后端通知服务端，支撑后续医技结果、收费状态、候诊队列、药房发药等实时通知。

## 任务上下文
第一阶段只完成基础通知落表、WebSocket 通道、已读和游标补拉。`PermissionChangedEvent` 仍走 `api-gateway` 本地 `/ws/session-control`，不写通知表；AI 高风险通知后续由 `ai-service` 派生通知请求，本轮不让业务服务直接生成高风险通知。
