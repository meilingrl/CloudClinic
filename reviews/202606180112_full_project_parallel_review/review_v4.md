# R4: AI、RAG、通知、WebSocket/SSE、病历、病案归档、ops、Outbox/Inbox/死信治理

审查时间：2026-06-18 01:17:50 UTC

### 审查范围

- `docs/2_design.md`
- `backend-services/ai-service/src/main/java/com/neusoft/cloudclinic/ai/**`
- `backend-services/ai-service/src/main/resources/db/migration/**`
- `backend-services/ai-service/src/test/java/com/neusoft/cloudclinic/ai/**`
- `backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/**`
- `backend-services/notification-service/src/main/resources/db/migration/**`
- `backend-services/notification-service/src/test/java/com/neusoft/cloudclinic/notification/**`
- `backend-services/medical-record-service/src/main/java/com/neusoft/cloudclinic/medicalrecord/**`
- `backend-services/medical-record-service/src/main/resources/db/migration/**`
- `backend-services/medical-record-service/src/test/java/com/neusoft/cloudclinic/medicalrecord/**`
- `backend-services/ops-service/src/main/java/com/neusoft/cloudclinic/ops/**`
- `backend-services/ops-service/src/main/resources/application.yml`
- `backend-services/ops-service/src/test/java/com/neusoft/cloudclinic/ops/**`
- `backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/**`
- `backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/event/EventEnvelope.java`
- `backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/repository/**`

### 发现

#### [严重] AI 流式 final 未发布 `AiStreamCompletedEvent`，病历写回不在事件链路内

- **位置**：`backend-services/ai-service/src/main/java/com/neusoft/cloudclinic/ai/application/AiApplicationService.java:142`
- **描述**：`appendChunk` 在收到 final chunk 时只把 `AiStreamSession` 置为 `COMPLETED`、写入 `finalResult` 并更新 `AiInteractionRecord`，没有同事务写入 Outbox 的 `AiStreamCompletedEvent`。`medical-record-service` 侧只有 `/api/internal/medical-record/ai-final` 的同步写回入口，未看到 `AiStreamCompletedEvent` 消费入口。设计要求 P0 断言 `AiStreamCompletedEvent`，且病历草稿应由 `AiStreamCompletedEvent(scene=MEDICAL_RECORD_DRAFT)` 幂等写回；当前实现会使流式生成完成后跨服务读模型无法通过事件推进，P0 事件链路也无法成立。
- **建议**：在 final chunk 事务中写入 `AiStreamCompletedEvent` Outbox，payload 至少包含 `aiRecordId`、`streamSessionNo`、`scene`、`businessType/businessId`、`patientId`、`operatorStaffId`、`finalResult`、RAG/降级信息和 trace/idempotency 信息；`medical-record-service` 增加事件消费者，以 `eventId + handler` 入 Inbox，并用 `draftId` 或 `aiStreamSessionId` 做业务幂等写回。

#### [严重] 病案归档可通过空 checklist 或客户端布尔值绕过 blocking 校验

- **位置**：`backend-services/medical-record-service/src/main/java/com/neusoft/cloudclinic/medicalrecord/application/MedicalRecordApplicationService.java:160`
- **描述**：`ArchiveCaseRequest.checklist` 是可空字段，`archive()` 每次直接调用 `checkArchive(request.visitCaseId(), request.checklist())`。`blockingIssues` 对 `checklist == null` 默认认为支付、医技/处置结果、发药均已完成；即使传入 checklist，也完全信任客户端布尔值。设计要求正式归档时按资料来源策略对未支付、未执行、退款中、结果未完成、未发药、病历未确认等 blocking 资料实时校验，P0 `READY` 条件也必须由事实状态或读模型支撑。当前只要已有正式病历，调用归档接口不传 checklist 或传全 true 就可能发布 `CaseArchivedEvent`，造成未完成就诊被归档。
- **建议**：归档检查应从本服务读模型或同步内网查询各事实源状态，缺失资料默认 blocking；请求体只能携带 `confirmWarnings` 和必要上下文，不能作为事实来源。若存在 warning，归档接口应要求显式确认并把 warning/风险接受说明写入归档快照。

#### [严重] 通知 REST 补拉和已读接口按请求参数指定账号，存在跨账号读取/标记已读风险

- **位置**：`backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/controller/NotificationController.java:27`
- **描述**：`latest`、`pull`、`markRead` 都从 query 参数接收 `accountId`，没有使用当前 JWT 中的账号身份。`markRead` 只校验传入的 `accountId` 是否等于通知记录的 `recipientAccountId`，因此调用者只要把参数改成他人账号 id，就可以读取对方通知或将其通知标记为已读。设计要求通知 REST 补拉和已读由当前登录用户访问，患者/医生等只能访问本人或授权范围内的数据。
- **建议**：Controller 使用 `@CurrentUser CurrentUserInfo` 获取当前账号，服务层以当前账号作为唯一查询条件；管理端跨账号查询另建受权限保护的运维接口。测试补充“携带 A 用户 token 访问 B 用户 accountId 被拒绝”的用例。

#### [一般] `NotificationRequestedEvent` 来源 XOR 契约不完整，无法覆盖设计要求的负例

