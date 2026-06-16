# OOD 设计质量审查报告（第 7 轮）

## 结论

第 7 版已经将主架构明确调整为实际微服务形态，并对 Spring AI、RAG、流式响应、WebSocket、影像 AI、AI 排班、费用/发票/日结、处置、处方模板、病案归档等必做能力给出了较完整的服务边界、领域对象、事件和部署设计。与前序迭代相比，主要需求变化已经被响应。

但从直接指导编码落地的角度看，文档仍存在若干会导致下游实现歧义或跨服务协作断裂的问题，主要集中在服务归属与 API 路由不一致、状态机动作缺少可调用接口、退款成功事件缺少产生路径、以及部分补偿/人工处理分支没有闭合。

## 发现的问题

### 1. 门诊医生队列接口归属与 `registration-service` 数据所有权冲突

- **问题描述**：设计中明确 `registration-service` 拥有 `Registration` 和 `QueueTicket`，负责候诊、叫号、过号、重叫等状态；但最小 API 契约把叫号和接诊入口放在 `/api/outpatient/doctor/queue/call`、`/api/outpatient/consultations/start`。这会让下游实现难以判断 `QueueTicket` 的写事务应落在 `registration-service` 还是 `outpatient-service`。如果由 `outpatient-service` 直接更新候诊票，会违反数据所有权；如果只是 BFF 编排，则缺少其调用 `registration-service` 的内部接口、幂等键和失败补偿说明。
- **所在位置**：`a_v7_design_v1.md` 的“微服务划分”中 `registration-service` 职责；“核心抽象”中 `QueueTicket`；“挂号、门诊、医嘱与处置 API”中的叫号和接诊接口；“核心状态机”中 `QueueTicket` 写入服务。
- **严重程度**：严重
- **改进建议**：明确队列写接口的事实归属。建议将叫号、过号、重叫、接诊队列状态推进接口归入 `registration-service`，例如 `/api/registrations/queue/{ticketId}/call|pass|recall|start-visit|finish`；若保留 outpatient BFF，则必须补充 `outpatient-service` 只编排、不写队列表的说明，并定义其调用 `registration-service` 的内部接口、失败回滚/重试、`QueueChangedEvent` 发布方、`visitCaseId` pending 时的处理顺序。

### 2. 多个状态机声明了关键动作，但最小 API 契约缺少对应可编码接口

- **问题描述**：文档的状态机覆盖了退号、过号/重叫/结束、医技开始执行、处置开始执行、处方撤回、未发药取消、退款确认/处理/驳回/失败重试等动作，但最小 API 契约只列出了部分创建、确认、支付、完成接口。下游编码时无法根据文档实现完整状态流转，也难以完成异常场景和边界条件测试。
- **所在位置**：`a_v7_design_v1.md` 的“核心状态机”中 `Registration`、`QueueTicket`、`MedicalTechTask`、`TreatmentExecutionTask`、`Prescription`、`RefundRecord`、`DispenseRecord`；“挂号、门诊、医嘱与处置 API”“医技、影像分析与结果 API”“处方、收费、药房、病历 API”“发票与日结 API”。
- **严重程度**：严重
- **改进建议**：按状态机补齐最小动作 API，至少包括：挂号取消/退号申请和结果查询；队列过号、重叫、接诊完成；医技任务开始执行、取消或退款取消；处置任务开始执行、退款取消/人工处理；处方撤回；待发药取消；退款确认、处理成功、处理失败重试、驳回接口。每个接口应给出调用角色、请求字段、响应 DTO、状态前置条件、幂等要求、事件副作用和关键错误码。

### 3. `RefundSucceededEvent` 被下游流程依赖，但退款处理成功的产生路径不完整

