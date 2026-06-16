# OOD 设计方案审查报告（v11）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、策略接口、适配器、读模型和枚举边界可由 Java / Spring Boot 3 常规类型系统表达；单继承、多接口实现、Spring Bean 注入、JPA 实体、DTO、事件对象和状态枚举均在语言与框架能力范围内。

**[通过]** `AiScenarioService`、`MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`VisitCaseCreationPolicy`、`SpringAiGateway` 等抽象以 interface / adapter / policy 表达协作契约，未要求 Java 不支持的多继承或不现实泛型结构。

**[通过]** `MedicalRecordStatus`、任务状态、退药子状态、Outbox/Inbox 状态、Prompt/RAG 状态等枚举口径能够以 Java enum 或持久化状态字段实现；状态字段来源在归档映射中已与事实源对象对应。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Cloud Gateway、OpenFeign/REST client、JWT、Knife4j、MySQL、RabbitMQ 或数据库 Outbox 轮询、WebSocket、SSE、Vue 3、Pinia、Axios、Element Plus 等能力均属于常见生态覆盖范围。

**[通过]** AI 能力统一收敛在 `ai-service`，通过 Spring AI 封装 `ChatClient`、`ChatModel`、`EmbeddingModel`、`VectorStore`、Prompt、RAG 和 streaming，业务服务只依赖场景化 REST/Feign API；未出现业务服务裸 HTTP 直连模型作为主路径的问题。

**[通过]** 文件/影像附件、缩略图、overlay JSON、向量索引元数据、流式片段、通知补拉、API 文档聚合、服务健康检查和 Docker Compose 联调均有可落地的标准库或常用组件支撑。

### 3. 语言特性可行性

**[通过]** 错误处理策略将参数错误、权限错误、状态冲突、跨服务不可用、AI 降级、事件死信和收费异常分层表达，可通过 Spring `@ControllerAdvice`、统一响应结构、异常类型和错误码实现。

**[通过]** 并发设计使用数据库唯一约束、乐观锁版本号、状态条件更新、幂等键、Outbox/Inbox、事件版本和死信重放，符合 Java / Spring / MySQL / 消息队列项目的常规实现方式。

**[通过]** SSE 流式输出、WebSocket 通知、Feign service token 拦截器、JWT 校验、Docker Compose 服务名路由、Flyway/Liquibase migration 和 actuator 健康检查均可在 Spring Boot 3 微服务工程中实现。

### 4. 设计一致性

**[通过]** 方案明确微服务是实际运行架构，服务边界、数据所有权、服务间依赖方向、网关入口、Knife4j 聚合、JWT 和服务间鉴权、部署联调方式均形成闭环，不再将模块化单体作为主架构或未来拆分说明。

**[通过]** REST/OpenFeign 与事件协作边界清晰：同步调用用于即时查询和短链路校验，跨服务状态推进通过领域事件、Outbox/Inbox、幂等键、Saga 和补偿完成。支付、退款、处方支付派生事件、医技/处置/药房任务创建均有唯一事实源和防重复策略。

**[通过]** 当前 requirement.md 和 todo1.md 中的必做能力均已纳入服务设计，包括 WebSocket 通知、SSE/AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板、病案归档、Spring AI 统一封装和前后端分离部署。

**[通过]** v11 已补齐上一轮关键缺口：门诊就诊与诊断详情 API、AI 调用记录列表/详情、AI 排班草案查询/取消/恢复、Prompt/RAG 管理查询与启停、病案归档状态来源字段映射。病案归档资料来源策略与核心查询 API、状态机、服务事实源之间没有发现阻塞性矛盾。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则：认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历病案、AI、通知和网关各自拥有明确数据与行为边界。

**[通过]** 抽象层次符合架构级 OOD 要求：设计给出服务、聚合、状态机、事件、API 契约、鉴权、部署、联调和可靠性边界，足以指导后续详细设计和编码；未要求完整字段和方法签名。

**[通过]** 可测试性较好。服务间 API、事件 payload、幂等键、状态机、副作用、错误码、读模型、mock AI profile、最小验收脚本和健康检查均可拆分为单元测试、契约测试、集成测试和端到端演示脚本。
