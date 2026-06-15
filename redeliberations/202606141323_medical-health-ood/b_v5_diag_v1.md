# OOD 设计质量审查报告（第 5 轮）

## 发现的问题

1. **问题描述**：挂号费支付闭环没有落到实体、状态和接口，导致“挂号创建后是否可直接进入候诊”无法一致实现。设计中收费支付模块声明覆盖挂号费，`PaymentRecord.businessType` 也包含 `REGISTRATION`，但 `POST /api/registration/create` 响应只泛称“费用信息”，`Registration` 表只有 `feeSnapshot` 而没有 `paymentRecordId` 或支付状态，挂号成功规则又直接创建 `QueueTicket` 和 `VisitCase` 并进入等待队列。这样实现者无法判断挂号费是门禁、免支付展示项，还是创建后待支付；取消挂号时也无法明确是否需要退费、何时恢复号源、待支付挂号如何在患者端恢复。
   - 所在位置：`a_v5_design_v1.md` 第 59 行“收费支付模块”；第 84-91 行 `Registration`、`QueueTicket` 和挂号成功规则；第 179-180 行归档条件；第 254-260 行挂号创建、取消和支付接口；第 494 行 `registrations` 表；第 516 行 `payment_records` 表。
   - 严重程度：严重
   - 改进建议：明确挂号费范围策略。若作为支付门禁，应在 `Registration` 中补充 `paymentRecordId`、`paymentStatus` 或明确通过 `PaymentRecord` 反查，定义 `CREATED/PAYMENT_PENDING/WAITING/CANCELLED/REFUNDED` 等挂号状态流转，并规定支付成功后再创建候诊票和 `VisitCase`，或说明先创建但待支付不可叫号；同步补充 `GET /api/registration/list/detail` 的待支付恢复字段、取消退费规则和支付成功副作用。若教学范围内挂号免支付，应从收费覆盖范围、业务类型枚举和取消退费规则中明确裁剪。

2. **问题描述**：医技任务生命周期定义不足，结果保存接口可能绕过任务接收和任务状态推进。设计为检查/检验设置了 `MedicalTechTask`，但没有独立定义任务状态枚举；任务列表只说“只返回已支付任务”，结果保存接口请求字段使用 `orderId`，状态校验为“已支付、执行中或已接收”，这允许直接根据订单保存最终结果，绕过任务接收、执行人员归属、防重复提交和任务完成回写。字段表也只有 `status/acceptedAt/completedAt`，没有说明状态取值、版本或唯一提交约束。
   - 所在位置：`a_v5_design_v1.md` 第 120-123 行 `MedicalTechTask`、结果实体；第 164-166 行检查检验状态；第 348-354 行医技任务和结果保存接口；第 508-510 行 `medical_tech_tasks`、`examination_results`、`lab_test_results` 表。
   - 严重程度：一般
   - 改进建议：补充 `MedicalTechTaskStatus`，例如 `PENDING/ACCEPTED/IN_PROGRESS/COMPLETED/CANCELLED`，并定义支付成功创建任务、接收任务、AI 初步报告、结果保存、结果更正时订单、任务、结果三者的同步规则。结果保存接口应要求 `taskId` 或同时校验 `taskId + orderId`，携带 expectedVersion 或幂等号；未接收任务是否允许直接保存应作为教学简化模式明确说明，并写清 executorId、completedAt、订单状态和重复提交 409 行为。

3. **问题描述**：处方确认前 AI 审核策略存在可绕过路径，处方状态、接口和异常规则不闭合。需求要求处方模板不应绕过 AI 审核或人工审核流程，设计也设置了 `AI_REVIEW_PENDING/AI_REVIEWED` 状态；但 `POST /api/prescription/create` 允许“是否自动 AI 审核”，`POST /api/prescription/confirm` 仅要求高风险审核结果填写说明，边界矩阵又声明“AI 审核失败允许医生手动确认”。文档没有规定未审核、审核服务失败、降级继续、医生主动跳过审核时处方状态如何表达，是否必须填写跳过原因，`aiReviewRecordId` 是否可空，以及审计/质量反馈如何落表。
   - 所在位置：`a_v5_design_v1.md` 第 119-121 行需求侧处方审核与保存关系；第 171-174 行 `PrescriptionStatus`；第 334-340 行处方创建、审核和确认接口；第 514 行 `prescriptions` 表；第 553 行处方 AI 审核失败异常流程。
   - 严重程度：一般
   - 改进建议：收敛处方确认策略。建议规定确认前必须存在当前处方明细对应的 AI 审核记录；若允许降级或跳过，需在 `/api/prescription/confirm` 中增加 `aiBypassReason`、`degradedAiRecordId`、`riskHandlingResult` 等必填条件，并在 `Prescription` 中保存审核状态、审核失败/跳过原因或关联质量反馈。处方明细变更后应使旧审核失效，确认时校验审核记录属于当前处方和最新明细。

4. **问题描述**：多个“当前有效唯一”或“非取消状态唯一”约束无法按当前 MySQL 字段表直接落库，存在并发兜底空洞。字段表多次使用 `businessType+businessId+非取消状态唯一`、`treatmentOrderId 当前有效唯一`、`prescriptionId 当前有效唯一`、`sourceAiRecordId+suggestionItemId+orderType 当前有效唯一` 等条件唯一语义，但没有对应的 `activeFlag/validFlag`、生成列或唯一索引实现方案。MySQL 普通唯一索引无法直接表达“非取消状态”或“当前有效”，如果只靠应用层检查，并发创建支付、处置任务、发药记录、退药记录或 AI 建议确认时仍可能产生重复有效记录。
   - 所在位置：`a_v5_design_v1.md` 第 505-506 行 `ai_order_suggestion_confirmations`、`treatment_execution_tasks` 表；第 516 行 `payment_records` 表；第 521-522 行 `dispense_records`、`pharmacy_return_records` 表；第 573 行并发控制说明。
   - 严重程度：一般
   - 改进建议：为每类条件唯一补充可落库方案。可选做法包括增加 `activeFlag`/`validFlag` 并建立组合唯一索引，使用 MySQL 生成列将有效状态映射为唯一键一部分，或明确采用状态条件更新加幂等键的应用层串行化策略。字段表应写明具体字段、索引名称和取消/作废时如何释放唯一约束。