- **位置**：`backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/dto/NotificationRequestedEventRequest.java:6`
- **描述**：DTO 只有 `sourceEventId`、`sourceCommandId`、`sourceService`，缺少设计要求的 `sourceEventType` 和 `sourceActionId`；`validateSourceXor` 也只检查 `sourceEventId` 与 `sourceCommandId` 二选一。设计要求事件来源三元组 `sourceEventId/sourceEventType/sourceService` 与动作来源 `sourceActionId` 或 `sourceCommandId` XOR，并拒绝缺来源、非法 producer/sourceService 与 notificationType 组合、事件来源和动作来源同时出现。当前实现不能表达 `CASE_ARCHIVE_READY` 的动作来源，也不能验证 `AI_HIGH_RISK` 必须来自 `ai-service/AiHighRiskDetectedEvent`。
- **建议**：扩展 DTO 和表结构，增加 `source_event_type`、`source_action_id`、`notification_type` 等字段；按通知类型建立允许的 producer/source 组合矩阵；XOR 校验改为“事件来源组”和“动作来源组”二选一，并补齐三类契约负例测试。

#### [一般] ops 死信治理入口无法落到 R4 服务，且命令缺少 handler 级重放/跳过参数

- **位置**：`backend-services/ops-service/src/main/java/com/neusoft/cloudclinic/ops/config/OpsTargetProperties.java:49`
- **描述**：`ops-service` 默认把目标端点拼成 `/api/internal/{serviceSegment}/ops`，并向这些端点查询 outbox/inbox/dead-letters 或发送 replay/skip；但 R4 涉及的 `ai-service`、`medical-record-service`、`notification-service` 未实现对应 `/ops` 内部端点。`OpsCommandRequest` 也只有 `serviceName/reason/operator/tenant`，没有 `subscriberService`、`handlerName`、`archiveImpact`、`skipReason` 等字段，无法按设计对失败 handler 重放或编码化跳过。结果是运维台只能得到 degraded 转发结果，不能治理各服务自己的 Outbox/Inbox/死信。
- **建议**：在各服务实现统一 `/api/internal/{service}/ops/events/{outbox|inbox|dead-letters}`、`/{eventId}/replay`、`/{eventId}/skip` 端点，返回总状态和 `outbox_delivery`/`inbox_event` 明细；命令 DTO 支持指定 handler、保留原 `eventId`、写入 `manualSkip/skipReason/archiveImpact/skippedBy/skippedAt` 和运维审计。

#### [一般] `InboxEvent` 以 `event_id` 全局唯一，不能记录同一事件的 handler 级处理状态

- **位置**：`backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/InboxEvent.java:19`
- **描述**：`InboxEvent` 有 `handlerName` 字段，但 `eventId` 被标记为 `unique = true`，迁移里也是 `uk_inbox_event_event_id UNIQUE (event_id)`。设计要求 Inbox 记录 `eventId`、handler、处理状态、重试次数和失败原因；同一服务内多个 handler 消费同一事件时，应能分别记录 `PROCESSED`、`FAILED`、`SKIPPED_OLD_VERSION` 或人工跳过信息。当前唯一键会阻止第二个 handler 写入，或者迫使多个 handler 共用一条状态，导致死信定位和病案 blocking 判定失真。
- **建议**：把唯一约束改为 `(event_id, handler_name)`，必要时加 `source_service`；仓库查询也提供按 `eventId + handlerName` 定位的方法。同步调整各服务迁移和 ops 查询结构。

#### [一般] R4 写接口未强制 `Idempotency-Key`，重复请求可能产生重复副作用

- **位置**：`backend-services/ai-service/src/main/java/com/neusoft/cloudclinic/ai/controller/AiController.java:32`
- **描述**：AI 调用、流式会话创建/追加、知识库导入/索引执行、通知投递、病历生成/保存/归档等接口均没有声明或校验 `Idempotency-Key`；ops replay/skip 虽读取该 header，但 `required = false` 且缺少本地幂等落表。设计要求所有 AI 调用、AI 流式会话、通知投递、病历归档和运维重放/跳过等接口都要求幂等键，重复请求返回原结果而不重复创建通知、AI 调用记录、草稿、归档或事件。当前重复提交可能创建多个 `AiInteractionRecord`/stream session/embedding job，或重复写出归档事件和运维命令。
- **建议**：在相关 Controller 统一要求 `Idempotency-Key`，以业务对象、动作类型和幂等号建立唯一约束；服务层查写 `IdempotencyRecord`，重复请求返回保存的响应快照；测试覆盖缺 header、相同 key 重放、相同 key 不同 request hash 冲突。

### 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 3 |
| 一般 | 4 |
| 轻微 | 0 |

### 总评

R4 范围内的服务骨架、场景化 AI/RAG mock、通知落表推送、病历保存和 common-lib Outbox/Inbox 基础模型已经具备，但关键跨服务闭环还不满足 `docs/2_design.md`：AI final 未事件化，病案归档信任客户端状态，通知补拉存在越权风险，NotificationRequestedEvent 来源契约和 ops 死信治理未达到 P0/完整交付要求。建议优先修复三个严重问题，再统一治理事件明细、内部 ops 端点和幂等约束。
