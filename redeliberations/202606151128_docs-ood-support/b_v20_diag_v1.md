# OOD 设计质量审查报告（v20）

## 发现的问题

### 1. 需求兼容入口已列出，但网关路由没有覆盖旧路径，兼容承诺无法落地

- 问题描述：文档在“需求接口兼容矩阵”中要求原始需求显式给出的 `api/...` 路径作为网关兼容入口保留，并列出了医生、挂号、分诊、处方、病历等旧路径映射。但后文“网关 routes 与 Feign 配置”只配置了新 REST 风格前缀，例如 `/api/registrations/**`、`/api/prescriptions/**`、`/api/medical-records/**`，没有配置 `/api/doctor/**`、`/api/registration/**`、`/api/triage/**`、`/api/prescription/**`、`/api/medical-record/**` 等兼容前缀。实现者按网关路由表编码时，旧验收脚本和前端兼容 client 仍会 404。
- 所在位置：`a_v20_copy_from_v19.md` 的“需求接口兼容矩阵”（约第 184-205 行）与“网关 routes 与 Feign 配置”（约第 1203-1205 行）。
- 严重程度：严重
- 改进建议：在网关 routes 表中显式补充所有兼容前缀及目标服务，例如 `/api/doctor/** -> catalog-service`、`/api/registration/** -> registration-service`、`/api/triage/** -> patient-service`、`/api/prescription/** -> prescription-service`、`/api/medical-record/** -> medical-record-service`。同时说明兼容路径与正式路径共享认证、幂等、traceId、错误码和 Knife4j 兼容分组，避免只在矩阵中声明但部署不可达。

### 2. P0 事件覆盖口径内部不一致，`ChargeBillCreatedEvent` 是否必测存在冲突

- 问题描述：事件目录覆盖矩阵把 `ChargeBillCreatedEvent` 标记为 `P0 最小联调=是` 且“不裁剪”，但紧随其后的 P0 最小验收事件清单没有包含该事件。后文最小验收脚本也只描述 `billing-service` 创建收费单和发布支付成功事件，没有明确断言 `ChargeBillCreatedEvent`。这会导致验收脚本编写者无法判断收费单创建事件是否属于 P0 必测事件，也违背文档自身“P0 事件必须同时出现在全系统目录、关键事件表、相关状态机和最小验收脚本”的约束。
- 所在位置：`a_v20_copy_from_v19.md` 的“事件目录覆盖矩阵”（约第 113 行）、P0 最小验收事件清单（约第 150 行）、“最小验收脚本”（约第 1201 行）。
- 严重程度：严重
- 改进建议：统一 P0 口径。若 `ChargeBillCreatedEvent` 是 P0 必测，应加入 P0 事件清单和最小验收脚本断言，并明确挂号费、医嘱费或处方费中至少哪一类收费单创建事件必须被断言。若不要求 P0 必测，应将覆盖矩阵中的 P0 标记改为“否”，并说明其只属于完整交付或 P1 覆盖。

### 3. `NotificationRequestedEvent` 关键事件契约缺少自身幂等所依赖的 `sourceEventId`

- 问题描述：P0 验收要求断言 `NotificationRequestedEvent` 的 `sourceEventId`、幂等键和通知落表；通知触发矩阵也多次使用 `sourceEventId` 作为通知去重依据。但关键事件表中 `NotificationRequestedEvent` 的 payload 最小字段没有包含 `sourceEventId`、`sourceEventType` 或 `sourceService`，幂等键却写成 `notify:{sourceEventId}:{target}`。按该契约实现时，消费者无法从事件 payload 中稳定计算幂等键，也难以追溯通知请求来自病案可归档、高风险 AI、AI 排班完成还是其他业务事件。
- 所在位置：`a_v20_copy_from_v19.md` 的 P0 最小验收说明（约第 150 行）、关键事件表 `NotificationRequestedEvent` 行（约第 935 行）、“通知触发矩阵”（约第 1081-1103 行）。
- 严重程度：严重
- 改进建议：将 `sourceEventId`、`sourceEventType`、`sourceService`、`notificationType`、`dedupeKey` 或等价字段加入 `NotificationRequestedEvent.payload` 最小字段；明确由生产方生成还是由统一事件信封透传。对非事件触发的业务动作也应定义稳定 `sourceActionId` 或 `sourceCommandId`，并同步更新幂等键规则、P0 断言和通知落表字段。

### 4. 通知生产路径对部分事件仍存在矩阵与关键事件表不一致

- 问题描述：事件目录覆盖矩阵把 `PromptTemplatePublishedEvent` 和 `KnowledgeIndexReadyEvent` 的“通知投递”标记为“否”，但关键事件表却把 `notification-service` 列为这两个事件的 consumer，并在读模型更新中写了管理端提示或通知语义。通知触发矩阵也没有列出 Prompt 模板发布或知识索引就绪通知。实现者无法判断通知服务到底是否应订阅这两个事件、是否落通知表、是否进入 WebSocket/REST 补拉。
- 所在位置：`a_v20_copy_from_v19.md` 的事件目录覆盖矩阵（约第 140-141 行）、关键事件表 `PromptTemplatePublishedEvent` 和 `KnowledgeIndexReadyEvent` 行（约第 927-928 行）、“通知触发矩阵”（约第 1081-1103 行）。
- 严重程度：一般
- 改进建议：二选一统一：如果这两个事件需要管理端通知，应将覆盖矩阵“通知投递”改为“是”，并在通知触发矩阵补充通知类型、目标角色、幂等键和 REST 补拉字段；如果不需要通知，应从关键事件表 consumer 中移除 `notification-service`，把“管理端提示”改为 AI 配置读模型刷新或前端查询结果。

### 5. P0 最短演示对病案归档的通过条件仍有残留歧义

- 问题描述：前文要求 P0 必须通过正式病历确认并调用归档接口断言 `CaseArchivedEvent`，但“微服务最小独立部署清单”的 P0 最短端到端演示仍写成“病案检查返回 ready 或明确 blocking；事件断言覆盖 P0 事件清单”。如果病案检查返回 blocking，则无法合法调用归档接口，也无法产生 `CaseArchivedEvent`。这会让 P0 脚本存在两种互斥解释：允许 blocking 也算 P0 通过，或必须 ready 才能断言归档事件。
- 所在位置：`a_v20_copy_from_v19.md` 的 P0 最小验收说明（约第 150 行）、“微服务最小独立部署清单”P0 行（约第 1155 行）、验收层级表 P0 行（约第 1165 行）、最小验收脚本（约第 1201 行）。
- 严重程度：一般
- 改进建议：将 P0 主路径固定为“病案检查必须达到 READY，随后调用归档接口并断言 `CaseArchivedEvent`”。如果需要展示 blocking，应作为 P1 或 P0 附加负向用例，不应与 P0 成功路径混写。同步修改 P0 行中的“ready 或明确 blocking”表述。
