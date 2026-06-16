# 设计审查报告（v3 r1）

## 审查结果
APPROVED

## 发现

- **[轻微]** OutboxEvent 的 `@Index(name = "idx_outbox_event_next_retry_at", columnList = "status, next_retry_at")` 是复合索引，但 OutboxEvent 上没有 `next_retry_at` 的独立单列索引。若存在仅按 `next_retry_at` 范围查询的场景（如 `findByNextRetryAtBefore`），该复合索引因最左前缀规则无法覆盖。不过当前 Repository 查询方法均为 `findByStatusAndNextRetryAtBefore`，复合索引可覆盖，不影响正确性。

- **[轻微]** OutboxDelivery 的 `manualSkip` 字段声明 `@Column(name = "manual_skip", nullable = false)`，而 `InboxEvent` 的 `manualSkip` 同样声明为 `nullable = false`。新建记录时 `manualSkip` 默认值为 `false`，语义正确。但 JPA 实例化时若未显式设置 `manualSkip = false`，Java Boolean 默认为 `null`（包装类型），可能导致 NOT NULL 约束违反。建议在字段声明处赋予 `= false` 初始值。同样适用于 `attemptCount`、`retryCount` 等数值字段。此为编码实践层面建议，不影响设计逻辑正确性。

- **[轻微]** EventEnvelope 的全参构造中 `eventVersion` 参数声明为 `Integer`（包装类型），而 OutboxEvent/InboxEvent 中对应字段也为 `Integer`。考虑到 eventVersion 语义上不允许为 null（事件版本号必须存在），理论上可使用 `int` 原始类型，但设计中选择 `Integer` 是为了与 JPA 实体类型保持一致且支持 Jackson 可选反序列化，可接受。

- **[轻微]** 设计中 OutboxEventRepository 的 `findByStatus` 和 `findByStatusAndNextRetryAtBefore` 返回 `List<OutboxEvent>`，若数据量大可能存在性能风险。但这是 Repository 层面的问题，后续服务层可通过分页或限制查询范围优化，不属于设计缺陷。
