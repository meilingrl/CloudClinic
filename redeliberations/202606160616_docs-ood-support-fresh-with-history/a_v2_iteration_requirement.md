根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告经质询确认，质询结果为 LOCATED。以下问题应作为本轮 OOD 设计迭代的可信修改依据。

1. 挂号列表正式接口缺失，兼容入口无法落到可编码契约。
   - 严重程度：高。
   - 所在位置：需求文件“核心任务二：传统业务模块开发”中挂号列表要求；设计文件“需求接口兼容矩阵”中 `GET /api/registration/list -> GET /api/registrations`；设计文件“挂号、门诊、医嘱与处置 API”表。
   - 改进建议：在正式 API 表中补充 `GET /api/registrations`，至少定义调用角色、筛选字段、分页响应、患者本人数据限制、医生/收费员/管理员权限范围、是否包含 queue/charge/refund 摘要，以及与兼容入口 `GET /api/registration/list` 的字段别名映射。

2. 预问诊多轮 AI 对话场景声明了模型能力，但缺少业务入口和状态闭环。
   - 严重程度：高。
   - 所在位置：需求文件“患者端”“核心任务三”“核心任务八”；设计文件“AI 能力与 Spring AI”中的 `AiScene`；设计文件“患者资料与预问诊 API”；设计文件“AI 场景入口矩阵”。
   - 改进建议：补充 `POST /api/patient/pre-consultations/{sessionId}/ai-chat` 或等价接口，明确非流式/流式 DTO、`PreConsultationMessage` 写入规则、AI 追问消息 sequence、`PRE_CONSULTATION_CHAT` final 如何更新会话摘要、何时允许进入 TRIAGE、降级后如何继续手工挂号，以及相应的权限、幂等键和错误码。

3. 门诊 AI 诊断/医嘱建议返回 `suggestionId`，但缺少建议资源模型和流式 final 写回契约。
   - 严重程度：中高。
   - 所在位置：设计文件“挂号、门诊、医嘱与处置 API”中的 `POST /api/outpatient/visits/{visitCaseId}/ai-diagnosis`、`POST /api/outpatient/visits/{visitCaseId}/ai-order-suggestions`；设计文件“AI 场景入口矩阵”；设计文件“关键事件表”中 `AiStreamCompletedEvent`。
   - 改进建议：二选一收敛契约。若建议只由 `ai-service` 的 `AiInteractionRecord` 表达，应去掉 `suggestionId`，并让确认接口明确引用 `aiRecordId/finalVersion`；若需要业务侧建议草稿，应定义 `DiagnosisSuggestion` 和 `OrderSuggestion` 的字段、状态、详情/列表接口、流式 final 写回幂等键、采纳/修改/拒绝审计，以及正式诊断/医嘱确认时如何绑定建议版本。

4. 流式访问令牌过期后的重新授权契约不完整。
   - 严重程度：中。
   - 所在位置：设计文件“AI 流式、Prompt 与 RAG API”中流式读取授权规则；设计文件“患者资料与预问诊 API”“医技、影像分析与结果 API”“处方、收费、药房、病历 API”“AI 排班 API”中的相关详情接口。
   - 改进建议：增加统一的 `POST /api/ai/stream-sessions/{id}/authorize` 或 `POST /api/ai/stream-sessions/{id}/read-token` 接口，要求业务 JWT + 业务对象授权重新签发短期读取 token；或者明确所有可恢复的业务详情接口都必须在授权通过时返回新的 `streamAccessToken`、过期时间和可读取 scope。同步更新前端 `aiStore` 恢复流程和各场景 DTO。

5. `MEDICATION_SUGGESTION` 场景枚举未与接口矩阵和落库确认关系对齐。
   - 严重程度：中。
   - 所在位置：设计文件“AI 能力与 Spring AI”中的 `AiScene`；设计文件“AI 高风险通知生产者矩阵”；设计文件“AI 场景入口矩阵”；需求文件“AI 处方辅助审核、用药建议与处方模板”。
   - 改进建议：明确 `MEDICATION_SUGGESTION` 的归属。若并入 `PRESCRIPTION_REVIEW`，删除独立场景枚举或标注为内部子结果，并在处方审核 DTO 中固定 `medicationSuggestions` 字段；若保留独立场景，补充 `POST /api/prescriptions/{id}/medication-suggestions` 或服务间场景入口、记录状态、确认/采纳规则、通知 producer 和病案归档引用。

## 历史迭代回顾

- 已解决的问题：当前历史文件仅记录第 1 轮反馈，尚无更早轮次可用于判定已解决问题。
- 持续存在的问题：当前历史文件仅记录第 1 轮反馈，尚无跨轮重复问题；但本轮应重点处理第 1 轮全部 LOCATED 问题，避免进入下一轮后仍因可编码契约缺口被重复指出。
- 新发现的问题：第 1 轮反馈中识别出五类需要修复的问题，分别是挂号列表正式 API 缺失、预问诊 AI 聊天入口和状态闭环缺失、门诊诊断/医嘱建议资源与流式 final 写回契约不闭合、流式读取 token 重新授权不足、`MEDICATION_SUGGESTION` 场景归属不清。

## 上一轮产出路径

/root/work/redeliberations/202606160616_docs-ood-support-fresh-with-history/a_v1_design_v1.md

## 用户需求

/root/work/redeliberations/202606160616_docs-ood-support-fresh-with-history/requirement.md
