# 东软智慧云脑诊疗平台架构级 OOD 设计方案（v2）

## 概述

本方案面向基于 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、JWT、Knife4j 与 Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia 的智能诊疗教学平台。系统采用模块化单体作为核心形态，以 REST API 作为前后端契约，以一次门诊 `VisitCase` 作为业务主线，以独立子流程状态机承载挂号、候诊、检查、检验、处置、处方、支付、发药、病历和 AI 调用。

平台目标不是构建真实生产级 HIS，也不是让大模型独立诊断，而是形成可运行、可联调、可演示、可答辩说明的门诊闭环：患者注册登录、AI 预问诊和智能分诊、挂号候诊、医生叫号初诊、AI 辅助诊断与医嘱建议、医生确认检查检验和处置、模拟缴费、医技执行和结果回流、处方模板和 AI 处方审核、模拟支付、药房发药、AI 病历生成、医生确认保存、病案归档和质量反馈。

架构核心约束如下：

- `VisitCase` 只表达一次就诊的总体阶段、归档条件和跨模块索引，不吞并所有业务状态。
- 检查、检验、处置、处方、支付、发药分别维护独立生命周期，支持多订单、多支付、多结果并行。
- AI 输出统一是建议、草稿、风险提示、摘要或初步报告，必须经过医生、医技人员或药房人员等人工确认后才能成为正式业务记录。
- 预问诊可发生在挂号前，先归属患者和会话，挂号成功后再绑定 `VisitCase`，避免为了预问诊提前创建无效就诊。
- 基础资料、状态规则、接口契约、前端路由和 Pinia store 保持一一映射，使学生可以直接分工实现和联调。

## 模块划分

### 后端分层

接口层由 Controller、请求 DTO、响应 DTO、Validation、JWT 过滤器、统一响应和 Knife4j 注解组成。它负责认证、角色校验、参数校验、HTTP 状态码和 API 文档，不承载业务决策。

应用服务层负责用例编排，聚合多个领域对象和 Repository，在事务边界内完成状态变更。核心服务包括 `RegistrationApplicationService`、`ConsultationApplicationService`、`OrderApplicationService`、`PaymentApplicationService`、`MedicalTechApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`、`MedicalRecordApplicationService`、`CaseArchiveApplicationService`、`AiApplicationService`、`AdminCatalogApplicationService` 和 `QualityFeedbackApplicationService`。

领域层负责实体、值对象、枚举、领域服务和状态机规则。核心领域服务包括 `VisitLifecyclePolicy`、`RegistrationPolicy`、`OrderStatePolicy`、`PaymentPolicy`、`PrescriptionPolicy`、`DispensePolicy`、`CaseArchivePolicy`、`AiResultPolicy` 和 `CatalogAvailabilityPolicy`。

基础设施层负责 Spring Data JPA Repository、MySQL 落表、AI HTTP Client、模拟 AI Client、RAG 检索适配、JWT 工具、文件或对象存储引用、系统配置和日志。

### 业务模块边界

身份权限模块负责统一登录、JWT、角色、账号状态和当前操作者上下文。患者、医生、医技、药房、管理员共用账号模型，角色决定端侧路由和后端授权。

基础资料模块负责科室、员工、药品、检查项目、检验项目、处置项目、处方模板、知识库条目、排班和模拟库存。它向挂号、分诊、坐诊、处方、医技、收费和药房提供可用目录校验。

预问诊与分诊模块负责挂号前患者症状采集、AI 分诊、推荐科室医生和预问诊摘要。它可以独立于 `VisitCase` 存在，挂号后绑定到就诊。

挂号候诊模块负责医生时段选择、挂号创建、取消、候诊票、医生叫号和接诊。挂号成功时创建 `VisitCase`，并尝试绑定未使用的预问诊会话。

门诊坐诊模块负责医生工作台的叫号、初诊、AI 辅助、检查检验处置确认、结果查看、诊断确认、处方入口、病案查看和病历生成入口。

医技模块负责检查任务、检验任务、执行、AI 初步报告、最终结果、结果更正和回流。检查与检验分表建模，任务视图可统一。

处置模块负责非药品类门诊治疗或护理项目的申请、收费、执行、撤回和归档。处置不混入处方明细。

处方用药模块负责处方模板、处方草稿、医生确认、AI 审核、处方状态、处方费用和处方历史。模板和 AI 均不能直接形成正式处方。

收费支付模块负责挂号费、检查费、检验费、处置费、处方费的费用记录、模拟支付、退费、模拟发票和日结统计。支付记录是执行医技、处置和发药的门禁。

药房模块负责已支付处方的待发药列表、发药确认、退药处理、模拟库存扣减和发药记录归档。

病历病案模块负责 AI 病历草稿、正式病历、就诊资料归集、病案归档和归档后追加结果标记。

AI 能力模块负责智能分诊、辅助诊断、医嘱建议、初步报告、处方审核、病历生成、Prompt 版本、RAG 检索、调用记录、结果解析、失败降级和人工确认状态。

质量反馈模块负责患者评价、医生对 AI 建议采纳或修改原因、处方审核风险处理结果、病历生成修改痕迹等轻量反馈，作为答辩统计和质量闭环增强。

## 核心实体与持久化边界

本节给出字段级设计边界。字段名称为实现建议，不要求照搬方法签名；所有独立表建议包含 `id`、`createdAt`、`updatedAt`、`createdBy`、`updatedBy`、`version`，管理类表增加 `enabled`，业务类表增加 `deleted` 或 `cancelled` 语义字段。JPA 关联建议以“多对一保留外键 id，关键查询用 Repository 或 read model 聚合”为默认策略，避免在教学项目中过深级联导致联调困难。

### 身份、患者、员工和科室

