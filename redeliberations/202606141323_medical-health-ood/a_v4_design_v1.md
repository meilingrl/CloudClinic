# 东软智慧云脑诊疗平台架构级 OOD 设计方案（v4）

## 概述

本方案面向基于 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、JWT、Knife4j 与 Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia 的智能诊疗教学平台。系统采用模块化单体作为核心形态，以 REST API 作为前后端契约，以一次门诊 `VisitCase` 作为业务主线，以独立子流程状态机承载挂号、候诊、检查、检验、处置、处方、支付、发药、病历、病案归档和 AI 调用。

平台目标不是构建真实生产级 HIS，也不是让大模型独立诊断，而是形成可运行、可联调、可演示、可答辩说明的门诊闭环：统一登录和角色工作台进入、患者 AI 预问诊和智能分诊、挂号候诊、医生叫号初诊、AI 辅助诊断与医嘱建议、医生确认检查检验和处置、模拟缴费、医技执行和结果回流、处方模板和 AI 处方审核、模拟支付、药房发药、AI 病历生成、医生确认保存、病案归档和质量反馈。

架构核心约束如下：

- `VisitCase` 只表达一次就诊的总体阶段、归档条件和跨模块索引，不吞并所有业务状态。
- 检查、检验、处置、处方、支付、发药分别维护独立生命周期，支持多订单、多支付、多结果并行。
- AI 输出统一是建议、草稿、风险提示、摘要或初步报告，必须经过医生、医技人员或药房人员等人工确认后才能成为正式业务记录。
- 预问诊可发生在挂号前，先归属患者和会话，挂号成功后再绑定 `VisitCase`。
- 身份认证采用全角色统一入口，前端工作台选择和后端授权都以 JWT claims 与当前激活角色为准。
- 前端长流程恢复不依赖本地 store，而依赖就诊概览、可执行动作和各子流程读模型接口。

## 模块划分

### 后端分层

接口层由 Controller、请求 DTO、响应 DTO、Validation、JWT 过滤器、统一响应和 Knife4j 注解组成。它负责认证、角色校验、参数校验、HTTP 状态码和 API 文档，不承载业务决策。

应用服务层负责用例编排，聚合多个领域对象和 Repository，在事务边界内完成状态变更。核心服务包括 `AuthApplicationService`、`RegistrationApplicationService`、`ConsultationApplicationService`、`VisitOverviewApplicationService`、`OrderApplicationService`、`TreatmentApplicationService`、`PaymentApplicationService`、`MedicalTechApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`、`MedicalRecordApplicationService`、`CaseArchiveApplicationService`、`AiApplicationService`、`AdminCatalogApplicationService` 和 `QualityFeedbackApplicationService`。

领域层负责实体、值对象、枚举、领域服务和状态机规则。核心领域服务包括 `AuthPolicy`、`VisitLifecyclePolicy`、`RegistrationPolicy`、`OrderStatePolicy`、`TreatmentExecutionPolicy`、`PaymentPolicy`、`PrescriptionPolicy`、`DispensePolicy`、`CaseArchivePolicy`、`AiResultPolicy` 和 `CatalogAvailabilityPolicy`。

基础设施层负责 Spring Data JPA Repository、MySQL 落表、AI HTTP Client、模拟 AI Client、RAG 检索适配、JWT 工具、文件或对象存储引用、系统配置和日志。

### 业务模块边界

身份权限模块负责统一登录、JWT、账号状态、角色集合、当前激活角色和当前操作者上下文。患者、门诊医生、检查医生、检验医生、药房人员、管理员和可选收费员共用账号模型，角色决定端侧路由和后端授权。

基础资料模块负责科室、员工、药品、检查项目、检验项目、处置项目、处方模板、知识库条目、排班和模拟库存。它向挂号、分诊、坐诊、处方、医技、收费和药房提供可用目录校验。

预问诊与分诊模块负责挂号前患者症状采集、AI 分诊、推荐科室医生和预问诊摘要。它可以独立于 `VisitCase` 存在，挂号后绑定到就诊。

挂号候诊模块负责医生时段选择、挂号创建、取消、候诊票、医生叫号和接诊。挂号成功时创建 `VisitCase`，并尝试绑定未使用的预问诊会话。

门诊坐诊模块负责医生工作台的叫号、初诊、AI 辅助、检查检验处置确认、结果查看、诊断确认、处方入口、病案查看和病历生成入口。它通过就诊概览读模型恢复长流程页面。

医技模块负责检查任务、检验任务、执行、AI 初步报告、最终结果、结果更正和回流。检查与检验分表建模，任务视图统一。

处置模块负责非药品类门诊治疗或护理项目的申请、收费、执行、撤回、退费和归档。处置由独立执行入口闭合“申请-收费-执行-记录-归档”链路，不混入处方明细。

处方用药模块负责处方模板、处方草稿、医生确认、AI 审核、处方状态、处方费用、处方列表和详情查询。患者侧处方视图是处方查询能力的授权过滤视图。

收费支付模块负责挂号费、检查费、检验费、处置费、处方费的费用记录、模拟支付、退费、模拟发票、发票补打和日结统计。支付记录是执行医技、处置和发药的门禁。

药房模块负责已支付处方的待发药列表、发药确认、退药处理、模拟库存扣减和发药记录归档。

病历病案模块负责 AI 病历草稿、正式病历、就诊资料归集、病案完整性检查、归档、归档后补充和病案读模型。

AI 能力模块负责智能分诊、辅助诊断、医嘱建议、医技初步报告、处方审核、病历生成、Prompt 版本、RAG 检索、调用记录、结果解析、失败降级和人工确认状态。

质量反馈模块负责患者评价、医生对 AI 建议采纳或修改原因、处方审核风险处理结果、病历生成修改痕迹等轻量反馈，作为答辩统计和质量闭环增强。

## 核心抽象与持久化边界

所有独立表建议包含 `id`、`createdAt`、`updatedAt`、`createdBy`、`updatedBy`、`version`，管理类表增加 `enabled`，业务类表增加 `deleted` 或 `cancelled` 语义字段。JPA 关联建议以“多对一保留外键 id，关键查询用 Repository 或 read model 聚合”为默认策略，避免在教学项目中过深级联导致联调困难。

### 身份、患者、员工和科室

`UserAccount` 是账号实体，承担登录凭据、账号状态和角色集合管理。它与 `PatientProfile`、`StaffProfile` 通过业务 id 关联，不级联删除。账号唯一约束为用户名和可选手机号。

`RoleAssignment` 是账号角色值对象或独立子表，表达账号具备的业务角色、默认角色和角色启停状态。多角色账号登录后必须选择或确认当前激活角色。

`PatientProfile` 是患者长期档案，承担患者编号、基础身份、过敏史、既往史和联系方式管理。它不属于 `VisitCase` 聚合内部。

`StaffProfile` 是员工档案，承担医生、检查医生、检验医生、药房人员、管理员和收费员的人员信息、科室归属、职称、擅长和可挂号标志管理。

`Department` 是科室基础资料，承担科室编码、名称、类型、位置、启停和排序。历史挂号和病案保留科室快照，新业务选择只允许启用科室。

`DoctorSchedule` 是医生排班实体，承担出诊日期、时段、号源和挂号费。挂号创建通过状态条件更新扣减号源。

### 预问诊、挂号、候诊和就诊

`PreConsultationSession` 是挂号前问诊会话，承担患者症状、病史、诉求、对话摘要、分诊结果和使用状态。挂号前只关联患者，挂号成功后绑定 `visitCaseId` 并冻结核心摘要。

`TriageResultRecord` 是 AI 分诊结果读模型，承担推荐科室、推荐医生候选、推荐理由、紧急程度、置信度、解析状态和 AI 调用记录关联。它不直接驱动挂号状态。

`Registration` 是挂号聚合根，承担患者、医生、科室、排班、费用状态、挂号状态和取消原因。挂号成功创建 `QueueTicket` 和 `VisitCase`。

`QueueTicket` 是候诊票实体，承担队列日期、序号、叫号、过号、接诊和结束状态。它归属挂号候诊模块，不作为挂号字段内嵌。

`VisitCase` 是一次门诊就诊实体，承担就诊编号、患者、医生、科室、挂号、主流程阶段、归档状态和最后活动时间。它只保存总体阶段和归档条件，不保存每个子流程的详细状态。

`VisitOverview` 是面向前端的读模型，不是领域真相。它聚合患者摘要、医生摘要、预问诊摘要、初诊、诊断、检查检验处置、处方、支付、发药、病历、病案状态、子流程摘要和可执行动作，用于医生端、患者端和病案管理页面恢复长流程。

`AvailableAction` 是读模型值对象，表达当前用户在当前角色下可执行的动作、动作原因、禁用原因和目标接口。它由应用服务根据角色、状态和授权计算，不由前端自行推断。

### 医嘱、检查、检验、处置和结果

`ExaminationItem`、`LabTestItem` 和 `TreatmentItem` 是基础资料实体，分别承担检查项目、检验项目和处置项目的编码、名称、价格、适用范围、执行科室和启停规则。

`ExaminationOrder`、`LabTestOrder` 和 `TreatmentOrder` 是临床医嘱实体，承担申请编号、就诊、患者、医生、项目、临床目的、状态、支付记录、撤回原因和确认时间。三者共享医嘱状态语义，但独立落表以保持检查、检验、处置的业务差异。

`TreatmentExecutionTask` 是处置执行任务实体或读模型，承担处置订单支付后的待执行队列、执行科室、执行人员、接收时间和完成时间。它让处置不只停留在医生申请入口。

`TreatmentExecutionRecord` 是处置执行事实，承担处置订单、就诊、执行人员、执行时间、执行说明、材料使用摘要和执行状态。它与收费分离，只表达执行记录，完成后回写 `TreatmentOrder` 并进入病案资料归集。

