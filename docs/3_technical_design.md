# 东软智慧云脑诊疗平台技术方案（v1）

## 方案目标

本方案基于 `docs/1_requirements.md` 与 `docs/2_design.md`，面向编码实现阶段确定技术路线。系统采用 Spring Boot 3 + Vue 3 前后端分离、模块化单体、REST API、MySQL 持久化、JWT 认证、Knife4j API 文档和可替换 AI HTTP 服务封装。实现目标是优先跑通可演示门诊闭环，再按课程周期裁剪医技、处置、退款、发票、质量反馈和 RAG 深度。

本方案延续架构设计中的核心约束：`VisitCase` 只作为一次门诊主线索引，挂号、候诊、检查、检验、处置、处方、支付、退款、发药、病历、病案和 AI 调用分别维护独立状态；AI 输出只作为建议、草稿、风险提示或初步报告，必须经过对应角色人工确认后才能进入正式业务记录。

编码阶段以本文档作为技术实施路线，以 `docs/2_design.md` 作为领域对象、接口字段、表字段、状态冲突和异常矩阵的详细契约来源。本文档不再重复每个 DTO 和每张表的完整字段，但必须在 REST API、数据库和验收章节给出可执行索引，避免实现者只看到技术路线而找不到详细落点。

## 技术事实与选型依据

已确认的外部技术事实如下：

- Spring Boot 3.5.x 需要 Java 17 及以上，Maven 3.6.3 及以上可作为构建工具；本项目采用 Java 17 + Maven，避免课程环境差异扩大。
- Spring Boot 官方文档覆盖 Web MVC、SQL、Validation、REST Client、事务等能力，足以支撑模块化单体 REST 后端。
- Spring Data JPA 提供 Repository、分页、查询方法、审计等能力，适合本项目以实体表和状态查询为主的数据访问方式。
- Knife4j 对 Spring Boot 3 使用 OpenAPI3，并使用 `knife4j-openapi3-jakarta-spring-boot-starter`；接口注解采用 OpenAPI3 注解体系。
- Vue 官方对 TypeScript 提供一等支持，Vite 项目开发服务器不做完整类型检查，因此前端需要单独保留 `vue-tsc` 类型检查脚本。
- Pinia 是 Vue 状态管理库，适合保存登录态、页面缓存、loading、分页和最近一次 AI 调用状态；业务真相仍以后端读模型为准。
- Vue Router 的导航守卫可用于全局认证和角色路由控制；后端仍负责最终授权。

## 总体技术栈

后端：

- Java 17。
- Spring Boot 3.5.x。
- Spring MVC。
- Spring Data JPA + Hibernate。
- MySQL 8.x。
- Bean Validation。
- Lombok。
- Knife4j OpenAPI3 Jakarta starter。
- JWT：使用 `jjwt` 或 `java-jwt` 均可，项目内统一封装为 `JwtTokenProvider`；推荐 `jjwt-api` + `jjwt-impl` + `jjwt-jackson`。
- AI HTTP Client：优先使用 Spring Boot 3 自带的 `RestClient`；若课程脚手架已使用 `WebClient`，则统一收敛到 `WebClient`。不得在各业务 Service 中散落 HTTP 调用。

前端：

- Vue 3。
- TypeScript。
- Vite。
- Element Plus。
- Vue Router。
- Pinia。
- Axios。
- `vue-tsc` 做类型检查。

部署和运行：

- 后端本地运行命令：`mvn spring-boot:run`。
- 前端本地运行命令：`npm run dev`。
- 本地联调采用 Vite proxy + 后端 CORS 双保险；生产演示可前端打包后由 Nginx 托管，后端单独 Jar 运行。

## 后端工程组织

后端采用模块化单体，不拆微服务。包结构建议如下：

```text
com.neusoft.cloudclinic
  common
    api
    exception
    security
    config
    util
  auth
  catalog
  patient
  registration
  consultation
  visit
  order
  treatment
  payment
  refund
  medicaltech
  prescription
  pharmacy
  medicalrecord
  archive
  ai
  quality
```

每个业务包内部按 `controller`、`application`、`domain`、`repository`、`dto`、`mapper` 组织。Controller 只做参数校验、认证上下文读取和 DTO 转换；ApplicationService 负责事务和用例编排；领域对象和 Policy 负责状态规则；Repository 只访问本模块主表或明确授权的读查询。

跨模块调用只允许 ApplicationService 层调用，禁止 Controller 直接调用其他模块 Repository。跨模块写操作必须由调用方应用服务开启事务，并通过被调用模块提供的应用服务方法完成状态推进，例如支付成功后调用挂号、医技、处置或处方模块推进业务状态。

