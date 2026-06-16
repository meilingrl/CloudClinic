# OOD 设计方案审查报告（v10）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计面向 Spring Boot 3 / Java 生态的类型形态选择可行。聚合根、实体、值对象、枚举状态、接口族和基础设施适配器的职责与 Java 类型系统能力匹配；`AiScenarioService`、`RagRetrievalService`、`SpringAiGateway`、Feign Client、Repository、Event Adapter 等抽象均可通过 interface、class、enum、record 或普通 DTO 实现。

**[通过]** 微服务之间只传递 id、快照 DTO、事件信封和业务 payload，不共享 JPA 实体，避免了跨服务实体继承或跨 schema 关联导致的类型耦合。状态机枚举、事件 payload、读模型 DTO、幂等记录和 Outbox/Inbox 记录均可在 Java 中以常规类型建模。

**[通过]** AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板和病案归档等能力均有对应聚合、值对象或服务接口承载，不依赖 Java 类型系统不支持的多继承、动态混入或运行期字段改写能力。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的主要能力均有 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Security/JWT、Spring Cloud Gateway、OpenFeign、Knife4j、MySQL、RabbitMQ 或数据库轮询 Outbox、Actuator、Docker Compose 和 Vue 3 生态支撑，技术假设合理。

**[通过]** 后端 AI 集成通过独立 `ai-service` 和 Spring AI 封装 ChatClient/ChatModel、EmbeddingModel、VectorStore、Prompt、RAG 和 streaming，业务服务避免裸 HTTP API 直连模型；模拟模型和模拟流式也被限制在 Spring AI 适配边界内，符合需求约束。

**[通过]** SSE 用于 AI 流式输出、WebSocket 用于业务通知、REST/OpenFeign 用于同步查询与短链路校验、事件/Outbox/Inbox 用于跨服务状态推进，均属于 Java/Spring 常用生态可落地能力。影像附件通过元数据、存储引用、缩略图、预签名 URL 或文件流读取建模，也符合常见对象存储或本地存储实现方式。

### 3. 语言特性可行性

**[通过]** 错误处理采用统一响应、错误码、全局异常、状态冲突、幂等重放、下游不可用、AI 降级和事件 pending 等方式，可用 Java 异常体系、Controller Advice、事务边界和 Result DTO 实现。

**[通过]** 并发与一致性设计可行。跨服务事务未被设计为分布式 ACID，而是通过本地事务、Outbox、Inbox、业务唯一键、事件版本、Saga 补偿、重试和死信处理达成最终一致，符合 Spring/JPA/MySQL/RabbitMQ 或 HTTP poller 的实现边界。

**[通过]** 资源管理方案可行。SSE session、WebSocket session、AI stream fragment、对象存储引用、下载 token、事件投递、服务健康检查和 Docker Compose 启动依赖均有生命周期或状态枚举约束，后续实现可通过 Spring Bean、事务、调度任务和连接管理完成。

**[通过]** 模块/包结构与微服务组织方式匹配。每个服务内部采用 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，`ai-service` 进一步拆分 Scenario、Prompt、RAG、Model Adapter、Streaming、Record、Mock 子模块，适合 Java/Spring 工程组织。

### 4. 设计一致性

**[通过]** 设计明确以微服务作为实际落地架构，声明每个业务服务独立部署、独立持有数据、独立暴露 Knife4j 文档，并通过网关、REST/OpenFeign、事件、Outbox/Inbox、幂等键和 Saga 协作；不再把模块化单体或未来拆分作为主方案。

**[通过]** 服务边界、数据归属、REST/Feign 与事件协作边界、跨服务一致性、幂等补偿、网关、JWT/服务间鉴权、部署联调均形成闭环。设计明确了 auth、catalog、patient、registration、outpatient、medical-tech、treatment、prescription、billing、pharmacy、medical-record、ai、notification 和 gateway 的职责与依赖方向。

**[通过]** 事件契约已区分全系统跨服务事件、医嘱链路最小依赖事件和 `Local...Event` 本地事件，并要求状态机、Saga 或 API 副作用新增跨服务事件时同步补齐 producer、consumer、topic、payload、幂等键、失败处理和读模型副作用。`TreatmentManualReviewResolvedEvent`、`PharmacyReturnCompletedEvent`、`SettlementAdjustmentConfirmedEvent` 等上一轮关键不一致点已有唯一发布规则和消费语义。

**[通过]** 当前 requirement.md 与 todo1 范围变化中的必做能力均已纳入架构级设计，包括 WebSocket/SSE/AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板、病案归档、核心查询 API、医嘱订单查询/取消/退款、患者注册账号边界、AI 非流式 scenes 契约和影像附件上传/读取。

**[通过]** 病案归档资料来源策略明确了事实源服务、推荐读取方式、服务间 API、读模型事件、最大滞后、读取失败 blocking/warning 规则和重试策略；正式归档对 blocking 资料实时校验，warning 资料允许读模型并记录风险，足以指导后续详细设计。

### 5. 设计质量

**[通过]** 职责划分基本符合单一职责原则。支付/退款事实集中于 `billing-service`，AI 能力集中于 `ai-service`，医嘱事实源集中于 `outpatient-service`，医技/处置/药房只拥有执行事实，病历病案归档由 `medical-record-service` 负责，通知不参与业务状态决策。

**[通过]** 抽象层次适合架构级 OOD。设计没有要求完整字段或方法签名，但对服务边界、聚合职责、状态机、事件、API 类别、权限、幂等、读模型、降级和部署联调给出了足够约束，后续可以自然下钻到详细设计与编码。

**[通过]** 设计便于测试和联调。每个服务有独立 API、状态机、事件副作用、Outbox/Inbox 运维接口、健康检查、Docker Compose 服务名、Feign/base-url 配置、mock-ai profile 和最小验收脚本；AI 与外部模型隔离在 `ai-service`，业务服务可通过 mock 场景接口测试。

**[轻微]** 当前设计体量较大，后续详细设计阶段建议为每个服务拆分独立的 API 文档、事件契约文件和状态机图，降低实现团队阅读成本。该问题不影响架构可行性。
