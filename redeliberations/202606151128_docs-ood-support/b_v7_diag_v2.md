# OOD 设计质量审查报告（第 7 轮，v2）

## 结论

经复核，`a_v7_design_v1.md` 已经把主架构明确调整为实际微服务形态，并对 Spring AI 统一封装、RAG、流式响应、WebSocket、影像 AI、AI 排班、Prompt 模板工程、费用/发票/日结、处置管理、处方模板、病案归档、服务间鉴权、事件、Outbox/Inbox、部署联调等重点变化给出了较完整设计。文档不再以模块化单体作为主架构，也没有把微服务仅作为未来拆分方向。

但从直接指导编码实现和跨服务联调的角度看，仍存在若干需要修订的问题。主要缺口集中在：部分前端 API 与事实源服务边界不够一致；状态机中存在未暴露或未明确的可调用动作；退款处理从申请到成功/驳回的操作闭环不足；病案归档对人工处理、退款失败、事件失败等边界状态的判定仍偏粗；以及少数业务状态命名和事件命名仍会给下游实现带来歧义。

## 硬约束响应核验

| 核验项 | 结论 |
|---|---|
| 微服务实际落地，而非模块化单体 | 基本满足。文档明确每个服务独立部署、独立数据、网关统一入口、同步 REST/OpenFeign 与异步事件协作。 |
| 服务边界与数据归属 | 基本满足，但候诊队列写入接口和 outpatient BFF 的关系仍需澄清。 |
| API 网关、认证授权、服务间鉴权 | 基本满足。已给出网关路由、JWT、service token claims、Feign 拦截器字段和 scope 命名。 |
| 跨服务一致性、幂等、补偿 | 基本满足。已覆盖 Saga、Outbox/Inbox、幂等键和事件可靠性；剩余缺口在若干状态机动作的 API 暴露和退款处理闭环。 |
| Spring AI 统一封装 | 满足。AI 能力统一归属 `ai-service`，业务服务不直接裸 HTTP 调模型。 |
| RAG、流式响应、WebSocket、Prompt 模板工程 | 基本满足。已给出核心对象、接口、状态、前端 Store 和代理路径。 |
| 影像 AI、AI 排班、费用/发票/日结、处置、处方模板、病案归档 | 基本满足。均已进入服务边界、核心对象、API 或流程设计；病案归档边界状态仍需细化。 |
| 部署联调 | 基本满足。已覆盖 Docker Compose 服务清单、端口、profile、数据库 migration、消息命名、网关 routes、Vite/Nginx/SSE/WebSocket 代理要求和最小验收脚本。 |

## 发现的问题

### 1. 候诊队列写接口位于 outpatient API 下，但事实源明确属于 registration-service

- **问题描述**：文档明确 `registration-service` 拥有 `Registration`、`QueueTicket` 和挂号候诊状态，`QueueTicket` 状态机的写入服务也是 `registration-service`；但最小 API 契约把叫号和接诊入口定义为 `/api/outpatient/doctor/queue/call`、`/api/outpatient/consultations/start`，其中还写明会发布 `QueueChangedEvent`、更新候诊票为接诊中。网关路由又把 `/api/outpatient/**` 路由到 `outpatient-service`。这会让实现者难以判断：这些接口是 `outpatient-service` 的 BFF 编排入口，还是实际由 `outpatient-service` 写 `QueueTicket`。若是 BFF，文档缺少它调用 `registration-service` 内部队列写接口、失败重试、幂等转发和事件发布方的明示。
- **所在位置**：`a_v7_design_v1.md` 的“微服务划分”中 `registration-service` 职责；“核心抽象”中 `QueueTicket`；“挂号、门诊、医嘱与处置 API”中的 `/api/outpatient/doctor/queue/call`、`/api/outpatient/consultations/start`；“核心状态机”中 `QueueTicket`；“网关 routes 与 Feign 配置”。
- **严重程度**：严重
- **改进建议**：明确队列状态写入的唯一事实源接口。建议将叫号、过号、重叫、接诊、结束等队列动作放到 `registration-service` 的 `/api/registrations/queue/...` 或 `/internal/registration/queue/...`；若仍保留 outpatient 前端入口，则标注其仅为 BFF，必须通过 service token 调用 `registration-service`，由 `registration-service` 写 `QueueTicket` 并发布 `QueueChangedEvent`。同时补充 BFF 调用失败时的返回码、重试策略、幂等键传递和 `visitCaseId` 未就绪时的处理顺序。

