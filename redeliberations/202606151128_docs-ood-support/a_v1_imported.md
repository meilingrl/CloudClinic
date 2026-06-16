# 东软智慧云脑诊疗平台架构级 OOD 设计方案（v12）

## 概述

本方案面向基于 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、JWT、Knife4j 与 Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia 的智能诊疗教学平台。系统采用模块化单体作为核心形态，以 REST API 作为前后端契约，以一次门诊 `VisitCase` 作为业务主线，以独立子流程状态机承载挂号、候诊、检查、检验、处置、处方、支付、发药、病历、病案归档和 AI 调用。

平台目标不是构建真实生产级 HIS，也不是让大模型独立诊断，而是形成可运行、可联调、可演示、可答辩说明的门诊闭环：统一登录和角色工作台进入、患者 AI 预问诊和智能分诊、挂号候诊、医生叫号初诊、AI 辅助诊断与医嘱建议、医生确认检查检验和处置、模拟缴费、医技执行和结果回流、处方模板和 AI 处方审核、模拟支付、药房发药、AI 病历生成、医生确认保存、病案归档和质量反馈。

架构核心约束如下：

- `VisitCase` 只表达一次就诊的总体阶段、归档条件和跨模块索引，不吞并所有业务状态。
- 检查、检验、处置、处方、支付、发药分别维护独立生命周期，支持多订单、多支付、多结果并行。
- AI 输出统一是建议、草稿、风险提示、摘要或初步报告，必须经过医生、医技人员或药房人员等人工确认后才能成为正式业务记录。
- 预问诊可发生在挂号前，先归属患者和会话，挂号支付成功并生成 `VisitCase` 后再正式绑定。
- 身份认证采用全角色统一入口，前端工作台选择和后端授权都以 JWT claims 与当前激活角色为准。
- 前端长流程恢复不依赖本地 store，而依赖就诊概览、可执行动作和各子流程读模型接口。

## 模块划分

### 后端分层

接口层由 Controller、请求 DTO、响应 DTO、Validation、JWT 过滤器、统一响应和 Knife4j 注解组成。它负责认证、角色校验、参数校验、HTTP 状态码和 API 文档，不承载业务决策。

应用服务层负责用例编排，聚合多个领域对象和 Repository，在事务边界内完成状态变更。核心服务包括 `AuthApplicationService`、`RegistrationApplicationService`、`ConsultationApplicationService`、`VisitOverviewApplicationService`、`OrderApplicationService`、`TreatmentApplicationService`、`PaymentApplicationService`、`RefundApplicationService`、`MedicalTechApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`、`MedicalRecordApplicationService`、`CaseArchiveApplicationService`、`AiApplicationService`、`AdminCatalogApplicationService` 和 `QualityFeedbackApplicationService`。

领域层负责实体、值对象、枚举、领域服务和状态机规则。核心领域服务包括 `AuthPolicy`、`VisitLifecyclePolicy`、`RegistrationPolicy`、`OrderStatePolicy`、`MedicalTechTaskPolicy`、`TreatmentExecutionPolicy`、`PaymentPolicy`、`RefundPolicy`、`PrescriptionPolicy`、`OrderAppropriatenessPolicy`、`DispensePolicy`、`CaseArchivePolicy`、`AiResultPolicy` 和 `CatalogAvailabilityPolicy`。

基础设施层负责 Spring Data JPA Repository、MySQL 落表、AI HTTP Client、模拟 AI Client、RAG 检索适配、JWT 工具、文件或对象存储引用、系统配置和日志。

### 业务模块边界

身份权限模块负责统一登录、JWT、账号状态、角色集合、当前激活角色和当前操作者上下文。患者、门诊医生、检查医生、检验医生、药房人员、管理员和可选收费员共用账号模型，角色决定端侧路由和后端授权。

基础资料模块负责科室、员工、药品、检查项目、检验项目、处置项目、处方模板、知识库条目、排班和模拟库存。它向挂号、分诊、坐诊、处方、医技、收费和药房提供可用目录校验。

预问诊与分诊模块负责挂号前患者症状采集、AI 分诊、推荐科室医生和预问诊摘要。它可以独立于 `VisitCase` 存在，挂号后绑定到就诊。

挂号候诊模块负责医生时段选择、挂号创建、挂号费门禁、取消退费、候诊票、医生叫号和接诊。教学核心范围内挂号费采用模拟支付门禁：挂号创建先扣减号源并生成待支付挂号与费用记录，支付成功后才创建候诊票和 `VisitCase`，并尝试绑定未使用的预问诊会话。若课程裁剪为免挂号费，应将 `RegistrationFeePolicy` 配置为 `FREE`，并从支付业务类型、取消退费和候诊门禁中裁剪挂号费逻辑。

门诊坐诊模块负责医生工作台的叫号、初诊、AI 辅助、检查检验处置确认、结果查看、诊断确认、处方入口、病案查看和病历生成入口。它通过就诊概览读模型恢复长流程页面。

医技模块负责检查任务、检验任务、执行、AI 初步报告、最终结果、结果更正和回流。检查与检验分表建模，任务视图统一。

处置模块负责非药品类门诊治疗或护理项目的申请、收费、执行、撤回、退费和归档。处置由独立执行入口闭合“申请-收费-执行-记录-归档”链路，不混入处方明细。

处方用药模块负责处方模板、处方草稿、医生确认、AI 审核、处方状态、处方费用、处方列表和详情查询。患者侧处方视图是处方查询能力的授权过滤视图。

收费支付模块负责挂号费、检查费、检验费、处置费、处方费的费用记录、模拟支付、统一退款、模拟发票、发票补打和日结统计。`PaymentRecord` 是支付门禁和原支付事实，`RefundRecord` 是退款状态真相；检查、检验、处置、处方、退药和挂号取消都通过统一退款模型闭合，不在各业务表中各自实现退款状态。支付业务类型与退款业务类型复用同一组 `PaymentBusinessType`，包括 `REGISTRATION`、`EXAMINATION`、`LAB_TEST`、`TREATMENT` 和 `PRESCRIPTION`；退药退款不新增 `RETURN` 类型，而是以原处方支付为原支付事实，使用 `businessType=PRESCRIPTION`、`businessId=prescriptionId` 并强制关联 `relatedReturnRecordId`。

药房模块负责已支付处方的待发药列表、发药确认、退药处理、模拟库存扣减和发药记录归档。处方支付成功后唯一入口是 `PrescriptionStatus=PAID`：支付服务不预创建发药记录，药房待发药列表按已支付处方查询，列表中无发药记录的处方派生展示为待发药。退药事实由 `PharmacyReturnRecord` 承载，退款由 `RefundRecord` 承载，二者通过 `relatedReturnRecordId` 关联，避免退药与退款互相覆盖状态。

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

`PreConsultationSession` 是挂号前问诊会话，承担患者症状、病史、诉求、对话摘要、分诊结果和使用状态。挂号前只关联患者，挂号支付成功并生成就诊后绑定 `visitCaseId` 并冻结核心摘要。

`TriageResultRecord` 是 AI 分诊结果读模型，承担推荐科室、推荐医生候选、推荐理由、紧急程度、置信度、解析状态和 AI 调用记录关联。它不直接驱动挂号状态。

`Registration` 是挂号聚合根，承担患者、医生、科室、排班、挂号费支付记录、支付状态、挂号状态、取消原因和退费关联。默认 `RegistrationFeePolicy=PAID_GATE`：创建挂号后进入 `PAYMENT_PENDING`，只生成 `PaymentRecord(REGISTRATION, registrationId)`，不创建候诊票；支付成功后进入 `WAITING`，再创建 `QueueTicket` 和 `VisitCase`。挂号列表和详情必须返回 `paymentRecordId`、`paymentStatus`、`payableAmount`、`expireAt`、可继续支付标志和取消/退费动作，供患者刷新后恢复待支付挂号。

`QueueTicket` 是候诊票实体，承担队列日期、序号、叫号、过号、接诊和结束状态。它归属挂号候诊模块，不作为挂号字段内嵌；默认只在挂号支付成功后创建，未支付挂号不得进入医生队列、不得被叫号。

`VisitCase` 是一次门诊就诊实体，承担就诊编号、患者、医生、科室、挂号、主流程阶段、归档状态和最后活动时间。它只保存总体阶段和归档条件，不保存每个子流程的详细状态。

`VisitOverview` 是面向前端的读模型，不是领域真相。它聚合患者摘要、医生摘要、预问诊摘要、初诊、诊断、检查检验处置、处方、支付、发药、病历、病案状态、子流程摘要和可执行动作，用于医生端、患者端和病案管理页面恢复长流程。

`AvailableAction` 是读模型值对象，表达当前用户在当前角色下可执行的动作、动作原因、禁用原因和目标接口。它由应用服务根据角色、状态和授权计算，不由前端自行推断。

`InitialConsultationRecord` 是门诊初诊记录实体，承担接诊医生对本次就诊首轮主诉、现病史摘要、体格检查、初步判断和补充说明的正式记录。它独立于 `MedicalRecordDraft` 和正式病历存在，是 AI 辅助诊断、医嘱建议、诊断确认、病历生成和就诊概览的输入真相；保存时通过版本号处理并发，归档后只允许按更正规则追加新版本或修订说明。

`DiagnosisRecord` 是诊断确认实体，承担本次就诊的确诊文本、诊断编码或名称、确认状态、确认人、确认时间、修订版本和作废/更正关系。它是处方创建、病历保存、病案归档和患者就诊记录展示的诊断来源；`VisitCase.diagnosisText` 只保留当前确认诊断摘要，不替代诊断记录表。

### 医嘱、检查、检验、处置和结果

`ExaminationItem`、`LabTestItem` 和 `TreatmentItem` 是基础资料实体，分别承担检查项目、检验项目和处置项目的编码、名称、价格、适用范围、低价值或不适用提示、执行科室和启停规则。`OrderAppropriatenessPolicy` 读取这些基础资料中的适用场景摘要和常见演示病种标签，在 AI 建议和人工开单时返回合理性 warning；明显不匹配的项目需要医生填写 `overrideReason` 才能确认。

`ExaminationOrder`、`LabTestOrder` 和 `TreatmentOrder` 是临床医嘱实体，承担申请编号、就诊、患者、医生、项目、临床目的、状态、支付记录、撤回原因和确认时间。三者共享医嘱状态语义，但独立落表以保持检查、检验、处置的业务差异。

`AiOrderSuggestionConfirmation` 是 AI 医嘱建议到正式订单的确认映射实体，承担 AI 建议明细、医生选择、修改、拒绝、人工覆盖和拒绝撤销原因。医生从 AI 检查、检验或处置建议生成正式订单时必须记录 `sourceAiRecordId`、`suggestionItemId`、原建议项目快照、医生最终选择项目、采纳状态、修改或拒绝原因、临床目的、幂等号和生成的订单关联；医生完全手工开单但当前页面存在可用 AI 建议时，也应记录人工覆盖原因或明确标记未引用 AI 建议。拒绝记录如需重新采纳，必须先通过撤销接口将原确认记录置为非当前有效，并记录 voidReason、voidedAt、voidedBy。该对象支撑 AI 采纳率统计、质量反馈和订单追溯。

`TreatmentExecutionTask` 是处置执行任务实体，承担处置订单支付后的待执行队列、执行科室、执行人员、接收时间、开始时间、完成时间和任务状态。它在处置订单支付成功后落表生成，一张需要执行的处置订单最多一个当前有效任务；若课程裁剪为医生端直接执行，也应保留任务表并由系统自动创建、自动接收和按配置自动开始，避免接口对象没有持久化来源。`ACCEPTED` 只表示执行人员已接收，`IN_PROGRESS` 只能由开始执行动作进入，`startedAt` 是处置执行审计时间。

`TreatmentExecutionRecord` 是处置执行事实，承担处置订单、就诊、执行人员、执行时间、执行说明、材料使用摘要、附件引用和执行状态。它与收费分离，只表达执行记录，完成后回写 `TreatmentOrder` 并进入病案资料归集；更正或补充不得覆盖原记录，应通过补充说明或归档后补充记录追溯。

`MedicalTechTask` 是检查和检验任务实体，承担任务编号、订单类型、订单 id、就诊、患者、执行科室、执行人员、状态、接收时间、开始时间、完成时间、幂等号和有效标志。它由检查或检验订单支付成功后创建，生命周期为 `PENDING`、`ACCEPTED`、`IN_PROGRESS`、`COMPLETED`、`CANCELLED`。接收任务只进入 `ACCEPTED`，开始执行动作写入 `startedAt` 并进入 `IN_PROGRESS`；AI 初步报告生成不改变任务状态；结果保存必须绑定 `taskId`，并校验 `taskId + orderId + expectedVersion`；未接收任务默认不允许直接保存结果，教学简化模式可由系统在保存前自动接收和自动开始，并记录 executorId 与 startedAt。

`ExaminationResult` 和 `LabTestResult` 是最终结果实体，承担报告文本、结构化指标或附件引用、AI 初步报告、最终结论、结果状态、录入人员、审核人员和更正版本。更正不覆盖历史结果，通过版本链保留。

### 处方、药品、支付、发票和药房

`DrugItem` 是药品基础资料，承担药品编码、名称、规格、剂型、单位、单价、模拟库存、可发药状态、禁忌摘要和启停。停用药品不允许新处方选择，历史处方仍可显示快照。

`PrescriptionTemplate` 和 `PrescriptionTemplateItem` 是处方模板实体，承担公共、科室和个人模板的范围、启停、适用诊断关键词和模板药品明细。模板只辅助生成草稿，不能绕过医生确认和 AI 审核。

`Prescription` 是处方聚合根，承担处方编号、就诊、患者、医生、诊断、来源模板、状态、AI 审核记录、AI 审核状态、审核失败或跳过原因、明细指纹、支付记录、确认时间和撤回原因。同一就诊可存在多张处方。确认前必须存在与当前处方明细指纹一致的 AI 审核记录；只有 AI 服务降级或课程配置允许跳过时，确认接口才允许携带旁路原因和风险处理结果进入人工确认。降级或跳过确认时 `aiBypassReason` 必填；若 AI 调用已落失败或降级记录，`degradedAiRecordId` 必填；若已有可解析风险项或风险等级为高风险，`riskHandlingResult` 必填。

`PrescriptionItem` 是处方明细实体，承担药品 id、药品名称规格快照、数量、剂量、用法、频次、疗程、单价快照、AI 用药建议来源、候选项 id、采纳状态、修改原因或拒绝原因和备注。药品快照保证历史处方不受基础资料变更影响；来源字段支撑用药建议采纳统计和处方追溯。

`PaymentRecord` 是费用和支付实体，承担支付编号、付款患者、就诊、业务类型、业务对象、业务摘要快照、应收金额、已付金额、状态、支付方式、支付时间、已退款金额、发票关联和支付幂等号。业务类型和业务对象 id 只要求当前有效费用唯一，历史取消或更正替换后的费用记录必须可多条保留；退款原因、退款审核、最近失败原因和申请幂等由 `RefundRecord` 承载，确认、处理、失败重试和关闭等阶段幂等由 `RefundOperationLog` 承载，避免把多次部分退款压缩到支付表单字段。`businessType` 使用统一 `PaymentBusinessType`，退款记录必须与原支付记录的业务类型和业务对象保持一致。

`RefundRecord` 是统一退款实体，承担退款编号、原支付记录、就诊、患者、退款业务类型、退款业务对象、业务摘要快照、退款金额、退款原因、退款状态、申请人、确认人、处理人、最近一次失败原因、申请幂等号、处理时间、关联退药记录和最终失败后的人工关闭信息。它覆盖挂号、检查、检验、处置、处方、发药后退药等退款来源，支持整单退款和按配置启用的部分退款；它负责驱动 `PaymentRecord.refundedAmount` 汇总和各业务订单的退款状态联动。退药退款复用原处方支付类型：`paymentRecordId` 指向 `PaymentRecord(PRESCRIPTION, prescriptionId)`，`businessType=PRESCRIPTION`，`businessId=prescriptionId`，`relatedReturnRecordId` 必填并指向本次 `PharmacyReturnRecord`。若退款进入 `FAILED_FINAL`，只有写入 closedFlag、closedAt、closeReason、closedBy 后，才视为“最终失败且已人工关闭”的可归档终态。

`RefundOperationLog` 是退款操作历史实体，承担退款申请、确认、处理、失败重试、取消和关闭最终失败等每一次操作的阶段类型、阶段幂等号、操作者、请求快照、结果状态、失败原因和创建时间。它与 `RefundRecord` 是多对一关系，是多阶段幂等、原结果查询和失败记录展示的持久化真相；`RefundRecord.applyIdempotencyKey` 只保留申请阶段幂等号和主表快速查询口径，确认、处理、关闭等阶段的幂等号统一落在操作日志中。

`InvoiceRecord` 是模拟发票实体，承担发票号、患者、支付记录、金额、开票状态、补打次数和开票时间。教学范围内可模拟发票号，不接入真实税控系统。

`InvoiceReprintRecord` 是发票补打历史实体，承担发票、补打序号、补打原因、操作者、补打时间和模拟打印号。补打历史独立落表，`InvoiceRecord.reprintCount` 只是当前计数快照，用于列表展示和并发校验。

`SettlementRecord` 是日结统计实体，承担日期、操作员、总金额、退款金额、支付笔数、退款笔数、状态和生成时间。它用于管理端或收费员端统计，不驱动医疗流程；统计口径来自 `PaymentRecord` 和 `RefundRecord`，必要时保留日结明细快照。

`DispenseRecord` 是发药实体，承担处方、就诊、患者、药师、发药状态、发药时间、库存处理结果和发药幂等号。一张处方最多一个当前有效发药记录。

`PharmacyReturnRecord` 是药房退药事实实体，承担发药记录、处方、就诊、患者、退药类型、退药原因、退药明细、库存回补结果、关联退款记录和退药状态。核心教学范围默认整张退药；若启用部分退药，退药明细必须保存到明细 JSON 或独立明细表，并由统一退款模型生成对应部分退款。同一处方只允许一个待处理退药或待处理退药退款；部分退药完成后允许再次申请新的部分退药，但必须校验剩余可退数量、剩余可退金额和不存在待处理退款。

### 病历、病案、AI 和反馈

`MedicalRecord` 是正式病历实体，承担就诊、患者、医生、主诉、现病史、既往史、体格检查、检查检验摘要、处置摘要、诊断、治疗意见、处方摘要、状态、AI 草稿和确认时间。

`MedicalRecordDraft` 是 AI 病历草稿实体，承担就诊、AI 调用记录、结构化草稿、原始文本、解析状态、医生编辑状态、确认状态和医生确认后的正式病历引用。它必须落表，以便医生刷新页面后继续编辑、比较 AI 原稿和人工修改，也便于质量反馈统计 AI 病历修改痕迹；它不能直接归档为正式病历。

