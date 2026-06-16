根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. **归档边界映射中 Outbox/Inbox 的可通过状态仍与统一状态枚举不一致**
   - 所在位置：上一轮产出“病案归档边界状态映射”中 Outbox/Inbox 行；“P0 READY 数据条件”中 Outbox/Inbox 行；“Outbox 默认实现”状态枚举说明；“运维与事件可靠性 API”中 skip 接口响应。
   - 严重程度：一般
   - 改进建议：将归档边界映射拆成 Outbox、Inbox 和运维人工跳过三个判定口径。Outbox 可通过状态使用 `PUBLISHED`，HTTP poller 多订阅方还应要求影响当前 visit 的相关 `outbox_delivery.deliveryStatus` 全部成功或被明确跳过；Inbox 可通过状态使用 `PROCESSED` 或 `SKIPPED_OLD_VERSION`。若允许人工跳过影响归档的事件，应在 `inbox_event` 或运维审计中定义可编码字段，例如 `manualSkip=true`、`skipReason`、`archiveImpact=NON_BLOCKING/BLOCKING_ACCEPTED`、`skippedBy`、`skippedAt`，并在归档检查中明确其是否解除 blocking，避免使用未定义的 `SKIPPED` 或“人工确认不影响归档”等不可编码表述。

2. **AI 病历草稿 final 仲裁引用了未定义的草稿状态**
   - 所在位置：上一轮产出“核心抽象 / MedicalRecordDraftStatus”；“AI 病历生成与病案归档”中 AI 病历 final 回写仲裁规则；“唯一状态枚举表”中 `MedicalRecordDraft` 行；“病案归档边界状态映射”中“病历草稿未确认”行。
   - 严重程度：一般
   - 改进建议：统一病历草稿降级状态口径。若病历草稿需要表达“降级但可编辑”，应在 `MedicalRecordDraftStatus`、接口 DTO、状态机和归档映射中新增同名状态，并说明它与 `AI_DRAFT/EDITING` 的转换关系；若不需要新增状态，则将 final 仲裁规则中的 `DEGRADED_EDITABLE` 改为已定义的 `AI_DRAFT` 或 `EDITING`，并通过独立字段（如 `degraded=true`、`parseStatus=DEGRADED_COMPLETED`）表达降级来源，避免复用排班草案状态。

3. **AI 排班草案完成通知的 `sourceActionId` 规则与自身 payload 示例不一致**
   - 所在位置：上一轮产出“WebSocket 通知设计”中 `NotificationRequestedPayload` 最小可编码示例；“AI completion 通知子矩阵”中 `SCHEDULE_SUGGESTION` 行及子矩阵后的动作来源说明；“事件契约 / NotificationRequestedEvent”行。
   - 严重程度：一般
   - 改进建议：为每个 completion 通知类型固定唯一 `sourceActionId` 模板，并在 payload 示例、子矩阵、事件契约和契约测试中使用同一字符串。例如明确 `AI_SCHEDULE_DRAFT_COMPLETED` 固定为 `schedule-draft-final:{draftId}:{finalVersion}`，`MEDICAL_RECORD_DRAFT_COMPLETED` 固定为 `medical-record-draft-final:{draftId}:{finalVersion}`，`IMAGE_ANALYSIS_COMPLETED` 固定为 `image-analysis-final:{analysisId}:{finalVersion}`；同时让默认 `dedupeKey` 明确由该 `sourceActionId` 派生，避免再使用含糊的 `{业务对象}:{finalVersion}`。

上一轮组件B质询报告结论为 `LOCATED`，确认以上三个问题证据充分、逻辑完整、覆盖方向可信。本轮修订应优先按这些问题定向修改，不要重新引入已被质询删除或历史中已解决的问题。

## 历史迭代回顾

- 已解决的问题：早期严重问题大多已不再出现在当前反馈中，包括 Spring AI 替代旧 HTTP Client 抽象、AI 流式接口与业务场景绑定、WebSocket 通知基础能力、AI 排班草案主体模型、影像 AI 分析模型、Prompt/RAG 工程化、微服务拆分、核心 API/状态机/事件契约、管理端基础资料、收费发票日结、退款退药、病案资料来源、服务发现与联调蓝图、需求兼容入口、P0/P1 验收分层、`PermissionChangedEvent` 普通通知口径、`/ws/session-control` 工程契约、通知来源 XOR、P0 READY 数据构造和工程实施里程碑等。不要在本轮大范围重写这些章节，只需保持现有已收敛结论。
- 持续存在的问题：病案归档边界映射与 Outbox/Inbox/人工跳过状态口径从第 7、8、10、21、23、24 轮反复出现，本轮必须彻底闭合状态枚举、落库字段、运维 skip 响应、P0 READY 数据条件和归档检查过滤规则。通知来源和幂等口径从第 20、21、23、24 轮持续出现，本轮必须把 AI completion 通知子矩阵、payload 示例、producer 校验和 `dedupeKey` 派生规则统一到唯一模板。AI 相关 final/降级状态口径虽为本轮新定位，但与历史 AI 流式 final 回写、业务草稿确认和归档边界一致性相关，修订时必须同步状态枚举、DTO 和归档映射。
- 新发现的问题：本轮新增明确指出 `MedicalRecordDraftStatus` 与 `DEGRADED_EDITABLE` 混用，该状态来自 AI 排班草案而非病历草稿；还新增指出 `AI_SCHEDULE_DRAFT_COMPLETED` 的 `sourceActionId` 模板与子矩阵通用动作来源说明不一致。两者都属于局部契约不闭合问题，应定向修正相关表格、示例和契约测试说明。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v24_copy_from_v23.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