`UserAccount` 是独立表，字段包括账号、密码哈希、手机号、角色集合、账号状态、最后登录时间。账号唯一约束为 `username` 和可选 `phone`。它与 `PatientProfile`、`StaffProfile` 通过一对一外键或业务 id 关联，不级联删除。

`PatientProfile` 是独立表，字段包括患者编号、账号 id、姓名、性别、生日、手机号、证件号、过敏史摘要、既往史摘要、默认联系人、启停或软删除状态。患者编号唯一，证件号可做唯一或弱唯一约束。它是患者长期档案，不属于 `VisitCase` 聚合内部。

`StaffProfile` 是独立表，字段包括员工编号、账号 id、姓名、角色、科室 id、职称、擅长、简介、头像、可挂号标志、启停状态。员工编号唯一。医生、检查医生、检验医生、药房人员和管理员均可用该表表达，通过角色区分职责。

`Department` 是独立表，字段包括科室编码、名称、类型、位置、简介、启停状态、排序号。科室编码唯一。历史挂号和病案保留科室 id 与名称快照，新业务选择只允许启用科室。

`DoctorSchedule` 是独立表，字段包括医生 id、科室 id、出诊日期、时段、号源总数、剩余号源、挂号费、启停状态。唯一约束为医生、日期、时段。挂号创建通过状态条件更新扣减号源。

### 预问诊、挂号、候诊和就诊

`PreConsultationSession` 是独立表，字段包括会话编号、患者 id、可选 visitCaseId、状态、主诉、症状文本、病史文本、就诊诉求、对话摘要、分诊结果 id、使用标志、过期时间。会话编号唯一。状态包括草稿、已分诊、已绑定挂号、已放弃、已过期。挂号前只关联患者，挂号成功后绑定 `visitCaseId`。

`TriageResultRecord` 是独立表或 AI 记录的业务扩展表，字段包括患者 id、preConsultationSessionId、推荐科室 id、推荐医生 id 列表、推荐理由、紧急程度、建议就诊方式、置信度、解析状态、aiInteractionRecordId。它是分诊结果读模型，不直接驱动挂号状态。

`Registration` 是独立表，字段包括挂号编号、patientId、doctorId、departmentId、scheduleId、visitCaseId、preConsultationSessionId、挂号日期、时段、费用状态、挂号状态、取消原因、取消时间。挂号编号唯一；同一患者、医生、日期、时段的有效挂号建议唯一。它是挂号聚合根。

`QueueTicket` 是独立表，字段包括票号、registrationId、visitCaseId、doctorId、departmentId、队列日期、序号、状态、叫号时间、接诊时间、过号次数。票号按日期、科室、医生可唯一。它归属挂号候诊模块，不作为挂号字段内嵌。

`VisitCase` 是独立表，字段包括就诊编号、patientId、doctorId、departmentId、registrationId、主流程阶段、归档状态、归档时间、归档操作者、最后活动时间。就诊编号唯一。它只保存总体阶段和归档条件，不保存每个子流程的详细状态。

`ConsultationRecord` 是独立表，字段包括visitCaseId、doctorId、患者自述、现病史、体格检查摘要、初诊判断、医生备注、状态。一个 `VisitCase` 可有一条主初诊记录，也可扩展多条复诊记录。

`DiagnosisRecord` 是独立表，字段包括visitCaseId、doctorId、诊断文本、诊断编码、诊断类型、确认状态、确认时间、来源。AI 诊断建议不写入正式诊断表，除非医生确认。

### 医嘱、检查、检验、处置和结果

`ExaminationItem` 是独立基础资料表，字段包括项目编码、名称、部位或类别、价格、适用科室、注意事项、启停状态。编码唯一。

`LabTestItem` 是独立基础资料表，字段包括项目编码、名称、样本类型、价格、参考范围说明、适用科室、启停状态。编码唯一。

`TreatmentItem` 是独立基础资料表，字段包括项目编码、名称、类别、价格、执行科室、材料说明、启停状态。编码唯一。

`ExaminationOrder` 是独立表，字段包括申请编号、visitCaseId、patientId、doctorId、项目 id、临床目的、状态、支付记录 id、撤回原因、确认时间。申请编号唯一。多条检查申请可并行属于同一 `VisitCase`。

`LabTestOrder` 是独立表，字段包括申请编号、visitCaseId、patientId、doctorId、项目 id、样本要求、临床目的、状态、支付记录 id、撤回原因、确认时间。申请编号唯一。

`TreatmentOrder` 是独立表，字段包括申请编号、visitCaseId、patientId、doctorId、处置项目 id、处置说明、状态、支付记录 id、执行记录 id、撤回原因。申请编号唯一。

`MedicalTechTask` 可以是独立任务表，也可以是检查和检验订单的读模型。若落表，字段包括任务编号、orderType、orderId、visitCaseId、patientId、执行科室、执行人员 id、状态、接收时间、完成时间。唯一约束为 orderType 和 orderId。

`ExaminationResult` 是独立表，字段包括结果编号、examinationOrderId、visitCaseId、报告文本、影像附件引用、AI 初步报告 id、最终结论、结果状态、录入人员 id、审核人员 id、更正版本、原结果 id。结果编号唯一。更正不覆盖历史结果，通过版本链保留。

`LabTestResult` 是独立表，字段包括结果编号、labTestOrderId、visitCaseId、结构化指标 JSON、报告文本、AI 初步报告 id、结果状态、录入人员 id、审核人员 id、更正版本、原结果 id。结果编号唯一。

`TreatmentExecutionRecord` 是独立表，字段包括 treatmentOrderId、visitCaseId、执行人员 id、执行时间、执行说明、材料使用摘要、状态。它与收费分离，只表达执行事实。

### 处方、药品、支付和药房

