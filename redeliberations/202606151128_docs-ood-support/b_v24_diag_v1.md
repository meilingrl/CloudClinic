# OOD 设计质量审查报告（第 24 轮）

## 问题 1：事件覆盖矩阵与通知触发矩阵对“合并覆盖通知”的口径仍不一致

- 问题描述：文档要求“通知触发矩阵是唯一通知生成清单”，且说明事件目录覆盖矩阵中“通知投递=是”的事件必须在通知触发矩阵逐项出现；若某事件不独立生成通知，覆盖矩阵应标为“否”或在矩阵中说明仅读模型/被同类通知合并覆盖。但事件覆盖矩阵仍将 `RegistrationCreatedEvent`、`RegistrationPaidEvent` 标为“通知投递=是”，而通知触发矩阵又明确这两个事件“不独立生成普通通知”，分别由收费单待缴费、支付成功或队列通知合并覆盖，且自身不落表、不 WebSocket 推送。这样会让实现者无法判断 `notification-service` 是否需要订阅这两个事件生成 `NotificationRecord`，P0/契约测试也可能错误断言挂号创建或挂号支付本身进入未读通知列表。
- 所在位置：待审产出“事件目录覆盖矩阵”中 `RegistrationCreatedEvent`、`RegistrationPaidEvent` 行；“WebSocket 通知设计 / 通知触发矩阵”中“挂号创建待缴费合并提醒”“挂号支付/候诊创建合并提醒”行。
- 严重程度：一般
- 改进建议：统一“通知投递”字段语义。若 `RegistrationCreatedEvent`、`RegistrationPaidEvent` 只刷新读模型并由其他通知合并覆盖，应在事件覆盖矩阵中将“通知投递”改为“否/合并覆盖”，并在状态机/API 副作用位置明确由 `ChargeBillCreatedEvent`、`PaymentSucceededEvent` 或 `QueueChangedEvent` 负责实际落表和未读数；若坚持标为“是”，则必须在通知触发矩阵补齐这两个事件独立生成通知的 `notificationType`、目标、幂等键、落表字段和 REST 补拉语义。

## 问题 2：P0 验收脚本与 P0 READY 数据条件对通知失败的通过口径不完全一致

- 问题描述：P0 最小验收脚本要求触发一次 `NotificationRequestedEvent`，并且“两条路径都必须通过 WebSocket 或 REST 补拉读到通知”；但 P0 READY 数据条件表又允许“通知在线推送失败但 REST 可补拉”为 warning，并说明“通知失败不阻塞医疗归档”。这两段分别从验收脚本和归档 READY 角度描述通知失败，但没有明确区分“在线 WebSocket 失败但 REST 可补拉成功”与“通知请求落表/补拉也失败”的 P0 处理结果。实现者可能把通知链路失败作为归档 warning 直接放过，从而导致 P0 脚本仍失败；也可能为了满足归档 READY 忽略 P0 对通知可见性的强制断言。
- 所在位置：待审产出“联调工程约定 / 最小验收脚本”中 `NotificationRequestedEvent` 断言描述；“P0 READY 数据条件”表中“通知”行；“病案归档边界状态映射”中“通知”行。
- 严重程度：一般
- 改进建议：把 P0 通知验收拆成两个明确层次：病案归档 READY 可将在线推送失败视为 warning，但 P0 脚本必须至少满足 `NotificationRequestedEvent` 成功消费、`NotificationRecord/Delivery` 落表、REST 补拉可见；若 REST 补拉不可见，应判定 P0 通知断言失败，而不是仅作为归档 warning。相应地，在 P0 READY 数据条件表中补充“通知请求死信或未落表不允许通过 P0 脚本，只是不阻塞医疗事实归档”的说明。

## 问题 3：归档边界映射中 Outbox/Inbox 的 requiredStatus 与统一状态枚举不一致

- 问题描述：Outbox 默认实现将 Outbox 状态统一为 `NEW/PUBLISHING/PUBLISHED/PARTIAL_FAILED/FAILED/DEAD_LETTERED`，Inbox 状态统一为 `RECEIVED/PROCESSING/PROCESSED/RETRYING/SKIPPED_OLD_VERSION/FAILED/DEAD_LETTERED`。但病案归档边界状态映射的 Outbox/Inbox 行把 requiredStatus 写为 `PROCESSED`、`SKIPPED` 或人工确认不影响归档，其中 `SKIPPED` 并不在统一状态枚举中，且 `PROCESSED` 只属于 Inbox，不属于 Outbox。这会影响归档检查按状态过滤当前 visit 相关事件：实现者无法直接用同一字段判断 Outbox 已发布、Inbox 已处理、旧版本跳过或人工跳过。
- 所在位置：待审产出“Outbox 默认实现”；“P0 READY 数据条件”中 Outbox/Inbox 行；“病案归档边界状态映射”中 Outbox/Inbox 行。
- 严重程度：一般
- 改进建议：将归档映射拆分为 Outbox 与 Inbox 两个判定口径。Outbox 可接受状态应使用 `PUBLISHED` 或明确的 handler 级投递成功/人工跳过状态；Inbox 可接受状态应使用 `PROCESSED`、`SKIPPED_OLD_VERSION` 或新增并定义的人工跳过状态。若需要支持“人工确认不影响归档”，应在统一状态枚举、运维 API 和归档映射中增加同名状态或单独字段，例如 `manualOverride=true`/`skipReason`，避免出现未定义的 `SKIPPED`。
