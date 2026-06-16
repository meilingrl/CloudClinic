# 计划审查报告（v3 r1）

## 审查结果
REJECTED

## 发现

- **[一般]** OutboxDelivery 和 InboxEvent 缺少设计文档要求的人工跳过元数据字段。2_design.md:1344 明确规定"人工跳过通过 manualSkip=true、skipReason、archiveImpact=NON_BLOCKING/BLOCKING_ACCEPTED、skippedBy、skippedAt 写入 inbox_event、outbox_delivery 或运维审计"，这些字段是 P0 归档检查 blocking 判定的基础（2_design.md:1332 明确引用 archiveImpact 判定归档阻断解除），应在初始 schema 中包含，否则 R18 ops-service 需额外 Flyway 迁移，且早期 Flyway baseline 已落地后再加列更易出错。

- **[一般]** DeliveryStatus 枚举包含 SKIPPED 状态，与设计文档事件可靠性方案矛盾。2_design.md:1344 明确说"不通过未定义状态表达"，人工跳过应通过元数据字段而非状态值表达。使用 SKIPPED 状态会丢失原始投递结果上下文（FAILED+manualSkip=true 保留了失败事实+跳过原因，而 SKIPPED 状态丢失了失败事实），且与归档检查 archiveImpact 判定路径不一致——归档检查需同时看 deliveryStatus 和 archiveImpact，而非仅看一个 SKIPPED 状态。

- **[轻微]** BaseEntity 继承使基础设施表（OutboxEvent/InboxEvent/OutboxDelivery/IdempotencyRecord）获得 created_by/updated_by 字段，而设计文档（3_technical_design.md:319）仅对"所有业务表"指定这些字段，对公共表仅列出 created_at/updated_at。@Version 对 OutboxEvent 状态并发保护有益，created_by/updated_by 为无害冗余列，不影响正确性。

- **[轻微]** IdempotencyStatus（PROCESSING/COMPLETED/EXPIRED）和 DeliveryStatus（除 SKIPPED 外）的具体枚举值未在设计文档中显式列举，但属于基于公共表约定的合理推断，不影响正确性。

## 修改要求

1. **OutboxDelivery 增加人工跳过字段**：问题——2_design.md:1344 要求 manualSkip/skipReason/archiveImpact/skippedBy/skippedAt 写入 outbox_delivery，任务未包含；为什么是问题——这些字段是 R18 ops 人工跳过操作和 P0 归档 archiveImpact 判定的存储基础，缺失将导致 schema 不完整和后续迁移；期望修正方向——在 OutboxDelivery 实体中增加 manualSkip（Boolean）、skipReason（String）、archiveImpact（枚举：NON_BLOCKING/BLOCKING_ACCEPTED 或 String）、skippedBy（String）、skippedAt（LocalDateTime）字段。

2. **InboxEvent 增加人工跳过字段**：同上理由，2_design.md:1344 也要求 manualSkip/skipReason/archiveImpact/skippedBy/skippedAt 写入 inbox_event；期望修正方向——在 InboxEvent 实体中增加同样字段。

3. **DeliveryStatus 移除 SKIPPED**：问题——SKIPPED 状态与设计文档"不通过未定义状态表达"的跳过机制矛盾，丢失原始投递结果上下文；为什么是问题——归档检查需同时依据 deliveryStatus（保留原始事实）和 manualSkip+archiveImpact（表达跳过决策），SKIPPED 状态破坏了这一分层；期望修正方向——从 DeliveryStatus 枚举中移除 SKIPPED，人工跳过通过 manualSkip=true + archiveImpact 元数据表达，deliveryStatus 保持原始值（FAILED 或 DEAD_LETTERED）。