`CaseArchive` 是病案归档快照，承担就诊、归档状态、资料完整性标记、缺失项列表、归档时间、归档人、归档摘要和归档后补充标记。归档后追加结果通过补充记录或更正版本标记，不直接重写历史归档事实。

`CaseArchiveSupplement` 是归档后补充记录，承担补充来源、关联对象类型、关联对象 id、补充原因、补充摘要、补充时间和操作者。它必须独立落表，让归档后结果更正、退款完成、退药、发票补充说明或病历修订可以追溯。

`AiInteractionRecord` 是 AI 调用记录，承担调用编号、场景、就诊、患者、业务对象类型、业务对象 id、请求摘要、响应摘要、原始响应引用、Prompt 版本、模型名称、调用状态、解析状态、风险等级、置信度、失败原因、人工确认状态、知识库版本、检索条目引用快照和 RAG 上下文快照引用。所有 AI 能力都必须记录。知识库条目停用或版本变化后，历史 AI 调用仍通过这些快照解释当时依据。

`KnowledgeEntry` 是知识库基础资料，承担条目编码、标题、分类、内容、标签、来源、启停、版本、审核状态和生效时间。它必须落表，停用条目不参与新 RAG 检索；历史 AI 调用通过 Prompt 版本、知识库版本或条目引用快照解释当时依据。

`QualityFeedbackRecord` 是质量反馈记录，承担就诊、患者、员工、反馈类型、关联对象、评分、采纳状态、患者评价文本 `commentText`、AI 修改原因 `modifyReason` 和处方风险处理结果 `riskHandlingResult`。它支撑患者评价、AI 建议采纳统计和病历修改痕迹。

## 主流程与子流程状态机

### VisitCase 总体阶段

`VisitCaseStage` 建议包括 `REGISTERED`、`WAITING`、`CONSULTING`、`ORDERS_PENDING_PAYMENT`、`ORDERS_IN_PROGRESS`、`RESULTS_PENDING_REVIEW`、`DIAGNOSIS_CONFIRMED`、`PRESCRIPTION_PENDING_PAYMENT`、`PHARMACY_PENDING`、`MEDICAL_RECORD_PENDING`、`ARCHIVE_READY`、`ARCHIVED` 和 `CLOSED_CANCELLED`。

`VisitCase` 阶段由应用服务根据子流程集合计算或推进。它不强制只有一个线性路径：同一就诊可同时存在待支付检查、已完成检验、待执行处置和处方草稿。前端展示时读取 `VisitCaseStage` 作为主进度，同时读取各子流程摘要展示具体待办。

归档条件为挂号未取消、医生已确认诊断、所有未撤回检查检验处置均处于 `COMPLETED`、`CANCELLED` 或 `REFUNDED`，不存在停留在 `PAYMENT_PENDING`、`TASK_CREATED`、`IN_PROGRESS`、`REFUND_PENDING` 的有效医嘱，所有有效支付无待处理退款，所有 `RefundRecord` 均处于 `SUCCEEDED`、`REJECTED`、`CANCELLED`，或 `FAILED_FINAL && closedFlag=true`，且不存在 `APPLIED`、`CONFIRMING`、`PROCESSING`、`FAILED_RETRYABLE`、`FAILED_FINAL && closedFlag=false` 等待处理或未关闭退款；有效处方不得停留在 `PAYMENT_PENDING`、`PAID` 或 `DISPENSING`，必须已发药、已整张退药闭合或明确无需发药，正式病历已保存。部分退药不改变处方已发药归档口径，但关联退药记录和退款必须闭合；整张退药必须同时满足 `PrescriptionStatus=RETURNED`、`DispenseStatus=RETURNED`、`PharmacyReturnRecord` 已闭合，且关联退款达到可归档终态。若归档后追加结果、更正结果、完成退药或补记退款，创建补充记录并将病案标记为“有归档后补充”，不回退为未归档。

### 挂号支付和候诊状态

`RegistrationStatus` 包括 `CREATED`、`PAYMENT_PENDING`、`WAITING`、`CALLED`、`CONSULTING`、`FINISHED`、`CANCELLED`、`REFUND_PENDING` 和 `REFUNDED`。默认挂号费策略为 `PAID_GATE`：挂号创建后处于 `PAYMENT_PENDING`，同时创建 `PaymentRecord(REGISTRATION, registrationId)`，不创建候诊票和 `VisitCase`；支付成功后在同一事务内将挂号推进为 `WAITING`，创建 `QueueTicket`、`VisitCase`，冻结并绑定预问诊会话，刷新患者挂号列表和医生队列。

待支付挂号取消时恢复号源并取消对应费用记录，状态转为 `CANCELLED`；已支付但未接诊挂号取消时先进入 `REFUND_PENDING`，退款成功后转为 `REFUNDED` 并恢复号源、取消候诊票和 `VisitCase` 的可接诊入口。已叫号但未接诊的挂号取消需要医生或收费员权限；已接诊后不允许普通取消，只能走就诊终止或病案补充说明。若课程选择免挂号费，`RegistrationFeePolicy=FREE` 时挂号创建直接进入 `WAITING` 并创建候诊票和 `VisitCase`，但接口仍返回 paymentPolicy，前端据此隐藏支付入口。

### 检查、检验和处置状态

`ClinicalOrderStatus` 对检查、检验、处置共用语义，包括 `DRAFT`、`CONFIRMED`、`PAYMENT_PENDING`、`PAID`、`TASK_CREATED`、`IN_PROGRESS`、`COMPLETED`、`CANCELLED`、`REFUND_PENDING`、`REFUNDED`。医生确认后进入待支付。检查和检验支付成功后不以 `PAID` 作为持久业务状态，而是在同一事务内创建 `MedicalTechTask.PENDING` 并将订单推进到 `TASK_CREATED`；`PAID` 只保留给无需创建执行任务的处置类配置或短暂支付确认口径。执行人员接收任务后订单仍保持 `TASK_CREATED`，开始执行后订单进入 `IN_PROGRESS`，录入结果或执行记录后完成。

`MedicalTechTaskStatus` 包括 `PENDING`、`ACCEPTED`、`IN_PROGRESS`、`COMPLETED` 和 `CANCELLED`。检查或检验支付成功后创建 `MedicalTechTask.PENDING` 并将订单推进为 `TASK_CREATED`；医技人员接收任务后写入 executorId、acceptedAt 并进入 `ACCEPTED`，订单仍为 `TASK_CREATED`；医技人员调用开始执行后写入 startedAt 并进入 `IN_PROGRESS`，订单同步进入 `IN_PROGRESS`。开始执行只允许从 `ACCEPTED` 进入，重复开始同一幂等号返回原结果，任务未接收、已取消、已完成、expectedVersion 变化或由他人接收时返回 409。生成 AI 初步报告可发生在 `ACCEPTED` 或 `IN_PROGRESS`，只更新 AI 记录和任务读模型，不触发 `IN_PROGRESS`；保存最终结果时必须校验任务已 `IN_PROGRESS`，写入 reporterId、completedAt，将任务置为 `COMPLETED`，并同步订单为 `COMPLETED`。教学简化模式若允许跳过手工开始，必须由保存结果接口在同一事务内执行“自动接收 + 自动开始”，写入 acceptedAt、startedAt 和系统说明。重复保存相同幂等号返回原结果；不同幂等号重复提交同一任务返回 409。

处置支付成功后由 `PaymentApplicationService` 通知 `TreatmentApplicationService` 按 `requiresExecution` 决定唯一推进规则：需要执行的处置在同一事务内创建 `TreatmentExecutionTask.PENDING`，并将 `TreatmentOrder` 从 `PAYMENT_PENDING` 推进到 `TASK_CREATED`；不需要独立执行记录的处置不创建任务，默认直接推进到 `COMPLETED`，若课程需要展示“已支付待确认”才允许短暂停留 `PAID`。执行人员接收任务后写入 executorId、acceptedAt，任务进入 `ACCEPTED` 且订单保持 `TASK_CREATED`；调用开始执行后写入 startedAt，任务和订单进入 `IN_PROGRESS`；保存执行记录要求任务处于 `IN_PROGRESS`，写入 `TreatmentExecutionRecord`、completedAt，回写 `TreatmentOrder.COMPLETED`，刷新 `VisitOverview` 和 `CaseArchive` 资料完整性。教学简化模式可在保存执行记录时自动接收和自动开始，但必须补齐 acceptedAt、startedAt、操作者和说明。

未支付医嘱可撤回并取消费用；已支付未执行医嘱走统一退款流程，创建 `RefundRecord` 并将订单标记为 `REFUND_PENDING`；退款成功后订单进入 `REFUNDED` 或 `CANCELLED`，退款拒绝后恢复为可执行或等待人工处理。执行中和已完成禁止普通撤回，只允许结果更正、补充说明或按配置发起退费审核。

### 处方、支付、发药和发票状态

`PrescriptionStatus` 包括 `DRAFT`、`AI_REVIEW_PENDING`、`AI_REVIEWED`、`AI_REVIEW_FAILED`、`AI_REVIEW_BYPASSED`、`PAYMENT_PENDING`、`PAID`、`DISPENSING`、`DISPENSED`、`WITHDRAWN`、`RETURNED`。禁止未确认处方支付，禁止未支付发药。医生确认不是前端可停留状态：确认成功时在同一事务内写入 confirmedAt、confirmedBy 或领域事件审计，并创建 `PaymentRecord(PRESCRIPTION, prescriptionId)`，处方持久状态直接进入 `PAYMENT_PENDING`；确认失败或费用创建失败时整笔事务回滚。处方支付成功的唯一推进规则是 `PaymentApplicationService` 在 `businessType=PRESCRIPTION` 的支付成功事务中把处方从 `PAYMENT_PENDING` 推进为 `PAID`，刷新 `VisitCaseStage=PHARMACY_PENDING`、`VisitOverview`、患者处方/支付视图和药房列表刷新标记；不在支付成功时预创建 `DispenseRecord(PENDING)`。药房待发药列表按 `PrescriptionStatus=PAID` 查询并派生待发药入口，确认发药时才创建或复用当前有效 `DispenseRecord` 并将处方推进到 `DISPENSING` 或 `DISPENSED`。处方明细每次变更都会刷新 `itemFingerprint` 并使旧 AI 审核记录失效；确认时必须校验 `aiReviewRecordId` 属于当前处方、场景为 `PRESCRIPTION_REVIEW`、解析状态可用且明细指纹一致。AI 降级或跳过确认必须保存 `aiBypassReason`；若 AI 调用已落失败或降级记录则必须保存 `degradedAiRecordId`；若存在可解析风险项或高风险结果则必须保存 `riskHandlingResult`，并自动写入质量反馈。

`PaymentStatus` 包括 `UNPAID`、`PAYING`、`PAID`、`PARTIALLY_REFUNDED`、`REFUND_PENDING`、`REFUNDED`、`CANCELLED`。支付必须幂等，同一业务对象只能有一个有效待支付或已支付记录。`PaymentRecord` 只汇总已退款金额和当前支付可用状态，多次退款、部分退款和失败重试以 `RefundRecord` 为准。

`RefundStatus` 包括 `APPLIED`、`CONFIRMING`、`APPROVED`、`PROCESSING`、`SUCCEEDED`、`FAILED_RETRYABLE`、`FAILED_FINAL`、`REJECTED`、`CANCELLED`。退款申请创建后可按业务类型自动确认或进入收费员确认；处理成功更新支付汇总和业务对象状态，失败可保留最近失败原因并在 `RefundOperationLog` 追加失败尝试，允许同一阶段幂等号查询原结果或用新处理幂等号重试。退款业务类型复用原支付业务类型，`RefundRecord.businessType` 和 `businessId` 必须等于 `PaymentRecord.businessType` 和 `businessId`；退药退款通过 `relatedReturnRecordId` 区分退款来源，业务摘要显示为退药退款但枚举仍为 `PRESCRIPTION`。`FAILED_FINAL` 只是退款处理失败终态，不等于业务已关闭；收费员或管理员必须执行人工关闭并写入 closedFlag、closedAt、closeReason、closedBy，且追加 `CLOSE_FINAL_FAILURE` 操作日志后，病案归档才可接受该退款。申请、确认、处理、取消、关闭各阶段的幂等号按 `refundId + operationType + idempotencyKey` 唯一；同一阶段同一幂等号返回原日志结果，新幂等号按当前退款状态重新校验。

`InvoiceStatus` 包括 `ISSUED`、`VOIDED`。教学项目不对接真实发票系统，补打不改变发票主状态；是否曾补打只由 `InvoiceRecord.reprintCount` 和 `InvoiceReprintRecord` 表达，列表需要展示“已补打”时可由这两个字段派生。

`DispenseStatus` 包括 `PENDING`、`PREPARING`、`DISPENSED`、`RETURN_REQUESTED`、`RETURNED`、`CANCELLED`。药房只读取已支付处方。`PENDING` 只在药房确认发药事务开始后作为发药记录状态存在，不作为支付成功后必须预创建的记录；未创建发药记录的 `PrescriptionStatus=PAID` 处方由药房列表派生为待发药。教学核心范围默认只支持整张退药，退药完成后处方状态转为 `RETURNED`、发药状态转为 `RETURNED`；若课程开启可选部分退药，不新增处方主状态，处方保持 `DISPENSED`，部分退药事实由 `PharmacyReturnRecord.returnType`、`returnItemsJson`、退药状态和关联 `RefundRecord` 表达。

### 病历、病案和 AI 确认状态

`MedicalRecordStatus` 包括 `DRAFT_GENERATED`、`DOCTOR_EDITING`、`SAVED`、`ARCHIVED`、`AMENDED`。AI 生成草稿后进入医生编辑，保存后成为正式病历，归档后如需修改创建修订记录。

`CaseArchiveStatus` 包括 `NOT_READY`、`READY`、`ARCHIVED`、`SUPPLEMENT_REQUIRED`、`SUPPLEMENTED`。完整性检查只给出可归档性和缺失项，不替代子流程状态；退款、退药、发票补打和归档后补充通过各自表判断，不允许只看 `VisitCaseStage` 推断完成。

`AiScene` 至少包括 `TRIAGE`、`DIAGNOSTIC_ASSIST`、`ORDER_SUGGESTION`、`MEDICATION_SUGGESTION`、`PRESCRIPTION_REVIEW`、`MEDICAL_RECORD_DRAFT`、`EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST` 和 `TECH_REPORT_ASSIST`。其中 `TECH_REPORT_ASSIST` 可作为统一医技报告场景，或由检查和检验两个细分场景替代。

`AiConfirmationStatus` 包括 `NOT_REQUIRED`、`PENDING_HUMAN_REVIEW`、`ACCEPTED`、`MODIFIED`、`REJECTED`。智能分诊由患者确认是否用于挂号；辅助诊断、医嘱建议、处方审核、病历生成由医生确认；医技初步报告由检查医生或检验医生确认。前端展示 AI 标签时必须同时展示人工确认状态。

`OrderSuggestionAdoptionStatus` 包括 `ACCEPTED`、`MODIFIED`、`REJECTED`、`MANUAL_OVERRIDE` 和 `IGNORED`。`ACCEPTED` 表示医生按 AI 建议项目生成正式订单；`MODIFIED` 表示保留 AI 建议语义但改选项目、目的或数量；`REJECTED` 表示明确拒绝某条建议且需要原因；`MANUAL_OVERRIDE` 表示医生未采用可用 AI 建议而手工开单；`IGNORED` 表示建议尚未被处理。正式订单创建后，`AiInteractionRecord.confirmationStatus` 根据同一 AI 记录下建议明细的整体处理结果更新为已采纳、已修改或已拒绝；混合处理时以“部分采纳/修改”的质量反馈记录解释明细。

医生队列状态同步规则为：挂号支付成功后 `RegistrationStatus=WAITING`、`QueueTicketStatus=WAITING`、`VisitCaseStage=WAITING`；未支付挂号不出现在医生队列中。叫号将候诊票置为 `CALLED` 并写入 `calledAt`，挂号状态同步为 `CALLED`，同医生同日只能存在一个 `CALLED` 或 `CONSULTING` 当前票；过号将候诊票置为 `PASSED`、增加 passedCount 并写入 passedAt，`RegistrationStatus` 唯一口径固定回到 `WAITING`，表示仍在候诊池而不是一个新的过号状态。前端过号标签、重叫优先级和队列分组只读取 `QueueTicketStatus=PASSED`、passedCount 和 passedAt；默认下一位普通叫号只选择 `WAITING` 票，过号票进入单独“过号可重叫”分组，由医生显式重叫。重叫只能作用于 `PASSED` 或当前医生当天已叫号但未接诊的票；接诊将候诊票置为 `CONSULTING`、挂号置为 `CONSULTING`、`VisitCaseStage=CONSULTING` 并写入 `startedAt`。保存初诊不结束就诊；完成诊断、处方、病历和归档后才进入后续阶段。叫号、过号、重叫和接诊均使用状态条件更新、医生维度当前票唯一约束或应用锁防止并发重复。

## 应用服务与行为契约

`AuthApplicationService` 负责统一登录、当前用户查询、角色切换和登出。它调用 `AuthPolicy` 校验账号状态、密码、角色可用性和工作台入口，并生成包含必要 claims 的 JWT。

`RegistrationApplicationService` 负责创建挂号、取消挂号、挂号支付成功回调、生成候诊票、创建 `VisitCase`、绑定预问诊、扣减号源和恢复号源。创建挂号事务覆盖号源扣减、挂号记录和挂号费 `PaymentRecord`；支付成功事务覆盖挂号状态、候诊票、就诊创建和预问诊冻结绑定；取消事务根据是否已支付决定直接取消费用或进入统一退款。

`ConsultationApplicationService` 负责医生队列查询、叫号、过号、重叫、接诊、保存初诊、确认诊断、读取医生就诊相关数据。它调用 `RegistrationPolicy` 校验候诊状态，调用 `VisitLifecyclePolicy` 推进主阶段，并维护 `InitialConsultationRecord`、`DiagnosisRecord` 与 `VisitOverview` 的读模型刷新。

`VisitOverviewApplicationService` 负责构建 `VisitOverview` 和 `AvailableAction`。它只读聚合多个模块的最新状态，面向医生工作台、患者就诊记录、病案管理和刷新恢复，不承担状态变更。

`OrderApplicationService` 负责医生确认检查和检验申请，创建费用，撤回医嘱，读取就诊下医嘱集合，并维护 AI 医嘱建议到正式订单的确认映射。事务边界覆盖合理性策略校验、建议确认、订单创建、支付记录创建、`AiInteractionRecord.confirmationStatus` 更新和质量反馈自动写入。若 `OrderAppropriatenessPolicy` 返回阻断级 warning，请求必须携带 `overrideReason` 并写入确认记录或质量反馈。