## 后端基础设施决策

### 统一响应与异常

所有接口返回 `Result<T>`，至少包含 `code`、`message`、`data`、`traceId`。分页返回 `PageResult<T>`，包含 `records`、`total`、`page`、`size`。

全局异常处理使用 `@RestControllerAdvice`。异常映射：

- 参数校验失败：400。
- 未登录或 token 失效：401。
- 角色不足或越权访问：403。
- 资源不存在：404。
- 状态冲突、版本冲突、重复操作：409。
- AI 服务不可用：优先返回 200 + 降级结构；无法给出降级结果时返回 503。

错误响应必须携带业务错误码和 `traceId`，前端按错误码决定是否刷新概览、跳登录页或允许手动继续。

### API 文档

使用 Knife4j OpenAPI3 Jakarta starter。接口注解采用 `@Tag`、`@Operation`、`@Parameter`、`@Schema`。文档入口保留 `/doc.html`，OpenAPI JSON 使用 `/v3/api-docs`。

Knife4j 分组按模块配置：身份、患者、挂号候诊、医生坐诊、医嘱医技、处置、处方药房、收费退款、病历病案、AI、管理端、质量反馈。

### 安全与 JWT

统一登录入口为 `/api/auth/login`，患者兼容入口 `/api/patient/login` 只委托统一登录。JWT claims 至少包含：

- `accountId`
- `profileId`
- `activeRole`
- `roles`
- `patientId`
- `staffId`
- `departmentId`
- `expiresAt`

后端使用请求过滤器解析 token，生成 `CurrentUser` 上下文。角色校验放在 Controller 注解或应用服务入口处，业务数据权限仍由应用服务按患者本人、接诊医生、执行人员、药师、收费员或管理员规则校验。

多角色账号通过 `/api/auth/switch-role` 换发 token；前端按 `workspaceEntry` 跳转对应工作台。账号停用后新 token 不签发，已有 token 请求返回 403 并要求前端清理登录态。

### 配置

`application.yml` 分为 `dev`、`test`、`prod` profile。关键配置：

- 数据库连接与 JPA DDL 策略。
- JWT 密钥、过期时间。
- CORS 允许源。
- AI provider、baseUrl、apiKey、timeout、mockEnabled。
- RAG enabled、topK、knowledgeBaseVersion。
- 业务裁剪开关：`registrationFeePolicy`、`autoStartMedicalTechTask`、`autoStartTreatmentTask`、`partialReturnEnabled`、`inventoryCheckEnabled`、`allowPrescriptionAiBypass`。

教学开发阶段 JPA 可用 `ddl-auto=update`，提交演示时必须导出数据库结构文档；若团队有余力，使用 Flyway 管理 DDL 更稳。

## JPA 与数据库设计

### 映射原则

所有独立表统一包含：

- `id`
- `createdAt`
- `updatedAt`
- `createdBy`
- `updatedBy`
- `version`

管理类表增加 `enabled`；业务类表使用明确状态字段，不依赖物理删除。JPA 乐观锁使用 `@Version`。审计字段可使用 Spring Data JPA auditing，或在应用服务统一填充。

JPA 关系采用“保留外键 id + 必要的只读关联”策略：

- 写流程以 `xxxId` 为准，避免复杂级联。
- 不使用跨聚合级联删除。
- 历史业务展示所需的姓名、科室、药品、项目、价格等保存快照字段。
- 列表页和概览页使用 Repository 自定义查询或读模型 DTO 聚合，不强行依赖实体图深层加载。

### 表分组

第一阶段必须落库的核心闭环表：

- 身份：`user_accounts`、`role_assignments`。
- 档案：`patient_profiles`、`staff_profiles`、`departments`、`doctor_schedules`。
- 预问诊和挂号：`pre_consultation_sessions`、`triage_result_records`、`registrations`、`queue_tickets`、`visit_cases`。
- 坐诊：`initial_consultation_records`、`diagnosis_records`。
- 医嘱目录和订单：`examination_items`、`lab_test_items`、`treatment_items`、`examination_orders`、`lab_test_orders`、`treatment_orders`、`ai_order_suggestion_confirmations`。
- 医技和处置执行：`medical_tech_tasks`、`examination_results`、`lab_test_results`；若第一阶段实现处置独立执行入口，同步落 `treatment_execution_tasks`、`treatment_execution_records`，否则先保留 `treatment_orders` 中的执行状态并在第二阶段补齐任务表。
- 处方药房：`drug_items`、`prescriptions`、`prescription_items`、`dispense_records`；若第一阶段实现处方模板，补充 `prescription_templates`、`prescription_template_items`。
- 收费支付：`payment_records`。
- 病历病案：`medical_record_drafts`、`medical_records`、`case_archives`、`case_archive_supplements`。
- AI：`ai_interaction_records`。

