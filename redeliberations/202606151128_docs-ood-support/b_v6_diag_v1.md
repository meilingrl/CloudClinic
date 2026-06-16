# OOD 设计质量审查报告（第 6 轮）

## 问题 1：异步事件目录仍包含未落地事件，且与关键事件表/状态机不一致

- 问题描述：设计在“异步事件边界”中列出 `VisitCaseCreatedEvent`、`TreatmentOrderConfirmedEvent`，但后续“关键事件表”没有定义这两个事件的 producer、topic、consumer、payload、幂等键和乱序处理；“状态机中列为发布事件的名称必须出现在关键事件表”的约束也未覆盖它们。同时，预问诊绑定 visit 的 API 说明写到可由 `VisitCaseCreatedEvent` 触发，但该事件没有可编码契约。`PermissionChangedEvent` 在账号权限 API 和员工停用说明中被发布，但也未进入关键事件表。该问题会导致服务间联调时对就诊主索引创建、预问诊授权绑定、权限缓存失效等关键协作缺少统一事件依据。
- 所在位置：`a_v6_design_v1.md` 的“异步事件边界”；“患者资料与预问诊 API”中 `bind-visit`；“基础资料、账号与权限 API”；“事件契约/关键事件表”。
- 严重程度：严重
- 改进建议：清理事件目录并保持三处一致：事件边界清单、状态机发布事件、关键事件表。若 `VisitCaseCreatedEvent` 和 `PermissionChangedEvent` 是跨服务事件，应补齐关键事件表；若只是同步编排或本地事件，应改名为 `Local...Event` 或从跨服务清单/API 触发说明中删除。`TreatmentOrderConfirmedEvent` 若已被统一 `MedicalOrderConfirmedEvent(orderType=TREATMENT)` 替代，应从事件目录移除，避免下游误实现双事件。

## 问题 2：挂号支付后的就诊主索引创建路径不够闭合

- 问题描述：设计说明挂号支付后 `outpatient-service` 创建 `VisitCase`，但关键事件表没有提供 `VisitCaseCreatedEvent`，`RegistrationPaidEvent` 的 producer 是 `registration-service`，而其生成又依赖 `PaymentSucceededEvent(REGISTRATION)` 的消费结果。当前 API 契约只定义了创建挂号、叫号、接诊、初诊等接口，没有定义 `VisitCase` 创建后的查询/回写契约，也没有明确 `registration-service` 在支付成功后创建候诊票失败、`outpatient-service` 创建 `VisitCase` 失败、预问诊绑定 visit 失败时前端和服务端应如何恢复。这样会影响主流程入口到医生接诊的可编码闭环，尤其是医生端需要 `visitCaseId` 才能读取预问诊摘要、保存初诊和后续医嘱。
- 所在位置：`a_v6_design_v1.md` 的“挂号 Saga”；“挂号、收费与候诊”；“患者资料与预问诊 API”中 `bind-visit`；“挂号、门诊、医嘱与处置 API”；“事件契约/关键事件表”。
- 严重程度：严重
- 改进建议：明确支付成功到 `VisitCase` 创建的唯一推荐路径。建议补齐 `VisitCaseCreatedEvent` 契约，或明确 `outpatient-service` 消费 `RegistrationPaidEvent` 后本地创建 `VisitCase` 并提供 `GET /api/outpatient/visits/by-registration/{registrationId}`、重试/补偿接口和绑定预问诊的失败恢复规则。医生叫号和接诊接口应明确在 `visitCaseId` 缺失时返回 `EVENT_PENDING` 还是触发补偿创建。

## 问题 3：AI 流式会话创建返回的 SSE 路径与网关/代理配置不匹配

- 问题描述：AI 流式 API 定义的订阅接口是 `GET /api/ai/stream-sessions/{id}/events`，返回字段为 `sseUrl`；网关 routes 只明确 `/api/ai/**` 到 `ai-service`。但前端部署说明又要求 Vite 代理 `/sse`，Nginx 反向代理只写了 `/api`、`/ws` 到网关，未代理 `/sse`。如果实现者按 `sseUrl` 返回 `/sse/...`，生产/演示环境会缺少 Nginx 代理；如果按 API 表返回 `/api/ai/.../events`，则 `/sse` 代理配置是多余且误导的。该不一致会直接影响 AI 流式响应联调。
- 所在位置：`a_v6_design_v1.md` 的“AI 流式响应”；“AI 流式、Prompt 与 RAG API”；“前端结构设计”；“Knife4j 与前端代理”；“网关 routes 与 Feign 配置”。
- 严重程度：一般
- 改进建议：固定 SSE URL 形态。建议统一为网关路径 `/api/ai/stream-sessions/{id}/events`，并删除 `/sse` 代理要求；或显式新增网关 route `/sse/**` 到 `ai-service`，并在 Nginx 演示部署中同时代理 `/sse`。同时说明 `sseUrl` 返回绝对路径还是相对路径，以及是否需要携带 JWT header 或 query token。