`TreatmentApplicationService` 负责处置申请、支付后任务生成、任务接收、开始执行、执行记录保存、撤回、退款申请和处置读模型。它与 `PaymentApplicationService`、`RefundApplicationService` 协作闭合处置链路。任务接收、开始执行和执行记录保存分别使用独立幂等号与 expectedVersion；开始执行写入 startedAt 并将任务和订单推进到 `IN_PROGRESS`，保存执行记录不再隐式承担开始执行语义，除非课程配置启用自动开始。

`PaymentApplicationService` 负责模拟支付、费用列表、发票、补打和日结。支付成功后发布领域事件或直接回调挂号、医技、处置、处方等模块生成候诊票、就诊、任务或待办；其中检查和检验必须在支付成功事务或可恢复事件中创建 `MedicalTechTask.PENDING` 并把订单置为 `TASK_CREATED`，需要执行的处置必须创建 `TreatmentExecutionTask.PENDING` 并把订单置为 `TASK_CREATED`，无需执行的处置才允许直接完成或按课程配置短暂停留 `PAID`。处方支付成功时必须以状态条件更新把 `PrescriptionStatus` 从 `PAYMENT_PENDING` 推进为 `PAID`，并刷新 `VisitCaseStage=PHARMACY_PENDING`、`VisitOverview`、患者后续动作和药房列表刷新标记；该步骤不创建 `DispenseRecord`。支付回调或前端重试使用 `paymentRecordId + idempotencyKey` 保证幂等：已支付且处方已为 `PAID`、`DISPENSING` 或 `DISPENSED` 时返回既有支付结果和当前业务状态；已支付但处方仍停留 `PAYMENT_PENDING` 的异常恢复请求必须补做状态推进。退款不直接在支付服务内完成，而委托 `RefundApplicationService` 创建和推进 `RefundRecord`。

`RefundApplicationService` 负责退款申请、确认、收费员处理、状态查询、失败重试、取消、最终失败关闭和业务对象联动。它根据退款业务类型和关联对象调用挂号、检查、检验、处置、处方或药房模块的状态策略，确保 `PaymentRecord`、`RefundRecord`、`RefundOperationLog` 和业务订单状态在同一事务或可恢复事件链路中保持一致。每个对外退款动作先按 `operationType + idempotencyKey` 查询操作日志；命中时返回原结果，未命中时按当前退款状态执行业务校验并追加日志。退药退款复用 `businessType=PRESCRIPTION`，但必须携带 `relatedReturnRecordId`；服务据此调用药房退药策略而不是普通处方撤回策略，并校验同一处方、同一退药记录和同一支付记录之间的一致性。

`MedicalTechApplicationService` 负责检查检验任务列表、接收任务、开始执行、AI 初步报告读取、最终结果提交和结果更正。它校验任务、订单和支付状态，接收任务只写 executorId 和 acceptedAt，开始执行写 startedAt 并推进任务和订单为 `IN_PROGRESS`；结果提交必须使用 taskId，并通过 expectedVersion 或幂等号防止重复保存；结果提交后写入 completedAt、推进任务和订单状态，并通知门诊医生端可查看。AI 初步报告读取和生成不改变执行状态。

`PrescriptionApplicationService` 负责处方草稿、模板套用、用药建议采纳映射、AI 审核、医生确认、处方列表、处方详情和撤回。确认处方时校验诊断、药品启用、药品可发状态、当前明细指纹和 AI 审核结果记录；高风险 AI 结果不自动阻断，但要求医生填写处理原因。确认事务同时落确认审计、创建处方费用记录并把处方推进到 `PAYMENT_PENDING`，不向前端暴露可停留的 `DOCTOR_CONFIRMED` 状态。处方明细变更后旧审核失效，确认接口不得接受不属于当前处方或旧明细的审核记录。

`PharmacyApplicationService` 负责待发药列表、发药、退药和模拟库存更新。待发药列表读取 `PrescriptionStatus=PAID` 的处方，并左关联当前有效 `DispenseRecord`；没有发药记录时返回空 `dispenseRecordId` 和派生 `dispenseStatus=PENDING`，确认发药时再创建当前有效发药记录。发药事务覆盖发药记录、处方状态和库存扣减；退药事务覆盖 `PharmacyReturnRecord`、库存回补、处方/发药状态，并按配置创建或返回 `RefundRecord` 处理入口。创建退药退款时必须写入 `RefundRecord(PRESCRIPTION, prescriptionId, relatedReturnRecordId)`，并在退款申请、成功、拒绝、取消或最终关闭时回写 `PharmacyReturnRecord.status`，保持退药事实和退款事实可分别追溯。

`MedicalRecordApplicationService` 负责 AI 病历生成、草稿读取、医生保存、病历列表和详情。它从 `VisitCase` 聚合读取预问诊、初诊、结果、处置、处方和发药摘要，AI 失败时允许医生手动保存病历。

`CaseArchiveApplicationService` 负责病案资料完整性检查、归档、归档视图和归档后补充。它调用 `CaseArchivePolicy` 计算是否可归档，不直接修改子流程结果；完整性检查必须读取 `RefundRecord`、`PharmacyReturnRecord`、`InvoiceReprintRecord` 和各执行记录，确认不存在待处理退款、未闭合退药或归档后未登记补充的关键事项。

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

`POST /api/registration/create` 由患者调用。请求字段包括 scheduleId、doctorId、departmentId、patientRemark、幂等号，以及可选 `preConsultationSessionId` 或 `triageResultId`。若传入预问诊或分诊 id，后端必须校验其归属当前患者本人、未绑定其他有效挂号、未被冻结为不可复用，并且与所选科室或医生不一致时仍允许患者确认但记录“未采用 AI 推荐”状态。多个可用会话存在时前端必须传入明确 id，后端不自动猜测。重复绑定返回 409，跨患者绑定返回 403，已冻结或已归档会话返回 409。默认挂号费门禁下响应字段包括 registrationId、registrationNo、paymentRecordId、paymentStatus、payableAmount、expireAt、registrationStatus、paymentPolicy、预问诊预绑定状态和下一步支付动作；此时 visitCaseId、queueTicketNo 可为空。免挂号费策略下响应直接包含 visitCaseId、queueTicketNo、预问诊绑定状态、患者确认状态和挂号状态。

`GET /api/registration/list`、`GET /api/registration/detail`、`POST /api/registration/cancel` 支撑患者挂号查询、待支付恢复和取消。列表和详情响应必须包含 registrationId、registrationNo、registrationStatus、paymentRecordId、paymentStatus、payableAmount、expireAt、visitCaseId 可空、queueTicketNo 可空、可继续支付标志、可取消标志、可退费标志和下一步动作。取消请求字段包括 registrationId、取消原因和可选幂等号。未支付挂号取消时恢复号源并取消费用；已支付未接诊挂号取消时创建或引导创建 `RefundRecord`，退款成功后恢复号源并取消候诊入口；已绑定且未被后续就诊使用的预问诊会话恢复为可复用或按患者选择标记放弃；已进入医生接诊或已冻结为病案资料的会话不恢复，只在挂号记录中保留取消事实。已接诊取消返回 409。

`GET /api/payment/list` 由患者调用。请求字段包括 visitCaseId、status、businessType。响应字段包括费用编号、业务类型、业务摘要、金额、状态、可支付或可退费标志。`businessType` 使用统一 `PaymentBusinessType`，不提供独立退药枚举；退药相关支付摘要仍显示原处方费。

`POST /api/payment/pay` 由患者调用。请求字段包括 paymentRecordId、支付方式和幂等号。响应字段包括支付状态、业务对象新状态、发票信息和后续动作。若业务类型为 REGISTRATION，还必须返回 registrationId、registrationStatus、visitCaseId、queueTicketId、queueTicketNo 和医生队列刷新标记。若业务类型为 PRESCRIPTION，支付成功后必须返回 prescriptionId、prescriptionStatus=PAID、visitCaseId、visitCaseStage=PHARMACY_PENDING、pharmacyListRefreshRequired=true、patientPrescriptionRefreshRequired=true、nextAction=WAIT_FOR_DISPENSE 或 VIEW_DISPENSE，且不返回新建 dispenseRecordId；药房列表通过 prescriptionId 查询待发药入口。重复支付同一幂等号返回既有支付结果；不同幂等号重复支付已成功费用返回 409，但响应应携带当前 paymentStatus 和业务对象当前状态，便于前端刷新。

`GET /api/refunds` 由患者、收费员或管理员按授权调用。请求字段包括 visitCaseId、paymentRecordId、businessType、status、dateFrom、dateTo 和分页。响应字段包括 refundId、refundNo、原支付摘要、业务对象摘要、退款金额、退款状态、退款原因、失败原因、申请人、确认人、处理人、申请时间、处理时间和可执行动作。患者只能查询本人退款。

`POST /api/refunds/apply` 由患者、医生、药房人员、收费员或管理员在对应业务状态允许时调用。请求字段包括 paymentRecordId、businessType、businessId、refundAmount、refundReason、partialRefund 标志、relatedReturnRecordId 可选、幂等号。响应字段包括 refundRecordId、refundStatus、paymentStatus、业务对象新状态、relatedReturnRecordId 可选、operationLogId 和是否需要收费员确认。`businessType` 必须与原 `PaymentRecord.businessType` 一致，`businessId` 必须与原 `PaymentRecord.businessId` 一致；挂号、检查、检验、处置、处方和退药都使用该入口，但退药退款固定传 `businessType=PRESCRIPTION`、`businessId=prescriptionId`、`paymentRecordId=原处方支付记录`，且 `relatedReturnRecordId` 必填并指向当前有效 `PharmacyReturnRecord`。申请成功时 `RefundRecord.applyIdempotencyKey` 保存申请幂等号，并追加 `RefundOperationLog(operationType=APPLY, idempotencyKey=请求幂等号, resultStatus=APPLIED 或 CONFIRMING)`；重复提交同一申请幂等号返回原退款和原 operationLogId。若退药已由 `/api/pharmacy/return` 自动创建退款申请，重复提交同一幂等号返回原退款；换新幂等号但同一退药记录已有 `APPLIED`、`CONFIRMING`、`APPROVED`、`PROCESSING`、`FAILED_RETRYABLE` 或未关闭 `FAILED_FINAL` 退款时返回 409。是否允许部分退款由业务类型、退药类型和配置决定，核心教学范围可只对处方退药启用部分退款。

`POST /api/refunds/{refundId}/confirm` 由收费员或管理员调用，也可由低风险自动确认策略代替。请求字段包括确认结果、审核说明和幂等号。响应字段包括退款状态、确认人、后续处理动作、业务对象锁定状态和 operationLogId。确认阶段按 `refundId + CONFIRM + idempotencyKey` 唯一，重复同一幂等号返回原确认或拒绝结果；新幂等号只能在 `APPLIED` 或 `CONFIRMING` 状态下继续，否则返回 409。审核拒绝后业务对象恢复到退款前可处理状态或进入人工关闭状态，并追加 `RefundOperationLog` 保存审核说明、结果状态和请求快照。

`POST /api/refunds/{refundId}/process` 由收费员或管理员调用。请求字段包括处理方式、模拟退款流水号、失败原因可选、closeReason 可选和幂等号；处理方式包括模拟成功、可重试失败、最终失败和关闭最终失败。普通模拟退款处理限定收费员或具备收费处理授权的管理员；关闭最终失败允许收费员或管理员执行。模拟成功、可重试失败和最终失败使用 `operationType=PROCESS`，关闭最终失败使用 `operationType=CLOSE_FINAL_FAILURE`，均按 `refundId + operationType + idempotencyKey` 唯一。关闭最终失败只能作用于 `FAILED_FINAL`，请求必须包含 closeReason，操作者从当前登录账号取得为 closedBy。响应字段包括退款状态、PaymentRecord 已退款金额、业务对象新状态、失败原因可选、closedFlag、closedAt、closeReason、closedBy、operationLogId 和病案完整性刷新标记。模拟退款成功后更新支付汇总；失败时进入可重试或最终失败状态，主表 `failedReason` 只保存最近一次失败原因，完整失败重试历史在 `RefundOperationLog` 中查询，不得直接删除退款记录；人工关闭不改变原支付金额，只把该退款标记为已人工闭合，供病案归档和退款列表解释。

`GET /api/refunds/{refundId}` 由相关患者、业务处理人员、收费员或管理员按授权调用。响应字段包括退款主信息、原支付、业务对象、状态流转、失败记录、幂等号摘要、操作日志列表和关联退药记录。状态流转、失败记录和幂等号摘要来自 `RefundOperationLog`：失败记录筛选 `resultStatus=FAILED_RETRYABLE` 或 `FAILED_FINAL` 的处理日志，幂等号摘要按 APPLY、CONFIRM、PROCESS、CANCEL、CLOSE_FINAL_FAILURE 分组展示最近结果。

`GET /api/patient/treatments` 由患者调用。请求字段包括 visitCaseId、状态、日期范围。响应字段包括处置申请、项目名称、支付状态、执行状态、执行记录摘要、可退费标志和可查看详情动作。只能查询本人记录。

`GET /api/patient/visit-records` 由患者调用。请求字段包括日期范围、状态。响应字段包括 visitCaseId、医生科室摘要、主流程阶段、诊断摘要、检查检验处置摘要、处方摘要、支付摘要、病历和病案状态。它是患者端就诊历史列表，不替代医生端病案归档。

`GET /api/patient/prescriptions`、`GET /api/patient/dispenses`、`GET /api/patient/medical-records` 是处方、取药和电子病历查询的患者授权过滤视图，可复用处方列表、发药列表和病历列表能力，只返回本人数据。

`POST /api/quality/patient-feedback` 和 `GET /api/quality/patient-feedbacks` 是患者端质量反馈入口。患者提交接口用于就诊评价或流程体验反馈；查询接口请求字段包括 visitCaseId、feedbackType、dateFrom、dateTo 和分页，响应只返回本人反馈、处理状态和可编辑标志。

### 医生端与就诊概览接口

`GET /api/doctor/queue` 由门诊医生调用。请求字段包括 queueDate、status、timeSlot、patientKeyword、departmentId 可选和分页；默认只查当前医生当天队列。响应字段包括 queueTicketId、registrationId、visitCaseId、queueNo、患者摘要、预问诊摘要、挂号时段、registrationStatus、queueTicketStatus、visitCaseStage、calledAt、startedAt、passedCount、当前医生是否可操作、可执行动作和状态冲突提示。医生只能读取本人队列；科室授权医生可按 departmentId 查询但操作仍受医生归属和排班规则限制。

`POST /api/doctor/queue/call` 由门诊医生调用。请求字段包括 queueTicketId、幂等号和可选 remark。响应字段包括 queueTicketId、registrationId、visitCaseId、queueTicketStatus、registrationStatus、visitCaseStage、calledAt、当前叫号摘要和医生队列刷新标记。状态条件为候诊票必须是 `WAITING` 或允许重叫的 `PASSED`，且同医生同日不存在其他 `CALLED` 或 `CONSULTING` 票；重复幂等号返回既有叫号结果，状态已变化返回 409。

`POST /api/doctor/queue/pass` 由门诊医生调用。请求字段包括 queueTicketId、过号原因和幂等号。响应字段包括 queueTicketStatus、registrationStatus、passedCount、passedAt、下一可叫号候选和队列刷新标记。仅 `CALLED` 状态可过号；过号后 `QueueTicketStatus=PASSED`、`RegistrationStatus=WAITING`，释放该医生当前叫号占用，允许继续叫下一位。队列列表以候诊票状态展示“过号”标签，不能把挂号状态解释为已过号。

`POST /api/doctor/queue/recall` 由门诊医生调用。请求字段包括 queueTicketId、幂等号。响应字段与叫号一致。仅 `PASSED` 或已叫号但未接诊的本人队列票可重叫；重叫成功后候诊票回到 `CALLED`，挂号状态同步为 `CALLED`。若医生已有其他当前叫号或接诊票返回 409。

`POST /api/consultation/start` 由门诊医生调用。请求字段包括 queueTicketId、幂等号和可选 expectedVersion。响应字段包括 visitCaseId、queueTicketStatus、registrationStatus、visitCaseStage、患者摘要、预问诊摘要、既往记录摘要、可执行动作和概览版本号。状态条件为候诊票必须已叫号且属于当前医生；接诊后同医生同日当前接诊票唯一。重复接诊同一幂等号返回既有接诊结果，其他医生或其他状态返回 403/409。

`POST /api/consultation/initial-save` 由门诊医生调用。请求字段包括 visitCaseId、chiefComplaint、presentIllnessSummary、physicalExam、preliminaryAssessment、doctorNote、draftSource 可选、recordVersion 可选和幂等号。响应字段包括 initialConsultationRecordId、versionNo、visitCaseStage、medicalRecordDraftRefreshRequired、可执行动作和概览版本号。若同一就诊已存在初诊记录，按版本更新并保留修订版本；版本冲突返回 409。病案归档后普通保存返回 409，必须走归档后病历或初诊更正规则并生成补充记录。

`POST /api/diagnosis/confirm` 由门诊医生调用。请求字段包括 visitCaseId、diagnosisText、diagnosisCode 可选、diagnosisName 可选、basisSummary 可选、sourceAiRecordId 可选、confirmVersion 可选、更正原因可选和幂等号。响应字段包括 diagnosisRecordId、diagnosisStatus、versionNo、confirmedBy、confirmedAt、visitCaseStage、处方创建是否可用、病历生成是否需刷新和可执行动作。重复确认相同版本可幂等返回；已确认后再次修改必须提供更正原因并生成新版本，旧版本标记为已更正；归档后诊断更正必须创建 `CaseArchiveSupplement`。下游处方创建、就诊概览和病历生成均读取最新有效 `DiagnosisRecord`，不直接读取 `VisitCase.diagnosisText`。

`GET /api/visit/{visitCaseId}/overview` 由患者本人、接诊医生、授权医技人员、药房人员或管理员按角色调用。响应字段包括患者摘要、医生科室摘要、预问诊摘要、挂号候诊状态、初诊和诊断摘要、检查订单摘要、检验订单摘要、处置订单和执行记录摘要、处方摘要、支付摘要、发药摘要、病历摘要、病案状态、资料完整性标记、缺失项列表、最后活动时间和版本号。不同角色返回不同可见字段，患者侧隐藏医生内部备注和质量反馈。

`GET /api/visit/{visitCaseId}/actions` 由前端长流程页面调用。响应字段包括当前角色可执行动作列表、动作编码、展示名称、目标接口、启用状态、禁用原因、状态冲突提示和建议刷新标记。典型动作包括保存初诊、创建检查、创建检验、创建处置、确认诊断、创建处方、生成病历、保存病历、病案检查、病案归档、支付、查看发票、接收任务、开始医技执行、开始处置执行、保存执行记录和查看结果。前端不得把“接收任务”按钮解释为“执行中”；只有开始执行接口成功后才展示 `IN_PROGRESS` 和 startedAt。

`GET /api/visit/{visitCaseId}/results` 由门诊医生调用。响应字段包括检查结果、检验结果、处置记录、结果状态和更正标记。

