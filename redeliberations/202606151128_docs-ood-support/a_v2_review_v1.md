# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计使用的聚合根、实体、值对象、读模型、事件、接口族、适配器和配置对象均可在 Java / Spring Boot 3 技术栈中以 class、interface、enum、record 或普通 DTO 方式表达；`AiScenarioService`、`SpringAiGateway`、`RagRetrievalService`、`WebSocketSessionRegistry` 等抽象与 Java 单继承、多接口实现和依赖注入模型兼容。

**[通过]** 微服务之间明确禁止共享 JPA 实体，仅通过 id、快照、DTO 和事件协作，避免了跨服务实体继承、跨库对象关系映射或泛型抽象过重导致的类型系统不可行问题。

**[通过]** 事件 payload、流式 SSE 事件、通知事件和 AI 场景枚举可以用稳定 DTO / enum 建模；`AiScene`、通知类型、状态机枚举和错误码均符合 Java 类型系统表达能力。

### 2. 标准库与生态覆盖

**[通过]** Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、JWT、Knife4j、Spring Cloud Gateway / OpenFeign、WebSocket、SSE、outbox 或消息队列、Redis、对象存储、Vue 3、Pinia、Axios 和 Element Plus 均能覆盖方案要求的 REST、服务间调用、数据持久化、文档、认证、通知、流式交互和前端状态管理能力。

**[通过]** AI 集成已统一收敛到 `ai-service` 的 Spring AI 边界，明确使用 `ChatClient` / `ChatModel`、`EmbeddingModel`、`VectorStore`、Prompt 模板、结构化输出、streaming API 和 mock adapter；业务服务不直接依赖裸 HTTP 模型接口，符合需求对 Spring AI 的强约束。

**[通过]** RAG、Prompt 模板、知识导入、EmbeddingJob、VectorIndexMetadata、流式降级和模拟模型适配均在常见 Spring AI 生态与教学项目可接受的模拟实现范围内，没有依赖不可获得的特殊库能力。

### 3. 语言特性可行性

**[通过]** 错误处理按 HTTP 状态码、统一响应、业务冲突、AI 错误分类和可降级策略划分，能够用 Spring MVC 全局异常处理、业务异常层级和统一错误响应实现。

**[通过]** 并发方案采用数据库唯一约束、乐观锁、状态条件更新、幂等键、事件版本和 SSE sequence 排序，符合 Java / Spring / MySQL 的实现能力；WebSocket 会话被定义为运行时状态，不作为业务事实，资源管理边界清晰。

**[通过]** 微服务部署、服务内分层、独立 Jar、独立 schema、网关统一入口、服务间 token 和 profile 配置均符合 Spring Boot 3 项目组织方式。跨服务事务未被设计为分布式强事务，而是采用本地事务、outbox、事件重放和补偿，语言和框架层面可实现。

### 4. 设计一致性

**[通过]** 方案明确以微服务作为实际落地架构，列出了网关、认证、患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI、通知和基础资料服务，并为各服务说明职责、数据归属、API、事件协作、服务内模块和部署端口，满足本轮硬约束。

**[通过]** REST/OpenFeign 与事件协作边界清晰：同步调用用于即时查询、AI 调用和短事务编排，跨服务状态推进通过事件、幂等消费、补偿和读模型完成；支付、医技、处置、处方、药房、病案和通知的状态推进形成闭环。

**[通过]** 网关、JWT、服务间鉴权、WebSocket 握手鉴权、角色授权、Knife4j 分服务文档、部署顺序、前端 Nginx 代理和本地端口均有架构级设计，足以指导后续详细设计和联调。

**[通过]** WebSocket/SSE/AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板和病案归档均作为必做能力纳入服务、领域对象、接口、事件或前端 Store / 页面设计，没有停留在未来扩展说明。

**[轻微]** `PrescriptionTemplate` 同时出现在处方业务抽象和 `catalog-service` 的公共目录职责中。当前可理解为目录服务拥有公共模板目录、处方服务使用模板生成处方草稿；详细设计阶段建议进一步区分公共模板、科室模板、个人模板的数据所有权与维护入口，避免实现时重复建表或双写。

### 5. 设计质量

**[通过]** 服务边界按业务事实源划分，认证、目录、挂号、门诊、医技、处置、处方、收费、药房、病历、AI 和通知职责相对单一；`VisitOverview` 被定义为读模型而非事实源，避免门诊服务吞并所有子流程数据。

**[通过]** AI 能力被独立为 `ai-service`，并细分 Scenario、Prompt、RAG、Model Adapter、Streaming、Record、Mock 子模块，既能支撑教学项目实现，又保留模型替换、Prompt 版本、RAG 追溯、流式输出和模拟降级能力。

**[通过]** 设计提供了足够的行为契约、事件边界、幂等策略、错误处理、并发控制、部署说明和前端状态模型，可指导后续详细设计与编码；抽象层次保持在架构级 OOD 范围内，没有要求不必要的完整字段和方法签名。

**[通过]** 方案便于测试：业务服务可通过 mock Feign client、事件消费者测试、Repository 测试和状态机测试隔离；`ai-service` 有 mock adapter，通知服务可独立测试 WebSocket 投递和补拉，前端 Store 可按读模型和流式事件单独验证。