按功能启用再落库或第二阶段补齐的表：

- 退款：`refund_records`、`refund_operation_logs`。只要启用挂号取消退费、检查/检验/处置退费或退药退款，就必须同时落这两张表，不允许把退款状态分散写入各业务表。
- 退药：`pharmacy_return_records`。第一阶段只跑通发药时可不建；启用退药时必须和统一退款模型一起实现。
- 发票和日结：`invoice_records`、`invoice_reprint_records`、`settlement_records`。第一阶段可只在支付响应中返回模拟票据摘要；启用发票页面、补打或日结后再建表。
- 知识库和 RAG：`knowledge_entries`。若第一阶段只使用 Mock AI 或普通 HTTP AI，可不建；启用 RAG 后再建并记录知识库版本和检索引用。
- 质量反馈：`quality_feedback_records`。第一阶段可先在 AI 确认记录中保留采纳状态；启用患者评价、AI 采纳率统计或管理端质量页后再建表。

上述裁剪只影响第一阶段是否建表和做页面，不改变字段语义。若某增强能力被启用，字段和关系必须按 `docs/2_design.md` 的“核心表字段与关系设计”落地，不能使用临时 JSON 或散落状态替代。

### 字段级契约索引

字段级契约以 `docs/2_design.md` 的“核心表字段与关系设计”为权威来源。编码时按该章节生成 Entity、DTO、DDL 和索引检查清单，并结合本文的 JPA 映射原则执行：

- 身份、患者、员工、科室、排班字段：见 `departments`、`user_accounts`、`role_assignments`、`patient_profiles`、`staff_profiles`、`doctor_schedules`。
- 预问诊、挂号、候诊、就诊字段：见 `pre_consultation_sessions`、`triage_result_records`、`registrations`、`queue_tickets`、`visit_cases`。
- 坐诊、诊断、医嘱、医技和处置字段：见 `initial_consultation_records`、`diagnosis_records`、`examination_orders`、`lab_test_orders`、`treatment_orders`、`medical_tech_tasks`、`treatment_execution_tasks`、结果和执行记录表。
- 处方、支付、退款、发票、药房字段：见 `drug_items`、处方模板、`prescriptions`、`prescription_items`、`payment_records`、`refund_records`、`refund_operation_logs`、`dispense_records`、`pharmacy_return_records`、发票和日结表。
- 病历、病案、AI、知识库和质量反馈字段：见 `medical_record_drafts`、`medical_records`、`case_archives`、`case_archive_supplements`、`ai_interaction_records`、`knowledge_entries`、`quality_feedback_records`。

字段清单中的唯一约束、必填性、枚举取值、快照字段和历史保留规则必须同步到 JPA Entity、数据库索引、请求校验和 Knife4j schema。若实现阶段为了课程进度裁剪某表，必须在数据库设计文档中标明“未启用能力”和后续补齐位置。

### 当前有效唯一约束

MySQL 不支持 PostgreSQL 风格的部分唯一索引。当前有效记录唯一约束统一使用 `currentUniqueKey`：

- 当前有效记录写 `ACTIVE`。
- 历史无效记录写 `NULL`。
- 唯一索引建立在业务键 + `currentUniqueKey` 上。

适用表包括 `payment_records`、`medical_tech_tasks`、`treatment_execution_tasks`、`dispense_records`、`pharmacy_return_records`、`ai_order_suggestion_confirmations`。例如同一处方最多一个当前有效发药记录，但历史作废或退药记录可保留。

### JSON 字段使用边界

MySQL JSON 字段只用于低频展示和快照：

- AI 原始响应摘要。
- RAG 检索条目引用。
- 处方模板明细快照以外的扩展说明。
- 部分退药明细在可选模式下的明细 JSON。

核心查询字段必须拆列，不把状态、金额、业务 id、角色、时间、当前有效标识放入 JSON。

## 领域状态机落地

状态机不引入额外框架，采用枚举 + Policy + 状态条件更新实现。每个状态变更接口必须校验当前状态、角色、版本号和幂等号。

### VisitCase