`POST /api/ai/diagnostic-assist` 支撑 AI 辅助诊断和医嘱建议。请求字段包括 visitCaseId、initialConsultationRecordId、诊断假设可选、患者摘要和幂等号。响应字段包括 aiRecordId、可能诊断列表、检查建议明细、检验建议明细、处置建议明细、每条建议的 suggestionItemId、原建议项目、推荐理由、优先级、临床目的、风险提示、合理性 warning、解析状态、人工确认状态和降级标志。AI 建议生成时调用 `OrderAppropriatenessPolicy`，例如普通感冒直接 CT 应返回低价值或不匹配 warning，供医生确认时填写覆盖原因或拒绝建议。

`POST /api/orders/examination/create`、`POST /api/orders/lab-test/create`、`POST /api/orders/treatment/create` 支撑 AI 建议确认或手工开单。请求字段包括 visitCaseId、sourceAiRecordId 可选、suggestionItemId 可选、原建议项目快照可选、医生最终选择项目、采纳状态、修改或拒绝原因可选、人工覆盖原因可选、临床目的、appropriatenessWarningAck 可选、overrideReason 可选、幂等号和 expectedOverviewVersion。响应字段包括订单 id 列表、AI 建议到订单的映射、被拒绝建议记录、合理性 warning 列表、支付记录列表、订单状态、费用记录、`AiInteractionRecord.confirmationStatus`、自动质量反馈 id 和就诊可执行动作刷新标记。若传入 AI 建议 id，后端校验建议属于当前 visitCase 且未被其他有效订单消费；若医生未采纳 AI 建议但手工开单，应记录 `MANUAL_OVERRIDE` 原因。拒绝建议默认生成 `activeFlag=1` 且 `currentUniqueKey` 非空的最终处理记录，不创建订单且不可再次消费；若课程允许撤销拒绝，必须调用撤销动作将原确认记录置为 `activeFlag=0`、`currentUniqueKey=NULL` 并记录 voidReason、voidedAt、voidedBy，再以新幂等号重新采纳或修改。修改、拒绝、人工覆盖原因或阻断级 warning 的 overrideReason 缺失时返回 400；重复确认同一建议且幂等号不同返回 409。

`POST /api/orders/suggestion-confirmations/{confirmationId}/void` 由原处理医生或授权管理员调用，用于撤销尚未生成有效订单的 AI 医嘱建议拒绝记录。请求字段包括 voidReason、幂等号和可选 expectedVersion；响应字段包括 confirmationId、sourceAiRecordId、suggestionItemId、orderType、adoptionStatus、activeFlag=false、currentUniqueKey=null、voidReason、voidedAt、voidedBy、可重新采纳动作和就诊可执行动作刷新标记。状态校验为原确认记录必须为 `REJECTED`、`activeFlag=1` 且 `currentUniqueKey` 非空，没有关联有效检查、检验或处置订单；已生成有效订单、已归档病案或版本冲突返回 409，其中已归档场景应走病案补充规则而不是直接撤销。重复提交同一幂等号返回既有撤销结果。

`POST /api/ai/medication-suggest` 由门诊医生在开方前调用。请求字段使用 `MedicationSuggestionRequest`，至少包括 visitCaseId、诊断或诊断假设、患者年龄性别、过敏史、既往史、检查检验结果摘要、当前已开医嘱和候选药品目录约束。响应字段使用 `MedicationSuggestionResult`，包括 aiRecordId、候选药品列表、每个候选药品的 suggestionItemId、剂量频次建议、疗程建议、禁忌提示、相互作用提示、推荐依据、风险等级、目录内外标记、降级标志和医生采纳状态。该接口只生成处方前辅助建议，不创建处方；若医生选择从建议生成草稿，调用处方创建接口并在每条处方明细传入 sourceAiRecordId、suggestionItemId、adoptionStatus、modifyReason 或 rejectReason。

`GET /api/doctor/quality/ai-adoptions` 由门诊医生调用。请求字段包括 visitCaseId、aiScene、adoptionStatus、dateFrom、dateTo 和分页。响应字段包括本人处理过的 AI 建议、采纳状态、修改原因、风险处理结果、关联处方/病历/医嘱摘要和可补充说明标志。医生只能查询本人作为接诊医生或处理人的记录。

`GET /api/doctor/quality/feedbacks` 由门诊医生调用。请求字段包括 visitCaseId、feedbackType、dateFrom、dateTo 和分页。响应字段包括与本人就诊相关的患者评价摘要、AI 修改原因、病历草稿修改痕迹和反馈创建时间；不返回其他医生或全院统计。

### 处置执行接口

`GET /api/treatment/tasks` 由处置执行人员、门诊医生或管理员按授权调用。请求字段包括 status、date、departmentId、visitCaseId。响应字段包括 taskId、treatmentOrderId、visitCaseId、患者摘要、项目摘要、支付状态、执行状态、申请医生、执行科室和可执行动作。只返回已支付且需要执行的处置任务。

`POST /api/treatment/tasks/accept` 由处置执行人员调用。请求字段包括 taskId、幂等号和 expectedVersion。响应字段包括任务状态 `ACCEPTED`、执行人员、接收时间、订单状态 `TASK_CREATED`、expectedVersion 和可执行动作。状态校验为任务待执行；重复接收同一幂等号返回既有接收结果，任务已被他人接收、已取消、已完成或 expectedVersion 变化返回 409。

`POST /api/treatment/tasks/start` 由处置执行人员调用。请求字段包括 taskId、幂等号和 expectedVersion。响应字段包括 taskId、treatmentOrderId、任务状态 `IN_PROGRESS`、订单状态 `IN_PROGRESS`、executorId、acceptedAt、startedAt、expectedVersion 和可执行动作。状态校验为任务必须处于 `ACCEPTED` 且当前操作者为接收人或具备授权；重复开始同一幂等号返回既有 startedAt，不同幂等号重复开始、任务未接收、已取消、已完成或版本变化返回 409。该接口是处置进入 `IN_PROGRESS` 的唯一显式入口。

`POST /api/treatment/execution/save` 由处置执行人员调用；教学简化模式下也可允许接诊医生调用。请求字段包括 treatmentOrderId 或 taskId、执行说明、材料使用摘要、执行时间、附件引用可选、expectedVersion 和幂等号。响应字段包括 executionRecordId、taskStatus=COMPLETED、treatmentOrderStatus=COMPLETED、executorId、startedAt、completedAt、visitStage、archiveCompletenessChanged 和可执行动作。状态校验为任务已开始执行；若任务仅 `ACCEPTED`，默认返回 409 并提示先调用开始执行。课程启用自动开始时，保存接口可在同一事务内补做开始执行并写入 startedAt，但响应必须明确 autoStarted=true。

`POST /api/treatment/cancel-or-refund` 由门诊医生、收费员或管理员按状态调用。请求字段包括 treatmentOrderId、原因、期望操作。未支付处置直接取消费用；已支付且任务未开始执行时进入退费并取消任务；已开始或已执行处置默认禁止退费，返回 409 或进入人工审核状态。

### 处方接口

`GET /api/prescription/templates` 由医生调用，返回公共、科室和个人模板列表及药品明细摘要。

`POST /api/prescription/templates/personal` 由门诊医生调用，用于新增本人个人处方模板。请求字段包括模板名称、诊断关键词、药品明细、剂量、频次、疗程、用法和备注。响应字段包括 templateId、templateNo、scope=PERSONAL、ownerDoctorId、启用状态和明细快照。后端从当前 JWT 取得 ownerDoctorId，禁止传入他人医生 id；模板明细引用药品时必须校验药品启用且可用于新处方。

`PUT /api/prescription/templates/personal/{templateId}` 由模板所有医生调用，用于编辑本人个人模板。请求字段与新增一致。状态校验为模板 scope 必须为 PERSONAL 且 ownerDoctorId 等于当前医生；公共模板和科室模板只能由管理端维护。编辑模板只影响后续套用，不回写历史处方。

`PATCH /api/prescription/templates/personal/{templateId}/enabled` 由模板所有医生调用，用于停用或重新启用本人个人模板。停用后不可新套用，历史处方仍保留 sourceTemplateId 和处方明细药品快照。

`POST /api/prescription/templates/personal/from-prescription` 由门诊医生调用，用于从本人已确认或草稿处方保存为个人模板。请求字段包括 prescriptionId、模板名称和诊断关键词可选。后端校验处方属于当前医生可访问范围，复制处方药品、剂量、频次、疗程和用法到模板明细；价格不作为模板结算真相，套用时重新读取当前药品目录并生成处方明细价格快照。

`POST /api/prescription/create` 由门诊医生调用。请求字段包括 visitCaseId、diagnosisId、模板 id 可选、sourceAiRecordId 可选、药品明细、备注、是否自动 AI 审核。每条药品明细允许携带 sourceAiRecordId、suggestionItemId、adoptionStatus、modifyReason、rejectReason 和 manualOverrideReason；若存在可用用药建议但医生手工开方，应记录 `MANUAL_OVERRIDE` 原因。响应字段包括 prescriptionId、status、itemFingerprint、aiReviewId 可选、用药建议采纳映射和自动质量反馈 id。若 sourceAiRecordId 来自用药建议，处方明细保存 AI 建议采纳状态；若医生修改建议药品或剂量，必须记录修改原因。

模板套用规则为：公共模板和科室模板只读来自管理端，个人模板只读当前医生本人；套用时校验模板启用、药品目录仍存在、药品未停用且可发药。处方明细保存药品名称、规格、单位和当前单价快照；模板中的剂量、频次、疗程和用法作为草稿默认值，医生确认前可调整。历史处方只引用来源模板 id 和药品快照，不因模板编辑、停用、药品价格调整或药品停用而变化。

`POST /api/prescription/check` 由门诊医生调用。请求字段包括 visitCaseId、prescriptionId 或草稿明细、itemFingerprint 和幂等号。响应字段包括 aiRecordId、prescriptionId 可选、itemFingerprint、风险等级、相互作用、禁忌、调整建议、人工确认状态和降级标志。后端保存审核记录时绑定当前处方和明细指纹；处方明细后续变更会使该审核记录不可用于确认。

`POST /api/prescription/confirm` 由门诊医生调用。请求字段包括 prescriptionId、aiReviewRecordId 可选、expectedPrescriptionVersion、AI 风险处理说明可选、aiBypassReason 可选、degradedAiRecordId 可选、riskHandlingResult 可选和幂等号。响应字段包括处方状态、支付记录、AI 审核状态、确认时间、质量反馈 id 和可执行动作。正常确认时必须存在当前处方明细对应的 AI 审核记录；高风险审核结果要求填写处理说明和 `riskHandlingResult`。若 AI 服务失败或课程配置允许跳过，必须传入 `aiBypassReason`；若 AI 调用已落失败记录或降级记录，必须传入 `degradedAiRecordId`；若已有可解析风险项或高风险结果，必须传入 `riskHandlingResult`。降级或跳过确认会将处方 AI 审核口径标记为 `AI_REVIEW_BYPASSED` 或 `AI_REVIEW_FAILED` 后再人工确认，并写入质量反馈。确认成功在同一事务内创建 `PaymentRecord(PRESCRIPTION, prescriptionId)`，处方状态直接返回 `PAYMENT_PENDING`；费用创建失败则确认失败并回滚，不返回 `DOCTOR_CONFIRMED`。缺失必填旁路说明、审核记录不属于当前处方、明细指纹不一致、版本冲突均返回 400 或 409。

`GET /api/prescription/list` 由医生、患者、药房人员或管理员按授权调用。请求字段支持 visitCaseId、patientId、doctorId、status、dateFrom、dateTo、riskLevel 和分页。响应字段包括处方主信息、患者和医生摘要、诊断摘要、药品明细快照摘要、AI 审核摘要、风险等级、支付记录摘要、发药记录摘要和可执行动作。患者角色自动限定本人，药房角色默认限定已支付或待发药处方。

`GET /api/prescription/detail` 由医生、患者、药房人员或管理员按授权调用。请求字段包括 prescriptionId。响应字段包括处方主信息、完整药品明细快照、诊断和检查检验摘要、AI 审核详情、风险处理说明、支付记录、发药记录、退药记录、状态流转摘要和可执行动作。患者侧详情是该能力的授权过滤视图。

### 医技端接口与 AI 初步报告

`GET /api/medical-tech/tasks` 由检查医生或检验医生调用。请求字段包括 type、status、date。响应字段包括 taskId、orderType、orderId、项目、患者摘要、支付状态、taskStatus、executorId、acceptedAt、startedAt、completedAt、AI 初步报告标记、expectedVersion 和可执行动作。只返回已支付后生成的任务；可执行动作区分 `ACCEPT_TASK`、`START_TASK`、`GENERATE_AI_REPORT`、`SAVE_RESULT` 和 `CORRECT_RESULT`。

`POST /api/medical-tech/tasks/accept` 由医技人员调用。请求字段包括 taskId、幂等号和 expectedVersion。响应字段包括任务状态、执行人员、接收时间、订单状态和 expectedVersion。状态校验为任务待执行；重复接收同一幂等号返回既有结果，任务已被他人接收或状态变化返回 409。

`POST /api/medical-tech/tasks/start` 由检查医生或检验医生调用。请求字段包括 taskId、幂等号和 expectedVersion。响应字段包括 taskId、orderType、orderId、任务状态 `IN_PROGRESS`、订单状态 `IN_PROGRESS`、executorId、acceptedAt、startedAt、expectedVersion 和可执行动作。状态校验为任务必须处于 `ACCEPTED` 且当前操作者为接收人或具备授权；重复开始同一幂等号返回既有 startedAt，不同幂等号重复开始、任务未接收、已取消、已完成或 expectedVersion 变化返回 409。该接口是医技任务进入 `IN_PROGRESS` 的唯一显式入口，AI 初步报告生成和最终结果保存不得替代它，除非启用自动开始配置并在响应中返回 autoStarted=true。

`POST /api/ai/tech-report` 由检查医生或检验医生调用。请求字段使用统一 `TechReportGenerateRequest`。响应字段使用 `TechReportGenerateResult`，包括 aiRecordId、初步报告、结构化观察、风险提示、建议复核点、解析状态、置信度、人工确认状态和降级标志。

`POST /api/medical-tech/exam-result/save` 和 `POST /api/medical-tech/lab-result/save` 由对应角色调用。请求字段包括 taskId、orderId、报告文本、结构化指标或附件引用、AI 初步报告 id 可选、expectedVersion 和幂等号。响应字段包括 resultId、结果状态、任务状态、订单状态、executorId、startedAt、completedAt、回流状态、visitOverviewRefreshRequired 和 expectedVersion。状态校验为任务已开始执行、订单执行中且未取消；taskId 与 orderId 不匹配返回 400，未接收或未开始且未启用自动接收/自动开始策略返回 409，重复提交不同幂等号返回 409。

`POST /api/medical-tech/result/correct` 由医技人员调用。请求字段包括 resultId、更正内容、更正原因。响应字段包括新 resultId、版本号、更正标记和病案补充状态。已归档病案允许追加更正，但不覆盖原结果。

`GET /api/tech/quality/ai-adoptions` 由检查医生或检验医生调用。请求字段包括 orderType、taskId、aiScene、adoptionStatus、dateFrom、dateTo 和分页。响应字段包括本人处理过的 AI 初步报告、采纳或修改状态、修改原因、最终报告摘要和关联任务摘要。

`GET /api/tech/quality/feedbacks` 由检查医生或检验医生调用。请求字段包括 taskId、visitCaseId、feedbackType、dateFrom、dateTo 和分页。响应字段包括本人相关报告反馈、AI 初步报告处理反馈和质量说明，不提供全量统计。

### 药房、收费和发票接口

`GET /api/pharmacy/dispense/list` 由药房人员调用。请求字段包括 status、dateFrom、dateTo、patientKeyword、prescriptionNo、departmentId、doctorId、stockState、分页和排序。响应字段包括 dispenseRecordId 可选、prescriptionId、prescriptionNo、visitCaseId、患者摘要、医生科室摘要、支付记录摘要、处方明细快照、库存校验结果、可发药标志、不可发药原因、发药状态、退药状态和可执行动作。药房只读取 `PrescriptionStatus=PAID`、`DISPENSING` 或已生成当前有效发药记录的处方；`PAYMENT_PENDING` 处方不进入待发药列表。对于刚支付成功且尚未发药的处方，列表返回 `dispenseRecordId=null`、派生 `dispenseStatus=PENDING`、可执行动作 `DISPENSE_CONFIRM`；确认发药时才创建 `DispenseRecord`。若处方支付成功事件重试导致重复刷新，列表按 prescriptionId 去重，不因没有发药记录而重复生成待办。

`POST /api/pharmacy/dispense/confirm` 由药房人员调用。请求字段包括 prescriptionId 或 dispenseRecordId、药师 staffId 从当前用户取得、幂等号、发药备注和可选库存校验确认标记。响应字段包括 dispenseRecordId、prescriptionStatus、dispenseStatus、库存扣减结果、缺药明细、不可发药明细、支付状态、发药时间和后续动作。状态校验为处方已支付且未发药；重复提交同一幂等号返回既有发药结果；处方已发药但幂等号不同返回 409。库存不足或药品不可发药时返回 409，并携带缺药或不可发药明细。教学范围默认不支持部分发药，任一明细不可发药则整张处方不能确认发药。

`POST /api/pharmacy/return` 由药房人员调用。请求字段包括 dispenseRecordId、退药类型、退药原因、退药明细可选和幂等号；核心教学范围默认只接受整张退药，部分退药字段只有课程开启 `PARTIAL_RETURN` 配置时才校验和生效。响应字段包括 returnRecordId、returnType、returnStatus、dispenseStatus、prescriptionStatus、库存回补结果、退款建议、refundTriggered、paymentRecordId、refundBusinessType=PRESCRIPTION、refundBusinessId=prescriptionId、refundRecordId 可选和后续动作。整张退药完成后处方和发药均转为 `RETURNED`；可选部分退药完成后处方保持 `DISPENSED`，发药记录保持 `DISPENSED` 或按页面派生展示“部分退药”，具体部分退药事实由 `PharmacyReturnRecord.returnType=PARTIAL`、`returnItemsJson` 和 `RefundRecord` 表达。未发药退药、重复整张退药、已有待处理退药或退款、同一处方存在未闭合的退药退款、已归档且禁止退药的病案返回 409。退药事实先写入 `PharmacyReturnRecord`，退款通过统一 `RefundRecord` 表达：自动模式创建 `RefundRecord` 时固定写 `paymentRecordId=处方支付记录`、`businessType=PRESCRIPTION`、`businessId=prescriptionId`、`relatedReturnRecordId=returnRecordId`；手动模式只返回同样口径的收费员处理建议。退款申请成功后 `PharmacyReturnRecord.status=REFUND_PENDING`，退款成功后整退为 `COMPLETED` 并保持处方/发药 `RETURNED`，部分退药为 `COMPLETED` 且处方/发药主状态保持已发药；退款拒绝或取消时按策略恢复为可重新申请或 `CANCELLED`，最终失败未关闭时保持阻断状态。

