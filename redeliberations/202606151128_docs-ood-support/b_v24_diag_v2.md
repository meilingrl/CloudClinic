# OOD 设计质量审查报告（第 24 轮，v2）

## 问题 1：归档边界映射中 Outbox/Inbox 的可通过状态仍与统一状态枚举不一致

- 问题描述：文档在 Outbox 默认实现中将 Outbox 状态统一为 `NEW/PUBLISHING/PUBLISHED/PARTIAL_FAILED/FAILED/DEAD_LETTERED`，Inbox 状态统一为 `RECEIVED/PROCESSING/PROCESSED/RETRYING/SKIPPED_OLD_VERSION/FAILED/DEAD_LETTERED`；P0 READY 数据条件也使用 `PROCESSED/PUBLISHED` 或 `SKIPPED_OLD_VERSION` 区分当前 visit 相关事件是否已处理。但病案归档边界状态映射的 Outbox/Inbox 行仍把 requiredStatus 写为 `PROCESSED`、`SKIPPED` 或人工确认不影响归档，其中 `SKIPPED` 不在统一 Inbox 状态枚举中，`PROCESSED` 不属于 Outbox 总状态，且“人工确认不影响归档”没有对应的状态字段或审计字段。这样会导致实现 `medical-record-service` 归档检查和 `ops-service` 跳过事件时无法直接按枚举过滤：Outbox 已发布、Inbox 已处理、旧版本跳过、人工跳过四类情况的落库字段不闭合。
- 所在位置：待审产出“病案归档边界状态映射”中 Outbox/Inbox 行；“P0 READY 数据条件”中 Outbox/Inbox 行；“Outbox 默认实现”状态枚举说明；“运维与事件可靠性 API”中 skip 接口响应。
- 严重程度：一般
- 改进建议：将归档边界映射拆成 Outbox、Inbox 和运维人工跳过三个判定口径。Outbox 可通过状态应使用 `PUBLISHED`，HTTP poller 多订阅方还应要求影响当前 visit 的相关 `outbox_delivery.deliveryStatus` 全部成功或被明确跳过；Inbox 可通过状态应使用 `PROCESSED` 或 `SKIPPED_OLD_VERSION`。若允许人工跳过影响归档的事件，应在 `inbox_event` 或运维审计中定义可编码字段，例如 `manualSkip=true`、`skipReason`、`archiveImpact=NON_BLOCKING/BLOCKING_ACCEPTED`、`skippedBy`、`skippedAt`，并在归档检查中明确其是否解除 blocking，避免使用未定义的 `SKIPPED`。

## 问题 2：AI 病历草稿 final 仲裁引用了未定义的草稿状态

- 问题描述：文档已将 `MedicalRecordDraftStatus` 收敛为 `AI_GENERATING`、`AI_DRAFT`、`EDITING`、`READY_FOR_CONFIRM`、`ABANDONED`，并在唯一状态枚举表和归档边界映射中沿用这组状态。但 AI 病历 final 回写仲裁规则又允许更高 `finalVersion` 在草稿处于 `AI_GENERATING`、`AI_DRAFT` 或 `DEGRADED_EDITABLE` 时替代当前 AI 版本。`DEGRADED_EDITABLE` 是 AI 排班草案 `ScheduleSuggestionDraft.generationStatus` 的状态，不属于 `MedicalRecordDraft.status`。实现者若按该规则编码，会遇到实体枚举、数据库约束、接口响应和 final 回写条件不一致：要么无法编译/落库，要么私自扩展 `MedicalRecordDraftStatus`，进而影响草稿编辑保护和归档判断。
- 所在位置：待审产出“核心抽象 / MedicalRecordDraftStatus”；“AI 病历生成与病案归档”中 AI 病历 final 回写仲裁规则；“唯一状态枚举表”中 `MedicalRecordDraft` 行；“病案归档边界状态映射”中“病历草稿未确认”行。
- 严重程度：一般
- 改进建议：统一病历草稿降级状态口径。若病历草稿需要表达“降级但可编辑”，应在 `MedicalRecordDraftStatus`、接口 DTO、状态机和归档映射中新增同名状态，并说明它与 `AI_DRAFT/EDITING` 的转换关系；若不需要新增状态，则将 final 仲裁规则中的 `DEGRADED_EDITABLE` 改为已定义的 `AI_DRAFT` 或 `EDITING`，并通过独立字段（如 `degraded=true`、`parseStatus=DEGRADED_COMPLETED`）表达降级来源，避免复用排班草案状态。