### 2. 状态机声明的若干动作缺少对应最小 API，异常分支仍不能直接编码

- **问题描述**：文档的状态机比 API 契约更完整，包含过号、重叫、队列结束、挂号退号、医技任务开始执行、医技任务取消、处置任务开始执行、处置退款取消/转人工、处方撤回、已支付未发药取消或退款、发药前取消等动作；但最小 API 表只覆盖了部分主干动作。结果是下游可以看到合法状态和允许动作，却无法从 API 契约判断由哪个端点触发、调用角色是谁、请求字段和错误码是什么，以及触发哪些事件或读模型更新。
- **所在位置**：`a_v7_design_v1.md` 的“核心状态机”中 `Registration`、`QueueTicket`、`MedicalTechTask`、`TreatmentExecutionTask`、`Prescription`、`DispenseRecord`；“挂号、门诊、医嘱与处置 API”“医技、影像分析与结果 API”“处方、收费、药房、病历 API”。
- **严重程度**：严重
- **改进建议**：按状态机补齐最小动作 API 或明确哪些动作只由事件消费触发。建议优先补充：`QueueTicket` 的过号、重叫、结束；`Registration` 的退号/取消申请与状态查询；`MedicalTechTask` 的开始执行、取消；`TreatmentExecutionTask` 的开始执行、退款取消、转人工处理确认；`Prescription` 的撤回、已支付未发药退款申请；`DispenseRecord` 的配药/备药状态推进和未发药取消。每个接口至少给出调用角色、请求字段、响应 DTO、前置状态、幂等键、事件副作用和关键错误码。

### 3. 退款从申请到成功/驳回的处理闭环不足，`RefundSucceededEvent` 的触发操作不够可编码

- **问题描述**：文档已定义 `RefundRecord` 状态机、`RefundAppliedEvent`、`RefundSucceededEvent` 和退款查询列表，但前端/服务间 API 只明确了 `POST /api/billing/refunds/apply` 以及 `GET /api/billing/refunds` 查询。状态机中的确认、处理、失败重试、驳回动作没有对应操作入口或后台处理约定。由于挂号退号、医技/处置退款取消、处方退款、药房退药和病案归档都依赖退款最终状态，缺少这些操作会让 `RefundSucceededEvent` 何时产生、由人工还是模拟自动处理、失败后如何重试无法直接落地。
- **所在位置**：`a_v7_design_v1.md` 的“核心抽象”中 `RefundRecord`；“Saga 与补偿”；“处方、收费、药房、病历 API”中的退款申请接口；“核心状态机”中 `RefundRecord`；“事件契约”中的 `RefundAppliedEvent` 和 `RefundSucceededEvent`；“billing-service 收费员工作台查询 API”。
- **严重程度**：严重
- **改进建议**：补充退款处理 API 和默认处理策略。至少定义退款详情、确认、模拟处理成功、驳回、失败重试等接口，例如 `GET /api/billing/refunds/{id}`、`POST /api/billing/refunds/{id}/confirm`、`POST /api/billing/refunds/{id}/process-success`、`POST /api/billing/refunds/{id}/reject`、`POST /api/billing/refunds/{id}/retry`。同时明确 demo 环境是否自动从 `CONFIRMED` 推进到 `SUCCEEDED`、人工审核的角色、`RefundSucceededEvent` 的唯一发布点、失败状态是否阻塞病案归档，以及各 `businessType` 的退款可退条件。

