# OOD 设计质量审查报告（第 10 轮）

## 问题 1：门诊就诊与诊断详情 API 被病案归档依赖，但最小 API 契约未补齐

- 问题描述：设计在病案归档资料来源策略中要求 `medical-record-service` 通过 `GET /api/outpatient/visits/{id}` 和“诊断详情接口”实时校验初诊与诊断资料，但“挂号、门诊、医嘱与处置 API”只定义了按挂号查询/补偿创建 visit、初诊保存、AI 诊断建议和诊断确认接口，缺少 `VisitCase` 详情、就诊概览详情、诊断列表/详情/更正查询等最小契约。下游实现病案归档、医生工作台恢复、患者就诊详情和服务间授权校验时仍需自行推断 DTO、状态、权限和错误码。
- 所在位置：`a_v10_design_v1.md` 的“病案归档资料来源策略”中“初诊与诊断”行；“挂号、门诊、医嘱与处置 API”；“核心查询 API 矩阵”。
- 严重程度：一般
- 改进建议：补充 `outpatient-service` 查询接口组，例如 `GET /api/outpatient/visits/{visitCaseId}`、`GET /api/outpatient/visits/{visitCaseId}/overview`、`GET /api/outpatient/visits/{visitCaseId}/diagnoses`、`GET /api/outpatient/diagnoses/{diagnosisId}`。响应至少包含 visit 阶段、患者/医生/科室快照、初诊引用、诊断当前有效版本、授权范围、归档只读状态、`availableActions`、版本号和关键错误码。

## 问题 2：AI 调用记录详情接口被归档和审计引用，但 API 契约只覆盖流式会话与场景调用

- 问题描述：设计将 `AiInteractionRecord` 作为所有 AI 场景的落表记录，并在病案归档资料来源策略中引用 `GET /api/ai/records/{aiRecordId}` 校验 AI 降级、Prompt 版本、RAG 引用和风险信息。但“AI 流式、Prompt 与 RAG API”没有定义 AI 记录详情/列表接口。非流式 AI 场景、处方审核、影像分析、AI 排班、病历草稿等后续消费者无法统一读取 aiRecord 的脱敏详情、解析状态、人工确认状态、RAG 命中和审计字段。
- 所在位置：`a_v10_design_v1.md` 的“AI 能力与 Spring AI”中 `AiInteractionRecord`；“病案归档资料来源策略”中“AI 记录”行；“AI 流式、Prompt 与 RAG API”。
- 严重程度：一般
- 改进建议：新增 `GET /api/ai/records/{aiRecordId}` 和必要的 `GET /api/ai/records` 查询接口。详情 DTO 应包含 scene、businessObjectType/id、promptVersion、modelConfigSnapshot、ragRefs、parseStatus、riskLevel、degraded、streamSessionId、finalRef、人工确认状态、脱敏 rawTextRef、调用耗时和错误摘要，并明确患者、医生、管理员、服务间读取权限。

## 问题 3：AI 排班草案缺少查询、取消和生成进度恢复契约

- 问题描述：AI 排班已被纳入必做范围，设计定义了创建、编辑条目、校验和应用接口，但缺少草案列表、草案详情、条目列表、生成状态查询、取消生成或废弃草案接口。由于创建接口允许调用 `ai-service` 或创建流式会话，前端刷新页面、流式中断、AI 降级、管理员稍后继续编辑时无法根据 `draftId` 恢复草案、冲突和应用结果。
- 所在位置：`a_v10_design_v1.md` 的“AI 排班草案”；“AI 医生排班”；“AI 排班 API”；“前端结构设计”中 `scheduleStore`。
- 严重程度：一般
- 改进建议：补充 `GET /api/catalog/schedule-suggestions`、`GET /api/catalog/schedule-suggestions/{draftId}`、`GET /api/catalog/schedule-suggestions/{draftId}/items`、`POST /api/catalog/schedule-suggestions/{draftId}/cancel` 或 `discard`。DTO 应返回生成状态、aiRecordId/streamSessionId、草案版本、冲突汇总、可采纳条目、已应用 scheduleIds、失败原因、管理员备注和只读规则。

## 问题 4：Prompt 模板与知识库管理 API 仍不足以支撑“管理、查询、启停、版本说明”的完整落地

- 问题描述：设计补充了 Prompt 创建、发布、回滚，以及知识文档导入、EmbeddingJob 查询/重试、向量索引启停和检索测试，但缺少模板列表/详情/编辑/停用、模板版本列表、知识文档列表/详情/删除或停用、chunk 查询、知识库版本查询等管理端常规接口。需求要求知识库具备导入、查询、启停或版本说明能力，当前契约不足以直接实现管理页面和答辩展示。
- 所在位置：`a_v10_design_v1.md` 的“Prompt 模板与 RAG 管理”；“AI 流式、Prompt 与 RAG API”；“前端结构设计”中 Prompt/RAG 管理页面说明。
- 严重程度：一般
- 改进建议：补充 Prompt/RAG 管理查询矩阵：`GET/PATCH /api/ai/prompt-templates`、`GET /api/ai/prompt-templates/{id}/versions`、`POST /api/ai/prompt-templates/{id}/disable`、`GET /api/ai/knowledge-documents`、`GET /api/ai/knowledge-documents/{id}`、`GET /api/ai/knowledge-documents/{id}/chunks`、`POST /api/ai/knowledge-documents/{id}/disable`、`GET /api/ai/vector-indexes`。明确分页筛选、版本状态、启停副作用、权限和失败重试语义。

## 问题 5：部分状态口径在归档映射中仍与状态机枚举不一致

- 问题描述：病案归档边界状态映射使用了若干不在对应状态机中的状态值。例如挂号/候诊映射使用 `FINISHED`，但 `Registration` 状态机没有该状态，`FINISHED` 属于 `QueueTicket`；发药映射使用 `RETURNED`，但 `DispenseRecord` 主状态没有 `RETURNED`，退药是子状态；正式病历映射使用 `AI_DRAFT`、`MISSING`、`CONFIRMED/SAVED`，但 `MedicalRecord` 未给出对应状态机。实现者可能在归档检查时混用主状态、子状态和值对象派生状态，导致 blocking/pass 判断不一致。
- 所在位置：`a_v10_design_v1.md` 的“核心状态机”；“病案归档边界状态映射”；“病历病案”核心抽象。
- 严重程度：一般
- 改进建议：将归档映射拆成“对象类型 + 状态来源 + 状态字段”，例如 `Registration.status`、`QueueTicket.status`、`DispenseRecord.status`、`DispenseRecord.dispenseReturnStatus`、`MedicalRecord.status`。为 `MedicalRecord` 补充明确状态机或枚举，并避免在 `requiredStatus` 中混写不存在的组合状态。
