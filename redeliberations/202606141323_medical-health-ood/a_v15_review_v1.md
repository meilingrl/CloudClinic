# OOD 设计方案审查报告（v15）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案以 Java / Spring Boot 3 可直接表达的实体、值对象、枚举、应用服务、领域服务、Repository 和 DTO 组织对象模型。`VisitCaseStage`、`RegistrationStatus`、`ClinicalOrderStatus`、`PrescriptionStatus`、`PaymentStatus`、`RefundStatus`、`DispenseStatus`、`AiConfirmationStatus` 等均适合落为 Java enum；实体之间主要通过 id 外键、快照字段和 Repository 查询协作，避免了 JPA 深层级联导致的类型与生命周期耦合。

**[通过]** 继承与实现关系没有超出 Java 单继承和多接口实现能力。方案主要采用组合、服务编排和策略接口，例如 `VisitLifecyclePolicy`、`OrderAppropriatenessPolicy`、`PrescriptionPolicy`、`RefundPolicy`，均可用普通接口或 Spring Bean 实现。

**[通过]** 泛型需求集中在统一响应 `Result<T>`、分页响应、请求/响应 DTO 和读模型集合上，均在 Java 泛型系统和 Spring MVC JSON 序列化能力范围内。方案未依赖不可表达的高阶类型或运行期结构变更。

**[轻微]** `GET /api/registration/{registrationId}` 在补偿展示中允许 `registrationStatus=PAYMENT_CONFIRMED_QUEUE_PENDING` 作为展示口径，但 `RegistrationStatus` 枚举未把它定义为持久状态。设计已说明展示口径可固定且必须携带 `visitCaseStage=REGISTERED`、`queueTicketMissing`、`compensationPending` 等字段，因此不阻塞实现；详细设计时建议将该值明确为响应 DTO 的展示状态字段，而不是复用持久枚举。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的能力均在 Spring Boot 3、Spring MVC、Spring Data JPA、Bean Validation、JWT、Knife4j、MySQL、Vue 3、Element Plus、Axios、Pinia 的常规覆盖范围内。REST Controller、应用服务事务、JPA Repository、乐观锁、全局异常处理、角色鉴权和 Swagger 文档均为成熟实践。

**[通过]** MySQL 条件唯一约束采用可空 `activeFlag` 或生成列方案，符合 MySQL 唯一索引对 `NULL` 的处理方式；并发兜底同时使用状态条件更新、乐观锁、唯一约束和幂等号，生态上可落地。

**[通过]** AI 调用、RAG 追溯、模拟支付、退款、发票补打、药房发药等能力均以业务表和 HTTP Client / Service 封装表达，不要求真实 HIS、医保、PACS、支付或设备 SDK，符合教学项目边界。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring Boot 全局异常处理机制匹配。方案区分 400、401、403、404、409、503 和降级 200，并要求统一包装错误码、消息、traceId、可重试标志；业务状态冲突使用 409，可由自定义业务异常和 `@ControllerAdvice` 实现。

**[通过]** 并发设计与 Java / Spring 事务模型兼容。号源扣减、叫号唯一、重复支付、重复退款、结果保存、处方确认、发药、退药和归档等关键点均有乐观锁、唯一约束、状态条件更新、幂等号或事务边界要求。

**[通过]** 资源管理与模块组织可行。AI Client、RAG 适配、JWT 工具、Repository 和应用服务均可作为 Spring Bean 管理；文件或对象存储只保存引用，不要求复杂本地资源生命周期。

**[通过]** 模块 / 包结构符合模块化单体实现方式。身份权限、基础资料、挂号候诊、坐诊、医技、处置、处方、支付退款、药房、病历病案、AI、质量反馈各自有清晰边界，可在单体内按包组织并由应用服务编排。

### 4. 设计一致性

**[通过]** 本轮要求的处方草稿编辑 / 撤回链路已经补齐。设计新增 `PUT /api/prescription/{prescriptionId}`、`DELETE /api/prescription/{prescriptionId}` / discard、`POST /api/prescription/{prescriptionId}/withdraw`，并同步说明状态校验、`detailVersion/detailHash`、旧 AI 审核失效、未支付费用取消、已支付转退款或退药、响应刷新字段和典型 409 场景。

**[通过]** AI 用药建议“拒绝但不开方”链路已经有独立入口。`POST /api/ai/medication-suggest/{aiRecordId}/decisions` 覆盖 `ACCEPTED`、`MODIFIED`、`REJECTED`、`IGNORED`，并明确全部拒绝或忽略时不创建空处方，只写 `MedicationSuggestionDecision`、更新 `AiInteractionRecord.confirmationStatus` 并生成 `QualityFeedbackRecord`。

**[通过]** `VisitCaseStage.REGISTERED` 临时态的异常恢复规则已经闭合。挂号详情、就诊概览、actions、支付响应、医生队列过滤、患者提示、补偿阈值、人工补建候诊票接口、退号退款分支和字段表补偿状态均已形成一致口径。

**[通过]** 检查、检验、处置医嘱撤回已经统一为 `POST /api/orders/{orderType}/{orderId}/cancel-or-refund`，覆盖未支付取消费用、已支付未接收任务取消并创建退款、已接收 / 已完成禁止或人工审核、退款失败锁定、幂等、状态版本、任务联动和统一响应刷新字段；旧处置接口被明确为兼容委托。

**[通过]** 总体状态机、子流程状态机、接口响应字段、前端 `availableActions` 和异常矩阵之间形成闭环。支付、退款、发药、退药、归档和质量反馈不再散落在各业务模块中各自表达。

### 5. 设计质量

**[通过]** 职责划分总体遵循单一职责。`VisitCase` 只承载就诊主线和归档条件，检查 / 检验 / 处置 / 处方 / 支付 / 退款 / 发药分别维护独立生命周期，`VisitOverview` 与 `AvailableAction` 作为读模型承载前端恢复和动作判断。

**[通过]** 抽象层次与教学项目规模匹配。方案保留模块化单体，避免微服务过早拆分；同时通过应用服务、领域策略、状态机和读模型确保后续可扩展。

**[通过]** 方案便于后续详细设计和编码。核心接口已有请求字段、响应字段、状态校验、错误场景、幂等和刷新目标；核心表字段、枚举、关系持有方和索引约束也足以指导 Spring Data JPA 与 MySQL 设计。

**[通过]** 可测试性较好。关键策略和应用服务可按状态机规则进行单元测试；支付补偿、处方审核基线、医嘱撤回、用药建议决策、退款闭合、病案归档等可通过服务层集成测试覆盖；AI Client 可 mock 或替换为模拟服务。
