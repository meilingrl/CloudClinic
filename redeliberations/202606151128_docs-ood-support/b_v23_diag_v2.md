# OOD 设计质量审查报告（v23，修订版）

## 问题 1：`NotificationRequestedEvent` 的来源字段约束仍未形成可直接编码的 XOR 校验规则

- 所在位置：`a_v23_copy_from_v22.md` 的 `NotificationRequestedPayload` 定义；“关键事件表”中 `NotificationRequestedEvent`；“WebSocket 通知设计”的通知幂等说明；P0 通知断言说明。
- 严重程度：一般
- 问题描述：文档已经区分了事件触发通知和非事件触发通知，并在 P0 脚本中说明病案可归档提醒不要求 `sourceEventId/sourceEventType`。但关键事件表仍把 `sourceEventId`、`sourceEventType`、`sourceService`、`sourceActionId/sourceCommandId` 放在同一 payload 字段列表中，仅说明 `sourceActionId/sourceCommandId` 可选，没有把“事件来源”和“动作来源”建成互斥校验模型。实现者在编写 DTO 校验、契约测试和 `notification-service` producer 校验时，仍可能把 `sourceEventId/sourceEventType` 当作全局必填，或允许事件来源与动作来源同时为空/同时存在，导致非事件触发的 `CASE_ARCHIVE_READY`、事件触发的 `AI_HIGH_RISK` 以及后续扩展通知的幂等键生成口径不稳定。
- 改进建议：在事件契约表和 DTO 约束中明确两类来源的 XOR 规则：事件来源必须提供 `sourceEventId/sourceEventType/sourceService`，动作来源必须提供 `sourceActionId` 或 `sourceCommandId` 加 `sourceService`，两类来源不能同时缺失；若允许同时携带，应规定优先级和幂等键生成规则。为 `AI_HIGH_RISK`、`CASE_ARCHIVE_READY`、`AI_SCHEDULE_DRAFT_COMPLETED` 各补一条最小 payload 示例，并要求契约测试覆盖缺来源、非法 producer、事件/动作来源冲突三类错误。

## 问题 2：事件覆盖矩阵的“通知投递=是”和通知触发矩阵未完全逐项闭合

- 所在位置：`a_v23_copy_from_v22.md` 的“事件目录覆盖矩阵”；“关键事件表”；“通知触发矩阵”。
- 严重程度：一般
- 问题描述：当前通知触发矩阵已经覆盖了多数核心通知类型，但仍不是事件覆盖矩阵中所有“通知投递=是”事件的唯一可核对清单。例如事件覆盖矩阵将 `RegistrationCreatedEvent`、`RegistrationCancelledEvent`、`ChargeBillCancelledEvent`、`TreatmentExecutionRecordCorrectedEvent`、`SettlementAdjustmentConfirmedEvent` 等标记为需要通知投递；通知触发矩阵没有逐项声明这些事件是否生成普通通知、仅刷新工作台读模型、被其他通知类型合并覆盖，还是不应投递。文档又规定同一业务事件只能有一条通知生成路径，这会让实现者无法判断这些事件是否需要 `NotificationRecord`、目标用户如何计算、未读数是否变化、REST 补拉是否出现。
- 改进建议：把通知触发矩阵作为唯一通知生成清单，逐项核对事件覆盖矩阵。对每个“通知投递=是”的事件，要么在通知触发矩阵中补齐通知类型、目标计算、幂等键和展示字段，要么把覆盖矩阵改为“否/仅读模型/被某通知类型合并覆盖”。同时同步关键事件表的 consumers，避免 `notification-service` 是否订阅某事件只在一处隐含出现。

## 问题 3：`/ws/session-control` 控制通道缺少网关路由和连接契约，权限即时刷新落地仍有缺口

