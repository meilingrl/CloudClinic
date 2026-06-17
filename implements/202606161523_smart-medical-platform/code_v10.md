# 实现报告（v10）

## 概述

已完成 `notification-service` Maven 子模块，覆盖通知落表、已读、游标补拉、topic 分发、内部 `NotificationRequestedEvent` 等价入口、Servlet WebSocket `/ws/notifications`、Flyway schema/seed、Knife4j、health、service-token guard 和 focused 单元测试。

## 文件变更清单

| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | `backend-services/pom.xml` | 增加 `notification-service` Maven 子模块 |
| 新建 | `backend-services/notification-service/pom.xml` | 新服务依赖与构建插件 |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/NotificationServiceApplication.java` | 服务启动类 |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/domain/*` | 通知、投递、游标实体和状态枚举 |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/repository/*` | 通知、投递、游标 JPA Repository |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/dto/*` | 通知请求、响应、补拉、已读和 WebSocket DTO |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/application/*` | 通知落表、topic 分发、WebSocket 推送、补拉和已读用例 |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/controller/*` | 内部通知入口和用户侧 REST |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/ws/*` | WebSocket 握手认证、session registry 和 handler |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/security/*` | service token guard 和上下文清理 |
| 新建 | `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/config/*` | Knife4j、安全链和 WebSocket 配置 |
| 新建 | `backend-services/notification-service/src/main/resources/application.yml` | 服务运行配置 |
| 新建 | `backend-services/notification-service/src/main/resources/db/migration/V1_0_0__notification_schema.sql` | 通知表和公共表 |
| 新建 | `backend-services/notification-service/src/main/resources/db/migration/V1_1_0__notification_seed_demo.sql` | 演示通知数据 |
| 新建 | `backend-services/notification-service/src/test/java/com/neusoft/cloudclinic/notification/**` | 应用服务、service token guard、WebSocket 握手测试 |

## 关键接口

- `POST /api/internal/notifications/events/notification-requested`
- `GET /api/notifications`
- `GET /api/notifications/pull`
- `PATCH /api/notifications/read`
- `GET /ws/notifications` WebSocket upgrade

## 关键行为

- `NotificationRequestedEvent` 等价入口要求 `notification.publish` service scope。
- `sourceEventId` 与 `sourceCommandId` 做 XOR 校验。
- 通知以 `deduplicationKey` 或来源 id 幂等落表。
- topic 展开覆盖 `user:{id}`、`role:{role}`、`department:{id}`、`visit:{visitCaseId}`。
- WebSocket 握手支持 query、Authorization header、Sec-WebSocket-Protocol 三种 token 入口。
- `PermissionChangedEvent` 不写通知表，仍由网关 `/ws/session-control` 处理。

## 设计偏差说明

未在本轮接入 RabbitMQ consumer；内部事件入口先作为稳定消费边界，后续消息适配器可直接复用 `NotificationApplicationService.handleNotificationRequested`。
