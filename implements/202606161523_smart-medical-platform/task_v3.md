# 任务指令（v3）

## 动作
NEW

## 任务描述

在 `common-lib`（含 JPA）模块中创建 domain 包和 event 包，实现所有业务服务的公共 JPA 基础设施类型：

**domain 包**（`com.neusoft.cloudclinic.common.domain`）：
1. `BaseEntity` — @MappedSuperclass，含 id/createdAt/updatedAt/createdBy/updatedBy/version，@Version 乐观锁
2. `OutboxEvent` — Outbox 事件实体，完整字段（id/eventId/eventType/eventVersion/topic/routingKey/aggregateType/aggregateId/aggregateVersion/payloadJson/headersJson/status/retryCount/nextRetryAt/publishedAt/traceId + BaseEntity 继承字段），OutboxStatus 枚举（NEW/PUBLISHING/PUBLISHED/PARTIAL_FAILED/FAILED/DEAD_LETTERED）
3. `OutboxDelivery` — Outbox 投递明细，完整字段（id/eventId/subscriberService/handlerName/deliveryStatus/attemptCount/lastError/lastAttemptAt/nextRetryAt/deliveredAt/manualSkip/skipReason/archiveImpact/skippedBy/skippedAt + BaseEntity 继承字段），DeliveryStatus 枚举（PENDING/DELIVERING/DELIVERED/FAILED/DEAD_LETTERED），ArchiveImpact 枚举（NON_BLOCKING/BLOCKING_ACCEPTED），唯一约束 eventId+subscriberService+handlerName
4. `InboxEvent` — Inbox 事件实体，完整字段（id/eventId/eventType/handlerName/sourceService/aggregateId/aggregateVersion/status/retryCount/lastError/processedAt/traceId/manualSkip/skipReason/archiveImpact/skippedBy/skippedAt + BaseEntity 继承字段），InboxStatus 枚举（RECEIVED/PROCESSING/PROCESSED/RETRYING/SKIPPED_OLD_VERSION/FAILED/DEAD_LETTERED）
5. `IdempotencyRecord` — 幂等记录，字段（idempotencyKey/action/businessKey/requestHash/responseSnapshot/status/expiresAt + BaseEntity 继承字段），IdempotencyStatus 枚举（PROCESSING/COMPLETED/EXPIRED），唯一约束 idempotencyKey
6. `OperationAudit` — 操作审计，字段（operationType/businessType/businessId/operatorId/operatorRole/traceId/detailJson/result + BaseEntity 继承字段）

**event 包**（`com.neusoft.cloudclinic.common.event`）：
7. `EventEnvelope<T>` — 统一事件信封泛型，字段（eventId/eventType/eventVersion/producer/occurredAt/traceId/tenant/operatorId/operatorRole/businessType/businessId/aggregateVersion/idempotencyKey/payload）

**repository 包**（`com.neusoft.cloudclinic.common.repository`）：
8. `OutboxEventRepository` — JPA Repository
9. `OutboxDeliveryRepository` — JPA Repository
10. `InboxEventRepository` — JPA Repository
11. `IdempotencyRecordRepository` — JPA Repository
12. `OperationAuditRepository` — JPA Repository

**config 包补充**（`com.neusoft.cloudclinic.common.config`）：
13. `JpaAutoConfiguration` — JPA 自动配置，注册 AuditorAware<String> bean 提供 createdBy/updatedBy，启用 @CreatedDate/@LastModifiedDate/@CreatedBy/@LastModifiedBy

预期文件路径：
- `backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/**`
- `backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/event/**`
- `backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/repository/**`
- `backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/config/JpaAutoConfiguration.java`
- 测试：`backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/domain/**`
- 测试：`backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/event/**`

## 选择理由

domain/event 包依赖 R1 的基础类型（ErrorCode、BusinessException），且后续所有业务服务的数据库 schema 和事件机制都依赖它。JPA 实体放在 common-lib（含 JPA 依赖），api-gateway 依赖 common-lib-core（不含 JPA），保持隔离。

