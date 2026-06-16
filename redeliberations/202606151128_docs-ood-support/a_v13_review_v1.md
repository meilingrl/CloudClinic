# OOD 设计方案审查报告（v13）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计采用的实体、聚合根、值对象、枚举、接口族、适配器和服务分层均可在 Spring Boot 3 / Java 生态中自然表达。单继承与多接口实现边界未出现冲突，业务服务依赖 `AiScenarioService`、场景化 API、Feign client、Repository、Event Adapter 等抽象的方式符合 Java 类型系统能力。

**[通过]** 状态机大量使用枚举值表达，事件 payload 和 DTO 使用结构化字段表达，适合通过 Java record/class、enum、interface、JPA Entity、Embeddable value object 和 DTO 实现。跨服务事件信封、Outbox/Inbox、幂等记录等模型也可由普通类和泛型响应结构承载。

**[通过]** AI 流式会话、排班草案、病案资料项、退款记录、日结调整、药房退药子状态等协作对象虽然数量较多，但抽象边界清晰，没有要求 Java 类型系统无法表达的多继承、动态类型混入或不可实现泛型约束。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 REST、JWT、Spring MVC、Spring Data JPA、MySQL、Spring AI、Feign/REST client、SSE、WebSocket、Knife4j、RabbitMQ 或 Outbox poller、Docker Compose、Nginx/Vite 代理等能力均有 Spring Boot 3 与常用 Java/Vue 生态覆盖。

**[通过]** SSE 采用 `/api/ai/stream-sessions/{id}/events`、sequence、Last-Event-ID、片段补拉和 final-result 查询，属于 Spring MVC/WebFlux 或 Servlet streaming 可实现范围；WebSocket 通知、REST 补拉和已读接口也符合常规生态能力。

**[通过]** Spring AI 被限定在 `ai-service` 适配边界内，Embedding、VectorStore、Prompt、ChatClient、streaming 和 mock adapter 均是合理生态假设。设计同时允许教学环境使用 mock profile、HTTP poller 或 RabbitMQ，降低了对特定基础设施的强绑定。

### 3. 语言特性可行性

**[通过]** 错误处理使用统一响应结构、全局异常、错误码、retryable、requiredAction、服务名和阶段字段，可在 Spring Boot ControllerAdvice、Validation 和业务异常体系中实现。

**[通过]** 并发与一致性设计采用本地事务、Outbox/Inbox、幂等键、业务唯一键、乐观锁、事件版本、死信与重放，符合 Java/Spring 事务和消息消费模型。设计未要求跨库分布式事务作为默认机制。

**[通过]** 资源管理方案可行。长连接 SSE/WebSocket 由网关透传，AI 会话有过期时间、取消、补拉和终态；文件或影像附件可由 MinIO 或本地文件服务承载；数据库 schema 和 migration 按服务隔离。

**[通过]** 模块/包结构按 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，并将 `ai-service` 拆分为 Scenario、Prompt、RAG、Model Adapter、Streaming、Record、Mock 子模块，符合 Spring 项目组织方式。

### 4. 设计一致性

**[通过]** 当前版本针对上一轮四个问题进行了闭环修订。AI 排班流式生成的行为契约与 `POST /api/catalog/schedule-suggestions` 响应字段保持一致，明确了流式和非流式返回字段、恢复订阅路径和详情接口恢复规则。

**[通过]** 患者预问诊分诊接口已将业务会话标识和 AI 流式会话标识拆分为 `preConsultationSessionId` 与 `aiStreamSessionId`，并固定默认实现为 `patient-service` 返回 `ai-service` 创建的流式会话信息，不再保留两个入口并存造成的歧义。

**[通过]** 挂号退号从申请到最终取消的 Saga 已补齐未支付本地取消、未支付收费单取消、已支付退款成功后取消挂号和候诊、退款驳回恢复、退款失败重试/人工关闭、已接诊人工处理等分支；API、状态机和关键事件表中的 `RegistrationCancelledEvent`、`RefundSucceededEvent`、`RefundRejectedEvent`、`QueueChangedEvent` 语义能够闭合。

**[通过]** `ScheduleSuggestionAppliedEvent` 的消费者已收敛为 `registration-service` 与 `notification-service`，并说明病案归档不依赖排班草案应用事件，消除了无业务依据的 `medical-record-service` 订阅。

**[通过]** 服务边界、数据所有权、事件目录、状态机、API 契约、AI 场景矩阵、病案归档资料来源策略和部署联调约定整体一致，没有发现会导致后续详细设计无法推进的缺失环节或循环依赖。

### 5. 设计质量

**[通过]** 职责划分符合微服务边界：认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历病案、AI、通知、网关各自拥有明确数据和事实源，跨服务写入通过事件或受控服务调用完成。

**[通过]** 抽象层次适合架构级 OOD。方案没有落入字段级实现规格，但已经给出足够的聚合、状态、事件、API、幂等、补偿和部署约定，可指导后续详细设计与编码。

**[通过]** 可测试性较好。场景化 AI 接口、mock profile、Outbox/Inbox、幂等记录、事件重放、API 错误码、最小验收脚本和服务健康检查均便于单元测试、契约测试、集成测试和演示联调。

**[轻微]** 文档体量较大，后续进入实现阶段时建议拆分为服务级设计文档、事件契约文档和 API 契约文档，以降低维护成本；该问题不影响当前架构级 OOD 可行性。