`DrugItem` 是独立基础资料表，字段包括药品编码、通用名、商品名、规格、剂型、单位、单价、库存数量或模拟库存、可发药状态、禁忌摘要、启停状态。药品编码唯一。停用药品不允许新处方选择，历史处方仍可显示快照。

`PrescriptionTemplate` 是独立表，字段包括模板编号、名称、范围类型、ownerDoctorId、departmentId、适用诊断关键词、启停状态、公开状态。模板编号唯一。公共模板由管理端维护，个人模板由医生维护。

`PrescriptionTemplateItem` 是独立子表，字段包括templateId、drugId、剂量、用法、频次、疗程、备注、排序。它是模板明细，不是处方明细。

`Prescription` 是独立表，字段包括处方编号、visitCaseId、patientId、doctorId、diagnosisId、来源模板 id、状态、AI 审核记录 id、支付记录 id、确认时间、撤回原因。处方编号唯一。同一就诊可存在多张处方。

`PrescriptionItem` 是独立子表，字段包括prescriptionId、drugId、药品名称快照、规格快照、数量、剂量、用法、频次、疗程、单价快照、备注。药品快照保证历史处方不受基础资料变更影响。

`PaymentRecord` 是独立表，字段包括支付编号、payerPatientId、visitCaseId、业务类型、业务对象 id、金额、状态、支付方式、支付时间、退款金额、退款原因、发票 id。支付编号唯一。业务类型和业务对象 id 建议唯一，防止同一对象重复生成有效费用。

`InvoiceRecord` 是独立表，字段包括发票号、patientId、paymentRecordId、金额、开票状态、补打次数、开票时间。发票号唯一。

`SettlementRecord` 是独立统计表，字段包括日结编号、操作员 id、日期、总金额、退款金额、记录数量、状态。用于管理端或收费员端统计，不驱动医疗流程。

`DispenseRecord` 是独立表，字段包括发药编号、prescriptionId、visitCaseId、patientId、pharmacistId、状态、发药时间、退药时间、退药原因、库存处理结果。发药编号唯一。一张处方最多一个当前有效发药记录。

### 病历、病案、AI 和反馈

`MedicalRecord` 是独立表，字段包括病历编号、visitCaseId、patientId、doctorId、主诉、现病史、既往史、体格检查、检查检验摘要、处置摘要、诊断、治疗意见、处方摘要、状态、AI 草稿 id、确认时间。病历编号唯一。正式病历由医生保存。

`MedicalRecordDraft` 可以落为独立表，也可以作为 AI 结果扩展表。建议独立表，字段包括visitCaseId、aiInteractionRecordId、结构化草稿 JSON、原始文本、解析状态、医生编辑状态、确认状态。

`CaseArchive` 建议作为读模型，可落表保存归档快照。字段包括visitCaseId、归档状态、资料完整性标记、缺失项列表、归档时间、归档人、归档摘要 JSON。归档后追加结果通过补充记录或更正版本标记，不直接重写历史归档事实。

`AiInteractionRecord` 是独立表，字段包括调用编号、场景、visitCaseId、patientId、业务对象类型、业务对象 id、请求摘要、响应摘要、原始响应引用、Prompt 版本、模型名称、调用状态、解析状态、风险等级、置信度、失败原因、人工确认状态。调用编号唯一。所有 AI 能力都必须记录。

`KnowledgeEntry` 是独立基础资料表，字段包括条目编码、标题、分类、内容、标签、来源、启停状态、版本。条目编码唯一。停用条目不参与新 RAG 检索。

`QualityFeedbackRecord` 是独立表，字段包括visitCaseId、patientId、staffId、反馈类型、关联对象类型、关联对象 id、评分、采纳状态、修改原因、风险处理结果、文本说明。它支撑患者评价、AI 建议采纳统计和病历修改痕迹。

## 主流程与子流程状态机

### VisitCase 总体阶段

`VisitCaseStage` 建议包括 `REGISTERED`、`WAITING`、`CONSULTING`、`ORDERS_PENDING_PAYMENT`、`ORDERS_IN_PROGRESS`、`RESULTS_PENDING_REVIEW`、`DIAGNOSIS_CONFIRMED`、`PRESCRIPTION_PENDING_PAYMENT`、`PHARMACY_PENDING`、`MEDICAL_RECORD_PENDING`、`ARCHIVED` 和 `CLOSED_CANCELLED`。

`VisitCase` 阶段由应用服务根据子流程集合计算或推进。它不强制只有一个线性路径：同一就诊可同时存在待支付检查、已完成检验、待执行处置和处方草稿。前端展示时读取 `VisitCaseStage` 作为主进度，同时读取各子流程列表展示具体待办。

归档条件为挂号未取消、医生已确认诊断、所有未撤回检查检验处置均处于完成或已取消状态、所有有效支付无待处理退款、有效处方已发药或明确无需发药、正式病历已保存。若归档后追加结果或结果更正，创建补充记录并将病案标记为“有归档后补充”，不回退为未归档。

### 挂号和候诊状态

`RegistrationStatus` 包括 `CREATED`、`QUEUED`、`CALLED`、`IN_CONSULTATION`、`COMPLETED`、`CANCELLED`、`NO_SHOW`。允许转移为创建到排队，排队到叫号，叫号到接诊中，接诊中到完成；排队前或排队中可取消；叫号后患者未到可转为过号或未到。禁止已取消、已完成、未到记录再次接诊。

`QueueTicketStatus` 包括 `WAITING`、`CALLED`、`PASSED`、`ACCEPTED`、`DONE`、`CANCELLED`。医生叫号从等待到已叫号；患者未到从已叫号到过号；再次叫号可从过号回到已叫号；接诊后到已接诊；完成后到结束。前端患者端展示候诊序号和状态，医生端展示可叫号、过号和接诊中队列。

### 预问诊状态

