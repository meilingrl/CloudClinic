# 详细设计（v3）

## 概述

在 `common-lib`（含 JPA 依赖）模块中创建 domain 包、event 包、repository 包和 config 包补充，实现所有业务服务的公共 JPA 基础设施类型：BaseEntity、OutboxEvent + OutboxStatus 枚举、OutboxDelivery + DeliveryStatus + ArchiveImpact 枚举、InboxEvent + InboxStatus + ArchiveImpact 枚举、IdempotencyRecord + IdempotencyStatus 枚举、OperationAudit、EventEnvelope\<T\> 泛型、5 个 JPA Repository 接口，以及 JpaAutoConfiguration。所有类型放在 common-lib（含 spring-boot-starter-data-jpa 依赖），api-gateway 仅依赖 common-lib-core（无 JPA），保持隔离。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/BaseEntity.java | 新建 | @MappedSuperclass，业务表公共字段 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/OutboxStatus.java | 新建 | Outbox 事件状态枚举 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/OutboxEvent.java | 新建 | Outbox 事件实体 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/DeliveryStatus.java | 新建 | Outbox 投递明细状态枚举 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/ArchiveImpact.java | 新建 | 人工跳过归档影响枚举 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/OutboxDelivery.java | 新建 | Outbox 投递明细实体 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/InboxStatus.java | 新建 | Inbox 事件状态枚举 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/InboxEvent.java | 新建 | Inbox 事件实体 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/IdempotencyStatus.java | 新建 | 幂等记录状态枚举 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/IdempotencyRecord.java | 新建 | 幂等记录实体 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/OperationAudit.java | 新建 | 操作审计实体 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/event/EventEnvelope.java | 新建 | 统一事件信封泛型 |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/repository/OutboxEventRepository.java | 新建 | OutboxEvent JPA Repository |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/repository/OutboxDeliveryRepository.java | 新建 | OutboxDelivery JPA Repository |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/repository/InboxEventRepository.java | 新建 | InboxEvent JPA Repository |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/repository/IdempotencyRecordRepository.java | 新建 | IdempotencyRecord JPA Repository |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/repository/OperationAuditRepository.java | 新建 | OperationAudit JPA Repository |
| backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/config/JpaAutoConfiguration.java | 新建 | JPA 自动配置，注册 AuditorAware\<String\> |
| backend-services/common-lib/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports | 新建 | 注册 JpaAutoConfiguration |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/domain/BaseEntityTest.java | 新建 | BaseEntity 字段默认值与审计填充单元测试 |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/domain/OutboxEventTest.java | 新建 | OutboxEvent 字段与状态枚举单元测试 |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/domain/OutboxDeliveryTest.java | 新建 | OutboxDelivery 字段与唯一约束单元测试 |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/domain/InboxEventTest.java | 新建 | InboxEvent 字段与状态枚举单元测试 |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/domain/IdempotencyRecordTest.java | 新建 | IdempotencyRecord 字段与状态枚举单元测试 |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/domain/OperationAuditTest.java | 新建 | OperationAudit 字段单元测试 |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/event/EventEnvelopeTest.java | 新建 | EventEnvelope 泛型与字段单元测试 |
| backend-services/common-lib/src/test/java/com/neusoft/cloudclinic/common/config/JpaAutoConfigurationTest.java | 新建 | JpaAutoConfiguration Bean 创建与 AuditorAware 行为单元测试 |

## 类型定义

### BaseEntity
**形态**：class（@MappedSuperclass）
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：业务表公共字段基类，提供 id/createdAt/updatedAt/createdBy/updatedBy/version

```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false, length = 64)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    @Version
    @Column(name = "version")
    private Long version;

    // getter 方法：getId(), getCreatedAt(), getUpdatedAt(), getCreatedBy(), getUpdatedBy(), getVersion()
}
```

**公开接口**：
- `Long getId()`
- `LocalDateTime getCreatedAt()`
- `LocalDateTime getUpdatedAt()`
- `String getCreatedBy()`
- `String getUpdatedBy()`
- `Long getVersion()`

**构造方式**：JPA 默认构造 + 子类继承
**类型关系**：OutboxEvent、OutboxDelivery、InboxEvent、IdempotencyRecord、OperationAudit 均继承 BaseEntity

### OutboxStatus
**形态**：enum
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：Outbox 事件状态枚举