`VisitCaseStage` 只表达主进度：`REGISTERED`、`WAITING`、`CONSULTING`、`ORDERS_PENDING_PAYMENT`、`ORDERS_IN_PROGRESS`、`RESULTS_PENDING_REVIEW`、`DIAGNOSIS_CONFIRMED`、`PRESCRIPTION_PENDING_PAYMENT`、`PHARMACY_PENDING`、`MEDICAL_RECORD_PENDING`、`ARCHIVE_READY`、`ARCHIVED`、`CLOSED_CANCELLED`。

页面不得只靠 `VisitCaseStage` 判断按钮可用性，必须读取 `/api/visit/{visitCaseId}/actions`。

### 挂号候诊

默认使用 `RegistrationFeePolicy=PAID_GATE`：

1. 创建挂号：扣减号源，创建 `Registration(PAYMENT_PENDING)` 和 `PaymentRecord(REGISTRATION)`，不创建候诊票和就诊。
2. 支付成功：同事务创建 `QueueTicket` 和 `VisitCase`，挂号进入 `WAITING`，绑定并冻结预问诊会话。
3. 叫号：`QueueTicket=CALLED`，`Registration=CALLED`。
4. 过号：`QueueTicket=PASSED`，`Registration=WAITING`。
5. 接诊：`QueueTicket=CONSULTING`，`Registration=CONSULTING`，`VisitCase=CONSULTING`。

免挂号费只通过配置切换，不改变接口结构。

### 医嘱、医技和处置

检查、检验、处置订单共用 `ClinicalOrderStatus`。检查和检验支付成功后不长期停留 `PAID`，而是创建 `MedicalTechTask(PENDING)` 并推进订单到 `TASK_CREATED`。

医技任务和处置任务都采用：

```text
PENDING -> ACCEPTED -> IN_PROGRESS -> COMPLETED
```

接收只写 `acceptedAt` 和执行人；开始执行才写 `startedAt` 并进入 `IN_PROGRESS`；AI 初步报告不改变执行状态；保存最终结果或处置记录要求任务已经开始执行。教学简化模式可在保存结果时自动接收和自动开始，但必须补齐审计字段并在响应中标记 `autoStarted=true`。

### 处方、支付、药房

处方确认前必须存在与当前明细指纹一致的 AI 审核记录。若 AI 服务降级或课程配置允许跳过，确认接口必须填写：

- `aiBypassReason`
- 已有失败或降级记录时的 `degradedAiRecordId`
- 存在可解析风险项或高风险时的 `riskHandlingResult`

医生确认处方成功后不暴露 `DOCTOR_CONFIRMED` 状态，而是同事务创建 `PaymentRecord(PRESCRIPTION)` 并让处方进入 `PAYMENT_PENDING`。患者支付成功后由 `PaymentApplicationService` 将处方推进到 `PAID`；支付成功不预创建发药记录。药房待发药列表按 `PrescriptionStatus=PAID` 派生待发药入口，确认发药时才创建 `DispenseRecord` 并扣减模拟库存。

核心教学范围默认整张退药；部分退药只作为可选配置。退药退款复用原处方支付类型：`PaymentBusinessType=PRESCRIPTION`，并通过 `relatedReturnRecordId` 指向本次 `PharmacyReturnRecord`。

### 退款

退款统一由 `RefundRecord` 表达主事实，由 `RefundOperationLog` 表达每次申请、确认、处理、取消和最终失败关闭操作。`PaymentRecord` 只保存原支付事实、汇总已退金额和当前支付状态。

每个退款阶段都有独立幂等：

- APPLY：`applyIdempotencyKey` 记录在退款主表，同时追加操作日志。
- CONFIRM、PROCESS、CANCEL、CLOSE_FINAL_FAILURE：以 `refundId + operationType + idempotencyKey` 唯一。

`FAILED_FINAL` 不代表可归档终态。只有 `FAILED_FINAL && closedFlag=true` 且存在关闭操作日志，病案归档才接受该退款作为已人工闭合。

## 应用服务事务边界

事务粒度按用例划分。必须同事务完成的链路：

- 挂号创建：号源扣减、挂号记录、挂号费记录。
- 挂号支付成功：支付状态、挂号状态、候诊票、就诊、预问诊冻结绑定。
- 医嘱确认：合理性校验、AI 建议确认记录、订单、费用记录、AI 确认状态、质量反馈。
- 检查/检验支付成功：支付状态、订单状态、医技任务创建。
- 处置支付成功：支付状态、订单状态、处置任务创建或直接完成。
- 处方确认：处方 AI 审核校验、确认审计、处方费用创建、处方状态。
- 处方支付成功：支付状态、处方状态、就诊概览刷新标记。
- 发药确认：发药记录、处方状态、库存扣减。
- 退款处理成功：退款状态、支付汇总、业务对象状态。
- 病案归档：完整性检查版本、归档记录、VisitCase 归档状态。