`PreConsultationStatus` 包括 `DRAFT`、`TRIAGE_PENDING`、`TRIAGED`、`BOUND_TO_VISIT`、`ABANDONED`、`EXPIRED`。患者可重复发起预问诊，但同一挂号只允许绑定一个未使用会话。新会话不会覆盖旧会话，旧会话可标记放弃。挂号成功后绑定会话并冻结其核心摘要，医生端通过 `visitCaseId` 查看。

### 检查、检验和处置状态

`ClinicalOrderStatus` 对检查、检验、处置共用语义，包括 `DRAFT`、`CONFIRMED`、`PAYMENT_PENDING`、`PAID`、`TASK_CREATED`、`IN_PROGRESS`、`COMPLETED`、`CANCELLED`、`REFUND_PENDING`、`REFUNDED`。医生确认后进入待支付；支付成功后进入已支付并生成任务；执行人员接收后进入执行中；录入结果或执行记录后完成。未支付可撤回；已支付未执行可申请退费后取消；执行中和已完成禁止普通撤回，只允许结果更正或补充说明。

检查和检验结果状态包括 `DRAFT`、`AI_PRELIMINARY_READY`、`FINAL_SUBMITTED`、`CORRECTED`、`VOIDED`。AI 初步报告不等于最终结果；最终结果提交后回流医生端。更正结果创建新版本，禁止直接覆盖。

### 处方、支付和发药状态

`PrescriptionStatus` 包括 `DRAFT`、`AI_REVIEW_PENDING`、`AI_REVIEWED`、`DOCTOR_CONFIRMED`、`PAYMENT_PENDING`、`PAID`、`DISPENSING`、`DISPENSED`、`WITHDRAWN`、`RETURNED`。草稿可修改；医生确认后生成费用；已支付进入药房待发药；已发药后只能退药或归档。禁止未确认处方支付，禁止未支付发药。

`PaymentStatus` 包括 `UNPAID`、`PAYING`、`PAID`、`REFUND_PENDING`、`REFUNDED`、`CANCELLED`。支付必须幂等，同一业务对象只能有一个有效待支付或已支付记录。已支付未执行的检查、检验、处置可退费；已执行项目默认禁止退费；已发药处方退费必须先退药。

`DispenseStatus` 包括 `PENDING`、`PREPARING`、`DISPENSED`、`RETURN_REQUESTED`、`RETURNED`、`CANCELLED`。药房只读取已支付处方。退药后处方状态转为已退药或部分退药扩展状态，并记录库存处理结果。

### 病历和 AI 确认状态

`MedicalRecordStatus` 包括 `DRAFT_GENERATED`、`DOCTOR_EDITING`、`SAVED`、`ARCHIVED`、`AMENDED`。AI 生成草稿后进入医生编辑，保存后成为正式病历，归档后如需修改创建修订记录。

`AiConfirmationStatus` 包括 `NOT_REQUIRED`、`PENDING_HUMAN_REVIEW`、`ACCEPTED`、`MODIFIED`、`REJECTED`。智能分诊由患者确认是否用于挂号；辅助诊断、医嘱建议、处方审核、病历生成由医生确认；初步报告由医技人员确认。前端展示 AI 标签时必须同时展示人工确认状态。

## 应用服务与领域服务契约

`RegistrationApplicationService` 负责创建挂号、取消挂号、生成候诊票、创建 `VisitCase`、绑定预问诊、扣减号源和恢复号源。事务边界覆盖号源扣减、挂号、候诊票和就诊创建。失败补偿原则是任一落库失败则整笔挂号回滚；取消挂号恢复号源并关闭未开始就诊。

`ConsultationApplicationService` 负责医生叫号、接诊、保存初诊、确认诊断、读取患者就诊概览。它调用 `RegistrationPolicy` 校验候诊状态，调用 `VisitLifecyclePolicy` 推进主阶段。叫号和接诊使用乐观锁或条件更新防止重复。

`OrderApplicationService` 负责医生确认检查、检验和处置申请，创建费用，撤回医嘱，读取就诊下医嘱集合。事务边界覆盖订单创建和支付记录创建。已支付订单撤回时转入退费流程，不直接删除。

`PaymentApplicationService` 负责模拟支付、退费、费用列表、发票和日结。它调用 `PaymentPolicy` 校验业务对象状态，支付成功后发布领域事件或直接回调医技、处置、药房模块生成任务。

`MedicalTechApplicationService` 负责医技任务列表、接收任务、执行中标记、AI 初步报告读取、最终结果提交和结果更正。它校验支付状态和订单状态，结果提交后通知门诊医生端可查看。

`PrescriptionApplicationService` 负责处方草稿、模板套用、AI 审核、医生确认、处方列表和撤回。确认处方时校验诊断、药品启用、药品可发状态和 AI 审核结果记录；高风险 AI 结果不自动阻断，但要求医生填写处理原因。

`PharmacyApplicationService` 负责待发药列表、发药、退药和模拟库存更新。发药事务覆盖发药记录、处方状态和库存扣减。库存不足时返回业务错误或允许教学模式下模拟发药，需配置明确。

`MedicalRecordApplicationService` 负责 AI 病历生成、草稿读取、医生保存、病历列表和详情。它从 `VisitCase` 聚合读取预问诊、初诊、结果、处置、处方和发药摘要，AI 失败时允许医生手动保存病历。

`CaseArchiveApplicationService` 负责病案资料完整性检查、归档、归档视图和归档后补充。它调用 `CaseArchivePolicy` 计算是否可归档，不直接修改子流程结果。

`AiApplicationService` 负责所有 AI 能力入口，封装请求模型、RAG 上下文、Prompt、AI Client、结果解析、降级结果和 `AiInteractionRecord`。它不直接创建正式医疗对象，只返回可确认建议。

