# 详细设计（v10）

## 概述

本轮创建 `backend-services/notification-service/`。服务作为通知事实源，接收内部 `NotificationRequestedEvent` 等价请求，完成通知落表、topic 分发记录、WebSocket 在线推送、REST 游标补拉和已读标记。

服务端口为 `8113`，schema 为 `his_notification`。业务服务使用 Spring MVC、Servlet WebSocket、Spring Data JPA、Flyway、Validation、Actuator、Knife4j 和 MySQL。网关仍是唯一 WebFlux 服务，`/ws/notifications` 已由 `api-gateway` 代理到本服务。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/pom.xml` | 修改 | 增加 `notification-service` 子模块 |
| `backend-services/notification-service/pom.xml` | 新建 | 声明业务服务依赖和 Spring Boot 插件 |
| `NotificationServiceApplication.java` | 新建 | 启动类，扫描本服务与 common-lib 实体和 Repository |
| `application.yml` | 新建 | 端口、数据源、Flyway、JPA、JWT、service token |
| `db/migration/*.sql` | 新建 | 通知表、公共表和演示 seed |
| `domain/*` | 新建 | 通知、投递、游标实体与状态枚举 |
| `repository/*` | 新建 | 通知、投递、游标 JPA Repository |
| `dto/*` | 新建 | 通知请求、响应、补拉、已读、WebSocket 消息 DTO |
| `application/*` | 新建 | 通知请求处理、游标补拉、已读、topic 分发编排 |
| `controller/*` | 新建 | 内部通知入口和用户侧 REST |
| `ws/*` | 新建 | WebSocket 握手认证、session registry、消息推送 |
| `security/*` | 新建 | service token guard 和上下文清理 |
| `config/*` | 新建 | Knife4j、安全链和 WebSocket 配置 |
| `src/test/java/**` | 新建 | 应用服务、service token guard、WebSocket 握手测试 |

## 领域模型

### NotificationRecord

通知事实实体，字段包括：

- `deduplicationKey`
- `sourceEventId`
- `sourceCommandId`
- `sourceService`
- `recipientAccountId`
- `recipientRole`
- `recipientDepartmentId`
- `visitCaseId`
- `primaryTopic`
- `title`
- `content`
- `severity`
- `businessType`
- `businessId`
- `status`
- `readAt`

状态枚举 `NotificationStatus`：

- `UNREAD`
- `READ`

严重级别枚举 `NotificationSeverity`：

- `INFO`
- `WARNING`
- `CRITICAL`

### NotificationDelivery

topic 分发记录，字段包括：

- `notificationId`
- `topic`
- `deliveredAccountId`
- `status`
- `deliveredAt`

当前第一阶段主要记录分发 topic，在线实际推送由 WebSocket session registry 完成。

### NotificationCursor

账号游标记录，字段包括：

- `accountId`
- `lastSeenNotificationId`
- `updatedSeenAt`

游标以 `NotificationRecord.id` 作为单调补拉 cursor。

## 用例设计

### 接收 NotificationRequestedEvent

1. 内部接口校验 service token audience=`notification-service`，scope=`notification.publish`。
2. 校验 `sourceEventId` 与 `sourceCommandId` 必须且只能出现一个，避免通知来源双写或无源。
3. 根据目标账号、角色、科室、就诊生成 topic：`user:{id}`、`role:{role}`、`department:{id}`、`visit:{visitCaseId}`。
4. 以显式 `deduplicationKey` 或来源 id 生成幂等键，已有通知直接返回原通知 id。
5. 创建 `NotificationRecord(UNREAD)` 和每个 topic 的 `NotificationDelivery(STORED)`。
6. 通过 `NotificationSessionRegistry` 对在线匹配 session 发送 `NOTIFICATION` WebSocket 消息。

### 游标补拉

1. 前端传入 `accountId`、`afterCursor` 和 `size`。
2. 查询 `recipientAccountId = accountId AND id > afterCursor`，按 id 升序返回。
3. 响应 `nextCursor`、`hasMore` 和通知列表。

### 已读

1. 前端传入 `accountId` 和通知 id 列表。
2. 服务校验通知归属账号。
3. 将未读通知标记为 `READ` 并记录 `readAt`。
4. 更新 `NotificationCursor.lastSeenNotificationId`。

### WebSocket 握手

1. 支持 query `access_token`、`Authorization: Bearer`、`Sec-WebSocket-Protocol: bearer.{token}` 三种 token 入口。
2. `NotificationHandshakeInterceptor` 校验 JWT 签名和过期，解析账号、角色、科室、租户与权限版本。
3. 握手成功后注册 session topics：`user:{accountId}`、所有 `role:{role}`、`department:{departmentId}`。
4. 服务端只处理轻量心跳 `PING -> PONG`；业务通知由内部事件入口触发。

## 设计偏差

本轮没有接入真实 RabbitMQ consumer。为保持当前仓库已有 Outbox/Inbox 教学 fallback 模式一致，先提供内部 service-token 事件入口作为 `NotificationRequestedEvent` 消费等价边界，后续消息传输层接入后可复用同一 application service。

`visit:{visitCaseId}` topic 已记录到 delivery 中，但 WebSocket session 暂未提供客户端订阅 visit topic 的命令；第一阶段在线推送主要依赖 user/role/department topic，visit topic 用于后续就诊详情页订阅扩展。
