# OOD 设计质量审查报告（第 11 轮）

## 问题 1：挂号列表 / 待支付挂号恢复契约不足，患者端长流程恢复仍有实现缺口

- 问题描述：设计中 `POST /api/registration/create` 明确默认挂号费支付门禁下创建挂号后没有 `visitCaseId`，患者需要依赖 `registrationId` 和 `paymentRecordId` 恢复待支付状态；前端长流程恢复规则也明确“挂号待支付阶段没有 `visitCaseId`，患者挂号页以 registrationId 和 paymentRecordId 恢复待支付状态”。但接口契约只详细描述了挂号创建和取消，`GET /api/registration/list` 仅与取消接口合并一句说明，未定义列表查询参数、响应字段、待支付记录如何返回 `paymentRecordId`、支付倒计时/可取消动作、预问诊预绑定状态、支付成功后的 `visitCaseId`/`queueTicketNo` 回填规则，也没有挂号详情接口。下游实现患者“我的挂号记录”、刷新后继续支付、从挂号记录跳转支付、支付成功后进入候诊等页面时，需要自行补契约。
- 所在位置：`a_v11_design_v1.md` 第 289-293 行、第 537 行。
- 严重程度：一般
- 改进建议：补充 `GET /api/registration/list` 和建议新增 `GET /api/registration/{registrationId}` 的完整契约。至少明确请求筛选字段、分页、本人过滤、待支付/已支付/已取消/退款中/已完成状态响应字段，包含 `registrationId`、`registrationStatus`、`paymentRequired`、`paymentRecordId`、`paymentStatus`、`feeAmount`、`preConsultationBindingStatus`、`visitCaseId`、`queueTicketNo`、可执行动作、不可执行原因和典型 403/404/409 行为。

## 问题 2：质量反馈接口要求保存患者文本说明，但字段表缺少对应持久化字段

- 问题描述：患者质量反馈接口要求提交“文本说明”，`QualityFeedbackRecord` 的概念说明也说该记录承担“文本说明”；但核心表字段 `quality_feedback_records` 未包含 `comment`、`content`、`description`、`feedbackText` 等可保存患者评价文本或流程体验说明的字段。按当前字段表落库后，患者提交的文字反馈无法持久化，只能保存评分、类型和 AI 采纳类字段，无法支撑患者评价详情、管理端反馈列表和答辩中的质量反馈闭环展示。
- 所在位置：`a_v11_design_v1.md` 第 150 行、第 335 行、第 467 行、第 600 行。
- 严重程度：一般
- 改进建议：在 `quality_feedback_records` 增加 `feedbackText`/`commentText` 等文本字段，并在患者反馈、医生/医技 AI 采纳反馈、管理端反馈列表响应中统一命名。若不同反馈类型字段不同，应明确哪些字段适用于患者评价，哪些字段适用于 AI 采纳或风险处理。

## 问题 3：RAG/知识库追溯要求与 AI 调用记录字段表不一致

- 问题描述：设计多处要求 AI 调用记录保留 Prompt 版本和知识库版本或条目引用快照，以便解释 RAG 检索依据；但 `ai_interaction_records` 字段表只有 `promptVersion`，没有 `knowledgeVersion`、`knowledgeEntryRefs`、`ragContextRef`、`retrievalSnapshot` 等字段。若按字段表实现，历史 AI 调用无法追溯当时使用了哪些知识库条目或版本，削弱“知识库 / RAG 可替换、可说明依据”的设计目标，也影响后续答辩中说明 AI 结果来源。
- 所在位置：`a_v11_design_v1.md` 第 146-148 行、第 501-519 行、第 549 行、第 598 行。
- 严重程度：一般
- 改进建议：在 `AiInteractionRecord` 字段表中补充 RAG 追溯字段，例如 `knowledgeVersion`、`retrievedEntryRefsJson`、`ragContextSummary`、`retrievalTraceRef`，并在各 AI 接口响应或后台记录规则中说明是否向前端展示摘要、是否只在管理员/医生侧可见。

## 问题 4：`Registration.queueTicketId` 的文字描述与落表设计不一致

- 问题描述：挂号状态章节说明创建挂号待支付时 `visitCaseId`、`queueTicketId` 均为空，支付成功后生成候诊票；但 `registrations` 字段表没有 `queueTicketId` 字段，而是由 `queue_tickets.registrationId` 唯一约束反向关联候诊票。两种建模方式都可行，但当前文档同时使用“挂号表持有 queueTicketId”和“候诊票表持有 registrationId”的口径，会导致实体实现、DTO 回填和 JPA 关系持有方判断出现歧义。
- 所在位置：`a_v11_design_v1.md` 第 187 行、第 565-566 行、第 602 行。
- 严重程度：轻微
- 改进建议：二选一统一口径。若由 `queue_tickets.registrationId` 持有一对一关系，应删除 `Registration.queueTicketId` 的文字表述，并明确挂号详情响应通过反查候诊票返回 `queueTicketId/queueTicketNo`。若希望 `Registration` 也直接持有候诊票 id，应在 `registrations` 字段表补充 `queueTicketId`、唯一约束和支付成功回写规则。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一轮质询认为审查报告遗漏了 `AiOrderSuggestionDecision` 的落表和引用闭合问题，建议新增严重问题。 | 不采纳。复核当前 `a_v11_design_v1.md` 后确认该问题在当前产出中已闭合：文档已定义 `AiOrderSuggestionDecision` 的职责，医嘱创建接口明确事务边界覆盖该对象，字段表已新增 `ai_order_suggestion_decisions`，并且 `examination_orders`、`lab_test_orders`、`treatment_orders` 均包含 `suggestionDecisionId` 作为来源关联。因此该质询基于当前 v11 产出不成立，不应作为新增质量问题写入。 |
