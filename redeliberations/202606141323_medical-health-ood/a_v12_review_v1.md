# OOD 设计方案审查报告（v12）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案采用 Spring Boot 3、Spring Data JPA、MySQL 与 Vue 3/TypeScript 的常规模块化单体形态，核心抽象以实体、枚举、应用服务、策略组件、读模型和 DTO 协作表达，可在 Java 类型系统与 JPA 实体模型中落地。`VisitCase`、`Registration`、`QueueTicket`、`PaymentRecord`、`RefundRecord`、`AiInteractionRecord`、`QualityFeedbackRecord` 等边界清晰，状态枚举与视图状态分离，未出现需要 Java 不支持的多继承、不可表达泛型关系或循环继承的设计。

**[通过]** 本轮重点修复的挂号详情、质量反馈文本、RAG 追溯字段和候诊票关系持有方均可按 Java class、enum、DTO 和 Repository 查询实现。`registrations` 不保存 `queueTicketId`，改由 `queue_tickets.registrationId` 唯一反查，避免双向一对一字段冲突，符合 JPA 中以一侧持有外键、另一侧通过查询或只读关联展示的实现方式。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的能力均在 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、JWT、Knife4j、Axios、Vue Router、Pinia 和 Element Plus 等常用生态覆盖范围内。分页查询、角色授权、乐观锁、唯一约束、DTO 校验、统一异常处理、MySQL JSON/text 字段、HTTP AI Client、模拟支付和 RAG 检索适配均属于常规可实现能力。

**[通过]** 本轮补充的 `GET /api/registration/list` 与 `GET /api/registration/{registrationId}` 可通过 Spring Data JPA Repository、Specification 或 QueryDSL 风格查询实现；`quality_feedback_records.feedbackText`、`ai_interaction_records` 的 RAG 字段可用 MySQL `text/json/varchar` 落库；按角色裁剪响应可在应用服务或 DTO assembler 中完成。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring MVC 全局异常处理、HTTP 状态码和统一响应模型匹配。401、403、404、409、503 等错误语义清楚，状态冲突通过乐观锁、状态条件更新、幂等号和唯一约束转换为 409，符合 Java/Spring 常见实现方式。

**[通过]** 并发与资源管理方案可落地。号源扣减、叫号唯一、重复支付、退款、发药、退药和归档等冲突使用事务、版本号、条件更新、幂等键和 MySQL 可空有效标记或生成列唯一索引兜底。AI/RAG 调用支持同步或异步实现，`AiInteractionRecord` 作为状态真相，失败降级和补偿链路可在 Spring 服务层中实现。

### 4. 设计一致性

**[通过]** 本轮要求的患者端长流程恢复契约已经闭合：挂号列表明确筛选字段、本人过滤、分页项、待支付/已支付候诊/已取消/退款中/已完成状态响应、可执行动作、不可执行原因和 403/404/409 行为；挂号详情补充刷新后继续支付、从挂号记录跳转支付、支付成功后查询 `visitCaseId`、`queueTicketId`、`queueTicketNo` 的规则；前端 `registrationStore` 和长流程恢复规则也与后端契约一致。

**[通过]** 质量反馈字段口径已统一。`QualityFeedbackRecord`、患者反馈接口、AI 采纳反馈接口、管理端反馈列表和 `quality_feedback_records` 字段表均使用 `feedbackText` 保存患者文本说明或补充说明，并区分患者评价的 `score + feedbackText` 与 AI 采纳反馈的 `adoptionStatus/modifyReason/riskHandlingResult`。

**[通过]** RAG / 知识库追溯要求与 AI 调用记录已对齐。`AiInteractionRecord` 和 `ai_interaction_records` 均包含 `knowledgeVersion`、`retrievedEntryRefsJson`、`ragContextSummary`、`retrievalTraceRef`，同时说明了未启用 RAG 时可为空、启用 RAG 时的必填规则，以及患者、医生/医技、管理员侧展示裁剪。

**[通过]** `Registration.queueTicketId` 的口径冲突已修正。方案在领域描述、状态机、字段表、关系持有方规则、挂号列表/详情、支付成功响应和医生队列中统一为 `QueueTicket.registrationId` 持有一对一关系，挂号侧仅返回反查得到的候诊票信息。

### 5. 设计质量

**[通过]** 职责划分维持模块化单体内的清晰边界：认证、基础资料、预问诊分诊、挂号候诊、坐诊、医技、处置、处方、支付退款、药房、病历病案、AI、质量反馈各自有明确应用服务和持久化边界。`VisitOverview` 与 `AvailableAction` 作为读模型支撑长流程恢复，避免前端根据本地状态推断业务动作。

**[通过]** 抽象层次适合架构级 OOD。方案没有过度下沉到完整方法签名或代码实现，但关键实体、状态、接口、字段表、异常、并发和前端恢复规则足以指导后续详细设计和编码。核心服务依赖方向基本从接口层到应用服务、领域策略、Repository/基础设施，未发现阻塞实现的循环依赖。

**[通过]** 可测试性较好。应用服务、状态策略、AI Client、RAG 适配、支付退款、挂号支付成功补偿、队列叫号、质量反馈和长流程恢复均可通过 mock Repository、mock AI Client、事务集成测试和接口测试隔离验证。
