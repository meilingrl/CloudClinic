# OOD 设计质量审查报告（第 14 轮）

## 发现的问题

### 1. 处方草稿编辑 / 撤回链路只有服务职责和状态描述，缺少可编码接口契约

- 问题描述：设计在处方状态机中允许“未支付处方撤回后按剩余子流程重算”，在 `PrescriptionApplicationService` 中也声明负责“处方草稿、模板套用、AI 审核、医生确认、处方列表、处方详情和撤回”；同时处方 AI 审核失败场景要求前端允许“编辑处方”或重新审核。但接口契约只定义了 `POST /api/prescription/create`、`POST /api/prescription/check`、`POST /api/prescription/confirm`、列表和详情，缺少处方草稿编辑、明细增删改、撤回 / 作废未支付处方、确认前删除草稿等写接口。结果是实现者无法明确在 AI 审核失败、审核后修改明细、未支付撤回、处方费已生成但尚未支付等场景下应调用哪个接口、如何递增 `detailVersion`、如何取消或作废 `PaymentRecord(PRESCRIPTION)`、如何刷新 `VisitCaseStage` 和 `AvailableAction`。
- 所在位置：`a_v14_design_v1.md` 第 174 行阶段推进表“处方确认”；第 203 行 `PrescriptionStatus`；第 247 行 `PrescriptionApplicationService`；第 407-415 行处方接口；第 649 行处方 AI 审核失败边界流程。
- 严重程度：严重
- 改进建议：补充处方草稿更新和撤回接口，例如 `PUT /api/prescription/{prescriptionId}`、`POST /api/prescription/{prescriptionId}/withdraw` 或等价契约。明确请求字段、状态校验、明细版本 / 哈希更新规则、旧 AI 审核失效规则、未支付费用取消规则、已支付处方不可普通撤回而转退款的规则、响应中的 `prescriptionStatus`、`paymentStatus`、`visitStage`、`availableActions` 和 409 场景。

### 2. AI 用药建议“拒绝但不开方”的确认链路仍没有直接入口

- 问题描述：第 14 轮新增了 `MedicationSuggestionDecision` 和 `MedicationSuggestionConfirmation`，但落地方式主要依赖 `POST /api/prescription/create` 的 `medicationSuggestionConfirmations`。文档又要求“拒绝建议但不开方时只形成 AI 采纳反馈和质量反馈，不创建空处方”，并提到如果页面提供“拒绝全部并记录”动作也不能创建处方。当前缺少独立的用药建议确认接口，`POST /api/quality/ai-adoption` 只能写质量反馈，不能完整落 `medication_suggestion_decisions` 表，也不能维护 `AiInteractionRecord.confirmationStatus` 与每个 `suggestionItemId` 的决策记录。这样医生在只拒绝 AI 用药建议、不生成处方草稿的合法流程中，没有明确 API 可调用。
- 所在位置：`a_v14_design_v1.md` 第 249 行 `MedicationSuggestionDecision`；第 379 行 `POST /api/ai/medication-suggest`；第 407 行 `POST /api/prescription/create`；第 481 行 `POST /api/quality/ai-adoption`；第 531 行 `MedicationSuggestionConfirmation`；第 597 行 `medication_suggestion_decisions` 字段表。
- 严重程度：一般
- 改进建议：新增独立确认接口，例如 `POST /api/ai/medication-suggest/{aiRecordId}/decisions` 或 `POST /api/prescription/medication-suggestions/confirm`，支持 `ACCEPTED/MODIFIED/REJECTED/IGNORED`。其中 `ACCEPTED/MODIFIED` 可选择生成或更新处方草稿，`REJECTED/IGNORED` 不创建处方但必须写入 `MedicationSuggestionDecision`、更新 AI 确认状态并生成质量反馈。若坚持复用现有接口，也应明确 `POST /api/prescription/create` 在“无药品明细、全部拒绝”时不创建处方且只返回决策记录的特殊语义，但该语义不宜隐藏在处方创建接口中。

