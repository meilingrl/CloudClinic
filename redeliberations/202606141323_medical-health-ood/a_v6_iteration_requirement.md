根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

质询结论：上一轮组件B质询报告判定为 LOCATED，诊断报告中的问题均有明确证据，且改进建议可直接转化为 OOD 修订项。本轮应将以下问题作为可信反馈处理。

1. **挂号费支付闭环没有落到实体、状态和接口，导致“挂号创建后是否可直接进入候诊”无法一致实现**
   - 严重程度：严重
   - 所在位置：上一轮 OOD 设计中的收费支付模块、`Registration`、`QueueTicket`、挂号成功规则、归档条件、挂号创建/取消/支付接口、`registrations` 和 `payment_records` 字段表。
   - 改进建议：明确挂号费范围策略。若挂号费作为支付门禁，应在 `Registration` 中补充 `paymentRecordId`、`paymentStatus` 或明确通过 `PaymentRecord(REGISTRATION, registrationId)` 反查；定义 `CREATED`、`PAYMENT_PENDING`、`WAITING`、`CANCELLED`、`REFUNDED` 等挂号状态流转；规定支付成功后再创建候诊票和 `VisitCase`，或说明先创建但待支付不可叫号；同步补充挂号列表/详情的待支付恢复字段、取消退费规则、支付成功副作用、号源恢复时机和患者端刷新恢复路径。若教学范围内挂号免支付，应从收费覆盖范围、业务类型枚举和取消退费规则中明确裁剪。

2. **医技任务生命周期定义不足，结果保存接口可能绕过任务接收和任务状态推进**
   - 严重程度：一般
   - 所在位置：上一轮 OOD 设计中的 `MedicalTechTask`、检查/检验结果实体、检查检验状态、医技任务列表、任务接收、结果保存接口、`medical_tech_tasks`、`examination_results`、`lab_test_results` 字段表。
   - 改进建议：补充 `MedicalTechTaskStatus`，例如 `PENDING`、`ACCEPTED`、`IN_PROGRESS`、`COMPLETED`、`CANCELLED`；定义支付成功创建任务、接收任务、AI 初步报告、结果保存、结果更正时订单、任务、结果三者的同步规则。结果保存接口应要求 `taskId`，或同时校验 `taskId + orderId`，并携带 expectedVersion 或幂等号；明确未接收任务是否允许直接保存、`executorId` 取值、`completedAt` 写入、订单状态推进和重复提交 409 行为。

3. **处方确认前 AI 审核策略存在可绕过路径，处方状态、接口和异常规则不闭合**
   - 严重程度：一般
   - 所在位置：上一轮 OOD 设计中的处方审核与保存关系、`PrescriptionStatus`、处方创建/审核/确认接口、`prescriptions` 字段表、处方 AI 审核失败异常流程。
   - 改进建议：收敛处方确认策略。建议规定确认前必须存在当前处方明细对应的 AI 审核记录；若允许降级或跳过，需在 `/api/prescription/confirm` 中增加 `aiBypassReason`、`degradedAiRecordId`、`riskHandlingResult` 等必填条件，并在 `Prescription` 中保存审核状态、审核失败/跳过原因或关联质量反馈。处方明细变更后应使旧审核失效，确认时校验审核记录属于当前处方和最新明细。

4. **多个“当前有效唯一”或“非取消状态唯一”约束无法按当前 MySQL 字段表直接落库，存在并发兜底空洞**
   - 严重程度：一般
   - 所在位置：上一轮 OOD 设计中的 `ai_order_suggestion_confirmations`、`treatment_execution_tasks`、`payment_records`、`dispense_records`、`pharmacy_return_records` 字段表和并发控制说明。
   - 改进建议：为每类条件唯一补充可落库方案。可选做法包括增加 `activeFlag`、`validFlag`、`cancelledFlag` 并建立组合唯一索引，使用 MySQL 生成列将有效状态映射为唯一键一部分，或明确采用状态条件更新加幂等键的应用层串行化策略。字段表应写明具体字段、索引名称和取消/作废时如何释放唯一约束。

