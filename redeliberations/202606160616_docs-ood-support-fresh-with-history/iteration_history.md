## 迭代第 1 轮

1. **问题描述**：挂号列表正式接口缺失，兼容入口无法落到可编码契约。
   - 所在位置：需求文件“核心任务二：传统业务模块开发”中挂号列表要求；设计文件“需求接口兼容矩阵”中 `GET /api/registration/list -> GET /api/registrations`；设计文件“挂号、门诊、医嘱与处置 API”表。
   - 严重程度：严重
   - 改进建议：在正式 API 表中补充 `GET /api/registrations`，明确调用角色、筛选字段、分页响应、患者本人数据限制、医生/收费员/管理员权限范围、是否包含 queue/charge/refund 摘要，以及兼容入口字段别名映射。
2. **问题描述**：预问诊多轮 AI 对话场景声明了模型能力，但缺少业务入口和状态闭环。
   - 所在位置：需求文件“患者端”“核心任务三”“核心任务八”；设计文件“AI 能力与 Spring AI”中的 `AiScene`；设计文件“患者资料与预问诊 API”；设计文件“AI 场景入口矩阵”。
   - 严重程度：严重
   - 改进建议：补充预问诊 AI 聊天接口或等价契约，明确非流式/流式 DTO、消息写入规则、AI 追问 sequence、final 写回、进入 TRIAGE 的条件、降级路径、权限、幂等键和错误码。
3. **问题描述**：门诊 AI 诊断/医嘱建议返回 `suggestionId`，但缺少建议资源模型和流式 final 写回契约。
   - 所在位置：设计文件“挂号、门诊、医嘱与处置 API”中的 `POST /api/outpatient/visits/{visitCaseId}/ai-diagnosis`、`POST /api/outpatient/visits/{visitCaseId}/ai-order-suggestions`；设计文件“AI 场景入口矩阵”；设计文件“关键事件表”中 `AiStreamCompletedEvent`。
   - 严重程度：严重
   - 改进建议：收敛为引用 `AiInteractionRecord` 的契约，或定义业务侧 `DiagnosisSuggestion` / `OrderSuggestion` 资源、状态、详情/列表接口、流式 final 幂等写回、采纳/修改/拒绝审计及正式业务绑定规则。
4. **问题描述**：流式访问令牌过期后的重新授权契约不完整。
   - 所在位置：设计文件“AI 流式、Prompt 与 RAG API”中流式读取授权规则；设计文件“患者资料与预问诊 API”“医技、影像分析与结果 API”“处方、收费、药房、病历 API”“AI 排班 API”中的相关详情接口。
   - 严重程度：一般
   - 改进建议：增加统一的流式会话读取 token 重新授权接口，或明确所有可恢复业务详情接口均返回新的 `streamAccessToken`、过期时间和可读取 scope，并同步更新前端恢复流程与各场景 DTO。
5. **问题描述**：`MEDICATION_SUGGESTION` 场景枚举未与接口矩阵和落库确认关系对齐。
   - 所在位置：设计文件“AI 能力与 Spring AI”中的 `AiScene`；设计文件“AI 高风险通知生产者矩阵”；设计文件“AI 场景入口矩阵”；需求文件“AI 处方辅助审核、用药建议与处方模板”。
   - 严重程度：一般
   - 改进建议：明确 `MEDICATION_SUGGESTION` 的业务归属；若并入 `PRESCRIPTION_REVIEW`，删除独立场景或标注为内部子结果，并在处方审核 DTO 中固定字段；若保留独立场景，补充入口、记录状态、确认/采纳规则、通知 producer 和病案归档引用。
