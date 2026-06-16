# OOD 设计质量审查报告（第 4 轮）

## 审查结论

待审查 OOD 设计已经响应了本轮最核心的方向性变化：明确以微服务作为实际落地架构，并将 Spring AI、RAG、WebSocket、流式响应、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板和病案归档纳入设计范围。因此，不存在“仍以模块化单体为主架构”或“仅把微服务作为未来拆分”的严重偏差。

但从后续直接指导编码实现的角度看，文档仍存在若干关键缺口：部分跨服务流程的状态机与事件不闭合，若干必做功能只给出模块归属或类别说明而缺少可编码接口，AI 流式能力的配套接口不足，Prompt/RAG 和通知等基础能力的落地契约仍偏概念化。这些问题会导致实现团队在微服务联调、异常分支处理和前后端对接时需要再次补设计。

## 发现的问题

### 1. 处置执行链路缺少独立状态机和任务创建事件契约

- 问题描述：设计将处置订单事实源放在 `outpatient-service`，将处置执行放在 `treatment-service`，方向合理；但“核心状态机”只列出了检查/检验订单和医技任务，没有为 `TreatmentOrder`、`TreatmentExecutionTask`、`TreatmentExecutionRecord` 建立独立状态机。事件契约中也只有 `TreatmentCompletedEvent`，缺少处置任务创建、处置取消、退款后取消执行等关键事件。这样实现方无法明确处置从医嘱确认、待缴费、已缴费、任务创建、接收、执行、完成、取消、退款到病案归档的完整状态转换。
- 所在位置：`a_v4_design_v1.md` 的“检查、检验、处置与影像分析”“医生坐诊、医嘱与处置”“核心状态机”“事件契约”。
- 严重程度：严重。
- 改进建议：补充 `TreatmentOrder`、`TreatmentExecutionTask`、`TreatmentExecutionRecord` 的状态机表，明确写入服务、前置条件、事件、副作用和补偿动作。事件契约至少补齐 `TreatmentTaskCreatedEvent`、`TreatmentCancelledEvent` 或退款取消相关事件，并说明 `PaymentSucceededEvent` 的 `businessType=TREATMENT` 如何触发任务创建、`RefundSucceededEvent` 如何影响未执行和已执行处置。

### 2. AI 流式响应声明支持取消、补拉、状态查询和最终结果查询，但 API 契约只定义了会话创建

- 问题描述：设计要求 `AiStreamSession` 支撑创建、取消、重连、状态查询、最终结果查询和片段补拉，也描述了 SSE 断线后按 `lastEventId` 或 sequence 补拉；但“最小可编码 API 契约”只给出 `POST /api/ai/stream-sessions`。缺少取消、片段补拉、会话状态查询、最终结果查询、SSE 订阅 URL 形态、`Last-Event-ID` 或 query 参数规则，以及错误/完成事件的响应结构。前端 `aiStore` 和后端 `ai-service` 很难据此直接实现可靠断线恢复。
- 所在位置：`a_v4_design_v1.md` 的“AI 流式响应”“最小可编码 API 契约”“AI 流式场景绑定”“Spring AI 集成设计”“前端结构设计”。
- 严重程度：严重。
- 改进建议：在 API 契约中补充 `GET /api/ai/stream-sessions/{id}/events`、`POST /api/ai/stream-sessions/{id}/cancel`、`GET /api/ai/stream-sessions/{id}`、`GET /api/ai/stream-sessions/{id}/fragments`、`GET /api/ai/stream-sessions/{id}/final-result` 等最小接口，定义参数、响应 DTO、事件类型字段、sequence/lastEventId 规则、取消后的终态和幂等语义。

### 3. 处方支付事件来源存在逻辑不一致，可能导致发药任务重复或缺失