### 4. 处方支付事件存在主路径和裁剪路径并存表述，可能影响最小验收的一致性

- **问题描述**：文档在处方 Saga 中已经给出唯一推荐路径：`billing-service` 发布 `PaymentSucceededEvent(PRESCRIPTION)`，`prescription-service` 派生 `PrescriptionPaidEvent`，`pharmacy-service` 消费该派生事件。但在处方流程说明中又保留“如果教学实现省略派生事件，则 pharmacy-service 只能消费 `PaymentSucceededEvent(PRESCRIPTION)`”的裁剪方案。虽然同时声明两种模式必须二选一、禁止双源触发，但本轮需求要求“整个项目使用微服务架构”和必做功能完整实现，OOD 主设计若同时保留裁剪路径，会影响事件订阅、验收脚本、测试数据和药房待发药创建逻辑的确定性。
- **所在位置**：`a_v7_design_v1.md` 的“服务间依赖方向”；“处方 Saga”；“处方、模板、AI 审核、收费与药房”；“事件契约”中 `PaymentSucceededEvent` 与 `PrescriptionPaidEvent`；“设计决策”中支付和退款事实源说明。
- **严重程度**：一般
- **改进建议**：将主设计固定为一种可验收路径，并把裁剪方案移到附录或教学降级说明。建议主流程统一采用 `billing-service -> PaymentSucceededEvent(PRESCRIPTION) -> prescription-service -> PrescriptionPaidEvent -> pharmacy-service`，最小验收脚本、药房消费者、幂等键和事件测试均按此路径编写；如保留省略派生事件方案，应明确它不是本轮完整交付的默认实现。

### 5. 病案归档资料清单缺少关键边界状态到 blocking/warning/pass 的统一映射

- **问题描述**：文档已经要求归档检查返回 `materials`、`blockingItems` 和 `warningItems`，并列出了资料项级别的完成判定。但对于具体边界状态仍较粗，例如 `MANUAL_REVIEW_REQUIRED`、退款失败、退款申请中、退药申请中、医技任务取消、处置已执行后退款、结果更正、未处理死信事件、AI 降级、通知失败等，只在流程或错误处理章节零散出现。实现者难以直接判断每个状态在病案归档检查中应阻止归档、允许带 warning 归档，还是允许归档后补充。
- **所在位置**：`a_v7_design_v1.md` 的“病案归档 Saga”；“病历病案”；“病案归档资料清单”；“错误处理策略”；“核心状态机”中 `TreatmentExecutionTask`、`RefundRecord`、`DispenseRecord`、`CaseArchive`。
- **严重程度**：一般
- **改进建议**：新增“归档边界状态映射表”，按资料项和当前状态列出 `currentStatus -> blocking/warning/pass`、`actionHint`、`jumpRef` 和归档后补充规则。至少覆盖退款申请中/失败/成功/驳回、处置执行中/转人工/已执行后退款、退药申请中/退款失败/退药完成、医技取消/结果更正、Outbox/Inbox 死信、AI 降级、通知失败等状态，避免各实现者自行推断。

### 6. 处置“人工处理闭合”缺少领域结果和操作契约

