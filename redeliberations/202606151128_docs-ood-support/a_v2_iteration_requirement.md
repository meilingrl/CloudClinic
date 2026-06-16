根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B质询结论为 LOCATED，诊断报告中的主要问题被确认可信。本轮组件A必须基于上一轮产出进行完整修订，不能只追加解释性说明。

### 新增用户硬约束

- 整个项目必须使用微服务作为实际落地架构，而不是模块化单体。
- 组件A后续 OOD 设计必须以微服务为主架构展开服务边界、数据所有权、通信方式、部署拓扑、认证传播、跨服务一致性和服务内模块结构。
- 不允许将微服务仅描述为“未来拆分方向”或“可演进方案”；上一轮关于模块化单体的主架构表述必须被修正为微服务架构。

### 质量问题清单

1. **AI 集成仍保留旧的 HTTP Client 抽象，未充分响应“改成 Spring AI”。**
   - 所在位置：`a_v1_imported.md` 的“后端分层”基础设施层；“应用服务与行为契约”中的 `AiApplicationService`；“设计决策”中的 AI 隔离说明。
   - 严重程度：严重。
   - 改进建议：将 AI 基础设施层改为 Spring AI 适配架构，补充 `SpringAiConfig`、`ChatClient` / `ChatModel`、`EmbeddingModel`、`VectorStore`、Prompt 模板渲染、结构化输出解析、流式调用和模拟模型适配的对象职责；明确业务服务只依赖 `AiGateway` / `AiScenarioService` 等稳定接口，禁止直接依赖 HTTP 客户端；在配置项中说明模型 provider、base URL、key、timeout、mock profile、流式开关和 RAG 开关如何由 Spring AI 管理。

2. **AI 流式响应缺少接口契约和前后端状态模型。**
   - 所在位置：`a_v1_imported.md` 的“接口契约”中 `/api/triage/consult`、`/api/ai/diagnostic-assist`、`/api/ai/medication-suggest`、`/api/ai/prescription-check`、`/api/medical-record/generate` 等接口；“AI 请求响应模型”；“错误处理与并发设计”。
   - 严重程度：严重。
   - 改进建议：为各高价值 AI 场景补充流式接口或统一流式参数，例如 `/api/ai/{scene}/stream` 或在现有接口支持 `Accept: text/event-stream`；定义事件类型 `start`、`chunk`、`citation`、`partial-json`、`final`、`error`、`done`，字段包含 `aiRecordId`、`sequence`、`contentDelta`、`ragRefs`、`parseStatus`、`degraded`；说明 Spring AI streaming 到 SSE/WebSocket 的映射、前端 `aiStore` 的分段缓存和取消逻辑，以及模型不支持真实流式时的模拟流式策略。

3. **WebSocket 实时通知能力基本缺失。**
   - 所在位置：`a_v1_imported.md` 的“前端结构设计”中 `notificationStore`；“应用服务与行为契约”“接口契约”“核心表字段与关系设计”均缺少对应通知设计。
   - 严重程度：严重。
   - 改进建议：新增通知微服务或通知能力边界，例如 `notification-service`、`NotificationApplicationService`、`NotificationEvent`、`NotificationRecord`、`WebSocketSessionRegistry`；定义 `/ws/notifications` 或等价端点、JWT 握手鉴权、按用户/角色/科室/visitCase 的 topic；明确事件类型、payload、幂等 eventId、是否落表、已读接口、重连后补拉接口；在支付成功、医技结果保存、处置完成、AI 高风险审核、发药确认、队列叫号/过号等服务契约中写明通知触发规则。

4. **AI 医生排班没有设计成可实现功能。**
   - 所在位置：`a_v1_imported.md` 的“身份、患者、员工和科室”中的 `DoctorSchedule`；“管理端基础资料接口”中的 `/api/admin/schedules*`；“AI 请求响应模型”和 `AiScene` 未包含排班场景。
   - 严重程度：严重。
   - 改进建议：新增 `AiScheduleService` / `AiScheduleApplicationService`、`ScheduleSuggestionDraft`、`ScheduleSuggestionItem` 和对应表字段；补充 `AiScene.SCHEDULE_SUGGESTION`；定义 `/api/ai/schedule/suggest`、`/api/admin/schedule-suggestions/{id}`、`/api/admin/schedule-suggestions/{id}/apply` 等接口；输入应包含医生、科室、可用时间、已有排班、历史挂号/接诊量、规则约束，输出为可编辑排班草稿；确认时复用排班唯一约束并处理冲突、部分采纳和人工修改。