5. **用药建议到处方草稿的采纳闭环弱于检查/检验/处置建议，无法支撑 AI 采纳统计和处方追溯**
   - 严重程度：一般
   - 所在位置：上一轮 OOD 设计中的用药建议接口、处方创建接口、`MedicationSuggestionRequest/Result`、`prescriptions`、`prescription_items` 字段表、质量反馈字段。
   - 改进建议：为用药建议补充与医嘱建议相同层级的确认契约。`MedicationSuggestionResult` 应包含每个候选药品的 `suggestionItemId`；处方创建 DTO 应允许每条处方明细关联 `sourceAiRecordId/suggestionItemId`、采纳状态、修改原因或拒绝原因；必要时新增 `AiMedicationSuggestionConfirmation`，或在处方明细表增加来源字段，并规定自动写入 `QualityFeedbackRecord` 的规则。

6. **质量反馈患者文本说明在接口中要求保存，但字段表缺少对应持久化字段**
   - 严重程度：一般
   - 所在位置：上一轮 OOD 设计中的 `QualityFeedbackRecord` 抽象、患者反馈查询、患者反馈提交接口、管理端反馈列表、`quality_feedback_records` 字段表。
   - 改进建议：在 `quality_feedback_records` 中补充患者评价文本/说明字段，并统一命名到患者提交、医生/医技 AI 采纳反馈、管理端列表响应中。若不同反馈类型字段不同，应明确哪些类型使用 `commentText`，哪些使用 `modifyReason` 或 `riskHandlingResult`，避免 DTO 和表字段错位。

7. **AI 调用记录无法支撑 RAG 知识库追溯，和需求中的轻量知识库/RAG 设计目标不一致**
   - 严重程度：一般
   - 所在位置：上一轮 OOD 设计中的 AI 能力模块、`AiInteractionRecord`、知识库治理规则、`ai_interaction_records` 与 `knowledge_entries` 字段表。
   - 改进建议：在 `AiInteractionRecord` 中补充 `knowledgeBaseVersion`、`retrievedEntryRefs`、`ragContextSnapshotRef` 或等价字段，并说明前端是否展示、后台如何记录、知识库条目停用或版本变化后历史 AI 调用如何解释。若 RAG 仅作为可选增强，也应在范围边界中说明核心实现可以不记录检索依据。

8. **演示合理性/过度医疗约束只有需求复述，没有转化为可执行的设计规则**
   - 严重程度：一般
   - 所在位置：需求文件中的合理性约束；上一轮 OOD 设计中的 `OrderSuggestionResult`、医嘱创建接口、管理端数据治理规则、边界与异常流程矩阵。
   - 改进建议：补充轻量 `OrderAppropriatenessPolicy` 或“演示合理性规则”。可以在检查/检验/处置项目基础资料中增加适用场景摘要或低价值提示，在 AI 建议和人工开单时返回 warning；当项目与常见演示病种明显不匹配时要求医生填写 `overrideReason`，并写入质量反馈或医嘱确认记录。联调测试中应覆盖“普通感冒直接 CT”等示例。

## 历史迭代回顾

- 已解决的问题：第 1-4 轮反复提出的接口契约整体缺失、核心实体字段级设计不足、主流程状态过粗、预问诊与挂号绑定不清、应用服务边界不足、异常矩阵不足、AI 能力模型过抽象、前端路由和 store 映射不足、管理端基础资料接口缺失、病案归档与就诊概览接口缺失、处置执行闭环缺失、处方列表详情缺失、医技 AI 初步报告模型缺失、患者端发票和处置记录接口缺失、多角色认证接口缺失、退款模型缺失、医生个人处方模板接口缺失、候诊票基础字段约束矛盾、质量反馈接口边界不清等问题，当前诊断报告未再作为主要缺口提出，说明上一轮已基本覆盖。
- 持续存在的问题：接口契约的字段级可执行性仍是反复问题，本轮集中表现为挂号支付门禁、医技任务结果保存、处方 AI 审核确认、用药建议采纳映射等关键链路缺少可直接编码的 DTO、状态、关联字段和异常规则。数据库约束可落库性也延续了历史中的唯一约束问题，需要把“业务唯一”“当前有效唯一”“非取消状态唯一”落实为 MySQL 可执行字段、生成列、索引或明确的串行化策略。
- 新发现的问题：本轮新增或进一步细化了质量反馈患者文本落表、RAG 知识库追溯字段、演示合理性/过度医疗规则落点、用药建议候选项级确认契约等问题。修订时应优先解决挂号支付闭环这一严重问题，再集中补齐一般问题，避免只做概念性补充。

## 上一轮产出路径

/root/work/redeliberations/202606141323_medical-health-ood/a_v5_design_v1.md

## 用户需求

/root/work/redeliberations/202606141323_medical-health-ood/requirement.md