```java
public enum OutboxStatus {
    NEW,
    PUBLISHING,
    PUBLISHED,
    PARTIAL_FAILED,
    FAILED,
    DEAD_LETTERED
}
```

**公开接口**：每个枚举常量的 name()
**构造方式**：Java enum
**类型关系**：OutboxEvent.status 的类型

### OutboxEvent
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：Outbox 事件实体，业务事务内写入，由 publisher 异步发布

```java
@Entity
@Table(name = "outbox_event", indexes = {
    @Index(name = "idx_outbox_event_status", columnList = "status"),
    @Index(name = "idx_outbox_event_next_retry_at", columnList = "status, next_retry_at")
})
public class OutboxEvent extends BaseEntity {

    @Column(name = "event_id", nullable = false, unique = true, length = 64)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    @Column(name = "event_version", nullable = false)
    private Integer eventVersion;

    @Column(name = "topic", nullable = false, length = 256)
    private String topic;

    @Column(name = "routing_key", nullable = false, length = 256)
    private String routingKey;

    @Column(name = "aggregate_type", nullable = false, length = 64)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false, length = 64)
    private String aggregateId;

    @Column(name = "aggregate_version", nullable = false)
    private Integer aggregateVersion;

    @Column(name = "payload_json", nullable = false, columnDefinition = "TEXT")
    private String payloadJson;

    @Column(name = "headers_json", columnDefinition = "TEXT")
    private String headersJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private OutboxStatus status;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "trace_id", length = 64)
    private String traceId;

    // getter/setter 方法：getEventId(), setEventId(), ... 全部字段
}
```

**公开接口**：
- `String getEventId()` / `void setEventId(String eventId)`
- `String getEventType()` / `void setEventType(String eventType)`
- `Integer getEventVersion()` / `void setEventVersion(Integer eventVersion)`
- `String getTopic()` / `void setTopic(String topic)`
- `String getRoutingKey()` / `void setRoutingKey(String routingKey)`
- `String getAggregateType()` / `void setAggregateType(String aggregateType)`
- `String getAggregateId()` / `void setAggregateId(String aggregateId)`
- `Integer getAggregateVersion()` / `void setAggregateVersion(Integer aggregateVersion)`
- `String getPayloadJson()` / `void setPayloadJson(String payloadJson)`
- `String getHeadersJson()` / `void setHeadersJson(String headersJson)`
- `OutboxStatus getStatus()` / `void setStatus(OutboxStatus status)`
- `Integer getRetryCount()` / `void setRetryCount(Integer retryCount)`
- `LocalDateTime getNextRetryAt()` / `void setNextRetryAt(LocalDateTime nextRetryAt)`
- `LocalDateTime getPublishedAt()` / `void setPublishedAt(LocalDateTime publishedAt)`
- `String getTraceId()` / `void setTraceId(String traceId)`
- 继承 BaseEntity 的 getId(), getCreatedAt(), getUpdatedAt(), getCreatedBy(), getUpdatedBy(), getVersion()

**构造方式**：JPA 默认构造 + setter；业务代码 new OutboxEvent() 后逐字段赋值
**类型关系**：继承 BaseEntity；status 引用 OutboxStatus 枚举；被 OutboxEventRepository 管理

### DeliveryStatus
**形态**：enum
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：Outbox 投递明细状态枚举

```java
public enum DeliveryStatus {
    PENDING,
    DELIVERING,
    DELIVERED,
    FAILED,
    DEAD_LETTERED
}
```

**公开接口**：每个枚举常量的 name()
**构造方式**：Java enum
**类型关系**：OutboxDelivery.deliveryStatus 的类型；不含 SKIPPED 状态，人工跳过通过 manualSkip=true + archiveImpact 元数据表达

### ArchiveImpact
**形态**：enum
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：人工跳过操作对归档的影响等级

```java
public enum ArchiveImpact {
    NON_BLOCKING,
    BLOCKING_ACCEPTED
}
```

**公开接口**：每个枚举常量的 name()
**构造方式**：Java enum
**类型关系**：OutboxDelivery.archiveImpact 和 InboxEvent.archiveImpact 的类型

### OutboxDelivery
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：Outbox 投递明细，记录每个订阅方/handler 的投递状态

