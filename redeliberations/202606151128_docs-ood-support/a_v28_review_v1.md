# OOD 设计方案审查报告（v28）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案以 Spring Boot 3 微服务为落地形态，核心类型按聚合根、实体、值对象、状态枚举、策略接口、读模型和事件 DTO 分层表达，能够映射到 Java class、interface、enum、JPA entity、DTO 和 Spring Bean。`VisitCaseCreationPolicy`、AI 场景客户端、服务间 Feign client、Outbox/Inbox adapter 等抽象均符合 Java 单继承、多接口实现和 Spring 依赖注入能力。

**[通过]** v28 已为 `PrescriptionAiReviewRecord` 和 `ImageAiAnalysisRecord` 建立独立状态字段，并区分 `reviewStatus`、`parseStatus`、`overlayStatus` 等不同语义字段，避免把同一对象的生成、解析、复核和展示状态混为一个不可实现的枚举。

**[通过]** 内部收费同步命令被表达为受控 REST API、DTO、错误码、幂等键和 service scope，调用方与事实源服务关系清晰，可通过 Controller、Application Service、Domain Service、Repository 和 Feign client 直接编码。

**[轻微]** `ChargeBill` 状态在内部取消接口前置中出现 `CREATED/WAIT_PAY`，而状态表也同时保留 `CREATED` 与 `WAIT_PAY`。两者可实现，但后续详细设计应明确创建后是否存在短暂 `CREATED` 初始化态，还是创建即进入 `WAIT_PAY`，以减少实现分支。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 REST、OpenFeign、JWT、Spring Security 风格授权、Spring Data JPA、Flyway/Liquibase、MySQL、RabbitMQ 或 HTTP outbox-poller、SSE/WebSocket、Knife4j、Spring AI、Prompt/RAG/Embedding/VectorStore 等能力均处于 Spring Boot 3 与常见 Java 生态覆盖范围内。

**[通过]** Outbox/Inbox、幂等记录、事件投递明细、死信重放、健康检查、配置 profile、Docker Compose、服务间 HMAC service token 等基础设施设计可用标准库和常用组件实现，没有要求语言或生态不支持的事务模型。

**[通过]** 影像 overlay 采用版本化 JSON schema 表达，适合使用 Jackson、JSON column 或文本字段持久化，并可由前端 Vue/Canvas/SVG overlay 层展示；方案未要求真实 PACS、真实医学影像模型或复杂二进制处理作为核心依赖，符合教学项目边界。

### 3. 语言特性可行性

**[通过]** 错误处理策略以统一错误码、全局异常处理、状态冲突错误和可重试动作表达，符合 Spring MVC + Validation + ControllerAdvice 的实现方式。服务间鉴权错误、业务状态错误、幂等冲突和版本冲突都有可编码返回。

**[通过]** 并发与一致性设计采用本地事务、Outbox/Inbox、幂等键、乐观版本、业务唯一键和补偿任务，避免跨服务分布式事务；这与 Java/Spring 常见微服务并发模型兼容。

**[通过]** AI 流式 final 的处理由业务服务消费 `AiStreamCompletedEvent` 后幂等写回，前端只读取 SSE 片段和恢复 URL，不直接写业务库；该设计能够用 Spring WebFlux/SseEmitter/WebSocket、事件消费者和事务边界实现。

**[通过]** 资源管理方案清楚区分服务 schema、对象存储/示例图片引用、流式会话、通知会话、Outbox/Inbox 表和运维重放入口，未要求跨服务 JPA join 或跨库事务。

### 4. 设计一致性

**[通过]** v28 已补齐 `billing-service` 的内部建单与取消未支付收费单 API：`POST /internal/billing/charge-bills` 和 `POST /internal/billing/charge-bills/{id}/cancel-unpaid` 明确了请求字段、响应字段、幂等、service scope、错误码和事件副作用。挂号建单、未支付退号和处方未支付撤回都收敛为同步命令优先的唯一默认路径，避免事件消费与同步命令双路径写入。

**[通过]** P0 处方链路已显式要求“创建处方草稿 -> `POST /api/prescriptions/{id}/ai-review` 生成当前版本 `READY_FOR_CONFIRM` 审核记录 -> 医生确认处方 -> 支付 -> 发药”。处方确认 API 也强制引用当前版本审核记录，并默认关闭人工 AI 旁路，解决了 P0 脚本与确认前置条件不一致的问题。

**[通过]** `PrescriptionAiReviewRecord` 的状态口径已进入核心抽象、API、唯一状态枚举表、跨服务事实源状态表、AI 场景矩阵和 P0 验收矩阵。状态流转覆盖 `GENERATING`、`READY_FOR_CONFIRM`、`PARSE_FAILED_REVIEWABLE`、`FAILED_RETRYABLE`、`CANCELLED`、`SUPERSEDED`、`CONFIRMED_BOUND`，并说明处方版本变化、重复审核、确认绑定和人工说明规则。

**[通过]** `ImageAiAnalysisRecord` 已补齐 `reviewStatus`、`overlayStatus`、流式恢复字段、final 写回规则、overlay 解析失败、复核动作 `ADOPT/MODIFY/REJECT`、版本字段、结果草稿采纳映射和状态表条目。接口、状态机、AI 场景矩阵和归档/前端展示口径基本一致。

**[轻微]** 最小验收脚本正文中有一处处方链路描述仍从“处方支付事实”开始，而 P0 独立部署表和 P0 验收矩阵已更完整地写明 AI 审核前置。该处不影响总体设计可行性，但后续可把脚本文本也改成完整步骤，避免实现者只读该段时漏掉 AI 审核调用。

### 5. 设计质量

**[通过]** 服务边界以事实源和业务职责划分，认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI、通知和运维各自拥有数据，依赖方向总体单向，避免跨服务共享实体和直接写表。

**[通过]** 设计在架构级别提供了足够的可编码契约：服务边界、关键 API、DTO 核心字段、状态机、事件、错误码、幂等、验收矩阵、前端 store 分工、部署和联调切片均有覆盖，能够指导后续详细设计和实现。

**[通过]** 抽象层次基本合适。AI 能力作为统一 `ai-service` 和场景入口封装，不把 Spring AI、Prompt、Embedding、VectorStore 细节泄漏给业务服务；业务服务只绑定可审核、可追踪的 AI 记录，符合“AI 辅助，人工确认”的需求定位。

**[通过]** 可测试性良好。P0 矩阵、最终完整交付矩阵、状态机前置、错误码、幂等键、事件断言和 source XOR 契约测试都为单元测试、契约测试和端到端脚本提供了明确切入点。mock AI profile 也便于在教学环境中稳定验收。

**[轻微]** 设计文档体量较大，修订历史较长。进入详细设计阶段时，建议把核心 API、状态机、事件和验收矩阵抽取为可维护的附录或接口清单，减少实现团队在正文与修订说明之间来回定位的成本。
