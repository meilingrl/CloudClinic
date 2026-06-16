# OOD 设计质量审查报告（第 21 轮）

## 问题 1：P0 对 `NotificationRequestedEvent` 的断言字段与非事件触发通知契约冲突

- 问题描述：文档要求 P0 脚本可以通过“病案检查进入 READY 后由 `medical-record-service` 显式发布 `CASE_ARCHIVE_READY` 通知请求”触发 `NotificationRequestedEvent`，同时要求脚本必须断言 `sourceEventId`、`sourceEventType`、`sourceService`、`notificationType`、`dedupeKey`。但文档对 `NotificationRequestedPayload` 和关键事件表的定义区分了事件触发与非事件触发：事件触发通知才使用 `sourceEventId/sourceEventType/sourceService`，非事件触发业务动作应提供 `sourceActionId` 或 `sourceCommandId`，默认幂等键也基于 `sourceService + sourceActionId/sourceCommandId + notificationType`。病案检查进入 READY 属于业务动作而非既有跨服务事件，若按该路径执行 P0，就无法自然提供真实 `sourceEventId/sourceEventType`；若强行要求这些字段，会迫使实现者伪造事件来源，破坏通知来源追溯和幂等规则。
- 所在位置：`a_v21_copy_from_v20.md` 的 P0 最小验收说明；`NotificationRequestedPayload` 定义；关键事件表 `NotificationRequestedEvent` 行；通知幂等规则与通知触发矩阵中“病案可归档/已归档”行。
- 严重程度：严重
- 改进建议：将 P0 的两条通知触发路径拆成不同断言口径。若选择 mock 高风险 AI 场景，应断言 `sourceEventId/sourceEventType/sourceService` 来自 `AiHighRiskDetectedEvent`；若选择病案 READY 业务动作，应断言 `sourceActionId` 或 `sourceCommandId`、`sourceService=medical-record-service`、`notificationType=CASE_ARCHIVE_READY`、`dedupeKey` 和通知落表。也可以把病案 READY 明确建模为一个跨服务事件并补入事件目录、关键事件表、producer/consumer 与状态机副作用，但不能同时把它作为非事件业务动作又要求事件来源字段。

## 问题 2：Outbox 状态枚举前后不一致，HTTP poller 的待发布状态无法落库和查询

- 问题描述：联调工程约定中写明 HTTP poller 模式会投递 `PUBLISHED_PENDING` 事件，但后续 Outbox 默认实现和统一状态枚举只定义 `NEW`、`PUBLISHING`、`PUBLISHED`、`PARTIAL_FAILED`、`FAILED`、`DEAD_LETTERED`，没有 `PUBLISHED_PENDING`。运维 API 又按 `outbox_event.status` 过滤查询。该不一致会导致实现者无法判断待投递事件初始状态到底是 `NEW` 还是 `PUBLISHED_PENDING`，HTTP poller 何时从待投递进入 `PUBLISHING/PARTIAL_FAILED/PUBLISHED`，以及运维查询、重放和归档死信检查应识别哪些状态。
- 所在位置：`a_v21_copy_from_v20.md` 的“联调工程约定”HTTP poller 说明；“Outbox 默认实现”；“运维与事件可靠性 API”；Outbox/Inbox 归档资料来源策略与边界状态映射。
- 严重程度：一般
- 改进建议：统一 Outbox 状态机。建议删除 `PUBLISHED_PENDING`，改为 HTTP poller 从 `NEW` 读取、投递中置为 `PUBLISHING`、所有订阅方成功后置为 `PUBLISHED`、部分失败置为 `PARTIAL_FAILED`；或者正式把 `PUBLISHED_PENDING` 纳入 Outbox 状态枚举、运维筛选、归档映射和重放前置条件。无论选择哪种，都需要给出 HTTP poller 在多订阅方场景下每个订阅方成功/失败记录的位置，避免只靠一个总状态丢失 handler 级失败信息。

## 问题 3：挂号收费创建路径在服务依赖方向中仍保留“调用或发布”双口径

- 问题描述：文档后文已多处固定挂号费用默认由 `registration-service` 同步调用 `billing-service` 创建，并明确 `RegistrationCreatedEvent` 不再由 `billing-service` 消费创建挂号费用。但服务间依赖方向仍写成 `registration-service` “创建挂号费用时调用或发布给 `billing-service`”。这与 Saga、挂号 API、状态机和关键事件表的唯一默认路径冲突，容易使实现者误以为挂号收费可以走事件创建，从而重新引入“同步返回 `chargeBillId`”与“异步建单”并存的问题，影响支付入口可用条件、`WAIT_PAY_BILL_PENDING` 补偿和 P0 对 `ChargeBillCreatedEvent` 的断言。
- 所在位置：`a_v21_copy_from_v20.md` 的“服务间依赖方向”中 `registration-service` 描述；“挂号 Saga”；挂号 API `POST /api/registrations`；`Registration` 状态机；关键事件表 `RegistrationCreatedEvent`。
- 严重程度：一般
- 改进建议：将服务依赖方向中的表述收敛为“挂号费用默认且唯一可验收路径为同步调用 `billing-service` 创建，失败进入 `WAIT_PAY_BILL_PENDING` 并由后台补偿重试同一同步命令；`RegistrationCreatedEvent` 仅用于读模型和通知，不作为挂号收费创建触发源”。若仍希望保留事件建单作为非默认扩展，应明确不适用于挂号 P0/验收路径，并单独说明异步路径下响应 DTO、支付入口禁用、补偿和事件断言如何变化。

## 问题 4：`NotificationRequestedEvent` 的 producer 写为“任意业务服务”，与 AI 高风险唯一 producer 口径存在例外但未在事件表中约束

- 问题描述：文档已明确 AI 高风险通知请求只能由 `ai-service` 内部通知请求生成器基于 `AiHighRiskDetectedEvent` 派生，业务服务不得发布同类高风险通知请求。但关键事件表中 `NotificationRequestedEvent` 的 producer 仍笼统写为“任意业务服务”，没有在事件契约层约束 `notificationType=AI_HIGH_RISK` 的 producer 只能是 `ai-service`。这会让通用事件表与 AI 高风险生产者矩阵之间形成隐性例外，下游实现事件校验、契约测试或通知去重时仍可能允许处方、医技、门诊等业务服务直接发布高风险通知请求，重新造成双生产路径。
- 所在位置：`a_v21_copy_from_v20.md` 的关键事件表 `NotificationRequestedEvent` 行；AI 高风险通知生产者矩阵；通知触发矩阵“AI 高风险提醒”行；处方审核和 AI 相关 API 副作用说明。
- 严重程度：一般
- 改进建议：在 `NotificationRequestedEvent` 关键事件表中增加按 `notificationType` 的 producer 约束，至少明确 `AI_HIGH_RISK` 只能由 `ai-service` 发布，病案 READY 只能由 `medical-record-service` 发布，AI 排班生成完成只能由 `catalog-service` 发布。同步要求 `notification-service` 或契约测试拒绝不符合 producer 矩阵的通知请求，避免通用 producer 描述覆盖场景级唯一生产规则。
