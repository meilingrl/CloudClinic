根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. **问题描述**：`PermissionChangedEvent` 的通知投递口径在跨章节之间矛盾。当前设计一方面在事件目录覆盖矩阵中将该事件的“通知投递”标为“否”，并在通知触发矩阵中说明“权限变化”不生成普通通知、不落表、不进入通知列表，只可发送会话控制消息并触发权限刷新；P0 脚本也只要求断言 `PermissionChangedEvent` 和 `permissionsVersion` 变化。另一方面，关键事件表又将 `notification-service` 列为该事件 consumer，并把读模型更新写成“网关和服务权限缓存失效、管理端通知”。这会让实现者无法判断 `notification-service` 是否需要订阅该事件、是否需要写 `NotificationRecord/NotificationDelivery`、是否进入 REST 补拉和未读数统计，以及 P0 权限变更脚本是否应断言普通通知。
   - 所在位置：上一轮产出的“事件目录覆盖矩阵”中 `PermissionChangedEvent` 行；“关键事件表”中 `PermissionChangedEvent` 行；“WebSocket 通知设计/通知触发矩阵”中“权限变化”行；“最小验收脚本”中权限变更断言描述。
   - 严重程度：严重。
   - 改进建议：统一为单一实现口径，并同步修改所有相关章节。建议默认采用“权限变化不是普通通知”的口径：`PermissionChangedEvent` 仍由 `auth-service` 发布，并由 `api-gateway` 和各业务服务消费以刷新权限缓存；`notification-service` 不作为普通通知 consumer，不写 `NotificationRecord/NotificationDelivery`，不进入 REST 补拉、未读数和普通 WebSocket 通知列表。若前端需要即时响应，可将其定义为独立的会话控制/权限刷新消息通道，明确不落普通通知表，并补充 WebSocket 控制消息类型、目标账号计算、幂等键和前端 `authStore/permissionStore` 处理方式。P0 断言应固定为事件出现、`permissionsVersion` 递增、旧 token/权限缓存按策略失效或刷新成功。

## 历史迭代回顾

- 已解决的问题：历史反馈中关于 Spring AI 替代旧 HTTP Client、AI 流式接口、WebSocket 普通通知、AI 排班、影像 AI、Prompt/RAG、微服务拆分、API DTO、状态机、Outbox/Inbox、网关兼容路径、P0 事件覆盖、`NotificationRequestedEvent` 来源字段、病案归档 READY 路径、Outbox 状态、挂号收费创建路径、AI 高风险通知 producer 约束等问题，在上一轮审查中未再作为显著质量问题出现，可视为当前版本已基本收敛。
- 持续存在的问题：通知体系与事件契约的一致性是多轮反复出现的风险主题。第 16 轮曾指出通知事件命名双口径，第 17 轮指出通知触发矩阵缺失，第 19 至第 21 轮持续指出 `NotificationRequestedEvent`、AI 高风险通知、病案 READY 通知和 producer 约束的口径问题。当前问题属于同一类风险在 `PermissionChangedEvent` 上的残留，应作为本轮重点修复项，必须跨事件目录、关键事件表、通知触发矩阵、WebSocket 控制消息和 P0 脚本一次性收敛。
- 新发现的问题：第 22 轮首次明确定位 `PermissionChangedEvent` 是否进入普通通知体系的跨章节矛盾，并且上一轮质询报告已确认该诊断为 LOCATED。组件 A 应优先采用“权限变化不是普通通知”的单一口径；如选择相反口径，必须在事件目录、通知触发矩阵、通知落表、补拉字段、未读数语义和 P0 断言中完整补齐，不得保留双口径。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v22_copy_from_v21.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