- **问题描述**：处置退款取消、药房退药完成、挂号退号、处方退款、病案归档资料更新等流程都依赖 `RefundSucceededEvent`。当前 API 只定义了 `POST /api/billing/refunds/apply`，状态机也声明 `RefundRecord` 有确认、处理、失败重试、驳回等动作，但没有对应 API 或后台处理契约说明。因此下游服务无法知道退款何时从申请变为成功、由谁触发、人工审核如何完成、失败如何重试，跨服务一致性链路不闭合。
- **所在位置**：`a_v7_design_v1.md` 的“Saga 与补偿”“处方、模板、AI 审核、收费与药房”“核心状态机”中 `RefundRecord`；“处方、收费、药房、病历 API”中的退款申请接口；“事件契约”中的 `RefundAppliedEvent` 和 `RefundSucceededEvent`。
- **严重程度**：严重
- **改进建议**：补充退款处理闭环。至少定义 `POST /api/billing/refunds/{id}/confirm`、`/process-success` 或模拟退款完成、`/reject`、`/retry`、`GET /api/billing/refunds/{id}` 等接口；明确自动模拟退款与人工审核退款的默认策略、退款成功事件的唯一发布点、失败状态是否阻塞业务归档、退药退款与普通业务退款的 `businessType` 枚举和幂等键。

### 4. 处方支付事件模式仍保留二选一实现，削弱了微服务联调确定性

- **问题描述**：文档一处规定 `pharmacy-service` 推荐只消费 `PrescriptionPaidEvent`，另一处又允许教学实现省略派生事件并让药房直接消费 `PaymentSucceededEvent(businessType=PRESCRIPTION)`。虽然强调二选一，但 OOD 作为后续编码依据，应给出默认可验收路径，否则药房待发药创建、事件订阅、测试脚本和幂等去重会出现两套实现分支。
- **所在位置**：`a_v7_design_v1.md` 的“服务间依赖方向”“处方 Saga”“处方、模板、AI 审核、收费与药房”“事件契约”中 `PaymentSucceededEvent` 与 `PrescriptionPaidEvent`；“设计决策”中关于支付事实与派生事件的说明。
- **严重程度**：一般
- **改进建议**：将默认实现固定为一种路径。建议默认采用 `billing-service -> PaymentSucceededEvent(PRESCRIPTION) -> prescription-service -> PrescriptionPaidEvent -> pharmacy-service`，把药房直接消费支付事实降级为明确的裁剪方案，并移出主设计或放到附录。主流程 API、事件订阅、最小验收脚本和幂等键均应按默认路径编写。

### 5. 微服务本地联调蓝图缺少前端与网关可执行配置样例

- **问题描述**：文档说明了 Docker Compose 服务清单、端口、静态 routes 和 Feign/base-url 策略，但没有给出网关 routes、Vite proxy、Nginx 反向代理、SSE 关闭缓冲、WebSocket upgrade、Knife4j 聚合的最小配置样例。由于本需求要求微服务实际落地而非概念说明，缺少这些样例会增加前后端和多服务联调失败风险，尤其是 SSE 与 WebSocket 这类代理行为敏感的能力。
- **所在位置**：`a_v7_design_v1.md` 的“微服务工程蓝图与部署设计”“网关 routes 与 Feign 配置”“Knife4j 与前端代理”“前端结构设计”。
- **严重程度**：一般
- **改进建议**：补充可复制的最小配置片段或配置表，包括 Spring Cloud Gateway route id/path/uri 示例，Vite `/api` 和 `/ws` proxy 示例，Nginx 对 `/api/ai/stream-sessions/*/events` 的 `proxy_buffering off`、超时设置，`/ws/notifications` 的 upgrade header，以及 Knife4j 聚合分组路径。配置无需覆盖所有服务细节，但要足以支撑本地联调验收。

### 6. 病案归档对“人工处理”和“退款失败”等边界状态的 blocking/warning 规则仍不够明确

- **问题描述**：病案归档资料清单已经列出资料项、来源和完成判定，但对于 `MANUAL_REVIEW_REQUIRED`、退款失败、退药申请中、处置已执行后财务调整、医技/处置取消等边界状态，只在流程描述中零散出现，没有统一映射到归档检查的 blocking/warning 规则。实现者难以判断哪些状态阻止归档、哪些允许带 warning 归档、哪些需要归档后补充。
- **所在位置**：`a_v7_design_v1.md` 的“病案归档 Saga”“病历病案”“病案归档资料清单”“错误处理策略”。
- **严重程度**：一般
- **改进建议**：扩展病案归档资料清单或新增状态映射表，逐项列出 `currentStatus -> blocking/warning/pass`。至少覆盖退款申请中、退款失败、退款成功、处置执行中、处置人工处理、已执行后退款、退药申请中、退药完成、医技任务取消、结果更正、AI 降级、通知失败等状态，并给出 `actionHint` 和跳转目标。
