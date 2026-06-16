根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B质询结果为 LOCATED，本轮应将以下诊断问题作为可信修订输入。

1. **需求兼容入口已列出，但网关路由没有覆盖旧路径，兼容承诺无法落地**
   - 所在位置：`a_v20_copy_from_v19.md` 的“需求接口兼容矩阵”（约第 184-205 行）与“网关 routes 与 Feign 配置”（约第 1203-1205 行）。
   - 严重程度：严重
   - 改进建议：在网关 routes 表中显式补充所有兼容前缀及目标服务，例如 `/api/doctor/** -> catalog-service`、`/api/registration/** -> registration-service`、`/api/triage/** -> patient-service`、`/api/prescription/** -> prescription-service`、`/api/medical-record/** -> medical-record-service`。同时说明兼容路径与正式路径共享认证、幂等、traceId、错误码和 Knife4j 兼容分组，避免只在矩阵中声明但部署不可达。

2. **P0 事件覆盖口径内部不一致，`ChargeBillCreatedEvent` 是否必测存在冲突**
   - 所在位置：`a_v20_copy_from_v19.md` 的“事件目录覆盖矩阵”（约第 113 行）、P0 最小验收事件清单（约第 150 行）、“最小验收脚本”（约第 1201 行）。
   - 严重程度：严重
   - 改进建议：统一 P0 口径。若 `ChargeBillCreatedEvent` 是 P0 必测，应加入 P0 事件清单和最小验收脚本断言，并明确挂号费、医嘱费或处方费中至少哪一类收费单创建事件必须被断言。若不要求 P0 必测，应将覆盖矩阵中的 P0 标记改为“否”，并说明其只属于完整交付或 P1 覆盖。

3. **`NotificationRequestedEvent` 关键事件契约缺少自身幂等所依赖的 `sourceEventId`**
   - 所在位置：`a_v20_copy_from_v19.md` 的 P0 最小验收说明（约第 150 行）、关键事件表 `NotificationRequestedEvent` 行（约第 935 行）、“通知触发矩阵”（约第 1081-1103 行）。
   - 严重程度：严重
   - 改进建议：将 `sourceEventId`、`sourceEventType`、`sourceService`、`notificationType`、`dedupeKey` 或等价字段加入 `NotificationRequestedEvent.payload` 最小字段；明确由生产方生成还是由统一事件信封透传。对非事件触发的业务动作也应定义稳定 `sourceActionId` 或 `sourceCommandId`，并同步更新幂等键规则、P0 断言和通知落表字段。

4. **通知生产路径对部分事件仍存在矩阵与关键事件表不一致**
   - 所在位置：`a_v20_copy_from_v19.md` 的事件目录覆盖矩阵（约第 140-141 行）、关键事件表 `PromptTemplatePublishedEvent` 和 `KnowledgeIndexReadyEvent` 行（约第 927-928 行）、“通知触发矩阵”（约第 1081-1103 行）。
   - 严重程度：一般
   - 改进建议：二选一统一：如果这两个事件需要管理端通知，应将覆盖矩阵“通知投递”改为“是”，并在通知触发矩阵补充通知类型、目标角色、幂等键和 REST 补拉字段；如果不需要通知，应从关键事件表 consumer 中移除 `notification-service`，把“管理端提示”改为 AI 配置读模型刷新或前端查询结果。

5. **P0 最短演示对病案归档的通过条件仍有残留歧义**
   - 所在位置：`a_v20_copy_from_v19.md` 的 P0 最小验收说明（约第 150 行）、“微服务最小独立部署清单”P0 行（约第 1155 行）、验收层级表 P0 行（约第 1165 行）、最小验收脚本（约第 1201 行）。
   - 严重程度：一般
   - 改进建议：将 P0 主路径固定为“病案检查必须达到 READY，随后调用归档接口并断言 `CaseArchivedEvent`”。如果需要展示 blocking，应作为 P1 或 P0 附加负向用例，不应与 P0 成功路径混写。同步修改 P0 行中的“ready 或明确 blocking”表述。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 替换旧 HTTP Client、AI 流式响应接口、WebSocket 通知基础能力、AI 排班、影像 AI、Prompt/RAG、微服务拆分、收费/发票/日结、病案归档资料来源、运维死信 API、认证 API、退款和处置人工闭合等大范围缺口，当前诊断未再作为主问题提出，说明主干设计已基本覆盖。
- 已解决的问题：第 17-19 轮反复指出的患者入口兼容、需求显式接口兼容矩阵、P0 与完整交付边界、AI 高风险通知生产路径等问题，在上一轮已部分收敛；本轮问题集中转向“兼容矩阵已列出但网关 routes 未落地”“通知事件字段和矩阵仍不一致”等残留一致性问题。
- 持续存在的问题：跨章节一致性仍是主要风险。历史多轮反复出现事件目录、状态机、关键事件表、通知矩阵和验收脚本不一致的问题，本轮继续表现为 `ChargeBillCreatedEvent` P0 口径冲突、`NotificationRequestedEvent` payload 与幂等键不一致、Prompt/RAG 事件是否通知不一致。
- 持续存在的问题：验收可执行性仍需重点收敛。第 18-20 轮持续反馈 P0 事件清单、最短演示脚本和归档通过条件不一致，本轮仍需把 P0 主路径固定为病案检查 READY 后归档成功并断言 `CaseArchivedEvent`。
- 持续存在的问题：需求兼容入口从“未覆盖”演进为“矩阵已声明但网关路由不可达”。本轮应补齐网关 routes、认证、幂等、traceId、错误码和 Knife4j 分组说明，避免兼容承诺停留在文档矩阵。
- 新发现的问题：`NotificationRequestedEvent` 自身 payload 未包含幂等和追溯所需的来源字段，是本轮在通知契约层面识别出的更细粒度缺陷，应同步更新事件表、通知触发矩阵、P0 断言和通知落表字段。
- 新发现的问题：`PromptTemplatePublishedEvent` 与 `KnowledgeIndexReadyEvent` 是否进入通知服务在覆盖矩阵、关键事件表和通知触发矩阵之间存在冲突，需要明确选择“管理端通知”或“只刷新 AI 配置读模型”。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v20_copy_from_v19.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
