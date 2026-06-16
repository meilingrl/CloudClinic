# OOD 设计方案审查报告（v27）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案中的核心抽象可用 Java / Spring Boot 常规类型形态表达：聚合根、实体、值对象、状态枚举、策略接口、适配器、应用服务和事件 payload 均符合 Java 单继承、多接口实现、泛型 DTO、JPA Entity 与 Spring Bean 的能力范围。

**[通过]** `AiScenarioService`、`MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`VisitCaseCreationPolicy`、`SpringAiGateway` 等抽象以 interface 或 adapter 形式划分职责，可在 Java 类型系统中编码；业务服务只依赖场景化客户端，不依赖 Spring AI 底层模型类型，依赖方向可实现。

**[通过]** 多状态对象采用主状态字段加子状态字段的设计，例如 `DispenseRecord.status + dispenseReturnStatus`、`ScheduleSuggestionDraft.generationStatus/draftStatus/applyStatus`、`TreatmentOrder.status + manualReviewStatus`，比通过继承层级表达状态更适合 JPA 与 REST DTO。

**[轻微]** `PrescriptionAiReviewRecord` 在核心抽象和 API 中已有职责、状态和 final 写回规则，但未在唯一状态枚举表中单独列出审核记录状态。后续详细设计时可补充 `GENERATING / READY_FOR_CONFIRM / PARSE_FAILED_REVIEWABLE / CONFIRMED / SUPERSEDED` 等枚举口径，便于前后端 DTO 与数据库状态字段统一。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的能力均在 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Security/JWT、OpenFeign、Spring AI、Knife4j、MySQL、Vue 3、Pinia、Axios、Element Plus 及常见消息/Outbox 生态覆盖范围内。

**[通过]** SSE、WebSocket、REST、JWT、Feign service token、Outbox/Inbox、死信重放、文件/对象存储、向量索引、Prompt 模板和 mock AI 均有成熟实现路径。对教学环境中模型或向量库能力不足的情况，方案通过 Spring AI 适配层、mock profile 和模拟流式输出保留一致的业务契约，假设合理。

**[通过]** 方案没有要求 Java/Spring 生态难以支持的运行时能力；多服务独立 schema、Knife4j 分组、Docker Compose、健康检查和网关聚合均是可落地的工程组织方式。

**[轻微]** 事件投递同时允许 RabbitMQ 或教学版 HTTP outbox-poller。后续实现规范中宜固定 P0 默认实现和表结构字段，减少不同小组在 broker 与 poller 之间切换时产生的契约差异。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring MVC 全局异常处理、统一响应结构和 HTTP 状态码模型匹配；业务状态冲突、权限错误、AI 错误、跨服务不可用和事件失败均有可编码的错误码或状态分支。

**[通过]** 并发控制使用数据库唯一约束、乐观锁、状态条件更新、幂等键和事件版本，符合 MySQL + JPA + Spring 事务边界能力。方案未假设跨库分布式事务，而是通过本地事务、Outbox/Inbox、事件重试和补偿闭合跨服务一致性，可行。

**[通过]** AI 流式响应以 `AiStreamSession`、`AiStreamFragment`、SSE、状态查询、片段补拉、final 查询和 `streamAccessToken` 表达，能用 Spring MVC/Spring WebFlux 风格的 SSE 或 Servlet async 实现；前端 Pinia 状态恢复、取消和补拉也可编码。

**[通过]** 资源管理方面，WebSocket 会话不作为业务事实，只保留运行时 registry；文件和影像使用引用、缩略图和授权下载 token；归档保存快照引用而不是复制大文件，符合教学项目的资源管理边界。

**[轻微]** 个别流式响应字段命名仍有局部差异，例如影像分析 API 使用 `sessionId`，多数其他 AI 流式入口使用 `aiStreamSessionId`。这不影响可行性，但详细 API 设计时建议统一字段名或明确兼容别名。

### 4. 设计一致性

**[通过]** 服务边界、数据所有权和依赖方向清晰：`billing-service` 是支付/退款事实源，`outpatient-service` 是医嘱事实源，`ai-service` 是 Spring AI 和流式会话事实源，`notification-service` 只负责通知落表和推送，不参与业务状态决策。

**[通过]** 本轮重点问题已闭合：处方 AI 审核补齐了流式/非流式双模式、`PrescriptionAiReviewRecord`、`AiStreamCompletedEvent(scene=PRESCRIPTION_REVIEW)` 业务键、final 写回、解析失败和医生确认前置；通知触发矩阵对 `TreatmentExecutionRecordCorrectedEvent`、`PrescriptionRefundCompletedEvent` 等投递事件补齐生成规则；处置任务主链路统一为 `accept -> start -> complete`，完成接口前置为 `IN_PROGRESS`。

**[通过]** 事件目录覆盖矩阵、关键事件表、通知触发矩阵、AI completion 通知子矩阵、P0 验收矩阵和最小演示路径之间基本保持同一口径。`AiHighRiskDetectedEvent`、`AiStreamCompletedEvent`、`NotificationRequestedEvent` 的职责拆分明确，避免了高风险通知和流式完成通知双路径生成。

**[通过]** P0 与最终交付口径拆分清楚：P0 是全服务独立部署下的最短业务脚本，不再削弱最终完整交付能力；Prompt/RAG、影像 AI、AI 排班、退款、发票日结、运维死信等被明确为最终必过能力。

**[轻微]** 通知触发矩阵中少数幂等键示例使用 `treatmentTaskId`、`dispenseId` 等展示名，而事件 payload 多使用 `taskId`、`dispenseRecordId`。语义可理解，不阻塞；后续接口规格可统一字段名，降低联调误解。

### 5. 设计质量

**[通过]** 方案职责划分较完整，关键业务事实源与读模型边界明确，避免了跨服务直接 join、跨服务写表和事件/同步双路径写入造成的状态竞争。对于退号、退药、未发药退款、处置人工处理、AI final 写回等容易出错的链路，均给出了唯一默认路径或明确补偿口径。

**[通过]** 抽象层次符合架构级 OOD 目标。设计覆盖服务、聚合、状态机、事件、API 契约、前端 store、部署与验收，不陷入字段级实现细节，同时足以指导后续详细设计和编码。

**[通过]** 可测试性较好。幂等键、事件 payload、producer/consumer、状态前置、错误码、P0/P1 验收矩阵、通知来源 XOR、非法 producer、死信重放和权限版本刷新均可转化为契约测试、集成测试或冒烟脚本断言。

**[通过]** AI 能力被隔离在 `ai-service` 与业务审核/确认流程之间，AI 输出不直接推进正式医疗状态；解析失败、降级、人工确认、风险通知和 RAG 命中记录均有可追踪设计，符合需求中“AI 辅助、人工确认”的约束。

**[轻微]** 方案整体规模较大，服务与事件数量对教学团队实现压力较高。设计已通过 P0/P1/P2 和阶段里程碑缓解风险；后续详细实施时应继续保持阶段验收脚本优先，避免在完整功能铺开前丢失主链路可运行性。
