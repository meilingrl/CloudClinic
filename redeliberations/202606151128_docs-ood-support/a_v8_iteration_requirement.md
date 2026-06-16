根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. **问题描述**：候诊队列写接口位于 outpatient API 下，但事实源明确属于 registration-service，容易导致实现者无法判断 outpatient-service 是 BFF 编排入口还是实际写入 `QueueTicket` 的服务。
   - 所在位置：`a_v7_design_v1.md` 的“微服务划分”中 `registration-service` 职责；“核心抽象”中 `QueueTicket`；“挂号、门诊、医嘱与处置 API”中的 `/api/outpatient/doctor/queue/call`、`/api/outpatient/consultations/start`；“核心状态机”中 `QueueTicket`；“网关 routes 与 Feign 配置”。
   - 严重程度：严重
   - 改进建议：明确队列状态写入的唯一事实源接口。建议将叫号、过号、重叫、接诊、结束等队列动作放到 `registration-service` 的 `/api/registrations/queue/...` 或 `/internal/registration/queue/...`；若仍保留 outpatient 前端入口，则标注其仅为 BFF，必须通过 service token 调用 `registration-service`，由 `registration-service` 写 `QueueTicket` 并发布 `QueueChangedEvent`。同时补充 BFF 调用失败时的返回码、重试策略、幂等键传递和 `visitCaseId` 未就绪时的处理顺序。

2. **问题描述**：状态机声明的若干动作缺少对应最小 API，异常分支仍不能直接编码。
   - 所在位置：`a_v7_design_v1.md` 的“核心状态机”中 `Registration`、`QueueTicket`、`MedicalTechTask`、`TreatmentExecutionTask`、`Prescription`、`DispenseRecord`；“挂号、门诊、医嘱与处置 API”“医技、影像分析与结果 API”“处方、收费、药房、病历 API”。
   - 严重程度：严重
   - 改进建议：按状态机补齐最小动作 API 或明确哪些动作只由事件消费触发。建议优先补充：`QueueTicket` 的过号、重叫、结束；`Registration` 的退号/取消申请与状态查询；`MedicalTechTask` 的开始执行、取消；`TreatmentExecutionTask` 的开始执行、退款取消、转人工处理确认；`Prescription` 的撤回、已支付未发药退款申请；`DispenseRecord` 的配药/备药状态推进和未发药取消。每个接口至少给出调用角色、请求字段、响应 DTO、前置状态、幂等键、事件副作用和关键错误码。

3. **问题描述**：退款从申请到成功或驳回的处理闭环不足，`RefundSucceededEvent` 的触发操作不够可编码。
   - 所在位置：`a_v7_design_v1.md` 的“核心抽象”中 `RefundRecord`；“Saga 与补偿”；“处方、收费、药房、病历 API”中的退款申请接口；“核心状态机”中 `RefundRecord`；“事件契约”中的 `RefundAppliedEvent` 和 `RefundSucceededEvent`；“billing-service 收费员工作台查询 API”。
   - 严重程度：严重
   - 改进建议：补充退款处理 API 和默认处理策略。至少定义退款详情、确认、模拟处理成功、驳回、失败重试等接口，例如 `GET /api/billing/refunds/{id}`、`POST /api/billing/refunds/{id}/confirm`、`POST /api/billing/refunds/{id}/process-success`、`POST /api/billing/refunds/{id}/reject`、`POST /api/billing/refunds/{id}/retry`。同时明确 demo 环境是否自动从 `CONFIRMED` 推进到 `SUCCEEDED`、人工审核的角色、`RefundSucceededEvent` 的唯一发布点、失败状态是否阻塞病案归档，以及各 `businessType` 的退款可退条件。

4. **问题描述**：处方支付事件存在主路径和裁剪路径并存表述，可能影响最小验收的一致性。
   - 所在位置：`a_v7_design_v1.md` 的“服务间依赖方向”；“处方 Saga”；“处方、模板、AI 审核、收费与药房”；“事件契约”中 `PaymentSucceededEvent` 与 `PrescriptionPaidEvent`；“设计决策”中支付和退款事实源说明。
   - 严重程度：一般
   - 改进建议：将主设计固定为一种可验收路径，并把裁剪方案移到附录或教学降级说明。建议主流程统一采用 `billing-service -> PaymentSucceededEvent(PRESCRIPTION) -> prescription-service -> PrescriptionPaidEvent -> pharmacy-service`，最小验收脚本、药房消费者、幂等键和事件测试均按此路径编写；如保留省略派生事件方案，应明确它不是本轮完整交付的默认实现。