```java
@Entity
@Table(name = "outbox_delivery",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_outbox_delivery_event_subscriber_handler",
        columnNames = {"event_id", "subscriber_service", "handler_name"}
    ),
    indexes = {
        @Index(name = "idx_outbox_delivery_status", columnList = "delivery_status"),
        @Index(name = "idx_outbox_delivery_next_retry_at", columnList = "delivery_status, next_retry_at")
    }
)
public class OutboxDelivery extends BaseEntity {

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "subscriber_service", nullable = false, length = 64)
    private String subscriberService;

    @Column(name = "handler_name", nullable = false, length = 128)
    private String handlerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false, length = 32)
    private DeliveryStatus deliveryStatus;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "last_attempt_at")
    private LocalDateTime lastAttemptAt;

    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "manual_skip", nullable = false)
    private Boolean manualSkip;

    @Column(name = "skip_reason", length = 512)
    private String skipReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "archive_impact", length = 32)
    private ArchiveImpact archiveImpact;

    @Column(name = "skipped_by", length = 64)
    private String skippedBy;

    @Column(name = "skipped_at")
    private LocalDateTime skippedAt;

    // getter/setter 方法：全部字段
}
```

**公开接口**：
- `String getEventId()` / `void setEventId(String eventId)`
- `String getSubscriberService()` / `void setSubscriberService(String subscriberService)`
- `String getHandlerName()` / `void setHandlerName(String handlerName)`
- `DeliveryStatus getDeliveryStatus()` / `void setDeliveryStatus(DeliveryStatus deliveryStatus)`
- `Integer getAttemptCount()` / `void setAttemptCount(Integer attemptCount)`
- `String getLastError()` / `void setLastError(String lastError)`
- `LocalDateTime getLastAttemptAt()` / `void setLastAttemptAt(LocalDateTime lastAttemptAt)`
- `LocalDateTime getNextRetryAt()` / `void setNextRetryAt(LocalDateTime nextRetryAt)`
- `LocalDateTime getDeliveredAt()` / `void setDeliveredAt(LocalDateTime deliveredAt)`
- `Boolean getManualSkip()` / `void setManualSkip(Boolean manualSkip)`
- `String getSkipReason()` / `void setSkipReason(String skipReason)`
- `ArchiveImpact getArchiveImpact()` / `void setArchiveImpact(ArchiveImpact archiveImpact)`
- `String getSkippedBy()` / `void setSkippedBy(String skippedBy)`
- `LocalDateTime getSkippedAt()` / `void setSkippedAt(LocalDateTime skippedAt)`
- 继承 BaseEntity 的 getId(), getCreatedAt(), getUpdatedAt(), getCreatedBy(), getUpdatedBy(), getVersion()

**构造方式**：JPA 默认构造 + setter
**类型关系**：继承 BaseEntity；deliveryStatus 引用 DeliveryStatus；archiveImpact 引用 ArchiveImpact；被 OutboxDeliveryRepository 管理；唯一约束 eventId + subscriberService + handlerName

### InboxStatus
**形态**：enum
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：Inbox 事件状态枚举

```java
public enum InboxStatus {
    RECEIVED,
    PROCESSING,
    PROCESSED,
    RETRYING,
    SKIPPED_OLD_VERSION,
    FAILED,
    DEAD_LETTERED
}
```

**公开接口**：每个枚举常量的 name()
**构造方式**：Java enum
**类型关系**：InboxEvent.status 的类型；不含通用 SKIPPED 状态

### InboxEvent
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：Inbox 事件实体，消费者端去重与处理状态记录

```java
@Entity
@Table(name = "inbox_event", indexes = {
    @Index(name = "idx_inbox_event_event_id", columnList = "event_id"),
    @Index(name = "idx_inbox_event_status", columnList = "status")
})
public class InboxEvent extends BaseEntity {

    @Column(name = "event_id", nullable = false, unique = true, length = 64)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    @Column(name = "handler_name", nullable = false, length = 128)
    private String handlerName;

    @Column(name = "source_service", nullable = false, length = 64)
    private String sourceService;

    @Column(name = "aggregate_id", nullable = false, length = 64)
    private String aggregateId;

    @Column(name = "aggregate_version", nullable = false)
    private Integer aggregateVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private InboxStatus status;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "trace_id", length = 64)
    private String traceId;

    @Column(name = "manual_skip", nullable = false)
    private Boolean manualSkip;

    @Column(name = "skip_reason", length = 512)
    private String skipReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "archive_impact", length = 32)
    private ArchiveImpact archiveImpact;

    @Column(name = "skipped_by", length = 64)
    private String skippedBy;

    @Column(name = "skipped_at")
    private LocalDateTime skippedAt;

    // getter/setter 方法：全部字段
}
```