`GET /api/invoices` 由患者、收费员或管理员调用。请求字段包括 patientId、visitCaseId、paymentRecordId、dateFrom、dateTo 和分页。响应字段包括 invoiceId、发票号、金额、支付记录摘要、开票状态、补打次数、开票时间和可补打标志。患者只能查询本人发票。

`GET /api/invoices/{invoiceId}` 由患者、收费员或管理员调用。响应字段包括发票主信息、支付明细、业务对象摘要、补打历史和作废状态。

`POST /api/invoices/{invoiceId}/reprint` 由患者、收费员或管理员按配置调用。请求字段包括补打原因。响应字段包括 invoiceId、invoiceStatus、补打次数、补打时间和模拟打印号；成功补打只新增 `InvoiceReprintRecord` 并递增 `InvoiceRecord.reprintCount`，`invoiceStatus` 仍为 `ISSUED`。若课程裁剪补打能力，应保留该接口为 501 或返回“不支持补打，仅展示模拟发票号”的范围边界；本方案建议实现模拟补打记录。

`GET /api/admin/payments/settlement` 和 `POST /api/admin/payments/settlement` 用于日结查询和生成。失败包括日期重复日结 409。

### 管理端基础资料接口

管理端接口统一要求当前角色为管理员；只允许授权管理员新增、编辑、启停基础资料。分页列表统一请求字段包括 page、size、keyword、enabled、code、name、createdDateFrom、createdDateTo 和模块特定筛选项；统一响应字段包括 records、total、page、size。新增和编辑失败时，参数缺失或格式错误返回 400，角色不足返回 403，编码或账号唯一约束冲突返回 409，启停对象被当前新业务引用导致状态冲突返回 409。

`GET /api/admin/departments`、`GET /api/admin/departments/{id}`、`POST /api/admin/departments`、`PUT /api/admin/departments/{id}`、`PATCH /api/admin/departments/{id}/enabled` 维护科室。科室编码唯一；停用科室前校验是否存在未来排班、待接诊挂号、未完成医嘱或启用员工归属。历史挂号、病案、处方和费用保留科室名称快照，允许继续查看。

`GET /api/admin/staff`、`GET /api/admin/staff/{id}`、`POST /api/admin/staff`、`PUT /api/admin/staff/{id}`、`PATCH /api/admin/staff/{id}/enabled` 维护员工和医生。筛选字段包括 role、departmentId、doctorTitle、registrable。员工工号唯一；医生停用后不可新排班和新挂号，历史就诊保留医生姓名职称快照；存在未来有效排班时停用返回 409 或要求先停用排班。

`GET /api/admin/schedules`、`GET /api/admin/schedules/{id}`、`POST /api/admin/schedules`、`PUT /api/admin/schedules/{id}`、`PATCH /api/admin/schedules/{id}/enabled` 维护医生排班。筛选字段包括 doctorId、departmentId、dateFrom、dateTo、timeSlot、remainingOnly。医生、科室必须启用；同一医生同一日期时段唯一；已产生挂号的排班禁止删除，只允许停用未被预约的剩余号源或调整未来未预约号源。

`GET /api/admin/drugs`、`GET /api/admin/drugs/{id}`、`POST /api/admin/drugs`、`PUT /api/admin/drugs/{id}`、`PATCH /api/admin/drugs/{id}/enabled` 维护药品。筛选字段包括 drugCategory、stockState、dispensable、priceMin、priceMax。药品编码唯一；编辑价格后仅影响新处方和新费用，历史处方明细保留药品名称、规格、单位和单价快照；停用或设为不可发药后不能进入新处方，已支付待发药处方按处方明细快照展示并由药房库存规则决定是否可发药。

`GET /api/admin/examination-items`、`GET /api/admin/examination-items/{id}`、`POST /api/admin/examination-items`、`PUT /api/admin/examination-items/{id}`、`PATCH /api/admin/examination-items/{id}/enabled` 维护检查项目。筛选字段包括 executeDepartmentId、priceMin、priceMax。项目编码唯一；价格变更只影响新检查费用，历史订单保留项目名称和价格快照；停用后不可新开单，历史结果仍可归档。

`GET /api/admin/lab-test-items`、`GET /api/admin/lab-test-items/{id}`、`POST /api/admin/lab-test-items`、`PUT /api/admin/lab-test-items/{id}`、`PATCH /api/admin/lab-test-items/{id}/enabled` 维护检验项目。规则与检查项目一致，额外可筛选 specimenType。

`GET /api/admin/treatment-items`、`GET /api/admin/treatment-items/{id}`、`POST /api/admin/treatment-items`、`PUT /api/admin/treatment-items/{id}`、`PATCH /api/admin/treatment-items/{id}/enabled` 维护处置项目。筛选字段包括 executeDepartmentId、requiresExecution、priceMin、priceMax。价格快照写入处置订单和费用记录；停用后不可新申请，历史处置记录可查。

`GET /api/admin/prescription-templates`、`GET /api/admin/prescription-templates/{id}`、`POST /api/admin/prescription-templates`、`PUT /api/admin/prescription-templates/{id}`、`PATCH /api/admin/prescription-templates/{id}/enabled` 维护公共和科室处方模板。筛选字段包括 scope、departmentId、ownerDoctorId、enabled、diagnosisKeyword。模板编码或同范围模板名称唯一；模板明细引用启用药品；模板停用后不可新套用，历史处方保留来源模板 id 和药品快照。

`GET /api/admin/knowledge-entries`、`GET /api/admin/knowledge-entries/{id}`、`POST /api/admin/knowledge-entries`、`PUT /api/admin/knowledge-entries/{id}`、`PATCH /api/admin/knowledge-entries/{id}/enabled` 维护知识库条目。筛选字段包括 category、tag、source、version、enabled。条目编码和版本组合唯一；停用只影响新 RAG 检索，历史 AI 调用保留 knowledgeBaseVersion、retrievedEntryRefsJson 和 ragContextSnapshotRef。

`GET /api/admin/accounts`、`GET /api/admin/accounts/{id}`、`POST /api/admin/accounts`、`PUT /api/admin/accounts/{id}`、`PATCH /api/admin/accounts/{id}/enabled`、`PUT /api/admin/accounts/{id}/roles` 维护账号和角色。用户名和手机号唯一；角色枚举包括 PATIENT、OUTPATIENT_DOCTOR、EXAM_DOCTOR、LAB_DOCTOR、PHARMACIST、ADMIN、CASHIER、TREATMENT_OPERATOR；停用账号后新 token 不可签发，既有请求返回 403。修改角色不删除历史业务记录，只影响后续授权。

### 管理端 DTO 附录

管理端新增和编辑 DTO 只覆盖教学平台编码前的最小字段，不引入审批流、导入导出、真实医院主数据治理或生产级权限矩阵。所有 create 响应至少返回 id、code 或 no、enabled、createdAt；所有 update 响应至少返回 id、updatedAt、enabled 和当前展示摘要；所有启停响应返回 id、enabled、不可新业务引用的影响说明。

科室：`DepartmentCreateRequest` 包括 code、name、type、location、sortOrder、enabled。`DepartmentUpdateRequest` 允许修改 name、type、location、sortOrder、enabled，不允许修改 code；若科室已有员工、未来排班、待接诊挂号、未完成医嘱或历史业务引用，type 变更返回 409 或要求先解除新业务引用，历史挂号、处方、费用和病案继续使用科室快照。新增和编辑响应至少返回 id、code、name、type、enabled、updatedAt 和启停影响说明。

员工和账号：`StaffCreateRequest` 包括 staffNo、name、roleType、departmentId、title、specialty、registrable、phone 可选、createAccount 标志、username 可选、initialPassword 可选、roles。`StaffUpdateRequest` 允许修改 name、departmentId、title、specialty、registrable、phone、enabled，不允许修改 staffNo；若 createAccount=false，账号需通过账号接口单独维护。`AccountCreateRequest` 包括 username、phone 可选、profileType、patientId 或 staffId 可选、initialPassword、roles、defaultRole、enabled；`AccountUpdateRequest` 不允许改 username，角色绑定通过 `/roles` 覆盖为新的角色集合。

排班：`ScheduleCreateRequest` 包括 doctorId、departmentId、scheduleDate、timeSlot、totalQuota、fee、enabled。`ScheduleUpdateRequest` 允许修改未来排班的 timeSlot、totalQuota、fee、enabled；已产生挂号时不得把 totalQuota 调低到已预约数以下，remainingQuota 由系统按 totalQuota 与已预约数重算，不允许前端直接传 remainingQuota。

药品、检查、检验和处置项目：`DrugCreateRequest` 包括 code、name、specification、dosageForm、unit、unitPrice、stockQty、dispensable、contraindicationSummary、enabled；编辑不允许改 code，价格和库存只影响新业务或后续发药校验。`ExaminationItemCreateRequest`、`LabTestItemCreateRequest`、`TreatmentItemCreateRequest` 均包括 code、name、executeDepartmentId、price、description 或 referenceRangeText、appropriatenessTags、lowValueWarning、enabled；检验额外包含 specimenType，处置额外包含 requiresExecution；编辑不允许改 code，价格变更只影响新费用。

处方模板：`PrescriptionTemplateCreateRequest` 包括 templateNo 可选、name、scope、departmentId 可选、ownerDoctorId 可选、diagnosisKeywords、enabled、items。items 至少包含 drugId、dosage、frequency、duration、quantity、usageText。管理端只允许创建 PUBLIC 或 DEPARTMENT 模板；PERSONAL 模板走医生端接口。`PrescriptionTemplateUpdateRequest` 不允许修改 scope 和 ownerDoctorId，替换明细时整体覆盖当前模板明细，不影响历史处方。

知识库条目：`KnowledgeEntryCreateRequest` 包括 entryNo、title、category、content、tags、source、versionNo、reviewStatus、effectiveAt、enabled。`KnowledgeEntryUpdateRequest` 对同一 entryNo 默认创建新 versionNo 记录；仅当条目仍为 DRAFT 且未参与 AI 检索时允许原地修改内容。停用只影响新 RAG 检索，历史 AI 调用仍读取快照。

### 质量反馈接口

`POST /api/quality/patient-feedback` 由患者调用。请求字段包括 visitCaseId、评分、反馈类型、commentText 和匿名标记可选。响应字段包括 feedbackId、commentText、可编辑截止时间和统计刷新标记。患者只能评价本人已接诊或已完成就诊；同一就诊同一反馈类型默认只允许一条可编辑记录，重复提交返回 409 或按配置覆盖草稿。

`POST /api/quality/ai-adoption` 由医生、医技人员或药房人员在处理 AI 建议后调用，也可由应用服务自动生成。请求字段包括 aiRecordId、visitCaseId、关联对象类型、关联对象 id、采纳状态、modifyReason、riskHandlingResult 和 commentText 可选。响应字段包括 feedbackId、采纳状态和统计刷新标记。采纳状态包括 ACCEPTED、MODIFIED、REJECTED、IGNORED、FAILED_FALLBACK；自动生成记录标记 autoGenerated=true，人工补充原因后转为可审计反馈。

`GET /api/admin/quality/feedbacks` 由管理员调用。请求字段包括 feedbackType、visitCaseId、patientId、staffId、aiScene、adoptionStatus、dateFrom、dateTo、autoGenerated 和分页。响应字段包括反馈主信息、角色、关联对象摘要、评分、采纳状态、commentText、modifyReason、riskHandlingResult、是否自动生成、可编辑性和创建时间。该接口是管理端全量列表入口，不给患者、医生或医技端复用；患者、医生、医技端必须走各自 `/api/quality/patient-feedbacks`、`/api/doctor/quality/*`、`/api/tech/quality/*` 授权入口。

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

`MedicationSuggestionResult` 包含 aiRecordId、候选药品列表、每个候选药品的 suggestionItemId、推荐剂量、频次、疗程、用法说明、适用依据、禁忌和相互作用提示、风险等级、目录内外标记、替代药建议、需医生确认项、原始文本、解析状态、降级原因和医生采纳状态。若 AI 服务失败，返回空候选列表、degraded=true 和可手动开方提示；若候选药品不在目录中，只能作为文本建议展示，不能直接生成处方明细。

`MedicalRecordGenerateRequest` 包含 visitCaseId、预问诊、初诊、检查检验结果、处置记录、诊断、处方、发药和医生补充说明。`MedicalRecordDraft` 包含主诉、现病史、既往史、体格检查、辅助检查、处置摘要、诊断、处理意见、处方摘要、随访建议、原始文本、解析状态、医生编辑状态和确认状态。

AI 降级结果统一包含 `degraded=true`、可展示提示、可手动继续标志、失败原因分类和 aiRecordId。所有 AI 请求都写入 `AiInteractionRecord`，并通过 `scene` 与业务对象关联；启用 RAG 时同步保存 knowledgeBaseVersion、retrievedEntryRefsJson 和 ragContextSnapshotRef，前端默认只展示摘要和引用数量，管理端可查看检索依据。人工确认角色由场景决定：分诊为患者，诊断和处方为门诊医生，医技报告为检查医生或检验医生，病历为门诊医生。

## 前端结构设计

路由树建议以角色工作台组织：`/login`、`/workspace-select`、`/patient/register`、`/patient/home`、`/patient/triage`、`/patient/doctors`、`/patient/registrations`、`/patient/payments`、`/patient/refunds`、`/patient/treatments`、`/patient/prescriptions`、`/patient/invoices`、`/patient/records`、`/patient/quality`；`/doctor/queue`、`/doctor/visit/:visitCaseId`、`/doctor/prescription/:visitCaseId`、`/doctor/medical-record/:visitCaseId`、`/doctor/cases`、`/doctor/templates`、`/doctor/quality`；`/tech/tasks`、`/tech/result/:taskId`、`/tech/quality`；`/treatment/tasks`；`/pharmacy/dispense`；`/cashier/refunds`、`/cashier/settlement`；`/admin/departments`、`/admin/staff`、`/admin/catalogs`、`/admin/templates`、`/admin/knowledge`、`/admin/settlement`、`/admin/quality`。

Pinia store 包括 `authStore`、`patientStore`、`registrationStore`、`visitStore`、`orderStore`、`treatmentStore`、`paymentStore`、`refundStore`、`prescriptionStore`、`medicalRecordStore`、`caseArchiveStore`、`invoiceStore`、`aiStore`、`catalogStore`、`qualityStore` 和 `notificationStore`。Store 不作为业务真相，只缓存当前页面数据、loading、错误、分页和最近一次 AI 调用状态；刷新后通过 API 恢复。

API client 模块按后端分组：`authApi`、`patientApi`、`doctorApi`、`registrationApi`、`triageApi`、`consultationApi`、`visitApi`、`orderApi`、`treatmentApi`、`paymentApi`、`refundApi`、`invoiceApi`、`medicalTechApi`、`prescriptionApi`、`pharmacyApi`、`medicalRecordApi`、`caseArchiveApi`、`adminCatalogApi`、`aiApi`、`qualityApi`。Axios 拦截器自动携带 JWT，401 清理登录并跳转，403 展示无权限，409 展示状态已变化并触发刷新。

`authStore` 保存 token、accountId、profileId、roles、activeRole、patientId、staffId、departmentId、expiresAt 和 workspaceEntry。应用启动时先调用 `/api/auth/me`；多角色账号跳转 `/workspace-select` 并调用 `/api/auth/switch-role`；账号停用、token 过期或角色失效时清空状态。

角色守卫规则为患者只能访问 `/patient`，门诊医生访问 `/doctor`，检查医生和检验医生访问 `/tech`，处置执行人员访问 `/treatment` 或授权的医生端处置页，药房人员访问 `/pharmacy`，收费员访问 `/cashier`，管理员访问 `/admin`。多角色账号可在登录后选择工作台。后端仍必须二次校验角色。

关键页面到接口映射如下：患者 AI 分诊页调用 `/api/triage/consult` 和医生列表；挂号页调用医生列表、详情和挂号创建；患者费用页调用费用列表和支付；患者退款页调用 `/api/refunds` 和退款详情；患者质量反馈页调用 `/api/quality/patient-feedback` 和 `/api/quality/patient-feedbacks`；患者处置记录页调用 `/api/patient/treatments`；患者发票页调用 `/api/invoices`、详情和补打；患者就诊记录页调用 `/api/patient/visit-records` 和 `/api/visit/{visitCaseId}/overview`；医生队列页调用队列、叫号和接诊；医生就诊工作台调用就诊概览、可执行动作、初诊保存、AI 辅助、医嘱创建、结果列表和诊断确认；医生处方页调用模板、个人模板新增/编辑/停用/从处方保存、处方列表、详情、创建、AI 审核和确认；医生质量页调用 `/api/doctor/quality/ai-adoptions` 和 `/api/doctor/quality/feedbacks`；医技任务页调用任务列表、接收、开始执行、AI 初步报告和结果保存，按钮顺序按 `PENDING -> ACCEPTED -> IN_PROGRESS -> COMPLETED` 展示；医技质量页调用 `/api/tech/quality/ai-adoptions` 和 `/api/tech/quality/feedbacks`；处置任务页调用处置任务、接收、开始执行、执行保存和退款申请，接收按钮不展示为执行中，开始执行成功后才展示 startedAt 和执行记录入口；药房页调用待发药、发药和退药；收费员退款页调用退款查询、确认和处理，详情页展示来自 `refund_operation_logs` 的状态流转、失败重试历史和阶段幂等摘要；病案归档页调用就诊概览、病案详情、完整性检查、归档和补充；管理员质量页只调用 `/api/admin/quality/*` 全量统计与列表；AI 调用页面统一展示 loading、失败降级、空状态、人工确认和重试。

长流程恢复规则为：页面进入时以 `visitCaseId` 拉取就诊概览、子流程状态和可执行动作；若用户刷新、切换设备或 AI 调用失败，页面根据后端状态恢复按钮可用性。空状态只显示当前无任务或无记录。AI loading 超时后允许取消等待并手动继续。

## 管理端和数据治理规则

所有基础资料必须有编码、名称、启停状态、创建更新时间和操作者。编码用于接口和导入导出，名称用于展示。编码创建后不建议修改；若必须修改，需要保留历史业务快照。

药品、检查项目、检验项目、处置项目都有价格，费用生成时写入价格快照。基础资料价格变更不影响已生成费用和历史处方。停用对象不允许新业务选择，但历史挂号、医嘱、处方、病历和病案仍可查看。

医生归属科室决定挂号、队列和医生端数据范围。处方模板范围分为公共、科室和个人；公共模板可由管理端维护，个人模板由医生维护。模板停用后不可新套用，历史处方保留来源模板引用和药品快照。