`MedicalTechTask` 是检查和检验任务实体或统一读模型，承担任务编号、订单类型、订单 id、就诊、患者、执行科室、执行人员、状态、接收时间和完成时间。唯一约束为订单类型和订单 id。

`ExaminationResult` 和 `LabTestResult` 是最终结果实体，承担报告文本、结构化指标或附件引用、AI 初步报告、最终结论、结果状态、录入人员、审核人员和更正版本。更正不覆盖历史结果，通过版本链保留。

### 处方、药品、支付、发票和药房

`DrugItem` 是药品基础资料，承担药品编码、名称、规格、剂型、单位、单价、模拟库存、可发药状态、禁忌摘要和启停。停用药品不允许新处方选择，历史处方仍可显示快照。

`PrescriptionTemplate` 和 `PrescriptionTemplateItem` 是处方模板实体，承担公共、科室和个人模板的范围、启停、适用诊断关键词和模板药品明细。模板只辅助生成草稿，不能绕过医生确认和 AI 审核。

`Prescription` 是处方聚合根，承担处方编号、就诊、患者、医生、诊断、来源模板、状态、AI 审核记录、支付记录、确认时间和撤回原因。同一就诊可存在多张处方。

`PrescriptionItem` 是处方明细实体，承担药品 id、药品名称规格快照、数量、剂量、用法、频次、疗程、单价快照和备注。药品快照保证历史处方不受基础资料变更影响。

`PaymentRecord` 是费用和支付实体，承担支付编号、付款患者、就诊、业务类型、业务对象、金额、状态、支付方式、支付时间、退款金额、退款原因和发票关联。业务类型和业务对象 id 建议唯一，防止同一对象重复生成有效费用。

`InvoiceRecord` 是模拟发票实体，承担发票号、患者、支付记录、金额、开票状态、补打次数和开票时间。教学范围内可模拟发票号和补打记录，不接入真实税控系统。

`SettlementRecord` 是日结统计实体，承担日期、操作员、总金额、退款金额、记录数量和状态。它用于管理端或收费员端统计，不驱动医疗流程。

`DispenseRecord` 是发药实体，承担处方、就诊、患者、药师、发药状态、发药时间、退药时间、退药原因和库存处理结果。一张处方最多一个当前有效发药记录。

### 病历、病案、AI 和反馈

`MedicalRecord` 是正式病历实体，承担就诊、患者、医生、主诉、现病史、既往史、体格检查、检查检验摘要、处置摘要、诊断、治疗意见、处方摘要、状态、AI 草稿和确认时间。

`MedicalRecordDraft` 是 AI 病历草稿实体，承担就诊、AI 调用记录、结构化草稿、原始文本、解析状态、医生编辑状态和确认状态。它不能直接归档为正式病历。

`CaseArchive` 是病案归档快照，承担就诊、归档状态、资料完整性标记、缺失项列表、归档时间、归档人、归档摘要和归档后补充标记。归档后追加结果通过补充记录或更正版本标记，不直接重写历史归档事实。

`CaseArchiveSupplement` 是归档后补充记录，承担补充来源、关联对象类型、关联对象 id、补充原因、补充时间和操作者。它让归档后结果更正或补充可以追溯。

`AiInteractionRecord` 是 AI 调用记录，承担调用编号、场景、就诊、患者、业务对象类型、业务对象 id、请求摘要、响应摘要、原始响应引用、Prompt 版本、模型名称、调用状态、解析状态、风险等级、置信度、失败原因和人工确认状态。所有 AI 能力都必须记录。

`KnowledgeEntry` 是知识库基础资料，承担条目编码、标题、分类、内容、标签、来源、启停和版本。停用条目不参与新 RAG 检索。

`QualityFeedbackRecord` 是质量反馈记录，承担就诊、患者、员工、反馈类型、关联对象、评分、采纳状态、修改原因、风险处理结果和文本说明。它支撑患者评价、AI 建议采纳统计和病历修改痕迹。

## 主流程与子流程状态机

### VisitCase 总体阶段

`VisitCaseStage` 建议包括 `REGISTERED`、`WAITING`、`CONSULTING`、`ORDERS_PENDING_PAYMENT`、`ORDERS_IN_PROGRESS`、`RESULTS_PENDING_REVIEW`、`DIAGNOSIS_CONFIRMED`、`PRESCRIPTION_PENDING_PAYMENT`、`PHARMACY_PENDING`、`MEDICAL_RECORD_PENDING`、`ARCHIVE_READY`、`ARCHIVED` 和 `CLOSED_CANCELLED`。

`VisitCase` 阶段由应用服务根据子流程集合计算或推进。它不强制只有一个线性路径：同一就诊可同时存在待支付检查、已完成检验、待执行处置和处方草稿。前端展示时读取 `VisitCaseStage` 作为主进度，同时读取各子流程摘要展示具体待办。

归档条件为挂号未取消、医生已确认诊断、所有未撤回检查检验处置均处于完成或已取消状态、所有有效支付无待处理退款、有效处方已发药或明确无需发药、正式病历已保存。若归档后追加结果或结果更正，创建补充记录并将病案标记为“有归档后补充”，不回退为未归档。

### 检查、检验和处置状态

`ClinicalOrderStatus` 对检查、检验、处置共用语义，包括 `DRAFT`、`CONFIRMED`、`PAYMENT_PENDING`、`PAID`、`TASK_CREATED`、`IN_PROGRESS`、`COMPLETED`、`CANCELLED`、`REFUND_PENDING`、`REFUNDED`。医生确认后进入待支付；支付成功后进入已支付并生成任务；执行人员接收后进入执行中；录入结果或执行记录后完成。

处置支付成功后由 `PaymentApplicationService` 通知 `TreatmentApplicationService` 创建 `TreatmentExecutionTask`，并将 `TreatmentOrder` 从 `PAYMENT_PENDING` 推进到 `PAID` 或 `TASK_CREATED`。执行人员接收任务后进入 `IN_PROGRESS`；保存执行记录后写入 `TreatmentExecutionRecord`，回写 `TreatmentOrder.COMPLETED`，刷新 `VisitOverview` 和 `CaseArchive` 资料完整性。

未支付医嘱可撤回并取消费用；已支付未执行医嘱走退费流程；执行中和已完成禁止普通撤回，只允许结果更正、补充说明或按配置发起退费审核。

### 处方、支付、发药和发票状态

`PrescriptionStatus` 包括 `DRAFT`、`AI_REVIEW_PENDING`、`AI_REVIEWED`、`DOCTOR_CONFIRMED`、`PAYMENT_PENDING`、`PAID`、`DISPENSING`、`DISPENSED`、`WITHDRAWN`、`RETURNED`。禁止未确认处方支付，禁止未支付发药。

`PaymentStatus` 包括 `UNPAID`、`PAYING`、`PAID`、`REFUND_PENDING`、`REFUNDED`、`CANCELLED`。支付必须幂等，同一业务对象只能有一个有效待支付或已支付记录。

`InvoiceStatus` 包括 `ISSUED`、`REPRINTED`、`VOIDED`。教学项目不对接真实发票系统，补打只增加补打次数、记录操作者和补打时间。

`DispenseStatus` 包括 `PENDING`、`PREPARING`、`DISPENSED`、`RETURN_REQUESTED`、`RETURNED`、`CANCELLED`。药房只读取已支付处方。退药后处方状态转为已退药或扩展为部分退药，并记录库存处理结果。

### 病历、病案和 AI 确认状态

`MedicalRecordStatus` 包括 `DRAFT_GENERATED`、`DOCTOR_EDITING`、`SAVED`、`ARCHIVED`、`AMENDED`。AI 生成草稿后进入医生编辑，保存后成为正式病历，归档后如需修改创建修订记录。

`CaseArchiveStatus` 包括 `NOT_READY`、`READY`、`ARCHIVED`、`SUPPLEMENT_REQUIRED`、`SUPPLEMENTED`。完整性检查只给出可归档性和缺失项，不替代子流程状态。

`AiScene` 至少包括 `TRIAGE`、`DIAGNOSTIC_ASSIST`、`ORDER_SUGGESTION`、`MEDICATION_SUGGESTION`、`PRESCRIPTION_REVIEW`、`MEDICAL_RECORD_DRAFT`、`EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST` 和 `TECH_REPORT_ASSIST`。其中 `TECH_REPORT_ASSIST` 可作为统一医技报告场景，或由检查和检验两个细分场景替代。

`AiConfirmationStatus` 包括 `NOT_REQUIRED`、`PENDING_HUMAN_REVIEW`、`ACCEPTED`、`MODIFIED`、`REJECTED`。智能分诊由患者确认是否用于挂号；辅助诊断、医嘱建议、处方审核、病历生成由医生确认；医技初步报告由检查医生或检验医生确认。前端展示 AI 标签时必须同时展示人工确认状态。

## 应用服务与行为契约

`AuthApplicationService` 负责统一登录、当前用户查询、角色切换和登出。它调用 `AuthPolicy` 校验账号状态、密码、角色可用性和工作台入口，并生成包含必要 claims 的 JWT。

`RegistrationApplicationService` 负责创建挂号、取消挂号、生成候诊票、创建 `VisitCase`、绑定预问诊、扣减号源和恢复号源。事务边界覆盖号源扣减、挂号、候诊票和就诊创建。

`ConsultationApplicationService` 负责医生叫号、接诊、保存初诊、确认诊断、读取医生就诊相关数据。它调用 `RegistrationPolicy` 校验候诊状态，调用 `VisitLifecyclePolicy` 推进主阶段。

`VisitOverviewApplicationService` 负责构建 `VisitOverview` 和 `AvailableAction`。它只读聚合多个模块的最新状态，面向医生工作台、患者就诊记录、病案管理和刷新恢复，不承担状态变更。

