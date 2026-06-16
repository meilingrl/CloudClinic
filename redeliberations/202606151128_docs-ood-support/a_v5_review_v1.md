# OOD 设计方案审查报告（v5）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、策略接口、运行时基础设施组件和事件 DTO 均可用 Java 17/Spring Boot 3 常规类型系统表达。`TreatmentOrderStatusPolicy`、`MedicalOrderStatusPolicy`、`AiScenarioService` 等抽象采用 interface，符合 Java 单继承、多接口实现的约束，也便于通过 Spring Bean 注入不同场景实现。

**[通过]** 设计对角色、状态和业务类型使用状态枚举或实体配置的区分合理。固定状态如 `AiStreamSession`、`SettlementRecord`、`TreatmentExecutionTask` 可用 enum 表达；教学项目需管理端维护的角色、权限点、目录和 Prompt 模板采用实体表达，符合可配置业务数据的实现需求。

**[通过]** 跨服务事件信封、请求 DTO、响应 DTO、分页结构、SSE fragment、通知游标和 Outbox/Inbox 记录均可用普通 class/record、JPA Entity、Embeddable 值对象和 Jackson 序列化实现。设计未要求 Java 类型系统不支持的多重继承、动态类型注入或不可表达泛型协变关系。

### 2. 标准库与生态覆盖

**[通过]** 设计选用的 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Cloud Gateway、OpenFeign/REST client、Spring Security/JWT、Actuator、Knife4j、MySQL、Redis、RabbitMQ 或 Outbox 轮询、MinIO/本地文件服务、Vue 3、Pinia、Axios、Element Plus 等能力均属于 Java/Spring 与前端常见生态覆盖范围。

**[通过]** AI 集成统一收敛到 `ai-service` 的 Spring AI 适配边界，使用 `ChatClient`、`ChatModel`、`EmbeddingModel`、`VectorStore` 和 streaming API 的假设合理。业务服务仅调用场景化 REST/Feign API，避免裸 HTTP 直连模型，满足当前需求对 Spring AI 统一封装的约束。

**[通过]** SSE 用于 AI 流式输出、WebSocket 用于业务通知、Outbox/Inbox 用于最终一致性、Knife4j 用于多服务 API 文档、Docker Compose 服务名与静态 routes 用于教学联调，这些生态选择可以支撑微服务落地，不依赖超出项目技术范围的特殊运行时。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring MVC/Spring Boot 的异常映射机制匹配。参数错误、权限错误、状态冲突、下游不可用、AI 降级、异步事件失败和日结锁定后的业务约束均可通过统一异常、错误码 DTO、事务边界和事件重试状态实现。

**[通过]** 并发设计使用数据库唯一约束、乐观锁版本号、状态条件更新、幂等键、事件版本和 Inbox 去重，符合 Java/Spring 事务与关系数据库并发控制模型。设计未依赖 JVM 内存锁解决跨服务一致性，适合微服务部署。

**[通过]** SSE sequence、`Last-Event-ID` 补拉、取消终态、完成终态、错误事件、WebSocket 断线补拉和通知已读幂等均有明确行为契约，可用 Spring MVC SSE、WebSocket/STOMP 或原生 WebSocket 适配实现。

**[通过]** 模块/包结构按 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，符合 Spring Boot 项目组织方式。每个服务独立 schema、独立文档和独立部署，也符合微服务工程组织约束。

### 4. 设计一致性

**[通过]** 设计明确以微服务作为实际落地架构，而非模块化单体或未来拆分说明。服务边界、数据归属、网关入口、REST/OpenFeign 同步调用、异步事件、Outbox/Inbox、Saga 补偿、JWT/service token、Knife4j、Docker Compose、服务发现与本地联调均按微服务展开。

**[通过]** 支付事实源、处方派生支付事件和药房建单路径已闭合。`PaymentSucceededEvent` 只能由 `billing-service` 产生；`PrescriptionPaidEvent` 若保留则由 `prescription-service` 消费支付事实后派生；`pharmacy-service` 采用单一推荐事件源并使用 `prescriptionId + paymentRecordId` 防重复建单，消除了双源触发风险。

**[通过]** 处置执行链路具备独立状态机和事件契约。`TreatmentOrder`、`TreatmentExecutionTask`、`TreatmentExecutionRecord` 分别归属门诊事实源、处置执行任务和执行事实；支付成功创建任务、退款取消、执行中转人工、已执行后财务调整、幂等键和补偿动作均形成闭环。

**[通过]** AI 流式响应 API 覆盖会话创建、SSE 事件、取消、状态查询、片段补拉和最终结果查询，并定义了 sequence、`Last-Event-ID`、终态、错误和幂等语义，能够支撑前后端并行开发。

**[通过]** Prompt 模板、RAG、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板和病案归档均作为必做能力纳入服务设计，并分别落到服务归属、核心抽象、状态机、API 契约或事件协作中。

**[通过]** 管理端基础资料与账号权限边界清晰。员工业务档案由 `catalog-service` 拥有，账号、角色和权限由 `auth-service` 拥有；员工创建、账号绑定失败补偿、员工停用、排班影响、角色变更后的 token/权限缓存失效均有可实现协作规则。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则。支付、处方、药房、医技、处置、AI、通知、病案、目录和身份均有独立事实源，跨服务协作通过事件和读模型完成，避免一个服务吞并全部门诊流程。

**[通过]** 抽象层次适合架构级 OOD。设计未陷入完整字段/方法签名细节，但关键服务边界、状态机、事件、API 最小字段、角色、幂等、副作用和部署联调约束足以指导后续详细设计和实现。

**[通过]** 设计便于测试。业务服务依赖场景化 AI API、目录 API、支付事件和通知事件，均可通过 mock client、Outbox/Inbox 测试、状态机单元测试和契约测试隔离验证。`ai-service` 的 mock profile 和模拟流式适配器也能支撑教学环境无真实模型时的稳定演示。

**[轻微]** API 表已经达到可编码粒度，但后续详细设计阶段仍建议为高风险接口补充 OpenAPI 示例、错误响应示例和事件 payload JSON 示例，以降低多小组并行实现时的理解偏差。该项属于详细设计增强，不影响当前架构级 OOD 通过。

**[轻微]** 设计允许 RabbitMQ 或教学版 Outbox poller 两种事件传输方式。后续实现计划中建议固定默认消息模式和本地重放工具入口，避免开发阶段环境差异导致联调成本上升。该项不阻塞架构可行性。
