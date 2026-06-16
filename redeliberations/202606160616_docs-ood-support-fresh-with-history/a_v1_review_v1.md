# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的核心抽象以聚合根、实体、值对象、策略接口、枚举状态和基础设施组件表达，均可用 Spring Boot 3/Java 生态中的 class、interface、enum、record 或普通 DTO 实现。设计未要求 Java 不支持的多重类继承，也未把 JPA 实体跨服务共享为继承层级，符合 Java 单继承、多接口实现和 Spring 分层常规。

**[通过]** `MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`VisitCaseCreationPolicy`、`AiScenarioService` 等策略与场景契约采用 interface 是可行的，可由 Spring Bean 注入和测试替身实现。状态枚举如 `MedicalRecordDraftStatus`、`MedicalRecordStatus`、AI 场景、Outbox/Inbox 状态均适合 Java enum 或数据库码表映射。

**[通过]** 设计强调跨服务只传递业务 id、快照和事件，不共享 JPA 实体，避免了跨服务实体继承、懒加载和持久化上下文泄漏问题。事件 payload、DTO、读模型和服务内领域对象可以分别建模，不存在类型系统层面的不可实现协作。

**[轻微]** 事件、DTO 和状态枚举数量较多，后续详细设计宜统一事件信封基类、业务 payload 接口和枚举命名规范，降低重复编码和契约测试维护成本。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、JWT、Spring Cloud Gateway、OpenFeign/REST Client、Knife4j、WebSocket、SSE、Spring AI、Docker Compose、Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia 都属于该技术栈常见能力或主流生态能力，能够覆盖 REST、鉴权、数据库持久化、API 文档、服务间调用、前端状态管理和实时交互。

**[通过]** Outbox/Inbox、Saga 补偿、幂等键、死信重放、HTTP poller 或 RabbitMQ 事件投递虽然不是单一标准库开箱即得的业务功能，但可用 Spring 定时任务、事务、JPA 表、RabbitMQ 或 HTTP 内部端点组合实现，设计中的假设合理。

**[通过]** Spring AI 对 ChatClient/ChatModel、EmbeddingModel、VectorStore、Prompt 模板和流式输出的封装方向与需求一致。设计将 mock 模型和 mock streaming 放在 `ai-service` 适配边界内，能在教学环境缺少真实模型或向量库时保持业务服务依赖稳定。

**[轻微]** 设计默认服务较多，Docker Compose、数据库 schema、端口、消息队列和 mock AI profile 的初始化成本较高。后续实施应提供脚本化种子数据、健康检查和一键启动配置，避免生态组件数量影响教学落地。

### 3. 语言特性可行性

**[通过]** 错误处理策略采用统一错误码、全局异常处理、幂等冲突、版本冲突、可重试/死信状态和降级状态表达，符合 Spring Boot 3 的异常处理、事务边界和 REST 响应模式。

**[通过]** 并发与一致性设计使用本地事务、乐观版本、幂等键、Outbox/Inbox、事件重试和补偿，不依赖跨库分布式事务或 JVM 内共享锁，符合 Java/Spring 微服务可实现模式。WebSocket 通知与 SSE 流式 AI 被拆分为不同通道，模型清晰且可实现。

**[通过]** 资源管理方案没有要求手工管理底层 socket 或线程生命周期。SSE、WebSocket、数据库连接、HTTP/Feign 客户端、消息投递和对象存储引用均可交给 Spring 容器、连接池和基础设施组件管理。

**[通过]** 模块/包结构按 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，并要求每个微服务独立 Controller 包、Application Service 包、Domain 包、Repository 包和 springdoc 分组，符合 Spring Boot 项目组织方式。

**[轻微]** `api-gateway` 同时承担路由、JWT 初步校验、WebSocket/SSE 透传、Knife4j 聚合和 session control，职责偏重但仍可实现。后续实现需避免在网关中加入业务状态决策。

### 4. 设计一致性

**[通过]** 设计明确覆盖需求补充约束：以微服务作为实际落地形态，定义服务边界、数据归属、网关、认证授权、服务间通信、跨服务一致性、部署和联调方式，没有把模块化单体作为主方案。

**[通过]** 主要业务链路形成闭环：患者预问诊与分诊、挂号收费、候诊叫号、医生坐诊、检查/检验/处置、处方审核、模拟支付、药房发药、AI 病历草稿、正式病历确认、病案归档、通知补拉和事件验收均有对应服务、事件和 API 契约。

**[通过]** 设计对关键一致性风险给出了明确约束，例如支付事实只由 `billing-service` 产生、处方支付到药房待办固定通过 `PrescriptionPaidEvent` 唯一路径、挂号/处方未支付取消避免同步命令和事件双路径写入、AI 高风险通知通过唯一通知请求生成器派生。

**[通过]** 服务依赖方向总体合理：`auth-service`、`catalog-service`、`billing-service`、`ai-service` 分别承担认证、目录、财务事实和 AI 能力上游；执行侧服务通过事件回流结果，不反向修改门诊事实源；`notification-service` 不参与业务状态决策。

**[轻微]** 文档粒度已经接近详细设计，API、事件和验收矩阵非常丰富。后续可在实现计划中划分 P0/P1/P2，以免开发团队误把所有细节同等优先级推进。

### 5. 设计质量

**[通过]** 职责划分基本遵循单一职责原则。认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI、通知和运维边界清晰，事实源与读模型区分明确。

**[通过]** 抽象层次与需求复杂度匹配。需求要求完整门诊链路、AI 融合、实时通知、RAG、影像 AI、AI 排班和微服务落地，设计使用服务边界、聚合、策略接口、事件矩阵和验收矩阵来管理复杂度，未发现会导致实现不可行的抽象缺口。

**[通过]** 设计便于后续详细设计和实现。每个服务的事实源、核心实体、状态机、API、事件副作用、鉴权和部署约束均有说明，可以继续拆分为详细领域模型、数据库表、Controller/Service/Repository 和契约测试。

**[通过]** 设计具备可测试性。服务间依赖通过 REST/Feign、事件和场景化 AI API 隔离，`ai-service` 支持 mock profile，Outbox/Inbox 和通知来源 XOR 规则有契约测试要求，处方 AI 审核、病案归档、权限变更等关键路径也定义了负例验收。

**[轻微]** 微服务数量和事件矩阵对教学团队的工程能力要求较高。建议后续实现阶段保留当前边界，但用可运行切片和脚本化验收逐步交付，优先保证 P0 链路端到端稳定。
