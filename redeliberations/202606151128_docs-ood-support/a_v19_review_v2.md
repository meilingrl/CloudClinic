# OOD 设计方案审查报告（v19）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 当前方案中的类型形态选择与 Spring Boot 3 / Java 生态可实现方式匹配。设计把 `UserAccount`、`PatientProfile`、`VisitCase`、`Prescription`、`ChargeBill`、`MedicalRecord`、`CaseArchive` 等建模为实体或聚合根，把状态机、策略和跨服务协作规则拆为枚举、值对象、接口和应用服务，能够落到 Java class、interface、enum、record/value object、JPA entity 和 Spring service 等常规类型形态。

**[通过]** 服务间共享对象只传递业务 id、快照和事件，不共享 JPA 实体，规避了跨服务实体继承、跨库聚合和 ORM 关系穿透带来的类型系统与持久化不可行问题。

**[通过]** 设计中的策略接口，如 `VisitCaseCreationPolicy`、`TreatmentOrderStatusPolicy`、`MedicalOrderStatusPolicy`、`AiScenarioService`，符合 Java 单继承、多接口实现的能力边界；未要求多继承、运行时修改类型结构或其他超出 Java 类型系统能力的机制。

**[通过]** AI 场景、事件信封、状态枚举、DTO、读模型和领域事件的协作模式可由 Spring MVC Controller、Application Service、Repository、Event Adapter、Feign Client、消息消费者和 JPA Repository 实现。

**[轻微]** 文档中部分状态名和 DTO 字段数量较多，后续详细设计阶段需要为每个服务单独落状态枚举与 DTO 包，避免在实现时形成跨服务共享“大枚举包”或共享 DTO jar。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的能力均有 Spring / Java 常用生态覆盖。REST API 可由 Spring MVC 提供，持久化可由 Spring Data JPA + MySQL 提供，健康检查可由 Spring Boot Actuator 的 health endpoint 提供，服务间同步调用可由 Spring Cloud OpenFeign 或 RestClient/WebClient 封装，事件分发可由 RabbitMQ 或 HTTP poller + Outbox/Inbox 实现。

**[通过]** Spring AI 相关假设合理。Spring AI 官方参考中 `ChatClient` 支持同步与 streaming 编程模型，且覆盖 Prompt、ChatModel、Embedding model、VectorStore、RAG 与结构化输出相关能力；设计把这些能力集中在 `ai-service` 内部适配层，业务服务只依赖场景 API，是可实现的。

**[通过]** Knife4j / Swagger3、JWT、Vue 3、Pinia、Axios、Element Plus、Vite、Nginx、Docker Compose、Redis、RabbitMQ、MinIO 或本地文件服务均属于常见教学项目生态选项。设计没有强制要求生产级服务发现、多副本高可用、mTLS 或真实医疗外部系统集成。

**[通过]** P0 允许 mock-ai、模拟向量索引、本地文件服务和 HTTP outbox-poller，但仍保留 API、状态机、事件副作用、Outbox/Inbox 和独立微服务边界；这与教学环境的生态覆盖能力匹配，也没有把完整交付必做能力降级为 API 桩。

**[轻微]** 文档同时允许 RabbitMQ 与 HTTP poller 两种事件传输方式。后续工程模板应固定默认 starter、配置项和本地脚本，否则学生小组可能在联调时因消息传输实现差异产生重复适配工作。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring Boot 能力匹配。统一响应结构、全局异常处理、HTTP 状态码、业务错误码、`traceId`、可重试标识、`requiredAction` 和跨服务错误透传均可通过 ControllerAdvice、异常层次和响应 DTO 实现。

**[通过]** 并发与一致性方案可行。设计使用幂等键、数据库唯一约束、乐观锁版本号、状态条件更新、Outbox/Inbox、事件版本、重试和死信来处理跨服务最终一致性，不要求分布式事务或跨库 JPA 事务。

**[通过]** 资源管理方案可行。SSE / WebSocket 长连接、AI 流式会话、文件/影像附件、MinIO 或本地文件服务、Actuator health、Nginx 代理缓冲关闭等均有成熟 Spring Boot 与前端生态实现路径。

**[通过]** 模块/包结构设计符合 Spring Boot 微服务项目组织方式。每个服务独立 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter，独立 schema、独立 migration 和独立 API 文档，能够以多 Maven/Gradle 子工程或多仓库目录落地。

**[通过]** 本轮对微服务落地形态的修订可行：P0、最终交付和最终验收均要求核心服务独立进程、独立健康检查、独立 API/Knife4j、独立 schema 和独立 service token audience；单进程 debug profile 只作为本地调试，不进入验收口径。

### 4. 设计一致性

**[通过]** 本轮设计已修正上一轮最关键的口径冲突。P0 不再允许多个业务服务合并为同进程最终交付，改为“微服务最小独立部署清单”，并明确合并运行只能是本地开发调试 profile。

**[通过]** P0 最小验收事件清单与最短演示路径已统一。设计明确医技链路和处置链路都必须进入 P0 最短验收：至少一个检查或检验医嘱完成医技任务，同时一个处置医嘱完成处置任务，并都经历收费单创建、模拟支付、支付事实消费、任务创建、任务完成和事件断言。

**[通过]** 完整交付必做能力没有被 P0 冒烟脚本削弱。Prompt 模板列表/发布、知识文档导入或模拟索引、RAG 检索测试、AI 排班草案生成与正式排班应用、WebSocket/REST 通知、AI 流式能力、影像 AI、退款、发票、日结、病案归档和死信入口均被列为完整交付或 P0 可运行路径要求。

**[通过]** 事件目录覆盖矩阵、关键事件表、状态机/API 副作用和最小验收脚本之间的主要事件名称保持一致。`RefundSucceededEvent` 被明确排除在 P0 最短冒烟事件清单之外，但仍保留为医嘱链路最小依赖事件和完整交付必做事件，消除了 P0 口径不一致。

**[通过]** 版本标识一致。文件标题为 v19，末尾保留“修订说明（v19）”，并说明已从 v18 调整到 v19。

**[轻微]** 修订说明从 v5 开始保留大量历史轮次，归档价值较高，但后续正式交付版可考虑把历史修订移入附录或单独 changelog，以减少架构正文阅读负担。

### 5. 设计质量

**[通过]** 职责划分总体遵循单一职责原则。认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历病案、AI、通知、运维和网关职责边界清晰，数据所有权和服务依赖方向明确。

**[通过]** 抽象层次适合架构级 OOD。方案没有停留在概念性模块列表，而是补足了服务边界、领域对象、状态机、事件契约、API 最小字段、读模型、部署拓扑和验收脚本；同时没有要求具体 Java 字段、方法签名或 SQL 细节，符合架构级设计定位。

**[通过]** 设计便于后续详细设计和编码。每个服务有明确事实源、API 前缀、事件生产/消费关系、幂等键、失败处理、读模型副作用和归档规则，能够拆分给不同小组并行实现。

**[通过]** 设计便于测试。P0、P1、P2 的验收档位明确；最小验收脚本覆盖独立服务健康检查、网关文档聚合、登录鉴权、挂号候诊、医技、处置、处方、发药、AI 流式、通知、Prompt/RAG、AI 排班、病案检查和死信查询。服务边界通过 REST/Feign、事件和 service token 隔离，也便于 mock 与契约测试。

**[轻微]** 微服务数量对教学项目仍然偏多，虽然本轮已通过 P0 独立部署清单解决需求冲突，但实施阶段应提供统一脚手架、公共依赖版本、Compose 模板、种子数据和端到端验收脚本，降低实现偏差。
