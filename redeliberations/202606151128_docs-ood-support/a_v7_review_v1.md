# OOD 设计方案审查报告（v7）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、策略接口、适配器、运行时注册组件和事件对象均可用 Java / Spring Boot 3 常规类型形态表达。`VisitCaseCreationPolicy`、`MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`AiScenarioService` 等接口抽象与 Java 单继承、多接口实现模型兼容，适合后续用 Spring Bean 注入具体策略。

**[通过]** `AiScene`、状态枚举、业务类型、风险等级、事件类型等均可使用 enum 表达；`RoleDefinition`、`PermissionDefinition` 等需要管理端维护的概念被设计为实体而非 enum，符合动态配置需求。

**[通过]** 设计没有要求 Java 类型系统不支持的多重实现继承、结构类型、宏能力或运行期动态类型拼装。跨服务共享对象被限定为 DTO、业务 id、快照和事件信封，不共享 JPA 实体，避免了类型边界和持久化模型耦合。

### 2. 标准库与生态覆盖

**[通过]** 微服务落地依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Spring Cloud Gateway、OpenFeign、JWT、Knife4j、WebSocket/SSE、RabbitMQ 或 Outbox 轮询、Docker Compose 等均属于 Java / Spring 常用生态覆盖范围，设计假设合理。

**[通过]** AI 集成统一收敛到 `ai-service` 内部的 Spring AI `ChatClient`、`ChatModel`、`EmbeddingModel`、`VectorStore`、Prompt、RAG 和 streaming 适配边界，业务服务只通过场景接口或 REST/Feign 调用 AI 能力，满足需求中避免业务层裸 HTTP 直连模型的约束。

**[通过]** SSE 流式响应、WebSocket 通知、REST 补拉、Outbox/Inbox、幂等记录、服务间短期 JWT、Knife4j 分服务文档和网关聚合均可用现有生态实现；设计同时给出了 RabbitMQ 与教学版 HTTP poller 两种事件传输方式，降低了教学环境落地风险。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring MVC 异常映射、统一响应结构、HTTP 状态码和业务错误码兼容。AI 降级、跨服务不可用、状态冲突、事件失败、退款失败和日结失败均被区分处理，未假设跨服务分布式事务。

**[通过]** 并发设计使用数据库唯一约束、乐观锁、状态条件更新、Outbox/Inbox、事件版本和幂等键，符合 Java / Spring 服务端常规并发模型。SSE 片段 sequence、WebSocket 会话运行时注册和通知补拉也具备可实现路径。

**[通过]** 资源管理方案清晰区分运行时连接状态与业务事实：WebSocket session 不作为业务真相，SSE 片段和最终结果持久化在 `AiStreamSession` / `AiStreamFragment` / `AiInteractionRecord` 中，断线补拉和取消语义可实现。

**[通过]** 模块与包结构按 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，并为 `ai-service` 拆分 Scenario、Prompt、RAG、Model Adapter、Streaming、Record、Mock 子模块，符合 Spring Boot 项目组织方式。

### 4. 设计一致性

**[通过]** 设计明确以微服务作为实际落地架构，而不是模块化单体或未来拆分说明。服务总览、数据所有权、服务间依赖方向、网关 routes、Feign/base-url、独立 schema、Docker Compose 服务清单和最小验收脚本足以指导微服务实现和联调。

**[通过]** 服务边界和数据归属明确：`billing-service` 是支付、退款、发票、日结、差异调整和导出事实源；`outpatient-service` 是检查、检验、处置订单事实源；`medical-tech-service`、`treatment-service`、`pharmacy-service` 是执行侧事实源；`ai-service` 只保存 AI 调用和模型能力，不主动写业务状态。

**[通过]** REST/OpenFeign 与事件协作边界清楚：同步调用用于登录验权、目录查询、AI 调用、即时查询和文档查看；跨服务状态推进通过事件、Outbox/Inbox、Saga、幂等键和补偿处理。挂号支付到 `VisitCase` 创建、处方支付到药房发药、医嘱支付到医技/处置任务、退药退款和病案归档均形成闭环。

**[通过]** 事件目录、核心状态机和关键事件表在本轮已对齐。`TreatmentOrderConfirmedEvent` 被统一收敛为 `MedicalOrderConfirmedEvent(orderType=TREATMENT)`，`VisitCaseCreatedEvent`、`PermissionChangedEvent`、退药事件、日结调整/导出事件均进入跨服务事件契约。

**[通过]** WebSocket/SSE/AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板、病案归档均被纳入核心抽象、API 契约、状态机或前端结构设计，能够支撑 requirement.md 与 todo1.md 中“拓展功能全部必做”的范围变化。

### 5. 设计质量

**[通过]** 职责划分总体符合单一职责原则。AI、通知、收费、药房、处置、医技、病历病案、挂号、门诊坐诊和目录服务均有明确事实源和协作边界，避免了一个服务吞并完整门诊流程。

**[通过]** 抽象层次适合架构级 OOD。设计没有停留在概念性拆分，而是补充了关键 API、事件、状态机、幂等、补偿、鉴权、部署和联调约定；同时也没有要求完整字段/方法签名，符合当前审查边界。

**[通过]** 可测试性良好。场景化 AI 接口、Spring AI 适配器、Mock 模型、Outbox/Inbox、服务间 token 校验、状态策略接口和读模型更新均可隔离测试；最小验收脚本也覆盖了微服务启动、网关文档、AI 流式、事件消费、WebSocket 通知和病案归档检查。

**[轻微]** 设计覆盖范围较大，后续详细设计阶段可进一步按教学优先级拆分里程碑和测试矩阵，避免一次性实现所有服务时交付节奏失控。该问题不影响当前架构级 OOD 可行性。
