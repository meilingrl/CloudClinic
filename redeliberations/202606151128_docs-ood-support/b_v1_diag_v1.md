# 质量审查报告

## 审查结论

待审查 OOD 对门诊主流程、支付、处置、处方、病案归档等传统业务链路已经有较细设计，但对本轮需求变化中的 AI 集成与拓展能力支撑不足。尤其是 Spring AI 统一封装、流式响应、WebSocket 通知、影像 AI、AI 排班、Prompt 模板工程、RAG 落地和微服务拆分说明，多处仍停留在泛化描述或未覆盖状态，后续编码团队无法仅凭当前 OOD 直接实现这些新增必做范围。

## 发现的问题

### 1. AI 集成仍保留旧的 HTTP Client 抽象，未充分响应“改成 Spring AI”

- 问题描述：本轮需求明确要求后端 AI 能力通过 Spring AI 统一封装，业务层不应直接依赖裸 HTTP API。待审查 OOD 在基础设施层仍将 AI 能力描述为 `AI HTTP Client` / `模拟 AI Client`，`AiApplicationService` 也只抽象为泛化 `AI Client`，没有定义 Spring AI 的核心对象、适配层、配置模型和调用边界。该设计会让后续实现继续沿用自建 HTTP 客户端，无法体现 Spring AI 对 ChatClient、Prompt、Embedding、VectorStore、流式输出和模型提供商替换的统一封装。
- 所在位置：`a_v1_imported.md` 的“后端分层”基础设施层；“应用服务与行为契约”中的 `AiApplicationService`；“设计决策”中的 AI 隔离说明。
- 严重程度：严重。
- 改进建议：将 AI 基础设施层改为 Spring AI 适配架构，至少补充 `SpringAiConfig`、`ChatClient` / `ChatModel`、`EmbeddingModel`、`VectorStore`、Prompt 模板渲染、结构化输出解析、流式调用和模拟模型适配的对象职责；明确业务服务只依赖 `AiGateway` / `AiScenarioService` 这类稳定接口，禁止直接依赖 HTTP 客户端；在配置项中说明模型 provider、base URL、key、timeout、mock profile、流式开关和 RAG 开关如何由 Spring AI 管理。

### 2. AI 流式响应缺少接口契约和前后端状态模型

- 问题描述：需求要求预问诊、病历生成、辅助诊断、检查/检验建议、处方审核等 AI 能力支持 SSE、WebSocket 或 Spring AI 流式输出。当前 OOD 中相关 AI 接口均按普通同步 REST 响应描述，错误处理章节还将 AI 调用描述为同步或异步轮询，没有定义 `text/event-stream`、分片事件格式、结束事件、错误事件、取消/重连、降级模拟流式、前端逐段渲染和 `AiInteractionRecord` 状态更新规则。后续消费者无法按该 OOD 实现流式体验。
- 所在位置：`a_v1_imported.md` 的“接口契约”中 `/api/triage/consult`、`/api/ai/diagnostic-assist`、`/api/ai/medication-suggest`、`/api/ai/prescription-check`、`/api/medical-record/generate` 等接口；“AI 请求响应模型”；“错误处理与并发设计”。
- 严重程度：严重。
- 改进建议：为各高价值 AI 场景补充流式接口或统一流式参数，例如 `/api/ai/{scene}/stream` 或在现有接口支持 `Accept: text/event-stream`；定义事件类型 `start`、`chunk`、`citation`、`partial-json`、`final`、`error`、`done`，字段包含 `aiRecordId`、`sequence`、`contentDelta`、`ragRefs`、`parseStatus`、`degraded`；说明 Spring AI streaming 到 SSE/WebSocket 的映射、前端 `aiStore` 的分段缓存和取消逻辑，以及模型不支持真实流式时的模拟流式策略。

### 3. WebSocket 实时通知能力基本缺失