`OrderApplicationService` 负责医生确认检查和检验申请，创建费用，撤回医嘱，读取就诊下医嘱集合。事务边界覆盖订单创建和支付记录创建。

`TreatmentApplicationService` 负责处置申请、支付后任务生成、任务接收、执行记录保存、撤回、退费和处置读模型。它与 `PaymentApplicationService` 协作闭合处置链路。

`PaymentApplicationService` 负责模拟支付、退费、费用列表、发票、补打和日结。支付成功后发布领域事件或直接回调医技、处置、药房模块生成任务或待办。

`MedicalTechApplicationService` 负责检查检验任务列表、接收任务、AI 初步报告读取、最终结果提交和结果更正。它校验支付状态和订单状态，结果提交后通知门诊医生端可查看。

`PrescriptionApplicationService` 负责处方草稿、模板套用、AI 审核、医生确认、处方列表、处方详情和撤回。确认处方时校验诊断、药品启用、药品可发状态和 AI 审核结果记录；高风险 AI 结果不自动阻断，但要求医生填写处理原因。

`PharmacyApplicationService` 负责待发药列表、发药、退药和模拟库存更新。发药事务覆盖发药记录、处方状态和库存扣减。

`MedicalRecordApplicationService` 负责 AI 病历生成、草稿读取、医生保存、病历列表和详情。它从 `VisitCase` 聚合读取预问诊、初诊、结果、处置、处方和发药摘要，AI 失败时允许医生手动保存病历。

`CaseArchiveApplicationService` 负责病案资料完整性检查、归档、归档视图和归档后补充。它调用 `CaseArchivePolicy` 计算是否可归档，不直接修改子流程结果。

`AiApplicationService` 负责所有 AI 能力入口，封装请求模型、RAG 上下文、Prompt、AI Client、结果解析、降级结果和 `AiInteractionRecord`。它不直接创建正式医疗对象，只返回可确认建议。

## 接口契约

所有接口默认前缀为 `/api`，统一返回 `Result<T>`；成功状态码通常为 200，创建可为 201。认证失败返回 401，角色不足返回 403，资源不存在返回 404，参数错误返回 400，状态冲突返回 409，AI 或外部服务降级可返回 200 携带降级结果或 503 携带可手动继续的错误码。

### 身份权限接口

`POST /api/auth/login` 由游客调用。请求字段包括账号、密码和可选期望角色。响应字段包括 token、accountId、profileId、patientId 可选、staffId 可选、角色列表、当前角色、工作台入口、过期时间和账号状态。失败包括凭据错误 401、账号停用 403、无可用角色 403、多角色但未选择角色 409。

`GET /api/auth/me` 由已登录用户调用。响应字段包括 accountId、profileId、患者或员工摘要、角色列表、当前角色、工作台入口、账号状态、token 过期时间和前端菜单能力标记。前端刷新后通过该接口恢复 `authStore`。

`POST /api/auth/switch-role` 由多角色账号调用。请求字段包括 targetRole。响应字段包括新 token、当前角色、工作台入口和过期时间。状态校验为目标角色必须属于账号且未停用。失败包括角色不存在 403、账号停用 403。

`POST /api/auth/logout` 由已登录用户调用。响应字段包括登出状态。若后端不维护 token 黑名单，也应让前端清理 token 和当前用户。

JWT claims 至少包括 subject/accountId、roles、activeRole、patientId 可选、staffId 可选、departmentId 可选、profileId、expiresAt。无角色访问返回 403；跨端越权返回 403；token 过期返回 401；账号停用后的请求返回 403 并要求前端清理登录状态。

`POST /api/patient/login` 可作为兼容入口保留，但语义上应委托统一登录能力；新前端统一使用 `/api/auth/login`。

### 患者端接口

`POST /api/patient/register` 由游客调用。请求字段包括用户名、密码、姓名、手机号、性别、生日、证件号和基础病史。响应字段包括 patientId、accountId、patientNo。

`GET /api/patient/info` 由患者调用。响应字段包括患者基础资料、过敏史、既往史和最近就诊摘要。

`POST /api/triage/consult` 由患者调用。请求字段包括 preConsultationSessionId 可选、主诉、症状、病史、就诊诉求。响应字段包括 sessionId、triageResultId、推荐科室、推荐医生、理由、紧急程度、置信度、aiRecordId、患者确认状态和降级标志。

`GET /api/doctor/list` 和 `GET /api/doctor/detail` 由患者或管理员调用，用于科室筛选、医生详情和可挂号时段展示。

`POST /api/registration/create` 由患者调用。请求字段包括 scheduleId、doctorId、departmentId、patientRemark、幂等号，以及可选 `preConsultationSessionId` 或 `triageResultId`。若传入预问诊或分诊 id，后端必须校验其归属当前患者本人、未绑定其他有效挂号、未被冻结为不可复用，并且与所选科室或医生不一致时仍允许患者确认但记录“未采用 AI 推荐”状态。多个可用会话存在时前端必须传入明确 id，后端不自动猜测。重复绑定返回 409，跨患者绑定返回 403，已冻结或已归档会话返回 409。响应字段包括 registrationId、registrationNo、visitCaseId、queueTicketNo、预问诊绑定状态、患者确认状态、挂号状态和费用信息。

`GET /api/registration/list`、`POST /api/registration/cancel` 支撑患者挂号查询和取消。取消请求字段包括 registrationId、取消原因和可选幂等号。取消未接诊挂号时恢复号源；已绑定且未被后续就诊使用的预问诊会话恢复为可复用或按患者选择标记放弃；已进入医生接诊或已冻结为病案资料的会话不恢复，只在挂号记录中保留取消事实。已接诊取消返回 409。

`GET /api/payment/list` 由患者调用。请求字段包括 visitCaseId、status、businessType。响应字段包括费用编号、业务类型、业务摘要、金额、状态、可支付或可退费标志。

`POST /api/payment/pay` 由患者调用。请求字段包括 paymentRecordId、支付方式和幂等号。响应字段包括支付状态、业务对象新状态、发票信息和后续动作。重复支付返回 409 或幂等返回已支付结果。

`GET /api/patient/treatments` 由患者调用。请求字段包括 visitCaseId、状态、日期范围。响应字段包括处置申请、项目名称、支付状态、执行状态、执行记录摘要、可退费标志和可查看详情动作。只能查询本人记录。

`GET /api/patient/visit-records` 由患者调用。请求字段包括日期范围、状态。响应字段包括 visitCaseId、医生科室摘要、主流程阶段、诊断摘要、检查检验处置摘要、处方摘要、支付摘要、病历和病案状态。它是患者端就诊历史列表，不替代医生端病案归档。

`GET /api/patient/prescriptions`、`GET /api/patient/dispenses`、`GET /api/patient/medical-records` 是处方、取药和电子病历查询的患者授权过滤视图，可复用处方列表、发药列表和病历列表能力，只返回本人数据。

### 医生端与就诊概览接口

`GET /api/doctor/queue`、`POST /api/doctor/queue/call`、`POST /api/consultation/start`、`POST /api/consultation/initial-save`、`POST /api/diagnosis/confirm` 支撑医生叫号、接诊、初诊保存和诊断确认。医生只能操作当前医生或授权科室范围内的队列和就诊。

`GET /api/visit/{visitCaseId}/overview` 由患者本人、接诊医生、授权医技人员、药房人员或管理员按角色调用。响应字段包括患者摘要、医生科室摘要、预问诊摘要、挂号候诊状态、初诊和诊断摘要、检查订单摘要、检验订单摘要、处置订单和执行记录摘要、处方摘要、支付摘要、发药摘要、病历摘要、病案状态、资料完整性标记、缺失项列表、最后活动时间和版本号。不同角色返回不同可见字段，患者侧隐藏医生内部备注和质量反馈。

`GET /api/visit/{visitCaseId}/actions` 由前端长流程页面调用。响应字段包括当前角色可执行动作列表、动作编码、展示名称、目标接口、启用状态、禁用原因、状态冲突提示和建议刷新标记。典型动作包括保存初诊、创建检查、创建检验、创建处置、确认诊断、创建处方、生成病历、保存病历、病案检查、病案归档、支付、查看发票、执行处置和查看结果。

`GET /api/visit/{visitCaseId}/results` 由门诊医生调用。响应字段包括检查结果、检验结果、处置记录、结果状态和更正标记。

`POST /api/ai/diagnostic-assist`、`POST /api/orders/examination/create`、`POST /api/orders/lab-test/create`、`POST /api/orders/treatment/create` 支撑 AI 辅助、检查申请、检验申请和处置申请。订单创建响应包括订单 id 列表、支付记录列表、订单状态和就诊可执行动作刷新标记。

`POST /api/ai/medication-suggest` 由门诊医生在开方前调用。请求字段使用 `MedicationSuggestionRequest`，至少包括 visitCaseId、诊断或诊断假设、患者年龄性别、过敏史、既往史、检查检验结果摘要、当前已开医嘱和候选药品目录约束。响应字段使用 `MedicationSuggestionResult`，包括 aiRecordId、候选药品、剂量频次建议、疗程建议、禁忌提示、相互作用提示、推荐依据、风险等级、目录内外标记、降级标志和医生采纳状态。该接口只生成处方前辅助建议，不创建处方；若医生选择从建议生成草稿，调用处方创建接口并传入 sourceAiRecordId。

### 处置执行接口

`GET /api/treatment/tasks` 由处置执行人员、门诊医生或管理员按授权调用。请求字段包括 status、date、departmentId、visitCaseId。响应字段包括 taskId、treatmentOrderId、visitCaseId、患者摘要、项目摘要、支付状态、执行状态、申请医生、执行科室和可执行动作。只返回已支付且需要执行的处置任务。

