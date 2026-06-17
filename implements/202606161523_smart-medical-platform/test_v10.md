# 测试设计（v10）

## 覆盖范围

### NotificationApplicationServiceTest

- `handleNotificationRequestedStoresAndPushesTopics`：验证通知请求落表、topic 展开、delivery 写入和 WebSocket 推送。
- `handleNotificationRequestedIsIdempotentByDeduplicationKey`：验证来源幂等键重复时返回已有通知。
- `handleNotificationRequestedRequiresExactlyOneSource`：验证 `sourceEventId` 与 `sourceCommandId` XOR 约束。
- `markReadRejectsOtherAccountNotification`：验证已读接口拒绝非本人通知。

### ServiceTokenGuardTest

- `requireScopeAcceptsNotificationPublishScope`：验证 `notification.publish` scope 可访问内部通知入口。
- `requireScopeRejectsMissingBearer`：验证缺失 Bearer token 时拒绝。

### NotificationHandshakeInterceptorTest

- `beforeHandshakeAcceptsQueryTokenAndBuildsCurrentUser`：验证 query `access_token` 入口可解析账号、角色和科室。
- `beforeHandshakeRejectsInvalidToken`：验证无效 JWT 握手前拒绝。

## 验证命令

```bash
cd /root/work/backend-services
mvn -pl notification-service -am test -DskipITs
mvn test -DskipITs
```

## 风险与后续测试

- 本轮 focused 测试覆盖应用服务和握手认证；真实浏览器 WebSocket 经网关到 notification-service 的端到端联调可在前端 R22 或部署脚本 R23 补齐。
- RabbitMQ consumer 尚未接入，后续引入消息传输层时需要增加 consumer 幂等和 Inbox 测试。