- 问题描述：需求要求在高风险用药、检查/检验结果完成、处置完成、发药完成、收费变化、候诊队列变化等场景通过 WebSocket 向角色端推送通知。待审查 OOD 仅在前端 store 列表中出现通知缓存概念，未定义后端通知模块、WebSocket 端点、鉴权方式、订阅主题、通知事件类型、消息载荷、已读确认、断线重连、事件触发点和与业务事务的一致性。该缺口会导致“实时通知”无法编码，只能退回页面刷新。
- 所在位置：`a_v1_imported.md` 的“前端结构设计”中 `notificationStore`；“应用服务与行为契约”“接口契约”“核心表字段与关系设计”均缺少对应通知设计。
- 严重程度：严重。
- 改进建议：新增通知模块，例如 `NotificationApplicationService`、`NotificationEvent`、`NotificationRecord`、`WebSocketSessionRegistry`；定义 `/ws/notifications` 或等价端点、JWT 握手鉴权、按用户/角色/科室/visitCase 的 topic；明确事件类型、payload、幂等 eventId、是否落表、已读接口、重连后补拉接口；在支付成功、医技结果保存、处置完成、AI 高风险审核、发药确认、队列叫号/过号等服务契约中写明通知触发规则。

### 4. AI 医生排班没有设计成可实现功能

- 问题描述：本轮需求将 AI 医生排班纳入必须实现范围，要求根据医生科室、可用时间、历史挂号量或示例规则生成排班建议并由管理员确认。当前 OOD 只覆盖传统 `DoctorSchedule` 和管理端排班 CRUD，没有 `AiScheduleService`、排班建议草稿、排班建议明细、冲突校验、管理员确认落库、Prompt/RAG 输入、AI 调用记录关联或接口契约。后续实现只能做普通排班维护，不能支撑 AI 排班演示。
- 所在位置：`a_v1_imported.md` 的“身份、患者、员工和科室”中的 `DoctorSchedule`；“管理端基础资料接口”中的 `/api/admin/schedules*`；“AI 请求响应模型”和 `AiScene` 未包含排班场景。
- 严重程度：严重。
- 改进建议：新增 `AiScheduleService` / `AiScheduleApplicationService`、`ScheduleSuggestionDraft`、`ScheduleSuggestionItem` 和对应表字段；补充 `AiScene.SCHEDULE_SUGGESTION`；定义 `/api/ai/schedule/suggest`、`/api/admin/schedule-suggestions/{id}`、`/api/admin/schedule-suggestions/{id}/apply` 等接口；输入应包含医生、科室、可用时间、已有排班、历史挂号/接诊量、规则约束，输出为可编辑排班草稿；确认时复用排班唯一约束并处理冲突、部分采纳和人工修改。

### 5. 影像 AI 分析展示未形成独立领域模型和可视化接口

- 问题描述：需求要求影像 AI 分析展示嵌入检查医生工作台，可用示例图片、预置分析结果、模拟模型或 Spring AI 文本说明实现。当前 OOD 只在医技 AI 初步报告模型中允许附件引用和检查观察文本，缺少影像样例、图片/附件元数据、影像分析记录、伪影/分割/标注结果、可视化 overlay 坐标、预置结果管理、检查医生复核状态以及前端展示字段。这样只能生成一段医技报告文本，不能支撑“影像 AI 分析展示”这一必做功能。
- 所在位置：`a_v1_imported.md` 的“医技端接口与 AI 初步报告”；“AI 请求响应模型”中的 `TechReportGenerateRequest` / `TechReportGenerateResult`；“核心表字段与关系设计”中的检查结果和 AI 调用记录。
- 严重程度：高。
- 改进建议：新增 `ImageAiAnalysisRecord` 或扩展医技 AI 场景为独立影像分析子场景；定义样例影像或附件元数据、分析类型、预置/模拟/模型来源、发现文本、风险等级、mask/box/heatmap overlay JSON、置信度、人工复核状态和报告引用；新增或扩展 `/api/ai/image-analysis`、`/api/medical-tech/tasks/{id}/image-analysis`；前端医技工作台应能读取图片、叠加展示分析结果，并将复核后的结论写入最终检查报告。