`POST /api/treatment/tasks/accept` 由处置执行人员调用。请求字段包括 taskId。响应字段包括任务状态、执行人员、接收时间和订单状态。状态校验为任务待执行，重复接收或已完成返回 409。

`POST /api/treatment/execution/save` 由处置执行人员调用；教学简化模式下也可允许接诊医生调用。请求字段包括 treatmentOrderId 或 taskId、执行说明、材料使用摘要、执行时间和附件引用可选。响应字段包括 executionRecordId、treatmentOrderStatus、visitStage、archiveCompletenessChanged 和可执行动作。状态校验为已支付且已接收或允许直接执行。

`POST /api/treatment/cancel-or-refund` 由门诊医生、收费员或管理员按状态调用。请求字段包括 treatmentOrderId、原因、期望操作。未支付处置直接取消费用；已支付未执行进入退费并取消任务；已执行处置默认禁止退费，返回 409 或进入人工审核状态。

### 处方接口

`GET /api/prescription/templates` 由医生调用，返回公共、科室和个人模板列表及药品明细摘要。

`POST /api/prescription/create` 由门诊医生调用。请求字段包括 visitCaseId、diagnosisId、模板 id 可选、sourceAiRecordId 可选、药品明细、备注、是否自动 AI 审核。响应字段包括 prescriptionId、status、aiReviewId 可选。若 sourceAiRecordId 来自用药建议，处方记录保存 AI 建议采纳状态；若医生修改建议药品或剂量，应在后续质量反馈中记录修改原因。

`POST /api/prescription/check` 由门诊医生调用。请求字段包括 visitCaseId、prescriptionId 或草稿明细。响应字段包括 aiRecordId、风险等级、相互作用、禁忌、调整建议、人工确认状态和降级标志。

`POST /api/prescription/confirm` 由门诊医生调用。请求字段包括 prescriptionId、AI 风险处理说明可选。响应字段包括处方状态、支付记录和可执行动作。高风险审核结果要求填写处理说明。

`GET /api/prescription/list` 由医生、患者、药房人员或管理员按授权调用。请求字段支持 visitCaseId、patientId、doctorId、status、dateFrom、dateTo、riskLevel 和分页。响应字段包括处方主信息、患者和医生摘要、诊断摘要、药品明细快照摘要、AI 审核摘要、风险等级、支付记录摘要、发药记录摘要和可执行动作。患者角色自动限定本人，药房角色默认限定已支付或待发药处方。

`GET /api/prescription/detail` 由医生、患者、药房人员或管理员按授权调用。请求字段包括 prescriptionId。响应字段包括处方主信息、完整药品明细快照、诊断和检查检验摘要、AI 审核详情、风险处理说明、支付记录、发药记录、退药记录、状态流转摘要和可执行动作。患者侧详情是该能力的授权过滤视图。

### 医技端接口与 AI 初步报告

`GET /api/medical-tech/tasks` 由检查医生或检验医生调用。请求字段包括 type、status、date。响应字段包括 taskId、orderType、项目、患者摘要、支付状态、AI 初步报告标记。只返回已支付任务。

`POST /api/medical-tech/tasks/accept` 由医技人员调用。请求字段包括 taskId。响应字段包括任务状态、执行人员。状态校验为任务待执行。

`POST /api/ai/tech-report` 由检查医生或检验医生调用。请求字段使用统一 `TechReportGenerateRequest`。响应字段使用 `TechReportGenerateResult`，包括 aiRecordId、初步报告、结构化观察、风险提示、建议复核点、解析状态、置信度、人工确认状态和降级标志。

`POST /api/medical-tech/exam-result/save` 和 `POST /api/medical-tech/lab-result/save` 由对应角色调用。请求字段包括 orderId、报告文本、结构化指标或附件引用、AI 初步报告 id 可选。响应字段包括 resultId、结果状态、回流状态、visitOverviewRefreshRequired。状态校验为已支付、执行中或已接收。

`POST /api/medical-tech/result/correct` 由医技人员调用。请求字段包括 resultId、更正内容、更正原因。响应字段包括新 resultId、版本号、更正标记和病案补充状态。已归档病案允许追加更正，但不覆盖原结果。

### 药房、收费和发票接口

`GET /api/pharmacy/dispense/list` 由药房人员调用。请求字段包括 status、dateFrom、dateTo、patientKeyword、prescriptionNo、departmentId、doctorId、stockState、分页和排序。响应字段包括 dispenseRecordId 可选、prescriptionId、prescriptionNo、visitCaseId、患者摘要、医生科室摘要、支付记录摘要、处方明细快照、库存校验结果、可发药标志、不可发药原因、发药状态、退药状态和可执行动作。药房只读取已支付处方；未支付处方不进入待发药列表。

`POST /api/pharmacy/dispense/confirm` 由药房人员调用。请求字段包括 prescriptionId 或 dispenseRecordId、药师 staffId 从当前用户取得、幂等号、发药备注和可选库存校验确认标记。响应字段包括 dispenseRecordId、prescriptionStatus、dispenseStatus、库存扣减结果、缺药明细、不可发药明细、支付状态、发药时间和后续动作。状态校验为处方已支付且未发药；重复提交同一幂等号返回既有发药结果；处方已发药但幂等号不同返回 409。库存不足或药品不可发药时返回 409，并携带缺药或不可发药明细。教学范围默认不支持部分发药，任一明细不可发药则整张处方不能确认发药。

`POST /api/pharmacy/return` 由药房人员调用。请求字段包括 dispenseRecordId、退药类型、退药原因、退药明细可选和幂等号。响应字段包括 returnRecordId、dispenseStatus、prescriptionStatus、库存回补结果、退款建议、refundTriggered、paymentRecordId、refundRecordId 可选和后续动作。教学核心范围默认仅支持整张处方退药；若课程要求部分退药，退药明细必须精确到处方明细并生成部分退款建议。未发药退药、重复退药、已归档且禁止退药的病案返回 409。退药是否自动触发退款由配置决定：自动模式创建退费记录，手动模式只返回需收费员处理的退款建议。

`GET /api/invoices` 由患者、收费员或管理员调用。请求字段包括 patientId、visitCaseId、paymentRecordId、dateFrom、dateTo 和分页。响应字段包括 invoiceId、发票号、金额、支付记录摘要、开票状态、补打次数、开票时间和可补打标志。患者只能查询本人发票。

`GET /api/invoices/{invoiceId}` 由患者、收费员或管理员调用。响应字段包括发票主信息、支付明细、业务对象摘要、补打历史和作废状态。

`POST /api/invoices/{invoiceId}/reprint` 由患者、收费员或管理员按配置调用。请求字段包括补打原因。响应字段包括 invoiceId、补打次数、补打时间和模拟打印号。若课程裁剪补打能力，应保留该接口为 501 或返回“不支持补打，仅展示模拟发票号”的范围边界；本方案建议实现模拟补打记录。

`GET /api/admin/payments/settlement` 和 `POST /api/admin/payments/settlement` 用于日结查询和生成。失败包括日期重复日结 409。

### 管理端基础资料接口

管理端接口统一要求当前角色为管理员；只允许授权管理员新增、编辑、启停基础资料。分页列表统一请求字段包括 page、size、keyword、enabled、code、name、createdDateFrom、createdDateTo 和模块特定筛选项；统一响应字段包括 records、total、page、size。详情接口统一响应基础资料主信息、启停状态、被引用摘要、历史快照规则、最近修改人和最近修改时间。新增接口统一接收编码、名称、业务属性和 enabled，响应新 id、编码、启停状态和版本号；编辑接口统一接收可变业务属性和版本号，不允许覆盖历史业务快照；启停接口统一接收 enabled、reason 和版本号，响应启停结果、阻断引用列表和后续处理建议。新增和编辑失败时，参数缺失或格式错误返回 400，角色不足返回 403，编码或账号唯一约束冲突返回 409，版本变化或启停对象被当前新业务引用导致状态冲突返回 409。

`GET /api/admin/departments`、`GET /api/admin/departments/{id}`、`POST /api/admin/departments`、`PUT /api/admin/departments/{id}`、`PATCH /api/admin/departments/{id}/enabled` 维护科室。科室编码唯一；停用科室前校验是否存在未来排班、待接诊挂号、未完成医嘱或启用员工归属。历史挂号、病案、处方和费用保留科室名称快照，允许继续查看。

`GET /api/admin/staff`、`GET /api/admin/staff/{id}`、`POST /api/admin/staff`、`PUT /api/admin/staff/{id}`、`PATCH /api/admin/staff/{id}/enabled` 维护员工和医生。筛选字段包括 role、departmentId、doctorTitle、registrable。员工工号唯一；医生停用后不可新排班和新挂号，历史就诊保留医生姓名职称快照；存在未来有效排班时停用返回 409 或要求先停用排班。

`GET /api/admin/schedules`、`GET /api/admin/schedules/{id}`、`POST /api/admin/schedules`、`PUT /api/admin/schedules/{id}`、`PATCH /api/admin/schedules/{id}/enabled` 维护医生排班。筛选字段包括 doctorId、departmentId、dateFrom、dateTo、timeSlot、remainingOnly。医生、科室必须启用；同一医生同一日期时段唯一；已产生挂号的排班禁止删除，只允许停用未被预约的剩余号源或调整未来未预约号源。

`GET /api/admin/drugs`、`GET /api/admin/drugs/{id}`、`POST /api/admin/drugs`、`PUT /api/admin/drugs/{id}`、`PATCH /api/admin/drugs/{id}/enabled` 维护药品。筛选字段包括 drugCategory、stockState、dispensable、priceMin、priceMax。药品编码唯一；编辑价格后仅影响新处方和新费用，历史处方明细保留药品名称、规格、单位和单价快照；停用或设为不可发药后不能进入新处方，已支付待发药处方按处方明细快照展示并由药房库存规则决定是否可发药。

