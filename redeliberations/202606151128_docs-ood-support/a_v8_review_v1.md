# OOD 设计方案审查报告（v8）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的实体、值对象、策略接口、适配器、事件、状态枚举和服务客户端边界均可在 Spring Boot 3 / Java 生态中直接表达。各聚合根按微服务数据归属拆分，不要求跨服务共享 JPA 实体，避免了类型耦合。

**[通过]** `AiScenarioService`、`MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`VisitCaseCreationPolicy` 等抽象使用 interface 表达可替换策略，符合 Java 单继承、多接口实现模型；事件 payload、DTO、读模型和状态机枚举可用普通 class / record / enum 实现。

**[轻微]** 设计未约束所有跨服务事件 payload 的版本兼容实现方式，例如是否采用 record、class 加 Jackson 兼容构造器或 schema registry。该问题不影响架构级 OOD 可行性，后续详细设计阶段补充即可。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Spring AI、OpenFeign、JWT、Knife4j、WebSocket、SSE、Outbox/Inbox、消息队列或轮询投递等能力均属于 Java/Spring 常用生态可覆盖范围。

**[通过]** AI 集成边界明确收敛到 `ai-service`，通过 Spring AI 的 `ChatClient`、`ChatModel`、`EmbeddingModel`、`VectorStore`、Prompt、RAG 和 streaming API 封装；业务服务避免裸 HTTP API 直连模型，符合需求约束。

**[通过]** WebSocket 通知、SSE 流式片段持久化、断线补拉、一次性 `streamAccessToken`、网关代理、Knife4j 文档聚合和微服务健康检查均有成熟实现路径，不存在生态不可达假设。

### 3. 语言特性可行性

**[通过]** 错误处理策略以统一响应码、HTTP 状态、全局异常处理、业务状态冲突、跨服务不可用和 AI 降级分类表达，符合 Spring MVC 全局异常与 Java 类型建模方式。

**[通过]** 并发与一致性设计采用本地事务、Outbox/Inbox、幂等键、乐观锁、业务唯一键、事件重放和 Saga 补偿，避免跨服务分布式事务假设，适合 Java/Spring 微服务落地。

**[通过]** 流式输出、取消、补拉、最终结果查询、WebSocket 重连补拉、消息投递失败重试、死信重放等异步行为均以持久化会话、片段、通知和事件状态表达，可由 Java 线程池、调度任务、消息监听器或 Reactor/SSE 支撑。

### 4. 设计一致性

**[通过]** 设计明确整个项目以微服务作为实际落地架构，而非模块化单体或未来拆分说明；服务独立部署、独立数据归属、网关统一入口、REST/OpenFeign 与事件协作、JWT 与服务间鉴权、Outbox/Inbox、幂等补偿和部署联调均形成闭环。

**[通过]** 上一轮关键问题已被收敛：候诊队列写入唯一归属 `registration-service`；退款成功事实唯一由 `billing-service` 发布；处方支付主路径固定为 `PaymentSucceededEvent(PRESCRIPTION) -> prescription-service -> PrescriptionPaidEvent -> pharmacy-service`；病案归档补充了 blocking/warning/pass 边界映射；处置人工处理有独立聚合、API 和事件；医技任务状态与 API 前置条件已对齐。

**[通过]** 扩展能力均作为必做能力纳入服务设计，包括 WebSocket/SSE/AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板、病案归档、前端 Pinia 状态和部署联调。

**[通过]** 服务间依赖方向总体清晰：认证与目录作为上游，门诊医嘱作为医嘱事实源，收费作为支付/退款事实源，医技/处置/药房作为执行侧，病案读取或消费读模型归集资料，通知只负责投递，不参与业务状态决策。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则。AI、通知、收费、药房、医技、处置、门诊、挂号、病历病案、基础资料和认证均有独立边界，避免了将所有业务压入单个门诊服务。

**[通过]** 抽象层次适合架构级 OOD：没有陷入完整字段/方法签名，但对事实源、状态机动作、最小 API、事件副作用、幂等、补偿、读模型和关键错误码给出了足以指导实现的契约。

**[通过]** 设计便于测试：业务服务依赖场景化 AI API 与服务客户端，可 mock；跨服务协作可通过事件契约、Inbox/Outbox、幂等键和最小验收脚本进行集成验证；AI 模型不可用时有 mock profile 和降级路径。

**[轻微]** 后续详细设计可补充每个服务的包命名、Maven 多模块或多仓库组织、消息中间件具体选型和事件序列化兼容策略，以降低学生实现时的分歧；该问题不阻塞当前架构级 OOD 通过。
