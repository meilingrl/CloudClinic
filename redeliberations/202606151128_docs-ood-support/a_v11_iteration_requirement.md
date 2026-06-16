根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断结论已被质询报告确认，质询结果为 LOCATED。本轮迭代应将以下问题视为可信反馈并逐项修复：

1. **门诊就诊与诊断详情 API 被病案归档依赖，但最小 API 契约未补齐**
   - 所在位置：`a_v10_design_v1.md` 的“病案归档资料来源策略”中“初诊与诊断”行；“挂号、门诊、医嘱与处置 API”；“核心查询 API 矩阵”。
   - 严重程度：一般
   - 改进建议：补充 `outpatient-service` 查询接口组，例如 `GET /api/outpatient/visits/{visitCaseId}`、`GET /api/outpatient/visits/{visitCaseId}/overview`、`GET /api/outpatient/visits/{visitCaseId}/diagnoses`、`GET /api/outpatient/diagnoses/{diagnosisId}`。响应至少包含 visit 阶段、患者/医生/科室快照、初诊引用、诊断当前有效版本、授权范围、归档只读状态、`availableActions`、版本号和关键错误码。同步更新核心查询 API 矩阵、病案归档资料来源策略和前端工作台/患者就诊详情读取说明。

2. **AI 调用记录详情接口被归档和审计引用，但 API 契约只覆盖流式会话与场景调用**
   - 所在位置：`a_v10_design_v1.md` 的“AI 能力与 Spring AI”中 `AiInteractionRecord`；“病案归档资料来源策略”中“AI 记录”行；“AI 流式、Prompt 与 RAG API”。
   - 严重程度：一般
   - 改进建议：新增 `GET /api/ai/records/{aiRecordId}` 和必要的 `GET /api/ai/records` 查询接口。详情 DTO 应包含 `scene`、`businessObjectType/id`、`promptVersion`、`modelConfigSnapshot`、`ragRefs`、`parseStatus`、`riskLevel`、`degraded`、`streamSessionId`、`finalRef`、人工确认状态、脱敏 `rawTextRef`、调用耗时和错误摘要，并明确患者、医生、管理员、服务间读取权限。同步说明非流式 AI 场景、处方审核、影像分析、AI 排班、病历草稿等消费者如何读取统一 AI 记录。

3. **AI 排班草案缺少查询、取消和生成进度恢复契约**
   - 所在位置：`a_v10_design_v1.md` 的“AI 排班草案”；“AI 医生排班”；“AI 排班 API”；“前端结构设计”中 `scheduleStore`。
   - 严重程度：一般
   - 改进建议：补充 `GET /api/catalog/schedule-suggestions`、`GET /api/catalog/schedule-suggestions/{draftId}`、`GET /api/catalog/schedule-suggestions/{draftId}/items`、`POST /api/catalog/schedule-suggestions/{draftId}/cancel` 或 `discard`。DTO 应返回生成状态、`aiRecordId/streamSessionId`、草案版本、冲突汇总、可采纳条目、已应用 `scheduleIds`、失败原因、管理员备注和只读规则。同步补充页面刷新、流式中断、AI 降级、管理员稍后继续编辑时的恢复策略。

4. **Prompt 模板与知识库管理 API 仍不足以支撑“管理、查询、启停、版本说明”的完整落地**
   - 所在位置：`a_v10_design_v1.md` 的“Prompt 模板与 RAG 管理”；“AI 流式、Prompt 与 RAG API”；“前端结构设计”中 Prompt/RAG 管理页面说明。
   - 严重程度：一般
   - 改进建议：补充 Prompt/RAG 管理查询矩阵：`GET/PATCH /api/ai/prompt-templates`、`GET /api/ai/prompt-templates/{id}/versions`、`POST /api/ai/prompt-templates/{id}/disable`、`GET /api/ai/knowledge-documents`、`GET /api/ai/knowledge-documents/{id}`、`GET /api/ai/knowledge-documents/{id}/chunks`、`POST /api/ai/knowledge-documents/{id}/disable`、`GET /api/ai/vector-indexes`。明确分页筛选、版本状态、启停副作用、权限和失败重试语义。注意不要只补端点名称，应给出最小可编码字段和关键错误码。

5. **部分状态口径在归档映射中仍与状态机枚举不一致**
   - 所在位置：`a_v10_design_v1.md` 的“核心状态机”；“病案归档边界状态映射”；“病历病案”核心抽象。
   - 严重程度：一般
   - 改进建议：将归档映射拆成“对象类型 + 状态来源 + 状态字段”，例如 `Registration.status`、`QueueTicket.status`、`DispenseRecord.status`、`DispenseRecord.dispenseReturnStatus`、`MedicalRecord.status`。为 `MedicalRecord` 补充明确状态机或枚举，并避免在 `requiredStatus` 中混写不存在的组合状态。所有归档检查规则都应能追溯到对应对象的真实状态字段。

## 历史迭代回顾

- 已解决的问题：早期严重问题，包括改用 Spring AI、流式响应、WebSocket 通知、AI 医生排班主模型、影像 AI、Prompt/RAG 基础工程、微服务实际落地架构、收费/发票/日结闭环、处置链路、患者预问诊、跨服务事件主干、本地联调蓝图、服务间鉴权、退款闭环、医技 AI 复核、Outbox/Inbox 运维、核心资源查询矩阵等，当前反馈未再作为严重缺陷出现。新版应保持这些已确认设计，不要回退为模块化单体或概念性拆分。
- 持续存在的问题：API 从“端点清单”走向“可编码契约”的问题在多轮中反复出现，本轮仍集中在门诊/诊断查询、AI 记录读取、AI 排班恢复、Prompt/RAG 管理查询。病案归档资料读取和归档边界状态映射也从第 7、8、9、10 轮持续出现，本轮需要彻底统一事实源状态字段、DTO 和错误码，避免再次出现状态口径混用。
- 新发现的问题：相对第 9 轮的大范围查询缺口，本轮新增聚焦在 `AiInteractionRecord` 统一读取、AI 排班草案恢复与取消、Prompt/RAG 管理查询矩阵的完整性，以及归档映射中 `Registration`、`QueueTicket`、`DispenseRecord`、`MedicalRecord` 状态来源混写的具体口径问题。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v10_design_v1.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md

## 额外硬约束

用户新增硬约束仍然有效：整个项目必须使用微服务作为实际落地架构，而不是模块化单体。组件 A 本轮设计必须继续以微服务为真实运行架构，明确服务边界、数据所有权、服务间 API/事件和部署联调约束，不得仅给出未来拆分说明。