`GET /api/admin/examination-items`、`GET /api/admin/examination-items/{id}`、`POST /api/admin/examination-items`、`PUT /api/admin/examination-items/{id}`、`PATCH /api/admin/examination-items/{id}/enabled` 维护检查项目。筛选字段包括 executeDepartmentId、priceMin、priceMax。项目编码唯一；价格变更只影响新检查费用，历史订单保留项目名称和价格快照；停用后不可新开单，历史结果仍可归档。

`GET /api/admin/lab-test-items`、`GET /api/admin/lab-test-items/{id}`、`POST /api/admin/lab-test-items`、`PUT /api/admin/lab-test-items/{id}`、`PATCH /api/admin/lab-test-items/{id}/enabled` 维护检验项目。规则与检查项目一致，额外可筛选 specimenType。

`GET /api/admin/treatment-items`、`GET /api/admin/treatment-items/{id}`、`POST /api/admin/treatment-items`、`PUT /api/admin/treatment-items/{id}`、`PATCH /api/admin/treatment-items/{id}/enabled` 维护处置项目。筛选字段包括 executeDepartmentId、requiresExecution、priceMin、priceMax。价格快照写入处置订单和费用记录；停用后不可新申请，历史处置记录可查。

`GET /api/admin/prescription-templates`、`GET /api/admin/prescription-templates/{id}`、`POST /api/admin/prescription-templates`、`PUT /api/admin/prescription-templates/{id}`、`PATCH /api/admin/prescription-templates/{id}/enabled` 维护公共和科室处方模板。筛选字段包括 scope、departmentId、ownerDoctorId、enabled、diagnosisKeyword。模板编码或同范围模板名称唯一；模板明细引用启用药品；模板停用后不可新套用，历史处方保留来源模板 id 和药品快照。

`GET /api/admin/knowledge-entries`、`GET /api/admin/knowledge-entries/{id}`、`POST /api/admin/knowledge-entries`、`PUT /api/admin/knowledge-entries/{id}`、`PATCH /api/admin/knowledge-entries/{id}/enabled` 维护知识库条目。筛选字段包括 category、tag、source、version、enabled。条目编码和版本组合唯一；停用只影响新 RAG 检索，历史 AI 调用保留知识库版本引用。

`GET /api/admin/accounts`、`GET /api/admin/accounts/{id}`、`POST /api/admin/accounts`、`PUT /api/admin/accounts/{id}`、`PATCH /api/admin/accounts/{id}/enabled`、`PUT /api/admin/accounts/{id}/roles` 维护账号和角色。用户名和手机号唯一；角色枚举包括 PATIENT、OUTPATIENT_DOCTOR、EXAM_DOCTOR、LAB_DOCTOR、PHARMACIST、ADMIN、CASHIER、TREATMENT_OPERATOR；停用账号后新 token 不可签发，既有请求返回 403。修改角色不删除历史业务记录，只影响后续授权。

### 质量反馈接口

`POST /api/quality/patient-feedback` 由患者调用。请求字段包括 visitCaseId、评分、反馈类型、文本说明和匿名标记可选。响应字段包括 feedbackId、可编辑截止时间和统计刷新标记。患者只能评价本人已接诊或已完成就诊；同一就诊同一反馈类型默认只允许一条可编辑记录，重复提交返回 409 或按配置覆盖草稿。

`POST /api/quality/ai-adoption` 由医生、医技人员或药房人员在处理 AI 建议后调用，也可由应用服务自动生成。请求字段包括 aiRecordId、visitCaseId、关联对象类型、关联对象 id、采纳状态、修改原因、风险处理结果和说明。响应字段包括 feedbackId、采纳状态和统计刷新标记。采纳状态包括 ACCEPTED、MODIFIED、REJECTED、IGNORED、FAILED_FALLBACK；自动生成记录标记 autoGenerated=true，人工补充原因后转为可审计反馈。

`GET /api/admin/quality/feedbacks` 由管理员调用。请求字段包括 feedbackType、visitCaseId、patientId、staffId、aiScene、adoptionStatus、dateFrom、dateTo、autoGenerated 和分页。响应字段包括反馈主信息、角色、关联对象摘要、评分、采纳状态、修改原因、是否自动生成、可编辑性和创建时间。权限过滤为管理员可查全量，医生只能通过医生端查询本人相关反馈，患者只能查本人提交反馈。

`GET /api/admin/quality/statistics` 由管理员调用。请求字段包括 dateFrom、dateTo、departmentId、doctorId、aiScene 和 feedbackType。响应字段包括患者平均评分、反馈数量、AI 建议采纳率、修改率、拒绝率、高风险处理率和按场景分组统计。

`GET /api/admin/quality/ai-adoption-rate` 由管理员或教学答辩统计页面调用。请求字段包括 aiScene、departmentId、doctorId、dateFrom、dateTo。响应字段包括 scene、totalCount、acceptedCount、modifiedCount、rejectedCount、fallbackCount、adoptionRate 和趋势数据。

### 病历与病案归档接口

`POST /api/medical-record/generate` 由门诊医生调用。请求字段包括 visitCaseId、补充说明。响应字段包括 draftId、结构化病历字段、原始文本、解析状态、aiRecordId、降级标志。

`POST /api/medical-record/save` 由门诊医生调用。请求字段包括 visitCaseId、draftId 可选、结构化病历字段。响应字段包括 medicalRecordId、状态、病案完整性变化和可执行动作。

`GET /api/medical-record/list`、`GET /api/medical-record/detail` 支持医生按患者或 visitCase 查询，患者只能看本人。

`GET /api/case-archive/{visitCaseId}` 由接诊医生、管理员或患者本人按授权调用。响应字段包括归档状态、归档摘要、资料完整性标记、缺失项列表、各子流程摘要、归档后补充列表、归档时间、归档人和可执行动作。患者侧只读。

`POST /api/case-archive/check` 由接诊医生或管理员调用。请求字段包括 visitCaseId。响应字段包括 canArchive、archiveStatus、completenessFlag、missingItems、blockingItems、warningItems、子流程状态摘要和建议动作。缺失正式病历、未完成订单、待退款、未发药处方等返回 canArchive=false。

`POST /api/case-archive/archive` 由接诊医生或管理员调用。请求字段包括 visitCaseId、确认说明和幂等号。响应字段包括 archiveId、archiveStatus、archivedAt、archivedBy 和归档摘要。状态校验为完整性检查通过且版本未变化；若检查后状态变化返回 409 并要求重新检查。

`POST /api/case-archive/supplement` 由接诊医生、医技人员或管理员按补充来源调用。请求字段包括 visitCaseId、关联对象类型、关联对象 id、补充原因和补充摘要。响应字段包括 supplementId、archiveStatus、supplementFlag 和病案详情刷新标记。未归档病案不需要补充记录，返回 409 或引导直接更新子流程。

## AI 请求响应模型

`TriageRequest` 包含 patientId、主诉、症状、病史、就诊诉求、年龄性别摘要和可选 RAG 上下文。`TriageResult` 包含推荐科室、推荐医生候选、紧急程度、推荐理由、建议就诊方式、置信度、原始文本、解析状态、降级原因和患者确认状态。

`DiagnosticAssistRequest` 包含 visitCaseId、预问诊摘要、初诊记录、患者过敏史、既往史和历史病历摘要。`DiagnosticAssistResult` 包含可能诊断列表、依据、风险提示、需排除情况、建议检查、建议检验、建议处置、置信度、原始文本、解析状态和医生确认状态。

`OrderSuggestionRequest` 包含 visitCaseId、初诊记录、诊断假设和项目目录约束。`OrderSuggestionResult` 包含检查建议、检验建议、处置建议、推荐原因、优先级、不建议项目说明、解析状态和医生采纳状态。

`TechReportGenerateRequest` 包含 taskId、orderType、visitCaseId、项目目录约束、检查观察文本、检验指标草稿、附件引用、患者摘要、申请目的和可选 RAG 上下文。`orderType` 区分 examination 与 lab-test；检查场景重点使用观察文本和附件引用，检验场景重点使用指标草稿和参考范围。

`TechReportGenerateResult` 包含 aiRecordId、scene、初步报告文本、结构化观察或指标解释、异常提示、风险提示、建议复核点、原始文本、解析状态、置信度、降级原因和医技人员确认状态。解析失败但原始文本可读时，前端展示原始文本并提示医技人员手动整理；外部服务不可用时返回空结构化字段和可手动继续提示。

`PrescriptionReviewRequest` 包含 visitCaseId、诊断、患者年龄性别、过敏史、检查检验结果摘要、处方药品明细。`PrescriptionReviewResult` 包含风险等级、药物相互作用、禁忌提示、剂量频次建议、替代建议、必须人工说明项、原始文本、解析状态和医生处理状态。

`MedicationSuggestionRequest` 包含 visitCaseId、诊断或诊断假设、主诉和初诊摘要、患者年龄性别、过敏史、既往史、检查检验结果摘要、当前医嘱、可选候选药品目录、禁用药品目录和 RAG 上下文。该模型用于处方创建前的辅助用药，不等同于处方审核。

`MedicationSuggestionResult` 包含 aiRecordId、候选药品列表、每个候选药品的推荐剂量、频次、疗程、用法说明、适用依据、禁忌和相互作用提示、风险等级、目录内外标记、替代药建议、需医生确认项、原始文本、解析状态、降级原因和医生采纳状态。若 AI 服务失败，返回空候选列表、degraded=true 和可手动开方提示；若候选药品不在目录中，只能作为文本建议展示，不能直接生成处方明细。

