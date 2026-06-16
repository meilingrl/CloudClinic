# OOD 设计方案审查报告（v22）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中聚合根、实体、值对象、接口、策略、状态枚举和基础设施组件的类型形态与 Spring Boot 3 / Java 生态的常规面向对象实现方式匹配。`AiScenarioService`、`VisitCaseCreationPolicy`、`MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy` 等抽象使用 interface 表达稳定契约，业务实体和读模型边界清晰，未要求 Java 类型系统无法表达的多继承或动态类型能力。

**[通过]** 设计将状态机枚举、事件信封、DTO、payload 值对象、Outbox/Inbox 记录、投递明细和业务聚合拆分为可编码对象。多服务之间只传递 id、快照和事件，不共享 JPA 实体，符合 Java + Spring Data JPA 在微服务边界下的类型约束。

**[轻微]** 设计文件中类型和状态数量较多，后续详细设计阶段宜按 bounded context 建立统一枚举命名和共享测试夹具，避免实现时出现同名状态在不同服务内语义漂移。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖能力均可由 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Cloud Gateway/OpenFeign、Spring Security/JWT、Spring AI、MySQL、RabbitMQ 或 HTTP poller、Knife4j、Vue 3、Pinia、Axios、SSE/WebSocket 等常用生态覆盖。Outbox/Inbox、幂等、service token、API 文档聚合、SSE 流式、WebSocket 通知和 RAG/VectorStore 均有可行实现路径。

**[通过]** HTTP poller 模式已补齐 `NEW -> PUBLISHING -> PUBLISHED/PARTIAL_FAILED/FAILED/DEAD_LETTERED` 状态和 `outbox_delivery` handler 级投递明细，避免依赖单一总状态覆盖多订阅方投递结果。该方案可用数据库表、定时任务和服务间 HTTP 实现，也可切换到 RabbitMQ 传输层。

**[轻微]** 设计允许多种基础设施实现方式，详细实现时需要在项目模板中固定默认依赖版本与 profile，降低学生团队在 Spring AI、消息传输和向量存储适配上的配置分歧。

### 3. 语言特性可行性

**[通过]** 错误处理采用统一响应结构、业务错误码、重试/死信/补偿状态和幂等键，符合 Spring MVC 全局异常处理、事务边界和服务间调用的实现模式。设计没有假设 Java 异常可跨服务事务传播，也没有要求分布式事务。

**[通过]** 并发与资源管理方案可行。Outbox 与业务状态同事务提交，Inbox 去重，事件按业务版本处理乱序，SSE 片段按 sequence 补拉，WebSocket 会话只作为运行时索引，不作为业务事实。AI 流式会话、取消、final 写回和补拉均可通过数据库状态、事件和幂等命令实现。

**[通过]** 模块/包结构按 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，服务间使用 service token 和 scope 校验，符合 Java/Spring 项目组织方式。前端 Vue Router、Pinia、Axios 拦截器和 Element Plus 的职责划分也可落地。

### 4. 设计一致性

**[通过]** v22 对上一轮指出的通知事件来源字段冲突已完成全局收敛：P0 通知断言拆分为 AI 高风险事件触发路径和病案 READY 非事件业务动作路径；`NotificationRequestedPayload` 明确 `sourceEventId/sourceEventType/sourceService` 与 `sourceActionId/sourceCommandId` 的适用场景；最小验收脚本、通知触发矩阵和关键事件表保持一致。

**[通过]** `NotificationRequestedEvent` 的 producer 约束已按 `notificationType` 写入关键事件表，并要求 `notification-service` 与契约测试拒绝非法 producer。`AI_HIGH_RISK`、`CASE_ARCHIVE_READY`、`AI_SCHEDULE_DRAFT_COMPLETED` 的生产方与通知触发矩阵一致。

**[通过]** 挂号收费路径已收敛为同步调用 `billing-service` 创建挂号收费单，失败进入 `WAIT_PAY_BILL_PENDING` 并由后台补偿重试同一同步命令；`RegistrationCreatedEvent` 仅用于读模型、通知和预问诊绑定，不再作为收费建单触发源。服务依赖方向、Saga、API 响应、状态机和关键事件表口径一致。

**[通过]** 事件目录、覆盖矩阵、关键事件表、状态机和最小验收脚本形成闭环。P0 事件清单、`ChargeBillCreatedEvent` 必测口径、`CaseArchivedEvent`、`PermissionChangedEvent`、`NotificationRequestedEvent` 的触发步骤均有明确动作和断言。

**[轻微]** `AiStreamCompletedEvent` 的“需要提示时由场景归属业务服务显式发布 `NotificationRequestedEvent`”是可行扩展，但实现时必须严格执行通知触发矩阵的 producer 声明，否则容易在新增通知类型时重新产生双口径。

### 5. 设计质量

**[通过]** 服务职责划分符合单一职责原则。`billing-service` 是支付/退款事实源，`outpatient-service` 是医嘱事实源，`medical-tech-service`、`treatment-service`、`pharmacy-service` 是执行事实源，`ai-service` 封装 Spring AI，`notification-service` 只负责通知落表和投递，边界清晰。

**[通过]** 抽象层次适合架构级 OOD。方案没有停留在模块名称，而是补齐了核心聚合、状态、事件、API、幂等、补偿、归档、通知和联调验收口径；同时没有要求到具体 Java 字段和方法签名，符合架构级设计交付物的合理抽象度。

**[通过]** 可测试性较好。设计包含契约测试关注点、非法 producer 拒绝、P0 事件断言、Outbox/Inbox 查询与重放、幂等键、状态机前置条件、Mock AI profile、REST 补拉和 WebSocket 通知验证，支持按服务隔离测试和端到端脚本验证。

**[轻微]** 设计范围很大，后续实现宜优先沉淀事件信封、幂等记录、Outbox/Inbox、统一错误响应和 service token 作为共享工程模板，否则各服务重复实现容易出现格式偏差。