`AdminCatalogApplicationService` 负责基础资料增删改查、启停、编码唯一性、价格维护、模板范围和新业务选择校验。历史记录使用快照字段或保留外键，不因停用而不可见。

`QualityFeedbackApplicationService` 负责保存患者评价、AI 建议采纳反馈、处方风险处理反馈和病历修改反馈，向管理端提供轻量统计。

## 接口契约

所有接口默认前缀为 `/api`，统一返回 `Result<T>`；成功状态码通常为 200，创建可为 201。认证失败返回 401，角色不足返回 403，资源不存在返回 404，参数错误返回 400，状态冲突返回 409，AI 或外部服务降级可返回 200 携带降级结果或 503 携带可手动继续的错误码。

### 患者端接口

`POST /api/patient/register` 由游客调用。请求字段包括用户名、密码、姓名、手机号、性别、生日、证件号和基础病史。响应字段包括 patientId、accountId、patientNo。失败包括用户名或手机号重复 409、参数非法 400。

`POST /api/patient/login` 由游客调用。请求字段包括账号、密码。响应字段包括 token、role、patientId、expiresAt。失败包括凭据错误 401、账号停用 403。

`GET /api/patient/info` 由患者调用。请求字段来自 JWT。响应字段包括患者基础资料、过敏史、既往史和最近就诊摘要。失败包括未登录 401、资料不存在 404。

`POST /api/triage/consult` 由患者调用。请求字段包括 preConsultationSessionId 可选、主诉、症状、病史、就诊诉求。响应字段包括 sessionId、triageResultId、推荐科室、推荐医生、理由、紧急程度、置信度、aiRecordId、降级标志。关联对象为 `PreConsultationSession`、`TriageResultRecord`、`AiInteractionRecord`。状态校验为患者只能操作自己的会话，已绑定会话不可重复分诊。失败包括 AI 超时降级 200、会话已绑定 409。

`GET /api/doctor/list` 由患者或管理员调用。请求字段包括 departmentId、date、keyword。响应字段包括医生 id、姓名、科室、职称、擅长、可挂号时段、剩余号源。状态校验为只返回启用且可挂号医生。

`GET /api/doctor/detail` 由患者或管理员调用。请求字段包括 doctorId。响应字段包括医生资料、科室、排班、挂号费和简介。失败包括医生不存在或停用 404。

`POST /api/registration/create` 由患者调用。请求字段包括 doctorId、departmentId、scheduleId、preConsultationSessionId 可选。响应字段包括 registrationId、registrationNo、visitCaseId、queueTicketNo、状态、费用信息。关联对象为 `Registration`、`QueueTicket`、`VisitCase`。状态校验包括号源可用、患者无重复有效挂号、预问诊未被使用。失败包括号源不足 409、重复挂号 409。

`GET /api/registration/list` 由患者调用。请求字段包括状态、日期范围。响应字段包括挂号记录、候诊状态、visitCaseId、医生和科室摘要。只能查询本人记录。

`POST /api/registration/cancel` 由患者调用。请求字段包括 registrationId、取消原因。响应字段包括取消状态、是否退费、号源恢复结果。状态校验为已接诊、已完成、已取消不可普通取消。失败包括状态冲突 409。

`GET /api/payment/list` 由患者调用。请求字段包括 visitCaseId、status。响应字段包括费用编号、业务类型、金额、状态、可支付或可退费标志。

`POST /api/payment/pay` 由患者调用。请求字段包括 paymentRecordId、支付方式。响应字段包括支付状态、业务对象新状态、发票信息。状态校验为未支付费用才可支付。失败包括重复支付 409。

`GET /api/patient/prescriptions`、`GET /api/patient/dispenses`、`GET /api/patient/medical-records` 分别返回本人处方、取药状态和电子病历列表，均按 patientId 授权过滤。

### 医生端接口

`GET /api/doctor/queue` 由门诊医生调用。请求字段包括日期、状态。响应字段包括 queueTicketId、序号、患者摘要、registrationId、visitCaseId、预问诊摘要标记。只能读取当前医生队列。

`POST /api/doctor/queue/call` 由门诊医生调用。请求字段包括 queueTicketId。响应字段包括新状态、叫号时间。状态校验为等待或过号可叫号。失败包括重复叫号冲突 409。

`POST /api/consultation/start` 由门诊医生调用。请求字段包括 queueTicketId。响应字段包括 visitCaseId、患者资料、预问诊摘要、历史病历摘要。状态校验为已叫号或过号重叫后可接诊。

`POST /api/consultation/initial-save` 由门诊医生调用。请求字段包括 visitCaseId、患者自述、现病史、体格检查、初诊判断。响应字段包括 consultationRecordId、visitStage。状态校验为接诊中。

`POST /api/ai/diagnostic-assist` 由门诊医生调用。请求字段包括 visitCaseId、consultationRecordId、关注问题。响应字段包括 aiRecordId、可能诊断、建议检查、建议检验、建议处置、风险提示、置信度、解析状态。失败降级返回可手动继续标志。

`POST /api/orders/examination/create`、`POST /api/orders/lab-test/create`、`POST /api/orders/treatment/create` 由门诊医生调用。请求字段包括 visitCaseId、项目 id 列表、临床目的、AI 建议 id 可选。响应字段包括订单 id 列表、支付记录列表、状态。状态校验为医生正在处理该就诊，项目启用，AI 建议如有则已人工确认或标记修改。

`GET /api/visit/{visitCaseId}/results` 由门诊医生调用。响应字段包括检查结果、检验结果、处置记录、结果状态和更正标记。失败包括无权访问 403。

`POST /api/diagnosis/confirm` 由门诊医生调用。请求字段包括 visitCaseId、诊断文本、诊断编码可选、确认依据。响应字段包括 diagnosisId、visitStage。状态校验为初诊已保存，必要结果已回流或医生确认无需结果。

