# OOD 设计方案审查报告（v4）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、策略接口、适配器和运行时组件均可用 Java / Spring Boot 3 的 class、interface、enum、配置对象与组件模型表达。`MedicalOrderStatusPolicy`、`AiScenarioService`、`SpringAiGateway` 等接口化边界符合 Java 单继承、多接口实现的能力范围，且没有提出需要语言层面无法支持的多继承或动态类型能力。

**[通过]** 设计将 JPA 实体限定在服务内，跨服务仅传递 DTO、id、快照和事件 payload，避免了跨服务共享实体导致的类型耦合。`CaseArchiveMaterial`、`ScheduleConflict`、`AiStreamFragment` 等可作为 embeddable/value object 或普通持久化结构实现。

**[轻微]** 事件信封、统一响应和分页结构可以在后续详细设计中抽取泛型 DTO，例如 `Result<T>`、`PageResult<T>`、`DomainEvent<TPayload>`，以减少重复定义；该问题不影响当前架构级 OOD 可行性。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、OpenFeign/REST client、JWT、Knife4j、MySQL、RabbitMQ 或 Outbox 轮询、Redis、MinIO、本地文件服务、Vue 3、Vite、Pinia、Axios、Element Plus 均属于 Java/Spring/Vue 常用生态能力覆盖范围。

**[通过]** AI 集成统一收敛到 `ai-service` 内的 Spring AI，覆盖 ChatClient/ChatModel、EmbeddingModel、VectorStore、Prompt 模板、RAG 和 streaming API；业务服务避免裸 HTTP 直连模型，符合需求约束和 Spring 生态实践。

**[通过]** SSE 用于 AI 流式响应、WebSocket 用于通知、Outbox/Inbox 用于事件可靠性、Feign/base-url 配置用于服务间同步调用，均可由 Spring 生态直接或以常规组件实现。

### 3. 语言特性可行性

**[通过]** 错误处理采用 HTTP 状态码、统一错误码、全局异常处理、业务状态冲突和 AI 降级分类，符合 Spring MVC 异常处理模型。跨服务失败不回滚上游本地事务，而通过事件重试、死信和管理端重放处理，符合微服务最终一致性实现方式。

**[通过]** 并发设计使用数据库唯一约束、乐观锁版本号、状态条件更新、事件版本和幂等键，适合 Spring Data JPA + MySQL 实现。号源扣减、支付、发药、日结、排班应用等高冲突点均有明确并发约束。

**[通过]** SSE sequence、lastEventId、片段补拉、WebSocket 心跳与补拉、Outbox/Inbox 后台任务等异步能力均可用 Spring Web、调度任务、消息队列和数据库表实现，不依赖不可行的语言特性。

### 4. 设计一致性

**[通过]** 设计明确以微服务作为实际落地架构，而不是模块化单体或未来拆分说明。服务边界、数据归属、独立 schema、网关路由、Knife4j 聚合、服务间鉴权、Feign/base-url、Docker Compose 服务清单、本地联调和健康检查均形成闭环。

**[通过]** REST/OpenFeign 与事件协作边界清晰：同步调用用于即时查询和短链路校验，跨服务状态推进通过事件、Outbox/Inbox、幂等键、Saga 和补偿完成。支付、医技、处置、处方、药房、病案归档等跨服务流程均有事实源和消费方说明。

**[通过]** 扩展功能已作为必做能力纳入服务设计：WebSocket 通知、AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板、病案归档均有对应服务、核心抽象、接口类别或行为契约支撑。

**[通过]** v4 设计补齐了最小可编码 API 契约、核心状态机、事件契约、AI 流式场景绑定、病案归档资料清单和微服务工程蓝图，足以指导后续详细设计与实现，不再停留在概念说明层面。

### 5. 设计质量

**[通过]** 职责划分总体符合单一职责原则。`auth-service` 管认证授权，`catalog-service` 管主数据和排班事实，`outpatient-service` 管门诊医嘱事实源，`billing-service` 管收费事实，`ai-service` 管 Spring AI 能力，`notification-service` 管通知投递，事实源竞争被有效约束。

**[通过]** 抽象层次适合架构级 OOD。设计没有陷入完整字段/方法签名细节，但提供了足够的聚合、状态、事件、DTO 和部署约束，可支撑当前 requirement.md 与 todo1.md 的范围变化。

**[通过]** 可测试性较好。服务边界、场景化 AI 接口、Spring AI mock profile、Outbox/Inbox、读模型、状态机和接口幂等约束使单服务测试、契约测试、事件消费测试和端到端演示测试具备明确切入点。

**[轻微]** 后续详细设计可进一步补充契约测试清单和关键 E2E 场景脚本，例如挂号支付、医嘱支付到医技任务、处方支付到发药、病案归档阻断与解阻断、AI 流式断线补拉；该建议不阻塞当前 OOD 通过。