药品库存可采用模拟库存。若启用库存校验，发药时扣减，退药时按配置回补；若关闭库存校验，药房端仍展示模拟库存状态和可发药标志。不可发药药品不允许进入新处方。

知识库条目启停影响新 AI RAG 检索，不影响历史 AI 调用记录。Prompt 版本、知识库版本、检索条目引用和 RAG 上下文快照应记录到 `AiInteractionRecord`，便于答辩说明。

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
| registrations | id, registrationNo, patientId, doctorId, departmentId, scheduleId, visitCaseId, status, feeSnapshot, paymentRecordId, paymentStatus, refundRecordId, expireAt, preConsultationSessionId, triageResultId | Long, String, BigDecimal, LocalDateTime | bigint, varchar, decimal, datetime | registrationNo/patient/doctor/department/status/feeSnapshot 必填 | registrationNo 唯一；status 为 CREATED/PAYMENT_PENDING/WAITING/CALLED/CONSULTING/CANCELLED/REFUND_PENDING/REFUNDED/FINISHED；paymentRecordId 唯一可空 | 多对一 patient、staff、department、schedule/payment/refund；支付成功后一对一 visitCase；保存医生科室患者快照；索引 patientId,doctorId,status,paymentStatus |
| queue_tickets | id, registrationId, visitCaseId, patientId, doctorId, departmentId, queueDate, queueNo, status, calledAt, passedAt, passedCount, startedAt, finishedAt | Long, LocalDate, Integer, LocalDateTime | bigint, date, int, varchar, datetime | registrationId/visitCaseId/doctorId/departmentId/queueDate/queueNo/status 必填 | queueDate+doctorId+queueNo 唯一；registrationId 唯一；status 为 WAITING/CALLED/PASSED/CONSULTING/FINISHED；passedCount >= 0 | 多对一 registration/visit/doctor/department；过号后 queue_tickets.status=PASSED 且 registrations.status=WAITING；doctorId 和 departmentId 是挂号时队列快照；应用服务在事务内按 queueDate+doctorId 查询最大 queueNo 并依赖唯一约束防并发重复；索引 queueDate,doctorId,status,passedCount |
| visit_cases | id, visitNo, registrationId, patientId, doctorId, departmentId, stage, archiveStatus, diagnosisText, lastActivityAt | Long, String, LocalDateTime | bigint, varchar, text, datetime | visitNo/patient/doctor/stage 必填 | visitNo 唯一；stage/archiveStatus 使用枚举 | 一对一 registration；一对多订单、处方、病历、AI 记录；索引 patientId,doctorId,stage,lastActivityAt |
| initial_consultation_records | id, recordNo, visitCaseId, patientId, doctorId, chiefComplaint, presentIllnessSummary, physicalExam, preliminaryAssessment, doctorNote, status, versionNo, correctedFromId, savedAt | Long, String, Integer, LocalDateTime | bigint, varchar, text, int, datetime | recordNo/visitCaseId/patientId/doctorId/status/versionNo 必填 | recordNo 唯一；visitCaseId+versionNo 唯一；status 为 ACTIVE/CORRECTED/VOIDED | 多对一 visit/patient/doctor；最新 ACTIVE 记录供 AI、诊断、病历和概览读取；归档后更正通过 correctedFromId 和 case_archive_supplements；索引 visitCaseId,doctorId,status |
| diagnosis_records | id, diagnosisNo, visitCaseId, patientId, doctorId, diagnosisText, diagnosisCode, diagnosisName, basisSummary, sourceAiRecordId, status, confirmedBy, confirmedAt, versionNo, correctedFromId, voidReason | Long, String, Integer, LocalDateTime | bigint, varchar, text, int, datetime | diagnosisNo/visitCaseId/patientId/doctorId/diagnosisText/status/versionNo 必填 | diagnosisNo 唯一；visitCaseId+versionNo 唯一；status 为 DRAFT/CONFIRMED/CORRECTED/VOIDED | 多对一 visit/patient/doctor/aiRecord；最新 CONFIRMED 诊断驱动处方、病历和归档；索引 visitCaseId,status,confirmedAt |
| examination_items | id, code, name, executeDepartmentId, price, description, appropriatenessTagsJson, lowValueWarning, enabled | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, json, text, tinyint | code/name/price 必填 | code 唯一 | 被 examination_orders 引用；订单保存 itemNameSnapshot/priceSnapshot；合理性策略读取 tags/warning；索引 enabled,executeDepartmentId |
| lab_test_items | id, code, name, specimenType, executeDepartmentId, price, referenceRangeText, appropriatenessTagsJson, lowValueWarning, enabled | Long, String, BigDecimal | bigint, varchar, text, json, decimal | code/name/price 必填 | code 唯一 | 被 lab_test_orders 引用；订单保存快照；合理性策略读取 tags/warning；索引 enabled,specimenType |
| treatment_items | id, code, name, executeDepartmentId, price, requiresExecution, appropriatenessTagsJson, lowValueWarning, enabled | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, json, tinyint | code/name/price 必填 | code 唯一 | 被 treatment_orders 引用；订单保存快照；合理性策略读取 tags/warning；索引 enabled,requiresExecution |
| examination_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, purpose, status, paymentRecordId, appropriatenessWarning, overrideReason | Long, String, BigDecimal | bigint, varchar, decimal, text | orderNo/visit/item/status 必填 | orderNo 唯一；status 使用 ClinicalOrderStatus | 多对一 visit/patient/doctor/item/payment；支付成功后直接进入 TASK_CREATED 并创建 medical_tech_tasks.PENDING，PAID 不作为检查订单持久终态；保存合理性 warning 和覆盖原因；索引 visitCaseId,status,paymentRecordId |
| lab_test_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, specimenTypeSnapshot, purpose, status, paymentRecordId, appropriatenessWarning, overrideReason | Long, String, BigDecimal | bigint, varchar, decimal, text | orderNo/visit/item/status 必填 | orderNo 唯一；status 使用 ClinicalOrderStatus | 与 examination_orders 同规则；支付成功后直接进入 TASK_CREATED 并创建 medical_tech_tasks.PENDING；索引 visitCaseId,status |
| treatment_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, status, paymentRecordId, executionRequired, appropriatenessWarning, overrideReason | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, tinyint, text | orderNo/visit/item/status/executionRequired 必填 | orderNo 唯一；status 使用 ClinicalOrderStatus | executionRequired=true 时支付成功后进入 TASK_CREATED 并创建 treatment_execution_tasks.PENDING；executionRequired=false 时支付成功后直接 COMPLETED 或按课程配置短暂停留 PAID；保存合理性 warning；索引 visitCaseId,status |
| ai_order_suggestion_confirmations | id, confirmationNo, sourceAiRecordId, suggestionItemId, visitCaseId, patientId, doctorId, orderType, orderId, suggestedItemSnapshot, finalItemId, finalItemSnapshot, adoptionStatus, modifyReason, rejectReason, manualOverrideReason, clinicalPurpose, appropriatenessWarning, overrideReason, qualityFeedbackId, idempotencyKey, activeFlag, currentUniqueKey, voidReason, voidedAt, voidedBy, confirmedAt | Long, String, Boolean, LocalDateTime | bigint, varchar, text, tinyint, datetime | confirmationNo/sourceAiRecordId/visitCaseId/orderType/adoptionStatus/idempotencyKey/activeFlag 必填；当前有效记录 currentUniqueKey 必填；activeFlag=false 且为撤销拒绝时 voidReason/voidedAt/voidedBy 必填 | confirmationNo 唯一；uk_ai_order_confirm_current(sourceAiRecordId,suggestionItemId,orderType,currentUniqueKey)；idempotencyKey 唯一；adoptionStatus 使用 OrderSuggestionAdoptionStatus | currentUniqueKey 对有效记录固定写 ACTIVE，对无效历史写 NULL，允许同一建议保留多条撤销历史；关联 AI 记录和正式检查/检验/处置订单；REJECTED 默认 activeFlag=1 且 currentUniqueKey 非空，不可再次消费；撤销拒绝只能作用于未生成有效订单的 REJECTED 记录，先写 voidReason/voidedAt/voidedBy 并置 activeFlag=0、currentUniqueKey=NULL，再生成新确认记录；索引 visitCaseId,doctorId,adoptionStatus,orderType |
| treatment_execution_tasks | id, taskNo, treatmentOrderId, visitCaseId, patientId, executeDepartmentId, executorId, status, acceptedAt, startedAt, completedAt, acceptIdempotencyKey, startIdempotencyKey, completeIdempotencyKey, activeFlag, currentUniqueKey | Long, String, Boolean, LocalDateTime | bigint, varchar, datetime, tinyint | taskNo/treatmentOrderId/visitCaseId/status/activeFlag 必填；当前有效任务 currentUniqueKey 必填；status=ACCEPTED/IN_PROGRESS/COMPLETED 时 acceptedAt 必填；status=IN_PROGRESS/COMPLETED 时 startedAt 必填 | taskNo 唯一；uk_treatment_task_current(treatmentOrderId,currentUniqueKey)；acceptIdempotencyKey/startIdempotencyKey/completeIdempotencyKey 分别唯一可空；status 为 PENDING/ACCEPTED/IN_PROGRESS/COMPLETED/CANCELLED | 仅 executionRequired=true 的处置支付成功后创建，初始 PENDING 且订单为 TASK_CREATED；接收后任务为 ACCEPTED 且订单仍为 TASK_CREATED，开始执行后任务和订单进入 IN_PROGRESS；currentUniqueKey 对有效任务固定写 ACTIVE，取消或作废时置 NULL 释放约束并允许保留多条历史任务；多对一 treatment_order/patient/department/executor；索引 status,executeDepartmentId,executorId,startedAt |
| treatment_execution_records | id, recordNo, treatmentOrderId, taskId, visitCaseId, patientId, executorId, executedAt, executionNote, materialSummary, attachmentRef, status | Long, String, LocalDateTime | bigint, varchar, datetime, text | recordNo/treatmentOrderId/visitCaseId/executorId/status 必填 | recordNo 唯一；treatmentOrderId 可按核心范围唯一；status 为 SAVED/AMENDED/CANCELLED | 多对一 treatment_order/task；完成后回写订单状态；归档后补充通过 case_archive_supplements；索引 visitCaseId,executorId,status |
| medical_tech_tasks | id, taskNo, orderType, orderId, visitCaseId, patientId, executeDepartmentId, executorId, status, acceptedAt, startedAt, completedAt, acceptIdempotencyKey, startIdempotencyKey, resultIdempotencyKey, activeFlag, currentUniqueKey | Long, String, Boolean, LocalDateTime | bigint, varchar, datetime, tinyint | taskNo/orderType/orderId/status/activeFlag 必填；当前有效任务 currentUniqueKey 必填；status=ACCEPTED/IN_PROGRESS/COMPLETED 时 acceptedAt 必填；status=IN_PROGRESS/COMPLETED 时 startedAt 必填 | taskNo 唯一；uk_medtech_task_current(orderType,orderId,currentUniqueKey)；acceptIdempotencyKey/startIdempotencyKey/resultIdempotencyKey 分别唯一可空；status 为 PENDING/ACCEPTED/IN_PROGRESS/COMPLETED/CANCELLED | 由检查/检验订单支付后创建，初始 PENDING 且原订单为 TASK_CREATED；接收后任务为 ACCEPTED 且订单仍为 TASK_CREATED，开始执行后任务和订单进入 IN_PROGRESS；取消时 activeFlag=0、currentUniqueKey=NULL；结果保存必须绑定 taskId 且默认要求任务已开始；索引 orderType,status,executeDepartmentId,executorId,startedAt |
| examination_results | id, taskId, orderId, visitCaseId, aiRecordId, reportText, attachmentRef, conclusion, status, versionNo, correctedFromId, reporterId, completedAt, idempotencyKey | Long, String, Integer, LocalDateTime | bigint, text, varchar, int, datetime | taskId/orderId/reportText/status/versionNo 必填 | orderId+versionNo 唯一；idempotencyKey 唯一可空 | 多对一 medical_tech_task/examination_order；taskId+orderId 必须匹配；更正通过 correctedFromId 链接；索引 visitCaseId,status,taskId |
| lab_test_results | id, taskId, orderId, visitCaseId, aiRecordId, reportText, indicatorJson, conclusion, status, versionNo, correctedFromId, reporterId, completedAt, idempotencyKey | Long, String, Integer, LocalDateTime | bigint, text, json, varchar, int, datetime | taskId/orderId/status/versionNo 必填 | orderId+versionNo 唯一；idempotencyKey 唯一可空 | 与 examination_results 同规则；索引 visitCaseId,status,taskId |
| drug_items | id, code, name, specification, dosageForm, unit, unitPrice, stockQty, dispensable, contraindicationSummary, enabled | Long, String, BigDecimal, Integer, Boolean | bigint, varchar, decimal, int, tinyint, text | code/name/spec/unitPrice 必填 | code 唯一；stockQty >= 0 | 被 prescription_items 引用；处方明细保存完整药品快照；索引 enabled,dispensable,stockQty |
| prescription_templates | id, templateNo, name, scope, departmentId, ownerDoctorId, enabled, diagnosisKeywords, sourcePrescriptionId | Long, String, Boolean | bigint, varchar, tinyint, text | templateNo/name/scope 必填 | templateNo 唯一；scope 为 PUBLIC/DEPARTMENT/PERSONAL；PERSONAL 必须有 ownerDoctorId；PUBLIC 不允许 ownerDoctorId | 一对多 template_items；公共/科室模板由管理端维护，个人模板由本人医生端维护；同 ownerDoctorId+name 可唯一；索引 scope,departmentId,ownerDoctorId,enabled |
| prescription_template_items | id, templateId, drugId, drugCodeSnapshot, drugNameSnapshot, specificationSnapshot, dosage, frequency, duration, quantity, usageText | Long, String, BigDecimal | bigint, varchar, decimal, text | templateId/drugId/quantity 必填 | templateId+drugId+usageText 可建普通索引 | 多对一 template、drug；保存药品展示快照但不保存价格结算真相；套用时重新读取当前目录和价格 |
| prescriptions | id, prescriptionNo, visitCaseId, patientId, doctorId, diagnosisText, sourceTemplateId, sourceAiRecordId, aiReviewRecordId, aiReviewStatus, aiBypassReason, degradedAiRecordId, riskHandlingResult, itemFingerprint, status, paymentRecordId, confirmedAt, confirmedBy, paidAt | Long, String, LocalDateTime | bigint, varchar, text, datetime | prescriptionNo/visit/patient/doctor/status/itemFingerprint 必填；AI 降级或跳过确认时 aiBypassReason 必填；已落失败或降级 AI 记录时 degradedAiRecordId 必填；高风险或存在可解析风险项时 riskHandlingResult 必填 | prescriptionNo 唯一；status 使用 PrescriptionStatus，不包含前端可停留的 DOCTOR_CONFIRMED；aiReviewStatus 为 PENDING/PASSED/RISK/FAILED/BYPASSED | 一对多 prescription_items；确认时校验 aiReviewRecordId 与 itemFingerprint，并在同一事务创建 PaymentRecord(PRESCRIPTION) 后进入 PAYMENT_PENDING；处方支付成功后由支付服务推进为 PAID 并写 paidAt，不预创建 dispense_records；降级或跳过确认写入质量反馈；索引 visitCaseId,status,paymentRecordId,aiReviewRecordId,degradedAiRecordId |
| prescription_items | id, prescriptionId, drugId, drugCodeSnapshot, drugNameSnapshot, specificationSnapshot, unitSnapshot, unitPriceSnapshot, quantity, dosage, frequency, duration, usageText, sourceAiRecordId, suggestionItemId, adoptionStatus, modifyReason, rejectReason | Long, String, BigDecimal | bigint, varchar, decimal, text | prescriptionId/drugNameSnapshot/unitPriceSnapshot/quantity 必填 | 无唯一约束，允许同药不同用法；adoptionStatus 可空 | 多对一 prescription；保存历史快照和用药建议来源；索引 prescriptionId,drugId,sourceAiRecordId,suggestionItemId |
| payment_records | id, paymentNo, patientId, visitCaseId, businessType, businessId, businessSummary, amount, paidAmount, refundedAmount, status, payMethod, paidAt, invoiceId, idempotencyKey, activeFlag, currentUniqueKey | Long, String, BigDecimal, Boolean, LocalDateTime | bigint, varchar, decimal, tinyint, datetime | paymentNo/patient/business/amount/status/activeFlag 必填；当前有效费用 currentUniqueKey 必填 | paymentNo 唯一；uk_payment_business_current(businessType,businessId,currentUniqueKey)；idempotencyKey 唯一可空；refundedAmount <= paidAmount | currentUniqueKey 对待支付、已支付、退款中等当前有效费用写 ACTIVE，对已取消或被业务更正替换的历史费用写 NULL；业务类型为统一 PaymentBusinessType，覆盖 REGISTRATION/EXAMINATION/LAB_TEST/TREATMENT/PRESCRIPTION，不单设 RETURN；处方退药退款引用原 PaymentRecord(PRESCRIPTION,prescriptionId)；取消费用时 activeFlag=0、currentUniqueKey=NULL；索引 patientId,visitCaseId,status,businessType |
| refund_records | id, refundNo, paymentRecordId, patientId, visitCaseId, businessType, businessId, businessSummary, relatedReturnRecordId, refundAmount, reason, status, partialRefund, applicantId, confirmerId, cashierId, failedReason, closedFlag, closedAt, closeReason, closedBy, applyIdempotencyKey, appliedAt, processedAt | Long, String, BigDecimal, Boolean, LocalDateTime | bigint, varchar, decimal, tinyint, text, datetime | refundNo/paymentRecordId/business/refundAmount/status/applyIdempotencyKey/closedFlag 必填；退药退款 relatedReturnRecordId 必填 | refundNo 唯一；applyIdempotencyKey 唯一；status 使用 RefundStatus；refundAmount > 0；FAILED_FINAL 可人工关闭，closedFlag=true 时 closedAt/closeReason/closedBy 必填 | 多对一 payment/patient/visit；退药退款关联 pharmacy_return_records；businessType/businessId 必须等于原 payment_records.businessType/businessId，退药退款固定为 PRESCRIPTION/prescriptionId 并通过 relatedReturnRecordId 指向退药事实；主表 failedReason 仅保存最近失败原因，多次失败历史由 refund_operation_logs 承载；归档接受 SUCCEEDED/REJECTED/CANCELLED 或 FAILED_FINAL+closedFlag=true；索引 paymentRecordId,status,closedFlag,businessType,visitCaseId,relatedReturnRecordId |
| refund_operation_logs | id, refundRecordId, operationType, idempotencyKey, operatorId, requestSnapshotJson, resultStatus, failedReason, operationRemark, createdAt | Long, String, LocalDateTime | bigint, varchar, json, text, datetime | refundRecordId/operationType/idempotencyKey/resultStatus/operatorId/createdAt 必填 | uk_refund_operation_idempotent(refundRecordId,operationType,idempotencyKey) 唯一；operationType 为 APPLY/CONFIRM/PROCESS/CANCEL/CLOSE_FINAL_FAILURE；resultStatus 使用 RefundStatus 或操作结果枚举 | 多对一 refund_records；记录申请、确认、处理、失败重试、取消和关闭最终失败历史；详情接口的状态流转、失败记录和幂等号摘要均来自本表；索引 refundRecordId,operationType,resultStatus,createdAt |
| invoice_records | id, invoiceNo, patientId, paymentRecordId, amount, status, reprintCount, issuedAt | Long, String, BigDecimal, Integer | bigint, varchar, decimal, int, datetime | invoiceNo/payment/amount/status/reprintCount 必填 | invoiceNo 唯一；paymentRecordId 唯一；status 为 ISSUED/VOIDED | 一对一 payment；补打不改变 status，补打次数和历史在 reprintCount 与 invoice_reprint_records；索引 patientId,status |
| invoice_reprint_records | id, invoiceId, reprintNo, reason, operatorId, reprintedAt, simulatedPrintNo | Long, String, LocalDateTime | bigint, varchar, text, datetime | invoiceId/reprintNo/operatorId 必填 | invoiceId+reprintNo 唯一；simulatedPrintNo 唯一可空 | 多对一 invoice；创建时递增 invoice_records.reprintCount；索引 operatorId,reprintedAt |
| settlement_records | id, settlementNo, settlementDate, operatorId, totalAmount, refundAmount, paymentCount, refundCount, status, generatedAt | Long, LocalDate, BigDecimal, Integer, LocalDateTime | bigint, date, decimal, int, varchar, datetime | settlementNo/date/operator/status 必填 | settlementNo 唯一；settlementDate+operatorId 唯一；status 为 GENERATED/CONFIRMED/CANCELLED | 汇总 payment_records 和 refund_records；不驱动医疗状态；索引 settlementDate,status |
| dispense_records | id, dispenseNo, prescriptionId, visitCaseId, patientId, pharmacistId, status, dispensedAt, stockResultJson, idempotencyKey, activeFlag, currentUniqueKey | Long, String, Boolean, LocalDateTime | bigint, varchar, datetime, json, tinyint | dispenseNo/prescription/status/activeFlag 必填；当前有效发药 currentUniqueKey 必填 | dispenseNo 唯一；uk_dispense_prescription_current(prescriptionId,currentUniqueKey)；idempotencyKey 唯一可空 | currentUniqueKey 对当前有效发药写 ACTIVE，对取消或被更正替换的历史发药写 NULL，允许保留多条历史无效发药；支付成功后不预创建本表记录，药房列表对 PAID 处方派生 PENDING；退药事实在 pharmacy_return_records；索引 status,pharmacistId |
| pharmacy_return_records | id, returnNo, dispenseRecordId, prescriptionId, visitCaseId, patientId, returnType, returnReason, returnItemsJson, stockRestoreJson, refundRecordId, status, idempotencyKey, activeFlag, currentUniqueKey, returnedAt | Long, String, Boolean, LocalDateTime | bigint, varchar, json, datetime, tinyint | returnNo/dispenseRecordId/prescriptionId/returnType/status/activeFlag 必填；当前有效退药 currentUniqueKey 必填；returnType=PARTIAL 时 returnItemsJson 必填 | returnNo 唯一；idempotencyKey 唯一可空；uk_return_prescription_current(prescriptionId,currentUniqueKey)；status 为 REQUESTED/REFUND_PENDING/COMPLETED/CANCELLED；refundRecordId 唯一可空 | returnType 为 FULL/PARTIAL；核心默认只启用 FULL，PARTIAL 仅课程配置开启；currentUniqueKey 对当前有效退药写 ACTIVE，对取消退药或被更正替换的历史退药写 NULL；整张退药默认只允许一个当前有效退药，部分退药允许多次已完成历史但同一处方不得存在多个待处理退药；refundRecordId 指向 refund_records，退款记录必须以 businessType=PRESCRIPTION、businessId=prescriptionId 回指原处方支付；索引 visitCaseId,status,refundRecordId |
| medical_record_drafts | id, draftNo, visitCaseId, patientId, doctorId, aiRecordId, structuredDraftJson, rawText, parseStatus, editStatus, confirmationStatus, confirmedMedicalRecordId | Long, String | bigint, varchar, json, text | draftNo/visitCaseId/patientId/doctorId/parseStatus/editStatus/confirmationStatus 必填 | draftNo 唯一；parseStatus/editStatus/confirmationStatus 使用枚举 | 多对一 visit/patient/doctor/aiRecord；一对一可关联 medical_records；索引 visitCaseId,doctorId,confirmationStatus |
| medical_records | id, visitCaseId, patientId, doctorId, draftId, chiefComplaint, presentIllness, pastHistory, examSummary, treatmentSummary, diagnosis, treatmentAdvice, status, confirmedAt | Long, String, LocalDateTime | bigint, text, varchar, datetime | visitCaseId/patient/doctor/status 必填 | visitCaseId 唯一；status 使用 MedicalRecordStatus | 一对一 visit；保存 AI 草稿引用；归档后修改用修订记录扩展 |
| case_archives | id, visitCaseId, status, completenessFlag, missingItemsJson, summaryJson, archivedBy, archivedAt, supplementFlag | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, json, datetime | visitCaseId/status 必填 | visitCaseId 唯一 | 一对一 visit；索引 status,supplementFlag |
| case_archive_supplements | id, supplementNo, archiveId, visitCaseId, sourceType, relatedType, relatedId, reason, summary, operatorId, supplementedAt | Long, String, LocalDateTime | bigint, varchar, text, datetime | supplementNo/visitCaseId/sourceType/relatedType/relatedId 必填 | supplementNo 唯一；sourceType 为 RESULT_CORRECTION/REFUND/RETURN/MEDICAL_RECORD_AMENDMENT/INVOICE_NOTE/OTHER | 多对一 case_archive/visit；关联对象通过 relatedType+relatedId；索引 visitCaseId,sourceType,supplementedAt |
| ai_interaction_records | id, aiNo, scene, visitCaseId, patientId, businessType, businessId, requestSummary, responseSummary, rawResponseRef, promptVersion, modelName, knowledgeBaseVersion, retrievedEntryRefsJson, ragContextSnapshotRef, callStatus, parseStatus, riskLevel, confidence, confirmationStatus, itemFingerprint | Long, String, BigDecimal | bigint, varchar, text, json, decimal | aiNo/scene/callStatus 必填 | aiNo 唯一；scene/risk/confirmation 使用枚举 | 多对一 visit/patient 可空；关联业务对象使用 businessType+businessId；RAG 字段解释历史依据；处方审核用 itemFingerprint；索引 scene,visitCaseId,patientId,confirmationStatus |
| knowledge_entries | id, entryNo, title, category, content, tagsJson, source, versionNo, enabled, reviewStatus, effectiveAt | Long, String, Integer, Boolean, LocalDateTime | bigint, varchar, text, json, int, tinyint, datetime | entryNo/title/category/content/versionNo 必填 | entryNo+versionNo 唯一；reviewStatus 为 DRAFT/REVIEWED/RETIRED | 被 RAG 检索读取；历史 AI 调用保存知识库版本或引用快照；索引 category,enabled,reviewStatus |
| quality_feedback_records | id, feedbackNo, visitCaseId, patientId, staffId, feedbackType, relatedType, relatedId, aiScene, aiRecordId, score, adoptionStatus, commentText, modifyReason, riskHandlingResult, autoGenerated, editableUntil | Long, String, Integer, Boolean, LocalDateTime | bigint, varchar, int, tinyint, datetime, text | feedbackNo/feedbackType 必填 | feedbackNo 唯一；feedbackType/adoptionStatus 使用枚举 | 患者评价使用 commentText；AI 修改使用 modifyReason；处方风险使用 riskHandlingResult；多对一 visit/patient/staff/aiRecord 可空；索引 feedbackType,aiScene,adoptionStatus,autoGenerated |