### 3. `VisitCaseStage` 的 `REGISTERED` 临时态缺少补偿失败和队列缺失时的可见规则

- 问题描述：文档允许挂号费支付成功后先创建 `VisitCase(REGISTERED)`，再生成候诊票并推进到 `WAITING`；支付接口也设计了候诊票补偿未完成时返回 `compensationPending=true` 和 `QUEUE_TICKET_CREATE`。但医生队列只展示 `WAITING` 及之后，就诊概览和动作接口没有明确 `REGISTERED` 阶段下各角色可见字段、可执行动作、患者提示、后台补偿重试失败后的人工处理入口，以及长时间停留在 `REGISTERED` 时是否允许取消、退款或重新生成候诊票。由于默认支付门禁下支付成功后 `VisitCase` 已创建，候诊票缺失又会阻断医生叫号，`REGISTERED` 临时态如果补偿失败就会成为患者已付款但无法候诊的关键异常状态。
- 所在位置：`a_v14_design_v1.md` 第 158-166 行 `VisitCaseStage` 和阶段推进表；第 189 行挂号支付成功创建 `VisitCase(REGISTERED)`；第 299 行挂号详情的 `queueTicketMissing`；第 307 行 `POST /api/payment/pay` 的 `QUEUE_TICKET_CREATE` 补偿；第 353 行医生队列过滤规则；第 675 行挂号费支付成功补偿说明。
- 严重程度：一般
- 改进建议：为 `REGISTERED` 补充异常恢复契约：挂号详情、就诊概览和 actions 在该阶段返回哪些字段、患者端展示什么状态、后台或收费员 / 管理员如何触发幂等补建候诊票、补偿超过重试阈值后的人工处理动作、是否允许退号退款，以及医生端为何不可见。也可将策略收敛为支付成功事务内必须同步生成候诊票，失败则整体补偿重试且患者只看到支付补偿中，不暴露独立 `REGISTERED` 主阶段。

### 4. 检查 / 检验 / 处置医嘱撤回缺少统一写接口，状态规则难以落到前端动作

- 问题描述：设计在 `OrderApplicationService` 中声明负责撤回医嘱，阶段推进表和异常矩阵也描述了未支付医嘱撤回、已支付未执行转退款、执行中和已完成禁止普通撤回等规则。但接口契约只定义了三个创建接口；处置有 `POST /api/treatment/cancel-or-refund`，检查和检验没有对应撤回 / 退费入口。前端 `AvailableAction` 可以展示撤回或申请退款，但实现者无法知道检查、检验应调用哪个 API，撤回后如何取消费用、如何处理已创建但未接收的 `MedicalTechTask`、以及响应如何刷新 `VisitCaseStage`、费用列表和医技任务列表。
- 所在位置：`a_v14_design_v1.md` 第 170 行阶段推进表“检查/检验/处置医嘱确认”；第 199 行医嘱撤回状态说明；第 235 行 `OrderApplicationService`；第 377 行三个医嘱创建接口；第 637 行边界矩阵“医嘱撤回”；第 463 行 `POST /api/treatment/cancel-or-refund`。
- 严重程度：一般
- 改进建议：补充统一医嘱撤回 / 退费接口，例如 `POST /api/orders/{orderType}/{orderId}/cancel-or-refund`，或分别补充检查、检验、处置三个接口并保持响应结构一致。契约应覆盖未支付取消费用、已支付未接收任务取消任务并创建退款、已接收 / 已完成的禁止或人工审核、退款失败锁定、幂等、状态版本、任务联动和前端刷新目标。

## 总体评价

第 14 版相比历史反馈已经显著补齐多角色、支付补偿、退款人工关闭、处方状态、用药建议采纳和员工多角色建模等关键问题，整体设计深度已接近可实现文档。但上述几个缺口仍会直接影响下游编码：前端按钮已有状态和动作语义，后端服务也声明了职责，但对应写接口或异常恢复契约不完整，容易在实现阶段各模块自行补接口，导致状态机、费用、AI 反馈和读模型刷新口径分裂。