`MedicalRecordGenerateRequest` 包含 visitCaseId、预问诊、初诊、检查检验结果、处置记录、诊断、处方、发药和医生补充说明。`MedicalRecordDraft` 包含主诉、现病史、既往史、体格检查、辅助检查、处置摘要、诊断、处理意见、处方摘要、随访建议、原始文本、解析状态、医生编辑状态和确认状态。

AI 降级结果统一包含 `degraded=true`、可展示提示、可手动继续标志、失败原因分类和 aiRecordId。所有 AI 请求都写入 `AiInteractionRecord`，并通过 `scene` 与业务对象关联。人工确认角色由场景决定：分诊为患者，诊断和处方为门诊医生，医技报告为检查医生或检验医生，病历为门诊医生。

## 前端结构设计

路由树建议以角色工作台组织：`/login`、`/workspace-select`、`/patient/register`、`/patient/home`、`/patient/triage`、`/patient/doctors`、`/patient/registrations`、`/patient/payments`、`/patient/treatments`、`/patient/prescriptions`、`/patient/invoices`、`/patient/records`；`/doctor/queue`、`/doctor/visit/:visitCaseId`、`/doctor/prescription/:visitCaseId`、`/doctor/medical-record/:visitCaseId`、`/doctor/cases`、`/doctor/templates`；`/tech/tasks`、`/tech/result/:taskId`；`/treatment/tasks`；`/pharmacy/dispense`；`/admin/departments`、`/admin/staff`、`/admin/catalogs`、`/admin/templates`、`/admin/knowledge`、`/admin/settlement`、`/admin/quality`。

Pinia store 包括 `authStore`、`patientStore`、`registrationStore`、`visitStore`、`orderStore`、`treatmentStore`、`paymentStore`、`prescriptionStore`、`medicalRecordStore`、`caseArchiveStore`、`invoiceStore`、`aiStore`、`catalogStore` 和 `notificationStore`。Store 不作为业务真相，只缓存当前页面数据、loading、错误、分页和最近一次 AI 调用状态；刷新后通过 API 恢复。

API client 模块按后端分组：`authApi`、`patientApi`、`doctorApi`、`registrationApi`、`triageApi`、`consultationApi`、`visitApi`、`orderApi`、`treatmentApi`、`paymentApi`、`invoiceApi`、`medicalTechApi`、`prescriptionApi`、`pharmacyApi`、`medicalRecordApi`、`caseArchiveApi`、`adminCatalogApi`、`aiApi`、`qualityApi`。Axios 拦截器自动携带 JWT，401 清理登录并跳转，403 展示无权限，409 展示状态已变化并触发刷新。

`authStore` 保存 token、accountId、profileId、roles、activeRole、patientId、staffId、departmentId、expiresAt 和 workspaceEntry。应用启动时先调用 `/api/auth/me`；多角色账号跳转 `/workspace-select` 并调用 `/api/auth/switch-role`；账号停用、token 过期或角色失效时清空状态。

角色守卫规则为患者只能访问 `/patient`，门诊医生访问 `/doctor`，检查医生和检验医生访问 `/tech`，处置执行人员访问 `/treatment` 或授权的医生端处置页，药房人员访问 `/pharmacy`，管理员访问 `/admin`。多角色账号可在登录后选择工作台。后端仍必须二次校验角色。

关键页面到接口映射如下：患者 AI 分诊页调用 `/api/triage/consult` 和医生列表；挂号页调用医生列表、详情和挂号创建；患者费用页调用费用列表和支付；患者处置记录页调用 `/api/patient/treatments`；患者发票页调用 `/api/invoices`、详情和补打；患者就诊记录页调用 `/api/patient/visit-records` 和 `/api/visit/{visitCaseId}/overview`；医生队列页调用队列、叫号和接诊；医生就诊工作台调用就诊概览、可执行动作、初诊保存、AI 辅助、医嘱创建、结果列表和诊断确认；医生处方页调用模板、处方列表、详情、创建、AI 审核和确认；医技任务页调用任务列表、接收、AI 初步报告和结果保存；处置任务页调用处置任务、接收、执行保存和退费取消；药房页调用待发药、发药和退药；病案归档页调用就诊概览、病案详情、完整性检查、归档和补充；AI 调用页面统一展示 loading、失败降级、空状态、人工确认和重试。

长流程恢复规则为：页面进入时以 `visitCaseId` 拉取就诊概览、子流程状态和可执行动作；若用户刷新、切换设备或 AI 调用失败，页面根据后端状态恢复按钮可用性。空状态只显示当前无任务或无记录。AI loading 超时后允许取消等待并手动继续。

## 管理端和数据治理规则

所有基础资料必须有编码、名称、启停状态、创建更新时间和操作者。编码用于接口和导入导出，名称用于展示。编码创建后不建议修改；若必须修改，需要保留历史业务快照。

药品、检查项目、检验项目、处置项目都有价格，费用生成时写入价格快照。基础资料价格变更不影响已生成费用和历史处方。停用对象不允许新业务选择，但历史挂号、医嘱、处方、病历和病案仍可查看。

医生归属科室决定挂号、队列和医生端数据范围。处方模板范围分为公共、科室和个人；公共模板可由管理端维护，个人模板由医生维护。模板停用后不可新套用，历史处方保留来源模板引用和药品快照。

药品库存可采用模拟库存。若启用库存校验，发药时扣减，退药时按配置回补；若关闭库存校验，药房端仍展示模拟库存状态和可发药标志。不可发药药品不允许进入新处方。

知识库条目启停影响新 AI RAG 检索，不影响历史 AI 调用记录。Prompt 版本和知识库版本应记录到 `AiInteractionRecord`，便于答辩说明。

## 核心表字段与关系设计

字段表用于指导 Spring Data JPA 与 MySQL ER 设计；审查、答辩和后续编码可在此基础上扩展审计字段。未列出的通用审计字段按“核心抽象与持久化边界”统一补齐。

