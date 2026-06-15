根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

本轮组件B诊断报告经质询确认为 LOCATED。第 14 版整体设计已经补齐大量基础实体、接口、状态和异常规则，但仍存在会直接影响编码落地的接口契约与异常恢复缺口。本轮迭代应优先修复以下问题：

1. **处方草稿编辑 / 撤回链路缺少可编码接口契约**
   - 严重程度：严重
   - 问题摘要：文档已经在处方状态机、`PrescriptionApplicationService` 和 AI 审核失败流程中声明了草稿编辑、模板套用、AI 审核、医生确认、处方列表、处方详情、撤回等职责，也要求 AI 审核失败时前端允许编辑处方或重新审核。但接口契约目前只有创建、审核、确认、列表和详情，缺少草稿更新、明细增删改、撤回 / 作废未支付处方、确认前删除草稿等写接口。
   - 改进要求：补充处方草稿更新和撤回接口，例如 `PUT /api/prescription/{prescriptionId}`、`POST /api/prescription/{prescriptionId}/withdraw` 或等价契约。需要明确请求字段、状态校验、明细版本 / 哈希更新、旧 AI 审核失效规则、未支付费用取消规则、已支付处方不可普通撤回而转退款的规则、响应中的 `prescriptionStatus`、`paymentStatus`、`visitStage`、`availableActions` 和典型 409 场景。

2. **AI 用药建议“拒绝但不开方”的确认链路缺少直接入口**
   - 严重程度：一般
   - 问题摘要：第 14 版新增了 `MedicationSuggestionDecision` 和 `MedicationSuggestionConfirmation`，但主要通过 `POST /api/prescription/create` 携带 `medicationSuggestionConfirmations` 落地。需求又要求医生可以拒绝建议但不开方，此时只形成 AI 采纳反馈和质量反馈，不应创建空处方。当前 `POST /api/quality/ai-adoption` 只能写质量反馈，不能完整写入 `medication_suggestion_decisions`，也不能维护 `AiInteractionRecord.confirmationStatus` 与每个 `suggestionItemId` 的决策。
   - 改进要求：新增独立确认接口，例如 `POST /api/ai/medication-suggest/{aiRecordId}/decisions` 或 `POST /api/prescription/medication-suggestions/confirm`，支持 `ACCEPTED`、`MODIFIED`、`REJECTED`、`IGNORED`。其中接受或修改可选择生成 / 更新处方草稿；拒绝或忽略不创建处方，但必须写入 `MedicationSuggestionDecision`、更新 AI 确认状态并生成质量反馈。若复用既有接口，也必须显式说明无药品明细且全部拒绝时不创建处方的特殊语义，但应优先采用独立接口。

3. **`VisitCaseStage.REGISTERED` 临时态缺少补偿失败和队列缺失时的可见规则**
   - 严重程度：一般
   - 问题摘要：文档允许挂号费支付成功后先创建 `VisitCase(REGISTERED)`，再生成候诊票并推进到 `WAITING`；支付接口也设计了 `compensationPending=true` 和 `QUEUE_TICKET_CREATE`。但医生队列只展示 `WAITING` 及之后，就诊概览和动作接口未明确 `REGISTERED` 阶段下各角色可见字段、可执行动作、患者提示、后台补偿重试失败后的人工处理入口，以及长时间停留在 `REGISTERED` 时是否允许取消、退款或重新生成候诊票。
   - 改进要求：为 `REGISTERED` 补充异常恢复契约。明确挂号详情、就诊概览和 actions 在该阶段返回哪些字段，患者端展示什么状态，后台或收费员 / 管理员如何触发幂等补建候诊票，补偿超过重试阈值后的人工处理动作，是否允许退号退款，以及医生端为何不可见。也可以将策略收敛为支付成功事务内必须同步生成候诊票，失败则整体进入支付补偿中，患者不暴露独立 `REGISTERED` 主阶段。

4. **检查 / 检验 / 处置医嘱撤回缺少统一写接口**
   - 严重程度：一般
   - 问题摘要：`OrderApplicationService` 声明负责撤回医嘱，阶段推进表和异常矩阵也描述了未支付医嘱撤回、已支付未执行转退款、执行中和已完成禁止普通撤回等规则。但接口契约只定义了检查、检验、处置三个创建接口；处置有 `POST /api/treatment/cancel-or-refund`，检查和检验没有对应撤回 / 退费入口。前端 `AvailableAction` 可以展示撤回或申请退款，但实现者无法知道各类型医嘱应调用哪个 API、撤回后如何取消费用、如何处理已创建但未接收的 `MedicalTechTask`，以及响应如何刷新 `VisitCaseStage`、费用列表和医技任务列表。
   - 改进要求：补充统一医嘱撤回 / 退费接口，例如 `POST /api/orders/{orderType}/{orderId}/cancel-or-refund`，或分别补充检查、检验、处置三个接口并保持响应结构一致。契约应覆盖未支付取消费用、已支付未接收任务取消任务并创建退款、已接收 / 已完成的禁止或人工审核、退款失败锁定、幂等、状态版本、任务联动和前端刷新目标。

## 历史迭代回顾

- 已解决的问题：前 1-14 轮中关于核心实体字段级设计、模块边界、基础接口分组、病案归档、处置执行、统一支付与退款、医生队列、患者取药、质量反馈、AI 能力模型、挂号费支付门禁、医生模板、药房待发药、RAG 追溯、演示合理性、处置执行人员授权、员工多角色建模、处方确认状态口径、退款人工关闭等大部分基础问题已在第 14 版中收敛或不再被本轮组件B重复指出。本轮不要大范围重写已稳定章节，应在现有结构上补齐剩余契约。
- 持续存在的问题：接口契约可直接编码性仍是长期反复问题。当前仍集中体现在“已有领域职责或状态描述，但缺少对应写接口或响应刷新契约”的链路，包括处方草稿编辑 / 撤回、用药建议独立确认、医嘱撤回 / 退费。修订时必须把接口、状态机、字段表、前端动作、异常矩阵和读模型刷新口径同步改一致。
- 持续存在的问题：支付成功后的补偿与异常恢复规则仍需更精确。历史上已多次出现挂号费门禁、支付补偿、退款人工关闭、候诊票创建、患者刷新恢复等问题。本轮针对 `REGISTERED` 临时态要明确是保留并暴露，还是收敛为内部补偿状态；无论选择哪种，都要给出患者端、医生端、后台处理和退款取消的明确规则。
- 新发现的问题：第 14 轮新聚焦在已声明但缺接口的剩余写链路，不是概念层缺失。修订重点应是可编码 API 契约、状态校验、幂等、版本、费用 / 任务 / AI 决策 / 读模型联动和 409 错误，而不是增加新的抽象模块。

## 上一轮产出路径

/root/work/redeliberations/202606141323_medical-health-ood/a_v14_design_v1.md

## 用户需求

/root/work/redeliberations/202606141323_medical-health-ood/requirement.md
