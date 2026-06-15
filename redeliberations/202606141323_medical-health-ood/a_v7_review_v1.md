# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 当前设计使用 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Vue 3 和 TypeScript 作为实现环境，核心抽象可自然映射为 Java 实体、枚举、应用服务、Repository、DTO、Vue 页面组件、Pinia store 和 API client 模块。`VisitCase`、`InitialConsultationRecord`、`DiagnosisRecord`、`MedicalRecordDraft`、`RefundRecord`、`Prescription`、`TreatmentExecutionTask` 等对象边界清晰，不依赖 Java 类型系统不支持的多继承模型。

**[通过]** 应用服务与领域策略的职责拆分可通过普通 class、interface 和枚举实现。领域状态如 `VisitCaseStage`、`RefundStatus`、`PrescriptionStatus`、`AiConfirmationStatus` 等均适合用 Java enum 和前端 TypeScript union/enum 建模。

**[通过]** 表设计采用 `Long`、`String`、`BigDecimal`、`Boolean`、`LocalDate`、`LocalDateTime`、`Integer` 等常规类型，适配 Spring Data JPA 和 MySQL。JSON 摘要字段用于草稿、反馈、发票、库存或归档摘要，不破坏核心关系建模。

**[轻微]** 若后续详细设计阶段希望进一步降低实现歧义，可为跨模块 `businessType + businessId` 关联定义统一枚举和小型值对象，但当前架构级方案已足以指导编码，不阻塞通过。

### 2. 标准库与生态覆盖

**[通过]** 设计所需能力均在 Spring Boot 3 生态和 Vue 3 生态覆盖范围内：REST API 可由 Spring MVC 实现，持久化可由 Spring Data JPA 实现，鉴权可由 JWT 过滤器实现，接口文档可由 Knife4j/Swagger3 实现，前端路由、状态和请求封装可由 Vue Router、Pinia、Axios 与 Element Plus 支撑。

**[通过]** MySQL 约束方案具备可落库性。设计对“当前有效唯一”采用可空 `activeFlag` 或生成列方案，并说明应用服务仍需状态条件更新、幂等号和唯一约束兜底，符合 MySQL 与 JPA 项目的常见实现路径。

**[通过]** AI 能力被隔离为 HTTP Client、模拟 AI Client、RAG 检索适配和 `AiInteractionRecord`，既可接真实大模型，也可在教学项目中使用模拟服务降级，不要求标准库外不可获得的特殊能力。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring Boot 项目兼容。设计采用统一响应、全局异常处理、HTTP 401/403/404/409/503 和业务降级结构，可通过 Controller Advice、Validation、业务异常和错误码实现。

**[通过]** 并发设计可实现。号源扣减、队列序号、支付、退款、医技结果、处置执行、处方确认、发药、退药和归档均要求幂等号、乐观锁、唯一约束、状态条件更新或事务校验，适配 Spring 事务、JPA `@Version` 和 MySQL 唯一索引。

**[通过]** 资源和外部调用管理可行。AI 调用被封装为独立服务，调用状态落入 `AiInteractionRecord`，超时和失败允许业务降级；这与 Java HTTP Client、RestClient/WebClient 或常用 HTTP 客户端的实现方式兼容。

**[通过]** 模块/包结构符合模块化单体项目组织方式。Controller、ApplicationService、Domain Policy、Repository、Infrastructure Client、DTO 和前端 API client 的依赖方向合理，不要求微服务拆分即可完成主流程。

### 4. 设计一致性

**[通过]** 本轮重点问题已闭合。门诊初诊和诊断确认已独立为 `InitialConsultationRecord` 与 `DiagnosisRecord`，并同步到接口、`VisitOverview`、AI 输入、病历生成、归档条件和字段级表设计。

**[通过]** AI 病历草稿恢复链路已闭合。`MedicalRecordDraft` 包含编辑锁、过期、确认状态和正式病历引用；接口补充了草稿详情和按就诊查询草稿列表；前端长流程恢复规则明确从草稿列表和就诊概览恢复。

**[通过]** 退款终态与归档判定一致。`RefundRecord` 增加人工关闭字段，`RefundStatus` 增加 `CLOSED_MANUALLY`，并明确 `FAILED_FINAL` 不等价于业务关闭；退款详情、就诊概览和病案归档均读取人工关闭依据。

**[通过]** 处方 AI 审核与确认闭环清晰。`/api/prescription/check` 在有 `prescriptionId` 时持久化审核记录并回写当前处方，确认接口校验审核记录归属、基线版本或明细哈希，处方明细变更会递增版本并清空或失效旧审核。

**[通过]** 处置创建服务边界已统一。检查、检验和处置订单创建归属 `OrderApplicationService`，处置支付后的任务、执行记录和联动归属 `TreatmentApplicationService`，接口、事务边界、设计决策和字段表保持一致。

**[通过]** 前端路由、页面映射和 API client 分组已补齐管理端与收费员端入口，包括 `/admin/schedules`、`/admin/accounts`、`/cashier/settlement`、`cashierApi` 和 `CASHIER` 授权规则。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则。`VisitCase` 只承载主线索引和总体阶段，各子流程保持独立状态；`VisitOverview` 作为读模型聚合页面所需状态，避免前端自行推断跨模块流程。

**[通过]** 抽象层次适合架构级 OOD。方案没有下沉到完整方法签名和字段校验实现细节，但对关键实体、应用服务、状态机、接口契约、表字段、异常流程和前端映射提供了足够约束，可指导后续详细设计与编码。

**[通过]** 可测试性较好。应用服务边界、领域策略、Repository、AI Client、支付/退款状态机和前端 API client 均可分别 mock 或隔离测试；幂等、状态冲突和权限规则也有明确测试切入点。

**[轻微]** 方案规模较大，后续实现阶段建议按教学演示主链路拆分迭代里程碑，优先落地统一认证、挂号候诊、初诊诊断、医嘱支付、处方审核、病历草稿和归档闭环，再扩展质量反馈、发票补打和复杂退款场景。该建议属于实现排期问题，不影响当前 OOD 通过。
