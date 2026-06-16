# OOD 设计方案审查报告（v24）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的核心类型形态与 Spring Boot 3 / Java 生态常规实现能力匹配。聚合根、实体、值对象、策略接口、读模型和事件负载的职责区分清晰，可分别映射为 Java class、interface、enum 或 record/DTO。

**[通过]** `NotificationRequestedPayload` 的事件来源与动作来源 XOR 规则可在 DTO validation、应用服务校验或专用值对象工厂中直接编码。事件来源要求 `sourceEventId/sourceEventType/sourceService` 同时存在且动作字段为空，动作来源要求 `sourceService` 加 `sourceActionId` 或 `sourceCommandId` 至少一个存在且事件字段为空，不依赖语言不支持的联合类型。

**[通过]** `MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`VisitCaseCreationPolicy` 等策略接口符合 Java 单继承、多接口实现的约束，可通过 Spring Bean 注入和场景枚举分派实现。服务间事件信封、Outbox/Inbox、通知矩阵和 AI completion 子矩阵均可用普通 DTO、枚举和值对象表达。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的能力均有 Spring Boot 3 与常用 Spring 生态覆盖：Spring MVC 提供 REST/SSE，Spring Data JPA 和 MySQL 支撑持久化，Spring Cloud Gateway 或等价网关支持 HTTP/WebSocket 路由，OpenFeign 支撑同步服务调用，Spring AI 支撑模型、Prompt、Embedding/RAG 和流式适配。

**[通过]** Outbox/Inbox、RabbitMQ topic exchange、HTTP poller 备选、JWT、Knife4j、Vite/Nginx 代理、Vue 3/Pinia/Axios 等技术假设合理，未要求超出常见库能力的语言或运行时特性。

**[通过]** `/ws/session-control` 被明确定位为 `api-gateway` 本地 WebSocket handler，握手、JWT 校验、心跳、重连、权限版本补偿查询、Vite/Nginx `/ws` 代理和与 `/ws/notifications` 的并存关系均可由标准 WebSocket 与网关能力实现。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Java/Spring 的异常处理模型兼容。参数错误、权限错误、状态冲突、跨服务不可用和 AI 降级分别映射到 HTTP 状态码、统一错误码、全局异常处理和业务状态，不依赖异常控制跨服务事务。

**[通过]** 并发与一致性设计采用本地事务、Outbox/Inbox、幂等键、事件重试和死信治理，符合微服务常见实现方式。设计避免跨服务长事务，并对重复事件、旧版本、缺读模型、死信和补偿路径给出可实现约束。

**[通过]** AI 流式完成的默认行为被收敛为刷新业务读模型，只有 `MEDICAL_RECORD_DRAFT_COMPLETED`、`IMAGE_ANALYSIS_COMPLETED`、`AI_SCHEDULE_DRAFT_COMPLETED` 三类 completion 通知可由合法 producer 在本地 final 写回后显式发布 `NotificationRequestedEvent`，该规则可用事件 consumer、状态检查和 producer 白名单实现。

**[通过]** 资源管理方案可行。SSE/WebSocket 连接、心跳、断线补拉、流式 fragment 持久化、文件/影像附件引用、数据库 schema 和迁移目录均有明确边界。

### 4. 设计一致性

**[通过]** 本轮针对上一轮问题形成了闭合修订。`NotificationRequestedEvent` 在 DTO、关键事件表、P0 脚本、WebSocket 通知设计和契约测试中统一为来源 XOR 规则，并补充了 `AI_HIGH_RISK`、`CASE_ARCHIVE_READY`、`AI_SCHEDULE_DRAFT_COMPLETED` 的最小 payload 示例和非法 producer/缺来源/来源冲突负例。

**[通过]** 通知触发矩阵被声明为唯一通知生成清单，并逐项覆盖事件目录中“通知投递=是”的事件。对不独立生成通知的挂号创建、挂号支付、AI completion 默认场景和权限变化，设计说明了合并覆盖、仅读模型或控制通道处理方式，避免重复生产通知。

**[通过]** 权限即时刷新设计前后一致。`PermissionChangedEvent` 不进入普通通知体系，不生成 `NotificationRecord` 或未读数；即时前端响应通过 `/ws/session-control` 的 `AUTH_PERMISSION_REFRESH` 控制消息实现，并由前端 `sessionControlStore`、`authStore`、`permissionStore` 处理。

**[通过]** P0 最短脚本与病案归档 `READY` 数据条件已对齐。设计明确 P0 不进入退款、退药、人工处理、医技取消、更正、当前 visit 死信 blocking 或日结调整；检查或检验二选一即可，处置和处方必须完成，正式病历必须 `CONFIRMED`，AI 降级、RAG 未命中和通知在线投递失败可作为 warning，经 `confirmWarnings=true` 归档。

### 5. 设计质量

**[通过]** 服务职责划分遵循单一职责原则。认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历病案、AI、通知、运维和网关各自拥有数据与业务边界，跨服务协作通过明确的同步 API、事件和读模型完成。

**[通过]** 抽象层次符合架构级 OOD 目标。设计没有退化为字段级实现规格，但对高风险协作点提供了足够可编码的约束，包括事件 payload、producer/consumer、幂等键、失败处理、通知目标计算、P0 验收断言和工程里程碑。

**[通过]** 工程实施里程碑增强了可落地性。三阶段拆分明确了服务骨架优先级、必须可运行 API、事件/schema/seed、前端页面和允许 mock 边界，同时保持最终微服务独立部署要求，不把完整交付能力降级为 API 桩。

**[轻微]** 方案规模较大，后续详细设计阶段建议把通知触发矩阵、关键事件表和 P0 READY 条件抽取为可测试的契约清单或测试 fixture，降低人工同步维护成本。该问题不影响当前架构级设计通过。
