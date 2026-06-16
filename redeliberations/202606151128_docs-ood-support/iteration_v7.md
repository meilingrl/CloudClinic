# 再审议判定报告（v7）

## 判定结果

RETRY

## 判定理由

组件B诊断报告明确列出多个严重和一般等级问题，且组件B质询报告结论为 LOCATED，确认这些审查问题证据充分、逻辑完整、覆盖范围符合本轮审查要求。组件B内部循环最大轮次为 12，实际轮次为 2，属于提前定位问题后终止，而非达到最大轮次仍未定位明确问题。

根据判定标准，审查报告包含严重或一般等级的问题时应重新运行组件A，因此本轮判定为 RETRY。

## 需要解决的问题

- **问题描述**：候诊队列写接口位于 outpatient API 下，但事实源明确属于 registration-service，容易导致实现者无法判断 outpatient-service 是 BFF 编排入口还是实际写入 `QueueTicket` 的服务。
- **所在位置**：`a_v7_design_v1.md` 的“微服务划分”中 `registration-service` 职责；“核心抽象”中 `QueueTicket`；“挂号、门诊、医嘱与处置 API”中的 `/api/outpatient/doctor/queue/call`、`/api/outpatient/consultations/start`；“核心状态机”中 `QueueTicket`；“网关 routes 与 Feign 配置”。
- **严重程度**：严重
- **改进建议**：明确队列状态写入的唯一事实源接口；若保留 outpatient 前端入口，应标注其仅为 BFF，并补充调用 `registration-service` 的内部接口、失败处理、幂等传递和事件发布方。

- **问题描述**：状态机声明的若干动作缺少对应最小 API，异常分支仍不能直接编码。
- **所在位置**：`a_v7_design_v1.md` 的“核心状态机”中 `Registration`、`QueueTicket`、`MedicalTechTask`、`TreatmentExecutionTask`、`Prescription`、`DispenseRecord`；“挂号、门诊、医嘱与处置 API”“医技、影像分析与结果 API”“处方、收费、药房、病历 API”。
- **严重程度**：严重
- **改进建议**：按状态机补齐最小动作 API，或明确哪些动作只由事件消费触发；每个接口至少给出调用角色、请求字段、响应 DTO、前置状态、幂等键、事件副作用和关键错误码。

- **问题描述**：退款从申请到成功或驳回的处理闭环不足，`RefundSucceededEvent` 的触发操作不够可编码。
- **所在位置**：`a_v7_design_v1.md` 的“核心抽象”中 `RefundRecord`；“Saga 与补偿”；“处方、收费、药房、病历 API”中的退款申请接口；“核心状态机”中 `RefundRecord`；“事件契约”中的 `RefundAppliedEvent` 和 `RefundSucceededEvent`；“billing-service 收费员工作台查询 API”。
- **严重程度**：严重
- **改进建议**：补充退款详情、确认、模拟处理成功、驳回、失败重试等 API 和默认处理策略，明确 demo 环境自动推进规则、人工审核角色、事件唯一发布点、失败状态是否阻塞病案归档及各业务类型可退条件。

- **问题描述**：处方支付事件存在主路径和裁剪路径并存表述，可能影响最小验收的一致性。
- **所在位置**：`a_v7_design_v1.md` 的“服务间依赖方向”；“处方 Saga”；“处方、模板、AI 审核、收费与药房”；“事件契约”中 `PaymentSucceededEvent` 与 `PrescriptionPaidEvent`；“设计决策”中支付和退款事实源说明。
- **严重程度**：一般
- **改进建议**：将主设计固定为一种可验收路径；建议统一采用 `billing-service -> PaymentSucceededEvent(PRESCRIPTION) -> prescription-service -> PrescriptionPaidEvent -> pharmacy-service`，并将裁剪方案移到附录或教学降级说明。

- **问题描述**：病案归档资料清单缺少关键边界状态到 blocking、warning、pass 的统一映射。
- **所在位置**：`a_v7_design_v1.md` 的“病案归档 Saga”；“病历病案”；“病案归档资料清单”；“错误处理策略”；“核心状态机”中 `TreatmentExecutionTask`、`RefundRecord`、`DispenseRecord`、`CaseArchive`。
- **严重程度**：一般
- **改进建议**：新增归档边界状态映射表，按资料项和当前状态列出 `currentStatus -> blocking/warning/pass`、`actionHint`、`jumpRef` 和归档后补充规则。

- **问题描述**：处置“人工处理闭合”缺少领域结果和操作契约。
- **所在位置**：`a_v7_design_v1.md` 的“检查、检验、处置与影像分析”；“核心状态机”中 `TreatmentOrder` 与 `TreatmentExecutionTask`；“病案归档资料清单”；“事件契约”中 `TreatmentCancelledEvent`、`TreatmentCompletedEvent`。
- **严重程度**：一般
- **改进建议**：定义处置人工处理聚合或值对象，并补充人工处理确认接口，明确处理结论、财务调整引用、是否允许归档、操作者、原因、版本、事件发布和读模型更新规则。

- **问题描述**：医技任务“结果草稿/开始执行/结果完成”的状态与 API 前置条件不完全一致。
- **所在位置**：`a_v7_design_v1.md` 的“医技、影像分析与结果 API”；“核心状态机”中 `MedicalTechTask`；“检查、检验、处置与影像分析”。
- **严重程度**：一般
- **改进建议**：明确医技任务最小状态流；若允许接收后直接提交结果，应简化状态机或注明跳转规则；若保留 `IN_PROGRESS` 和 `RESULT_DRAFT`，应补充开始执行、保存草稿、提交完成接口及各自的前置状态、版本控制和事件副作用。