`GET /api/prescription/templates` 由医生调用。请求字段包括 departmentId、keyword、scope。响应字段包括公共和个人模板列表、药品明细摘要。只返回启用模板。

`POST /api/prescription/create` 由门诊医生调用。请求字段包括 visitCaseId、diagnosisId、模板 id 可选、药品明细、备注、是否自动 AI 审核。响应字段包括 prescriptionId、status、aiReviewId 可选。状态校验为诊断已确认，药品启用且可发。

`POST /api/prescription/check` 由门诊医生调用。请求字段包括 visitCaseId、prescriptionId 或草稿明细。响应字段包括 aiRecordId、风险等级、相互作用、禁忌、调整建议、人工确认状态。失败包括 AI 不可用降级、处方草稿不存在 404。

`POST /api/prescription/confirm` 由门诊医生调用。请求字段包括 prescriptionId、AI 风险处理说明可选。响应字段包括处方状态、支付记录。高风险审核结果要求填写处理说明。

`POST /api/medical-record/generate` 由门诊医生调用。请求字段包括 visitCaseId、补充说明。响应字段包括 draftId、结构化病历字段、原始文本、解析状态、aiRecordId、降级标志。

`POST /api/medical-record/save` 由门诊医生调用。请求字段包括 visitCaseId、draftId 可选、结构化病历字段。响应字段包括 medicalRecordId、状态。状态校验为医生确认保存，AI 草稿不可直接归档。

`GET /api/medical-record/list`、`GET /api/medical-record/detail` 支持医生按患者或 visitCase 查询，患者只能看本人。

### 医技端接口

`GET /api/medical-tech/tasks` 由检查医生或检验医生调用。请求字段包括 type、status、date。响应字段包括 taskId、orderType、项目、患者摘要、支付状态、AI 初步报告标记。只返回已支付任务。

`POST /api/medical-tech/tasks/accept` 由医技人员调用。请求字段包括 taskId。响应字段包括任务状态、执行人员。状态校验为任务待执行。

`POST /api/ai/tech-report` 由医技人员调用。请求字段包括 taskId、观察文本或指标草稿。响应字段包括 aiRecordId、初步报告、风险提示、解析状态、置信度。

`POST /api/medical-tech/exam-result/save` 和 `POST /api/medical-tech/lab-result/save` 由对应角色调用。请求字段包括 orderId、报告文本、结构化指标或附件引用、AI 初步报告 id 可选。响应字段包括 resultId、结果状态、回流状态。状态校验为已支付、执行中或已接收。

`POST /api/medical-tech/result/correct` 由医技人员调用。请求字段包括 resultId、更正内容、更正原因。响应字段包括新 resultId、版本号、更正标记。已归档病案允许追加更正，但不覆盖原结果。

### 药房端接口

`GET /api/pharmacy/dispense/list` 由药房人员调用。请求字段包括 status、date。响应字段包括 prescriptionId、dispenseRecordId、患者摘要、药品明细、支付状态、库存状态。只返回已支付处方。

`POST /api/pharmacy/dispense/confirm` 由药房人员调用。请求字段包括 prescriptionId、发药说明。响应字段包括 dispenseRecordId、处方状态、库存处理结果。状态校验为已支付未发药。

`POST /api/pharmacy/return` 由药房人员调用。请求字段包括 dispenseRecordId、退药原因、是否退费。响应字段包括发药状态、处方状态、退款记录可选。状态校验为已发药可申请退药。

### 管理端接口

`GET/POST/PUT /api/admin/departments`、`/api/admin/staff`、`/api/admin/drugs`、`/api/admin/examination-items`、`/api/admin/lab-test-items`、`/api/admin/treatment-items`、`/api/admin/prescription-templates`、`/api/admin/knowledge-entries` 由管理员调用。请求字段包括编码、名称、价格、适用科室、启停、范围、明细等。响应字段为维护对象详情。状态校验包括编码唯一、停用对象不可被新业务选择、已被历史业务引用的对象禁止硬删除。

`GET /api/admin/payments/settlement` 和 `POST /api/admin/payments/settlement` 用于日结查询和生成。失败包括日期重复日结 409。

`GET /api/admin/quality-feedback` 用于查询患者评价、AI 采纳率、处方风险处理和病历修改痕迹统计。

### AI 能力接口

除业务内嵌入口外，AI 模块对前端或内部服务暴露统一能力接口：`POST /api/ai/triage`、`POST /api/ai/diagnostic-assist`、`POST /api/ai/order-suggestion`、`POST /api/ai/prescription-review`、`POST /api/ai/medical-record-draft`。所有响应均包含 aiRecordId、结构化结果、原始文本摘要、解析状态、置信度或风险等级、人工确认状态和降级标志。

## AI 请求响应模型

`TriageRequest` 包含 patientId、主诉、症状、病史、就诊诉求、年龄性别摘要和可选 RAG 上下文。`TriageResult` 包含推荐科室、推荐医生候选、紧急程度、推荐理由、建议就诊方式、置信度、原始文本、解析状态、降级原因和患者确认状态。

`DiagnosticAssistRequest` 包含 visitCaseId、预问诊摘要、初诊记录、患者过敏史、既往史和历史病历摘要。`DiagnosticAssistResult` 包含可能诊断列表、依据、风险提示、需排除情况、建议检查、建议检验、建议处置、置信度、原始文本、解析状态和医生确认状态。

`OrderSuggestionRequest` 包含 visitCaseId、初诊记录、诊断假设和项目目录约束。`OrderSuggestionResult` 包含检查建议、检验建议、处置建议、推荐原因、优先级、不建议项目说明、解析状态和医生采纳状态。