| 表 | 关键字段 | Java 类型 | MySQL 建议 | 必填 | 枚举/约束 | 关系、快照和索引 |
|---|---|---|---|---|---|---|
| departments | id, code, name, type, location, enabled, sortOrder | Long, String, Boolean, Integer | bigint, varchar, tinyint, int | code/name/type 必填 | code 唯一；type 为 OUTPATIENT/TECH/PHARMACY/ADMIN | 被 staff、schedule、visit、项目执行科室引用；历史业务保存 departmentNameSnapshot；索引 enabled,type |
| user_accounts | id, username, passwordHash, phone, accountStatus, defaultRole | Long, String | bigint, varchar | username/passwordHash/status 必填 | username 唯一；phone 唯一可空；status 为 ENABLED/DISABLED/LOCKED | 一对多 role_assignments；一对一可关联 patient 或 staff；索引 status |
| role_assignments | id, accountId, role, enabled | Long, String, Boolean | bigint, varchar, tinyint | accountId/role 必填 | accountId+role 唯一 | 多对一 user_accounts 持有外键；索引 role,enabled |
| patient_profiles | id, patientNo, accountId, name, gender, birthday, phone, idCardNo, allergyHistory, pastHistory | Long, String, LocalDate | bigint, varchar, date, text | patientNo/name 必填 | patientNo 唯一；idCardNo 唯一可空 | 被 registration、visit、payment、medical_record 引用；历史业务保存 patientNameSnapshot；索引 phone,name |
| staff_profiles | id, staffNo, accountId, departmentId, name, roleType, title, specialty, registrable, enabled | Long, String, Boolean | bigint, varchar, text, tinyint | staffNo/name/roleType 必填 | staffNo 唯一；roleType 取医生/医技/药师/管理员等 | 多对一 department；历史业务保存 staffNameSnapshot/titleSnapshot；索引 departmentId,roleType,enabled |
| doctor_schedules | id, doctorId, departmentId, scheduleDate, timeSlot, totalQuota, remainingQuota, fee, enabled | Long, LocalDate, BigDecimal | bigint, date, varchar, int, decimal | doctor/date/timeSlot/quota/fee 必填 | doctorId+scheduleDate+timeSlot 唯一；remainingQuota >= 0 | 多对一 staff、department；挂号创建条件更新 remainingQuota；索引 date,departmentId,doctorId,enabled |
| pre_consultation_sessions | id, patientId, visitCaseId, chiefComplaint, symptomText, historyText, summary, status, reusable, frozenAt | Long, String, Boolean, LocalDateTime | bigint, text, varchar, tinyint, datetime | patientId/status 必填 | status 为 DRAFT/TRIAGED/BOUND/FROZEN/ABANDONED | patient 一对多持有外键；visitCaseId 可空且唯一绑定当前有效会话；索引 patientId,status,visitCaseId |
| triage_result_records | id, sessionId, patientId, aiRecordId, recommendedDepartmentId, recommendedDoctorId, urgencyLevel, confidence, patientConfirmStatus | Long, String, BigDecimal | bigint, varchar, decimal | sessionId/patientId 必填 | confirmStatus 为 ACCEPTED/DECLINED/MANUAL_SELECTED/PENDING | 多对一 session；保存推荐科室医生名称快照；索引 patientId,sessionId |
| registrations | id, registrationNo, patientId, doctorId, departmentId, scheduleId, visitCaseId, status, feeSnapshot, preConsultationSessionId, triageResultId | Long, String, BigDecimal | bigint, varchar, decimal | registrationNo/patient/doctor/department/status 必填 | registrationNo 唯一；status 为 CREATED/WAITING/CALLED/CONSULTING/CANCELLED/FINISHED | 多对一 patient、staff、department、schedule；一对一 visitCase；保存医生科室患者快照；索引 patientId,doctorId,status |
| queue_tickets | id, registrationId, visitCaseId, queueDate, queueNo, status, calledAt, startedAt, finishedAt | Long, LocalDate, Integer, LocalDateTime | bigint, date, int, varchar, datetime | registrationId/queueDate/queueNo/status 必填 | queueDate+doctorId+queueNo 唯一；status 为 WAITING/CALLED/PASSED/CONSULTING/FINISHED | 多对一 registration/visit；索引 queueDate,status |
| visit_cases | id, visitNo, registrationId, patientId, doctorId, departmentId, stage, archiveStatus, diagnosisText, lastActivityAt | Long, String, LocalDateTime | bigint, varchar, text, datetime | visitNo/patient/doctor/stage 必填 | visitNo 唯一；stage/archiveStatus 使用枚举 | 一对一 registration；一对多订单、处方、病历、AI 记录；索引 patientId,doctorId,stage,lastActivityAt |
| examination_items | id, code, name, executeDepartmentId, price, description, enabled | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, tinyint | code/name/price 必填 | code 唯一 | 被 examination_orders 引用；订单保存 itemNameSnapshot/priceSnapshot；索引 enabled,executeDepartmentId |
| lab_test_items | id, code, name, specimenType, executeDepartmentId, price, referenceRangeText, enabled | Long, String, BigDecimal | bigint, varchar, text, decimal | code/name/price 必填 | code 唯一 | 被 lab_test_orders 引用；订单保存快照；索引 enabled,specimenType |
| treatment_items | id, code, name, executeDepartmentId, price, requiresExecution, enabled | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, tinyint | code/name/price 必填 | code 唯一 | 被 treatment_orders 引用；订单保存快照；索引 enabled,requiresExecution |
| examination_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, purpose, status, paymentRecordId | Long, String, BigDecimal | bigint, varchar, decimal, text | orderNo/visit/item/status 必填 | orderNo 唯一；status 使用 ClinicalOrderStatus | 多对一 visit/patient/doctor/item；多对一 payment；索引 visitCaseId,status,paymentRecordId |
| lab_test_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, specimenTypeSnapshot, purpose, status, paymentRecordId | Long, String, BigDecimal | bigint, varchar, decimal, text | orderNo/visit/item/status 必填 | orderNo 唯一 | 与 examination_orders 同规则；索引 visitCaseId,status |
| treatment_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, status, paymentRecordId, executionRequired | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, tinyint | orderNo/visit/item/status 必填 | orderNo 唯一 | 一对一或一对多 execution task/record；索引 visitCaseId,status |
| medical_tech_tasks | id, taskNo, orderType, orderId, visitCaseId, patientId, executeDepartmentId, executorId, status, acceptedAt, completedAt | Long, String, LocalDateTime | bigint, varchar, datetime | taskNo/orderType/orderId/status 必填 | taskNo 唯一；orderType+orderId 唯一 | 由检查/检验订单支付后创建；索引 orderType,status,executeDepartmentId |
| examination_results | id, orderId, visitCaseId, aiRecordId, reportText, attachmentRef, conclusion, status, versionNo, correctedFromId, reporterId | Long, String, Integer | bigint, text, varchar, int | orderId/reportText/status/versionNo 必填 | orderId+versionNo 唯一 | 多对一 examination_order；更正通过 correctedFromId 链接；索引 visitCaseId,status |
| lab_test_results | id, orderId, visitCaseId, aiRecordId, reportText, indicatorJson, conclusion, status, versionNo, correctedFromId, reporterId | Long, String, Integer | bigint, text, json, varchar, int | orderId/status/versionNo 必填 | orderId+versionNo 唯一 | 与 examination_results 同规则 |
| drug_items | id, code, name, specification, dosageForm, unit, unitPrice, stockQty, dispensable, contraindicationSummary, enabled | Long, String, BigDecimal, Integer, Boolean | bigint, varchar, decimal, int, tinyint, text | code/name/spec/unitPrice 必填 | code 唯一；stockQty >= 0 | 被 prescription_items 引用；处方明细保存完整药品快照；索引 enabled,dispensable,stockQty |
| prescription_templates | id, templateNo, name, scope, departmentId, ownerDoctorId, enabled, diagnosisKeywords | Long, String, Boolean | bigint, varchar, tinyint, text | templateNo/name/scope 必填 | templateNo 唯一；scope 为 PUBLIC/DEPARTMENT/PERSONAL | 一对多 template_items；索引 scope,departmentId,ownerDoctorId,enabled |
| prescription_template_items | id, templateId, drugId, drugNameSnapshot, dosage, frequency, duration, quantity, usageText | Long, String, BigDecimal | bigint, varchar, decimal, text | templateId/drugId/quantity 必填 | templateId+drugId+usageText 可建普通索引 | 多对一 template、drug；模板不保存价格结算真相 |
| prescriptions | id, prescriptionNo, visitCaseId, patientId, doctorId, diagnosisText, sourceTemplateId, sourceAiRecordId, aiReviewRecordId, status, paymentRecordId, confirmedAt | Long, String, LocalDateTime | bigint, varchar, text, datetime | prescriptionNo/visit/patient/doctor/status 必填 | prescriptionNo 唯一；status 使用 PrescriptionStatus | 一对多 prescription_items；一对一当前 dispense_record；索引 visitCaseId,status,paymentRecordId |
| prescription_items | id, prescriptionId, drugId, drugCodeSnapshot, drugNameSnapshot, specificationSnapshot, unitSnapshot, unitPriceSnapshot, quantity, dosage, frequency, duration, usageText | Long, String, BigDecimal | bigint, varchar, decimal, text | prescriptionId/drugName/quantity/price 必填 | 无唯一约束，允许同药不同用法 | 多对一 prescription；保存历史快照；索引 prescriptionId,drugId |
| payment_records | id, paymentNo, patientId, visitCaseId, businessType, businessId, amount, status, payMethod, paidAt, refundAmount, invoiceId, idempotencyKey | Long, String, BigDecimal, LocalDateTime | bigint, varchar, decimal, datetime | paymentNo/patient/business/amount/status 必填 | paymentNo 唯一；businessType+businessId+非取消状态唯一；idempotencyKey 唯一可空 | 被订单、处方、发票引用；索引 patientId,visitCaseId,status,businessType |
| invoice_records | id, invoiceNo, patientId, paymentRecordId, amount, status, reprintCount, issuedAt | Long, String, BigDecimal, Integer | bigint, varchar, decimal, int, datetime | invoiceNo/payment/amount/status 必填 | invoiceNo 唯一；paymentRecordId 唯一 | 一对一 payment；索引 patientId,status |
| dispense_records | id, dispenseNo, prescriptionId, visitCaseId, patientId, pharmacistId, status, dispensedAt, returnedAt, returnReason, stockResultJson, idempotencyKey | Long, String, LocalDateTime | bigint, varchar, datetime, json | dispenseNo/prescription/status 必填 | dispenseNo 唯一；prescriptionId 当前有效唯一；idempotencyKey 唯一可空 | 多对一 prescription/patient/pharmacist；索引 status,pharmacistId |
| medical_records | id, visitCaseId, patientId, doctorId, draftId, chiefComplaint, presentIllness, pastHistory, examSummary, treatmentSummary, diagnosis, treatmentAdvice, status, confirmedAt | Long, String, LocalDateTime | bigint, text, varchar, datetime | visitCaseId/patient/doctor/status 必填 | visitCaseId 唯一；status 使用 MedicalRecordStatus | 一对一 visit；保存 AI 草稿引用；归档后修改用修订记录扩展 |
| case_archives | id, visitCaseId, status, completenessFlag, missingItemsJson, summaryJson, archivedBy, archivedAt, supplementFlag | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, json, datetime | visitCaseId/status 必填 | visitCaseId 唯一 | 一对一 visit；索引 status,supplementFlag |
| ai_interaction_records | id, aiNo, scene, visitCaseId, patientId, businessType, businessId, requestSummary, responseSummary, rawResponseRef, promptVersion, modelName, callStatus, parseStatus, riskLevel, confidence, confirmationStatus | Long, String, BigDecimal | bigint, varchar, text, decimal | aiNo/scene/callStatus 必填 | aiNo 唯一；scene/risk/confirmation 使用枚举 | 多对一 visit/patient 可空；关联业务对象使用 businessType+businessId；索引 scene,visitCaseId,patientId,confirmationStatus |
| quality_feedback_records | id, feedbackNo, visitCaseId, patientId, staffId, feedbackType, relatedType, relatedId, aiScene, aiRecordId, score, adoptionStatus, modifyReason, riskHandlingResult, autoGenerated, editableUntil | Long, String, Integer, Boolean, LocalDateTime | bigint, varchar, int, tinyint, datetime, text | feedbackNo/feedbackType 必填 | feedbackNo 唯一；feedbackType/adoptionStatus 使用枚举 | 多对一 visit/patient/staff/aiRecord 可空；索引 feedbackType,aiScene,adoptionStatus,autoGenerated |

关系持有方规则为：一对多关系由多的一侧持有外键，例如 `PrescriptionItem.prescriptionId`、`RoleAssignment.accountId`、`MedicalTechTask.orderId`；一对一业务关系也由后创建或更具体的一侧持有外键，例如 `VisitCase.registrationId`、`MedicalRecord.visitCaseId`、`CaseArchive.visitCaseId`。基础资料不做物理删除，只启停；业务表原则上不物理删除，取消、撤回、退费、退药和更正都以状态或版本记录表达。保存历史快照的对象包括挂号中的医生科室患者摘要、医嘱项目名称和价格、处方药品名称规格单位单价、支付业务摘要、病案归档摘要和 AI 请求响应摘要。

## 边界与异常流程矩阵

挂号取消：排队前或等待中允许取消，恢复号源，预问诊会话解绑为已分诊可再次使用或标记放弃；已接诊禁止患者自助取消。已接诊挂号取消返回 409。

医生叫号患者未到：允许将候诊票从已叫号转为过号或未到，医生可继续叫下一位；过号可再次叫号。禁止将未到记录直接归档为完成。

