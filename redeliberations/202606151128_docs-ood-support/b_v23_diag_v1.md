# OOD 设计质量审查报告（v23）

## 问题 1：事件覆盖矩阵仍把部分事件标为“通知投递=是”，但关键事件表和通知触发矩阵并未定义对应通知生产路径

- 所在位置：`a_v23_copy_from_v22.md` 的“事件目录覆盖矩阵”中 `RegistrationCreatedEvent`、`ChargeBillCancelledEvent`、`RefundAppliedEvent`、`RefundRejectedEvent`、`RefundManuallyClosedEvent`、`TreatmentExecutionRecordCorrectedEvent`、`TreatmentManualReviewResolvedEvent`、`PrescriptionWithdrawnEvent`、`PrescriptionRefundCompletedEvent`、`DispenseCancelledEvent`、`PharmacyReturnRequestedEvent`、`PharmacyReturnCompletedEvent`、`ScheduleSuggestionAppliedEvent`、`SettlementGeneratedEvent`、`SettlementLockedEvent`、`SettlementAdjustmentConfirmedEvent`、`SettlementExportedEvent` 等条目；“关键事件表”；“通知触发矩阵”。
- 严重程度：严重
- 问题描述：文档在事件覆盖矩阵中承诺上述事件需要通知投递，但关键事件表并不总是给出 `notification-service` consumer，通知触发矩阵也只覆盖其中一部分通知类型。例如 Prompt/RAG 事件已显式选择“不生成普通通知”，权限事件也已收敛为“不生成普通通知”，但其他若干标记“通知投递=是”的事件没有完整说明由 `notification-service` 直接消费还是由业务服务发布 `NotificationRequestedEvent`。由于文档又规定“同一业务事件只能有一条通知生成路径”，实现者无法判断这些事件是否必须落 `NotificationRecord`、是否进入未读数、目标用户如何计算、幂等键如何生成。
- 改进建议：以“通知触发矩阵”为唯一通知生成清单，逐项核对事件覆盖矩阵中的“通知投递”列。凡标记为“是”的事件，必须在通知触发矩阵中补齐通知类型、生成路径、目标用户/角色、幂等键、落表和 REST 补拉字段；凡不需要普通通知的事件，将覆盖矩阵改为“否”或“仅业务读模型/控制消息”，并同步关键事件表 consumers。

## 问题 2：`NotificationRequestedEvent` 的必填来源字段口径不一致，非事件触发通知可能被关键事件表拒绝

- 所在位置：`a_v23_copy_from_v22.md` 的 `NotificationRequestedPayload` 定义；“关键事件表”中 `NotificationRequestedEvent`；“WebSocket 通知设计”的病案可归档提醒；P0 通知断言说明。
- 严重程度：严重
- 问题描述：文档一方面要求非事件触发的业务动作不得伪造事件来源，只需要提供 `sourceActionId` 或 `sourceCommandId`；另一方面关键事件表中 `NotificationRequestedEvent` 的 payload 最小字段把 `sourceEventId`、`sourceEventType`、`sourceService` 和 `sourceActionId/sourceCommandId` 混在同一最小字段列表中，只有后者标注“可选”。这会让实现者把 `sourceEventId/sourceEventType` 当成所有通知请求必填字段，从而与病案可归档提醒这类非事件触发通知冲突。P0 脚本允许选择 `CASE_ARCHIVE_READY` 非事件路径，如果服务端按关键事件表严格校验，P0 会被错误拒绝。
- 改进建议：将 `NotificationRequestedEvent` payload 拆成两套互斥来源约束：事件来源要求 `sourceEventId/sourceEventType/sourceService`；动作来源要求 `sourceActionId` 或 `sourceCommandId` 加 `sourceService`。在关键事件表、DTO、校验规则和契约测试中明确 XOR 关系，并为 `AI_HIGH_RISK`、`CASE_ARCHIVE_READY`、`AI_SCHEDULE_DRAFT_COMPLETED` 分别给出示例 payload。

## 问题 3：新增 `/ws/session-control` 控制通道未纳入网关、前端代理和前端状态模型，权限变更即时刷新无法直接实现

