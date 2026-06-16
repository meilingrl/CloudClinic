# OOD 设计方案审查报告（v12）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的核心抽象以 Spring Boot 3 / Java 生态常见的 entity、value object、service interface、policy interface、adapter、DTO、enum 状态字段和事件对象表达，类型形态与 Java 类型系统、Spring 分层和 JPA 建模能力匹配。单继承限制未被违反，策略类与场景能力使用 interface 承载多实现，适合通过 Spring Bean 注入、Feign client、事件 handler 和 mock adapter 进行替换。

**[通过]** 微服务间明确禁止共享 JPA 实体，只通过 id、快照、DTO 和事件 payload 协作，避免了跨服务实体继承、跨库聚合根复用或强耦合泛型模型导致的类型不可行问题。

**[通过]** 状态机已补充唯一状态枚举表，并区分 `Registration.status`、`QueueTicket.status`、`Prescription.status`、`DispenseRecord.status`、`dispenseReturnStatus`、`PharmacyReturnRecord.status`、`MedicalRecord.status` 和 `CaseArchive.status`，可直接映射为 Java enum 或受控字典字段。归档映射也按真实状态字段表达，解决了跨对象状态混写的主要风险。

**[通过]** AI 相关抽象将 `AiScenarioService`、`SpringAiGateway`、`RagRetrievalService`、`PromptTemplateVersion`、`AiStreamSession`、`AiStreamFragment` 等分层区分，业务服务只依赖稳定的场景接口或 REST/Feign DTO，不需要直接依赖 Spring AI 底层 `ChatClient`、`EmbeddingModel` 或 `VectorStore` 类型，类型边界可实现。

**[轻微]** 个别响应字段名称在架构文档中仍是概念级表达，例如部分 `status`、`currentStatus`、`generationStatus` 的组合关系需要在详细设计中统一 DTO 命名和枚举序列化格式；但这属于实现规格细化，不影响架构级类型可行性。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的能力均有 Spring / Java 常用生态支撑：Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Spring Cloud Gateway、OpenFeign、JWT、Knife4j、Actuator、RabbitMQ 或数据库 Outbox 轮询、Docker Compose、SSE、WebSocket、Redis/MinIO/向量库可选组件均属于成熟可落地技术组合。

**[通过]** 事件可靠性、幂等、Outbox/Inbox、死信重放、HTTP poller 与 RabbitMQ 替代路径、服务间 token、Feign 拦截器和网关路由均给出了默认实现方向，未假设 Java 标准库或 Spring 生态无法提供的能力。

**[通过]** AI 集成统一通过 Spring AI 封装 Prompt、ChatModel/ChatClient、Embedding、VectorStore、RAG 与 streaming，且提供 mock profile 和模拟流式 adapter，满足需求中“业务层避免裸 HTTP API 直连模型”的约束。业务服务通过 `ai-service` 场景接口调用，技术生态覆盖充分。

**[通过]** 前端要求的 Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia、SSE、WebSocket、Nginx 代理和状态补拉均属于常规生态能力，设计给出的 stores、路由、代理、通知和 AI 流式恢复方案可实现。

**[轻微]** 向量库、对象存储和消息中间件保留了多种教学环境选择，详细实现时需要在工程模板中固定默认 starter、配置项和 profile；但文档已给出 Docker Compose 默认边界，不构成阻塞。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring MVC / Java 异常处理模型兼容：统一 `Result`、全局异常处理、HTTP 400/401/403/409/503、业务错误码、下游错误透传、权限版本冲突和前端 Axios/路由守卫状态机均能用现有框架实现。

**[通过]** 并发与一致性设计可由数据库唯一约束、乐观锁版本号、状态条件更新、Outbox 同事务提交、Inbox 去重、事件版本跳过和重试/死信机制实现。设计未要求跨服务分布式事务，符合微服务落地和 Spring/JPA 事务边界。

**[通过]** SSE 和 WebSocket 流式处理采用 `AiStreamSession`、`AiStreamFragment`、sequence、Last-Event-ID、final/error/cancelled/done 事件模型，可由 Spring MVC SSE、WebFlux 或 Spring 支持的异步响应能力实现。取消、补拉、最终结果查询和降级也有清晰状态边界。

**[通过]** 资源管理边界合理：大文件影像不进入病案表，归档保存附件快照引用；AI 原始响应、Prompt、RAG refs 和 rawTextRef 通过引用/脱敏访问；WebSocket session 明确为运行时状态，不作为业务事实。

**[通过]** 模块/包结构采用每个服务 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，符合 Spring Boot 项目组织方式。`ai-service` 进一步拆分 Scenario、Prompt、RAG、Model Adapter、Streaming、Record、Mock 子模块，职责边界可实现。

**[轻微]** 文档将 SSE 实现留给 Spring MVC/Spring AI streaming 适配，详细编码阶段需要选择 MVC `SseEmitter`、WebFlux `Flux<ServerSentEvent<?>>` 或统一响应库之一，避免同一服务内混用风格；该选择不影响架构级可行性。

