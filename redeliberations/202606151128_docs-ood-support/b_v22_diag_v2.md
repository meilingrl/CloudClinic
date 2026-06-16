# OOD 设计质量审查报告（v22）

## 审查结论

发现 1 个显著质量问题。

本轮根据上一轮质询重新核对了待审 OOD 中的事件目录覆盖矩阵、关键事件表、通知触发矩阵和 P0 最小验收脚本。待审文档整体已经覆盖微服务实际落地、Spring AI 统一集成、主流程闭环、接口可编码性、状态机、Outbox/Inbox、网关路由和前端联调支撑；但 `PermissionChangedEvent` 在“是否进入普通通知体系”这一点上存在跨章节口径冲突，会影响通知服务消费边界、前端通知列表/会话控制处理和 P0 权限变更断言。

## 具体问题

### 1. `PermissionChangedEvent` 的通知投递口径在跨章节之间矛盾

**问题描述**：待审设计对 `PermissionChangedEvent` 是否应由 `notification-service` 消费并生成普通通知给出了两套互相冲突的契约。一方面，事件目录覆盖矩阵将该事件的“通知投递”标为“否”，通知触发矩阵也明确“权限变化”不生成普通通知、不落表、不进入通知列表，只可发送会话控制消息并触发权限刷新；P0 脚本也只要求断言 `PermissionChangedEvent` 和 `permissionsVersion` 变化。另一方面，关键事件表将 `notification-service` 列为该事件 consumer，并把读模型更新写成“网关和服务权限缓存失效、管理端通知”。这会让实现者无法判断 `notification-service` 是否需要订阅该事件、是否需要写 `NotificationRecord/NotificationDelivery`、是否进入 REST 补拉和未读数统计，以及 P0 权限变更脚本是否应断言普通通知。

**所在位置**：待审文档的“事件目录覆盖矩阵”中 `PermissionChangedEvent` 行；“关键事件表”中 `PermissionChangedEvent` 行；“WebSocket 通知设计/通知触发矩阵”中“权限变化”行；“最小验收脚本”中权限变更断言描述。

**严重程度**：严重。

**改进建议**：统一为单一实现口径，并同步修改所有相关章节。

建议默认采用“权限变化不是普通通知”的口径：`PermissionChangedEvent` 仍由 `auth-service` 发布，并由 `api-gateway` 和各业务服务消费以刷新权限缓存；`notification-service` 不作为普通通知 consumer，不写 `NotificationRecord/NotificationDelivery`，不进入 REST 补拉、未读数和普通 WebSocket 通知列表。若前端需要即时响应，可将其定义为独立的会话控制/权限刷新消息通道，明确不落普通通知表，并补充 WebSocket 控制消息类型、目标账号计算、幂等键和前端 `authStore/permissionStore` 处理方式。P0 断言应固定为事件出现、`permissionsVersion` 递增、旧 token/权限缓存按策略失效或刷新成功。

如果设计方确实希望权限变化生成管理端普通通知，则需要反向修订事件目录覆盖矩阵和通知触发矩阵：将“通知投递”改为“是”，明确通知类型、目标管理员或受影响账号、落表字段、`NotificationDelivery` 展开规则、幂等键、REST 补拉展示字段、未读数语义和 P0 是否断言该通知。不能同时保留“通知投递=否”和“notification-service consumer/管理端通知”的双口径。

## 其余核对结论

除上述问题外，未发现新的显著质量问题。待审设计在服务边界、数据归属、API 契约、状态机、事件可靠性、AI 流式、Prompt/RAG、影像 AI、AI 排班、病案归档、Outbox/Inbox 运维、网关兼容路径和验收分层方面，整体达到指导后续编码和联调的粒度。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 审查报告漏检了 `PermissionChangedEvent` 在通知投递口径上的跨章节矛盾。 | 质询成立。已重新核对事件目录覆盖矩阵、关键事件表、通知触发矩阵和 P0 最小验收脚本，并新增严重问题，要求统一 `PermissionChangedEvent` 是否进入普通通知体系。 |
| 上一轮报告把通知 producer/通知断言只列为实现阶段风险，与当前设计正文已有冲突不一致。 | 质询成立。已将该问题从残余风险提升为当前设计质量问题，明确其会影响 `notification-service` consumer 范围、通知落表、REST 补拉、未读数、WebSocket 控制消息和 P0 权限变更断言。 |
| 需要说明对下游消费者和异常边界的影响。 | 已补充影响范围和两种可选修订方向：推荐将权限变化作为非普通通知的权限刷新/会话控制事件；若改为普通通知，则必须同步补齐通知类型、目标、落表字段、补拉语义和验收断言。 |