医嘱撤回：未支付检查、检验、处置允许医生撤回并取消费用；已支付未执行进入退费流程；执行中或已完成禁止撤回，只允许结果更正或补充。前端根据订单状态显示撤回或申请退费。

处置执行冲突：已取消、退费中、已退费或已完成处置不能被接收或再次执行；保存执行记录时订单版本变化返回 409 并要求刷新 `VisitOverview`。

已支付未执行退费：支付状态转为退费中，退费完成后订单取消或退款完成；医技任务或处置任务如已创建但未接收则取消。

结果更正：最终结果已提交后允许有权限医技人员创建更正版本，医生端展示最新结果并保留更正标记；已归档病案增加补充标记。禁止直接覆盖原结果。

处方 AI 审核失败：允许医生手动确认处方，但处方记录标记 AI 审核失败或未审核原因；高风险结果若存在则必须填写处理说明。

退药：已发药处方允许药房发起退药，记录原因，按配置生成退款或仅记录退药；未发药处方不能退药，只能撤回或取消发药。未发药退药返回 409。

病案归档冲突：完整性检查通过后若任何子流程状态变化，归档接口返回 409 并要求重新检查。缺少正式病历、未完成处置执行、未发药处方、待退款或待确认结果时不能归档。

归档后追加结果：不回退 `VisitCase` 主阶段，创建结果更正或补充记录，`CaseArchive` 标记有归档后补充。前端病案详情展示补充提示。

多角色越权：当前激活角色不匹配接口要求返回 403；账号具备角色但未切换到该角色时也返回 403 或引导切换。token 过期返回 401。

AI 调用超时：写入失败或超时的 `AiInteractionRecord`，返回降级结构，前端停止 loading 并允许手动继续。AI 失败不阻断挂号、开单、开方、医技结果保存或病历手动保存。

基础资料停用：停用药品、项目、科室、医生不可用于新业务；历史记录仍可查看。使用停用项目创建订单返回 409。

## 错误处理与并发设计

错误分类包括参数校验错误、认证授权错误、资源不存在、业务状态冲突、并发冲突、AI 服务错误、持久化错误和系统未知错误。参数错误返回 400，认证 401，授权 403，不存在 404，状态冲突 409，外部不可用可 503 或业务降级 200。全局异常处理器统一包装错误码、消息、traceId 和可重试标志。

并发控制重点在号源扣减、队列叫号、重复支付、医技结果提交、处置执行保存、处方确认、发药和归档。建议使用乐观锁 `version`、唯一约束、状态条件更新和幂等业务编号。应用服务在事务内检查当前状态并更新，更新行数为 0 时返回 409。

AI 调用可先同步实现，前端展示 loading 和超时提示；增强实现可将 AI 调用变为异步任务。无论同步或异步，`AiInteractionRecord` 都是调用状态真相，前端可轮询恢复结果。

## 设计决策

采用模块化单体是为了符合教学项目周期，同时用模块边界保留未来拆分 AI、医技、药房、收费和管理能力的可能。

采用 `VisitCase + 子流程状态集合 + VisitOverview 读模型` 是为了表达门诊流程的真实并行性，并让前端刷新恢复、病案管理和可执行动作不依赖本地推断。

处置使用独立 `TreatmentApplicationService`、执行任务和执行记录，是为了闭合申请、收费、执行、记录和归档链路，同时避免把非药品治疗项目误并入处方。

处方列表和详情作为统一查询能力，是为了同时支撑医生历史处方、患者处方查看、药房发药、病案汇总和管理端查询。患者侧接口只是授权过滤视图。

病案归档使用完整性检查、归档快照和补充记录，是为了让归档成为可解释的业务节点，而不是简单把 `VisitCase` 标记结束。

统一认证入口和当前用户接口是为了支撑医生端、医技端、药房端和管理端入口，避免患者登录接口被扩展后语义混乱。JWT 中保留 activeRole，使前端路由守卫和后端授权口径一致。

AI 能力通过请求响应模型、`AiApplicationService` 和 `AiInteractionRecord` 隔离，是为了支持真实大模型、课程接口、模拟服务和 RAG 的替换，同时保留失败降级和人工确认解释。

基础资料使用启停和历史快照，是为了让管理端可维护新业务选择规则，同时不破坏历史病历、处方、费用和病案可追溯性。

质量反馈采用轻量记录表，而非完整质控系统，是为了满足“诊疗质量反馈”闭环和答辩统计，不扩大为真实医疗质量管理平台。

## 修订说明（v3）

| 审查意见 | 修改措施 |
|---------|---------|
| 病案归档与就诊概览缺少明确接口契约，前端长流程恢复和病案管理无法直接实现。 | 新增 `VisitOverview`、`AvailableAction`、`GET /api/visit/{visitCaseId}/overview`、`GET /api/visit/{visitCaseId}/actions`、`GET /api/case-archive/{visitCaseId}`、`POST /api/case-archive/check`、`POST /api/case-archive/archive`、`POST /api/case-archive/supplement`，明确角色、返回摘要、资料完整性、缺失项、可执行动作、归档状态和 409 冲突规则。 |
| 处置管理只有申请入口，缺少执行记录入口，无法闭合“申请-收费-执行-记录-归档”链路。 | 新增处置模块边界、`TreatmentApplicationService`、`TreatmentExecutionTask`、`TreatmentExecutionRecord`、处置支付后任务生成规则，以及 `GET /api/treatment/tasks`、`POST /api/treatment/tasks/accept`、`POST /api/treatment/execution/save`、`POST /api/treatment/cancel-or-refund`。 |
| 处方列表与详情接口缺失，未充分响应需求中点名的传统处方管理接口。 | 新增 `GET /api/prescription/list` 和 `GET /api/prescription/detail`，明确 visitCaseId、patientId、doctorId、状态、日期范围和风险等级过滤，响应包含处方主信息、药品明细快照、AI 审核摘要、风险等级、支付记录、发药记录和可执行动作，并说明患者侧是授权过滤视图。 |
| 医技 AI 初步报告有接口但缺少 AI 能力模型，契约前后不一致。 | 新增 `AiScene` 中的医技报告场景、`TechReportGenerateRequest`、`TechReportGenerateResult`、人工确认角色和解析失败降级形态，并将 `POST /api/ai/tech-report` 与统一 AI 请求响应模型对齐。 |
| 患者端处置记录、发票查看/补打等需求只有数据对象，缺少面向页面的接口落点。 | 新增 `GET /api/patient/treatments`、`GET /api/patient/visit-records`、`GET /api/invoices`、`GET /api/invoices/{invoiceId}`、`POST /api/invoices/{invoiceId}/reprint`，并在前端路由、API client 和页面映射中补充患者处置、就诊记录和发票页面。 |
| 多角色认证与当前用户接口缺失，医生端、医技端、药房端和管理端缺少身份入口。 | 新增统一身份权限模块、`AuthApplicationService`、`POST /api/auth/login`、`GET /api/auth/me`、`POST /api/auth/switch-role`、`POST /api/auth/logout`，明确 token、角色列表、当前角色、工作台入口、JWT claims、401/403 行为、`authStore`、`authApi` 和路由守卫规则。 |

## 修订说明（v4）

| 审查意见 | 修改措施 |
|---------|---------|
| 管理端基础资料维护缺少接口契约，无法支撑管理端页面直接编码。 | 新增“管理端基础资料接口”章节，覆盖科室、员工/医生、医生排班、药品、检查项目、检验项目、处置项目、处方模板、知识库条目、账号角色的列表、详情、新增、编辑、启停接口；补充分页筛选字段、编码唯一约束、启停规则、历史引用处理、价格快照规则、角色权限和 400/403/409 返回。 |
| 预问诊 / 分诊结果与挂号创建的绑定入口仍不明确。 | 扩展 `POST /api/registration/create`，显式加入可选 `preConsultationSessionId` 和 `triageResultId`，定义当前患者本人、未绑定、可复用、患者确认状态、多会话显式选择、取消挂号后的会话恢复或废弃，以及重复绑定、跨患者绑定、冻结会话的 409/403 行为。 |
| AI 用药建议能力被处方审核覆盖，不能完整支撑医生开方前的辅助用药场景。 | 新增 `POST /api/ai/medication-suggest`、`MedicationSuggestionRequest`、`MedicationSuggestionResult` 和 `AiScene.MEDICATION_SUGGESTION`，明确候选药品、剂量频次、禁忌提示、推荐依据、风险等级、目录约束、降级形态、采纳状态、`AiInteractionRecord` 关联，以及从 AI 建议生成处方草稿的 sourceAiRecordId 规则。 |
| 药房接口粒度明显不足，难以支持发药、退药和库存状态联动实现。 | 细化 `GET /api/pharmacy/dispense/list`、`POST /api/pharmacy/dispense/confirm`、`POST /api/pharmacy/return`，补充筛选字段、发药确认字段、幂等号、药师身份、库存校验、处方明细快照、缺药和不可发药处理、重复发药幂等、整张退药默认边界、可选部分退药和退款触发返回结构。 |
| 质量反馈闭环只有数据对象，缺少业务入口和页面接口。 | 新增“质量反馈接口”章节，覆盖患者提交就诊评价、医生或医技人员提交 AI 建议采纳/修改原因、管理端查询反馈列表、质量统计和按 AI 场景查询采纳率；明确反馈类型、关联对象、提交角色、自动生成、可编辑性、分页筛选和权限过滤。 |
| 核心实体仍缺少可直接转化为 JPA/ER 设计的字段级细节。 | 新增“核心表字段与关系设计”章节，为主流程核心表列出字段名、Java 类型、MySQL 类型建议、必填性、枚举取值、唯一约束、外键/业务 id、关键索引、关系持有方、历史快照、软删除或禁止删除策略。 |