AI HTTP 调用不应持有长事务。推荐流程为：先落 `AiInteractionRecord(CALLING)`，事务提交后调用 AI，再在短事务中更新 AI 记录和解析结果。若首期为了简化采用同步调用，也必须避免在持有核心业务行锁时等待外部 AI。

## AI 能力实现路径

### 服务结构

AI 模块提供统一接口：

- `AiApplicationService`
- `AiClient`
- `MockAiClient`
- `HttpAiClient`
- `PromptTemplateService`
- `RagRetrievalService`
- `AiResultParser`
- `AiInteractionRecordRepository`

业务模块只能调用 `AiApplicationService`，不能直接调用 AI Client。

### AI 场景

`AiScene` 至少包括：

- `TRIAGE`
- `DIAGNOSTIC_ASSIST`
- `ORDER_SUGGESTION`
- `MEDICATION_SUGGESTION`
- `PRESCRIPTION_REVIEW`
- `MEDICAL_RECORD_DRAFT`
- `EXAMINATION_REPORT_ASSIST`
- `LAB_REPORT_ASSIST`
- `TECH_REPORT_ASSIST`

所有 AI 请求必须写入 `AiInteractionRecord`，记录场景、业务对象、请求摘要、响应摘要、原始响应引用、Prompt 版本、模型名称、调用状态、解析状态、风险等级、置信度、失败原因、人工确认状态、知识库版本和检索引用快照。

### Provider 策略

配置项 `ai.provider` 支持：

- `mock`：固定规则或示例 JSON 返回，保证主流程可演示。
- `http`：调用课程或第三方大模型 HTTP API。

`HttpAiClient` 的请求超时建议 15 到 30 秒。超时、限流、网络错误或解析失败时，统一返回降级结果：`degraded=true`、`manualContinue=true`、失败原因分类、`aiRecordId`。前端停止 loading 并允许医生或患者手动继续。

### RAG

轻量 RAG 使用 MySQL `knowledge_entries` 表，不引入向量数据库作为核心依赖。首期检索策略采用分类、标签、科室、关键词和启停版本过滤。后续可替换为向量检索，但 `RagRetrievalService` 对外只返回上下文片段和引用信息。

历史 AI 调用通过 `knowledgeBaseVersion`、`retrievedEntryRefsJson` 和 `ragContextSnapshotRef` 解释当时依据。知识库条目停用只影响新调用，不回写历史 AI 记录。

## REST API 实现策略

接口路径、请求字段、响应字段、状态冲突和权限规则以 `docs/2_design.md` 的接口章节为契约来源；本文不另设第二套命名。Controller 分组：

- `AuthController`
- `PatientController`
- `TriageController`
- `DoctorController`
- `RegistrationController`
- `ConsultationController`
- `VisitController`
- `OrderController`
- `TreatmentController`
- `PaymentController`
- `RefundController`
- `MedicalTechController`
- `PrescriptionController`
- `PharmacyController`
- `InvoiceController`
- `MedicalRecordController`
- `CaseArchiveController`
- `AdminCatalogController`
- `QualityController`
- `AiController`

DTO 命名使用 `XxxRequest`、`XxxResponse`、`XxxSummaryResponse`、`XxxPageQuery`。请求 DTO 使用 Bean Validation；枚举字段前端传字符串，后端使用枚举绑定并在错误时返回可读提示。

接口 DTO 落地索引：

- 身份和当前用户：`POST /api/auth/login`、`GET /api/auth/me`、`POST /api/auth/switch-role`、`POST /api/auth/logout`；用于 JWT、角色集合、当前激活角色和工作台入口。
- 患者、预问诊、分诊和挂号：患者注册/登录兼容接口、`POST /api/triage/consult`、`POST /api/registration/create`、挂号列表、取消和支付恢复字段；挂号创建必须支持 `preConsultationSessionId` 与 `triageResultId`。
- 医生队列和坐诊：`GET /api/doctor/queue`、叫号、过号、重叫、接诊、初诊保存、诊断确认、`GET /api/visit/{visitCaseId}/overview`、`GET /api/visit/{visitCaseId}/actions`。
- AI 辅助与医嘱确认：`POST /api/ai/diagnostic-assist`、检查/检验/处置创建、AI 建议确认撤销、用药建议、AI 报告和 AI 病历生成接口。
- 医技和处置：医技任务列表、接收、开始、结果保存、更正；处置任务列表、接收、开始、执行保存和取消/退费。开始执行接口是进入 `IN_PROGRESS` 的唯一显式入口。
- 处方和药房：处方模板、处方创建、AI 审核、确认、列表、详情、待发药列表、发药确认和退药。处方支付成功后药房列表由 `PrescriptionStatus=PAID` 派生，不预创建发药记录。
- 支付、退款、发票和日结：费用列表、支付、退款申请、确认、处理、详情、发票列表、发票详情、补打和日结。退款必须使用 `RefundRecord + RefundOperationLog`。
- 病历病案：病历生成、保存、列表、详情、病案详情、完整性检查、归档和归档后补充。
- 管理端和质量反馈：基础资料、账号角色、知识库、患者反馈、AI 采纳反馈、管理端质量统计。