关系持有方规则为：一对多关系由多的一侧持有外键，例如 `PrescriptionItem.prescriptionId`、`RoleAssignment.accountId`、`MedicalTechTask.orderId`；一对一业务关系也由后创建或更具体的一侧持有外键，例如 `VisitCase.registrationId`、`MedicalRecord.visitCaseId`、`CaseArchive.visitCaseId`。基础资料不做物理删除，只启停；业务表原则上不物理删除，取消、撤回、退费、退药和更正都以状态或版本记录表达。保存历史快照的对象包括挂号中的医生科室患者摘要、医嘱项目名称和价格、处方药品名称规格单位单价、支付业务摘要、病案归档摘要和 AI 请求响应摘要。

MySQL 当前有效唯一约束统一采用“有效记录写非空键、历史无效记录写 NULL”的可落库方案，避免直接使用 `(businessKey..., activeFlag)` 组合唯一。原因是 MySQL 唯一索引会约束所有非 NULL 组合，若历史记录都写 `activeFlag=0`，同一业务键下第二条历史无效记录会被唯一索引阻塞。推荐教学实现保留 `activeFlag` 作为业务可读状态，同时增加 `currentUniqueKey` 或等价生成列：当前有效记录固定写 `ACTIVE`，取消、作废、撤回、费用取消、发药更正、退药取消或被新记录替换时写 `NULL`；唯一索引建立在业务键加 `currentUniqueKey` 上，例如 `uk_ai_order_confirm_current(source_ai_record_id, suggestion_item_id, order_type, current_unique_key)`、`uk_treatment_task_current(treatment_order_id,current_unique_key)`、`uk_medtech_task_current(order_type,order_id,current_unique_key)`、`uk_payment_business_current(business_type,business_id,current_unique_key)`、`uk_dispense_prescription_current(prescription_id,current_unique_key)`、`uk_return_prescription_current(prescription_id,current_unique_key)`。若不想持久化业务字段，可使用 MySQL 生成列表达同一规则，例如 `current_unique_key = case when active_flag = 1 then 'ACTIVE' else null end`，或按状态集合生成；应用服务仍必须使用状态条件更新、乐观锁和幂等号作为并发兜底。

## 边界与异常流程矩阵

挂号取消：待支付挂号取消时恢复号源、取消费用记录并释放预问诊预绑定；已支付未接诊挂号取消时进入统一退款流程，退款成功后恢复号源、取消候诊票并将挂号标记为 `REFUNDED`；已叫号未接诊需要医生或收费员权限；已接诊禁止患者自助取消。已接诊挂号取消返回 409。

医生叫号患者未到：允许将候诊票从已叫号转为过号，医生可继续叫下一位；过号后挂号状态固定回到 `WAITING`，候诊票保持 `PASSED` 并累计 passedCount。过号票不参与默认普通叫号候选，医生从过号分组显式重叫。禁止将未到记录直接归档为完成。

医生队列并发：同医生同日只允许一个当前叫号或当前接诊票。叫号、重叫和接诊使用医生维度状态条件更新，并可通过当前票唯一索引、应用级短事务锁或数据库条件更新保证并发下只有一个请求成功；失败请求返回 409，前端刷新队列并展示状态已变化提示。

初诊和诊断版本冲突：初诊保存和诊断确认都携带当前版本。版本不一致返回 409 并要求前端刷新就诊概览；重复提交同一幂等号返回既有记录。归档后更正初诊或诊断不覆盖原版本，必须创建新版本并写入归档后补充。

AI 医嘱建议确认冲突：同一 `sourceAiRecordId + suggestionItemId + orderType + currentUniqueKey=ACTIVE` 只能被一个当前有效确认记录消费；历史无效确认记录的 `currentUniqueKey` 必须为 NULL，不参与唯一约束。医生拒绝建议时只写确认记录和质量反馈，不创建订单；拒绝记录默认 `activeFlag=1`、`currentUniqueKey=ACTIVE`，作为该建议最终处理结果，后续不得再次消费。若教学配置允许撤销拒绝，必须走更正动作：原确认记录写入 voidReason、voidedAt、voidedBy，并置 `activeFlag=0`、`currentUniqueKey=NULL`，再用新幂等号生成新的采纳或修改确认记录。医生修改建议时创建正式订单并保存原建议与最终项目快照；手工开单但存在可用建议时记录 `MANUAL_OVERRIDE`，否则按普通手工订单处理。取消由该确认生成的订单时，若业务允许释放建议再次处理，应将确认记录置为 `activeFlag=0`、`currentUniqueKey=NULL`；若保留拒绝或采纳事实，则不得再次转有效订单，具体口径由 `OrderStatePolicy` 固化。

医嘱撤回：未支付检查、检验、处置允许医生撤回并取消费用；检查/检验支付成功后以 `TASK_CREATED` 和 `MedicalTechTask.PENDING` 表达待执行，处置需要执行时以 `TASK_CREATED` 和 `TreatmentExecutionTask.PENDING` 表达待执行，不再用 `PAID` 筛选待执行任务；已支付但任务未接收或仅已接收未开始、以及无需执行但尚未完成的医嘱创建统一 `RefundRecord`，订单进入退款中。退款成功后订单取消或标记已退费，未开始任务同步取消；退款失败时保留订单锁定状态并提示收费员重试或人工关闭。执行中和已完成禁止普通撤回，只允许结果更正、补充或按配置申请退款审核。前端根据订单状态和任务状态显示撤回、开始执行或申请退款。

处置执行冲突：已取消、退费中、已退费或已完成处置不能被接收、开始或再次执行；接收任务只允许 `PENDING -> ACCEPTED`，开始执行只允许 `ACCEPTED -> IN_PROGRESS`，保存执行记录只允许 `IN_PROGRESS -> COMPLETED`。保存执行记录时订单版本变化返回 409 并要求刷新 `VisitOverview`。同一处置订单只能有一个 `currentUniqueKey=ACTIVE` 的执行任务，取消或作废的历史任务必须把 `currentUniqueKey` 置为 NULL，允许多条历史无效任务保留。重复接收、开始或完成使用各自幂等号返回原结果；不同幂等号重复推进同一阶段返回 409。

医技执行与结果提交冲突：接收任务只允许 `PENDING -> ACCEPTED`，开始执行只允许 `ACCEPTED -> IN_PROGRESS`，AI 初步报告生成不改变任务状态。结果保存必须绑定 taskId 和 orderId，默认只允许 `IN_PROGRESS -> COMPLETED`；任务未接收、未开始、已完成、已取消、orderId 不匹配或 expectedVersion 变化时返回 409。重复开始或结果保存同一幂等号返回原结果，不同幂等号对同一任务再次开始或再次保存返回 409；结果更正必须走更正接口生成新版本。

处方支付成功入药房：处方确认后只进入 `PAYMENT_PENDING`。`POST /api/payment/pay` 对 `PaymentRecord(PRESCRIPTION,prescriptionId)` 支付成功时，唯一状态推进是把处方置为 `PAID` 并刷新 `VisitCaseStage=PHARMACY_PENDING`、`VisitOverview`、患者处方/支付视图和药房列表刷新标记；不得在支付事务中预创建 `DispenseRecord(PENDING)`。药房待发药列表以 `PrescriptionStatus=PAID` 为待办来源，发药确认时创建当前有效发药记录。支付回调重复到达时，若处方已为 `PAID`、`DISPENSING` 或 `DISPENSED`，按幂等返回当前状态；若支付已成功但处方仍为 `PAYMENT_PENDING`，恢复任务必须补做 `PAID` 推进。

已支付未执行退款：`RefundApplicationService` 校验原支付已成功、退款金额不超过可退余额、业务对象允许退款，写入 `RefundRecord` 和 `RefundOperationLog(APPLY)`，并把支付汇总状态转为退款中或部分退款。退款记录的 `businessType/businessId` 必须等于原支付记录，业务类型只使用 `REGISTRATION/EXAMINATION/LAB_TEST/TREATMENT/PRESCRIPTION`，不新增退药专属类型。退款完成后订单进入 `REFUNDED` 或 `CANCELLED`；医技任务或处置任务如已创建但未开始则置为 `CANCELLED` 并释放当前有效唯一键，已 `IN_PROGRESS` 或已完成的任务不能走普通未执行退款。重复提交同一申请幂等号返回原退款结果，换新幂等号但业务对象已有待处理退款时返回 409；确认、处理、关闭等后续阶段以 `refund_operation_logs` 的阶段幂等约束返回原结果或判定冲突。

结果更正：最终结果已提交后允许有权限医技人员创建更正版本，医生端展示最新结果并保留更正标记；已归档病案增加补充标记。禁止直接覆盖原结果。

处方 AI 审核失败：默认确认前必须有当前明细指纹对应的 AI 审核记录。AI 服务失败或课程配置允许跳过时，医生可手动确认，但必须提供 `aiBypassReason`；若 AI 调用已落失败记录或降级记录，必须提供 `degradedAiRecordId`；若已有可解析风险项或高风险结果，必须提供 `riskHandlingResult`。处方 AI 审核口径标记为 `AI_REVIEW_FAILED` 或 `AI_REVIEW_BYPASSED`，并写入质量反馈；确认事务仍必须创建处方费用并让处方进入 `PAYMENT_PENDING`。处方明细变更后旧审核失效，确认旧审核返回 409。

退药：已发药处方允许药房发起退药，先写入 `PharmacyReturnRecord`，记录退药类型、原因、退药明细和库存回补结果，再按配置自动创建 `RefundRecord` 或返回收费员处理建议；未发药处方不能退药，只能撤回或取消发药。退药退款复用原处方支付：`paymentRecordId` 指向 `PaymentRecord(PRESCRIPTION,prescriptionId)`，`businessType=PRESCRIPTION`，`businessId=prescriptionId`，`relatedReturnRecordId` 必填。核心教学范围默认只支持整张退药，整退完成后处方和发药状态均为 `RETURNED`，`PharmacyReturnRecord.status` 随退款进入 `REFUND_PENDING` 并在退款成功后进入 `COMPLETED`；部分退药只在启用部分退药配置时允许，处方不新增部分退药主状态，发药记录也不持久化 `PARTIALLY_RETURNED`，页面展示由 `PharmacyReturnRecord.returnType=PARTIAL`、`returnItemsJson` 和关联退款状态派生。未发药退药、重复整张退药、同一处方存在待处理退药或未闭合退药退款、部分退药超出剩余可退数量或金额时返回 409；多次部分退药只允许在前一次退药和退款闭合后发起。

退款失败：可重试失败保留 `FAILED_RETRYABLE` 和最近失败原因，收费员可用新的 PROCESS 幂等号再次处理；每次失败尝试都追加 `RefundOperationLog(PROCESS)`，不得覆盖历史失败记录。最终失败进入 `FAILED_FINAL` 后必须由收费员或管理员选择关闭、重新申请或转线下处理。人工关闭通过退款处理接口写入 closedFlag、closedAt、closeReason、closedBy，并追加 `RefundOperationLog(CLOSE_FINAL_FAILURE)`；未关闭的 `FAILED_FINAL` 退款阻断病案归档，`FAILED_FINAL && closedFlag=true` 且业务状态可解释时可作为终态纳入归档摘要。

