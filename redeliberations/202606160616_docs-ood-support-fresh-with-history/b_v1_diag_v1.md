# OOD 设计质量审查报告（第 1 轮）

## 问题 1：挂号列表正式接口缺失，兼容入口无法落到可编码契约

- 问题描述：需求明确要求挂号记录列表接口 `api/registration/list`，设计的兼容矩阵也把它映射到正式接口 `GET /api/registrations`，但“最小可编码 API 契约”的挂号 API 表只定义了挂号创建、详情、退号、队列和门诊工作台接口，没有定义 `GET /api/registrations` 的正式列表接口。这样前端 `registrationApi.listCompat`、患者“我的挂号记录”、收费员/医生挂号查询和验收脚本无法确定筛选字段、分页结构、权限范围和状态字段。
- 所在位置：需求文件“核心任务二：传统业务模块开发”中挂号列表要求；设计文件“需求接口兼容矩阵”中 `GET /api/registration/list -> GET /api/registrations`；设计文件“挂号、门诊、医嘱与处置 API”表。
- 严重程度：高。
- 改进建议：在正式 API 表中补充 `GET /api/registrations`，至少定义调用角色、筛选字段（patientId、doctorId、departmentId、dateRange、status、paymentStatus、queueStatus 等）、分页响应、患者本人数据限制、医生/收费员/管理员权限范围、是否包含 queue/charge/refund 摘要，以及与兼容入口 `GET /api/registration/list` 的字段别名映射。

## 问题 2：预问诊多轮 AI 对话场景声明了模型能力，但缺少业务入口和状态闭环

- 问题描述：需求要求患者端支持 AI 问诊/预问诊，并可支持多轮或单轮输入。设计中虽然把 `PRE_CONSULTATION_CHAT` 列入 `AiScene` 和高风险通知矩阵，也在消息实体中提到系统追问/AI 分诊片段，但正式患者 API 只定义了人工消息追加和触发分诊接口，没有定义“AI 追问/预问诊聊天”的业务入口、流式返回、final 写回、失败降级和会话状态转换。实际编码时只能实现“患者录入消息后直接分诊”，难以实现需求中的 AI 预问诊交互。
- 所在位置：需求文件“患者端”“核心任务三”“核心任务八”；设计文件“AI 能力与 Spring AI”中的 `AiScene`；设计文件“患者资料与预问诊 API”；设计文件“AI 场景入口矩阵”。
- 严重程度：高。
- 改进建议：补充 `POST /api/patient/pre-consultations/{sessionId}/ai-chat` 或等价接口，明确非流式/流式 DTO、`PreConsultationMessage` 写入规则、AI 追问消息 sequence、`PRE_CONSULTATION_CHAT` final 如何更新会话摘要、何时允许进入 TRIAGE、降级后如何继续手工挂号，以及相应的权限、幂等键和错误码。

## 问题 3：门诊 AI 诊断/医嘱建议返回 `suggestionId`，但缺少建议资源模型和流式 final 写回契约

- 问题描述：辅助诊断和检查/检验/处置建议接口返回 `suggestionId`，并声称生成“诊断建议记录”或“医嘱建议草稿”。但核心抽象、状态机和 API 表没有定义对应的 `DiagnosisSuggestion` / `OrderSuggestion` 资源、查询接口、状态字段、版本字段、医生采纳/修改/拒绝记录，也没有像处方审核、病历草稿、医技 AI 报告那样说明 `AiStreamCompletedEvent(scene=DIAGNOSTIC_ASSIST/ORDER_SUGGESTION)` 如何幂等写回该建议记录。下游实现无法可靠支持页面刷新、流式完成后恢复、建议审计和“AI 建议被医生审核后才进入正式业务”的可追溯闭环。
- 所在位置：设计文件“挂号、门诊、医嘱与处置 API”中的 `POST /api/outpatient/visits/{visitCaseId}/ai-diagnosis`、`POST /api/outpatient/visits/{visitCaseId}/ai-order-suggestions`；设计文件“AI 场景入口矩阵”；设计文件“关键事件表”中 `AiStreamCompletedEvent`。
- 严重程度：中高。
- 改进建议：二选一收敛契约：如果建议只由 `ai-service` 的 `AiInteractionRecord` 表达，应去掉 `suggestionId`，并让确认接口明确引用 `aiRecordId/finalVersion`；如果需要业务侧建议草稿，应定义 `DiagnosisSuggestion` 和 `OrderSuggestion` 的字段、状态、详情/列表接口、流式 final 写回幂等键、采纳/修改/拒绝审计，以及正式诊断/医嘱确认时如何绑定建议版本。

## 问题 4：流式访问令牌过期后的重新授权契约不完整

- 问题描述：设计要求 SSE、片段补拉、状态查询和 final 查询使用短期 `streamAccessToken`，并说明 token 过期后前端应通过业务详情或重新授权接口恢复读取。但多数业务详情 DTO 没有返回新的 `streamAccessToken`，文档也没有定义统一的重新授权接口。处方 AI 审核记录、医技 AI 初步报告、AI 排班草案、预问诊详情等场景都可能出现页面刷新或 token 过期后无法补拉片段/final 的问题。
- 所在位置：设计文件“AI 流式、Prompt 与 RAG API”中流式读取授权规则；设计文件“患者资料与预问诊 API”“医技、影像分析与结果 API”“处方、收费、药房、病历 API”“AI 排班 API”中的相关详情接口。
- 严重程度：中。
- 改进建议：增加统一的 `POST /api/ai/stream-sessions/{id}/authorize` 或 `POST /api/ai/stream-sessions/{id}/read-token` 接口，要求业务 JWT + 业务对象授权重新签发短期读取 token；或者明确所有可恢复的业务详情接口都必须在授权通过时返回新的 `streamAccessToken`、过期时间和可读取 scope。同步更新前端 `aiStore` 恢复流程和各场景 DTO。

## 问题 5：`MEDICATION_SUGGESTION` 场景枚举未与接口矩阵和落库确认关系对齐

- 问题描述：设计将 `MEDICATION_SUGGESTION` 放入 `AiScene` 和高风险通知矩阵，但 AI 场景入口矩阵、最小 API 契约和正式业务确认接口中没有对应入口。若它是独立“用药建议”能力，则缺少调用方式、输入、输出、RAG 引用、记录归属和医生确认关系；若它只是处方审核的一部分，则当前枚举和通知矩阵会误导实现者额外建设一个没有业务落点的场景。
- 所在位置：设计文件“AI 能力与 Spring AI”中的 `AiScene`；设计文件“AI 高风险通知生产者矩阵”；设计文件“AI 场景入口矩阵”；需求文件“AI 处方辅助审核、用药建议与处方模板”。
- 严重程度：中。
- 改进建议：明确 `MEDICATION_SUGGESTION` 的归属。若并入 `PRESCRIPTION_REVIEW`，删除独立场景枚举或标注为内部子结果，并在处方审核 DTO 中固定 `medicationSuggestions` 字段；若保留独立场景，补充 `POST /api/prescriptions/{id}/medication-suggestions` 或服务间场景入口、记录状态、确认/采纳规则、通知 producer 和病案归档引用。