- 所在位置：`a_v23_copy_from_v22.md` 的“WebSocket 通知设计”中 `/ws/session-control` 与 `AUTH_PERMISSION_REFRESH`；“网关 routes 与 Feign 配置”；“Knife4j 与前端代理”；“前端结构设计”。
- 严重程度：严重
- 问题描述：文档新增了独立于普通通知的 `/ws/session-control`，并说明前端由 `authStore/permissionStore` 刷新权限，这是正确方向。但网关 routes 仍只明确 `/ws/notifications` 到 `notification-service`，没有列出 `/ws/session-control` 的路由归属。文档也未说明该控制通道是由 `api-gateway` 自身承载，还是转发到 `auth-service`/`notification-service`；没有定义握手鉴权、连接生命周期、心跳/重连、断线期间权限版本变化如何补偿查询，以及它是否复用普通通知 WebSocket 的连接管理。由于权限变化已明确不进入普通通知落表和补拉列表，缺少控制通道路由与重连兜底会导致在线权限刷新只能依赖下一次接口报错，无法按设计实现“即时响应”。
- 改进建议：补齐 `/ws/session-control` 的工程契约：网关路由或网关本地 handler、握手 URL、JWT 校验、消息 schema、心跳、断线重连、最后权限版本补偿查询、与 `/ws/notifications` 的并存关系、前端由哪个 store 建连和关闭。如果该通道由网关自身承载，应在网关职责、部署端口、Vite/Nginx `/ws` 代理和 P0/P1 验收脚本中明确；如果由其他服务承载，应说明为什么它不进入普通通知体系、是否落任何审计记录。

## 问题 4：AI 流式完成提示的显式通知扩展规则不够可编码

- 所在位置：`a_v23_copy_from_v22.md` 的关键事件表 `AiStreamCompletedEvent`；关键事件表 `NotificationRequestedEvent`；“通知触发矩阵”中的“AI 流式完成提示”；“AI 流式场景绑定”。
- 严重程度：一般
- 问题描述：文档一方面规定 `AiStreamCompletedEvent` 默认不通知，确需提示时由场景归属业务服务显式发布 `NotificationRequestedEvent`；另一方面 `NotificationRequestedEvent` 的 producer 约束只对 `AI_HIGH_RISK`、`CASE_ARCHIVE_READY`、`AI_SCHEDULE_DRAFT_COMPLETED` 给出明确限制，通知触发矩阵对“AI 流式完成提示”只说必须在场景配置中声明 producer，但没有定义可用的 `notificationType`、每个 AI 场景的合法 producer、目标计算和幂等键字段。下游实现如果要为病历草稿生成完成、影像分析完成或分诊完成增加提示，会缺少可校验的 producer 白名单和 payload 形态；若随意扩展，又会破坏“通知请求必须按 notificationType 校验 producer”的规则。
- 改进建议：要么删除通用“AI 流式完成提示”的扩展口径，明确 AI completion 默认只刷新业务读模型；要么新增 AI completion 通知子矩阵，逐场景列出 `notificationType`、合法 producer、目标用户、`dedupeKey`、payload 字段和是否落表。例如 `MEDICAL_RECORD_DRAFT_COMPLETED` 只能由 `medical-record-service` 发布，`IMAGE_ANALYSIS_COMPLETED` 只能由 `medical-tech-service` 发布，并同步到 `NotificationRequestedEvent` producer 校验表。

## 问题 5：P0 最短脚本要求病案归档达到 `READY`，但缺少最短脚本的数据构造约束