- **问题描述**：处置链路考虑了执行中退款转 `MANUAL_REVIEW_REQUIRED`，病案资料清单也允许“人工处理闭合”作为完成判定之一。但文档没有定义人工处理的结果类型、确认接口、操作者角色、是否产生财务调整、是否发布事件，以及如何回写 `TreatmentOrder`、`TreatmentExecutionTask` 和病案资料项。该缺口会影响处置退款异常场景、收费员/管理员工作台和病案归档的闭环。
- **所在位置**：`a_v7_design_v1.md` 的“检查、检验、处置与影像分析”；“核心状态机”中 `TreatmentOrder` 与 `TreatmentExecutionTask`；“病案归档资料清单”；“事件契约”中 `TreatmentCancelledEvent`、`TreatmentCompletedEvent`。
- **严重程度**：一般
- **改进建议**：定义处置人工处理聚合或值对象，例如 `TreatmentManualReviewRecord`，并补充 `POST /api/treatment/tasks/{taskId}/manual-review/resolve` 一类接口。接口应包含处理结论、财务调整引用、是否允许归档、操作者、原因和版本；明确是否发布 `TreatmentManualReviewResolvedEvent` 或复用现有事件，以及 `outpatient-service` 和 `medical-record-service` 如何更新读模型。

### 7. 医技任务“结果草稿/开始执行/结果完成”的状态与 API 前置条件不完全一致

- **问题描述**：`MedicalTechTask` 状态机包含 `ACCEPTED`、`IN_PROGRESS`、`RESULT_DRAFT`、`COMPLETED`，但 API 只有接收、AI 初步报告、影像分析、结果保存，没有开始执行和结果草稿保存接口。`POST /api/medical-tech/tasks/{taskId}/results` 的错误码为 `RESULT_ALREADY_COMPLETED`，没有说明从 `ACCEPTED` 是否可以直接完成，还是必须先进入 `IN_PROGRESS` 或 `RESULT_DRAFT`。这会导致医技端对“接收任务、开始执行、录入草稿、最终提交”的页面状态和后端状态机实现不一致。
- **所在位置**：`a_v7_design_v1.md` 的“医技、影像分析与结果 API”；“核心状态机”中 `MedicalTechTask`；“检查、检验、处置与影像分析”。
- **严重程度**：一般
- **改进建议**：明确医技任务最小状态流。若教学实现允许接收后直接提交结果，应简化状态机或注明跳转规则；若保留 `IN_PROGRESS` 和 `RESULT_DRAFT`，应补充开始执行、保存草稿、提交完成接口及各自的前置状态、版本控制和事件副作用。

## 修订说明（v2）

| 质询意见 | 回应 |
|---|---|
| 原报告称处方支付事件仍是二选一，但 OOD 已明确默认路径。 | 部分接受。已将该问题从“严重”降为“一般”，并改为指出主路径已明确但裁剪路径仍在主流程正文中并存，建议固定最小验收默认路径。 |
| 原报告称部署联调缺少网关/Vite/Nginx/SSE 配置，但 OOD 已覆盖这些配置。 | 接受。删除原“微服务本地联调蓝图缺少前端与网关可执行配置样例”问题，并在硬约束核验中确认部署联调基本满足。 |
| 原报告称退款成功产生路径不完整，但 OOD 已定义退款状态机、事件和查询入口。 | 部分接受。保留问题但收窄为“申请到成功/驳回的操作入口和后台处理约定不足”，不再笼统称完全缺失退款设计。 |
| 原报告把 `/api/outpatient/...` 队列接口直接断言为数据所有权冲突，证据不足。 | 接受并修订。现表述为事实源与网关路由/API 前缀存在实现歧义，需要明确 outpatient 是否仅为 BFF，以及 registration 内部写接口和事件发布方。 |
| 原报告状态机动作缺少 API 的范围混入已存在接口。 | 接受。已重新收敛为经复核仍缺少或不明确的动作，包括队列过号/重叫/结束、挂号退号、医技开始/取消、处置开始/转人工、处方撤回、发药前取消等。 |
| 原报告缺少对本轮硬约束的逐项验收结论。 | 接受。新增“硬约束响应核验”表，区分已基本满足项和仍需修订项。 |
| 需要区分缺少前端 API、服务间 API、事件契约、状态机动作和归档规则等不同层级。 | 接受。修订后的问题分别归类到队列事实源/BFF、状态机动作 API、退款处理闭环、事件默认路径、归档状态映射和处置人工处理契约。 |