**公开接口**：
- `String getEventId()` / `void setEventId(String eventId)`
- `String getEventType()` / `void setEventType(String eventType)`
- `String getHandlerName()` / `void setHandlerName(String handlerName)`
- `String getSourceService()` / `void setSourceService(String sourceService)`
- `String getAggregateId()` / `void setAggregateId(String aggregateId)`
- `Integer getAggregateVersion()` / `void setAggregateVersion(Integer aggregateVersion)`
- `InboxStatus getStatus()` / `void setStatus(InboxStatus status)`
- `Integer getRetryCount()` / `void setRetryCount(Integer retryCount)`
- `String getLastError()` / `void setLastError(String lastError)`
- `LocalDateTime getProcessedAt()` / `void setProcessedAt(LocalDateTime processedAt)`
- `String getTraceId()` / `void setTraceId(String traceId)`
- `Boolean getManualSkip()` / `void setManualSkip(Boolean manualSkip)`
- `String getSkipReason()` / `void setSkipReason(String skipReason)`
- `ArchiveImpact getArchiveImpact()` / `void setArchiveImpact(ArchiveImpact archiveImpact)`
- `String getSkippedBy()` / `void setSkippedBy(String skippedBy)`
- `LocalDateTime getSkippedAt()` / `void setSkippedAt(LocalDateTime skippedAt)`
- 继承 BaseEntity 的 getId(), getCreatedAt(), getUpdatedAt(), getCreatedBy(), getUpdatedBy(), getVersion()

**构造方式**：JPA 默认构造 + setter
**类型关系**：继承 BaseEntity；status 引用 InboxStatus；archiveImpact 引用 ArchiveImpact；被 InboxEventRepository 管理

### IdempotencyStatus
**形态**：enum
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：幂等记录状态枚举

```java
public enum IdempotencyStatus {
    PROCESSING,
    COMPLETED,
    EXPIRED
}
```

**公开接口**：每个枚举常量的 name()
**构造方式**：Java enum
**类型关系**：IdempotencyRecord.status 的类型

### IdempotencyRecord
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：幂等记录，防止重复请求产生副作用

```java
@Entity
@Table(name = "idempotency_record",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_idempotency_record_key",
        columnNames = "idempotency_key"
    )
)
public class IdempotencyRecord extends BaseEntity {

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 128)
    private String idempotencyKey;

    @Column(name = "action", nullable = false, length = 64)
    private String action;

    @Column(name = "business_key", nullable = false, length = 128)
    private String businessKey;

    @Column(name = "request_hash", length = 64)
    private String requestHash;

    @Column(name = "response_snapshot", columnDefinition = "TEXT")
    private String responseSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private IdempotencyStatus status;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    // getter/setter 方法：全部字段
}
```

**公开接口**：
- `String getIdempotencyKey()` / `void setIdempotencyKey(String idempotencyKey)`
- `String getAction()` / `void setAction(String action)`
- `String getBusinessKey()` / `void setBusinessKey(String businessKey)`
- `String getRequestHash()` / `void setRequestHash(String requestHash)`
- `String getResponseSnapshot()` / `void setResponseSnapshot(String responseSnapshot)`
- `IdempotencyStatus getStatus()` / `void setStatus(IdempotencyStatus status)`
- `LocalDateTime getExpiresAt()` / `void setExpiresAt(LocalDateTime expiresAt)`
- 继承 BaseEntity 的 getId(), getCreatedAt(), getUpdatedAt(), getCreatedBy(), getUpdatedBy(), getVersion()

**构造方式**：JPA 默认构造 + setter
**类型关系**：继承 BaseEntity；status 引用 IdempotencyStatus；被 IdempotencyRecordRepository 管理；唯一约束 idempotencyKey

### OperationAudit
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.common.domain
**职责**：操作审计记录

```java
@Entity
@Table(name = "operation_audit", indexes = {
    @Index(name = "idx_operation_audit_business", columnList = "business_type, business_id"),
    @Index(name = "idx_operation_audit_operator", columnList = "operator_id")
})
public class OperationAudit extends BaseEntity {

    @Column(name = "operation_type", nullable = false, length = 64)
    private String operationType;

    @Column(name = "business_type", nullable = false, length = 64)
    private String businessType;

    @Column(name = "business_id", nullable = false, length = 64)
    private String businessId;

    @Column(name = "operator_id", nullable = false, length = 64)
    private String operatorId;

    @Column(name = "operator_role", length = 32)
    private String operatorRole;

    @Column(name = "trace_id", length = 64)
    private String traceId;

    @Column(name = "detail_json", columnDefinition = "TEXT")
    private String detailJson;

    @Column(name = "result", length = 32)
    private String result;

    // getter/setter 方法：全部字段
}
```