## 任务上下文

摘自需求/设计文档：

**公共表约定**（2_design.md:1305）：
- `outbox_event` 至少包含 id、event_id、event_type、event_version、topic、routing_key、aggregate_type、aggregate_id、aggregate_version、payload_json、headers_json、status、retry_count、next_retry_at、published_at、created_at、updated_at、trace_id
- `outbox_delivery` 至少包含 id、event_id、subscriber_service、handler_name、delivery_status、attempt_count、last_error、last_attempt_at、next_retry_at、delivered_at、created_at、updated_at，event_id+subscriber_service+handler_name 唯一约束；人工跳过字段 manual_skip、skip_reason、archive_impact、skipped_by、skipped_at
- `inbox_event` 至少包含 id、event_id、event_type、handler_name、source_service、aggregate_id、aggregate_version、status、retry_count、last_error、processed_at、created_at、trace_id；人工跳过字段 manual_skip、skip_reason、archive_impact、skipped_by、skipped_at
- `idempotency_record` 至少包含 idempotency_key、action、business_key、request_hash、response_snapshot、status、expires_at 和唯一约束

**统一事件信封**（2_design.md:928）：
- eventId、eventType、eventVersion、producer、occurredAt、traceId、tenant、operatorId、operatorRole、businessType、businessId、aggregateVersion、idempotencyKey、payload

**Outbox 状态**（2_design.md:1344）：
- NEW、PUBLISHING、PUBLISHED、PARTIAL_FAILED、FAILED、DEAD_LETTERED

**Inbox 状态**（2_design.md:1344）：
- RECEIVED、PROCESSING、PROCESSED、RETRYING、SKIPPED_OLD_VERSION、FAILED、DEAD_LETTERED

**业务表统一字段**（3_technical_design.md:319）：
- id、created_at、updated_at、created_by、updated_by、version，JPA 使用 @Version 做乐观锁

## 已有代码上下文

- `common-lib-core`：包含 api 包（Result/PageResult/PageRequest/ErrorCode/ErrorDetail）、exception 包（BusinessException/GlobalExceptionHandler）、config 包（JacksonConfig/OpenApiConfig）、security 包（JwtProperties/JwtTokenProvider/ServiceTokenProperties/ServiceTokenProvider/CurrentUser/CurrentUserHolder/CurrentUserArgumentResolver/CurrentUserInfo/SecurityConstants/SecurityAutoConfiguration）
- `common-lib`：pom.xml 依赖 common-lib-core + spring-boot-starter-data-jpa，目前无 Java 源文件
- 父 POM：Spring Boot 3.5.15、Spring Cloud 2025.0.3、Spring AI 1.1.8、Lombok 已配置
- ErrorCode 枚举已有 18 个常量（含 IDEMPOTENCY_REPLAY、EVENT_PENDING 等），无需新增

## 修订说明（v3 r1）
| 审查意见 | 修改措施 |
|---------|---------|
| OutboxDelivery 缺少人工跳过元数据字段（manualSkip/skipReason/archiveImpact/skippedBy/skippedAt），设计文档 2_design.md:1344 明确要求写入 outbox_delivery | OutboxDelivery 实体增加 manualSkip（Boolean）、skipReason（String）、archiveImpact（ArchiveImpact 枚举：NON_BLOCKING/BLOCKING_ACCEPTED）、skippedBy（String）、skippedAt（LocalDateTime）字段 |
| InboxEvent 缺少人工跳过元数据字段，2_design.md:1344 同样要求写入 inbox_event | InboxEvent 实体增加同样五个字段：manualSkip、skipReason、archiveImpact、skippedBy、skippedAt |
| DeliveryStatus 包含 SKIPPED 状态，与设计文档"不通过未定义状态表达跳过"矛盾，丢失原始投递结果上下文 | 从 DeliveryStatus 枚举移除 SKIPPED；人工跳过通过 manualSkip=true + archiveImpact 元数据表达，deliveryStatus 保持原始值（FAILED 或 DEAD_LETTERED） |