每个接口的实现顺序为：先按 `docs/2_design.md` 抽取 Request/Response 字段和错误条件，再按本文的统一响应、异常映射、事务边界、幂等和状态机规则编码。Knife4j schema 必须覆盖核心字段、枚举说明、401/403/409 响应和降级结构；只在代码中存在但文档中不可见的 DTO 视为未完成。

读模型接口必须优先实现：

- `/api/auth/me`
- `/api/registration/list`
- `/api/doctor/queue`
- `/api/visit/{visitCaseId}/overview`
- `/api/visit/{visitCaseId}/actions`
- `/api/payment/list`
- `/api/refunds/{refundId}`
- `/api/pharmacy/dispense/list`
- `/api/case-archive/{visitCaseId}`

这些接口保证刷新、换设备、长流程恢复和答辩演示不依赖前端本地状态。

## 前端工程组织

目录结构建议：

```text
src
  api
  assets
  components
  layouts
  router
  stores
  types
  utils
  views
    auth
    patient
    doctor
    tech
    treatment
    pharmacy
    cashier
    admin
```

Element Plus 作为唯一组件库。页面采用角色工作台布局，不做营销型首页。患者端可用窄屏容器模拟手机端；医生、医技、药房、收费和管理端使用 PC 工作台布局。

### 路由

核心路由：

- `/login`
- `/workspace-select`
- `/patient/register`
- `/patient/home`
- `/patient/triage`
- `/patient/doctors`
- `/patient/registrations`
- `/patient/payments`
- `/patient/refunds`
- `/patient/treatments`
- `/patient/prescriptions`
- `/patient/invoices`
- `/patient/records`
- `/patient/quality`
- `/doctor/queue`
- `/doctor/visit/:visitCaseId`
- `/doctor/prescription/:visitCaseId`
- `/doctor/medical-record/:visitCaseId`
- `/doctor/cases`
- `/doctor/templates`
- `/doctor/quality`
- `/tech/tasks`
- `/tech/result/:taskId`
- `/tech/quality`
- `/treatment/tasks`
- `/pharmacy/dispense`
- `/cashier/refunds`
- `/cashier/settlement`
- `/admin/departments`
- `/admin/staff`
- `/admin/catalogs`
- `/admin/templates`
- `/admin/knowledge`
- `/admin/settlement`
- `/admin/quality`

路由 meta 包含 `requiresAuth`、`roles`、`workspace`。全局守卫逻辑：

1. 无 token 且访问受保护路由，跳转 `/login`。
2. 有 token 但未初始化用户，调用 `/api/auth/me`。
3. 多角色未选择工作台，跳转 `/workspace-select`。
4. 当前角色不匹配路由，跳转对应工作台或 403 页面。

后端仍做最终角色校验，前端守卫只负责体验和减少误操作。

### Pinia Store

Store 包括：

- `authStore`
- `patientStore`
- `registrationStore`
- `visitStore`
- `orderStore`
- `treatmentStore`
- `paymentStore`
- `refundStore`
- `prescriptionStore`
- `medicalRecordStore`
- `caseArchiveStore`
- `invoiceStore`
- `aiStore`
- `catalogStore`
- `qualityStore`
- `notificationStore`

Store 只缓存页面数据、loading、错误、分页、当前选中对象和最近一次 AI 调用状态。刷新页面后必须从 API 恢复。禁止前端自行推断跨模块状态，例如是否可发药、是否可归档、是否可退款必须读取后端 `AvailableAction`。

### API Client

Axios 实例统一封装：

