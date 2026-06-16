# OOD 设计方案审查报告（v21）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、策略接口、状态枚举和事件 payload 值对象均能在 Spring Boot 3 + Java 生态中落地。单继承、多接口实现、枚举状态、JPA 实体和值对象、Feign client、Gateway route、Outbox/Inbox 记录、事件信封等类型形态与 Java 类型系统和 Spring 常用建模方式匹配。

**[通过]** `VisitCaseCreationPolicy`、`TreatmentOrderStatusPolicy`、`MedicalOrderStatusPolicy` 等策略抽象使用 interface 表达可替换规则，适合 Java/Spring 通过依赖注入实现。`NotificationRequestedPayload` 将来源事件、来源动作、幂等键和目标信息收敛为值对象，避免跨服务通知事件缺少关键字段。

**[通过]** 设计未要求语言不支持的多继承实体、运行时修改类型结构或跨服务共享 JPA 实体。各服务只共享 id、快照和事件契约，符合 Java 微服务边界实现方式。

**[轻微]** 部分状态枚举数量较多，后续详细设计中需要按服务分别拆分 enum 并明确持久化编码，避免一个全局枚举承载过多上下文；这属于实现细化问题，不影响当前架构级设计可行性。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的能力均有 Spring Boot 3 和常用生态覆盖：Spring MVC 支撑 REST/SSE，Spring Cloud Gateway 支撑网关路由，OpenFeign 或 RestClient/WebClient 支撑服务间同步调用，Spring Data JPA + MySQL 支撑持久化，Spring Security/JWT 支撑认证授权，Knife4j/OpenAPI 支撑接口文档，RabbitMQ 或数据库轮询支撑 Outbox 事件投递，WebSocket/SSE 支撑实时通知与 AI 流式响应。

**[通过]** AI 能力统一由 `ai-service` 通过 Spring AI 封装 ChatClient、Prompt、Embedding、RAG、VectorStore、Streaming、mock profile 和模型配置，符合需求中“业务层不直接裸 HTTP 调用模型”的约束，也符合 Spring AI 生态能力边界。

**[通过]** 网关 routes 已显式覆盖正式路径和需求兼容路径，包括 `/api/doctor/**`、`/api/registration/**`、`/api/triage/**`、`/api/prescription/**`、`/api/medical-record/**`，并声明兼容路径共享认证、幂等、traceId、错误码、事件副作用和 Knife4j 分组，兼容承诺具备部署落地点。

**[轻微]** 方案允许 RabbitMQ 或 HTTP outbox-poller 两种事件传输方式，后续实现规格应固定默认 profile 的配置样例和重试参数，减少教学联调时的环境差异；这不影响生态可行性。

### 3. 语言特性可行性

**[通过]** 错误处理通过统一错误码、全局异常处理、幂等记录、Inbox/Outbox 状态、死信和运维重放表达，能在 Spring Boot 中以异常映射、事务边界和后台任务实现。

**[通过]** 并发和一致性策略采用本地事务 + Outbox、Inbox 去重、业务唯一键、幂等键、版本号和 Saga 补偿，符合 Java/Spring 微服务常见实现模式。方案未假设跨服务分布式事务作为默认路径。

**[通过]** AI 流式、WebSocket 通知、REST 补拉、取消和 final 回写均被拆成可实现的会话、片段、状态和事件契约；`AiStreamCompletedEvent` 到业务草稿或建议的回写规则具备幂等和版本仲裁说明。

**[通过]** 资源管理方面，每个服务独立 schema、独立 Outbox/Inbox、独立 service token audience、独立健康检查和独立 Knife4j 分组，符合微服务部署和 Spring 项目组织方式。P0 也明确禁止以合并 JVM 或模块化单体替代验收拓扑。

**[轻微]** service token 默认共享密钥方案适合教学实现，但后续生产增强需要补充密钥轮换和多服务密钥隔离策略；作为教学项目默认方案可接受。

### 4. 设计一致性

**[通过]** 本轮重点修复的跨章节一致性已闭合。`ChargeBillCreatedEvent` 在事件覆盖矩阵、P0 最小验收事件清单和最小验收脚本中均明确为 P0 必测，且至少断言挂号收费单创建事件。

**[通过]** `NotificationRequestedEvent` 的关键契约已统一：核心抽象、关键事件表、通知幂等规则、P0 断言和通知落表字段均包含 `sourceEventId`、`sourceEventType`、`sourceService`、`sourceActionId/sourceCommandId`、`notificationType` 和 `dedupeKey` 等来源与幂等字段。

**[通过]** `PromptTemplatePublishedEvent` 与 `KnowledgeIndexReadyEvent` 已选择“不生成普通通知”的口径。事件目录覆盖矩阵将通知投递标为“否”，关键事件表 consumer 不包含 `notification-service`，副作用描述为 AI 配置读模型或 RAG 可用状态刷新，通知触发矩阵也未再声明其管理端通知路径。

**[通过]** P0 病案归档通过条件已统一为正式病历确认、病案检查达到 `READY`、调用 `POST /api/case-archives/archive` 并断言 `CaseArchivedEvent`。blocking 展示被明确降为 P1 或 P0 附加负向用例，不能替代 P0 成功路径。

**[通过]** 服务边界、数据所有权和依赖方向整体一致：`billing-service` 是支付/退款事实源，`outpatient-service` 是医嘱事实源，执行侧服务只消费事实创建任务并回发结果，`notification-service` 不参与业务状态决策，`ai-service` 不直接写业务服务状态。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则。认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历病案、AI、通知和运维服务的事实归属清晰，跨服务读通过同步查询、读模型和事件刷新区分。

**[通过]** 抽象层次适合作为架构级 OOD 设计。方案没有陷入字段级实现细节，同时对关键状态机、事件、幂等、补偿、网关、验收和兼容入口给出了足以指导后续详细设计的边界。

**[通过]** 可测试性较好。每个服务可通过 Controller/Application Service/Domain/Repository/Event Adapter 分层隔离测试；AI、消息、向量库和外部模型均可使用 mock profile 或测试替身；P0/P1/P2 验收层级明确，有助于逐步联调。

**[轻微]** 文档体量较大，后续进入详细设计时建议把事件契约、API 契约、状态机和部署配置拆成独立附录或机器可校验表格，降低实现团队同步成本；该问题不阻塞当前方案通过。