## 问题 4：退药/药房退款流程仍缺少可编码接口与事件契约

- 问题描述：设计定义了 `PharmacyReturnRecord`，并在处方 Saga、药房职责和病案归档中提到退药、退药退款、退药后补充资料，但 API 契约只给出了发药确认接口和通用退款申请接口，没有药房发起退药、确认退药、退药项目明细、退药后库存/发药状态更新的接口；事件表也只有 `DispenseCompletedEvent`，没有退药事件或 `PharmacyReturn...Event`。这会导致“药房人员需要处理退药”和“退药后病案/处方/收费读模型更新”的必做能力没有落地路径。
- 所在位置：`a_v6_design_v1.md` 的“pharmacy-service”职责；“处方 Saga”；“处方、模板、AI 审核、收费与药房”；“处方、收费、药房、病历 API”；“核心状态机”中的 `DispenseRecord`；“事件契约/关键事件表”；“病案归档资料清单”。
- 严重程度：一般
- 改进建议：补充药房退药 API 和事件。至少定义 `POST /api/pharmacy/dispenses/{id}/return-requests`、退药确认/取消接口、退药明细 DTO、可退条件、幂等键、与 `billing-service` 退款申请的协作方式，以及 `PharmacyReturnRequestedEvent`/`PharmacyReturnCompletedEvent` 或明确复用 `RefundAppliedEvent`、`RefundSucceededEvent` 的处理规则。状态机需说明 `DispenseRecord` 从 `DISPENSED` 到 `RETURN_REQUESTED`、`RETURNED` 的写入服务和事件副作用。

## 问题 5：收费差异调整和日结导出实体被流程引用但缺少领域/API 定义

- 问题描述：日结锁定规则要求差异调整形成 `SettlementAdjustment`，收费员查询接口返回 `adjustments` 和 `exportRecords`，日结状态机包含 `EXPORTED`，但核心抽象没有定义 `SettlementAdjustment`、`SettlementExportRecord`，API 也没有差异调整创建/确认或导出生成接口，只提供了导出记录查询。实现者无法据此完成“费用/发票/日结”中差异调整、导出、锁定后作废限制的完整收费员工作台。
- 所在位置：`a_v6_design_v1.md` 的“收费、发票和日结闭环”；“发票与日结 API”；“billing-service 收费员工作台查询 API”；“核心状态机”中的 `SettlementRecord`。
- 严重程度：一般
- 改进建议：补充 `SettlementAdjustment` 和 `SettlementExportRecord` 的职责、字段、状态及归属；新增差异调整确认、导出生成/下载或导出记录创建接口，明确锁定前后哪些动作可执行、谁可操作、是否发布事件、导出后日结作废限制如何判断。

## 问题 6：部分 AI 场景入口矩阵引用的业务接口未在最小 API 契约中定义

- 问题描述：AI 场景入口矩阵列出 `POST /api/outpatient/visits/{visitCaseId}/ai-diagnosis` 和 `POST /api/outpatient/visits/{visitCaseId}/ai-order-suggestions` 作为前端优先入口，但“挂号、门诊、医嘱与处置 API”没有定义这两个接口的请求字段、响应 DTO、幂等、权限、错误码和 AI 记录绑定方式。虽然通用 `POST /api/ai/stream-sessions` 存在，但文档又要求前端优先调用业务 BFF，不能绕过业务服务直接推进业务状态；因此这两个医生端关键 AI 入口仍不可直接编码。
- 所在位置：`a_v6_design_v1.md` 的“AI 场景入口矩阵”；“挂号、门诊、医嘱与处置 API”；“Spring AI 集成设计”。
- 严重程度：一般
- 改进建议：在门诊 API 表中补充辅助诊断和医嘱建议两个 BFF 接口，明确非流式/流式调用形态、`visitCaseId`、初诊记录引用、目录上下文、RAG 开关、返回的建议草稿结构、`aiRecordId`、高风险通知、降级返回和医生确认接口如何引用 AI 结果。

## 问题 7：服务间鉴权策略给出多个备选但缺少默认实现选择

- 问题描述：设计写到服务间调用可使用内部 JWT、mTLS 或网关签发的 service token，但后续配置和联调约定主要使用 `SERVICE_TOKEN_SECRET` 与 service token scope。对于教学项目的微服务落地，多个并列备选会让各服务在 Feign 拦截器、验签、公钥配置、token 签发方、过期刷新和本地联调上实现不一致，影响跨服务 API 联调。
- 所在位置：`a_v6_design_v1.md` 的“认证授权与文档”；“profile 与环境变量”；“网关 routes 与 Feign 配置”；“最小验收脚本”。
- 严重程度：一般
- 改进建议：明确默认服务间鉴权方案。例如默认由 `auth-service` 签发内部 JWT 或各服务基于共享 `SERVICE_TOKEN_SECRET` 签发短期 service token，mTLS 仅作为可选扩展。补齐 Feign 拦截器携带字段、验签方式、scope 命名、过期时间、traceId 传播、开发环境密钥配置和失败错误码。