## 问题 3：AI 排班草案完成通知的 sourceActionId 规则与自身 payload 示例不一致

- 问题描述：WebSocket 通知设计给出的 `AI_SCHEDULE_DRAFT_COMPLETED` 最小 payload 示例要求 `sourceActionId=schedule-draft-final:{draftId}:{finalVersion}`；AI completion 通知子矩阵末尾又规定本子矩阵中的 `NotificationRequestedEvent` 均使用动作来源，`sourceActionId` 使用 `{业务对象}:{finalVersion}` 形式。两处都在定义同一通知类型的生产契约，但字符串构造规则不一致，且子矩阵没有明确“业务对象”具体是 `draftId`、`scheduleDraft` 还是 `schedule-draft-final`。这会直接影响 notification-service 的 producer/sourceService/notificationType 契约测试和幂等去重：catalog-service 与 notification-service 若分别按不同格式实现，会出现合法请求被拒绝、同一 final 重复落表或 dedupeKey 无法稳定复现的问题。
- 所在位置：待审产出“WebSocket 通知设计”中 `NotificationRequestedPayload` 最小可编码示例；“AI completion 通知子矩阵”中 `SCHEDULE_SUGGESTION` 行及子矩阵后的动作来源说明；“事件契约 / NotificationRequestedEvent”行。
- 严重程度：一般
- 改进建议：为每个 completion 通知类型固定唯一 `sourceActionId` 模板，并在 payload 示例、子矩阵、事件契约和契约测试中使用同一字符串。例如明确 `AI_SCHEDULE_DRAFT_COMPLETED` 固定为 `schedule-draft-final:{draftId}:{finalVersion}`，`MEDICAL_RECORD_DRAFT_COMPLETED` 固定为 `medical-record-draft-final:{draftId}:{finalVersion}`，`IMAGE_ANALYSIS_COMPLETED` 固定为 `image-analysis-final:{analysisId}:{finalVersion}`；同时让默认 `dedupeKey` 明确由该 `sourceActionId` 派生，避免再使用含糊的 `{业务对象}:{finalVersion}`。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一轮问题 1 可能误判通知合并覆盖口径。 | 接受。重新核对后，待审文档已在通知触发矩阵中说明 `RegistrationCreatedEvent`、`RegistrationPaidEvent` 不独立生成普通通知，并由收费单、支付成功或队列通知合并覆盖，符合文档自身“可在矩阵中说明合并覆盖”的规则。本版删除该问题。 |
| 上一轮问题 2 对 P0 通知失败口径证据不足。 | 接受。待审文档已明确 P0 必须至少通知落表且 WebSocket 或 REST 补拉可见，同时把在线推送失败但 REST 可补拉限定为 warning。本版删除该问题。 |
| 上一轮问题 3 关于 Outbox/Inbox 状态枚举混用成立。 | 保留并收紧。新版问题 1 明确区分 Outbox 总状态、Inbox 状态和运维人工跳过审计字段，避免把 `PROCESSED`、`PUBLISHED`、`SKIPPED_OLD_VERSION`、人工跳过混为一个 requiredStatus。 |
| 覆盖面不足，应围绕本轮关键修复点重新审查。 | 已重新核对来源 XOR、通知触发闭合、`/ws/session-control`、AI completion 子矩阵、P0 READY 数据条件和工程实施里程碑。未再保留已被文档充分澄清的问题；新增的问题 2 和问题 3 分别来自 AI 病历 final 回写状态口径、AI completion 通知动作来源契约，均会影响实际编码、DTO/枚举落库或契约测试。 |