5. **影像 AI 分析展示未形成独立领域模型和可视化接口。**
   - 所在位置：`a_v1_imported.md` 的“医技端接口与 AI 初步报告”；“AI 请求响应模型”中的 `TechReportGenerateRequest` / `TechReportGenerateResult`；“核心表字段与关系设计”中的检查结果和 AI 调用记录。
   - 严重程度：高。
   - 改进建议：新增 `ImageAiAnalysisRecord` 或扩展医技 AI 场景为独立影像分析子场景；定义样例影像或附件元数据、分析类型、预置/模拟/模型来源、发现文本、风险等级、mask/box/heatmap overlay JSON、置信度、人工复核状态和报告引用；新增或扩展 `/api/ai/image-analysis`、`/api/medical-tech/tasks/{id}/image-analysis`；前端医技工作台应能读取图片、叠加展示分析结果，并将复核后的结论写入最终检查报告。

6. **Prompt 模板工程和 RAG 只有记录字段，缺少工程化落地设计。**
   - 所在位置：`a_v1_imported.md` 的“病历、病案、AI 和反馈”中的 `AiInteractionRecord`、`KnowledgeEntry`；“AI 请求响应模型”；“管理端基础资料接口”中的知识库条目维护；“核心表字段与关系设计”中的 `ai_interaction_records`、`knowledge_entries`。
   - 严重程度：高。
   - 改进建议：补充 `PromptTemplateDefinition`、`PromptTemplateVersion`、`KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata` 或等价对象；定义 Prompt 场景、变量、系统提示、安全约束、JSON schema、启停和版本发布规则；定义知识导入、切分、embedding、重建索引、检索测试、命中片段展示接口；明确 `AiApplicationService` 如何在每个场景通过 Spring AI `VectorStore` 检索并将命中片段、模板版本和模型配置写入 AI 调用记录。

7. **微服务拆分说明不足，且已不符合新增硬约束。**
   - 所在位置：`a_v1_imported.md` 的“概述”“模块划分”“设计决策”。
   - 严重程度：严重。
   - 改进建议：将主架构改为微服务，新增或重写微服务架构章节，列出 `auth-service`、`outpatient-service`、`medical-tech-service`、`pharmacy-service`、`billing-service`、`ai-service`、`catalog-service`、`notification-service` 等服务；明确每个服务的数据所有权、对外 API、事件、读模型同步、JWT/网关鉴权、服务间调用方式、幂等与补偿策略、部署拓扑和服务内模块划分；所有领域对象、接口和表设计应归属到对应服务边界。

8. **“拓展功能必须全部实现”的范围收敛仍不彻底。**
   - 所在位置：`a_v1_imported.md` 全文；缺口集中在“AI 请求响应模型”“前端结构设计”“管理端基础资料接口”“设计决策”和缺失的通知/流式/排班/影像/拆分章节。
   - 严重程度：高。
   - 改进建议：按本轮需求变化建立新增能力清单，并为每项补齐四类设计要素：后端组件/领域对象、接口契约、持久化字段或状态真相、前端页面/Store/API client 映射。在修订说明中单独标注这些本轮 TODO 的覆盖情况，避免只在概述或答辩要求中出现而没有可编码设计。

9. **前后端分离部署/可运行产物说明缺少可执行设计。**
   - 所在位置：上一轮质询报告指出该项来自完整需求，但上一轮 OOD 未充分展开。
   - 严重程度：轻微。
   - 改进建议：在微服务部署章节中补充前端、网关、各后端服务、数据库、缓存、向量库、对象存储和 WebSocket/SSE 通道的本地与演示部署说明，明确服务端口、运行顺序、配置 profile 和前端 API base URL。

## 历史迭代回顾

- 已解决的问题：当前为第 2 轮，历史反馈仅包含第 1 轮问题，尚无可判定为已解决的问题。
- 持续存在的问题：第 1 轮历史反馈中的 8 个问题与当前诊断问题一致，且质询结论为 LOCATED，均需在本轮重点解决。
- 新发现的问题：新增用户硬约束要求项目实际采用微服务架构，不再接受模块化单体作为主架构；上一轮质询还补充指出前后端分离部署/可运行产物说明不足。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v1_imported.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