`PrescriptionReviewRequest` 包含 visitCaseId、诊断、患者年龄性别、过敏史、检查检验结果摘要、处方药品明细。`PrescriptionReviewResult` 包含风险等级、药物相互作用、禁忌提示、剂量频次建议、替代建议、必须人工说明项、原始文本、解析状态和医生处理状态。

`MedicalRecordGenerateRequest` 包含 visitCaseId、预问诊、初诊、检查检验结果、处置记录、诊断、处方、发药和医生补充说明。`MedicalRecordDraft` 包含主诉、现病史、既往史、体格检查、辅助检查、诊断、处理意见、处方摘要、随访建议、原始文本、解析状态、医生编辑状态和确认状态。

AI 降级结果统一包含 `degraded=true`、可展示提示、可手动继续标志、失败原因分类和 aiRecordId。解析失败但原始文本可读时，前端可展示原始文本并提示医生手动整理；外部服务完全不可用时返回空结构化字段和手动继续提示。

## 前端结构设计

路由树建议以角色工作台组织：`/login`、`/patient/register`、`/patient/home`、`/patient/triage`、`/patient/doctors`、`/patient/registrations`、`/patient/payments`、`/patient/prescriptions`、`/patient/records`；`/doctor/queue`、`/doctor/visit/:visitCaseId`、`/doctor/prescription/:visitCaseId`、`/doctor/medical-record/:visitCaseId`、`/doctor/cases`、`/doctor/templates`；`/tech/tasks`、`/tech/result/:taskId`；`/pharmacy/dispense`；`/admin/departments`、`/admin/staff`、`/admin/catalogs`、`/admin/templates`、`/admin/knowledge`、`/admin/settlement`、`/admin/quality`。

Pinia store 包括 `authStore`、`patientStore`、`registrationStore`、`visitStore`、`orderStore`、`paymentStore`、`prescriptionStore`、`medicalRecordStore`、`aiStore`、`catalogStore` 和 `notificationStore`。Store 不作为业务真相，只缓存当前页面数据、loading、错误、分页和最近一次 AI 调用状态；刷新后通过 API 恢复。

API client 模块按后端分组：`authApi`、`patientApi`、`doctorApi`、`registrationApi`、`triageApi`、`consultationApi`、`orderApi`、`paymentApi`、`medicalTechApi`、`prescriptionApi`、`pharmacyApi`、`medicalRecordApi`、`adminCatalogApi`、`aiApi`、`qualityApi`。Axios 拦截器自动携带 JWT，401 清理登录并跳转，403 展示无权限，409 展示状态已变化并触发刷新。

角色守卫规则为患者只能访问 `/patient`，门诊医生访问 `/doctor`，检查医生和检验医生访问 `/tech`，药房人员访问 `/pharmacy`，管理员访问 `/admin`。多角色账号可在登录后选择工作台。后端仍必须二次校验角色。

关键页面到接口映射如下：患者 AI 分诊页调用 `/api/triage/consult` 和医生列表；挂号页调用医生列表、详情和挂号创建；患者费用页调用费用列表和支付；医生队列页调用队列、叫号和接诊；医生就诊工作台调用初诊保存、AI 辅助、医嘱创建、结果列表和诊断确认；医生处方页调用模板、创建、AI 审核和确认；医技任务页调用任务列表、接收、AI 初步报告和结果保存；药房页调用待发药、发药和退药；病案归档页调用病历生成、保存和归档；AI 调用页面统一展示 loading、失败降级、空状态、人工确认和重试。

长流程恢复规则为：页面进入时以 `visitCaseId` 拉取就诊概览、子流程状态和可执行动作；若用户刷新、切换设备或 AI 调用失败，页面根据后端状态恢复按钮可用性。空状态不提示功能说明，只显示当前无任务或无记录。AI loading 超时后允许取消等待并手动继续。

## 管理端和数据治理规则

所有基础资料必须有编码、名称、启停状态、创建更新时间和操作者。编码用于接口和导入导出，名称用于展示。编码创建后不建议修改；若必须修改，需要保留历史业务快照。

药品、检查项目、检验项目、处置项目都有价格，费用生成时写入价格快照。基础资料价格变更不影响已生成费用和历史处方。停用对象不允许新业务选择，但历史挂号、医嘱、处方、病历和病案仍可查看。

医生归属科室决定挂号、队列和医生端数据范围。处方模板范围分为公共、科室和个人；公共模板可由管理端维护，个人模板由医生维护。模板停用后不可新套用，历史处方保留来源模板引用和药品快照。

药品库存可采用模拟库存。若启用库存校验，发药时扣减，退药时按配置回补；若关闭库存校验，药房端仍展示模拟库存状态和可发药标志。不可发药药品不允许进入新处方。

知识库条目启停影响新 AI RAG 检索，不影响历史 AI 调用记录。Prompt 版本和知识库版本应记录到 `AiInteractionRecord`，便于答辩说明。

基础项目驱动费用生成：检查、检验、处置和处方确认时读取项目或药品当前价格并写入费用快照。后续基础资料修改不重新计算已生成费用，除非创建新的调整记录。

## 边界与异常流程矩阵

挂号取消：排队前或等待中允许取消，恢复号源，预问诊会话解绑为已分诊可再次使用或标记放弃；已接诊禁止患者自助取消。前端提示当前状态不可取消；测试断言为已接诊挂号取消返回 409。

医生叫号患者未到：允许将候诊票从已叫号转为过号或未到，医生可继续叫下一位；过号可再次叫号。禁止将未到记录直接归档为完成。测试断言为过号不创建初诊记录。

医嘱撤回：未支付检查、检验、处置允许医生撤回并取消费用；已支付未执行进入退费流程；执行中或已完成禁止撤回，只允许结果更正或补充。前端根据订单状态显示撤回或申请退费。