### 4. 设计一致性

**[通过]** 当前方案已明确“微服务是实际运行架构”，服务清单、独立 schema、网关 routes、Feign/base-url、service token、Docker Compose 端口、健康检查、Knife4j 聚合、Outbox/Inbox、消息 topic 和最小验收脚本均按微服务落地编排，不再是模块化单体或未来拆分说明。

**[通过]** 服务边界和数据归属清晰：`auth-service`、`catalog-service`、`patient-service`、`registration-service`、`outpatient-service`、`medical-tech-service`、`treatment-service`、`prescription-service`、`billing-service`、`pharmacy-service`、`medical-record-service`、`ai-service`、`notification-service` 均有事实源、读模型和协作边界。跨服务禁止 join 和直接写表，历史快照规则明确。

**[通过]** REST/OpenFeign 与事件协作边界基本闭合：同步调用用于登录、目录查询、短链路校验、AI 会话创建和工作台查询；跨服务状态推进使用事件、Outbox/Inbox、Saga 和补偿。挂号费用默认同步创建并返回 `chargeBillId`，`RegistrationCreatedEvent` 不再由 `billing-service` 消费创建挂号费用，消除了上一轮的默认路径矛盾。

**[通过]** 事件目录、状态机、API 副作用和关键事件表已形成一致的跨服务契约。新增的 `ChargeBillCancelledEvent`、`RefundRejectedEvent`、`PrescriptionWithdrawnEvent`、`PrescriptionRefundCompletedEvent`、`DispenseCancelledEvent` 等均出现在事件目录、状态/Saga/API 和关键事件表中；诊断、处方、处置等服务内读模型刷新已改为 `Local...Event`，跨服务事件与本地事件边界清楚。

**[通过]** 处方异常分支闭环明确：未支付撤回、未支付收费单取消、已支付未发药退款、药房未发药取消、处方退款完成、已发药退药均有 producer、consumer、状态流转、幂等键、病案影响和事件契约，足以指导实现。

**[通过]** AI 排班流式生成与草案持久化顺序已闭合：`catalog-service` 先创建 `ScheduleSuggestionDraft(GENERATING)`，再以 `draftId` 创建流式会话；final 通过 `AiStreamCompletedEvent` 或非流式结果幂等解析为明细，并覆盖重复 final、取消、降级、解析失败、重试、查询和应用。

**[通过]** 影像 AI 分析双模式契约已统一：非流式返回完整 finding 和 overlay；流式返回 `analysisId/sessionId/sseUrl`，overlay 只在 final payload 产生并由 `medical-tech-service` 写入 `ImageAiAnalysisRecord`，同时定义了 overlay schema、坐标系、解析失败降级和复核前置状态。

**[通过]** 网关鉴权到下游授权失败传播得到补充：JWT claims、permissionsVersion、角色切换、旧 token、网关与业务服务拒绝、服务间 scope 错误、统一错误结构、Axios 拦截器和 Router 守卫处理均有方向，满足多角色工作台和微服务授权传播要求。

**[轻微]** `RegistrationCancelledEvent` 的消费者仍包含 `billing-service`，但设计同时规定挂号费用由同步创建且退款事实由 `billing-service` 产生。详细设计中应明确该事件只用于退号状态/退款申请协作或读模型刷新，不能再次创建或重复取消费用。现有文本已有足够约束，不构成一般问题。

### 5. 设计质量

**[通过]** 设计覆盖了当前需求和 todo 范围变化：WebSocket 通知、AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板、病案归档、AI 初步报告、退药/退款、权限与部署联调均作为必做能力进入服务设计、状态、API 或事件契约。

**[通过]** 职责划分符合单一职责原则。AI 能力由 `ai-service` 统一封装，通知由 `notification-service` 落表与推送，支付/退款/发票/日结事实由 `billing-service` 唯一产生，执行侧服务不反向修改门诊医嘱事实，病案归档通过实时校验和读模型组合资料，避免事实源混乱。

**[通过]** 抽象层次适合架构级 OOD：文档没有陷入完整字段/方法签名，但对关键资源给出了最小 DTO、角色、幂等、事件副作用、状态和错误码，已经足以指导后续详细设计和前后端并行实现。

**[通过]** 可测试性良好。服务间边界基于 REST/Feign DTO、事件 handler、Outbox/Inbox、场景化 AI interface 和 mock profile，可分别进行单元测试、契约测试、事件重放测试、幂等测试、权限失败测试、AI 降级测试和端到端验收脚本测试。

**[通过]** 部署联调质量较高。Docker Compose 服务清单、端口、schema 命名、migration 目录、消息命名、Vite/Nginx 代理、Knife4j 文档聚合、健康检查、种子数据加载顺序和最小验收脚本均具备落地指导价值。

**[轻微]** 设计体量较大，详细设计阶段建议按“挂号收费主链路、医嘱收费执行链路、处方药房链路、AI/RAG/流式链路、病案归档链路、基础资料与权限链路”拆分实现规格和契约测试清单，降低学生团队并行实现时的遗漏风险。