### 6. Prompt 模板工程和 RAG 只有记录字段，缺少工程化落地设计

- 问题描述：需求要求 Prompt 模板工程成为后端 AI 服务的一部分，并通过 Spring AI 封装 Embedding、向量检索和 RAG。当前 OOD 有 `KnowledgeEntry` 和 AI 调用记录中的 RAG 快照字段，但没有 Prompt 模板实体/版本/变量/输出格式约束管理，没有知识文档切分、向量索引元数据、embedding 生成任务、VectorStore 适配器、检索过滤条件、重建索引、命中片段详情和引用展示接口。下游无法实现可维护的 Prompt 模板工程，也无法实现可解释的 RAG 检索增强，只能手写 prompt 字符串和简单知识条目查询。
- 所在位置：`a_v1_imported.md` 的“病历、病案、AI 和反馈”中的 `AiInteractionRecord`、`KnowledgeEntry`；“AI 请求响应模型”；“管理端基础资料接口”中的知识库条目维护；“核心表字段与关系设计”中的 `ai_interaction_records`、`knowledge_entries`。
- 严重程度：高。
- 改进建议：补充 `PromptTemplateDefinition`、`PromptTemplateVersion`、`KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata` 或等价对象；定义 Prompt 场景、变量、系统提示、安全约束、JSON schema、启停和版本发布规则；定义知识导入、切分、embedding、重建索引、检索测试、命中片段展示接口；明确 `AiApplicationService` 如何在每个场景通过 Spring AI `VectorStore` 检索并将命中片段、模板版本和模型配置写入 AI 调用记录。

### 7. 微服务拆分说明不足，无法满足答辩和后续演进需要

- 问题描述：需求允许以模块化单体实现，但要求文档中说明 AI 能力层、门诊业务、医技业务、坐诊管理、药房业务和管理能力如何拆分、如何通信、如何处理认证和数据一致性。当前 OOD 只说明采用模块化单体并保留未来拆分可能，没有给出微服务候选边界、服务拥有的数据、同步/异步接口、Feign 或事件通信、JWT 传播、跨服务事务/最终一致性、部署拓扑或拆分顺序。该内容不足以支撑答辩中的微服务拆分说明，也不足以指导后续拆分。
- 所在位置：`a_v1_imported.md` 的“概述”“模块划分”“设计决策”。
- 严重程度：高。
- 改进建议：新增“微服务拆分说明”章节，列出 `auth-service`、`outpatient-service`、`medical-tech-service`、`pharmacy-service`、`billing-service`、`ai-service`、`catalog-service`、`notification-service` 等候选服务；明确每个服务的数据所有权、对外 API、事件、读模型同步、JWT/网关鉴权、服务间调用方式、幂等与补偿策略；说明模块化单体到微服务的拆分路径，以及哪些接口在单体内先按服务边界保持可迁移。

### 8. “拓展功能必须全部实现”的范围收敛仍不彻底

- 问题描述：需求变化明确要求拓展功能全部进入交付范围。当前 OOD 对传统业务链路做了较细设计，但新增拓展能力中，WebSocket、流式响应、影像 AI、AI 排班、Prompt/RAG 工程化、微服务拆分等未达到与处置、退款、处方相同的对象、接口、状态和字段粒度。文档整体深度不均衡，容易导致实施阶段优先落地传统流程，而把新增必做能力降级为口头说明或页面占位。
- 所在位置：`a_v1_imported.md` 全文；缺口集中在“AI 请求响应模型”“前端结构设计”“管理端基础资料接口”“设计决策”和缺失的通知/流式/排班/影像/拆分章节。
- 严重程度：高。
- 改进建议：按本轮需求变化建立新增能力清单，并为每项补齐四类设计要素：后端组件/领域对象、接口契约、持久化字段或状态真相、前端页面/Store/API client 映射。建议在修订说明中单独标注这些本轮 TODO 的覆盖情况，避免只在概述或答辩要求中出现而没有可编码设计。
