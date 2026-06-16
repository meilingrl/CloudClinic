根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断报告与质询报告已确认（LOCATED）以下问题需要在本轮修订中处理：

1. **P0 对 `NotificationRequestedEvent` 的断言字段与非事件触发通知契约冲突**
   - 严重程度：严重
   - 所在位置：上一轮组件 A 最终产出的 P0 最小验收说明；`NotificationRequestedPayload` 定义；关键事件表 `NotificationRequestedEvent` 行；通知幂等规则与通知触发矩阵中“病案可归档/已归档”行。
   - 改进建议：将 P0 的通知触发路径按来源拆分断言口径。若选择 mock 高风险 AI 场景，应断言 `sourceEventId/sourceEventType/sourceService` 来自 `AiHighRiskDetectedEvent`；若选择病案 READY 业务动作，应断言 `sourceActionId` 或 `sourceCommandId`、`sourceService=medical-record-service`、`notificationType=CASE_ARCHIVE_READY`、`dedupeKey` 和通知落表。若要将病案 READY 建模为跨服务事件，则必须补齐事件目录、关键事件表、producer/consumer 与状态机副作用，不能同时把它作为非事件业务动作又要求事件来源字段。

2. **Outbox 状态枚举前后不一致，HTTP poller 的待发布状态无法落库和查询**
   - 严重程度：一般
   - 所在位置：上一轮组件 A 最终产出的“联调工程约定”HTTP poller 说明；“Outbox 默认实现”；“运维与事件可靠性 API”；Outbox/Inbox 归档资料来源策略与边界状态映射。
   - 改进建议：统一 Outbox 状态机。建议删除 `PUBLISHED_PENDING`，改为 HTTP poller 从 `NEW` 读取、投递中置为 `PUBLISHING`、所有订阅方成功后置为 `PUBLISHED`、部分失败置为 `PARTIAL_FAILED`；或者正式把 `PUBLISHED_PENDING` 纳入 Outbox 状态枚举、运维筛选、归档映射和重放前置条件。无论选择哪种，都需要给出 HTTP poller 在多订阅方场景下每个订阅方成功/失败记录的位置，避免只靠一个总状态丢失 handler 级失败信息。

3. **挂号收费创建路径在服务依赖方向中仍保留“调用或发布”双口径**
   - 严重程度：一般
   - 所在位置：上一轮组件 A 最终产出的“服务间依赖方向”中 `registration-service` 描述；“挂号 Saga”；挂号 API `POST /api/registrations`；`Registration` 状态机；关键事件表 `RegistrationCreatedEvent`。
   - 改进建议：将服务依赖方向中的表述收敛为“挂号费用默认且唯一可验收路径为同步调用 `billing-service` 创建，失败进入 `WAIT_PAY_BILL_PENDING` 并由后台补偿重试同一同步命令；`RegistrationCreatedEvent` 仅用于读模型和通知，不作为挂号收费创建触发源”。若仍保留事件建单作为非默认扩展，应明确不适用于挂号 P0/验收路径，并单独说明异步路径下响应 DTO、支付入口禁用、补偿和事件断言如何变化。

4. **`NotificationRequestedEvent` 的 producer 写为“任意业务服务”，与 AI 高风险唯一 producer 口径存在例外但未在事件表中约束**
   - 严重程度：一般
   - 所在位置：上一轮组件 A 最终产出的关键事件表 `NotificationRequestedEvent` 行；AI 高风险通知生产者矩阵；通知触发矩阵“AI 高风险提醒”行；处方审核和 AI 相关 API 副作用说明。
   - 改进建议：在 `NotificationRequestedEvent` 关键事件表中增加按 `notificationType` 的 producer 约束，至少明确 `AI_HIGH_RISK` 只能由 `ai-service` 发布，病案 READY 只能由 `medical-record-service` 发布，AI 排班生成完成只能由 `catalog-service` 发布。同步要求 `notification-service` 或契约测试拒绝不符合 producer 矩阵的通知请求，避免通用 producer 描述覆盖场景级唯一生产规则。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 集成、AI 流式响应、WebSocket 通知、AI 排班、影像 AI、Prompt/RAG、微服务拆分、基础资料、收费发票日结、处置/医技流程、病案归档、认证授权、兼容接口、P0 微服务独立部署、P0 事件覆盖等问题已在后续迭代中逐步收敛，本轮不应重复展开这些已不再被当前 B 报告指出的问题。
- 持续存在的问题：通知事件契约、通知生产路径唯一性、事件来源字段、挂号收费唯一创建路径、Outbox/Inbox 可靠性状态口径是多轮反馈中反复出现的风险区域，本轮需重点做全局一致性修订，不能只改单处文字。
- 新发现的问题：本轮新增或细化的问题集中在 P0 通知断言与非事件触发来源字段冲突、HTTP poller 使用的 `PUBLISHED_PENDING` 与统一状态枚举冲突、服务依赖方向中残留“调用或发布”双口径、`NotificationRequestedEvent` 通用 producer 描述缺少按通知类型约束。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v21_copy_from_v20.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
