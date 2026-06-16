# 再审议判定报告（v21）

## 判定结果

RETRY

## 判定理由

组件B诊断报告列出 1 个严重问题和 3 个一般问题，问题涉及 P0 验收脚本断言与通知事件契约冲突、Outbox 状态枚举不一致、挂号收费创建路径仍存在双口径、以及 `NotificationRequestedEvent` producer 约束与 AI 高风险唯一生产者口径不一致。组件B质询报告结论为 LOCATED，且实际轮次 1 小于最大轮次 12，表示审查问题已被提前确认而非因轮次耗尽未能定位。因此根据判定标准，审查报告包含严重或一般等级问题，应重新运行组件A。

## 需要解决的问题

- **问题描述**：P0 对 `NotificationRequestedEvent` 的断言字段与非事件触发通知契约冲突。病案检查进入 READY 属于业务动作而非既有跨服务事件，但 P0 要求断言 `sourceEventId/sourceEventType/sourceService`，会迫使实现伪造事件来源，破坏通知来源追溯和幂等规则。
- **所在位置**：`a_v21_copy_from_v20.md` 的 P0 最小验收说明；`NotificationRequestedPayload` 定义；关键事件表 `NotificationRequestedEvent` 行；通知幂等规则与通知触发矩阵中“病案可归档/已归档”行。
- **严重程度**：严重
- **改进建议**：将 P0 的通知触发路径按来源拆分断言口径。AI 高风险场景断言事件来源字段来自 `AiHighRiskDetectedEvent`；病案 READY 业务动作断言 `sourceActionId` 或 `sourceCommandId`、`sourceService=medical-record-service`、`notificationType=CASE_ARCHIVE_READY`、`dedupeKey` 和通知落表。若要将病案 READY 建模为跨服务事件，应补齐事件目录、关键事件表、producer/consumer 与状态机副作用。

- **问题描述**：Outbox 状态枚举前后不一致，HTTP poller 的待发布状态无法落库和查询。联调工程约定使用 `PUBLISHED_PENDING`，但统一状态枚举和默认实现未包含该状态，运维 API 又按 `outbox_event.status` 过滤。
- **所在位置**：`a_v21_copy_from_v20.md` 的“联调工程约定”HTTP poller 说明；“Outbox 默认实现”；“运维与事件可靠性 API”；Outbox/Inbox 归档资料来源策略与边界状态映射。
- **严重程度**：一般
- **改进建议**：统一 Outbox 状态机。删除 `PUBLISHED_PENDING` 并规定 HTTP poller 从 `NEW` 读取、投递中置为 `PUBLISHING`、成功后置为 `PUBLISHED`、部分失败置为 `PARTIAL_FAILED`；或正式把 `PUBLISHED_PENDING` 纳入状态枚举、运维筛选、归档映射和重放前置条件，并明确多订阅方成功/失败记录位置。

- **问题描述**：挂号收费创建路径在服务依赖方向中仍保留“调用或发布”双口径，与 Saga、挂号 API、状态机和关键事件表中已收敛的同步创建路径冲突。
- **所在位置**：`a_v21_copy_from_v20.md` 的“服务间依赖方向”中 `registration-service` 描述；“挂号 Saga”；挂号 API `POST /api/registrations`；`Registration` 状态机；关键事件表 `RegistrationCreatedEvent`。
- **严重程度**：一般
- **改进建议**：将服务依赖方向收敛为挂号费用默认且唯一可验收路径为同步调用 `billing-service` 创建，失败进入 `WAIT_PAY_BILL_PENDING` 并由后台补偿重试同一同步命令；明确 `RegistrationCreatedEvent` 仅用于读模型和通知，不作为挂号收费创建触发源。

- **问题描述**：`NotificationRequestedEvent` 的 producer 写为“任意业务服务”，与 AI 高风险唯一 producer 口径存在例外但未在事件表中约束，可能重新允许其他业务服务直接发布高风险通知请求。
- **所在位置**：`a_v21_copy_from_v20.md` 的关键事件表 `NotificationRequestedEvent` 行；AI 高风险通知生产者矩阵；通知触发矩阵“AI 高风险提醒”行；处方审核和 AI 相关 API 副作用说明。
- **严重程度**：一般
- **改进建议**：在 `NotificationRequestedEvent` 关键事件表中增加按 `notificationType` 的 producer 约束，至少明确 `AI_HIGH_RISK` 只能由 `ai-service` 发布，病案 READY 只能由 `medical-record-service` 发布，AI 排班生成完成只能由 `catalog-service` 发布，并要求契约测试或 `notification-service` 拒绝不符合 producer 矩阵的通知请求。
