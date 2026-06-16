# OOD 设计方案审查报告（v17）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、状态枚举、服务接口和基础设施组件均可用 Java / Spring Boot 3 常规类型形态表达。`AiScenarioService`、Feign client、Repository、Event Adapter 等抽象适合使用 interface；领域对象和读模型 DTO 可用 class / record；状态机枚举可用 enum。设计没有要求多继承、动态元类、代数效应等 Java 类型系统无法表达的能力。

**[通过]** `TreatmentOrder.manualReviewStatus`、`DispenseRecord.dispenseReturnStatus`、`MedicalRecordDraftStatus` 与 `MedicalRecordStatus` 等状态拆分解决了单一状态字段承载多维语义的问题，可在 Java 类型系统中通过枚举和值对象组合落地。

**[通过]** 跨服务事件 payload、Outbox/Inbox 信封、幂等记录和服务间 snapshot DTO 均是普通结构化对象，可通过 Jackson 序列化、Bean Validation、JPA 映射和版本字段实现。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 REST/OpenFeign、JWT、Spring Cloud Gateway、Spring Data JPA、MySQL、RabbitMQ 或数据库 Outbox 轮询、SSE、WebSocket、Knife4j、Spring AI、VectorStore/Embedding 等能力均在 Spring Boot 3 生态或常用组件中有成熟覆盖。

**[通过]** 本轮补充的固定 catalog endpoint、员工账号绑定恢复接口、退款人工关闭接口、处置人工闭合接口和通知补拉接口均可通过 Spring MVC Controller、Feign client、JPA 事务和事件表实现，不依赖不合理的外部库假设。

**[通过]** 对教学环境提供 HTTP poller、mock-ai profile、Docker Compose 静态路由等降级实现，降低了对注册中心、真实模型、真实支付和生产级消息平台的强依赖，生态假设合理。

### 3. 语言特性可行性

**[通过]** 错误处理策略采用统一错误响应、HTTP 状态码、业务错误码、重试标志和 requiredAction，符合 Spring MVC 全局异常处理模式；状态冲突、幂等重放、下游不可用和 AI 降级均有可实现的返回语义。

**[通过]** 并发设计通过数据库唯一约束、乐观锁版本号、状态条件更新、Outbox/Inbox 去重和业务幂等键实现，不依赖 Java 难以保证的跨服务分布式事务。服务内事务与事件发布同库提交的模型可用 Spring Transaction + JPA 实现。

**[通过]** SSE 流式、WebSocket 通知、后台 Outbox publisher、Inbox retry 和死信重放均符合 Spring Boot 常见异步/并发模型。资源管理由连接超时、片段补拉、游标、短期 streamAccessToken 和健康检查约束，设计可行。

**[通过]** 微服务包结构、Controller/Application/Domain/Repository/Infrastructure/Event Adapter 分层、独立 schema、Flyway/Liquibase migration 和网关 routes 符合 Spring Boot 多服务项目组织方式。

### 4. 设计一致性

**[通过]** 本轮要求的退款失败人工关闭已闭合：`RefundRecord` 增加 `MANUAL_CLOSED`，补充 `POST /api/billing/refunds/{id}/manual-close`、`RefundManuallyClosedEvent`、状态机、消费者规则和病案归档映射，且明确人工关闭不等同退款成功。

**[通过]** 处置人工处理闭合已形成唯一映射口径：`TreatmentExecutionTask`、`TreatmentOrder.status`、`manualReviewStatus`、`RefundRecord.status` 与 `CaseArchiveMaterial` blocking/warning/pass 的关系在行为契约、事件 payload、状态机和归档映射中保持一致。

**[通过]** 通知跨服务事件命名统一为 `NotificationRequestedEvent`，`NotificationRequestedPayload` 作为负载值对象，不再把 `NotificationEvent` 作为独立跨服务事件名称。

**[通过]** `catalog-service` 已提供固定资源路径表，覆盖科室、员工/医生、排班、药品、检查项目、检验项目、处置项目和处方模板的列表、详情、创建、编辑、启停、版本快照和服务间批量快照查询，消除了 `{resource}` 占位路径的实现歧义。

**[通过]** 员工账号绑定失败恢复链路已补充状态查询、重试和重新绑定接口，并明确 service token scope、幂等、失败原因、账号占用、员工启用限制和 `PermissionChangedEvent` 触发条件。

### 5. 设计质量

**[通过]** 服务边界与数据所有权清晰：`billing-service` 作为支付/退款唯一事实源，`outpatient-service` 作为医嘱事实源，执行侧服务只拥有执行事实，`ai-service` 只提供 AI 场景能力，不主动写业务状态。

**[通过]** 设计在复杂门诊流程中保持了职责分离，使用读模型、事件和服务间快照避免跨库 join；通过状态机、事件目录、API 表和归档矩阵把关键协作闭合到可实现程度。

**[通过]** 可测试性良好：跨服务事件、幂等键、状态机转移、Feign client、AI mock profile、Outbox/Inbox 和固定 endpoint 都能分别进行单元测试、契约测试和端到端联调验收。

**[轻微]** 设计文档体量较大，后续进入详细设计和编码时建议拆分为服务级契约文档、事件契约文档和前端 API client 文档，以降低实现团队定位成本；该问题不影响当前架构级 OOD 可行性。