5. **问题描述**：用药建议到处方草稿的采纳闭环弱于检查/检验/处置建议，无法支撑 AI 采纳统计和处方追溯。设计为医嘱建议建立了 `AiOrderSuggestionConfirmation`，但用药建议仅在响应中返回“候选药品”和“医生采纳状态”，处方创建只传入 `sourceAiRecordId`，没有候选药品级稳定标识、处方明细来源映射、采纳/修改/拒绝原因、风险处理说明和自动质量反馈写入规则。若医生根据 AI 建议改剂量、删药或替换药品，后端无法判断哪些建议被采纳，质量反馈统计也只能停留在处方级粗粒度。
   - 所在位置：`a_v5_design_v1.md` 第 306 行用药建议接口；第 334 行处方创建接口；第 444-446 行 `MedicationSuggestionRequest/Result`；第 514-515 行 `prescriptions`、`prescription_items` 表；第 529 行质量反馈字段。
   - 严重程度：一般
   - 改进建议：为用药建议补充与医嘱建议相同层级的确认契约。`MedicationSuggestionResult` 应包含每个候选药品的 `suggestionItemId`；处方创建 DTO 应允许每条处方明细关联 `sourceAiRecordId/suggestionItemId`、采纳状态、修改原因或拒绝原因；必要时新增 `AiMedicationSuggestionConfirmation` 或在处方明细表增加来源字段，并规定自动写入 `QualityFeedbackRecord` 的规则。

6. **问题描述**：质量反馈患者文本说明在接口中要求保存，但字段表缺少对应持久化字段。患者反馈接口要求提交“文本说明”，质量反馈模块也承载患者评价和说明类反馈；但 `quality_feedback_records` 字段只有评分、采纳状态、修改原因、风险处理结果等字段，没有 `commentText`、`description` 或等价字段。按当前表设计实现时，患者评价文本无法落库，后续患者反馈查询和管理端质量列表也无法返回完整内容。
   - 所在位置：`a_v5_design_v1.md` 第 78 行 `QualityFeedbackRecord` 抽象；第 278 行患者反馈查询；第 404 行患者反馈提交接口；第 408 行管理端反馈列表；第 529 行 `quality_feedback_records` 表。
   - 严重程度：一般
   - 改进建议：在 `quality_feedback_records` 中补充患者评价文本/说明字段，并统一命名到患者提交、医生/医技 AI 采纳反馈、管理端列表响应中。若不同反馈类型字段不同，应明确哪些类型使用 `commentText`、哪些使用 `modifyReason` 或 `riskHandlingResult`，避免 DTO 和表字段错位。

7. **问题描述**：AI 调用记录无法支撑 RAG 知识库追溯，和需求中的轻量知识库/RAG 设计目标不一致。需求要求知识库和 RAG 作为 AI 质量增强能力纳入设计，设计也说明历史 AI 调用应通过 Prompt 版本、知识库版本或条目引用快照解释依据；但 `ai_interaction_records` 字段表只包含 `promptVersion/modelName/requestSummary/responseSummary`，没有知识库版本、检索条目引用、检索上下文摘要或快照引用。后续如果接入 RAG，只能从日志或原始响应推断依据，答辩和质量反馈难以追溯。
   - 所在位置：`a_v5_design_v1.md` 第 37 行 AI 能力模块；第 137 行 `AiInteractionRecord`；第 478 行知识库治理规则；第 527-528 行 `ai_interaction_records` 与 `knowledge_entries` 表。
   - 严重程度：一般
   - 改进建议：在 `AiInteractionRecord` 中补充 `knowledgeBaseVersion`、`retrievedEntryRefs`、`ragContextSnapshotRef` 或等价字段，并说明前端是否展示、后台如何记录、知识库条目停用或版本变化后历史 AI 调用如何解释。若 RAG 仅作为可选增强，也应在范围边界中说明核心实现可以不记录检索依据。

8. **问题描述**：演示合理性/过度医疗约束只有需求复述，没有转化为可执行的设计规则。需求明确要求避免明显不合理场景，例如普通感冒直接开 CT；设计仅在 AI 请求响应模型中出现“不建议项目说明”，并未定义医嘱创建时如何提示、阻断或要求医生覆盖原因，也没有对应基础资料字段、策略服务、质量反馈或测试断言。实现者仍可能把该要求做成纯前端提示或完全忽略，影响教学演示可信度。
   - 所在位置：`requirement.md` 第 111 行；`a_v5_design_v1.md` 第 436 行 `OrderSuggestionResult`；第 304 行医嘱创建接口；第 468-478 行管理端数据治理规则；第 533-567 行边界与异常流程矩阵未覆盖该场景。
   - 严重程度：一般
   - 改进建议：补充轻量 `OrderAppropriatenessPolicy` 或“演示合理性规则”。可以在检查/检验/处置项目基础资料中增加适用场景摘要或低价值提示，在 AI 建议和人工开单时返回 warning；当项目与常见演示病种明显不匹配时要求医生填写 `overrideReason`，并写入质量反馈或医嘱确认记录。联调测试中应覆盖“普通感冒直接 CT”等示例。

