# OOD 设计方案审查报告（v25）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的核心抽象均可映射到 Java / Spring Boot 3 常规类型形态：领域聚合和实体适合用 class，策略、场景客户端和状态策略适合用 interface，状态集合适合用 enum 或持久化字典。继承关系未依赖 Java 不支持的多继承；跨服务共享只传递 id、快照、DTO 和事件，不共享 JPA 实体，符合 Java 类型边界和微服务数据所有权约束。

**[通过]** `MedicalRecordDraftStatus`、`MedicalRecordStatus`、`ScheduleSuggestionDraft` 的多状态字段、Outbox/Inbox 状态、通知来源 XOR 字段和 AI completion 的 `sourceActionId` 模板均已形成可编码的枚举或值对象契约，不再出现本轮反馈中指出的未定义 `SKIPPED`、病历草稿 `DEGRADED_EDITABLE` 混用或排班完成通知模板分叉问题。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、Spring AI、JWT、Knife4j、MySQL、OpenFeign、WebSocket/SSE、Vue 3、Pinia、Axios 和 Element Plus 均属于标准教学项目或常用生态能力，能够覆盖 REST、流式响应、AI 调用封装、RAG、数据库持久化、接口文档、认证授权和前端状态管理。

**[通过]** Outbox/Inbox、HTTP poller、RabbitMQ 可选传输、handler 级投递明细、重放与跳过运维入口属于常见微服务可靠事件模式。设计没有假设无法由 Spring 生态或常规数据库表结构实现的中间件能力，并允许教学环境用数据库轮询或 mock AI 降级落地。

### 3. 语言特性可行性

**[通过]** 错误处理以统一错误码、全局异常处理、幂等键、重试、死信和补偿命令表达，适合 Spring MVC / Java 异常与响应模型。资源管理和连接管理可由 Spring 容器、JPA、Feign、SSE/WebSocket 基础设施承载。

**[通过]** 并发与一致性设计采用本地事务、Outbox 同事务提交、Inbox 幂等消费、乐观锁、版本号和 Saga 补偿，不依赖跨库分布式事务。AI 流式 session、片段序号、finalVersion 仲裁和医生编辑保护规则可用数据库唯一约束、事务和幂等键实现。

**[通过]** 模块与包结构按 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，并要求每个服务独立进程、独立 schema、独立 Knife4j 分组和独立 service token audience，符合 Spring Boot 微服务组织方式。

### 4. 设计一致性

**[通过]** 微服务边界、数据所有权、同步/异步通信边界、事件目录、状态机、关键 API、副作用和 P0 验收脚本之间形成闭环。设计明确支付事实、退款事实、处方已支付派生事件、AI 高风险通知、病案归档和权限变更的唯一事实源，减少了双源触发和循环依赖风险。

**[通过]** 本轮要求重点修订的三类问题已经闭合：Outbox 可归档口径使用 `PUBLISHED` 并在 HTTP poller 下检查 `outbox_delivery`；Inbox 可归档口径使用 `PROCESSED` 或 `SKIPPED_OLD_VERSION`，人工跳过由 `manualSkip/skipReason/archiveImpact/skippedBy/skippedAt` 编码；病历草稿降级不再新增未定义状态；三类 AI completion 通知均固定 `sourceActionId` 模板并由 `dedupeKey` 派生规则统一。

**[轻微]** 方案体量较大，后续详细设计阶段需要将各服务 API、事件和状态表拆分为服务级规格文档，以降低实现团队查找契约的成本。该问题不影响架构级 OOD 的可行性。

### 5. 设计质量

**[通过]** 职责划分整体符合单一职责：认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历病案、AI、通知和运维服务边界清晰；AI 能力被集中封装在 `ai-service`，业务服务只消费业务级 AI 结果或绑定 aiRecordId。

**[通过]** 设计提供了可测试的接口、事件、状态机、幂等键、P0/P1/P2 验收边界和契约负例。关键组件可通过接口 mock、事件重放、数据库状态断言和服务级 API 测试隔离验证，便于后续单元测试、契约测试和端到端联调。

**[通过]** 抽象层次与完整需求匹配。虽然微服务数量较多，但用户已明确要求微服务实际落地，设计也给出了最小独立部署、教学裁剪、mock AI、HTTP poller 和阶段性验收路径，未把复杂度无约束地推给实现阶段。