**公开接口**：
- `String getOperationType()` / `void setOperationType(String operationType)`
- `String getBusinessType()` / `void setBusinessType(String businessType)`
- `String getBusinessId()` / `void setBusinessId(String businessId)`
- `String getOperatorId()` / `void setOperatorId(String operatorId)`
- `String getOperatorRole()` / `void setOperatorRole(String operatorRole)`
- `String getTraceId()` / `void setTraceId(String traceId)`
- `String getDetailJson()` / `void setDetailJson(String detailJson)`
- `String getResult()` / `void setResult(String result)`
- 继承 BaseEntity 的 getId(), getCreatedAt(), getUpdatedAt(), getCreatedBy(), getUpdatedBy(), getVersion()

**构造方式**：JPA 默认构造 + setter
**类型关系**：继承 BaseEntity；被 OperationAuditRepository 管理

### EventEnvelope\<T\>
**形态**：class（泛型）
**包路径**：com.neusoft.cloudclinic.common.event
**职责**：统一事件信封，所有跨服务事件使用此信封包装

```java
public class EventEnvelope<T> {

    private String eventId;
    private String eventType;
    private Integer eventVersion;
    private String producer;
    private LocalDateTime occurredAt;
    private String traceId;
    private String tenant;
    private String operatorId;
    private String operatorRole;
    private String businessType;
    private String businessId;
    private Integer aggregateVersion;
    private String idempotencyKey;
    private T payload;

    // 全参构造
    public EventEnvelope(String eventId, String eventType, Integer eventVersion,
            String producer, LocalDateTime occurredAt, String traceId,
            String tenant, String operatorId, String operatorRole,
            String businessType, String businessId, Integer aggregateVersion,
            String idempotencyKey, T payload) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.eventVersion = eventVersion;
        this.producer = producer;
        this.occurredAt = occurredAt;
        this.traceId = traceId;
        this.tenant = tenant;
        this.operatorId = operatorId;
        this.operatorRole = operatorRole;
        this.businessType = businessType;
        this.businessId = businessId;
        this.aggregateVersion = aggregateVersion;
        this.idempotencyKey = idempotencyKey;
        this.payload = payload;
    }

    // 无参构造（Jackson 反序列化）
    public EventEnvelope() {}

    // getter/setter 方法：全部字段
}
```

**公开接口**：
- `String getEventId()` / `void setEventId(String eventId)`
- `String getEventType()` / `void setEventType(String eventType)`
- `Integer getEventVersion()` / `void setEventVersion(Integer eventVersion)`
- `String getProducer()` / `void setProducer(String producer)`
- `LocalDateTime getOccurredAt()` / `void setOccurredAt(LocalDateTime occurredAt)`
- `String getTraceId()` / `void setTraceId(String traceId)`
- `String getTenant()` / `void setTenant(String tenant)`
- `String getOperatorId()` / `void setOperatorId(String operatorId)`
- `String getOperatorRole()` / `void setOperatorRole(String operatorRole)`
- `String getBusinessType()` / `void setBusinessType(String businessType)`
- `String getBusinessId()` / `void setBusinessId(String businessId)`
- `Integer getAggregateVersion()` / `void setAggregateVersion(Integer aggregateVersion)`
- `String getIdempotencyKey()` / `void setIdempotencyKey(String idempotencyKey)`
- `T getPayload()` / `void setPayload(T payload)`

**构造方式**：全参构造（业务代码创建事件时使用）+ 无参构造（Jackson 反序列化）
**类型关系**：独立泛型类，不继承 BaseEntity（非 JPA 实体，仅用于传输层序列化/反序列化）

### OutboxEventRepository
**形态**：interface（extends JpaRepository\<OutboxEvent, Long\>）
**包路径**：com.neusoft.cloudclinic.common.repository
**职责**：OutboxEvent JPA Repository