- 所在位置：`a_v23_copy_from_v22.md` 的“WebSocket 通知设计”中 `/ws/session-control` 与 `AUTH_PERMISSION_REFRESH`；“网关 routes 与 Feign 配置”；“Knife4j 与前端代理”；“前端结构设计”。
- 严重程度：一般
- 问题描述：v23 将权限变化从普通通知体系中移除，并新增独立 `/ws/session-control` 控制通道，但部署和前端设计仍主要只描述 `/ws/notifications` 与 `notificationStore`。网关路由只明确 `/ws/notifications` 到 `notification-service`，没有说明 `/ws/session-control` 由网关自身承载、路由到哪个服务、如何鉴权、如何与普通通知连接并存、断线后是否需要补偿查询。前端结构也没有说明 `authStore/permissionStore` 如何建立和维护该控制通道、是否复用 `notificationStore` 心跳、断线期间如何发现权限版本变化。
- 改进建议：补齐 `/ws/session-control` 的工程契约：网关 route/处理归属、握手认证、消息 schema、心跳、重连、断线兜底、与 `/ws/notifications` 的连接关系，以及前端由哪个 store 建连和消费。若该通道由 `api-gateway` 自身承载，应在网关职责、部署、代理和验收脚本中明确；若由 `notification-service` 承载，则需解释为什么它不算普通通知体系并如何避免落表。

## 问题 4：完整交付能力清单要求“运维死信必须覆盖查询、重放或跳过审计”，但运维 API 契约缺少最小接口表

- 所在位置：`a_v23_copy_from_v22.md` 的“微服务划分”中 `ops-service`；“病案归档资料来源策略”中的 Outbox/Inbox；“Outbox 默认实现”；“完整交付必过能力清单”；“最小可编码 API 契约”。
- 严重程度：一般
- 问题描述：文档多处要求 `ops-service` 聚合 Outbox/Inbox、支持死信查询、重放和跳过，并把影响当前 visit 的 dead-letter 作为病案归档 blocking 条件。但“最小可编码 API 契约”没有为 `/api/ops/**` 给出可编码接口表，也没有定义查询参数、响应 DTO、重放/跳过请求体、权限 scope、部分失败响应和审计字段。下游实现者无法直接编码运维工作台、病案归档死信跳转，也无法编写 P1/P2 中“死信重放或跳过审计”的验收脚本。
- 改进建议：新增 `ops-service` API 契约表，至少覆盖死信列表、事件详情、按 `visitCaseId` 查询影响资料、重放整个事件、重放指定 handler、标记跳过、审计记录查询。每个接口应包含调用角色、服务间 scope、筛选字段、响应结构、脱敏 payload、幂等键、部分失败语义和对病案归档 blocking 解除的影响。

## 问题 5：P0 仍把所有核心服务独立部署作为通过条件，和教学项目落地成本之间缺少可执行拆解

- 所在位置：`a_v23_copy_from_v22.md` 的“微服务最小独立部署清单”“最小验收脚本”“设计决策”。
- 严重程度：一般
- 问题描述：需求确实要求整体采用微服务架构，文档也已避免模块化单体作为交付形态。但 P0 同时要求十余个业务服务、网关、前端、独立 schema、独立 Outbox/Inbox、独立 service token audience 全部独立运行，并要求最短脚本跨医技、处置、处方、发药、AI 病历、通知、权限等链路。作为 OOD 设计，这体现了完整边界，但缺少面向学生团队编码实施的阶段化工程拆解，例如哪些服务先提供最小实体和哪些接口先 mock、哪些 Outbox handler 可先 HTTP poller、哪些页面先读 DTO 占位。若直接按 P0 实施，项目很容易卡在基础设施和服务骨架，反而无法按需求完成主流程演示。
- 改进建议：在不削弱“微服务必须实际独立部署”的前提下，补充工程实施分期：先搭建 gateway/auth/catalog/patient/registration/billing/outpatient/ai/notification 的最小骨架和公共契约，再接入 medical-tech/treatment/prescription/pharmacy/medical-record/ops；每期列出必须可运行的 API、事件、schema 和前端页面。明确 P0 验收前的开发里程碑，而不是把最终独立部署形态直接作为唯一实施起点。