已支付未执行退费：支付状态转为退费中，退费完成后订单取消或退款完成；医技任务如已创建但未接收则取消。测试断言为退费后任务不再出现在待执行列表。

结果更正：最终结果已提交后允许有权限医技人员创建更正版本，医生端展示最新结果并保留更正标记；已归档病案增加补充标记。禁止直接覆盖原结果。

处方 AI 审核失败：允许医生手动确认处方，但处方记录标记 AI 审核失败或未审核原因；高风险结果若存在则必须填写处理说明。前端提示 AI 暂不可用，可继续人工审核。

退药：已发药处方允许药房发起退药，记录原因，按配置生成退款或仅记录退药；未发药处方不能退药，只能撤回或取消发药。测试断言为未发药退药返回 409。

归档后追加结果：不回退 `VisitCase` 主阶段，创建结果更正或补充记录，`CaseArchive` 标记有归档后补充。前端病案详情展示补充提示。

AI 调用超时：写入失败或超时的 `AiInteractionRecord`，返回降级结构，前端停止 loading 并允许手动继续。测试断言为 AI 失败不阻断挂号、开单、开方或病历手动保存。

基础资料停用：停用药品、项目、科室、医生不可用于新业务；历史记录仍可查看。测试断言为使用停用项目创建订单返回 409。

## 错误处理与并发设计

错误分类包括参数校验错误、认证授权错误、资源不存在、业务状态冲突、并发冲突、AI 服务错误、持久化错误和系统未知错误。参数错误返回 400，认证 401，授权 403，不存在 404，状态冲突 409，外部不可用可 503 或业务降级 200。全局异常处理器统一包装错误码、消息、traceId 和可重试标志。

并发控制重点在号源扣减、队列叫号、重复支付、医技结果提交、处方确认、发药和归档。建议使用乐观锁 `version`、唯一约束、状态条件更新和幂等业务编号。应用服务在事务内检查当前状态并更新，更新行数为 0 时返回 409。

AI 调用可先同步实现，前端展示 loading 和超时提示；增强实现可将 AI 调用变为异步任务。无论同步或异步，`AiInteractionRecord` 都是调用状态真相，前端可轮询恢复结果。

## 设计决策

采用模块化单体是为了符合教学项目周期，同时用模块边界保留未来拆分 AI、医技、药房、收费和管理能力的可能。

采用 `VisitCase + 子流程状态集合` 是为了表达门诊流程的真实并行性。一次就诊可能同时存在多张检查单、检验单、处置单、处方和支付记录，单一线性状态无法支撑前端展示和异常测试。

预问诊先归属患者再绑定就诊，是为了避免患者仅咨询不挂号时产生无效 `VisitCase`。挂号成功后绑定会话，医生端即可在接诊时查看摘要。

AI 能力通过请求响应模型、`AiApplicationService` 和 `AiInteractionRecord` 隔离，是为了支持真实大模型、课程接口、模拟服务和 RAG 的替换，同时保留失败降级和审计解释。

基础资料使用启停和历史快照，是为了让管理端可维护新业务选择规则，同时不破坏历史病历、处方、费用和病案可追溯性。

前端按角色工作台组织，是为了在单 Vue 工程内清楚体现患者、医生、医技、药房和管理端职责，并通过 API client 和 Pinia store 与后端契约直接映射。

质量反馈采用轻量记录表，而非完整质控系统，是为了满足“诊疗质量反馈”闭环和答辩统计，不扩大为真实医疗质量管理平台。

## 修订说明（v2）

| 审查意见 | 修改措施 |
|---------|---------|
| 接口契约缺失 | 新增按患者端、医生端、医技端、药房端、管理端和 AI 能力分组的 REST API 契约，覆盖路径、方法、角色、请求响应、领域对象、状态校验和主要失败码。 |
| 核心实体缺少属性、关系和持久化边界 | 新增字段级实体设计，明确独立表、值对象、读模型、唯一约束、主外键关系、JPA 关联建议、聚合边界和落表边界。 |
| 就诊主线状态过粗 | 将 `VisitCase` 改为总体阶段和归档条件，检查、检验、处置、处方、支付、发药、病历、AI 分别维护独立状态机，并补充前端读取和归档规则。 |
| 预问诊与 VisitCase 创建顺序存在空洞 | 明确预问诊先归属患者和会话，挂号成功后绑定 `VisitCase`，并覆盖放弃、重复发起、单次使用和医生端查看摘要规则。 |
| 应用服务和领域服务边界不足 | 新增核心应用服务、领域服务、输入输出职责、事务边界、状态变更、事件或回调关系和失败补偿原则。 |
| 异常与边界场景不具体 | 新增边界与异常流程矩阵，覆盖取消挂号、未到、医嘱撤回、退费、结果更正、AI 审核失败、退药、归档后追加结果和 AI 超时。 |
| AI 能力契约过抽象 | 新增 `TriageRequest/Result`、`DiagnosticAssistRequest/Result`、`OrderSuggestionResult`、`PrescriptionReviewRequest/Result`、`MedicalRecordGenerateRequest/Draft` 等结构和降级形态。 |
| 前端 OOD 深度不足 | 新增路由树、页面清单、关键 store、API client、角色守卫、页面接口映射、loading、失败、空状态、状态刷新和长流程恢复规则。 |
| 管理端和基础资料维护缺少治理规则 | 新增药品、检查、检验、处置、模板、科室、员工、知识库的编码、启停、价格、适用范围、库存、历史可见性和费用生成规则。 |
| 诊疗质量反馈闭环缺位 | 新增 `QualityFeedbackRecord`、质量反馈模块、管理端统计接口，覆盖患者评价、AI 建议采纳、处方风险处理和病历修改痕迹。 |