```java
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    Optional<OutboxEvent> findByEventId(String eventId);

    List<OutboxEvent> findByStatus(OutboxStatus status);

    List<OutboxEvent> findByStatusAndNextRetryAtBefore(OutboxStatus status, LocalDateTime before);

    boolean existsByEventId(String eventId);
}
```

**公开接口**：
- `Optional<OutboxEvent> findByEventId(String eventId)` — 按 eventId 查询
- `List<OutboxEvent> findByStatus(OutboxStatus status)` — 按状态查询
- `List<OutboxEvent> findByStatusAndNextRetryAtBefore(OutboxStatus status, LocalDateTime before)` — 查询待重试事件
- `boolean existsByEventId(String eventId)` — 按 eventId 判重
- 继承 JpaRepository 的全部 CRUD 方法

**构造方式**：Spring Data JPA 自动实现
**类型关系**：依赖 OutboxEvent、OutboxStatus

### OutboxDeliveryRepository
**形态**：interface（extends JpaRepository\<OutboxDelivery, Long\>）
**包路径**：com.neusoft.cloudclinic.common.repository
**职责**：OutboxDelivery JPA Repository

```java
public interface OutboxDeliveryRepository extends JpaRepository<OutboxDelivery, Long> {

    List<OutboxDelivery> findByEventId(String eventId);

    Optional<OutboxDelivery> findByEventIdAndSubscriberServiceAndHandlerName(
            String eventId, String subscriberService, String handlerName);

    List<OutboxDelivery> findByDeliveryStatus(DeliveryStatus deliveryStatus);

    List<OutboxDelivery> findByDeliveryStatusAndNextRetryAtBefore(
            DeliveryStatus deliveryStatus, LocalDateTime before);
}
```

**公开接口**：
- `List<OutboxDelivery> findByEventId(String eventId)` — 按 eventId 查询所有投递明细
- `Optional<OutboxDelivery> findByEventIdAndSubscriberServiceAndHandlerName(String eventId, String subscriberService, String handlerName)` — 按唯一约束三字段查询
- `List<OutboxDelivery> findByDeliveryStatus(DeliveryStatus deliveryStatus)` — 按投递状态查询
- `List<OutboxDelivery> findByDeliveryStatusAndNextRetryAtBefore(DeliveryStatus deliveryStatus, LocalDateTime before)` — 查询待重试投递明细
- 继承 JpaRepository 的全部 CRUD 方法

**构造方式**：Spring Data JPA 自动实现
**类型关系**：依赖 OutboxDelivery、DeliveryStatus

### InboxEventRepository
**形态**：interface（extends JpaRepository\<InboxEvent, Long\>）
**包路径**：com.neusoft.cloudclinic.common.repository
**职责**：InboxEvent JPA Repository

```java
public interface InboxEventRepository extends JpaRepository<InboxEvent, Long> {

    Optional<InboxEvent> findByEventId(String eventId);

    boolean existsByEventId(String eventId);

    List<InboxEvent> findByStatus(InboxStatus status);

    List<InboxEvent> findByStatusAndRetryCountLessThan(InboxStatus status, int maxRetryCount);
}
```

**公开接口**：
- `Optional<InboxEvent> findByEventId(String eventId)` — 按 eventId 查询（去重）
- `boolean existsByEventId(String eventId)` — 按 eventId 判重
- `List<InboxEvent> findByStatus(InboxStatus status)` — 按状态查询
- `List<InboxEvent> findByStatusAndRetryCountLessThan(InboxStatus status, int maxRetryCount)` — 查询可重试的 Inbox 事件
- 继承 JpaRepository 的全部 CRUD 方法

**构造方式**：Spring Data JPA 自动实现
**类型关系**：依赖 InboxEvent、InboxStatus

### IdempotencyRecordRepository
**形态**：interface（extends JpaRepository\<IdempotencyRecord, Long\>）
**包路径**：com.neusoft.cloudclinic.common.repository
**职责**：IdempotencyRecord JPA Repository

```java
public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, Long> {

    Optional<IdempotencyRecord> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    List<IdempotencyRecord> findByStatusAndExpiresAtBefore(
            IdempotencyStatus status, LocalDateTime before);
}
```

**公开接口**：
- `Optional<IdempotencyRecord> findByIdempotencyKey(String idempotencyKey)` — 按幂等键查询
- `boolean existsByIdempotencyKey(String idempotencyKey)` — 按幂等键判重
- `List<IdempotencyRecord> findByStatusAndExpiresAtBefore(IdempotencyStatus status, LocalDateTime before)` — 查询已过期记录
- 继承 JpaRepository 的全部 CRUD 方法

