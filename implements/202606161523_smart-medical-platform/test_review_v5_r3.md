# 测试审查报告（v5 r3）

## 审查结果
APPROVED

## 发现
- **[轻微]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/NotificationWebSocketAuthTest.java` — `PROTOCOL` 分支通过客户端 builder 默认发送 `Sec-WebSocket-Protocol`，query/Authorization 分支也会携带同一个 protocol token。当前测试因断言下游 `Authorization` 等于各分支生成的 token，仍能发现 query/Authorization 提取失败；但测试意图可读性一般，后续可将 subprotocol 只限定在 `PROTOCOL` 分支。

