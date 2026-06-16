# OOD 设计方案审查报告（v6）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的主要抽象可由 Java / Spring Boot 3 常规类型系统表达。聚合根、实体、值对象、策略接口、适配器、读模型、事件信封、状态枚举和 DTO 均可自然映射为 class、record、interface、enum 或 JPA Entity。

**[通过]** `MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`AiScenarioService`、`SpringAiGateway` 等接口抽象与 Java 单继承、多接口实现模型兼容；业务服务依赖 AI 场景接口而非 Spring AI 具体对象的方向可实现。

**[通过]** 状态机、事件契约、Outbox/Inbox、幂等记录、流式会话和通知游标均可用明确实体和值对象建模，不依赖目标语言无法表达的多重继承、动态元编程或不稳定类型能力。

**[轻微]** 后续详细设计阶段可把事件 payload、API DTO 与 JPA Entity 分离为独立类型，避免教学实现中为了省事复用实体导致跨服务契约泄漏。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Cloud Gateway、OpenFeign、Spring AI、MySQL、RabbitMQ 或 Outbox poller、JWT、Knife4j、Actuator、Vue 3、Pinia、Axios、SSE/WebSocket 均属于 Java / Spring 与前端常见生态覆盖范围。

**[通过]** Spring AI 边界清晰覆盖 ChatClient / ChatModel、EmbeddingModel、VectorStore、Prompt 模板、RAG、结构化输出和 streaming。业务服务避免裸 HTTP 直连模型，模拟模型也被放在 `ai-service` 适配边界内，满足需求硬约束。

**[通过]** 微服务落地所需的网关、服务间 JWT / service token、REST/OpenFeign、Outbox/Inbox、RabbitMQ topic exchange、DLQ、Flyway/Liquibase migration、Docker Compose、Knife4j 聚合文档和健康检查均有生态支撑。

**[轻微]** 若教学环境不引入 Spring Cloud Gateway 或 RabbitMQ，设计已给出静态路由与 HTTP poller 降级；后续实现文档应在二选一处固定默认技术栈，减少学生分组实现分歧。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring MVC / Java 异常处理模型匹配，能通过全局异常处理、统一响应结构、HTTP 状态码和业务错误码落地。

**[通过]** 并发控制策略可由数据库唯一约束、乐观锁、状态条件更新、Outbox 同事务写入、Inbox 去重和幂等键实现。号源扣减、支付、退款、任务创建、发药、日结锁定和排班应用均给出了可实现的并发边界。

**[通过]** SSE 用于 AI 流式输出、WebSocket 用于业务通知的划分合理。`AiStreamSession`、`AiStreamFragment`、sequence、Last-Event-ID、取消、补拉、状态和最终结果查询能支撑断线恢复和模型降级。

**[通过]** 资源管理方案与 Spring 生态兼容。各服务独立 schema、migration 目录、健康检查、profile、环境变量和 Docker Compose 服务清单足以指导本地联调。

### 4. 设计一致性

**[通过]** 设计明确以微服务作为实际落地架构，而非模块化单体或未来拆分说明。服务边界、数据归属、网关、JWT、服务间鉴权、同步 REST/OpenFeign、异步事件、跨服务一致性、幂等补偿、部署和联调约定均已成体系。

**[通过]** 本轮重点缺口已被正面覆盖。`patient-service` API 覆盖患者注册、资料查询/修改、预问诊会话创建、消息追加、非流式/流式分诊、结果查询、绑定挂号/就诊和医生授权摘要读取；状态、权限、幂等、AI 记录关联和降级语义明确。

**[通过]** 事件目录、状态机和关键事件表基本一致。挂号、候诊、收费创建、支付、退款、医技任务、处置任务、处方支付派生、发药、病案归档、AI 流式完成、Prompt/RAG、排班应用、日结生成/锁定和通知请求均有 producer、topic、consumer、payload、幂等和乱序处理说明；本地事件与跨服务事件边界也已标注。

**[通过]** `catalog-service` 管理端和服务间查询矩阵覆盖科室、员工/医生、正式排班、药品、检查项目、检验项目、处置项目和处方模板的维护、查询、启停、版本/快照和服务间校验，足以支撑管理端与业务校验实现。

**[通过]** `billing-service` 补齐收费员工作台查询 API，覆盖收费单、费用明细、支付记录、退款记录、发票、打印历史、日结列表、详情、明细和导出记录，并说明筛选、分页、权限范围和日结锁定展示规则。

**[通过]** AI 场景入口矩阵收敛了前端入口、业务服务编排入口、`ai-service` 场景入口、非流式/流式能力和最终业务确认接口。预问诊、辅助诊断、医嘱建议、处方审核、病历生成、检查/检验初步报告、影像 AI、AI 排班和 RAG 检索测试边界清晰。

**[通过]** 所有拓展功能均作为必做能力纳入服务设计，包括 WebSocket 通知、SSE/AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板和病案归档。

**[轻微]** `RegistrationPaidEvent` 作为由支付事实派生的挂号事件是可接受设计，但详细设计阶段需要固定它由 `registration-service` 消费 `PaymentSucceededEvent(REGISTRATION)` 后发布，避免实现者误认为 `billing-service` 可直接推进候诊票。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则。认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI 和通知均有独立事实源，跨服务只共享 id、快照和事件，不共享 JPA 实体。

**[通过]** 抽象层次符合架构级 OOD 要求。设计没有陷入完整字段/方法签名，但对服务边界、关键聚合、状态机、事件契约、API 最小字段、权限、幂等、补偿和部署联调给出了足以指导后续详细设计和编码的约束。

**[通过]** 设计便于测试。业务服务可 mock `ai-service`、`catalog-service`、`billing-service` 和事件消费者；Outbox/Inbox、幂等键、状态机、AI 降级、SSE 补拉、WebSocket 补拉和日结锁定都可形成独立测试用例。

**[通过]** 设计对教学复杂度控制较好。默认采用 Docker Compose 服务名、静态网关 routes 和静态 Feign/base-url，RabbitMQ 与 HTTP poller 也给出差异边界，避免把注册中心或真实支付/发票系统作为必需前提。

**[轻微]** 后续实现计划应优先定义端到端主流程验收脚本，并以它反推各服务最小实现顺序，避免微服务数量较多导致学生先铺工程骨架而迟迟不能跑通业务闭环。
