根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告结论已由质询报告确认（LOCATED）。本轮迭代应优先修复以下质量问题：

1. **`NotificationRequestedEvent` 的来源字段约束仍未形成可直接编码的 XOR 校验规则**
   - 所在位置：`a_v23_copy_from_v22.md` 的 `NotificationRequestedPayload` 定义；“关键事件表”中 `NotificationRequestedEvent`；“WebSocket 通知设计”的通知幂等说明；P0 通知断言说明。
   - 严重程度：一般
   - 改进建议：在事件契约表和 DTO 约束中明确两类来源的 XOR 规则：事件来源必须提供 `sourceEventId/sourceEventType/sourceService`，动作来源必须提供 `sourceActionId` 或 `sourceCommandId` 加 `sourceService`，两类来源不能同时缺失；若允许同时携带，应规定优先级和幂等键生成规则。为 `AI_HIGH_RISK`、`CASE_ARCHIVE_READY`、`AI_SCHEDULE_DRAFT_COMPLETED` 各补一条最小 payload 示例，并要求契约测试覆盖缺来源、非法 producer、事件/动作来源冲突三类错误。

2. **事件覆盖矩阵的“通知投递=是”和通知触发矩阵未完全逐项闭合**
   - 所在位置：`a_v23_copy_from_v22.md` 的“事件目录覆盖矩阵”；“关键事件表”；“通知触发矩阵”。
   - 严重程度：一般
   - 改进建议：把通知触发矩阵作为唯一通知生成清单，逐项核对事件覆盖矩阵。对每个“通知投递=是”的事件，要么在通知触发矩阵中补齐通知类型、目标计算、幂等键和展示字段，要么把覆盖矩阵改为“否/仅读模型/被某通知类型合并覆盖”。同时同步关键事件表的 consumers，避免 `notification-service` 是否订阅某事件只在一处隐含出现。

3. **`/ws/session-control` 控制通道缺少网关路由和连接契约，权限即时刷新落地仍有缺口**
   - 所在位置：`a_v23_copy_from_v22.md` 的“WebSocket 通知设计”中 `/ws/session-control` 与 `AUTH_PERMISSION_REFRESH`；“网关 routes 与 Feign 配置”；“Knife4j 与前端代理”；“前端结构设计”。
   - 严重程度：严重
   - 改进建议：补齐 `/ws/session-control` 的工程契约：网关路由或网关本地 handler、握手 URL、JWT 校验、消息 schema、心跳、断线重连、最后权限版本补偿查询、与 `/ws/notifications` 的并存关系、前端由哪个 store 建连和关闭。如果该通道由网关自身承载，应在网关职责、部署端口、Vite/Nginx `/ws` 代理和 P0/P1 验收脚本中明确；如果由其他服务承载，应说明为什么它不进入普通通知体系、是否落任何审计记录。

4. **AI 流式完成提示的显式通知扩展规则不够可编码**
   - 所在位置：`a_v23_copy_from_v22.md` 的关键事件表 `AiStreamCompletedEvent`；关键事件表 `NotificationRequestedEvent`；“通知触发矩阵”中的“AI 流式完成提示”；“AI 流式场景绑定”。
   - 严重程度：一般
   - 改进建议：要么删除通用“AI 流式完成提示”的扩展口径，明确 AI completion 默认只刷新业务读模型；要么新增 AI completion 通知子矩阵，逐场景列出 `notificationType`、合法 producer、目标用户、`dedupeKey`、payload 字段和是否落表。例如 `MEDICAL_RECORD_DRAFT_COMPLETED` 只能由 `medical-record-service` 发布，`IMAGE_ANALYSIS_COMPLETED` 只能由 `medical-tech-service` 发布，并同步到 `NotificationRequestedEvent` producer 校验表。

5. **P0 最短脚本要求病案归档达到 `READY`，但缺少最短脚本的数据构造约束**
   - 所在位置：`a_v23_copy_from_v22.md` 的“P0 最小验收必须至少覆盖...”说明；“最小验收脚本”；“病案归档资料清单”和“病案归档边界状态映射”。
   - 严重程度：一般
   - 改进建议：在最小验收脚本后补一张 P0 `READY` 数据条件表，按资料项列出必须存在、必须不存在、允许 warning 的最小状态组合。明确 P0 不进入退款、退药、人工处理、医技取消、更正、死信 blocking；检查或检验二选一即可；处置必须完成；处方必须已支付且发药完成；正式病历必须 `CONFIRMED`；通知失败和 AI 降级是否允许作为 warning 归档及是否需要 `confirmWarnings=true`。

6. **微服务设计已覆盖大量接口，但缺少面向编码任务分解的服务骨架优先级**
   - 所在位置：`a_v23_copy_from_v22.md` 的“微服务最小独立部署清单”“验收层级”“最小验收脚本”“联调工程约定”。
   - 严重程度：一般
   - 改进建议：在不削弱微服务实际独立部署要求的前提下，补充工程实施里程碑。建议按阶段列出：第一阶段网关/auth/catalog/patient/registration/billing/outpatient/ai/notification 最小骨架；第二阶段 medical-tech/treatment/prescription/pharmacy/medical-record 接入 P0 链路；第三阶段 ops、退款、发票日结、影像 AI、排班、Prompt/RAG 完整能力。每阶段明确必须可运行的 API、事件、schema、seed 数据、前端页面和允许 mock 的边界。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 替换、AI 流式基础接口、WebSocket 普通通知、AI 排班、影像 AI、Prompt/RAG、微服务实际拆分、核心 API/状态机、事件契约、运维 API、退款闭环、病案归档来源策略、核心查询 API、AI 流式恢复、需求兼容入口和 P0/P1/P2 验收分层等问题，已在后续版本中得到充分补强；本轮不要重新削弱这些设计，也不要把已存在的运维 API、验收分层或微服务独立部署误判为缺失。
- 持续存在的问题：通知体系仍是多轮反复出现的薄弱点，集中在 `NotificationRequestedEvent` 来源字段、producer 校验、通知触发矩阵与事件目录闭合、权限变化不进入普通通知后的控制通道落地，以及 P0 通知断言口径。事件覆盖矩阵、关键事件表、通知触发矩阵、WebSocket/REST 通知 API 和 P0 脚本必须同步修改，不能只修一处。
- 持续存在的问题：P0 最短验收路径与完整设计之间仍需要更清晰的落地边界。历史轮次已确认 P0 必须维持真实微服务独立部署且不能降低完整交付要求；本轮只补“最短可成功跑通的 READY 数据条件”和“编码里程碑”，不要把完整交付能力改成 API 桩或延期交付。
- 新发现的问题：`/ws/session-control` 已从普通通知中拆出，但还没有形成网关路由、握手、心跳、重连和权限版本补偿查询的工程契约；AI 流式完成提示也缺少按场景的通知 producer 与 payload 约束。这两个问题需要在现有设计基础上闭合，不应回退为普通通知落表方案。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v23_copy_from_v22.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