病案归档冲突：完整性检查通过后若任何子流程状态变化，归档接口返回 409 并要求重新检查。缺少正式病历、未完成处置执行、未发药处方、待确认结果、待处理退款、未闭合退药或未登记的归档后补充时不能归档。

归档后追加结果：不回退 `VisitCase` 主阶段，创建结果更正或补充记录，`CaseArchive` 标记有归档后补充。前端病案详情展示补充提示。

多角色越权：当前激活角色不匹配接口要求返回 403；账号具备角色但未切换到该角色时也返回 403 或引导切换。token 过期返回 401。

AI 调用超时：写入失败或超时的 `AiInteractionRecord`，返回降级结构，前端停止 loading 并允许手动继续。AI 失败不阻断挂号、开单、开方、医技结果保存或病历手动保存。

基础资料停用：停用药品、项目、科室、医生不可用于新业务；历史记录仍可查看。使用停用项目创建订单返回 409。

## 错误处理与并发设计

错误分类包括参数校验错误、认证授权错误、资源不存在、业务状态冲突、并发冲突、AI 服务错误、持久化错误和系统未知错误。参数错误返回 400，认证 401，授权 403，不存在 404，状态冲突 409，外部不可用可 503 或业务降级 200。全局异常处理器统一包装错误码、消息、traceId 和可重试标志。

并发控制重点在号源扣减、队列叫号、同医生队列序号生成、重复支付、退款多阶段操作、医技接收/开始/结果提交、处置接收/开始/执行保存、处方确认、发药、退药和归档。建议使用乐观锁 `version`、唯一约束、状态条件更新和幂等业务编号。候诊票通过 `queueDate + doctorId + queueNo` 唯一约束兜底；执行类任务通过 expectedVersion、状态条件更新和接收/开始/完成阶段幂等号兜底；退款申请通过 `RefundRecord.applyIdempotencyKey` 和同业务对象待处理退款冲突校验兜底，确认、处理、取消和关闭通过 `refund_operation_logs` 的 `refundRecordId + operationType + idempotencyKey` 唯一约束兜底；应用服务在事务内检查当前状态并更新，更新行数为 0 时返回 409。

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

统一退款模型独立于支付模型，是为了让挂号、检查、检验、处置、处方和退药共享一套可审计状态机，并支持部分退款、失败重试、收费员处理和病案归档阻断判断。`PaymentRecord` 保持原支付和汇总状态，`RefundRecord` 表达每次退款主事实，`RefundOperationLog` 表达申请、确认、处理、失败重试、取消和关闭的操作历史，避免多个业务模块各自实现不一致的退费字段，也避免单个退款主表字段覆盖多次失败原因或多阶段幂等结果。

医生个人处方模板使用与管理端模板相同的模板表、不同的授权入口，是为了复用模板套用能力，同时清晰区分维护权限：医生只能维护本人 `PERSONAL` 模板，管理员维护 `PUBLIC` 和 `DEPARTMENT` 模板。模板不是价格或药品可用性的历史真相，套用时必须重新校验目录，处方保存时再写入处方明细快照。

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

## 修订说明（v5）

| 审查意见 | 修改措施 |
|---------|---------|
| 多处已进入接口和流程的核心对象缺少落表设计，字段级 ER 仍不能直接指导编码。 | 在核心抽象和字段表中补充或收敛 `TreatmentExecutionTask`、`TreatmentExecutionRecord`、`MedicalRecordDraft`、`CaseArchiveSupplement`、`KnowledgeEntry`、`SettlementRecord`、`PharmacyReturnRecord`、`InvoiceReprintRecord` 等对象的落表边界、主键、外键、状态枚举、唯一约束、关键索引、历史快照和接口映射；明确 `TreatmentExecutionTask` 不再停留为可选读模型。 |
| 退款 / 退费能力在流程上被反复引用，但缺少统一接口和数据模型，无法支撑检查、检验、处置、处方和退药闭环。 | 新增 `RefundRecord`、`RefundStatus`、`RefundApplicationService`、退款 API、退款状态机、部分退款配置、退款幂等号、失败重试、收费员确认处理、与 `PaymentRecord`、业务订单、`DispenseRecord`、`PharmacyReturnRecord` 和病案归档的联动规则。 |
| 医生个人处方模板维护缺少医生端写接口，无法满足坐诊管理中的模板维护和复用场景。 | 新增医生端个人模板新增、编辑、启停、从处方保存为个人模板接口，明确医生只能维护本人 `PERSONAL` 模板，公共和科室模板由管理员维护；补充模板套用时药品启停校验、历史处方引用保护、剂量频次和价格快照规则。 |
| 候诊票字段设计存在约束矛盾，数据库唯一约束无法按表定义实现。 | 修正 `queue_tickets` 字段，增加 `doctorId`、`departmentId`、`patientId` 快照字段，建立 `queueDate + doctorId + queueNo` 唯一约束，并说明应用服务事务生成序号和数据库唯一约束共同防并发重复。 |
| 质量反馈接口存在权限表述和路径边界不一致，医生 / 患者查询入口无法直接实现。 | 拆分患者、医生、医技和管理员质量反馈入口：患者使用 `/api/quality/patient-feedback*`，医生使用 `/api/doctor/quality/*`，医技使用 `/api/tech/quality/*`，管理员保留 `/api/admin/quality/*` 全量列表与统计；同步补充前端路由和页面到接口映射。 |
| 门诊初诊记录和诊断确认缺少独立领域对象与落表设计，坐诊核心链路无法直接编码。 | 新增 `InitialConsultationRecord`、`DiagnosisRecord` 的核心抽象、接口请求响应、版本冲突、重复确认、归档后更正规则、下游读取规则和 `initial_consultation_records`、`diagnosis_records` 字段表；明确处方、病历生成、就诊概览读取最新有效诊断记录。 |
| AI 医嘱建议到正式检查、检验、处置申请之间缺少可实现的确认契约。 | 新增 `AiOrderSuggestionConfirmation`、`OrderSuggestionAdoptionStatus`、AI 建议明细确认规则和字段表；细化 AI 辅助诊断响应中的 `suggestionItemId`，以及三类医嘱创建 DTO 中的 `sourceAiRecordId`、建议项、原建议快照、最终项目、采纳状态、修改/拒绝/人工覆盖原因、临床目的、幂等号、订单映射、费用记录和质量反馈写入规则。 |
| 医生队列、叫号和接诊接口仍停留在接口名罗列，坐诊主入口无法直接编码。 | 细化 `GET /api/doctor/queue`、叫号、过号、重叫、接诊接口的请求字段、响应字段、幂等号、状态条件、错误返回、`RegistrationStatus`、`QueueTicketStatus`、`VisitCaseStage` 同步关系、同医生当前票并发控制和前端刷新提示。 |

## 修订说明（v6）

| 审查意见 | 修改措施 |
|---------|---------|
| 挂号费支付闭环没有落到实体、状态和接口。 | 明确默认 `RegistrationFeePolicy=PAID_GATE`，挂号创建只生成待支付挂号和 `PaymentRecord(REGISTRATION)`，支付成功后才创建 `QueueTicket` 和 `VisitCase`；补充 `RegistrationStatus`、挂号 payment 字段、列表/详情待支付恢复字段、取消退费和号源恢复规则。 |
| 医技任务生命周期不足，结果保存可能绕过接收和状态推进。 | 新增 `MedicalTechTaskStatus`、taskId 绑定保存契约、executorId/acceptedAt/completedAt、expectedVersion/幂等号、任务与订单同步规则，并更新医技任务、检查结果和检验结果字段表。 |
| 处方确认前 AI 审核策略存在绕过路径。 | 将处方确认收敛为必须校验当前处方明细指纹对应的 AI 审核记录；AI 失败或允许跳过时必须保存 `aiBypassReason`、`degradedAiRecordId` 或 `riskHandlingResult`，并写入质量反馈。 |
| 条件唯一约束无法按 MySQL 字段表直接落库。 | 为 AI 建议确认、处置任务、医技任务、支付记录、发药记录和退药记录补充 activeFlag 与组合唯一索引方案，并说明可替代的 MySQL 生成列方案及释放唯一约束时机。 |
| 用药建议到处方草稿采纳闭环不足。 | 为 `MedicationSuggestionResult` 增加候选药品级 `suggestionItemId`，处方创建和处方明细增加 `sourceAiRecordId`、`suggestionItemId`、采纳状态、修改或拒绝原因，自动写入质量反馈。 |
| 质量反馈患者文本说明缺少持久化字段。 | 将患者评价文本统一命名为 `commentText`，同步患者反馈接口、AI 采纳反馈接口、管理端反馈列表和 `quality_feedback_records` 字段表；区分 `commentText`、`modifyReason` 与 `riskHandlingResult` 的适用场景。 |
| AI 调用记录无法支撑 RAG 知识库追溯。 | 在 `AiInteractionRecord` 和字段表中补充 `knowledgeBaseVersion`、`retrievedEntryRefsJson`、`ragContextSnapshotRef`，明确知识库停用或版本变化后历史 AI 调用通过快照解释当时依据。 |
| 演示合理性和过度医疗约束未转化为设计规则。 | 新增 `OrderAppropriatenessPolicy`，在检查/检验/处置基础资料中加入适用标签和低价值提示；AI 建议和人工开单均返回 warning，阻断级 warning 需要医生填写 `overrideReason` 并写入确认记录或质量反馈。 |

## 修订说明（v7）

| 审查意见 | 修改措施 |
|---------|---------|
| 处方确认后的状态口径不一致，无法判断是否同事务创建处方费用。 | 将 `DOCTOR_CONFIRMED` 收敛为 confirmedAt、confirmedBy 或领域事件审计，不再作为 `PrescriptionStatus` 的前端可停留状态；明确 `POST /api/prescription/confirm` 成功时同事务创建 `PaymentRecord(PRESCRIPTION, prescriptionId)` 并让处方进入 `PAYMENT_PENDING`，费用创建失败则整体回滚；同步处方列表、详情、药房待发药和字段表口径。 |
| 过号后候诊票状态与挂号状态同步规则不够可实现。 | 明确过号后 `QueueTicketStatus=PASSED`、`RegistrationStatus=WAITING`，过号展示、重叫优先级和队列分组由 `QueueTicketStatus=PASSED`、passedCount、passedAt 表达；默认普通叫号只选 `WAITING` 票，过号票由医生显式重叫；同步过号接口和字段表。 |
| 退款 `FAILED_FINAL` 且已人工关闭缺少字段承载。 | 在 `RefundRecord` 和 `refund_records` 增加 closedFlag、closedAt、closeReason、closedBy，明确 `FAILED_FINAL` 不等于已关闭；退款处理接口支持关闭最终失败，归档只接受 `FAILED_FINAL && closedFlag=true`，未关闭最终失败继续阻断归档。 |
| AI 医嘱建议拒绝后唯一约束和更正规则仍需明确。 | 明确拒绝记录默认 `activeFlag=1` 且为最终处理结果，不创建订单且不可再次消费；若允许撤销拒绝，必须先作废原确认记录并置 `activeFlag=0`，再生成新确认记录，同时记录 voidReason 和 voidedAt。 |
| 管理端新增/编辑 DTO 偏粗。 | 新增“管理端 DTO 附录”，只补员工/账号、排班、药品、检查项目、检验项目、处置项目、处方模板和知识库条目的 create/update 最小字段、不可修改字段、启停影响和响应口径，不引入审批、导入导出或生产级权限矩阵。 |

## 修订说明（v8）

| 审查意见 | 修改措施 |
|---------|---------|
| AI 医嘱建议“撤销拒绝并重新采纳”缺少可调用接口契约。 | 新增 `POST /api/orders/suggestion-confirmations/{confirmationId}/void`，明确请求字段 voidReason、幂等号和可选 expectedVersion，响应返回 activeFlag=false、voidedAt、voidedBy 和可重新采纳动作；限定原处理医生或授权管理员操作，只能撤销未生成有效订单的 REJECTED 记录，已有关联订单、已归档或版本冲突返回 409；同步 `AiOrderSuggestionConfirmation` 和字段表中的 voidedBy。 |
| 退款最终失败人工关闭的角色口径在状态规则和处理接口之间不一致。 | 将 `POST /api/refunds/{refundId}/process` 调用角色统一为收费员或管理员，说明普通模拟退款处理限定收费员或具备收费处理授权的管理员，关闭最终失败允许收费员或管理员执行，保持 `RefundStatus` 和异常矩阵中的人工关闭口径一致。 |
| AI 处方审核降级或跳过确认时必填字段口径不一致。 | 统一状态规则、处方确认接口、字段表和异常矩阵：降级或跳过确认时 `aiBypassReason` 必填；AI 调用已落失败或降级记录时 `degradedAiRecordId` 必填；存在可解析风险项或高风险结果时 `riskHandlingResult` 必填，并写入质量反馈。 |
| 管理端 DTO 附录遗漏科室新增和编辑 DTO。 | 在管理端 DTO 附录补充 `DepartmentCreateRequest` 与 `DepartmentUpdateRequest`，明确 code 创建后不可修改，type 在已有员工、未来排班、待接诊挂号、未完成医嘱或历史业务引用时受限，响应至少返回 id、code、name、type、enabled、updatedAt 和启停影响说明。 |

## 修订说明（v9）

| 审查意见 | 修改措施 |
|---------|---------|
| `activeFlag` 组合唯一索引会同时约束历史无效记录，导致同一业务键下多条 `activeFlag=0` 历史记录无法落库。 | 将当前有效唯一约束统一改为 `currentUniqueKey` 或等价 MySQL 生成列方案：有效记录写 `ACTIVE`，无效历史写 `NULL`，唯一索引建立在业务键加 `currentUniqueKey` 上；同步修正 AI 建议确认、处置任务、医技任务、支付记录、发药记录和退药记录字段表、索引示例、释放唯一约束时机、AI 建议撤销接口响应和异常矩阵。 |

## 修订说明（v10）

| 审查意见 | 修改措施 |
|---------|---------|
| 检查/检验/处置订单支付成功后的订单状态口径不统一。 | 统一检查和检验支付成功后直接创建 `MedicalTechTask.PENDING` 并将订单推进到 `TASK_CREATED`；处置按 `requiresExecution` 分流，需要执行时创建 `TreatmentExecutionTask.PENDING` 并进入 `TASK_CREATED`，无需执行时直接完成或按课程配置短暂停留 `PAID`；同步支付服务、字段表、撤回退款规则和病案归档条件。 |
| 退药/部分退药状态在处方、发药和退药记录之间不闭合。 | 收敛核心教学范围为整张退药；移除持久化 `PARTIALLY_RETURNED` 发药状态口径，整退完成后处方和发药均为 `RETURNED`；可选部分退药只由 `PharmacyReturnRecord.returnType=PARTIAL`、`returnItemsJson`、退药状态和关联 `RefundRecord` 表达，处方不新增部分退药主状态。 |
| 核心字段表存在字段名与必填约束不一致，影响直接生成 JPA/DDL。 | 修正 `medical_record_drafts` 必填列为 `parseStatus/editStatus/confirmationStatus` 等真实字段；修正 `prescription_items` 必填列为 `drugNameSnapshot/unitPriceSnapshot`；同步检查相关字段表的关键字段、必填列、枚举和约束表述。 |
| 发票补打状态与“只增加补打次数”的行为描述存在轻微冲突。 | 将 `InvoiceStatus` 收敛为 `ISSUED/VOIDED`，补打不改变发票主状态；补打历史完全由 `InvoiceRecord.reprintCount` 和 `InvoiceReprintRecord` 承载，列表“已补打”仅作为派生展示。 |

## 修订说明（v11）

| 审查意见 | 修改措施 |
|---------|---------|
| 处方支付成功后的处方状态与药房待发药入口缺少明确联动规则。 | 明确处方确认后只进入 `PAYMENT_PENDING`，处方支付成功由 `PaymentApplicationService` 将 `PrescriptionStatus` 唯一推进到 `PAID`，刷新 `VisitCaseStage=PHARMACY_PENDING`、`VisitOverview`、患者视图和药房列表刷新标记；支付成功不预创建 `DispenseRecord(PENDING)`，药房待发药列表按 `PrescriptionStatus=PAID` 派生待发药入口，确认发药时才创建发药记录；同步支付接口响应、药房列表、字段表、异常矩阵和幂等恢复规则。 |
| 退药退款的业务类型口径不足，`RefundRecord` 与 `PaymentRecord` 字段表无法直接指导实现。 | 将支付和退款业务类型统一为 `PaymentBusinessType`，退药退款不新增独立 `RETURN` 类型，固定使用原处方支付 `businessType=PRESCRIPTION`、`businessId=prescriptionId`、`paymentRecordId=原处方支付记录`，并要求 `relatedReturnRecordId` 指向本次 `PharmacyReturnRecord`；补充字段表、退款申请接口、药房退药接口、待处理退款冲突校验、部分退药多次申请约束、`PharmacyReturnRecord.status` 回写和归档闭合规则。 |

## 修订说明（v12）

| 审查意见 | 修改措施 |
|---------|---------|
| 医技任务和处置执行任务均保留 `IN_PROGRESS`，但缺少明确开始执行入口、触发条件、时间字段和并发口径。 | 保留 `IN_PROGRESS` 并补齐显式开始执行契约：状态机统一为 `PENDING -> ACCEPTED -> IN_PROGRESS -> COMPLETED`，接收不再进入执行中，AI 初步报告不触发执行中；新增 `POST /api/medical-tech/tasks/start` 和 `POST /api/treatment/tasks/start`，明确请求字段、响应字段、前置状态、幂等和 409 冲突；处置任务字段表新增 `startedAt` 以及 accept/start/complete 阶段幂等号，医技任务字段表同步拆分阶段幂等；同步更新应用服务、接口、前端按钮语义、异常矩阵、归档阻断和并发设计。 |
| 退款多阶段幂等与失败重试记录缺少持久化承载，单一 `idempotencyKey` 和 `failedReason` 无法支撑申请、确认、处理、关闭和详情失败记录。 | 将 `RefundRecord.idempotencyKey` 收敛为 `applyIdempotencyKey`，主表只保存退款主事实和最近失败原因；新增 `RefundOperationLog`/`refund_operation_logs`，按 APPLY、CONFIRM、PROCESS、CANCEL、CLOSE_FINAL_FAILURE 记录 operationType、阶段幂等号、操作者、请求快照、结果状态、失败原因和创建时间；退款申请、确认、处理、关闭接口均返回 operationLogId 并按阶段幂等唯一约束查询原结果；退款详情的状态流转、失败记录和幂等号摘要改为来自操作日志；同步更新 `RefundApplicationService`、退款状态机、字段表、异常矩阵、归档判定和并发控制。 |
