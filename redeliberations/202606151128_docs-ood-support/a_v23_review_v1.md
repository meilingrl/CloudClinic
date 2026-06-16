# OOD 设计方案审查报告（v23）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案中的核心抽象以实体、值对象、策略接口、运行时基础设施组件和事件负载对象划分，适合在 Spring Boot 3 + Java/Kotlin 常规类型系统中实现；单继承与多接口实现约束下不存在必须依赖不支持类型形态的设计。

**[通过]** `VisitCaseCreationPolicy`、`TreatmentOrderStatusPolicy`、`MedicalOrderStatusPolicy`、`AiScenarioClient`、`ServiceTokenVerifier` 等被建模为接口或策略，能够通过 Spring Bean 注入、接口实现与 mock 替身支持后续实现和测试。

**[通过]** `PermissionChangedEvent` 的口径已经统一为认证授权事件和权限缓存失效事件，不再要求同时作为普通通知事件落表；该事件可作为普通领域事件 payload 实现，并由网关、业务服务或控制消息通道消费，不需要特殊类型能力。

**[轻微]** 设计中事件 payload 字段较多，后续详细设计时建议将通用事件信封、业务 payload 和通知 payload 明确拆成独立 DTO，避免实现阶段出现巨型通用类。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、JWT、Knife4j、Spring AI、OpenFeign、WebSocket、SSE、RabbitMQ 或 Outbox Poller、Flyway/Liquibase、Redis/MinIO 等能力均属于 Java/Spring 常见生态覆盖范围，设计假设合理。

**[通过]** 事件可靠投递、Outbox/Inbox、幂等键、死信、Feign service token、网关路由、JWT 刷新和权限版本校验均可用常规 Spring 组件、数据库唯一约束、消息队列和拦截器实现。

**[通过]** `PermissionChangedEvent` 不进入普通通知后，不再要求 `notification-service` 对权限事件做通知落表、未读数、REST 补拉和已读管理；即时刷新通过 `/ws/session-control` 控制消息完成，符合 WebSocket 与前端状态管理的常规实现能力。

### 3. 语言特性可行性

**[通过]** 错误处理、鉴权错误码、权限版本过期、refresh 单飞刷新、服务间 token 校验、`EVENT_PENDING` 等契约可以通过 Spring MVC 异常处理、统一响应体和前端 Axios 拦截器实现。

**[通过]** 并发与异步协作采用事务内 Outbox、Inbox 去重、数据库唯一键和后台发布器，避免跨服务分布式事务；该模式与 Spring 事务、JPA、消息队列和教学版 HTTP poller 均兼容。

**[通过]** 资源管理和流式能力通过 `AiStreamSession`、`AiStreamFragment`、一次性 `streamAccessToken`、SSE 补拉与取消接口建模，能够在 Spring AI streaming、SseEmitter/WebFlux 或等价实现中落地。

**[通过]** 模块与包结构要求每个服务采用 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，并使用独立 schema、独立进程和独立 Knife4j 分组，符合微服务项目组织方式。

### 4. 设计一致性

**[通过]** 本轮重点问题已经收敛：`PermissionChangedEvent` 在事件目录覆盖矩阵中标记“通知投递=否”，P0 脚本明确不得断言 `NotificationRecord`、`NotificationDelivery`、未读数或通知补拉记录，WebSocket 通知设计明确 `notification-service` 不订阅该事件、不落普通通知表，通知触发矩阵也将权限变化定义为仅控制消息。

**[通过]** 前端即时权限刷新闭环完整：权限变化由 `auth-service` 发布，网关和业务服务消费以刷新权限缓存或拒绝旧 token；如需在线响应，网关通过 `/ws/session-control` 发送 `AUTH_PERMISSION_REFRESH`，前端 `authStore/permissionStore` 调用 `auth/me`、`permissions` 或 refresh 获取新权限快照。

**[通过]** `NotificationRequestedEvent`、AI 高风险通知、病案可归档提醒、普通业务事件直接通知和权限控制消息之间的职责边界清晰，避免了同一事件既落通知又只做权限控制的双口径。

**[通过]** 服务依赖方向整体合理：`auth-service` 作为权限事实源，`catalog-service` 管理员工业务档案，`notification-service` 仅处理普通通知，`api-gateway` 承担会话控制推送和路由鉴权，不形成阻塞性循环依赖。

### 5. 设计质量

**[通过]** 职责划分覆盖患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI、通知、认证、目录和运维等边界，数据所有权、读模型和事件协作均有明确说明，满足微服务实际落地约束。

**[通过]** 方案将 P0 最短业务脚本、接口可用性断言和完整交付必过能力分层，避免把完整能力误裁剪为 P0 冒烟范围，同时仍要求核心服务独立部署和核心事件可断言。

**[通过]** 设计便于测试：关键跨服务事件、幂等键、Outbox/Inbox、权限版本、通知落表、控制消息、AI mock profile 和最小验收脚本均给出了可观测断言点。

**[轻微]** 方案规模很大，后续进入详细设计时建议优先拆出事件契约表、API 契约表和验收脚本清单为独立文档，降低实现团队查阅成本；该问题不影响当前架构级 OOD 可行性。