- 所在位置：`a_v23_copy_from_v22.md` 的“P0 最小验收必须至少覆盖...”说明；“最小验收脚本”；“病案归档资料清单”和“病案归档边界状态映射”。
- 严重程度：一般
- 问题描述：文档已明确 P0 要完成正式病历保存、归档检查达到 `READY` 并调用归档接口，这是合理的成功路径。但病案归档资料清单和边界映射非常完整，涉及挂号候诊、检查/检验、处置、处方、收费、发药、正式病历、Outbox/Inbox 等多个 blocking 条件；P0 脚本又要求同时走医技、处置和处方链路。文档没有为 P0 给出“最短可归档病例”的数据构造约束，例如检查或检验只选一个、退款/退药/人工处理不进入 P0、所有费用均即时支付、所有任务必须完成到哪些状态、哪些 warning 需要 `confirmWarnings`。实现者可能按完整归档规则写出检查接口后，却因为 P0 seed 数据或某个非核心资料项状态不满足而长期无法达到 `READY`。
- 改进建议：在最小验收脚本后补一张 P0 `READY` 数据条件表，按资料项列出必须存在、必须不存在、允许 warning 的最小状态组合。明确 P0 不进入退款、退药、人工处理、医技取消、更正、死信 blocking；检查或检验二选一即可；处置必须完成；处方必须已支付且发药完成；正式病历必须 `CONFIRMED`；通知失败和 AI 降级是否允许作为 warning 归档及是否需要 `confirmWarnings=true`。

## 问题 6：微服务设计已覆盖大量接口，但缺少面向编码任务分解的服务骨架优先级

- 所在位置：`a_v23_copy_from_v22.md` 的“微服务最小独立部署清单”“验收层级”“最小验收脚本”“联调工程约定”。
- 严重程度：一般
- 问题描述：产出已经按用户补充约束坚持实际微服务部署，也给出了 P0/P1/P2 验收分层、mock 范围、健康检查和完整交付能力清单；因此不能再判定为“缺少验收分层”。但从实际落地视角看，文档仍偏“最终设计态”，缺少指导学生团队从空仓库开始编码的服务骨架优先级和里程碑拆解。P0 要求十五个左右服务独立运行并完成跨服务闭环，如果不先定义每个服务第一阶段只需实现哪些最小 Controller、schema、Outbox/Inbox handler 和前端页面，团队容易把时间耗在全量骨架和非 P0 分支上，影响主流程闭环。
- 改进建议：在不削弱微服务实际独立部署要求的前提下，补充工程实施里程碑。建议按阶段列出：第一阶段网关/auth/catalog/patient/registration/billing/outpatient/ai/notification 最小骨架；第二阶段 medical-tech/treatment/prescription/pharmacy/medical-record 接入 P0 链路；第三阶段 ops、退款、发票日结、影像 AI、排班、Prompt/RAG 完整能力。每阶段明确必须可运行的 API、事件、schema、seed 数据、前端页面和允许 mock 的边界。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一版问题 4 称运维 API 契约缺失，但原文已有“运维与事件可靠性 API”。 | 接受质询。已删除该问题，不再把已存在的 `/api/ops/events/...` 查询、重放、跳过、脱敏和部分失败语义误判为缺失。 |
| 上一版问题 5 称 P0 缺少验收分层，但原文已有 P0/P1/P2、健康检查、mock 范围和完整交付能力清单。 | 接受质询。已删除“缺少验收分层”的判断，改为更精确的问题 6：在既有验收分层之上，仍缺少从编码落地出发的服务骨架优先级和开发里程碑。该建议不要求弱化微服务独立部署。 |
| `/ws/session-control` 问题中“前端状态模型完全缺失”的表述过度。 | 接受质询。修订后只聚焦网关路由、连接归属、握手/重连和断线兜底缺口；同时承认原文已经说明由 `authStore/permissionStore` 消费控制消息并刷新权限。 |
| 审查覆盖面偏窄，未充分覆盖接口、状态机、事件和异常边界。 | 已重新核查患者/挂号/门诊/医技/处置/处方/收费/药房/病案/AI/通知/运维关键章节。当前报告保留通知来源、控制通道、AI completion 通知扩展、P0 归档数据条件和工程里程碑五类更贴近落地的缺口；未重复提出已经在 v23 中修复的运维 API、退款闭环、病案归档来源策略、核心查询 API、AI 流式恢复等历史问题。 |