5. **问题描述**：病案归档资料清单缺少关键边界状态到 blocking、warning、pass 的统一映射。
   - 所在位置：`a_v7_design_v1.md` 的“病案归档 Saga”；“病历病案”；“病案归档资料清单”；“错误处理策略”；“核心状态机”中 `TreatmentExecutionTask`、`RefundRecord`、`DispenseRecord`、`CaseArchive`。
   - 严重程度：一般
   - 改进建议：新增“归档边界状态映射表”，按资料项和当前状态列出 `currentStatus -> blocking/warning/pass`、`actionHint`、`jumpRef` 和归档后补充规则。至少覆盖退款申请中/失败/成功/驳回、处置执行中/转人工/已执行后退款、退药申请中/退款失败/退药完成、医技取消/结果更正、Outbox/Inbox 死信、AI 降级、通知失败等状态，避免各实现者自行推断。

6. **问题描述**：处置“人工处理闭合”缺少领域结果和操作契约。
   - 所在位置：`a_v7_design_v1.md` 的“检查、检验、处置与影像分析”；“核心状态机”中 `TreatmentOrder` 与 `TreatmentExecutionTask`；“病案归档资料清单”；“事件契约”中 `TreatmentCancelledEvent`、`TreatmentCompletedEvent`。
   - 严重程度：一般
   - 改进建议：定义处置人工处理聚合或值对象，例如 `TreatmentManualReviewRecord`，并补充 `POST /api/treatment/tasks/{taskId}/manual-review/resolve` 一类接口。接口应包含处理结论、财务调整引用、是否允许归档、操作者、原因和版本；明确是否发布 `TreatmentManualReviewResolvedEvent` 或复用现有事件，以及 `outpatient-service` 和 `medical-record-service` 如何更新读模型。

7. **问题描述**：医技任务“结果草稿/开始执行/结果完成”的状态与 API 前置条件不完全一致。
   - 所在位置：`a_v7_design_v1.md` 的“医技、影像分析与结果 API”；“核心状态机”中 `MedicalTechTask`；“检查、检验、处置与影像分析”。
   - 严重程度：一般
   - 改进建议：明确医技任务最小状态流。若教学实现允许接收后直接提交结果，应简化状态机或注明跳转规则；若保留 `IN_PROGRESS` 和 `RESULT_DRAFT`，应补充开始执行、保存草稿、提交完成接口及各自的前置状态、版本控制和事件副作用。

组件B质询报告结论为 LOCATED，上一轮诊断报告中的问题可作为本轮可信修订依据。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 替代旧 HTTP Client、AI 流式基础设计、WebSocket 通知基础能力、AI 排班、影像 AI、Prompt/RAG 工程化、微服务实际落地、管理端基础资料、费用/发票/日结、处置链路、患者预问诊、事件目录一致性、部署联调、服务间鉴权等大面缺口已在当前诊断中不再作为主要问题出现。第 7 轮诊断也确认微服务实际落地、Spring AI 统一封装、RAG、流式响应、WebSocket、影像 AI、AI 排班、Prompt 模板工程、费用/发票/日结、处置管理、处方模板、病案归档、服务间鉴权、事件、Outbox/Inbox、部署联调等重点变化已经基本覆盖。
- 持续存在的问题：API 契约与状态机动作不一致、跨服务事件/事实源边界需要更精确、退款与退药/处置/归档的异常闭环需要可编码化、病案归档规则需要更细粒度映射，是多轮反复出现的问题。本轮应重点避免只补概念说明，必须把动作入口、状态前置条件、DTO、幂等、事件副作用、错误码和读模型更新落到可实现表格。
- 新发现的问题：候诊队列接口前缀与 registration-service 事实源之间的 BFF/写入边界歧义；处方支付主路径与教学裁剪路径并存导致最小验收不收敛；处置人工处理闭合缺少独立领域结果和操作契约；医技任务 `IN_PROGRESS`、`RESULT_DRAFT` 与结果提交 API 前置条件不一致。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v7_design_v1.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md

## 本轮额外硬约束

用户新增硬约束仍然有效：整个项目必须使用微服务，而不是模块化单体。新版 OOD 必须以微服务作为实际落地架构，保持每个服务独立部署、独立数据归属、网关统一入口、服务间鉴权、同步 REST/OpenFeign 与异步事件协作、Outbox/Inbox、跨服务幂等与补偿等设计，不得把微服务仅作为未来拆分说明。