- 问题描述：服务依赖方向中说明 `billing-service` 是支付事实唯一来源，处方流程中也说明患者支付成功后由 `PaymentSucceededEvent` 驱动 `pharmacy-service` 创建待发药记录；但状态机中 `Prescription` 发布 `PrescriptionPaidEvent`，事件契约又写 `PrescriptionPaidEvent` 的 producer 为 `prescription-service` 或由支付事件映射。这个表述让支付事实、处方读模型更新和药房建单之间的责任边界不稳定：如果 `prescription-service` 和 `billing-service` 都可能产生处方已支付语义，下游可能重复建发药单；如果只依赖派生事件，又缺少派生方和去重规则。
- 所在位置：`a_v4_design_v1.md` 的“服务间依赖方向”“处方、模板、AI 审核、收费与药房”“核心状态机”“事件契约”。
- 严重程度：严重。
- 改进建议：明确支付事实只能由 `billing-service` 的 `PaymentSucceededEvent` 产生；`PrescriptionPaidEvent` 若保留，应定义为 `prescription-service` 消费支付事件后更新本地处方读模型再发布的派生事件，并明确 `pharmacy-service` 只消费其中一个事件源，或以同一幂等键防重复。文档应给出推荐路径和禁止路径，避免实现时双重触发。

### 4. 多数必做功能的 API 仍停留在类别说明，不能完全支撑前后端并行开发

- 问题描述：“最小可编码 API 契约”只细化了少数核心接口，其他必做能力仍以“接口包括……”描述为主，缺少请求字段、响应字段、状态枚举、权限差异和副作用说明。受影响范围包括基础资料管理、处方模板维护与套用、检查/检验任务处理、AI 初步报告复核、影像 AI 分析复核、处置执行、正式病历保存、Prompt 模板管理、知识库导入/切分/Embedding、通知列表/已读、AI 排班草案编辑/应用等。由于这些功能已被需求明确为必须实现，当前细度不足以支撑前端页面、后端 Controller 和 Knife4j 文档直接落地。
- 所在位置：`a_v4_design_v1.md` 的“最小可编码 API 契约”“API 契约类别”“前端结构设计”“Spring AI 集成设计”“WebSocket 通知设计”。
- 严重程度：严重。
- 改进建议：扩展“核心 DTO 表”或新增分领域 API 表。至少补齐每个必做功能的创建/查询/更新/确认/取消接口、关键 DTO、状态枚举、调用角色、幂等要求和事件副作用。优先补齐处方模板、处置执行、医技 AI 复核、影像分析复核、正式病历保存、Prompt 模板、知识库/Embedding、通知已读补拉和 AI 排班草案应用。

### 5. Prompt 模板工程和 RAG 缺少管理端操作契约与处理状态机

- 问题描述：设计列出了 `PromptTemplateDefinition`、`PromptTemplateVersion`、`KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata` 等对象，也说明了导入、切分、Embedding、向量索引和命中展示链路；但没有定义 Prompt 发布/回滚/停用、模板变量校验、知识文档导入、切分任务、Embedding 任务重试、索引启停、检索测试、命中片段查询等接口和状态。实现团队无法判断管理端如何维护 Prompt/RAG，也无法处理导入失败、Embedding 失败、索引版本切换和场景绑定。
- 所在位置：`a_v4_design_v1.md` 的“AI 能力与 Spring AI”“Spring AI 集成设计”“前端结构设计”“API 契约类别”。
- 严重程度：一般。
- 改进建议：补充 Prompt/RAG 的管理用例和状态机。Prompt 至少定义草稿、已发布、已停用、已回滚状态及发布校验；知识库至少定义文档导入、切分、Embedding、索引构建、启用、失败重试状态。API 契约应覆盖模板发布、版本回滚、知识文档导入、EmbeddingJob 查询/重试、向量索引启停和检索测试。

### 6. WebSocket 通知缺少 REST 补拉和已读接口的可编码契约