**构造方式**：Spring Data JPA 自动实现
**类型关系**：依赖 IdempotencyRecord、IdempotencyStatus

### OperationAuditRepository
**形态**：interface（extends JpaRepository\<OperationAudit, Long\>）
**包路径**：com.neusoft.cloudclinic.common.repository
**职责**：OperationAudit JPA Repository

```java
public interface OperationAuditRepository extends JpaRepository<OperationAudit, Long> {

    List<OperationAudit> findByBusinessTypeAndBusinessId(String businessType, String businessId);

    Page<OperationAudit> findByOperatorId(String operatorId, Pageable pageable);
}
```

**公开接口**：
- `List<OperationAudit> findByBusinessTypeAndBusinessId(String businessType, String businessId)` — 按业务类型+ID查询审计记录
- `Page<OperationAudit> findByOperatorId(String operatorId, Pageable pageable)` — 按操作人分页查询
- 继承 JpaRepository 的全部 CRUD 方法

**构造方式**：Spring Data JPA 自动实现
**类型关系**：依赖 OperationAudit

### JpaAutoConfiguration
**形态**：class（@Configuration）
**包路径**：com.neusoft.cloudclinic.common.config
**职责**：JPA 自动配置，注册 AuditorAware\<String\> Bean 提供 createdBy/updatedBy，启用 @CreatedDate/@LastModifiedDate/@CreatedBy/@LastModifiedBy

```java
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAutoConfiguration {

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            CurrentUserInfo user = CurrentUserHolder.get();
            if (user != null && user.getAccountId() != null) {
                return Optional.of(String.valueOf(user.getAccountId()));
            }
            return Optional.of("system");
        };
    }
}
```

**公开接口**：
- `AuditorAware<String> auditorAware()` — 提供 AuditorAware Bean，从 CurrentUserHolder 获取当前用户 accountId，未登录时返回 "system"
- 通过 `@EnableJpaAuditing(auditorAwareRef = "auditorAware")` 激活 JPA 审计

**构造方式**：Spring Boot 自动配置机制实例化
**类型关系**：依赖 CurrentUserHolder、CurrentUserInfo（来自 common-lib-core security 包）；被 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册

自动配置注册文件 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 内容：
```
com.neusoft.cloudclinic.common.config.JpaAutoConfiguration
```

## 错误处理

- JPA 实体本身不抛出业务异常；持久化层异常由 Spring Data JPA 框架转换为 DataAccessException，由各服务的 GlobalExceptionHandler 统一处理
- OutboxEvent/OutboxDelivery/InboxEvent 的状态转换由上层服务代码负责校验，本层仅提供数据载体
- EventEnvelope 是纯 POJO，不含错误处理逻辑
- JpaAutoConfiguration 中 AuditorAware 在无法获取当前用户时返回 "system"，不抛异常

## 行为契约

### BaseEntity
- **前置条件**：子类被 JPA 持久化前，id 为 null
- **后置条件**：持久化后 id 由数据库生成，createdAt/updatedAt 由 JPA Auditing 自动填充，createdBy/updatedBy 由 AuditorAware 提供，version 初始为 0
- **状态变化**：每次更新 updatedAt 自动刷新，version 递增；乐观锁冲突抛 ObjectOptimisticLockingFailureException
- **调用顺序**：new 子类 → set 字段 → save → 自动填充审计字段

### OutboxEvent
- **前置条件**：eventId 全局唯一
- **后置条件**：新建时 status=NEW, retryCount=0, nextRetryAt=null
- **状态变化**：publisher 按 NEW→PUBLISHING→PUBLISHED 或 PARTIAL_FAILED 或 FAILED 或 DEAD_LETTERED 推进
- **调用顺序**：业务事务内创建 OutboxEvent(save) → publisher 异步查询 NEW 状态 → 推进状态

### OutboxDelivery
- **前置条件**：eventId + subscriberService + handlerName 组合唯一
- **后置条件**：新建时 deliveryStatus=PENDING, attemptCount=0, manualSkip=false
- **状态变化**：投递推进 PENDING→DELIVERING→DELIVERED 或 FAILED 或 DEAD_LETTERED；人工跳过设 manualSkip=true + archiveImpact + skipReason + skippedBy + skippedAt，deliveryStatus 保持原始值（FAILED 或 DEAD_LETTERED）
- **调用顺序**：创建 OutboxEvent 时同时创建对应 OutboxDelivery 记录