- 请求拦截器写入 `Authorization: Bearer <token>`。
- 响应拦截器展开 `Result<T>`。
- 401 清理登录态并跳转登录。
- 403 显示无权限。
- 409 显示“状态已变化”，并触发当前页面刷新概览或列表。
- AI 降级响应不作为异常弹出，而在业务区域展示可手动继续提示。

API 模块按后端分组：`authApi`、`patientApi`、`doctorApi`、`registrationApi`、`triageApi`、`consultationApi`、`visitApi`、`orderApi`、`treatmentApi`、`paymentApi`、`refundApi`、`invoiceApi`、`medicalTechApi`、`prescriptionApi`、`pharmacyApi`、`medicalRecordApi`、`caseArchiveApi`、`adminCatalogApi`、`aiApi`、`qualityApi`。

### 页面实现顺序

第一阶段闭环页面：

1. 登录和工作台选择。
2. 患者注册、AI 分诊、医生列表、挂号、挂号支付、候诊记录。
3. 医生队列、叫号、接诊、初诊保存、诊断确认。
4. AI 辅助诊断和医嘱建议，医生确认检查、检验、处置。
5. 患者费用列表和模拟支付。
6. 医技任务接收、开始、AI 初步报告、结果保存。
7. 医生查看结果、开处方、AI 审核、确认处方。
8. 患者处方支付，药房待发药和确认发药。
9. AI 病历生成、医生保存、病案检查和归档。

第二阶段增强页面：

- 退费退款。
- 退药。
- 发票和补打。
- 日结。
- 处方模板维护。
- 处置执行人员独立入口。
- 质量反馈和 AI 采纳率统计。
- 管理端知识库和 RAG 配置。

## 前端交互策略

长流程页面进入时必须先调用 `/api/visit/{visitCaseId}/overview` 和 `/api/visit/{visitCaseId}/actions`。按钮禁用原因由后端返回，前端只展示。

AI 调用统一交互：

- 点击后按钮 loading。
- 超时或失败显示降级提示。
- 降级后保留手工录入或手工确认入口。
- 返回 AI 建议时展示人工确认状态。
- 医生修改、拒绝或人工覆盖 AI 建议时要求填写原因。

医技和处置任务按钮按状态展示：

- `PENDING`：接收。
- `ACCEPTED`：开始执行。
- `IN_PROGRESS`：保存结果或执行记录。
- `COMPLETED`：查看详情或更正。

退款详情页必须展示 `RefundOperationLog` 流转，不只展示退款主状态。

## 并发、幂等和一致性

后端所有写接口都需要幂等号，前端生成 UUID 并在重试时复用。重点接口：

- 挂号创建、取消。
- 支付。
- 叫号、过号、重叫、接诊。
- 初诊保存、诊断确认。
- 医嘱确认、AI 建议确认撤销。
- 医技任务接收、开始、结果保存。
- 处置任务接收、开始、执行保存。
- 处方创建、AI 审核、确认。
- 发药、退药。
- 退款申请、确认、处理、关闭。
- 病案归档。

并发控制组合：

- JPA `@Version`。
- 数据库唯一约束。
- 状态条件更新。
- 幂等号唯一约束。
- 事务内重新读取当前状态。

号源扣减使用条件更新：仅当 `remainingQuota > 0` 且排班启用时扣减。候诊号使用 `queueDate + doctorId + queueNo` 唯一约束兜底。医生当前叫号或接诊票使用医生维度状态查询和状态条件更新保证同一医生同日只有一个当前票。

## 测试与验证方案

后端测试：

- Policy 单元测试：挂号、队列、医嘱、任务、处方、支付、退款、发药、归档状态转换。
- ApplicationService 集成测试：使用 H2 可覆盖基础逻辑，但涉及 MySQL JSON、唯一约束和事务并发的场景必须用 MySQL 或 Testcontainers。
- Controller 测试：认证、角色、参数校验、统一错误码。
- AI 模块测试：mock provider、超时、解析失败、降级结构。

前端测试：

- `npm run type-check` 使用 `vue-tsc`。
- 核心 API client 单元测试。
- 路由守卫测试。
- 关键页面手工联调：登录、挂号、支付、医生队列、医技任务、处方、药房、病历归档。

联调验收主线：

1. 患者注册登录。
2. AI 预问诊与分诊。
3. 挂号并模拟支付。
4. 医生叫号接诊并保存初诊。
5. AI 辅助诊断和医嘱建议。
6. 医生确认检查、检验或处置。
7. 患者支付相关费用。
8. 医技执行并回流结果。
9. 医生确诊并开处方。
10. AI 处方审核。
11. 患者支付处方。
12. 药房发药。
13. AI 生成病历，医生保存。
14. 病案完整性检查和归档。