- 问题描述：设计已经明确通知服务、WebSocket 握手、topic、落表、投递、断线补拉和已读状态，但没有给出通知列表、按游标补拉、标记已读、批量已读、未读数查询等 REST 接口 DTO。前端 `notificationStore` 需要依赖这些接口恢复断线期间消息和维护未读数，当前只知道“通知列表和已读接口走 REST”，无法直接编码。
- 所在位置：`a_v4_design_v1.md` 的“WebSocket 通知设计”“API 契约类别”“前端结构设计”。
- 严重程度：一般。
- 改进建议：补充通知 REST API 契约，例如 `GET /api/notifications?afterEventId=&unreadOnly=`、`POST /api/notifications/{id}/read`、`POST /api/notifications/read-batch`、`GET /api/notifications/unread-count`。明确响应字段、游标语义、目标用户/角色广播展开规则、已读幂等和权限校验。

### 7. 微服务部署蓝图列出了组件和配置，但缺少服务发现/注册策略的明确选择

- 问题描述：设计要求所有服务独立部署，并给出 Docker Compose 服务清单、端口、网关 routes 和 Feign/base-url 配置，但没有明确是否使用注册中心、静态服务名、Spring Cloud Gateway 静态路由或服务发现路由。对于微服务教学实现，这会影响网关路由、Feign 配置、本地 Docker Compose、单服务调试和健康检查聚合方式。文档目前只说 base-url 可配置，尚不足以形成一致工程模板。
- 所在位置：`a_v4_design_v1.md` 的“微服务工程蓝图与部署设计”“网关 routes 与 Feign 配置”“启动与健康检查”。
- 严重程度：一般。
- 改进建议：明确默认采用的服务发现策略。若使用静态配置，应给出 `application.yml` routes 和 Feign base-url 示例；若使用 Nacos/Eureka/Consul，应列入依赖、启动组件、服务名和 profile。考虑教学复杂度，建议默认 Docker Compose 服务名 + 静态 routes/base-url，并把注册中心作为可选扩展。

### 8. 费用/发票/日结设计缺少“日结锁定后”的业务约束细节

- 问题描述：设计已覆盖支付、退款、发票、补打/重打、作废和日结，但仅在发票作废错误码中出现 `SETTLEMENT_LOCKED`，没有系统说明日结生成后哪些操作被限制、退款和发票作废如何处理、补打是否允许、跨日退款如何归属新的日结，以及日结差异项如何形成。收费员端和 `billing-service` 在实现真实状态约束时仍需补充规则。
- 所在位置：`a_v4_design_v1.md` 的“收费、发票和日结闭环”“核心 DTO 表”“核心状态机”“错误处理策略”。
- 严重程度：一般。
- 改进建议：补充日结业务规则表，说明日结前/后允许的支付、退款、发票补打、发票作废、差异调整和导出操作；定义跨日退款进入退款发生日的日结或生成调整项；在 `SettlementRecord` 中补充锁定、重算、作废或差异确认状态。

### 9. 管理端基础资料与权限协作边界仍有实现歧义

- 问题描述：设计将角色/权限放在 `auth-service`，员工业务档案放在 `catalog-service`，并说明员工与角色绑定通过两服务协作完成；但缺少账号创建、员工档案创建、账号员工绑定、角色授予、岗位变更、停用员工、停用账号之间的接口顺序和一致性处理。管理端如果要维护医生、检查医生、检验医生、药房人员、收费员和管理员账号，会遇到跨服务写入边界不清的问题。
- 所在位置：`a_v4_design_v1.md` 的“认证授权与文档”“身份与基础资料”“API 契约类别”“前端结构设计”。
- 严重程度：一般。
- 改进建议：补充员工/账号协作用例。明确由哪个服务提供管理端编排接口，或由前端按顺序调用两个服务；定义失败补偿、员工停用对登录账号和排班/号源的影响、角色变更后的 token 刷新和权限缓存失效规则。

## 总体改进优先级

优先修复严重问题 1 至 4，因为它们直接影响微服务联调闭环、前后端接口并行开发和跨服务一致性。随后补齐 Prompt/RAG、通知、部署发现策略、日结锁定和管理端账号协作等一般问题，以提升文档对编码实现、演示部署和异常场景处理的指导能力。
