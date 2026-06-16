# 再审议判定报告（v20）

## 判定结果

RETRY

## 判定理由

组件B诊断报告识别出 5 个明确质量问题，其中 3 个为严重问题、2 个为一般问题。组件B质询报告结果为 LOCATED，确认这些问题具备跨章节证据、严重程度划分合理，且会影响接口可达性、P0 事件验收口径、通知事件幂等消费、通知订阅语义和 P0 病案归档验收可执行性。

根据判定标准，审查报告包含严重或一般等级的问题时，应判定为 RETRY。

## 需要解决的问题（仅 RETRY 时存在）

- **问题描述**：需求兼容入口已列出，但网关路由没有覆盖旧路径，兼容承诺无法落地。
- **所在位置**：`a_v20_copy_from_v19.md` 的“需求接口兼容矩阵”（约第 184-205 行）与“网关 routes 与 Feign 配置”（约第 1203-1205 行）。
- **严重程度**：严重
- **改进建议**：在网关 routes 表中显式补充所有兼容前缀及目标服务，例如 `/api/doctor/** -> catalog-service`、`/api/registration/** -> registration-service`、`/api/triage/** -> patient-service`、`/api/prescription/** -> prescription-service`、`/api/medical-record/** -> medical-record-service`。同时说明兼容路径与正式路径共享认证、幂等、traceId、错误码和 Knife4j 兼容分组，避免只在矩阵中声明但部署不可达。

- **问题描述**：P0 事件覆盖口径内部不一致，`ChargeBillCreatedEvent` 是否必测存在冲突。
- **所在位置**：`a_v20_copy_from_v19.md` 的“事件目录覆盖矩阵”（约第 113 行）、P0 最小验收事件清单（约第 150 行）、“最小验收脚本”（约第 1201 行）。
- **严重程度**：严重
- **改进建议**：统一 P0 口径。若 `ChargeBillCreatedEvent` 是 P0 必测，应加入 P0 事件清单和最小验收脚本断言，并明确挂号费、医嘱费或处方费中至少哪一类收费单创建事件必须被断言。若不要求 P0 必测，应将覆盖矩阵中的 P0 标记改为“否”，并说明其只属于完整交付或 P1 覆盖。

- **问题描述**：`NotificationRequestedEvent` 关键事件契约缺少自身幂等所依赖的 `sourceEventId`。
- **所在位置**：`a_v20_copy_from_v19.md` 的 P0 最小验收说明（约第 150 行）、关键事件表 `NotificationRequestedEvent` 行（约第 935 行）、“通知触发矩阵”（约第 1081-1103 行）。
- **严重程度**：严重
- **改进建议**：将 `sourceEventId`、`sourceEventType`、`sourceService`、`notificationType`、`dedupeKey` 或等价字段加入 `NotificationRequestedEvent.payload` 最小字段；明确由生产方生成还是由统一事件信封透传。对非事件触发的业务动作也应定义稳定 `sourceActionId` 或 `sourceCommandId`，并同步更新幂等键规则、P0 断言和通知落表字段。

- **问题描述**：通知生产路径对部分事件仍存在矩阵与关键事件表不一致。
- **所在位置**：`a_v20_copy_from_v19.md` 的事件目录覆盖矩阵（约第 140-141 行）、关键事件表 `PromptTemplatePublishedEvent` 和 `KnowledgeIndexReadyEvent` 行（约第 927-928 行）、“通知触发矩阵”（约第 1081-1103 行）。
- **严重程度**：一般
- **改进建议**：二选一统一：如果这两个事件需要管理端通知，应将覆盖矩阵“通知投递”改为“是”，并在通知触发矩阵补充通知类型、目标角色、幂等键和 REST 补拉字段；如果不需要通知，应从关键事件表 consumer 中移除 `notification-service`，把“管理端提示”改为 AI 配置读模型刷新或前端查询结果。

- **问题描述**：P0 最短演示对病案归档的通过条件仍有残留歧义。
- **所在位置**：`a_v20_copy_from_v19.md` 的 P0 最小验收说明（约第 150 行）、“微服务最小独立部署清单”P0 行（约第 1155 行）、验收层级表 P0 行（约第 1165 行）、最小验收脚本（约第 1201 行）。
- **严重程度**：一般
- **改进建议**：将 P0 主路径固定为“病案检查必须达到 READY，随后调用归档接口并断言 `CaseArchivedEvent`”。如果需要展示 blocking，应作为 P1 或 P0 附加负向用例，不应与 P0 成功路径混写。同步修改 P0 行中的“ready 或明确 blocking”表述。
