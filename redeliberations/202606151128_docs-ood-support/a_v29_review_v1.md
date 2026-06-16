# OOD 设计方案审查报告（v29）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案中的核心抽象以 Spring Boot 3 / Java 生态中可直接落地的实体、值对象、策略接口、应用服务、Repository、事件 Adapter 和 DTO 边界表达。各服务独立持有聚合根与读模型，跨服务只传递 id、快照和事件信封，不共享 JPA 实体，符合 Java 单继承、多接口实现和 Spring 分层模型的约束。

**[通过]** `PrescriptionAiReviewRecord` 被建模为独立实体，`Prescription.status` 在确认前保持 `DRAFT`，AI 审核完成度只由 `reviewStatus` 和处方详情当前审核记录表达，避免了处方主状态与审核记录状态的双事实源。审核记录的 `GENERATING`、`READY_FOR_CONFIRM`、`PARSE_FAILED_REVIEWABLE`、`FAILED_RETRYABLE`、`CANCELLED`、`SUPERSEDED`、`CONFIRMED_BOUND` 等状态可用 Java enum 或受控状态机实现。

**[通过]** `MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`VisitCaseCreationPolicy` 等策略接口形态符合 Java interface 与 Spring bean 注入能力，能够支持检查/检验共享规则、处置独立规则和事件重放/补偿复用。

**[轻微]** 方案中状态枚举数量较多，后续详细设计时建议按服务内包划分枚举并避免跨服务直接复用 enum 类，以免微服务之间形成编译期耦合。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的能力均在 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Cloud Gateway、OpenFeign、Spring AI、MySQL、RabbitMQ 或 HTTP outbox-poller、WebSocket/SSE、Knife4j、Vue 3、Pinia、Axios 和 Element Plus 等常用生态覆盖范围内。

**[通过]** Outbox/Inbox、幂等键、死信、重放、service token、网关路由、服务级 Knife4j 文档、独立 schema、健康检查和 Docker Compose 静态服务名等工程能力都有成熟实现路径，适合作为教学微服务落地方案。

**[通过]** AI 流式响应、Prompt/RAG、Embedding、向量检索和模拟模型通过 `ai-service` 与 Spring AI 统一封装，业务服务不依赖裸 HTTP 模型调用或具体供应商 SDK，生态假设合理。

**[轻微]** 对向量库和对象存储允许 mock 或本地文件实现，符合教学项目边界；最终实现文档中仍应明确默认选型与最小运行 profile，避免学生在环境搭建时产生歧义。

### 3. 语言特性可行性

**[通过]** 错误处理策略使用统一错误码、全局异常处理、业务错误返回、幂等重复返回原结果、冲突返回 409 等方式，符合 Spring MVC 与 Java 后端常见实践。

**[通过]** 并发和一致性设计采用本地事务、Outbox/Inbox、事件幂等、业务唯一键、Saga 补偿和读模型刷新，不要求跨库分布式事务，符合微服务实现约束。

**[通过]** 处方 AI 审核前置已固定为创建处方草稿、调用 `POST /api/prescriptions/{id}/ai-review`、获得当前版本匹配且 `reviewStatus=READY_FOR_CONFIRM` 的审核记录、确认时传入 `aiReviewRecordId`、支付、发药。P0 矩阵、最小验收脚本、P0 READY 数据条件和归档资料映射均已同步，且包含缺失或无效审核记录返回 `AI_REVIEW_REQUIRED` 的负例。

**[通过]** AI completion 通知采用动作来源 XOR 规则，`AI_SCHEDULE_DRAFT_COMPLETED` 的 `sourceActionId=schedule-draft-final:{draftId}:{finalVersion}` 与 `dedupeKey={sourceService}:{sourceActionId}:{notificationType}` 在通知触发矩阵、子矩阵和 producer 校验规则中保持一致，可直接编码。

### 4. 设计一致性

**[通过]** 服务边界、数据所有权、依赖方向和事件目录保持一致：支付事实归 `billing-service`，处方支付后由 `prescription-service` 派生 `PrescriptionPaidEvent`，药房只消费该派生事件建待发药记录，避免支付事实双源触发。

**[通过]** 处方状态口径已收敛：处方确认前主状态保持 `DRAFT`，审核完成度不写入 `Prescription.status`；撤回前置、病案归档映射、P0 READY 条件、确认 API、列表/按钮口径均围绕 `PrescriptionAiReviewRecord.reviewStatus` 与当前审核记录引用表达。

**[通过]** P0 验收矩阵和最终完整交付验收矩阵分层清晰。最终完整交付矩阵明确继承 P0 主流程基线，并列出全服务独立运行、患者登录与预问诊分诊、挂号收费候诊、叫号接诊、检查/检验/处置、处方 AI 审核前置与确认、支付发药、正式病历保存、权限刷新、通知与归档基础闭环，再追加增强能力，满足完整交付闭包。

**[轻微]** 文档体量较大，后续拆分成服务契约、事件契约、验收脚本和状态机附录会更利于实现团队并行开发；该问题不影响当前架构级 OOD 的可行性。

### 5. 设计质量

**[通过]** 职责划分总体遵循单一职责：`ai-service` 统一封装 Spring AI 能力，`billing-service` 负责支付/退款/发票/日结事实，`notification-service` 负责普通通知落表与投递，业务服务各自持有领域事实。

**[通过]** 抽象层次符合架构级 OOD 要求，既给出服务边界、关键聚合、状态口径、事件协作和验收闭包，又没有强行下沉到字段级实现细节。关键争议点均具备可编码的唯一口径。

**[通过]** 设计便于测试：P0、最终完整交付、事件覆盖矩阵、通知 producer 校验、处方 AI 审核负例、权限刷新、归档 READY 数据条件和死信治理均有明确断言点，可转化为集成测试、契约测试和验收脚本。

**[轻微]** 微服务数量和事件覆盖面较大，对教学团队的实现成本较高；方案已通过 P0、P1/P2 和最终完整交付分层降低阶段风险，因此不构成阻塞。