### InboxEvent
- **前置条件**：eventId 全局唯一（幂等去重）
- **后置条件**：新建时 status=RECEIVED, retryCount=0, manualSkip=false
- **状态变化**：RECEIVED→PROCESSING→PROCESSED 或 RETRYING→FAILED 或 DEAD_LETTERED 或 SKIPPED_OLD_VERSION；人工跳过设 manualSkip=true + archiveImpact + skipReason + skippedBy + skippedAt，status 保持原始值（FAILED 或 DEAD_LETTERED）
- **调用顺序**：消费者收到事件 → 检查 eventId 是否已存在 → 不存在则创建 → 处理 → 更新状态

### IdempotencyRecord
- **前置条件**：idempotencyKey 全局唯一
- **后置条件**：新建时 status=PROCESSING
- **状态变化**：PROCESSING→COMPLETED 或 EXPIRED
- **调用顺序**：请求到达 → 查询 idempotencyKey → 不存在则创建(PROCESSING) → 执行业务 → 更新为 COMPLETED → 后续相同 key 请求返回既有结果

### EventEnvelope\<T\>
- **前置条件**：eventId 非空
- **后置条件**：序列化为 JSON 后可被 Jackson 反序列化还原
- **状态变化**：不可变数据载体，无状态变化
- **调用顺序**：构造 EventEnvelope → 序列化为 payloadJson 写入 OutboxEvent → 消费者从 Outbox/Inbox 读取 payloadJson 反序列化为 EventEnvelope

### JpaAutoConfiguration
- **前置条件**：common-lib 被引入且 Spring Data JPA 在 classpath
- **后置条件**：AuditorAware Bean 已注册，@EnableJpaAuditing 已激活
- **状态变化**：无状态变化
- **调用顺序**：Spring Boot 启动 → 加载 JpaAutoConfiguration → 注册 AuditorAware Bean → JPA 实体持久化时自动填充审计字段

## 依赖关系

### 依赖的已有类型
- `com.neusoft.cloudclinic.common.security.CurrentUserHolder` — JpaAutoConfiguration 获取当前用户
- `com.neusoft.cloudclinic.common.security.CurrentUserInfo` — JpaAutoConfiguration 读取 accountId
- `jakarta.persistence.*` — JPA 注解（@Entity, @MappedSuperclass, @Column, @Enumerated, @Version 等）
- `org.springframework.data.jpa.repository.JpaRepository` — Repository 基类
- `org.springframework.data.domain.Page` / `Pageable` — 分页查询
- `org.springframework.data.jpa.repository.config.EnableJpaAuditing` — JPA 审计激活
- `org.springframework.data.domain.AuditorAware` — 审计感知接口
- `org.springframework.boot.autoconfigure.AutoConfiguration` — 自动配置

### 暴露给后续任务的公开接口
- `BaseEntity` — 所有业务服务 JPA 实体继承，提供公共字段和乐观锁
- `OutboxEvent` + `OutboxStatus` + `OutboxEventRepository` — Outbox 事件写入与查询
- `OutboxDelivery` + `DeliveryStatus` + `ArchiveImpact` + `OutboxDeliveryRepository` — 投递明细写入与查询
- `InboxEvent` + `InboxStatus` + `ArchiveImpact` + `InboxEventRepository` — Inbox 事件写入与去重查询
- `IdempotencyRecord` + `IdempotencyStatus` + `IdempotencyRecordRepository` — 幂等记录写入与判重
- `OperationAudit` + `OperationAuditRepository` — 操作审计写入与查询
- `EventEnvelope<T>` — 所有跨服务事件的信封格式
- `JpaAutoConfiguration` — JPA 审计自动配置，消费方引入 common-lib 即自动生效

### 向后兼容
- ErrorCode 枚举已有 18 个常量（含 IDEMPOTENCY_REPLAY、EVENT_PENDING 等），无需新增
- common-lib-core 的 SecurityAutoConfiguration 和 JpaAutoConfiguration 分别注册在不同模块的 auto-configuration.imports 中，互不干扰
- CurrentUserHolder 是 ThreadLocal 实现，JPA 审计回调在持久化线程执行，与 Web 请求线程一致（Spring MVC 默认同步处理），AuditorAware 可正确获取当前用户
