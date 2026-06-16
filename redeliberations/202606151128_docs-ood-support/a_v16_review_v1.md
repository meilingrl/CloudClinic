# OOD 设计方案审查报告（v16）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案中的核心抽象使用实体、值对象、策略接口、运行时组件、事件和值枚举等形态表达，符合 Spring Boot 3 / Java 后端常见类型系统能力；各服务内采用 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，不要求跨服务共享 JPA 实体，避免了类型边界穿透。

**[通过]** `MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`VisitCaseCreationPolicy`、`AiScenarioService` 等抽象以接口表达可替换策略和场景契约，符合 Java 单继承、多接口实现的约束；`MedicalRecordDraftStatus` 与 `MedicalRecordStatus` 分离后，草稿态和正式病历态不再混入同一枚举。

**[通过]** 事件信封、DTO、状态枚举、读模型和聚合根之间的关系可通过普通 Java 类、enum、interface、JPA Entity、Repository 和服务客户端实现；设计未依赖 Java 类型系统无法表达的多继承、动态字段强反射或跨语言类型共享。

**[轻微]** 方案中部分状态枚举规模较大，后续详细设计时可按服务内 bounded context 拆分 enum 文件和状态迁移策略类，避免单个状态机类过大；这属于实现组织优化，不影响架构可行性。

### 2. 标准库与生态覆盖

**[通过]** 方案所需能力均有 Spring 生态或常用基础设施覆盖：REST/Spring MVC、Spring Data JPA、MySQL、JWT、Spring Cloud Gateway、OpenFeign 或 REST client、Knife4j/OpenAPI、Actuator、Docker Compose、RabbitMQ 或 Outbox 轮询、WebSocket、SSE、Redis/MinIO/向量库可选集成均是合理技术假设。

**[通过]** AI 能力统一收敛到 `ai-service` 并通过 Spring AI 封装 ChatClient、Prompt、Embedding、VectorStore、结构化输出和 streaming API；业务服务只依赖场景化 API，不直接依赖裸 HTTP 模型调用，符合需求中对 Spring AI 集成方式的约束。

**[通过]** v16 对上一轮重点问题的生态与接口假设已补齐：病历生成拆为启动、final 回写、草稿编辑和正式保存；手动开票补充了 `POST /api/billing/charge-bills/{id}/invoices`；退药退款不再通过支付成功事件表达，统一进入退款、退药和日结调整事实源。

**[轻微]** 如果教学实现不启用 RabbitMQ，HTTP poller 模式需要在后续实现规范中明确订阅方配置和投递超时默认值；当前设计已给出事件信封、Inbox/Outbox 与失败治理，足以支撑架构级实现。

### 3. 语言特性可行性

**[通过]** 错误处理策略以 HTTP 状态码、统一错误码、业务冲突 409、跨服务不可用 503、AI 降级和事件死信治理表达，符合 Spring Boot 全局异常处理、Controller Advice、事务边界和重试机制的实现方式。

**[通过]** 并发设计采用数据库唯一约束、乐观锁版本、状态条件更新、幂等键、Outbox/Inbox、事件版本和业务唯一键；这些均可在 Java/Spring/JPA/MySQL 中实现，不依赖不可控的分布式事务。

**[通过]** 资源管理方案将 WebSocket 会话限定为运行时状态，SSE 流式片段持久化为 `AiStreamFragment`，大文件通过 MinIO 或本地文件服务引用，归档保存快照引用而非复制大文件，符合后端资源管理与前端代理能力。

**[通过]** 微服务包结构、schema 独立、migration 目录、网关 route、Feign base-url、service token、profile 和 Docker Compose 部署设计清晰，符合 Spring Boot 多服务工程组织方式。

**[轻微]** service token 默认共享密钥方案适合教学演示；若未来提高安全等级，可按方案中预留方向切换为集中签发或 mTLS，但这不影响当前需求范围内的可行性。

### 4. 设计一致性

**[通过]** 服务边界、数据所有权和依赖方向整体一致：`billing-service` 是支付/退款/发票/日结事实源，`outpatient-service` 是医嘱事实源，`prescription-service` 派生 `PrescriptionPaidEvent`，`pharmacy-service` 只消费处方支付派生事件建发药记录，避免双源触发。

**[通过]** v16 对病历生成闭环描述一致：`POST /api/medical-records/drafts/generate` 只启动 AI 病历生成并创建/更新草稿；流式 final 通过 completion 或 final 回写接口幂等进入同一草稿；医生编辑后达到 `READY_FOR_CONFIRM`，再由 `POST /api/medical-records` 保存正式病历。

**[通过]** 正式病历与 AI 草稿职责分离一致：`MedicalRecordDraft.status` 承担 AI 生成和编辑态，`MedicalRecord.status` 只表达 `CONFIRMED/ARCHIVED_READONLY/SUPPLEMENTED/VOIDED`，归档检查判断正式病历而非草稿态。

**[通过]** 退药退款事实源一致：退药不再出现在 `PaymentSucceededEvent.businessType` 中，退药退款由 `RefundRecord`、`RefundSucceededEvent(businessType=PHARMACY_RETURN)`、`PharmacyReturnCompletedEvent` 和必要的 `SettlementAdjustment` 表达；如果未来有补收，方案要求单独建模完整链路。

**[通过]** 发票手动生成与自动开票、补打、作废、日结锁定和调整归属形成闭环；`ChargeBill.invoiceStatus` 的流转也被纳入接口副作用。

**[轻微]** 方案内容较全面，后续详细设计可把事件目录、状态机和 API 表拆分为按服务维护的设计文档，以降低实现团队查找成本；这不构成设计一致性阻塞。

### 5. 设计质量

**[通过]** 职责划分整体遵循单一职责原则：AI、通知、收费、药房、病历病案、医技、处置、处方、门诊、挂号和基础目录均有明确事实源和协作方式。

**[通过]** 抽象层次符合架构级 OOD 设计目标。方案没有停留在泛泛模块名，而是给出了关键聚合、状态、事件、API、幂等、补偿和部署约束；同时未强行规定所有字段和方法签名，保留了后续详细设计空间。

**[通过]** 可测试性较好。服务间通过 REST/Feign、事件、DTO 和场景化 AI API 协作，业务服务可 mock `ai-service`、`billing-service`、目录查询和事件消费者；状态机、幂等键和 Outbox/Inbox 均可做单元测试与集成测试。

**[通过]** 对教学项目复杂度有控制：默认 Docker Compose、静态 routes、静态 Feign/base-url、mock-ai profile 和 HTTP poller 替代方案降低了落地门槛，同时保留 RabbitMQ、向量库、集中 service token 和 mTLS 的扩展方向。

**[轻微]** 微服务数量较多，后续排期与实现阶段需要提供最小可运行切片和验收脚本优先级，避免学生团队一次性并行实现全部服务导致联调风险；当前设计已经包含最小验收脚本方向，不影响通过。