最小异常验收清单：

1. AI 分诊或诊断辅助超时：`AiInteractionRecord` 写入失败或降级状态，接口返回 `degraded=true` 和 `manualContinue=true`，前端停止 loading，患者或医生可手动继续。
2. 未支付挂号不进医生队列：创建挂号后未支付时不得生成 `QueueTicket` 和 `VisitCase`；医生队列不可见；支付成功后才生成候诊票和就诊。
3. 队列过号和重叫：已叫号患者可过号，`QueueTicket=PASSED` 且 `Registration=WAITING`；默认叫号不自动选中过号票，医生显式重叫后回到 `CALLED`。
4. 医技任务未开始不能保存结果：`PENDING` 或 `ACCEPTED` 任务保存结果返回 409；启用自动开始配置时必须补齐 `acceptedAt`、`startedAt` 并返回 `autoStarted=true`。
5. 处置任务未开始不能保存执行记录：规则与医技一致；已开始或已完成的处置不能走普通未执行退款。
6. 支付幂等和重复支付：同一 paymentRecordId 同一幂等号重复提交返回原结果；不同幂等号重复支付已成功费用返回 409 并携带当前支付和业务对象状态。
7. 处方 AI 审核旧指纹失效：处方明细变更后，使用旧 `aiReviewRecordId` 确认处方返回 409；AI 失败旁路确认必须填写 `aiBypassReason`，已有降级记录时填写 `degradedAiRecordId`，高风险时填写 `riskHandlingResult`。
8. 药房发药不可预创建：处方支付成功后药房列表显示待发药，`dispenseRecordId` 可为空；确认发药才创建 `DispenseRecord`。重复发药同一幂等号返回原结果，不同幂等号返回 409。
9. 退款未闭合阻断归档：存在待处理退款、未关闭 `FAILED_FINAL` 退款或未闭合退药退款时，病案完整性检查返回 `canArchive=false` 和阻断项；`FAILED_FINAL && closedFlag=true` 且有关闭日志后才可作为人工闭合终态。
10. 病案归档版本冲突：完整性检查通过后任一子流程状态变化，归档接口返回 409 并要求重新检查。
11. 初诊、诊断或结果版本冲突：expectedVersion 不一致返回 409，前端刷新 `VisitOverview` 和 `AvailableAction` 后再操作。
12. 多角色越权：账号拥有多个角色但未切换到目标角色时访问目标接口返回 403；token 过期返回 401 并清理登录态。

## 可裁剪边界

必须保留：

- 统一登录和角色工作台。
- 患者 AI 分诊、挂号、支付、候诊。
- 医生队列、初诊、诊断、处方、病历。
- 至少一种检查或检验结果回流。
- 处方 AI 审核和人工确认。
- 药房发药。
- `VisitOverview` 和 `AvailableAction`。
- `AiInteractionRecord`。

可裁剪或模拟：

- 挂号费可配置为免支付，但接口保留支付策略字段。
- 医技和处置可启用自动接收、自动开始。
- 发票、补打、日结、退药、部分退款、质量反馈和 RAG 可延后；延后时不要求第一阶段建对应表，但必须保留支付、处方、发药、AI 记录和病案状态中不冲突的扩展字段。
- RAG 启用后先做 MySQL 关键词检索，不引入向量库。
- 真实大模型不可用时使用 `MockAiClient`，但接口和 AI 记录结构保持不变。

不纳入核心实现：

- 真实 HIS/LIS/PACS/医保/支付/税控/设备对接。
- 真实医学影像算法。
- 复杂病案首页、编码质控、电子签名和医疗合规审计。
- 微服务拆分。

## 编码落地优先级

第一优先级是能演示闭环：

1. 基础工程、统一响应、异常、JWT、Knife4j。
2. 基础资料和示例数据。
3. 患者、分诊、挂号、支付、候诊、就诊。
4. 医生队列、初诊、诊断。
5. AI 服务封装和调用记录。
6. 检查或检验订单、任务、结果回流。
7. 处方、AI 审核、支付、药房发药。
8. 病历生成、保存、病案归档。

第二优先级是答辩完整度：

1. 处置管理。
2. 处方模板。
3. 统一退款。
4. 退药、发票、补打、日结。
5. 质量反馈和 AI 采纳统计。
6. 管理端知识库和 RAG。

第三优先级是增强体验：

1. WebSocket 或轮询通知。
2. AI 流式输出。
3. 更细的管理端筛选和统计。
4. 前端录屏友好的流程进度视图。
