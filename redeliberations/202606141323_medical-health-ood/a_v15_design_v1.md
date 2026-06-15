# 东软智慧云脑诊疗平台架构级 OOD 设计方案（v15）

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

应用服务层负责用例编排，聚合多个领域对象和 Repository，在事务边界内完成状态变更。核心服务包括 `AuthApplicationService`、`RegistrationApplicationService`、`ConsultationApplicationService`、`VisitOverviewApplicationService`、`OrderApplicationService`、`TreatmentApplicationService`、`PaymentApplicationService`、`RefundApplicationService`、`MedicalTechApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`、`MedicalRecordApplicationService`、`CaseArchiveApplicationService`、`AiApplicationService`、`AdminCatalogApplicationService` 和 `QualityFeedbackApplicationService`。

领域层负责实体、值对象、枚举、领域服务和状态机规则。核心领域服务包括 `AuthPolicy`、`VisitLifecyclePolicy`、`RegistrationPolicy`、`OrderStatePolicy`、`TreatmentExecutionPolicy`、`PaymentPolicy`、`RefundPolicy`、`PrescriptionPolicy`、`DispensePolicy`、`CaseArchivePolicy`、`AiResultPolicy` 和 `CatalogAvailabilityPolicy`。

基础设施层负责 Spring Data JPA Repository、MySQL 落表、AI HTTP Client、模拟 AI Client、RAG 检索适配、JWT 工具、文件或对象存储引用、系统配置和日志。

### 业务模块边界

身份权限模块负责统一登录、JWT、账号状态、角色集合、当前激活角色和当前操作者上下文。患者、门诊医生、检查医生、检验医生、药房人员、管理员和可选收费员共用账号模型，角色决定端侧路由和后端授权。

基础资料模块负责科室、员工、药品、检查项目、检验项目、处置项目、处方模板、知识库条目、排班和模拟库存。它向挂号、分诊、坐诊、处方、医技、收费和药房提供可用目录校验。

预问诊与分诊模块负责挂号前患者症状采集、AI 分诊、推荐科室医生和预问诊摘要。它可以独立于 `VisitCase` 存在；默认挂号费支付门禁下，预问诊在挂号待支付阶段只预绑定到 `Registration`，挂号费支付成功并创建 `VisitCase` 后才冻结并绑定到就诊。

挂号候诊模块负责医生时段选择、挂号创建、取消、候诊票、医生叫号和接诊。默认启用挂号费支付门禁时，挂号创建只生成待支付 `Registration` 和挂号费 `PaymentRecord`，不创建 `VisitCase`、不生成候诊票、不进入医生队列；挂号费支付成功后才创建 `VisitCase`、冻结预问诊绑定并生成候诊票。免挂号费配置下才允许挂号创建事务直接创建 `VisitCase` 并进入候诊。

门诊坐诊模块负责医生工作台的叫号、初诊、AI 辅助、检查检验处置确认、结果查看、诊断确认、处方入口、病案查看和病历生成入口。它通过就诊概览读模型恢复长流程页面。

医技模块负责检查任务、检验任务、执行、AI 初步报告、最终结果、结果更正和回流。检查与检验分表建模，任务视图统一。

处置模块负责非药品类门诊治疗或护理项目的申请、收费、执行、撤回、退费和归档。处置由独立执行入口闭合“申请-收费-执行-记录-归档”链路，不混入处方明细。

处方用药模块负责处方模板、处方草稿、医生确认、AI 审核、处方状态、处方费用、处方列表和详情查询。患者侧处方视图是处方查询能力的授权过滤视图。

收费支付模块负责挂号费、检查费、检验费、处置费、处方费的费用记录、模拟支付、统一退款、模拟发票、发票补打、费用记录查询和日结统计。`PaymentRecord` 是支付门禁和原支付事实，`RefundRecord` 是退款状态真相；检查、检验、处置、处方、退药和挂号取消都通过统一退款模型闭合，不在各业务表中各自实现退款状态。收费员和管理员通过授权费用查询入口检索全量费用，患者费用接口只是本人过滤视图。

药房模块负责处方支付成功后的待发药记录、发药确认、退药处理、模拟库存扣减和发药记录归档。`DispenseRecord` 是发药生命周期状态真相：处方费用支付成功后幂等创建 `DispenseRecord(PENDING)`，药房待发药列表以该记录为主查询；退药事实由 `PharmacyReturnRecord` 承载，退款由 `RefundRecord` 承载，二者通过业务对象类型和 id 关联，避免退药与退款互相覆盖状态。

病历病案模块负责 AI 病历草稿、正式病历、就诊资料归集、病案完整性检查、归档、归档后补充和病案读模型。

AI 能力模块负责智能分诊、辅助诊断、医嘱建议、医技初步报告、处方审核、病历生成、Prompt 版本、RAG 检索、调用记录、结果解析、失败降级和人工确认状态。

质量反馈模块负责患者评价、医生对 AI 建议采纳或修改原因、处方审核风险处理结果、病历生成修改痕迹等轻量反馈，作为答辩统计和质量闭环增强。

## 核心抽象与持久化边界

所有独立表建议包含 `id`、`createdAt`、`updatedAt`、`createdBy`、`updatedBy`、`version`，管理类表增加 `enabled`，业务类表增加 `deleted` 或 `cancelled` 语义字段。JPA 关联建议以“多对一保留外键 id，关键查询用 Repository 或 read model 聚合”为默认策略，避免在教学项目中过深级联导致联调困难。

### 身份、患者、员工和科室

`UserAccount` 是账号实体，承担登录凭据、账号状态和角色集合管理。账号状态使用 `AccountStatus`，只表达账号整体登录能力，建议包括 `ENABLED`、`DISABLED` 和 `LOCKED`；其中 `LOCKED` 由密码错误、管理员锁定或安全策略触发，不等同于停用。它与 `PatientProfile`、`StaffProfile` 通过业务 id 关联，不级联删除。账号唯一约束为用户名和可选手机号。

`RoleAssignment` 是账号角色值对象或独立子表，表达账号具备的登录工作台角色、默认角色和角色启停状态。角色启停只影响某个工作台入口和后端授权，不改变账号整体状态；默认角色被停用时，登录和当前用户接口必须返回可选角色列表并要求重新选择新的可用默认角色。多角色账号登录后必须选择或确认当前激活角色。员工账号的 `RoleAssignment.role` 必须能在关联 `StaffProfile` 的业务资质集合中找到对应资质或授权范围，否则登录切换到该角色时返回 409 并提示管理员修正账号角色或员工资质。

`PatientProfile` 是患者长期档案，承担患者编号、基础身份、过敏史、既往史和联系方式管理。它不属于 `VisitCase` 聚合内部。

`StaffProfile` 是员工档案，承担医生、检查医生、检验医生、处置执行人员、药房人员、管理员和收费员的人员信息、默认科室、业务资质集合、职称、擅长、可挂号标志和业务授权管理。一个员工档案可以承载多个业务角色，不再使用单值 `roleType` 作为人员类型真相；`staffRoleSet` 表达该员工可承担的业务岗位，`qualificationSet` 表达执业或执行资质，`roleDepartmentScopesJson` 表达每个角色可访问或可执行的科室范围。`RoleAssignment` 控制账号能进入哪些工作台，`StaffProfile` 控制进入工作台后能在哪些业务范围内操作；管理员维护员工时，两者可在同一表单中同步，但持久化上仍分离。新增员工角色时，先写员工资质，再写或同步账号角色；移除员工资质时必须停用或移除对应账号角色，否则返回 409。`TREATMENT_OPERATOR` 是独立员工业务资质，不等同于门诊医生或医技医生；教学简化模式可以让门诊医生代执行，但该能力应以配置和授权表达，审计上仍区分申请医生、实际执行人和系统自动闭合人。历史业务快照必须保存 `staffId`、执行时 `activeRole`、科室范围和人员姓名，不因后续资质调整而改变。

`Department` 是科室基础资料，承担科室编码、名称、类型、位置、启停和排序。历史挂号和病案保留科室快照，新业务选择只允许启用科室。

`DoctorSchedule` 是医生排班实体，承担出诊日期、时段、号源和挂号费。挂号创建通过状态条件更新扣减号源。

### 预问诊、挂号、候诊和就诊

`PreConsultationSession` 是挂号前问诊会话，承担患者症状、病史、诉求、对话摘要、分诊结果和使用状态。挂号前只关联患者；待支付挂号阶段可记录 `pendingRegistrationId` 作为预绑定但不冻结；挂号费支付成功创建 `VisitCase` 后写入 `visitCaseId` 并冻结核心摘要；未支付取消时解除预绑定并恢复为可复用或按患者选择标记放弃。

`TriageResultRecord` 是 AI 分诊结果读模型，承担推荐科室、推荐医生候选、推荐理由、紧急程度、置信度、解析状态和 AI 调用记录关联。它不直接驱动挂号状态。

`Registration` 是挂号聚合根，承担患者、医生、科室、排班、挂号费快照、支付关联、支付状态、挂号状态、取消原因和支付成功后生成的就诊关联。挂号费纳入支付门禁：创建挂号后先生成 `PaymentRecord(REGISTRATION, registrationId)` 并进入待支付，此时 `visitCaseId` 为空；只有挂号费支付成功后才创建 `VisitCase`、写回 `registration.visitCaseId`、冻结预问诊绑定并生成可候诊状态和可叫号动作。候诊票关系由 `queue_tickets.registrationId` 作为一对一持有方表达，`Registration` 不保存 `queueTicketId` 字段；挂号列表和详情中的 `queueTicketId`、`queueTicketNo` 都通过反查当前有效 `QueueTicket` 得到。若课程裁剪为免挂号费，应在实现范围中关闭挂号支付门禁并把 feeSnapshot 仅作为展示快照；本方案默认启用挂号费支付闭环。

`QueueTicket` 是候诊票实体，承担队列日期、序号、叫号、过号、重叫、接诊和结束状态。它归属挂号候诊模块，不作为挂号字段内嵌。队列状态使用 `QueueTicketStatus`，建议包括 `WAITING`、`CALLED`、`PASSED`、`CONSULTING`、`FINISHED` 和 `CANCELLED`；医生端队列只读取已支付、已生成 `VisitCase`、未退款中且候诊票未取消的数据。同医生同日最多一个未接诊 `CALLED` 票必须有数据库兜底：候诊票在 `status=CALLED` 时写 `activeCalledFlag=1`，其他状态写 `NULL`，并建立 `queueDate + doctorId + activeCalledFlag` 唯一索引；若使用 MySQL 生成列，则用 `activeCalledDoctorKey = CASE WHEN status = 'CALLED' THEN doctorId ELSE NULL END` 配合 `queueDate` 建唯一索引。

`VisitCase` 是一次门诊就诊实体，承担就诊编号、患者、医生、科室、挂号、主流程阶段、归档状态和最后活动时间。默认支付门禁下，它只在挂号费支付成功后创建，因此未支付取消不会产生空就诊；免挂号费配置下可在挂号创建时创建。它只保存总体阶段和归档条件，不保存每个子流程的详细状态。

`InitialConsultationRecord` 是门诊初诊记录实体，承担接诊医生在本次就诊中的主诉复核、现病史、既往史、过敏史补充、体格检查、初步判断、医生备注、记录状态、修订版本和保存时间。它归属 `VisitCase`，由接诊医生创建和修订，不写入 `VisitCase` 文本字段；AI 辅助诊断、医嘱建议、病历生成和就诊概览均从该对象读取最新有效版本。初诊记录可以在诊断确认前多次保存，已确认诊断或已归档后只能追加修订说明，不直接覆盖历史版本。

`DiagnosisRecord` 是诊断确认实体，承担本次就诊的初步诊断、确诊诊断、诊断依据、诊断类型、确认医生、确认时间、状态和修订版本。它与 `VisitCase` 是一对多历史关系，`VisitCase.currentDiagnosisRecordId` 指向当前有效诊断；处方确认、病历保存、病案归档和 AI 用药建议均读取当前有效诊断。诊断确认必须由接诊医生或授权医生执行，AI 辅助诊断只能作为来源记录或建议依据，不能直接生成已确认诊断。

`VisitOverview` 是面向前端的读模型，不是领域真相。它聚合患者摘要、医生摘要、预问诊摘要、最新有效初诊记录、当前有效诊断、检查检验处置、处方、支付、退款人工关闭依据、发药、病历草稿摘要、病案状态、子流程摘要和可执行动作，用于医生端、患者端和病案管理页面恢复长流程。

`AvailableAction` 是读模型值对象，表达当前用户在当前角色下可执行的动作、动作原因、禁用原因和目标接口。它由应用服务根据角色、状态和授权计算，不由前端自行推断。

### 医嘱、检查、检验、处置和结果

`ExaminationItem`、`LabTestItem` 和 `TreatmentItem` 是基础资料实体，分别承担检查项目、检验项目和处置项目的编码、名称、价格、适用范围、执行科室和启停规则。

`ExaminationOrder`、`LabTestOrder` 和 `TreatmentOrder` 是临床医嘱实体，承担申请编号、就诊、患者、医生、项目、临床目的、状态、支付记录、撤回原因和确认时间。三者共享医嘱状态语义，但独立落表以保持检查、检验、处置的业务差异。

`AiOrderSuggestionDecision` 是 AI 医嘱建议到正式医嘱之间的确认记录或值对象集合，承担 AI 调用记录、建议明细引用、医生选择的确认/修改/拒绝状态、修改原因、临床目的、优先级、费用生成方式和幂等号。它不替代正式医嘱实体，而是在 `OrderApplicationService` 创建检查、检验、处置订单时作为医生确认契约写入订单来源字段、`AiInteractionRecord.confirmationStatus` 和 `QualityFeedbackRecord`，保证 AI 建议不能绕过医生确认直接变成收费项目。

`OrderAppropriatenessPolicy` 是轻量演示合理性策略接口，承担把诊断假设、主诉、初诊记录、AI 建议、人工选择项目和目录中的适用场景摘要进行一致性检查。它不是医学规则库，只覆盖课程示例中的常见病种、低价值或不推荐项目、项目适应场景摘要、AI 置信度和红旗症状提示，例如普通感冒直接选择头部 CT 时返回 warning 或要求医生填写覆盖原因。策略输出 `AppropriatenessWarning` 读模型，供医生端提示、订单创建冲突判断、质量反馈记录和联调测试使用。

`TreatmentExecutionTask` 是需要人工执行的处置任务实体，承担处置订单支付后的待执行队列、执行科室、执行人员、接收时间、完成时间和任务状态。它只为 `executionRequired=true` 的处置订单在支付成功后落表生成，一张需要执行的处置订单最多一个当前有效任务；执行科室来自处置项目目录快照，默认只能由该科室或被授予跨科室执行权限的 `TREATMENT_OPERATOR` 接收。若课程裁剪为医生端直接执行，也应保留任务表并由系统自动创建，接诊医生在授权配置允许时自动接收并保存执行记录，避免接口对象没有持久化来源。`executionRequired=false` 的处置不生成任务。

`TreatmentExecutionRecord` 是处置闭合事实，承担处置订单、就诊、执行人员或系统操作者、执行时间、执行说明、材料使用摘要、附件引用和执行状态。它与收费分离，只表达执行或无需执行的闭合记录。`executionRequired=true` 时由执行人员保存后回写 `TreatmentOrder.COMPLETED`；`executionRequired=false` 时支付成功后由系统自动生成一条 `SYSTEM_COMPLETED` 记录并把订单推进为 `COMPLETED`，患者处置记录展示为“已支付完成/无需执行”。更正或补充不得覆盖原记录，应通过补充说明或归档后补充记录追溯。

`MedicalTechTask` 是检查和检验任务实体，承担任务编号、订单类型、订单 id、就诊、患者、执行科室、执行人员、状态、接收时间和完成时间。它是医技结果保存的生命周期门禁，唯一约束为订单类型和订单 id；结果保存必须引用有效 taskId，不能只凭 orderId 绕过任务接收、执行中和完成状态。

`ExaminationResult` 和 `LabTestResult` 是最终结果实体，承担报告文本、结构化指标或附件引用、AI 初步报告、最终结论、结果状态、录入人员、审核人员和更正版本。更正不覆盖历史结果，通过版本链保留。

### 处方、药品、支付、发票和药房

`DrugItem` 是药品基础资料，承担药品编码、名称、规格、剂型、单位、单价、模拟库存、可发药状态、禁忌摘要和启停。停用药品不允许新处方选择，历史处方仍可显示快照。

`PrescriptionTemplate` 和 `PrescriptionTemplateItem` 是处方模板实体，承担公共、科室和个人模板的范围、启停、适用诊断关键词和模板药品明细。模板只辅助生成草稿，不能绕过医生确认和 AI 审核。

`Prescription` 是处方聚合根，承担处方编号、就诊、患者、医生、诊断、来源模板、状态、AI 审核记录、AI 审核绕过标记、绕过原因、降级 AI 记录、支付记录、确认时间和撤回原因。同一就诊可存在多张处方。医生确认前默认必须存在有效 AI 审核记录；只有 AI 服务失败、紧急手动或课程配置允许教学降级时，才允许以 `aiReviewBypassed` 和必填 `bypassReason` 形成可审计绕过路径。

`PrescriptionItem` 是处方明细实体，承担药品 id、药品名称规格快照、数量、剂量、用法、频次、疗程、单价快照和备注。药品快照保证历史处方不受基础资料变更影响。

`PaymentRecord` 是费用和支付实体，承担支付编号、付款患者、就诊、业务类型、业务对象、应收金额、已付金额、状态、支付方式、支付时间、已退款金额、发票关联和支付幂等号。业务类型和业务对象 id 建议唯一，防止同一对象重复生成有效费用；退款原因、退款审核、退款失败原因和退款幂等由 `RefundRecord` 承载，避免把多次部分退款压缩到支付表单字段。

`RefundRecord` 是统一退款实体，承担退款编号、原支付记录、就诊、患者、退款业务类型、退款业务对象、退款金额、退款原因、退款状态、申请人、确认人、处理人、失败原因、幂等号、处理时间和人工关闭审计信息。它覆盖挂号、检查、检验、处置、处方、发药后退药等退款来源，支持整单退款和按配置启用的部分退款；它负责驱动 `PaymentRecord.refundedAmount` 汇总和各业务订单的退款状态联动。`FAILED_FINAL` 只表示线上或模拟退款渠道已不可继续自动处理，不等价于业务已关闭，永远不是可归档终态。人工关闭成功必须把状态推进为 `CLOSED_MANUALLY`，并要求 `manualClosed=true`、`closedBy`、`closedReason`、`closedAt` 同时存在；这些字段只是 `CLOSED_MANUALLY` 的审计字段，不允许形成 `FAILED_FINAL + manualClosed=true` 的第二套归档口径。

`InvoiceRecord` 是模拟发票实体，承担发票号、患者、支付记录、金额、开票状态、补打次数和开票时间。教学范围内可模拟发票号，不接入真实税控系统。

`InvoiceReprintRecord` 是发票补打历史实体，承担发票、补打序号、补打原因、操作者、补打时间和模拟打印号。补打历史独立落表，`InvoiceRecord.reprintCount` 只是当前计数快照，用于列表展示和并发校验。

`SettlementRecord` 是日结统计实体，承担日期、操作员、总金额、退款金额、支付笔数、退款笔数、状态和生成时间。它用于管理端或收费员端统计，不驱动医疗流程；统计口径来自 `PaymentRecord` 和 `RefundRecord`，必要时保留日结明细快照。

`DispenseRecord` 是发药生命周期实体，承担处方、就诊、患者、药师、发药状态、发药时间、库存处理结果和发药幂等号。一张处方最多一个当前有效发药记录。默认策略为处方支付成功后由 `PaymentApplicationService` 触发 `PharmacyApplicationService` 幂等创建 `DispenseRecord(PENDING)`；待发药、患者取药状态、病案归档和退药前置校验均读取该记录，而不是从 `Prescription(PAID)` 临时推导。

`PharmacyReturnRecord` 是药房退药事实实体，承担发药记录、处方、就诊、患者、退药类型、退药原因、退药明细、库存回补结果、关联退款记录和退药状态。核心教学范围默认整张退药；若启用部分退药，退药明细必须保存到明细 JSON 或独立明细表，并由统一退款模型生成对应部分退款。

### 病历、病案、AI 和反馈

`MedicalRecord` 是正式病历实体，承担就诊、患者、医生、主诉、现病史、既往史、体格检查、检查检验摘要、处置摘要、诊断、治疗意见、处方摘要、正式病历状态、AI 草稿引用和确认时间。它只在医生保存或确认草稿后生成，不承载 AI 草稿编辑态。

`MedicalRecordDraft` 是 AI 病历草稿实体，承担就诊、AI 调用记录、结构化草稿、原始文本、解析状态、医生编辑状态、确认状态、编辑锁、过期时间和医生确认后的正式病历引用。它必须落表，以便医生刷新页面后继续编辑、比较 AI 原稿和人工修改，也便于质量反馈统计 AI 病历修改痕迹；它不能直接归档为正式病历。草稿确认生成正式病历后进入已确认状态，仍可读取但不可作为可编辑草稿恢复；过期草稿只读展示或按配置复制为新草稿。

`CaseArchive` 是病案归档快照，承担就诊、归档状态、资料完整性标记、缺失项列表、归档时间、归档人、归档摘要和归档后补充标记。归档后追加结果通过补充记录或更正版本标记，不直接重写历史归档事实。

`CaseArchiveSupplement` 是归档后补充记录，承担补充来源、关联对象类型、关联对象 id、补充原因、补充摘要、补充时间和操作者。它必须独立落表，让归档后结果更正、退款完成、退药、发票补充说明或病历修订可以追溯。

`AiInteractionRecord` 是 AI 调用记录，承担调用编号、场景、就诊、患者、业务对象类型、业务对象 id、请求摘要、响应摘要、原始响应引用、Prompt 版本、模型名称、调用状态、解析状态、风险等级、置信度、失败原因、人工确认状态和 RAG 追溯信息。RAG 追溯信息至少包括 `knowledgeVersion`、`retrievedEntryRefsJson`、`ragContextSummary` 和 `retrievalTraceRef`：知识库版本用于说明调用时的知识基线，条目引用快照用于定位检索依据，RAG 摘要用于医生或管理员查看，检索链路引用用于排查检索服务日志。所有 AI 能力都必须记录；未启用 RAG 的调用这些字段允许为空，但 API 响应仍应用 `ragUsed=false` 或空摘要表达。

`KnowledgeEntry` 是知识库基础资料，承担条目编码、标题、分类、内容、标签、来源、启停、版本、审核状态和生效时间。它必须落表，停用条目不参与新 RAG 检索；历史 AI 调用通过 Prompt 版本、知识库版本或条目引用快照解释当时依据。

`QualityFeedbackRecord` 是质量反馈记录，承担就诊、患者、员工、反馈类型、关联对象、评分、采纳状态、修改原因、风险处理结果和反馈文本。统一持久化字段命名为 `feedbackText`，患者评价、流程体验说明和管理端展示都读取该字段；AI 建议采纳、修改或风险处理场景继续使用 `modifyReason`、`riskHandlingResult` 和可选 `feedbackText` 补充说明。它支撑患者评价、AI 建议采纳统计和病历修改痕迹。

## 主流程与子流程状态机

### VisitCase 总体阶段

`VisitCaseStage` 建议包括 `REGISTERED`、`WAITING`、`CONSULTING`、`ORDERS_PENDING_PAYMENT`、`ORDERS_IN_PROGRESS`、`RESULTS_PENDING_REVIEW`、`DIAGNOSIS_CONFIRMED`、`PRESCRIPTION_PENDING_PAYMENT`、`PHARMACY_PENDING`、`MEDICAL_RECORD_PENDING`、`ARCHIVE_READY`、`ARCHIVED` 和 `CLOSED_CANCELLED`。

`VisitCase` 阶段由应用服务根据子流程集合计算或推进。它不强制只有一个线性路径：同一就诊可同时存在待支付检查、已完成检验、待执行处置和处方草稿。前端展示时读取 `VisitCaseStage` 作为主进度，同时读取各子流程摘要展示具体待办。

`VisitLifecyclePolicy` 是主流程阶段推进策略，负责把挂号、叫号、医嘱、结果、诊断、处方、发药、病历和归档事件收敛为 `VisitCase.stage`。它不是单纯枚举校验器，而是应用服务在状态变更后调用的阶段决策组件。阶段推进表如下：

| 触发事件 | 当前条件 | 目标阶段 | 是否允许回退 | 并行子流程优先级和读模型刷新 |
|---|---|---|---|---|
| 挂号费支付成功或免挂号创建 | `Registration` 已支付或免支付，已创建 `VisitCase` 和 `QueueTicket(WAITING)` | `WAITING`；若实现先创建就诊再生成队列，可短暂为 `REGISTERED`，队列生成成功后必须推进为 `WAITING` | 未接诊前可因退号进入 `CLOSED_CANCELLED`，不回退到未支付 | 刷新患者挂号详情、医生队列和就诊概览；医生队列只展示 `WAITING` 及之后的有效票 |
| 医生叫号 | `QueueTicket(WAITING/PASSED)`，挂号未退款中，医生匹配 | `WAITING` 保持不变，队列状态进入 `CALLED` | 可过号回到队列等待语义，但主阶段仍为 `WAITING` | 叫号只是队列动作，不代表接诊；刷新队列项可执行动作 |
| 医生接诊 | `QueueTicket(CALLED/PASSED)` 被当前医生接诊 | `CONSULTING` | 不允许回退到 `WAITING`；接诊后患者自助退号禁止 | 同步 `RegistrationStatus.CONSULTING`、`QueueTicket.CONSULTING`，刷新医生工作台 |
| 初诊保存 | 已接诊且存在有效 `InitialConsultationRecord` | 保持 `CONSULTING` | 诊断确认前允许修订初诊，不改变主阶段 | 刷新 AI 诊断、医嘱建议和病历草稿输入 |
| 检查/检验/处置医嘱确认 | 生成一个或多个有效 `PaymentRecord(UNPAID)` | `ORDERS_PENDING_PAYMENT` | 医嘱未支付撤回后，若无其他待支付或执行中医嘱，可回到 `CONSULTING` | 待支付优先级高于结果待阅；刷新患者费用和医生概览 |
| 医嘱支付成功 | 存在已支付未完成检查、检验或需执行处置任务 | `ORDERS_IN_PROGRESS` | 退款取消未执行任务后可按剩余子流程重算，可能回到 `CONSULTING` 或 `RESULTS_PENDING_REVIEW` | 执行中优先级高于结果待阅；刷新医技/处置任务和患者记录 |
| 检查/检验结果或处置记录完成 | 至少一个新结果或执行记录完成且尚未被医生查看或纳入诊断 | `RESULTS_PENDING_REVIEW` | 结果更正不回退，追加补充提示 | 结果待阅优先级高于诊断已确认；刷新医生结果列表和概览 |
| 诊断确认 | 存在当前有效 `DiagnosisRecord(CONFIRMED)`，且无阻断性待阅结果 | `DIAGNOSIS_CONFIRMED` | 诊断修订生成新版本，不回退；若新增检查检验医嘱则按新医嘱进入待支付或执行中 | 刷新处方、病历生成和病案完整性动作 |
| 处方确认 | 处方已医生确认并生成处方费 | `PRESCRIPTION_PENDING_PAYMENT` | 未支付处方撤回后按剩余子流程重算，可回到 `DIAGNOSIS_CONFIRMED` | 处方待支付优先级高于病历待保存；刷新患者费用和处方视图 |
| 处方费支付成功 | 处方 `PAID` 且 `DispenseRecord(PENDING/PREPARING)` 已创建 | `PHARMACY_PENDING` | 发药记录取消或处方退款后按剩余子流程重算；已发药不回退 | 刷新药房待发药、患者取药状态和病案完整性 |
| 发药或退药闭合 | 有效处方全部发药、整张退药闭合，或明确无需发药 | `MEDICAL_RECORD_PENDING`，若正式病历已保存且归档条件满足则进入 `ARCHIVE_READY` | 退药完成后不回退到发药待办；退款未闭合时保持归档阻断 | 刷新患者取药、退款摘要和归档缺失项 |
| 病历保存 | 正式 `MedicalRecord(SAVED)` 已保存，关键草稿不可编辑 | 若归档条件满足则 `ARCHIVE_READY`，否则按未完成子流程最高优先级重算 | 病历修订不回退，归档后修订走补充 | 刷新病案完整性和患者电子病历 |
| 结束接诊/完成就诊 | 当前医生确认本次门诊诊疗动作结束，或病历保存后系统判定无医生端待办；仍有医技、处置、药房或退款待办时只结束坐诊，不等于病案归档 | 保持按子流程最高优先级重算；若所有归档条件满足则进入 `ARCHIVE_READY` | 不允许回到 `CONSULTING`；后续新增结果、更正、退药或退款走补充和子流程状态 | 同步 `RegistrationStatus.FINISHED`、`QueueTicketStatus.FINISHED`、`finishedAt`，释放医生当前接诊占用，医生队列默认不再展示该票；患者挂号历史展示“已完成就诊” |
| 病案完整性检查通过 | 所有子流程终态、退款退药闭合、正式病历存在 | `ARCHIVE_READY` | 若检查后出现新状态变化，归档接口返回 409 并重新计算 | 刷新病案待归档列表 |
| 病案归档 | `CaseArchivePolicy` 通过且版本未变化 | `ARCHIVED` | 不允许回退；后续更正通过补充记录 | 刷新病案详情、患者就诊记录和统计 |
| 已支付未接诊退号退款成功 | `Registration` 已支付但未接诊，退款成功或人工闭合 | `CLOSED_CANCELLED` | 终态，不回退 | `archiveStatus=CANCELLED`，医生队列和病案待办过滤 |

并行子流程重算优先级为：`CLOSED_CANCELLED` 高于所有阶段；待支付医嘱或处方高于执行中；执行中高于结果待阅；结果待阅高于诊断已确认；药房待发药高于病历待保存；病历待保存高于可归档。每次阶段变化必须刷新 `VisitOverview`、`AvailableAction`、患者授权视图和对应岗位任务列表；读模型可以同步构建，也可以在查询时聚合，但对外响应字段必须一致。

`REGISTERED` 是挂号费已支付但候诊票尚未成功落地的临时恢复阶段，不进入医生队列、医生工作台和病案待办。正常实现优先在支付成功事务内同步创建 `VisitCase` 和 `QueueTicket`，失败时支付接口返回 `compensationPending=true` 和 `compensationType=QUEUE_TICKET_CREATE`；若架构采用事务后事件，也必须保证患者挂号详情、就诊概览和后台异常队列可以看见该阶段。`REGISTERED` 下患者端展示“挂号支付成功，正在生成候诊号”，返回 registrationId、visitCaseId、paymentStatus=PAID、queueTicketMissing=true、retryAfter、compensationAttemptCount、lastCompensationError 可裁剪、availableActions 仅包含 refreshRegistration、viewPayment 和 contactCashier；医生端不可见且不可叫号。补偿未超过阈值时不允许患者重复支付、手工构造候诊号或自助退号；超过阈值后收费员或管理员可幂等补建候诊票，也可按已支付未接诊退号规则发起退款取消，患者侧只展示申请/联系客服入口。补偿成功后阶段推进到 `WAITING`；补偿被人工退款闭合后推进到 `CLOSED_CANCELLED` 并写入 `archiveStatus=CANCELLED`。

归档条件为存在已支付挂号生成的 `VisitCase`、挂号未取消、存在当前有效 `DiagnosisRecord` 且医生已确认诊断、所有未撤回检查检验处置均处于完成或已取消状态、所有 `executionRequired=false` 处置均已生成系统闭合记录、所有有效支付无待处理退款、所有 `RefundRecord` 均处于 `SUCCEEDED`、`REJECTED`、`CANCELLED` 或 `CLOSED_MANUALLY` 等终态。`FAILED_FINAL` 永远不是可归档终态；收费员或管理员人工关闭后必须落库为 `CLOSED_MANUALLY`，并在退款详情、就诊概览和归档摘要中展示 `closedBy`、`closedReason`、`closedAt`。有效处方必须具备当前有效 `DispenseRecord` 且状态为已发药、已退药闭合或明确无需发药，正式病历已保存，且不存在仍可编辑的关键病历草稿。若归档后追加结果、更正结果、完成退药或补记退款，创建补充记录并将病案标记为“有归档后补充”，不回退为未归档。

### 挂号支付和取消状态

`RegistrationStatus` 包括 `CREATED`、`PAYMENT_PENDING`、`WAITING`、`CALLED`、`CONSULTING`、`FINISHED`、`CANCELLED`、`REFUND_PENDING` 和 `REFUND_FAILED`。创建挂号时先扣减号源、写入挂号和挂号费支付记录，状态从 `CREATED` 进入 `PAYMENT_PENDING`，`visitCaseId` 为空且不存在候诊票；挂号费支付成功后在同一事务或可恢复事件链路中创建 `VisitCase(REGISTERED)`、写回 `Registration.visitCaseId`、冻结预问诊、生成 `QueueTicket` 并进入 `WAITING`，医生端队列和医生工作台只展示 `WAITING` 及之后且已有关联 `VisitCase` 的有效挂号。`Registration` 不持有 `queueTicketId`，需要返回候诊票信息时通过 `queue_tickets.registrationId` 唯一反查当前有效票，并返回 `queueTicketId` 与 `queueTicketNo`。医生完成接诊时由 `ConsultationApplicationService.finishConsultation` 或病历保存后的自动完成策略把 `Registration.status` 置为 `FINISHED` 并写入 `finishedAt`；患者挂号历史展示已完成，医生队列默认过滤，仅在显式 status=FINISHED 的历史查询中返回。取消未支付挂号时取消支付记录、释放号源、解除预问诊预绑定并将挂号置为 `CANCELLED`，由于没有 `VisitCase`，患者历史只在挂号记录中展示取消事实，不进入就诊记录、病案和医生工作台。取消已支付未接诊挂号时创建 `RefundRecord` 并进入 `REFUND_PENDING`，退款成功后取消候诊票并把已创建的 `VisitCase.stage` 置为 `CLOSED_CANCELLED`、`archiveStatus` 置为 `CANCELLED`；若课程实现选择保留取消就诊但不创建 `CaseArchive`，仍必须在 `VisitCase.archiveStatus` 落库为 `CANCELLED` 而不是空值。患者就诊历史可按“已退号”展示，医生工作台和病案待办默认过滤；退款失败进入 `REFUND_FAILED` 由收费员重试或人工关闭。已叫号但未接诊可按配置退回等待或进入退款；已接诊、就诊中、已完成挂号禁止患者自助取消，返回 409。

### 检查、检验和处置状态

`ClinicalOrderStatus` 对检查、检验、处置共用语义，包括 `DRAFT`、`CONFIRMED`、`PAYMENT_PENDING`、`TASK_CREATED`、`IN_PROGRESS`、`COMPLETED`、`CANCELLED`、`REFUND_PENDING`、`REFUNDED`，可保留 `PAID` 作为兼容旧接口或支付事件内的瞬时状态，但检查、检验和需要执行的处置不把 `PAID` 作为持久订单状态。医生确认后进入待支付；支付事实统一由 `PaymentStatus.PAID` 和 `PaymentRecord.paidAt` 表达。检查、检验支付成功后必须在同一事务或可恢复事件中创建医技任务，并把订单持久推进为 `TASK_CREATED`；需要执行的处置支付成功后创建处置任务并持久推进为 `TASK_CREATED`；不需要执行的处置支付成功后直接完成并生成系统闭合记录。执行人员接收后进入执行中；录入结果或执行记录后完成。

`MedicalTechTaskStatus` 包括 `PENDING`、`ACCEPTED`、`IN_PROGRESS`、`COMPLETED` 和 `CANCELLED`。检查或检验费用支付成功后，`PaymentApplicationService` 创建 `MedicalTechTask(PENDING)` 并把对应 `ClinicalOrderStatus` 持久推进为 `TASK_CREATED`；医技人员接收任务后任务进入 `ACCEPTED` 或 `IN_PROGRESS`，订单同步进入 `IN_PROGRESS`；保存最终检查或检验结果时必须在同一事务内校验 taskId、订单 id、订单版本、任务状态和幂等号，写入结果版本，任务进入 `COMPLETED`，订单进入 `COMPLETED`。取消未接收任务时任务进入 `CANCELLED` 并联动订单取消或退费；已完成任务不允许再取消，只允许结果更正。

处置支付成功后由 `PaymentApplicationService` 通知 `TreatmentApplicationService` 按 `TreatmentOrder.executionRequired` 分支处理。`executionRequired=true` 时创建 `TreatmentExecutionTask(PENDING)`，并将 `TreatmentOrder` 从 `PAYMENT_PENDING` 持久推进到 `TASK_CREATED`；执行人员接收任务后进入 `IN_PROGRESS`；保存执行记录后写入 `TreatmentExecutionRecord`，回写 `TreatmentOrder.COMPLETED`。`executionRequired=false` 时不创建任务，系统在支付成功事务中写入一条 `TreatmentExecutionRecord(status=SYSTEM_COMPLETED)`，执行人员可为空或为系统操作者，执行说明为“无需人工执行，支付后完成”，并将 `TreatmentOrder` 直接推进到 `COMPLETED`。两类分支都刷新 `VisitOverview`、患者处置记录和 `CaseArchive` 资料完整性；接口响应中的支付成功用 `paymentStatus=PAID` 表示，不再要求订单持久停留在 `PAID`。

未支付医嘱可撤回并取消费用；已支付未执行医嘱走统一退款流程，创建 `RefundRecord` 并将订单标记为 `REFUND_PENDING`；退款成功后订单进入 `REFUNDED` 或 `CANCELLED`，退款拒绝后恢复为可执行或等待人工处理。执行中和已完成禁止普通撤回，只允许结果更正、补充说明或按配置发起退费审核。

### 处方、支付、发药和发票状态

`PrescriptionStatus` 包括 `DRAFT`、`AI_REVIEW_PENDING`、`AI_REVIEWED`、`PAYMENT_PENDING`、`PAID`、`DISPENSING`、`DISPENSED`、`WITHDRAWN`、`RETURNED`。`DOCTOR_CONFIRMED` 不作为对外持久状态；医生确认事实由 `confirmedAt`、`confirmedBy`、`confirmNote`、有效 AI 审核或降级审核字段表达。确认处方时若同步生成处方费用，事务成功后的处方状态固定为 `PAYMENT_PENDING`，并创建或返回 `PaymentRecord(PRESCRIPTION, prescriptionId)`；若实现内部需要短暂区分医生已点确认但费用尚未生成，该状态只能存在于同一事务内，不写入数据库、不返回给接口、不进入患者处方查询。核心教学范围默认不在处方状态中暴露部分退药状态；若发药记录出现 `PARTIALLY_RETURNED`，处方列表和详情仍返回 `PrescriptionStatus.DISPENSED` 或按配置只返回退药摘要，避免处方状态和退药明细不一致。禁止未确认处方支付，禁止未支付发药。处方级状态只表达处方自身生命周期；支付后药房待处理不得写入未定义的 `PHARMACY_PENDING` 处方状态，而是保持 `PrescriptionStatus.PAID`，同时通过 `VisitCaseStage.PHARMACY_PENDING` 和 `DispenseStatus.PENDING` 表达患者主流程与药房发药待办。药房开始配药时才可将处方推进到 `DISPENSING`，确认发药后进入 `DISPENSED`；整张退药闭合后进入 `RETURNED`。

`PaymentStatus` 包括 `UNPAID`、`PAYING`、`PAID`、`PARTIALLY_REFUNDED`、`REFUND_PENDING`、`REFUNDED`、`CANCELLED`。支付必须幂等，同一业务对象只能有一个有效待支付或已支付记录。`PaymentRecord` 只汇总已退款金额和当前支付可用状态，多次退款、部分退款和失败重试以 `RefundRecord` 为准。

`RefundStatus` 包括 `APPLIED`、`CONFIRMING`、`APPROVED`、`PROCESSING`、`SUCCEEDED`、`FAILED_RETRYABLE`、`FAILED_FINAL`、`REJECTED`、`CANCELLED`、`CLOSED_MANUALLY`。退款申请创建后可按业务类型自动确认或进入收费员确认；处理成功更新支付汇总和业务对象状态，失败可保留失败原因并允许同一退款幂等号查询原结果或用新幂等号重试。`FAILED_FINAL` 必须继续进入重新申请、转线下或人工关闭分支；人工关闭接口成功后状态从 `FAILED_FINAL` 或允许关闭的异常状态推进为 `CLOSED_MANUALLY`。病案归档只允许退款处于成功、拒绝、取消或已人工关闭的终态，不读取 `manualClosed=true` 去覆盖 `FAILED_FINAL`。

`InvoiceStatus` 包括 `ISSUED`、`REPRINTED`、`VOIDED`。教学项目不对接真实发票系统，补打只增加补打次数、记录操作者和补打时间。

`DispenseStatus` 包括 `PENDING`、`PREPARING`、`DISPENSED`、`RETURN_REQUESTED`、`PARTIALLY_RETURNED`、`RETURNED`、`CANCELLED`。处方支付成功后必须幂等创建 `DispenseRecord(PENDING)`，药房只读取该记录形成待发药列表。核心范围默认支持整张退药：退药事实写入 `PharmacyReturnRecord`，`DispenseRecord` 从 `DISPENSED` 进入 `RETURN_REQUESTED` 后保持该状态，直到退药审核通过、库存回补完成、关联退款进入成功、拒绝、取消或人工关闭等业务可闭合终态，才进入 `RETURNED`，处方才进入 `PrescriptionStatus.RETURNED`。若退款仍为 `APPLIED/PROCESSING/FAILED_RETRYABLE/FAILED_FINAL` 且未人工关闭，即使库存已回补也不得把发药流程视为闭合；患者取药视图、患者处方视图和归档检查都以 `DispenseStatus + PharmacyReturnRecord.status + refundClosureStatus` 组合判断。`PARTIALLY_RETURNED` 和退药明细只作为扩展状态保留；若未启用部分退药配置，带明细的部分退药请求返回 409 或 501，不得在 `PrescriptionStatus` 返回未定义的部分退药状态。若课程启用部分退药，应同步扩展 `PrescriptionStatus.PARTIALLY_RETURNED`、处方列表/详情、患者处方视图、归档条件和退款金额联动规则。

### 病历、病案和 AI 确认状态

`MedicalRecordDraftParseStatus` 包括 `PARSING`、`PARSED`、`PARSE_FAILED`。`MedicalRecordDraftEditStatus` 包括 `AI_GENERATED`、`DOCTOR_EDITING`、`LOCKED`、`EXPIRED`、`CONFIRMED` 和 `DISCARDED`，只用于 `MedicalRecordDraft`。`MedicalRecordStatus` 只用于正式病历，包括 `SAVED`、`ARCHIVED`、`AMENDED` 和 `VOIDED`。AI 生成草稿后进入草稿编辑生命周期；医生确认保存时才生成或更新正式 `MedicalRecord(SAVED)`，归档后如需修改创建修订记录，不允许正式病历表承载草稿编辑态。

`CaseArchiveStatus` 包括 `NOT_READY`、`READY`、`ARCHIVED`、`SUPPLEMENT_REQUIRED`、`SUPPLEMENTED`、`NOT_REQUIRED` 和 `CANCELLED`。完整性检查只给出可归档性和缺失项，不替代子流程状态；退款、退药、发票补打和归档后补充通过各自表判断，不允许只看 `VisitCaseStage` 推断完成。`NOT_REQUIRED` 用于明确无需进入病案归档的系统闭合场景，`CANCELLED` 用于已支付后退号且就诊已创建但未接诊的取消就诊；两者都必须可落库、可查询，并在医生待办和病案归档列表中过滤。

`PrescriptionAiReviewStatus` 是处方审核视图状态，不进入 `PrescriptionStatus` 状态机，建议包括 `NOT_CHECKED`、`CHECKING`、`PASSED`、`RISK_ACCEPTABLE`、`FAILED`、`EXPIRED` 和 `BYPASSED`。它由 `Prescription.aiReviewRecordId`、处方明细版本或哈希、`AiInteractionRecord.callStatus`、`AiInteractionRecord.parseStatus`、风险等级和人工绕过字段计算。AI 审核调用失败、超时或解析失败时，处方保持 `DRAFT` 或回退到可编辑草稿态，接口通过 `aiReviewStatus=FAILED` 和 AI 记录失败原因表达，不向 `PrescriptionStatus` 写入未定义失败状态。

`AiScene` 至少包括 `TRIAGE`、`DIAGNOSTIC_ASSIST`、`ORDER_SUGGESTION`、`MEDICATION_SUGGESTION`、`PRESCRIPTION_REVIEW`、`MEDICAL_RECORD_DRAFT`、`EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST` 和 `TECH_REPORT_ASSIST`。其中 `TECH_REPORT_ASSIST` 可作为统一医技报告场景，或由检查和检验两个细分场景替代。

`AiConfirmationStatus` 包括 `NOT_REQUIRED`、`PENDING_HUMAN_REVIEW`、`ACCEPTED`、`MODIFIED`、`REJECTED`。智能分诊由患者确认是否用于挂号；辅助诊断、医嘱建议、处方审核、病历生成由医生确认；医技初步报告由检查医生或检验医生确认。前端展示 AI 标签时必须同时展示人工确认状态。

## 应用服务与行为契约

`AuthApplicationService` 负责统一登录、当前用户查询、角色切换和登出。它调用 `AuthPolicy` 校验账号状态、密码、角色可用性和工作台入口，并生成包含必要 claims 的 JWT。

`RegistrationApplicationService` 负责创建挂号、取消挂号、处理挂号费支付成功后的就诊落地、生成候诊票、绑定预问诊、扣减号源和恢复号源。默认支付门禁下，挂号创建事务只覆盖号源扣减、待支付挂号、挂号费支付记录和预问诊预绑定；支付成功事务或支付成功事件处理器才创建 `VisitCase`、冻结预问诊和生成候诊票。免挂号费配置下，挂号创建事务可直接创建 `VisitCase` 和候诊票。

`ConsultationApplicationService` 负责医生叫号、接诊、保存初诊、确认诊断、读取医生就诊相关数据。它调用 `RegistrationPolicy` 校验候诊状态，调用 `VisitLifecyclePolicy` 推进主阶段；初诊保存只写入 `InitialConsultationRecord`，诊断确认只写入 `DiagnosisRecord` 并回写 `VisitCase.currentDiagnosisRecordId`，不得把初诊和诊断压缩为 `VisitCase` 的普通文本字段。

`VisitOverviewApplicationService` 负责构建 `VisitOverview` 和 `AvailableAction`。它只读聚合多个模块的最新状态，面向医生工作台、患者就诊记录、病案管理和刷新恢复，不承担状态变更。

`OrderApplicationService` 负责医生确认检查、检验和处置申请，创建费用，撤回医嘱，读取就诊下医嘱集合。事务边界覆盖 AI 建议确认记录、演示合理性校验、订单创建、支付记录创建和质量反馈写入。它接收医生从 AI 建议中选择、修改或拒绝的明细，只把状态为确认或修改确认的项目转换为正式订单；拒绝项只写入 AI 采纳反馈，不生成费用。创建前调用 `OrderAppropriatenessPolicy`：低风险不匹配以 warning 返回并允许医生继续编辑，明显不匹配或低价值项目要求 `overrideReason` 后才能创建；覆盖原因、策略命中项、AI 置信度和红旗症状说明写入 `AiOrderSuggestionDecision` 或质量反馈补充字段。处置申请创建归属该服务，以保证检查、检验、处置三类医嘱入口、费用生成和 AI 建议确认规则一致。

医嘱撤回和退费由 `OrderApplicationService` 提供统一写用例，按 orderType 路由到检查、检验或处置仓储和任务服务。未支付订单撤回时取消对应 `PaymentRecord`、订单进入 `CANCELLED`，并按剩余子流程重算 `VisitCaseStage`；已支付但医技任务或处置任务未接收时创建 `RefundRecord`、取消任务并把订单置为 `REFUND_PENDING`；已接收、执行中或已完成的订单禁止普通撤回，只能按配置进入人工退款审核或结果更正。该用例必须返回刷新后的订单状态、paymentStatus、refundStatus、taskStatus、visitStage、availableActions、disabledReasons 和 stateVersion，避免前端按订单类型自行拼接撤回逻辑。

`TreatmentApplicationService` 负责处置支付后的分支闭合、执行任务生成、任务接收、执行记录保存、系统完成记录、执行更正、处置读模型和与退款后的任务取消联动。它不创建处置申请；创建处置订单和费用由 `OrderApplicationService` 完成。它调用 `TreatmentExecutionPolicy` 校验当前角色、员工科室、处置执行科室、跨科室授权、医生代执行配置和任务状态：无角色或无科室授权返回 403，任务已被他人接收、订单已退款、任务已完成或版本变化返回 409。它与 `PaymentApplicationService`、`RefundApplicationService` 协作闭合处置执行链路，确保 `executionRequired=false` 的处置也有可归档的系统闭合记录。

`PaymentApplicationService` 负责模拟支付、患者费用列表、收费员/管理员费用查询、费用详情、线下或模拟收款确认、发票、补打和日结。患者支付入口和收费员确认入口共享同一支付成功用例，只是授权、收款方式和审计字段不同。支付成功后发布领域事件或直接回调挂号、医技、处置、药房模块生成就诊、任务、系统闭合记录或待发药记录：挂号费支付成功创建 `VisitCase` 和候诊票；检查和检验支付成功幂等创建 `MedicalTechTask(PENDING)` 并把订单持久置为 `TASK_CREATED`；需要执行的处置支付成功幂等创建 `TreatmentExecutionTask(PENDING)` 并把订单持久置为 `TASK_CREATED`；处方费支付成功幂等创建 `DispenseRecord(PENDING)` 并保持处方状态为 `PAID`。退款不直接在支付服务内完成，而委托 `RefundApplicationService` 创建和推进 `RefundRecord`。

`PaymentPayResult` 是患者支付和收费员确认共用的公共响应外壳，承担支付事实、下游补偿状态和前端刷新恢复入口。它固定返回 `paymentRecordId`、`paymentStatus`、`businessType`、`businessId`、`paidAt`、`stateVersion`、`idempotentReplay`、`compensationPending`、`compensationType`、`retryAfter`、`refreshTargets`、`availableActions`、`disabledReasons` 和 `traceId`；各业务可在公共外壳下追加分业务成功摘要，例如挂号返回 `visitCaseId`、`queueTicketId`、`queueTicketNo`，检查/检验返回 `orderId`、`taskId`、`taskStatus`，处置返回 `treatmentOrderId`、`executionTaskId` 或 `executionRecordId`，处方返回 `prescriptionId`、`prescriptionStatus=PAID`、`dispenseRecordId`、`dispenseStatus=PENDING`。当支付事实已成功但下游对象补偿尚未完成时，仍返回 200 和 `paymentStatus=PAID`，同时设置 `compensationPending=true`、具体 `compensationType`、建议 `retryAfter`、对应 `refreshTargets` 和禁用原因，前端只允许刷新、查看费用或等待补偿，不允许重复支付或自行构造下游对象。

`RefundApplicationService` 负责退款申请、确认、收费员处理、状态查询、失败重试、取消和业务对象联动。它根据退款业务类型调用挂号、检查、检验、处置、处方或药房模块的状态策略，确保 `PaymentRecord`、`RefundRecord` 和业务订单状态在同一事务或可恢复事件链路中保持一致。

`MedicalTechApplicationService` 负责检查检验任务列表、接收任务、AI 初步报告读取、最终结果提交和结果更正。它以 `MedicalTechTask` 为执行入口，校验支付状态、任务状态、订单状态、订单版本和结果幂等号；最终结果提交后在同一事务中完成结果、任务和订单三者状态推进，并通知门诊医生端可查看。

`PrescriptionApplicationService` 负责处方草稿、模板套用、AI 审核、医生确认、处方列表、处方详情和撤回。确认处方时校验诊断、药品启用、药品可发状态和 AI 审核结果记录；强制审核模式下，无有效 `aiReviewRecordId` 或审核失败未处理时返回 409。AI 审核必须绑定处方当前明细版本或明细哈希，处方明细变更后旧审核记录失效并清空当前有效审核引用。AI 审核失败不改变 `PrescriptionStatus` 为未定义状态，而是在 `AiInteractionRecord.callStatus/parseStatus`、失败原因、`PrescriptionAiReviewStatus.FAILED` 视图状态和前端可执行动作中表达；医生只能重新审核，或在配置允许时走带 `aiReviewBypassed`、`bypassReason`、`degradedAiRecordId` 和人工风险处理说明的降级确认路径。若允许降级确认，请求必须提供 AI 失败记录、绕过原因和人工风险处理说明，并写入处方、`AiInteractionRecord` 和 `QualityFeedbackRecord`；高风险 AI 结果不自动阻断，但要求医生填写处理原因。

处方草稿编辑由 `PrescriptionApplicationService` 同一聚合内完成，不允许前端直接操作明细表。草稿更新、模板重新套用和明细增删改都必须校验处方仍处于 `DRAFT`、`AI_REVIEW_PENDING` 或 AI 审核失败后的可编辑草稿态；每次修改递增 `detailVersion`、重算 `aiReviewDetailHash`、失效旧 `aiReviewRecordId`，并同步更新来源模板和用药建议决策映射。处方撤回按状态分支：未确认草稿可删除或撤回为 `WITHDRAWN` 且不产生费用；已确认未支付处方撤回时取消处方费用并把处方置为 `WITHDRAWN`；已支付处方不能走普通撤回，必须转入退款或退药流程。

`MedicationSuggestionDecision` 是 AI 用药建议到处方草稿或正式处方之间的确认记录或值对象集合，承担 AI 用药建议记录、稳定 `suggestionItemId`、医生对候选药品的采纳、修改、拒绝或忽略状态、修改原因、拒绝原因、风险处理说明、最终药品目录项和处方明细来源映射。它与 `AiOrderSuggestionDecision` 同级：采纳或修改采纳可以生成处方草稿明细，拒绝建议但不开方时只写 AI 采纳反馈和质量记录，不创建处方。`PrescriptionApplicationService` 创建或更新处方草稿时必须保存处方明细与来源建议项的关系，并自动写入 `QualityFeedbackRecord`；处方详情面向医生和管理员展示可审计来源，患者侧只展示医生确认后的用药说明和风险摘要。

用药建议独立确认由 `PrescriptionApplicationService` 或 `AiApplicationService` 下的确认用例承载，但持久化必须落到 `MedicationSuggestionDecision`。该用例允许医生对 `AiInteractionRecord(MEDICATION_SUGGESTION)` 的每个 `suggestionItemId` 提交 `ACCEPTED`、`MODIFIED`、`REJECTED` 或 `IGNORED`，其中接受或修改可选择创建新处方草稿或更新既有可编辑草稿；拒绝或忽略不创建空处方，只更新 `AiInteractionRecord.confirmationStatus`、写入决策记录和自动质量反馈。若部分接受、部分拒绝，响应必须返回 prescriptionId 可选、draftUpdated 标志、决策摘要和后续可执行动作。

`PharmacyApplicationService` 负责处方支付成功后的待发药记录创建、待发药列表、发药、退药和模拟库存更新。待发药记录创建按 prescriptionId 幂等，若支付成功事件重复到达返回既有 `DispenseRecord(PENDING)`；发药事务必须以 `dispenseRecordId` 为主入口，覆盖发药记录状态、处方状态和库存扣减；退药事务覆盖 `PharmacyReturnRecord`、库存回补和退款入口，但 `DispenseRecord.RETURNED` 与 `PrescriptionStatus.RETURNED` 只能在库存回补和退款闭合条件都满足后落库。退款未闭合时保持 `RETURN_REQUESTED`，并通过退药记录和退款记录向患者、药房和病案归档展示阻断原因。

`MedicalRecordApplicationService` 负责 AI 病历生成、草稿读取、医生保存、病历列表和详情。它从 `VisitCase` 聚合读取预问诊、初诊、结果、处置、处方和发药摘要，AI 失败时允许医生手动保存病历。

`CaseArchiveApplicationService` 负责病案资料完整性检查、归档、归档视图和归档后补充。它调用 `CaseArchivePolicy` 计算是否可归档，不直接修改子流程结果；完整性检查必须读取 `RefundRecord`、`PharmacyReturnRecord`、`InvoiceReprintRecord` 和各执行记录，确认不存在待处理退款、未闭合退药或归档后未登记补充的关键事项。已支付后退号形成的取消就诊不进入完整性检查队列，服务只提供 `archiveStatus=CANCELLED` 的只读摘要或直接由 `VisitCase.archiveStatus` 表达，不要求创建正式归档快照。

`AiApplicationService` 负责所有 AI 能力入口，封装请求模型、RAG 上下文、Prompt、AI Client、结果解析、降级结果和 `AiInteractionRecord`。它不直接创建正式医疗对象，只返回可确认建议。

## 接口契约

所有接口默认前缀为 `/api`，统一返回 `Result<T>`；成功状态码通常为 200，创建可为 201。认证失败返回 401，角色不足返回 403，资源不存在返回 404，参数错误返回 400，状态冲突返回 409，AI 或外部服务降级可返回 200 携带降级结果或 503 携带可手动继续的错误码。

### 身份权限接口

`POST /api/auth/login` 由游客调用。请求字段包括账号、密码和可选期望角色。响应字段包括 token、accountId、profileId、patientId 可选、staffId 可选、角色列表、当前角色、工作台入口、过期时间和账号状态。失败包括凭据错误 401、账号停用 403、无可用角色 403、多角色但未选择角色 409。

`GET /api/auth/me` 由已登录用户调用。响应字段包括 accountId、profileId、患者或员工摘要、角色列表、当前角色、工作台入口、账号状态、token 过期时间和前端菜单能力标记。前端刷新后通过该接口恢复 `authStore`。

`POST /api/auth/switch-role` 由多角色账号调用。请求字段包括 targetRole。响应字段包括新 token、当前角色、工作台入口和过期时间。状态校验为目标角色必须属于账号且未停用。失败包括角色不存在 403、账号停用 403。

`POST /api/auth/logout` 由已登录用户调用。响应字段包括登出状态。若后端不维护 token 黑名单，也应让前端清理 token 和当前用户。

JWT claims 至少包括 subject/accountId、roles、activeRole、patientId 可选、staffId 可选、departmentId 可选、profileId、activeStaffRole、activeRoleScopeVersion、expiresAt 和 tokenVersion 或 issuedAt。`departmentId` 表示当前激活角色的默认或本次选择科室，不等于员工所有授权科室；授权范围必须由后端按 `staffId + activeRole + StaffProfile.roleDepartmentScopesJson` 重新计算。无角色访问返回 403；跨端越权返回 403；token 过期返回 401；账号停用、账号锁定、当前激活角色被停用、员工资质被移除或角色范围版本变化后的既有 token 请求返回 403，并带错误码 `ACCOUNT_DISABLED`、`ACCOUNT_LOCKED`、`ROLE_DISABLED`、`STAFF_ROLE_REVOKED` 或 `ROLE_SCOPE_CHANGED`，前端清理登录状态或引导重新选择角色。后端每次鉴权都读取账号状态、当前角色可用性和员工资质范围，不能只信任 token 中的旧角色。

管理端账号状态接口统一使用 `PATCH /api/admin/accounts/{id}/status`，由管理员调用。请求字段包括 targetStatus、reason、幂等号；targetStatus 只能为 `ENABLED`、`DISABLED` 或 `LOCKED`。响应字段包括 accountId、accountStatus、默认角色、可用角色列表、状态变更人、变更时间、原因和 token 失效策略。`DISABLED` 表示停用账号，新登录和既有 token 均不可继续；`LOCKED` 表示安全锁定，允许管理员解锁回 `ENABLED`；从 `DISABLED` 或 `LOCKED` 恢复到 `ENABLED` 时必须至少存在一个启用角色，否则返回 409。兼容旧接口 `PATCH /api/admin/accounts/{id}/enabled` 时，只允许在 `ENABLED` 与 `DISABLED` 之间切换，不处理锁定/解锁，响应中仍返回完整 `accountStatus`。

角色启停接口使用 `PATCH /api/admin/accounts/{id}/roles/{role}/enabled` 或 `PUT /api/admin/accounts/{id}/roles` 统一维护。请求字段包括 role、enabled、defaultRole 可选、reason 和幂等号。角色停用只影响该角色入口，不停用账号；若停用的是默认角色，必须在同一请求指定新的启用默认角色，或由后端清空 defaultRole 并在下次登录返回 `DEFAULT_ROLE_UNAVAILABLE` 要求选择。若停用的是当前 token 的 activeRole，既有请求返回 403。角色变更不删除历史业务记录，只影响后续授权。

管理端账号页面表单字段包括用户名、手机号、accountStatus、默认角色、角色集合、角色启停、关联 patientId 或 staffId、状态变更原因。典型错误提示包括用户名或手机号重复 409、停用最后一个角色 409、默认角色不可用 409、账号已锁定需解锁、当前管理员不能停用自身唯一管理员角色、员工或患者关联不存在 404。

`POST /api/patient/login` 可作为兼容入口保留，但语义上应委托统一登录能力；新前端统一使用 `/api/auth/login`。

### 患者端接口

`POST /api/patient/register` 由游客调用。请求字段包括用户名、密码、姓名、手机号、性别、生日、证件号和基础病史。响应字段包括 patientId、accountId、patientNo。

`GET /api/patient/info` 由患者调用。响应字段包括患者基础资料、过敏史、既往史和最近就诊摘要。

`POST /api/triage/consult` 由患者调用。请求字段包括 preConsultationSessionId 可选、主诉、症状、病史、就诊诉求。响应字段包括 sessionId、triageResultId、推荐科室、推荐医生、理由、紧急程度、置信度、aiRecordId、患者确认状态和降级标志。

`GET /api/doctor/list` 由患者或管理员调用，用于科室筛选、医生检索和挂号入口展示。请求字段包括 departmentId、departmentCode、keyword、title、registrable、scheduleDate、timeSlot、onlyAvailable、page、size 和排序。响应字段包括 doctorId、doctorNo、姓名、职称、科室摘要、擅长、可挂号标志、最近可挂号日期、号源余量摘要、挂号费区间、医生启停状态和详情跳转。患者角色只能看到启用、可挂号且有可用排班或可展示排班摘要的医生；管理员可按 enabled 和 registrable 查看全量。分页从 1 或 0 开始必须在统一分页规范中固定，默认按科室排序、医生排序和最近可挂号时间排序。无匹配医生返回空列表，科室不存在返回 404，参数格式错误返回 400。

`GET /api/doctor/detail` 由患者或管理员调用，用于医生详情、排班和号源摘要展示。请求字段包括 doctorId，以及可选 scheduleDateFrom、scheduleDateTo、includeDisabledSchedule。响应字段包括医生基础资料、科室资料、职称、擅长、简介、可挂号标志、未来排班列表、每个排班的 scheduleId、日期、时段、总号源、剩余号源、挂号费、排班启停状态、是否可预约、不可预约原因、最近可预约时段和推荐来源摘要可选。患者角色只能看到可预约或可解释不可预约的未来排班，不暴露内部停用原因；管理员可看到排班启停、剩余号源和被挂号占用摘要。医生不存在返回 404，医生停用且患者访问返回 404 或不可预约摘要，排班范围过大返回 400。

`POST /api/registration/create` 由患者调用。请求字段包括 scheduleId、doctorId、departmentId、patientRemark、幂等号，以及可选 `preConsultationSessionId` 或 `triageResultId`。若传入预问诊或分诊 id，后端必须校验其归属当前患者本人、未绑定其他有效挂号、未被冻结为不可复用，并且与所选科室或医生不一致时仍允许患者确认但记录“未采用 AI 推荐”状态。多个可用会话存在时前端必须传入明确 id，后端不自动猜测。重复绑定返回 409，跨患者绑定返回 403，已冻结或已归档会话返回 409。默认支付门禁下，响应字段包括 registrationId、registrationNo、visitCaseId=null、预问诊预绑定状态、患者确认状态、挂号状态 `PAYMENT_PENDING`、paymentRecordId、挂号费金额、支付状态、paymentRequired=true 和后续动作；queueTicketNo 不返回或为空，医生端队列不可见。挂号费支付成功后由支付接口响应或刷新挂号详情返回最终 visitCaseId 和 queueTicketNo。若实现选择免挂号费，响应必须明确 paymentRequired=false、状态直接进入 WAITING，并可返回 visitCaseId 和 queueTicketNo。

`GET /api/registration/list` 由患者调用，用于“我的挂号记录”、待支付恢复、支付成功后进入候诊和历史挂号查询。请求筛选字段包括 registrationStatus、paymentStatus、doctorId、departmentId、dateFrom、dateTo、hasVisitCase、paymentRequired、keyword、page、size 和排序；后端必须从当前 JWT 的 patientId 做本人过滤，禁止用请求参数覆盖患者身份。响应分页项包括 registrationId、registrationNo、registrationStatus、paymentRequired、paymentRecordId、paymentStatus、feeAmount、doctorSummary、departmentSummary、scheduleDate、timeSlot、createdAt、paidAt、cancelledAt、finishedAt、preConsultationBindingStatus、visitCaseId、visitCaseStage、queueTicketId、queueTicketNo、refundRecordId 可选、refundStatus 可选、可执行动作和不可执行原因。待支付记录返回 `registrationStatus=PAYMENT_PENDING`、`paymentRequired=true`、`paymentRecordId`、`paymentStatus=UNPAID`、`feeAmount`、`visitCaseId=null`、`queueTicketId=null`、`queueTicketNo=null`，可执行动作至少包括 continuePayment、cancelRegistration、viewDetail；已支付待候诊返回 `WAITING`、`paymentStatus=PAID`、`visitCaseId`、`queueTicketId`、`queueTicketNo` 和 openWaiting/overview 动作；已取消返回 `CANCELLED`、取消原因、预问诊恢复状态和不可支付原因；退款中返回 `REFUND_PENDING`、refundRecordId、refundStatus、不可叫号原因；已完成返回 `FINISHED`、finishedAt、visitCaseId、queueTicketNo 和 viewVisit/medicalRecord 可用性。指定筛选 visitCaseId 或 registrationId 不属于本人返回 403；指定不存在记录返回 404；状态已变化导致待支付不能继续、已被取消、已接诊不可自助取消等返回 409 并携带最新 registrationStatus、paymentStatus 和建议刷新标记。分页规则与全局分页模型一致，默认按创建时间倒序。

`GET /api/registration/{registrationId}` 由患者本人、接诊医生或授权管理员按角色调用，用于挂号详情、刷新后继续支付、从挂号记录跳转支付、支付成功后进入候诊。响应字段包括 registrationId、registrationNo、patientSummary、doctorSummary、departmentSummary、scheduleSummary、registrationStatus、paymentRequired、paymentRecordId、paymentStatus、feeAmount、payableUntil 可选、preConsultationSessionId 可选、preConsultationBindingStatus、triageResultId 可选、visitCaseId、visitCaseStage、queueTicketId、queueTicketNo、queueTicketStatus、refundSummary、cancelSummary、availableActions、disabledReasons 和 stateVersion。患者只能查看本人挂号；医生只能查看本人队列或授权科室范围内且已支付生成就诊的挂号；未支付挂号对医生默认 404 或不可见原因 `REGISTRATION_NOT_QUEUE_VISIBLE`。详情必须通过 `queue_tickets.registrationId` 反查候诊票：待支付和未支付取消时返回空，支付成功后若 `visitCaseId` 已存在但候诊票补偿尚未完成，返回 `queueTicketMissing=true`、建议刷新或补偿中提示，后台补偿成功后返回 queueTicketId/queueTicketNo。典型错误包括本人越权 403、挂号不存在 404、挂号状态与请求动作冲突 409、支付记录已取消或已支付不可重复支付 409。

挂号详情和就诊概览在 `VisitCaseStage.REGISTERED` 阶段必须返回一致的补偿视图。`GET /api/registration/{registrationId}` 额外返回 `registrationStatus=WAITING` 或 `PAYMENT_CONFIRMED_QUEUE_PENDING` 的展示口径可由实现固定，但必须包含 `paymentStatus=PAID`、`visitCaseId`、`visitCaseStage=REGISTERED`、`queueTicketMissing=true`、`compensationPending=true`、`compensationType=QUEUE_TICKET_CREATE`、`compensationAttemptCount`、`lastCompensationAt`、`retryAfter`、`availableActions=[refreshRegistration,viewPayment,contactCashier]` 和禁用原因 `QUEUE_TICKET_PENDING`；医生队列接口过滤该记录。`GET /api/visit/{visitCaseId}/overview` 在该阶段返回患者、挂号、支付和补偿摘要，不返回初诊、医嘱、处方等后续动作；`GET /api/visit/{visitCaseId}/actions` 对患者只返回刷新、查看费用和联系客服，对医生返回空动作或不可见。

`POST /api/registration/cancel` 支撑患者挂号取消。取消请求字段包括 registrationId、取消原因、期望动作和可选幂等号。未支付挂号取消时取消 `PaymentRecord(REGISTRATION, registrationId)`、恢复号源、解除预问诊预绑定并返回 `CANCELLED`，响应包含 visitCaseCreated=false、visitCaseId=null、visitCaseStatus=null、号源是否已释放和预问诊恢复状态；该记录只在挂号列表展示，不进入患者就诊历史和病案。已支付未接诊挂号取消时创建或返回既有 `RefundRecord`，挂号进入 `REFUND_PENDING`，响应包含 visitCaseCreated=true、visitCaseId、visitCaseStatus、refundRecordId、refundStatus、paymentStatus、号源是否已释放和候诊票状态；退款成功后 `VisitCase` 进入 `CLOSED_CANCELLED` 并从医生工作台、病案待归档列表过滤。退款失败时保留 `REFUND_FAILED` 并允许收费员重试。已叫号未接诊可按配置允许退号退款或返回 409；已接诊、就诊中和已完成挂号取消返回 409。已冻结为病案资料的预问诊会话不恢复，只在挂号记录和取消就诊摘要中保留事实。

`GET /api/payment/list` 由患者调用，是患者端费用页、继续支付、发票和退款跳转的授权过滤视图。请求字段包括 visitCaseId、status、businessType、businessId、page、size、dateFrom、dateTo、payMethod、hasInvoice、hasRefund、keyword 和排序；后端必须从当前 JWT 的 patientId 过滤，禁止用请求参数覆盖患者身份。响应分页项包括 paymentRecordId、paymentNo、visitCaseId 可空、registrationId 可空、businessType、businessId、业务对象摘要、业务对象跳转信息、金额、已付金额、已退金额、状态、payMethod、createdAt、paidAt、payableUntil、invoiceSummary、refundSummary、availableActions、disabledReasons 和状态更新时间。业务对象跳转信息用统一结构表达 targetType、targetId、targetRoute 和 targetLabel，挂号费可跳转挂号详情，检查/检验/处置费可跳转就诊概览或处置记录，处方费可跳转患者处方和取药状态。患者访问不属于本人的 paymentRecordId 或筛选 visitCaseId 返回 403；指定不存在记录返回 404；可支付期限过期、业务对象已取消、已退款或状态已变化返回 409 并携带最新状态和建议刷新标记。

`GET /api/payment/{paymentRecordId}` 由患者本人调用，用于患者费用详情和跨页面跳转。响应字段包括支付主信息、患者本人摘要、挂号或就诊摘要、业务对象详情摘要、支付流水、payableUntil、发票详情摘要、退款列表摘要、可执行动作、不可执行原因、业务对象跳转信息和状态流转。该接口与收费员费用详情共享支付事实，但按患者角色隐藏收费员审计、内部日结和其他患者信息；发票查看、补打、退款详情和处方/处置/取药页面都通过该详情中的 id 和跳转字段建立关系。

`POST /api/payment/pay` 由患者调用。请求字段包括 paymentRecordId、支付方式和幂等号。响应使用 `PaymentPayResult` 公共外壳，并按业务类型追加成功摘要。挂号费支付成功后返回 `businessType=REGISTRATION`、`registrationId`、`visitCaseId`、`queueTicketId`、`queueTicketNo`；若 `VisitCase` 已创建但候诊票补偿未完成，返回 `compensationPending=true`、`compensationType=QUEUE_TICKET_CREATE`、`refreshTargets=[registration-detail,doctor-queue,visit-overview]` 和 `disabledReasons`，前端刷新挂号详情而不是重复支付。检查或检验支付成功后返回订单、医技任务和 `taskStatus`；若任务补偿未完成，返回 `compensationType=MEDICAL_TECH_TASK_CREATE` 和医技任务/患者费用刷新入口。处置支付成功后按 `executionRequired` 返回 `executionTaskId` 或系统闭合 `executionRecordId`；补偿未完成时返回 `compensationType=TREATMENT_TASK_OR_RECORD_CREATE`。处方支付成功后返回 `prescriptionStatus=PAID`、`visitStage=PHARMACY_PENDING`、`dispenseRecordId`、`dispenseStatus=PENDING`；待发药记录缺失时返回 `compensationType=DISPENSE_RECORD_CREATE` 和药房/患者取药刷新入口。重复提交同一幂等号返回 200、原 `PaymentPayResult` 和 `idempotentReplay=true`；支付记录已取消、业务对象已撤回、业务对象不属于本人、支付记录已退款、并发支付但幂等号不同、或业务状态已不允许支付返回 409 并携带最新 `paymentStatus`、`availableActions`、`disabledReasons` 和 `traceId`；已支付但幂等号不同且支付事实可确认时返回 200 并标记 `idempotentReplay=false`、`disabledReasons` 包含 `ALREADY_PAID`，避免前端误导用户再次付款。

当 paymentRecordId 对应挂号费时，支付成功响应必须包含 registrationId、registrationStatus=WAITING、visitCaseId、queueTicketNo、预问诊绑定状态和医生队列可见标志。当 paymentRecordId 对应检查或检验费用时，支付成功响应必须包含 orderType、orderId、paymentStatus=PAID、orderStatus=TASK_CREATED、medicalTechTaskId、taskStatus=PENDING、visitStage=ORDERS_IN_PROGRESS 和医技任务可见标志，不返回持久 `orderStatus=PAID`。当 paymentRecordId 对应 `executionRequired=true` 处置费时，支付成功响应必须包含 treatmentOrderId、paymentStatus=PAID、treatmentOrderStatus=TASK_CREATED、treatmentTaskId、taskStatus=PENDING、visitStage=ORDERS_IN_PROGRESS 和处置任务可见标志。当 paymentRecordId 对应 `executionRequired=false` 处置费时，支付成功响应必须包含 treatmentOrderId、paymentStatus=PAID、treatmentOrderStatus=COMPLETED、executionRecordId、executionStatus=SYSTEM_COMPLETED 和病案完整性变化。当 paymentRecordId 对应处方费时，支付成功响应必须包含 prescriptionId、prescriptionStatus=PAID、visitStage=PHARMACY_PENDING、dispenseRecordId、dispenseStatus=PENDING 和药房待发药可见标志；不得在 `prescriptionStatus` 中返回未定义的 `PHARMACY_PENDING`。若药房人员随后开始配药，才由药房接口把处方推进到 `DISPENSING` 并把发药记录推进到 `PREPARING`。

`GET /api/cashier/payments` 由收费员调用，管理员可通过授权复用或使用 `/api/admin/payments` 全量入口。请求字段包括 paymentNo、patientKeyword、visitCaseId、registrationId、businessType、businessId、status、payMethod、dateFrom、dateTo、amountMin、amountMax、hasRefund、invoiceStatus、page、size 和排序。响应字段包括 paymentRecordId、paymentNo、患者脱敏摘要、visitCaseId 可空、registrationId 可空、业务类型、业务对象摘要、应收金额、已付金额、已退金额、支付状态、支付方式、支付时间、发票摘要、退款摘要、日结归属、可执行动作和详情跳转。收费员默认只能查看授权收款范围，管理员可查看全量；患者姓名、证件号和联系方式按角色做脱敏或隐藏。

`GET /api/cashier/payments/{paymentRecordId}` 由收费员或管理员调用。响应字段包括支付主信息、患者摘要、就诊或挂号摘要、业务对象详情摘要、费用生成来源、支付流水、发票信息、退款列表、日结记录、状态流转和可执行动作。可执行动作包括支付确认、退款申请或处理、发票查看或补打、日结详情跳转，动作是否可用由状态和角色计算。

`POST /api/cashier/payments/{paymentRecordId}/confirm` 由收费员或管理员调用，用于线下或模拟收款确认；也可作为患者支付接口以外的后台收款入口。请求字段包括 payMethod、cashierId 从当前用户取得、模拟流水号、收款备注、幂等号和可选收款时间。状态校验为支付记录存在、属于当前收费员授权范围或管理员范围、状态为 `UNPAID` 或可恢复的 `PAYING`，业务对象仍处于待支付状态，且不存在已支付有效记录；已支付且幂等号相同返回既有 `PaymentPayResult`。响应复用 `PaymentPayResult` 公共外壳，并追加 cashier 摘要、invoiceId、invoiceStatus、模拟流水号和审计记录 id。确认成功后由 `PaymentApplicationService` 统一触发挂号入队、医技任务创建、处置任务或系统完成记录、处方待发药记录创建、发票生成、日结归属刷新和病案完整性刷新；若下游补偿未完成，按同一公共外壳返回补偿中状态。前端 `cashierApi.confirmPayment` 映射该接口，收费员费用详情页只有在 `canConfirmPayment=true` 时展示确认动作。

`GET /api/admin/payments` 和 `GET /api/admin/payments/{paymentRecordId}` 是管理端费用查询入口，筛选和响应字段与收费员入口一致，但权限范围为管理员授权范围。管理端可用于教学统计和异常排查，不替代收费员退款处理工作台。

`POST /api/registrations/{registrationId}/queue-ticket/rebuild` 由收费员或管理员调用，用于处理挂号支付成功但候诊票缺失的补偿失败。请求字段包括 registrationId、幂等号、期望 registrationVersion 或 stateVersion、处理原因和可选指定 queueNo 策略。状态校验为原挂号费 `paymentStatus=PAID`、`visitCaseId` 存在、`VisitCase.stage=REGISTERED` 或挂号详情标记候诊票缺失、尚未接诊、未退款中且不存在当前有效 `QueueTicket`；重复同一幂等号返回既有补建结果。成功响应包括 registrationId、visitCaseId、queueTicketId、queueTicketNo、registrationStatus=WAITING、visitStage=WAITING、compensationPending=false、availableActions 和 refreshTargets。若候诊票已被其他补偿任务创建返回 200 幂等摘要或 409 携带既有 queueTicketId；若挂号已取消、退款中、已接诊、支付未成功、版本冲突或号源已被人工关闭返回 409。超过补偿阈值但无法补建时，收费员可按已支付未接诊退号调用退款入口，退款成功后 `VisitCase.stage=CLOSED_CANCELLED`。

`GET /api/refunds` 由患者、收费员或管理员按授权调用。请求字段包括 visitCaseId、paymentRecordId、businessType、status、dateFrom、dateTo 和分页。响应字段包括 refundId、refundNo、原支付摘要、业务对象摘要、退款金额、退款状态、退款原因、失败原因、申请人、确认人、处理人、申请时间、处理时间和可执行动作。患者只能查询本人退款。

`POST /api/refunds/apply` 由患者、医生、药房人员、收费员或管理员在对应业务状态允许时调用。请求字段包括 paymentRecordId、businessType、businessId、refundAmount、refundReason、partialRefund 标志、关联退药记录可选、幂等号。响应字段包括 refundRecordId、refundStatus、paymentStatus、业务对象新状态和是否需要收费员确认。挂号、检查、检验、处置、处方和退药都使用该入口；是否允许部分退款由业务类型和配置决定，核心教学范围可只对退药和处方启用部分退款。

`POST /api/refunds/{refundId}/confirm` 由收费员或管理员调用，也可由低风险自动确认策略代替。请求字段包括确认结果、审核说明和幂等号。响应字段包括退款状态、确认人、后续处理动作和业务对象锁定状态。审核拒绝后业务对象恢复到退款前可处理状态或进入人工关闭状态。

`POST /api/refunds/{refundId}/process` 由收费员调用。请求字段包括处理方式、模拟退款流水号和幂等号。响应字段包括退款状态、PaymentRecord 已退款金额、业务对象新状态、失败原因可选和病案完整性刷新标记。模拟退款成功后更新支付汇总；失败时进入可重试或最终失败状态，不得直接删除退款记录。

`POST /api/refunds/{refundId}/manual-close` 由收费员或管理员调用。请求字段包括关闭原因、线下处理说明、附件引用可选和幂等号。状态校验为退款处于 `FAILED_FINAL` 或业务配置允许人工关闭的异常状态；成功后必须把状态推进为 `CLOSED_MANUALLY`，并写入 `manualClosed=true`、`closedBy`、`closedReason`、`closedAt`。响应字段包括 `refundStatus=CLOSED_MANUALLY`、人工关闭摘要、业务对象后续状态、退款详情刷新标记、就诊概览刷新标记、病案完整性刷新标记和是否允许归档。人工关闭不增加 `PaymentRecord.refundedAmount`，只能表示该退款事项已经由人工解释闭合；若无法推进到 `CLOSED_MANUALLY`，接口必须返回 409，不允许保留 `FAILED_FINAL` 但设置人工关闭字段。

`GET /api/refunds/{refundId}` 由相关患者、业务处理人员、收费员或管理员按授权调用。响应字段包括退款主信息、原支付、业务对象、状态流转、失败记录、幂等号摘要、关联退药记录、manualClosed、closedBy、closedReason、closedAt 和归档可解释性标记。

`GET /api/patient/treatments` 由患者调用。请求字段包括 visitCaseId、状态、日期范围。响应字段包括处置申请、项目名称、支付状态、executionRequired、执行状态、执行记录摘要、无需执行说明、可退费标志和可查看详情动作。`executionRequired=false` 且已支付的处置展示为“已完成，无需执行”，并返回系统闭合记录摘要。只能查询本人记录。

`GET /api/patient/visit-records` 由患者调用。请求字段包括日期范围、状态。响应字段包括 visitCaseId、医生科室摘要、主流程阶段、诊断摘要、检查检验处置摘要、处方摘要、支付摘要、病历和病案状态。它是患者端就诊历史列表，不替代医生端病案归档。

`GET /api/patient/prescriptions` 由患者调用，用于患者端“我的处方”列表，是独立患者契约而不是通用处方列表的未说明别名。请求字段包括 visitCaseId、prescriptionStatus、paymentStatus、dispenseStatus、returnStatus、refundStatus、dateFrom、dateTo、keyword、page、size 和排序。后端必须从当前 JWT 的 patientId 过滤，禁止请求参数覆盖患者身份；指定 visitCaseId 不属于本人返回 403。列表返回本人已由医生确认或之后状态的处方，未确认草稿、医生内部备注和未确认 AI 审核原文不对患者可见。响应字段包括 prescriptionId、prescriptionNo、visitCaseId、就诊日期、科室医生摘要、诊断摘要、药品明细摘要、prescriptionStatus、paymentStatus、paymentRecordId、paidAt、dispenseRecordId 可选、dispenseStatus 可选、dispensedAt 可选、退药摘要、退款闭合摘要、AI 审核摘要裁剪结果、风险等级裁剪展示、可查看详情动作和不可见原因可选。AI 审核摘要只展示医生确认后的风险等级、主要提示和处理结论，不返回原始 prompt、模型原文、医生内部风险处理备注和质量反馈字段。

`GET /api/patient/prescriptions/{prescriptionId}` 由患者调用，用于患者处方详情。响应字段包括 prescriptionId、prescriptionNo、visitCaseId、患者本人摘要、医生科室摘要、诊断摘要、完整药品明细快照、处方状态流转、支付记录摘要、发药记录摘要、退药记录摘要、退款记录摘要、发票摘要、AI 审核患者可见摘要、风险提示患者可见文本、可执行动作和不可见原因。患者只能查看本人处方；未确认处方返回 404 或不可见原因 `PRESCRIPTION_NOT_VISIBLE`，实现口径需在 API 文档固定。若存在退药但退款未闭合，详情必须展示 `dispenseStatus=RETURN_REQUESTED`、`returnStatus`、`refundStatus`、`refundClosureStatus` 和“退药退款处理中/需人工处理”等摘要；不得仅因库存回补完成展示为已退药闭合。

`GET /api/patient/dispenses`、`GET /api/patient/medical-records` 是取药和电子病历查询的患者授权过滤视图，只返回本人数据。

`GET /api/patient/dispenses` 由患者调用，用于患者端取药状态列表。请求字段包括 visitCaseId、prescriptionId、dispenseStatus、dateFrom、dateTo、page、size 和排序。后端必须从当前 JWT 的 patientId 过滤，禁止请求体或查询参数覆盖患者身份；指定 prescriptionId 或 visitCaseId 不属于本人返回 403。列表只包含已支付处方且存在当前有效 `DispenseRecord` 的记录，未支付处方、已撤回处方和挂号已取消且无发药事实的记录不进入取药列表。响应字段包括 dispenseRecordId、prescriptionId、prescriptionNo、visitCaseId、就诊日期、科室医生摘要、处方摘要、药品明细摘要、paymentStatus、paymentRecordId、dispenseStatus、dispenseStatusText、dispensedAt、药房备注、退药状态、退款摘要、refundClosureStatus、可查看详情动作、可申请或查看退款动作、不可见原因可选和状态更新时间。`PENDING/PREPARING` 展示为待发药或配药中，`DISPENSED` 展示发药时间和药师摘要；`RETURN_REQUESTED` 展示退药处理中、库存回补状态和关联退款状态；`RETURNED` 只在退药事实和退款闭合后展示已退药；`PARTIALLY_RETURNED` 仅在启用部分退药配置时展示部分退药明细摘要，否则不应由核心接口返回。若处方已支付但发药记录因补偿延迟缺失，服务可触发幂等补建后返回；补建失败时返回不可见原因 `DISPENSE_RECORD_MISSING` 并建议刷新。

`GET /api/patient/dispenses/{dispenseRecordId}` 由患者调用，用于取药详情。响应字段包括 dispenseRecordId、prescriptionId、prescriptionNo、visitCaseId、患者本人摘要、医生科室摘要、诊断摘要、完整处方药品明细快照、支付记录摘要、发药状态流转、药师摘要、发药时间、发药备注、库存处理摘要按患者可见范围裁剪、退药记录摘要、退款记录摘要、refundClosureStatus、发票摘要、可执行动作和不可见原因。患者只能查看本人记录；未支付处方详情返回 404 或不可见原因 `PRESCRIPTION_UNPAID`，实现口径需在 API 文档固定。若存在整张退药且退款处理中，详情同时展示 `dispenseStatus=RETURN_REQUESTED`、`refundStatus` 和“退款处理中/需人工处理”摘要；只有退款成功、拒绝、取消或人工关闭等闭合终态才展示 `dispenseStatus=RETURNED`。部分退药扩展启用时展示退药明细、已退金额和剩余有效药品摘要。

`GET /api/patient/medical-records` 请求字段包括 visitCaseId、doctorId、departmentId、dateFrom、dateTo、recordStatus、archiveStatus、page、size 和排序。响应字段包括 medicalRecordId、visitCaseId、visitNo、就诊日期、科室医生摘要、诊断摘要、正式病历状态、病案归档状态、是否有归档后补充、来源 AI 草稿标志、最近更新时间、可查看详情动作和不可见原因可选。患者只能看到本人且已保存为正式病历的记录，不返回未确认 `MedicalRecordDraft`；已退号就诊若 `archiveStatus=CANCELLED`，默认不进入电子病历列表，只在就诊历史中显示退号摘要。详情可复用 `GET /api/medical-record/detail` 的患者授权视图，隐藏医生内部备注、草稿编辑痕迹和质量反馈内部字段。无正式病历返回空列表，越权访问返回 403，指定不存在记录返回 404。

`POST /api/quality/patient-feedback` 和 `GET /api/quality/patient-feedbacks` 是患者端质量反馈入口。患者提交接口用于就诊评价或流程体验反馈，文本说明字段统一命名为 `feedbackText`；请求字段包括 visitCaseId、feedbackType、score、feedbackText、关联对象类型可选、关联对象 id 可选和幂等号。查询接口请求字段包括 visitCaseId、feedbackType、relatedType、dateFrom、dateTo、page、size 和排序，响应只返回本人反馈，分页项包括 feedbackId、visitCaseId、就诊摘要、feedbackType、score、feedbackText、处理状态、autoGenerated=false、editableUntil、canEdit、availableActions、disabledReasons、createdAt 和 updatedAt。患者只能查询和编辑本人反馈；超过可编辑期限、就诊不属于本人、反馈已被管理员锁定或已归档且配置禁止修改时返回 403 或 409。

### 医生端与就诊概览接口

`GET /api/doctor/queue`、`POST /api/doctor/queue/call`、`POST /api/doctor/queue/pass`、`POST /api/doctor/queue/recall`、`POST /api/consultation/start`、`POST /api/consultation/initial-save`、`POST /api/diagnosis/confirm` 支撑医生队列、叫号、过号、重叫、接诊、初诊保存和诊断确认。医生只能操作当前医生或授权科室范围内的队列和就诊。

`GET /api/doctor/queue` 由门诊医生调用，是医生坐诊主入口。请求字段包括 queueDate、departmentId、doctorId、status、includePassed、includeCalled、includeFinished、patientKeyword、page、size 和排序。默认 queueDate 为当天、doctorId 为当前医生；科室主任或管理员授权角色可传 departmentId 或 doctorId 查看授权范围。status 可取 `WAITING`、`CALLED`、`PASSED`、`CONSULTING`、`FINISHED`，默认返回 `WAITING`、`CALLED` 和按 includePassed 决定是否包含 `PASSED`，不包含 `FINISHED`；只有显式 status=FINISHED 或 includeFinished=true 才返回已完成历史。查询必须过滤未支付挂号、`RegistrationStatus.PAYMENT_PENDING`、`REFUND_PENDING`、`REFUND_FAILED`、`CANCELLED`、`VisitCase.stage=CLOSED_CANCELLED`、`QueueTicket.CANCELLED` 以及退款处理中记录；已支付退号或退款中记录不得出现在医生队列。响应字段包括 queueTicketId、registrationId、visitCaseId、queueNo、queueDate、患者摘要、医生科室摘要、预问诊摘要、registrationStatus、queueTicketStatus、visitCaseStage、calledAt、startedAt、finishedAt、过号次数或最近过号时间、等待时长、可执行动作、禁用原因和就诊概览跳转。患者摘要包含 patientId、姓名脱敏、性别、年龄和手机号脱敏；预问诊摘要包含 chiefComplaint、triageResultId、推荐科室医生、AI 推荐采纳状态和摘要文本。可执行动作至少包括 call、pass、recall、startConsultation、finishConsultation、openOverview，动作由后端按状态计算。

`POST /api/doctor/queue/call` 由门诊医生调用。请求字段包括 queueTicketId、callMode 可选、幂等号和期望版本号可选。状态校验为候诊票属于当前医生或授权范围、`QueueTicket.status` 为 `WAITING` 或 `PASSED`、挂号状态为 `WAITING` 或 `CALLED`、未处于退款中、未被其他医生接诊。同一医生同一队列日期允许同时最多一个未接诊的 `CALLED` 票；应用服务先查询当前叫号，随后把目标票状态条件更新为 `CALLED` 并写 `activeCalledFlag=1`，数据库唯一索引 `queueDate + doctorId + activeCalledFlag` 作为最终兜底。若已有其他 `CALLED` 票或唯一索引冲突，接口返回 409 并携带 currentCalledTicket 摘要，要求先过号、接诊或完成。首次叫号把 `QueueTicket.status` 置为 `CALLED`、写 calledAt、把 `RegistrationStatus` 置为 `CALLED`，`VisitCaseStage` 保持 `WAITING`；从 `PASSED` 叫号属于重叫语义，也返回 recalled=true。重复提交同一幂等号返回既有叫号结果；状态已被其他请求改变返回 409。响应字段包括 queueTicketId、registrationId、visitCaseId、queueNo、queueTicketStatus=CALLED、registrationStatus=CALLED、visitCaseStage=WAITING、calledAt、患者摘要、可执行动作和队列刷新标记。

`POST /api/doctor/queue/pass` 由门诊医生调用。请求字段包括 queueTicketId、未到原因、幂等号。状态校验为 `QueueTicket.status=CALLED` 且尚未接诊；成功后 `QueueTicket.status=PASSED`、`activeCalledFlag=NULL`、记录 passedAt 或 passedCount，`RegistrationStatus` 可回到 `WAITING` 或保留 `CALLED` 并由队列状态表达过号，本方案建议回到 `WAITING` 以便列表过滤和患者候诊提示一致，`VisitCaseStage` 保持 `WAITING`。响应字段包括 queueTicketStatus=PASSED、registrationStatus=WAITING、visitCaseStage=WAITING、可重叫动作和队列刷新标记。非当前叫号、已接诊、退款中或已取消返回 409。

`POST /api/doctor/queue/recall` 由门诊医生调用。请求字段包括 queueTicketId、幂等号。状态校验为 `QueueTicket.status=PASSED`，且医生当前没有其他未处理 `CALLED` 票；成功后状态与叫号一致，`QueueTicket.status=CALLED`、`RegistrationStatus=CALLED`、`VisitCaseStage=WAITING`，响应包含 recalled=true 和可接诊动作。若已被其他医生或同医生其他窗口接诊返回 409。

`POST /api/consultation/start` 由门诊医生调用。请求字段包括 queueTicketId 或 visitCaseId、幂等号和期望版本号可选。状态校验为 `QueueTicket.status=CALLED` 或按配置允许 `PASSED` 直接接诊，挂号未取消、未退款中、当前医生匹配且 `VisitCase.stage=WAITING`。成功后同一事务更新 `QueueTicket.status=CONSULTING`、`activeCalledFlag=NULL`、startedAt，`RegistrationStatus=CONSULTING`，`VisitCaseStage=CONSULTING`，并写入就诊最后活动时间。重复接诊同一幂等号返回既有结果；其他医生并发接诊、已过号后被叫下一位、已取消或已退款返回 409。响应字段包括 queueTicketId、registrationId、visitCaseId、queueTicketStatus=CONSULTING、registrationStatus=CONSULTING、visitStage=CONSULTING、患者摘要、预问诊摘要、就诊概览、可执行动作和医生工作台跳转。

`POST /api/consultation/finish` 由门诊医生调用，用于结束接诊或完成就诊。请求字段包括 visitCaseId 或 queueTicketId、结束说明、是否立即触发病案完整性检查、幂等号和期望版本号可选。状态校验为 `QueueTicket.status=CONSULTING`、`RegistrationStatus=CONSULTING`、当前医生匹配，且不存在必须由当前医生先处理的阻断性动作；存在未支付医嘱、医技任务、处置任务、药房或退款待办时允许结束坐诊但不允许归档。成功后同一事务更新 `QueueTicket.status=FINISHED`、finishedAt、`RegistrationStatus=FINISHED`、`Registration.finishedAt`，`VisitCase.stage` 按子流程最高优先级重算，可能保持 `ORDERS_IN_PROGRESS`、`PHARMACY_PENDING`、`MEDICAL_RECORD_PENDING` 或进入 `ARCHIVE_READY`。响应字段包括 queueTicketStatus=FINISHED、registrationStatus=FINISHED、visitStage、finishedAt、未完成子流程摘要、病案完整性摘要、患者历史刷新标记和医生队列刷新标记。重复完成同一幂等号返回既有结果；已取消、已退款、非接诊医生、已归档且不允许补充返回 403 或 409。

`POST /api/consultation/initial-save` 请求字段包括 visitCaseId、主诉复核、现病史、既往史补充、过敏史补充、体格检查、初步判断、医生备注、保存模式、上一版本号和幂等号。响应字段包括 consultationRecordId、recordVersion、recordStatus、savedAt、医生摘要、visitStage、AI 辅助诊断可用标志和可执行动作。首次保存创建 `InitialConsultationRecord`；再次保存创建新版本或更新未确认草稿版本，保留历史修订链。非接诊医生、挂号未接诊、病案已归档且不允许修订、版本冲突或重复幂等号冲突返回 403 或 409。

`POST /api/diagnosis/confirm` 请求字段包括 visitCaseId、initialConsultationRecordId、diagnosisText、diagnosisType、diagnosisBasis、sourceAiRecordId 可选、确认说明、上一诊断版本号可选和幂等号。响应字段包括 diagnosisRecordId、diagnosisStatus、confirmedAt、confirmedBy、visitStage、处方和病历生成可用标志、病案完整性变化和可执行动作。确认诊断创建新的 `DiagnosisRecord` 并将其设为当前有效诊断；修改诊断保留旧诊断为历史版本。确认接口必须校验存在有效初诊记录，不接受只有 AI 诊断建议而没有医生确认的请求。

`GET /api/visit/{visitCaseId}/overview` 由患者本人、接诊医生、授权医技人员、药房人员或管理员按角色调用。响应字段包括患者摘要、医生科室摘要、预问诊摘要、挂号候诊状态、初诊和诊断摘要、检查订单摘要、检验订单摘要、处置订单和执行记录摘要、处方摘要、支付摘要、发药摘要、病历摘要、病案状态、资料完整性标记、缺失项列表、最后活动时间和版本号。不同角色返回不同可见字段，患者侧隐藏医生内部备注和质量反馈。

`GET /api/visit/{visitCaseId}/actions` 由前端长流程页面调用。响应字段包括当前角色可执行动作列表、动作编码、展示名称、目标接口、启用状态、禁用原因、状态冲突提示和建议刷新标记。典型动作包括保存初诊、创建检查、创建检验、创建处置、确认诊断、创建处方、生成病历、保存病历、病案检查、病案归档、支付、查看发票、执行处置和查看结果。

`GET /api/visit/{visitCaseId}/results` 由门诊医生调用。响应字段包括检查结果、检验结果、处置记录、结果状态和更正标记。

`POST /api/ai/diagnostic-assist` 由门诊医生调用。请求字段包括 visitCaseId、初诊记录引用或文本、患者摘要、历史病历摘要和可选项目目录约束。响应字段包括 aiRecordId、诊断建议、检查建议明细、检验建议明细、处置建议明细、每条建议的 suggestionItemId、推荐原因、临床目的、优先级、置信度、风险提示、红旗症状说明、低价值或不推荐项目提示、解析状态、降级标志和医生确认状态。该接口只创建 `AiInteractionRecord` 和可确认建议，不创建正式订单；若 AI 返回的建议与轻量演示合理性规则不匹配，响应应附带 appropriatenessWarnings，前端以提示方式要求医生修改、拒绝或填写覆盖原因。

`POST /api/orders/examination/create`、`POST /api/orders/lab-test/create`、`POST /api/orders/treatment/create` 支撑医生把人工选择或 AI 建议转换为正式检查单、检验单和处置申请，统一由 `OrderApplicationService` 承载。三个请求 DTO 至少包括 visitCaseId、sourceAiRecordId 可选、suggestionItemId 可选、项目明细、医生确认状态、修改原因可选、拒绝原因可选、临床目的、优先级、费用生成方式、overrideReason 可选和幂等号；项目明细必须引用启用目录项目并允许医生调整数量、目的和备注。`doctorDecisionStatus` 为 `ACCEPTED` 或 `MODIFIED` 时生成正式订单和费用，`REJECTED` 时只写入 AI 采纳反馈并返回无订单结果；从 AI 建议修改项目、目的或优先级时必须填写修改原因。订单创建会执行 `OrderAppropriatenessPolicy`：普通 warning 随响应返回并可由前端展示，明显不匹配的演示规则命中但缺少 overrideReason 时返回 409 或业务校验结果并携带 warningCode、ruleSummary、suggestedAction 和 requiresOverrideReason；医生填写覆盖原因后允许继续创建并记录质量反馈。响应字段包括订单 id 列表、支付记录列表、订单状态、appropriatenessWarnings、AI 采纳反馈写入结果、质量反馈记录 id 可选和就诊可执行动作刷新标记。事务边界覆盖 `AiOrderSuggestionDecision`、订单、费用和质量反馈，处置订单支付后的执行任务由 `PaymentApplicationService` 通知 `TreatmentApplicationService` 生成。联调测试应至少覆盖“普通感冒直接 CT”命中 warning、缺少覆盖原因被拦截、补充原因后生成订单三个路径。

`POST /api/orders/{orderType}/{orderId}/cancel-or-refund` 是检查、检验和处置三类医嘱统一撤回/退费入口，`orderType` 取 `examination`、`lab-test` 或 `treatment`。请求字段包括 cancelReason、expectedAction=`CANCEL_UNPAID|REFUND_PAID|AUTO`、idempotencyKey、expectedOrderVersion 和可选 refundReason、manualReviewRequested。未支付订单取消费用并进入 `CANCELLED`；已支付且任务未接收时取消 `MedicalTechTask` 或 `TreatmentExecutionTask`、创建或返回既有 `RefundRecord`，订单进入 `REFUND_PENDING`；退款成功后订单进入 `REFUNDED` 或 `CANCELLED` 并刷新费用列表；任务已接收、执行中或已完成时返回 409，或在配置允许时创建人工退款审核而不取消任务结果。响应字段统一为 orderType、orderId、orderStatus、paymentRecordId、paymentStatus、refundRecordId 可选、refundStatus 可选、taskId 可选、taskStatus 可选、visitStage、feeRefreshRequired、taskRefreshRequired、availableActions、disabledReasons 和 stateVersion。典型 409 包括订单已取消/退款中、支付状态变化、任务已被接收、任务已完成、`executionRequired=false` 处置已系统完成、版本冲突、存在待处理退款、病案已归档且禁止普通撤回；重复幂等号返回既有结果。旧的 `POST /api/treatment/cancel-or-refund` 可保留为处置专用兼容入口，但必须委托该统一用例并返回同一响应结构。

`POST /api/ai/medication-suggest` 由门诊医生在开方前调用。请求字段使用 `MedicationSuggestionRequest`，至少包括 visitCaseId、诊断或诊断假设、患者年龄性别、过敏史、既往史、检查检验结果摘要、当前已开医嘱和候选药品目录约束。响应字段使用 `MedicationSuggestionResult`，包括 aiRecordId、候选药品、剂量频次建议、疗程建议、禁忌提示、相互作用提示、推荐依据、风险等级、目录内外标记、降级标志和医生采纳状态；每条候选药品必须带稳定 `suggestionItemId`，并标明是否可直接映射到启用药品目录。该接口只生成处方前辅助建议，不创建处方；若医生选择从建议生成草稿，调用处方创建接口并传入 `sourceAiRecordId` 和 `medicationSuggestionConfirmations`。医生拒绝建议且不开方时，前端或应用服务调用质量反馈入口写入拒绝原因；若后端在用药建议页面提供“拒绝全部并记录”动作，也必须只写 `MedicationSuggestionDecision`、`AiInteractionRecord.confirmationStatus` 和 `QualityFeedbackRecord`，不创建处方。

`POST /api/ai/medication-suggest/{aiRecordId}/decisions` 由门诊医生调用，用于独立确认 AI 用药建议，覆盖“拒绝但不开方”的场景。请求字段包括 visitCaseId、aiRecordId、decisionMode、targetPrescriptionId 可选、createDraftIfAccepted 可选、幂等号和 decisions 数组；每个 decision 包含 suggestionItemId、decisionStatus=`ACCEPTED|MODIFIED|REJECTED|IGNORED`、finalDrugId 可选、finalDrugText 可选、剂量频次疗程用法可选、modifyReason、rejectReason、riskHandlingNote 和期望建议版本。状态校验为 aiRecordId 属于当前就诊且 scene=MEDICATION_SUGGESTION、当前医生有接诊或授权关系、建议项未被其他有效决策重复消费，若 targetPrescriptionId 存在则处方必须属于当前就诊且仍可编辑。响应字段包括 aiRecordId、confirmationStatus、decisionSummary、prescriptionId 可选、draftUpdated、createdPrescriptionDraft、qualityFeedbackIds、visitStage、availableActions、disabledReasons 和 stateVersion。全部 `REJECTED/IGNORED` 时不得创建处方，`prescriptionId=null`，只写 `MedicationSuggestionDecision`、更新 AI 确认状态并生成质量反馈；存在 `ACCEPTED/MODIFIED` 且 `createDraftIfAccepted=true` 时创建或更新处方草稿并写入来源建议映射。典型 409 包括建议版本变化、suggestionItemId 不存在、处方不可编辑、旧决策已确认且不允许覆盖、目标处方明细版本冲突、AI 记录不属于该就诊或已归档锁定。

`GET /api/doctor/quality/ai-adoptions` 由门诊医生调用。请求字段包括 visitCaseId、aiScene、adoptionStatus、relatedType、relatedId、autoGenerated、dateFrom、dateTo、page、size 和排序。响应字段包括 feedbackId、aiRecordId、本人处理过的 AI 建议、采纳状态、修改原因、风险处理结果、feedbackText、关联处方/病历/医嘱摘要、自动生成标志、可编辑截止时间、可补充说明标志和不可编辑原因。医生只能查询本人作为接诊医生、申请医生或处理人的记录。

`GET /api/doctor/quality/feedbacks` 由门诊医生调用。请求字段包括 visitCaseId、feedbackType、relatedType、adoptionStatus、autoGenerated、dateFrom、dateTo、page、size 和排序。响应字段包括 feedbackId、feedbackType、关联对象摘要、与本人就诊相关的患者评价摘要、AI 修改原因、病历草稿修改痕迹、appropriatenessWarning 摘要、feedbackText、处理状态、autoGenerated、editableUntil、availableActions 和反馈创建时间；不返回其他医生或全院统计。

### 处置执行接口

`GET /api/treatment/tasks` 由处置执行人员、允许代执行的门诊医生或管理员按授权调用。请求字段包括 status、date、departmentId、executorId、visitCaseId、patientKeyword、itemKeyword、page、size 和排序。`TREATMENT_OPERATOR` 默认只能查看本人科室或被授予的执行科室范围；跨科室授权人员可按授权 departmentId 查询；门诊医生只有在医生代执行配置开启时才能查看本人申请或本人接诊就诊下的可执行处置任务；管理员按授权范围查看全量。响应字段包括 taskId、taskNo、treatmentOrderId、visitCaseId、患者摘要、项目摘要、支付状态、执行状态、申请医生、执行科室、当前 executorId、接收时间、完成时间、availableActions 和 disabledReasons。只返回已支付且 `executionRequired=true` 的处置任务；`executionRequired=false` 的处置不进入任务队列，只能在处置记录或就诊概览中查看系统闭合结果。无角色或越权查询返回 403，筛选到不存在任务返回空页，指定无权访问的任务返回 403。

`POST /api/treatment/tasks/accept` 由处置执行人员调用；医生代执行模式下也可由接诊医生调用。请求字段包括 taskId、幂等号和可选期望版本号。后端从当前 JWT 取得 executorId，校验角色为 `TREATMENT_OPERATOR` 且员工启用、任务执行科室在员工授权范围内，或角色为 `OUTPATIENT_DOCTOR` 且医生代执行配置允许并满足本人就诊或本人申请范围。响应字段包括任务状态、执行人员、执行科室、接收时间、订单状态和可执行动作。无授权返回 403；任务非待执行、已被他人接收、订单未支付、退款中、已取消或已完成返回 409；重复接收同一幂等号返回既有结果。

`POST /api/treatment/execution/save` 由已接收任务的处置执行人员调用；教学简化模式下也可允许接诊医生调用。请求字段包括 taskId、执行说明、材料使用摘要、执行时间、附件引用可选、幂等号和期望版本号可选；仅在兼容旧前端或医生端直接执行模式下允许传 treatmentOrderId，后端必须确认该处置 `executionRequired=true` 且存在或可系统接收任务。响应字段包括 executionRecordId、treatmentOrderStatus、taskStatus、executorId、executorRole、visitStage、archiveCompletenessChanged 和可执行动作。执行保存角色矩阵为：`TREATMENT_OPERATOR` 只能保存本人已接收且在授权执行科室内的任务；启用医生代执行时，接诊医生可自动接收并保存本人就诊范围内未被他人接收的任务；管理员默认不可替代执行，只能更正、作废或查看，除非配置允许管理员补录并强制填写补录原因。无角色或跨科室无授权返回 403；任务未接收、已被他人接收、订单未支付、退款中、已完成、版本冲突或 `executionRequired=false` 返回 409。`executionRequired=false` 处置调用该接口提示其已由系统记录完成；若允许医生补充说明，应通过处置补充记录或病案补充接口完成，而不是再创建执行任务。

`POST /api/treatment/cancel-or-refund` 由门诊医生、收费员或管理员按状态调用，作为处置旧路径或语义化别名保留。请求字段包括 treatmentOrderId、原因、期望操作、幂等号和期望版本号；内部必须委托 `POST /api/orders/treatment/{orderId}/cancel-or-refund`，响应结构与统一医嘱撤回接口一致。未支付处置直接取消费用；`executionRequired=true` 且已支付未执行进入退费并取消任务；`executionRequired=false` 处置支付后已经系统完成，默认按已完成处置处理，退费必须走人工审核或管理员配置允许的已完成退费流程，不得简单取消系统闭合记录；已执行处置默认禁止退费，返回 409 或进入人工审核状态。

### 处方接口

`GET /api/prescription/templates` 由医生调用，返回公共、科室和个人模板列表及药品明细摘要。

`POST /api/prescription/templates/personal` 由门诊医生调用，用于新增本人个人处方模板。请求字段包括模板名称、诊断关键词、药品明细、剂量、频次、疗程、用法和备注。响应字段包括 templateId、templateNo、scope=PERSONAL、ownerDoctorId、启用状态和明细快照。后端从当前 JWT 取得 ownerDoctorId，禁止传入他人医生 id；模板明细引用药品时必须校验药品启用且可用于新处方。

`PUT /api/prescription/templates/personal/{templateId}` 由模板所有医生调用，用于编辑本人个人模板。请求字段与新增一致。状态校验为模板 scope 必须为 PERSONAL 且 ownerDoctorId 等于当前医生；公共模板和科室模板只能由管理端维护。编辑模板只影响后续套用，不回写历史处方。

`PATCH /api/prescription/templates/personal/{templateId}/enabled` 由模板所有医生调用，用于停用或重新启用本人个人模板。停用后不可新套用，历史处方仍保留 sourceTemplateId 和处方明细药品快照。

`POST /api/prescription/templates/personal/from-prescription` 由门诊医生调用，用于从本人已确认或草稿处方保存为个人模板。请求字段包括 prescriptionId、模板名称和诊断关键词可选。后端校验处方属于当前医生可访问范围，复制处方药品、剂量、频次、疗程和用法到模板明细；价格不作为模板结算真相，套用时重新读取当前药品目录并生成处方明细价格快照。

`POST /api/prescription/create` 由门诊医生调用。请求字段包括 visitCaseId、diagnosisId、模板 id 可选、sourceAiRecordId 可选、`medicationSuggestionConfirmations` 可选、药品明细、备注、是否自动 AI 审核。`medicationSuggestionConfirmations` 中每项包含 `suggestionItemId`、医生决策状态、最终药品明细引用或文本建议、修改原因、拒绝原因、风险处理说明和幂等号；状态为 `ACCEPTED` 或 `MODIFIED` 的建议可生成处方草稿明细，`REJECTED` 只写 AI 采纳反馈。响应字段包括 prescriptionId、status、aiReviewId 可选、aiReviewStatus、AI 失败原因可选、用药建议确认摘要、质量反馈写入结果和可执行动作。若 sourceAiRecordId 来自用药建议，处方记录保存 AI 建议采纳状态，处方明细保存来源 `suggestionItemId`、采纳状态、修改原因、拒绝原因和风险处理说明；从建议生成处方草稿或正式处方时自动写入 `QualityFeedbackRecord`。自动 AI 审核成功时写入 `aiReviewRecordId` 并进入 `AI_REVIEWED`；AI 审核失败、超时或解析失败时处方保持 `DRAFT`，`aiReviewStatus=FAILED`，写入失败的 `AiInteractionRecord`，前端只允许重新审核、编辑处方或按配置发起降级确认，不得自动确认，也不得返回未定义的处方审核失败状态。

`PUT /api/prescription/{prescriptionId}` 由门诊医生调用，用于更新可编辑处方草稿和 AI 审核失败后的可编辑处方。请求字段包括 diagnosisId 可选、sourceTemplateId 可选、replaceItems 标志、药品明细增删改集合、备注、medicationSuggestionConfirmations 可选、expectedDetailVersion、expectedDetailHash 可选和幂等号。状态校验为处方属于当前医生可访问就诊，且 `PrescriptionStatus` 为 `DRAFT`、`AI_REVIEW_PENDING`、`AI_REVIEWED` 但尚未确认，或 AI 审核失败后仍可编辑；处方已确认待支付、已支付、发药中、已发药、已撤回或病案归档锁定时返回 409。更新成功必须递增 `detailVersion`、重算 `aiReviewDetailHash`、清空或标记旧 `aiReviewRecordId` 失效、将 `aiReviewStatus` 置为 `EXPIRED` 或 `NOT_CHECKED`，并更新处方明细来源模板和用药建议决策。响应字段包括 prescriptionId、prescriptionStatus、detailVersion、detailHash、aiReviewStatus、invalidatedAiReviewId 可选、paymentStatus、visitStage、availableActions、disabledReasons 和 stateVersion。典型 409 包括明细版本冲突、药品停用或不可发药、模板已停用、旧 AI 审核基线不匹配、处方已确认或已支付、存在并发更新。

`DELETE /api/prescription/{prescriptionId}` 或 `POST /api/prescription/{prescriptionId}/discard` 由门诊医生调用，用于确认前删除草稿。请求字段包括 discardReason、expectedDetailVersion 和幂等号。只允许 `DRAFT`、AI 审核失败或未确认的 `AI_REVIEWED` 草稿；成功后处方进入 `WITHDRAWN` 或 `DISCARDED` 的内部草稿终态，并取消未绑定支付的草稿明细，不影响已写入的 AI 用药建议决策和质量反馈。响应字段包括 prescriptionId、prescriptionStatus=WITHDRAWN、visitStage、availableActions 和 stateVersion。已确认、已生成费用、已支付、发药中或已归档返回 409，并提示使用撤回/退款流程。

`POST /api/prescription/{prescriptionId}/withdraw` 由门诊医生、收费员或管理员按状态调用，用于撤回已创建处方。请求字段包括 withdrawReason、expectedPrescriptionVersion 或 expectedDetailVersion、expectedAction=`DISCARD_DRAFT|CANCEL_UNPAID|REFUND_PAID|AUTO`、幂等号和可选 refundReason。未确认草稿撤回等价于 discard；已确认但未支付处方取消 `PaymentRecord(PRESCRIPTION, prescriptionId)`、处方进入 `WITHDRAWN`、`paymentStatus=CANCELLED`，并按剩余子流程重算 `VisitCaseStage`；已支付未发药处方不能普通撤回，必须创建 `RefundRecord` 并取消或锁定 `DispenseRecord(PENDING/PREPARING)`，响应返回 `refundStatus` 和退款待处理动作；已发药处方必须走药房退药，不允许该接口撤回。响应字段包括 prescriptionId、prescriptionStatus、paymentRecordId 可选、paymentStatus、refundRecordId 可选、refundStatus 可选、dispenseRecordId 可选、dispenseStatus 可选、visitStage、availableActions、disabledReasons、refreshTargets 和 stateVersion。典型 409 包括处方已支付且已发药、退药或退款处理中、处方已撤回、支付状态变化、AI 审核或明细版本冲突、病案已归档且禁止普通撤回、重复幂等号以外的并发撤回。

模板套用规则为：公共模板和科室模板只读来自管理端，个人模板只读当前医生本人；套用时校验模板启用、药品目录仍存在、药品未停用且可发药。处方明细保存药品名称、规格、单位和当前单价快照；模板中的剂量、频次、疗程和用法作为草稿默认值，医生确认前可调整。历史处方只引用来源模板 id 和药品快照，不因模板编辑、停用、药品价格调整或药品停用而变化。

`POST /api/prescription/check` 由门诊医生调用。请求字段包括 visitCaseId、prescriptionId 或草稿明细、处方明细版本可选、处方明细哈希可选和触发来源。传入 prescriptionId 时，后端必须读取当前处方明细生成审核基线，持久化 `AiInteractionRecord(PRESCRIPTION_REVIEW)`，并回写处方的 `aiReviewRecordId`、`aiReviewCheckedAt`、`aiReviewBaselineVersion` 或 `aiReviewDetailHash`；若只传草稿明细，则只返回可展示审核结果，不得把记录绑定到不存在或不一致的处方。响应字段包括 aiRecordId、aiReviewStatus、风险等级、相互作用、禁忌、调整建议、人工确认状态、降级标志、失败原因可选、审核基线版本或明细哈希、是否已绑定处方和可执行动作。AI 调用失败或解析失败时 `AiInteractionRecord.callStatus/parseStatus` 记录失败，处方若已存在则保持 `DRAFT` 或原可编辑状态，当前有效审核引用不得指向不匹配或不可用结果；前端按钮状态为“重新审核”“编辑处方”，强制审核模式下“确认处方”禁用并展示失败原因。

`POST /api/prescription/confirm` 由门诊医生调用。请求字段包括 prescriptionId、aiReviewRecordId 可选、AI 风险处理说明可选、aiReviewBypassed 标志、bypassReason 可选、degradedAiRecordId 可选和幂等号。强制审核模式下，后端必须校验处方存在有效 `aiReviewRecordId` 或请求显式传入属于该处方的最新 `aiReviewRecordId`，且该审核记录的基线版本或明细哈希等于当前处方明细；AI 审核状态为通过、低风险可接受，或高风险已填写人工处理说明。无审核记录、`aiReviewStatus=FAILED`、审核结果已过期、审核记录不属于当前处方或处方明细在审核后变更时返回 409 并要求重新审核。降级模式下，只有 AI 服务失败、紧急手动或教学配置允许时才接受 `aiReviewBypassed=true`，并要求填写 bypassReason、degradedAiRecordId 或人工风险处理说明，写入处方审计和质量反馈，并把 `PrescriptionAiReviewStatus` 视图呈现为 `BYPASSED`。确认成功必须写入 `confirmedAt`、`confirmedBy` 和确认摘要，并同步生成处方费用；对外持久状态直接进入 `PAYMENT_PENDING`，响应字段包括 `prescriptionStatus=PAYMENT_PENDING`、paymentRecordId、paymentStatus=UNPAID、AI 审核或绕过摘要、用药建议采纳摘要和可执行动作。高风险审核结果要求填写处理说明。

`GET /api/prescription/list` 由医生、患者、药房人员或管理员按授权调用。请求字段支持 visitCaseId、patientId、doctorId、status、dateFrom、dateTo、riskLevel 和分页。响应字段包括处方主信息、患者和医生摘要、诊断摘要、药品明细快照摘要、AI 审核摘要、风险等级、支付记录摘要、发药记录摘要和可执行动作。患者角色自动限定本人，药房角色默认限定已支付或待发药处方。

`GET /api/prescription/detail` 由医生、患者、药房人员或管理员按授权调用。请求字段包括 prescriptionId。响应字段包括处方主信息、完整药品明细快照、诊断和检查检验摘要、AI 审核详情、风险处理说明、支付记录、发药记录、退药记录、状态流转摘要和可执行动作。患者侧详情是该能力的授权过滤视图。

### 医技端接口与 AI 初步报告

`GET /api/medical-tech/tasks` 由检查医生或检验医生调用。请求字段包括 type、status、date。响应字段包括 taskId、orderType、orderId、项目、患者摘要、支付状态、任务状态、订单状态、AI 初步报告标记和订单版本号。只返回已支付且已创建任务的检查或检验，前端不能直接从订单列表保存结果。

`POST /api/medical-tech/tasks/accept` 由医技人员调用。请求字段包括 taskId 和幂等号。响应字段包括任务状态、执行人员、接收时间和订单状态。状态校验为任务待执行；重复接收同一幂等号返回既有结果，其他人员重复接收或已取消任务返回 409。

`POST /api/ai/tech-report` 由检查医生或检验医生调用。请求字段使用统一 `TechReportGenerateRequest`。响应字段使用 `TechReportGenerateResult`，包括 aiRecordId、初步报告、结构化观察、风险提示、建议复核点、解析状态、置信度、人工确认状态和降级标志。

`POST /api/medical-tech/exam-result/save` 和 `POST /api/medical-tech/lab-result/save` 由对应角色调用。请求字段包括 taskId、orderId、orderVersion、报告文本、结构化指标或附件引用、AI 初步报告 id 可选和幂等号。响应字段包括 resultId、结果状态、taskStatus、orderStatus、回流状态、visitOverviewRefreshRequired 和结果版本号。状态校验为任务已接收或执行中、订单处于 `TASK_CREATED` 或 `IN_PROGRESS`、orderId 与 task 绑定一致；保存最终结果时在同一事务中把结果、任务和订单都推进为完成态。重复提交同一幂等号返回既有结果；任务已完成但幂等号不同、订单版本变化、任务取消或退款中返回 409。

`POST /api/medical-tech/result/correct` 由医技人员调用。请求字段包括 resultId、更正内容、更正原因。响应字段包括新 resultId、版本号、更正标记和病案补充状态。已归档病案允许追加更正，但不覆盖原结果。

`GET /api/tech/quality/ai-adoptions` 由检查医生或检验医生调用。请求字段包括 orderType、taskId、visitCaseId、aiScene、adoptionStatus、autoGenerated、dateFrom、dateTo、page、size 和排序。响应字段包括 feedbackId、aiRecordId、本人处理过的 AI 初步报告、采纳或修改状态、修改原因、riskHandlingResult、feedbackText、最终报告摘要、关联任务摘要、自动生成标志、editableUntil、可补充说明标志和不可编辑原因。

`GET /api/tech/quality/feedbacks` 由检查医生或检验医生调用。请求字段包括 taskId、visitCaseId、feedbackType、relatedType、adoptionStatus、autoGenerated、dateFrom、dateTo、page、size 和排序。响应字段包括 feedbackId、feedbackType、任务摘要、结果摘要、本人相关报告反馈、AI 初步报告处理反馈、质量说明、autoGenerated、editableUntil、availableActions 和不可编辑原因，不提供全量统计。

### 药房、收费和发票接口

`GET /api/pharmacy/dispense/list` 由药房人员调用。请求字段包括 status、dateFrom、dateTo、patientKeyword、prescriptionNo、departmentId、doctorId、stockState、分页和排序。响应字段包括 dispenseRecordId、prescriptionId、prescriptionNo、visitCaseId、患者摘要、医生科室摘要、支付记录摘要、处方明细快照、库存校验结果、可发药标志、不可发药原因、发药状态、退药状态和可执行动作。药房待发药列表以 `DispenseRecord` 为主查询；正常情况下处方支付成功后必有 `DispenseRecord(PENDING)`，若发现已支付处方缺失待发药记录，应由后台补偿任务或列表查询前的幂等修复逻辑补建，而不是在前端使用处方状态临时推导。

`POST /api/pharmacy/dispense/confirm` 由药房人员调用。请求字段包括 dispenseRecordId、药师 staffId 从当前用户取得、幂等号、发药备注和可选库存校验确认标记；兼容旧前端传 prescriptionId 时，后端只能按 prescriptionId 幂等查找或创建 `DispenseRecord(PENDING)` 后再执行确认，并在响应中返回正式 dispenseRecordId。响应字段包括 dispenseRecordId、prescriptionStatus、dispenseStatus、库存扣减结果、缺药明细、不可发药明细、支付状态、发药时间和后续动作。状态校验为处方已支付且待发药记录处于 `PENDING` 或 `PREPARING`；重复提交同一幂等号返回既有发药结果；处方已发药但幂等号不同返回 409。库存不足或药品不可发药时返回 409，并携带缺药或不可发药明细。教学范围默认不支持部分发药，任一明细不可发药则整张处方不能确认发药。

`POST /api/pharmacy/return` 由药房人员调用。请求字段包括 dispenseRecordId、退药类型、退药原因、退药明细可选和幂等号。响应字段包括 returnRecordId、dispenseStatus、prescriptionStatus、库存回补结果、退款建议、refundTriggered、paymentRecordId、refundRecordId 可选和后续动作。教学核心范围默认仅支持整张处方退药，退药类型只能为 `FULL_RETURN`，请求带 `PARTIAL_RETURN` 或退药明细少于整张处方时返回 409 或在未实现扩展时返回 501；响应中 `prescriptionStatus` 只能返回 `RETURNED` 或保持原状态并展示退药冲突原因，不得返回未定义的部分退药处方状态。未发药退药、重复退药、已归档且禁止退药的病案返回 409。退药事实先写入 `PharmacyReturnRecord`，退款通过统一 `RefundRecord` 表达：自动模式创建退款申请，手动模式只返回需收费员处理的退款建议。若课程要求部分退药，必须显式开启配置并补充处方状态、患者处方和取药视图、病案归档、退款金额计算和库存回补的明细级契约。

`GET /api/invoices` 由患者、收费员或管理员调用。请求字段包括 patientId、visitCaseId、paymentRecordId、dateFrom、dateTo 和分页。响应字段包括 invoiceId、发票号、金额、支付记录摘要、开票状态、补打次数、开票时间和可补打标志。患者只能查询本人发票。

`GET /api/invoices/{invoiceId}` 由患者、收费员或管理员调用。响应字段包括发票主信息、支付明细、业务对象摘要、补打历史和作废状态。

`POST /api/invoices/{invoiceId}/reprint` 由患者、收费员或管理员按配置调用。请求字段包括补打原因。响应字段包括 invoiceId、补打次数、补打时间和模拟打印号。若课程裁剪补打能力，应保留该接口为 501 或返回“不支持补打，仅展示模拟发票号”的范围边界；本方案建议实现模拟补打记录。

`GET /api/admin/payments/settlement` 和 `POST /api/admin/payments/settlement` 用于日结查询和生成，管理员和收费员均可按授权访问；收费员只能查看和生成本人或授权收款范围的日结，管理员可查看全量。失败包括日期重复日结 409。

`GET /api/cashier/settlement` 和 `POST /api/cashier/settlement` 可作为收费员端语义化别名，内部委托同一日结应用服务。若实现只保留 `/api/admin/payments/settlement`，则必须在 API client 和后端授权中明确 `CASHIER` 角色可访问该接口，避免前端收费员工作台缺少入口。

### 管理端基础资料接口

管理端接口统一要求当前角色为管理员；只允许授权管理员新增、编辑、启停基础资料。分页列表统一请求字段包括 page、size、keyword、enabled、code、name、createdDateFrom、createdDateTo 和模块特定筛选项；统一响应字段包括 records、total、page、size。新增和编辑失败时，参数缺失或格式错误返回 400，角色不足返回 403，编码或账号唯一约束冲突返回 409，启停对象被当前新业务引用导致状态冲突返回 409。

`GET /api/admin/departments`、`GET /api/admin/departments/{id}`、`POST /api/admin/departments`、`PUT /api/admin/departments/{id}`、`PATCH /api/admin/departments/{id}/enabled` 维护科室。科室编码唯一；停用科室前校验是否存在未来排班、待接诊挂号、未完成医嘱或启用员工归属。历史挂号、病案、处方和费用保留科室名称快照，允许继续查看。

`GET /api/admin/staff`、`GET /api/admin/staff/{id}`、`POST /api/admin/staff`、`PUT /api/admin/staff/{id}`、`PATCH /api/admin/staff/{id}/enabled` 维护员工和医生。筛选字段包括 role、departmentId、doctorTitle、registrable、treatmentExecutable、executeDepartmentId、crossDepartmentAuthorized、enabled、keyword、page 和 size，其中 role 匹配 `staffRoleSet` 而不是单值字段。表单字段包括工号、姓名、手机号、角色集合、资质集合、默认科室、每角色授权科室范围、职称、擅长、可挂号、可执行处置标志、授权执行科室集合、是否允许跨科室执行、是否允许医生代执行配置引用、关联账号角色同步策略和启停。员工工号唯一；医生停用后不可新排班和新挂号，处置执行人员停用后不可接收或保存新处置任务，历史执行记录保留人员快照；存在未来有效排班、未完成挂号或本人已接收未完成处置任务时停用返回 409 或要求先处理任务。`TREATMENT_OPERATOR` 必须存在于员工资质集合并关联启用账号角色，不能只在前端用普通医生模拟。若管理员从员工档案移除某业务角色，但账号仍保留启用 `RoleAssignment`，接口返回 409 或要求同时停用对应账号角色；若只停用账号角色，不删除员工资质，历史业务和后续重新授权不受影响。

`GET /api/admin/schedules`、`GET /api/admin/schedules/{id}`、`POST /api/admin/schedules`、`PUT /api/admin/schedules/{id}`、`PATCH /api/admin/schedules/{id}/enabled` 维护医生排班。筛选字段包括 doctorId、departmentId、dateFrom、dateTo、timeSlot、remainingOnly。医生、科室必须启用；同一医生同一日期时段唯一；已产生挂号的排班禁止删除，只允许停用未被预约的剩余号源或调整未来未预约号源。

`GET /api/admin/drugs`、`GET /api/admin/drugs/{id}`、`POST /api/admin/drugs`、`PUT /api/admin/drugs/{id}`、`PATCH /api/admin/drugs/{id}/enabled` 维护药品。筛选字段包括 drugCategory、stockState、dispensable、priceMin、priceMax。药品编码唯一；编辑价格后仅影响新处方和新费用，历史处方明细保留药品名称、规格、单位和单价快照；停用或设为不可发药后不能进入新处方，已支付待发药处方按处方明细快照展示并由药房库存规则决定是否可发药。

`GET /api/admin/examination-items`、`GET /api/admin/examination-items/{id}`、`POST /api/admin/examination-items`、`PUT /api/admin/examination-items/{id}`、`PATCH /api/admin/examination-items/{id}/enabled` 维护检查项目。筛选字段包括 executeDepartmentId、priceMin、priceMax。项目编码唯一；价格变更只影响新检查费用，历史订单保留项目名称和价格快照；停用后不可新开单，历史结果仍可归档。

`GET /api/admin/lab-test-items`、`GET /api/admin/lab-test-items/{id}`、`POST /api/admin/lab-test-items`、`PUT /api/admin/lab-test-items/{id}`、`PATCH /api/admin/lab-test-items/{id}/enabled` 维护检验项目。规则与检查项目一致，额外可筛选 specimenType。

`GET /api/admin/treatment-items`、`GET /api/admin/treatment-items/{id}`、`POST /api/admin/treatment-items`、`PUT /api/admin/treatment-items/{id}`、`PATCH /api/admin/treatment-items/{id}/enabled` 维护处置项目。筛选字段包括 executeDepartmentId、requiresExecution、priceMin、priceMax、appropriatenessTag 和 enabled。表单字段应包含执行科室、是否需要人工执行、适用场景摘要、低价值或不推荐场景摘要、演示合理性标签和价格。价格快照写入处置订单和费用记录；执行科室快照决定支付后任务归属；停用后不可新申请，历史处置记录可查。

`GET /api/admin/prescription-templates`、`GET /api/admin/prescription-templates/{id}`、`POST /api/admin/prescription-templates`、`PUT /api/admin/prescription-templates/{id}`、`PATCH /api/admin/prescription-templates/{id}/enabled` 维护公共和科室处方模板。筛选字段包括 scope、departmentId、ownerDoctorId、enabled、diagnosisKeyword。模板编码或同范围模板名称唯一；模板明细引用启用药品；模板停用后不可新套用，历史处方保留来源模板 id 和药品快照。

`GET /api/admin/knowledge-entries`、`GET /api/admin/knowledge-entries/{id}`、`POST /api/admin/knowledge-entries`、`PUT /api/admin/knowledge-entries/{id}`、`PATCH /api/admin/knowledge-entries/{id}/enabled` 维护知识库条目。筛选字段包括 category、tag、source、version、enabled。条目编码和版本组合唯一；停用只影响新 RAG 检索，历史 AI 调用保留知识库版本引用。

`GET /api/admin/accounts`、`GET /api/admin/accounts/{id}`、`POST /api/admin/accounts`、`PUT /api/admin/accounts/{id}`、`PATCH /api/admin/accounts/{id}/status`、兼容 `PATCH /api/admin/accounts/{id}/enabled`、`PUT /api/admin/accounts/{id}/roles`、`PATCH /api/admin/accounts/{id}/roles/{role}/enabled` 维护账号和角色。用户名和手机号唯一；角色枚举包括 PATIENT、OUTPATIENT_DOCTOR、EXAM_DOCTOR、LAB_DOCTOR、PHARMACIST、ADMIN、CASHIER、TREATMENT_OPERATOR；账号状态枚举为 ENABLED、DISABLED、LOCKED。`/status` 负责启用、停用、锁定和解锁；`/enabled` 仅作为布尔启停兼容入口，只在 ENABLED 与 DISABLED 间切换。停用或锁定账号后新 token 不可签发，既有请求返回 403；停用角色后该角色不能作为 activeRole，默认角色被停用时必须重选。修改角色不删除历史业务记录，只影响后续授权。

### 质量反馈接口

`POST /api/quality/patient-feedback` 由患者调用。请求字段包括 visitCaseId、评分、反馈类型、`feedbackText` 和匿名标记可选。响应字段包括 feedbackId、score、feedbackText、可编辑截止时间和统计刷新标记。患者只能评价本人已接诊或已完成就诊；同一就诊同一反馈类型默认只允许一条可编辑记录，重复提交返回 409 或按配置覆盖草稿。

`POST /api/quality/ai-adoption` 由医生、医技人员或药房人员在处理 AI 建议后调用，也可由应用服务自动生成。请求字段包括 aiRecordId、visitCaseId、关联对象类型、关联对象 id、采纳状态、modifyReason、riskHandlingResult 和可选 `feedbackText`。响应字段包括 feedbackId、采纳状态、modifyReason、riskHandlingResult、feedbackText 和统计刷新标记。采纳状态包括 ACCEPTED、MODIFIED、REJECTED、IGNORED、FAILED_FALLBACK；自动生成记录标记 autoGenerated=true，人工补充原因后转为可审计反馈。患者评价场景主要使用 score 和 feedbackText；AI 采纳场景主要使用 adoptionStatus、modifyReason、riskHandlingResult，必要时用 feedbackText 保存补充说明。

`PATCH /api/quality/{feedbackId}` 由患者本人、相关医生、相关医技人员或管理员按授权补充维护反馈。请求字段包括 score 可选、feedbackText 可选、adoptionStatus 可选、modifyReason 可选、riskHandlingResult 可选、appendMode 可选、补充原因和期望版本号。患者只能在 `editableUntil` 前修改本人患者评价的 score 和 feedbackText；医生只能补充本人接诊、本人申请医嘱或本人处方相关 AI 采纳记录；医技人员只能补充本人任务或结果相关 AI 初步报告反馈；管理员可补充处理说明但不应伪装为原提交人。自动生成记录允许在首次人工补充时覆盖空的 modifyReason、riskHandlingResult 或 feedbackText，并保留 autoGenerated=true 与 supplemented=true；已有人工内容默认追加补充，不静默覆盖，除非 appendMode=false 且当前角色有覆盖权限。必填规则为 MODIFIED 必须有 modifyReason，REJECTED 必须有 reject 或 modifyReason 类说明，高风险处理必须有 riskHandlingResult，患者评分超出范围返回 400。超过编辑期限、版本冲突、反馈已归档锁定、关联对象状态不允许修改或非本人/非授权范围返回 409 或 403。

`GET /api/admin/quality/feedbacks` 由管理员调用。请求字段包括 feedbackType、visitCaseId、patientId、staffId、aiScene、adoptionStatus、dateFrom、dateTo、autoGenerated 和分页。响应字段包括反馈主信息、角色、关联对象摘要、评分、feedbackText、采纳状态、modifyReason、riskHandlingResult、是否自动生成、可编辑性和创建时间。该接口是管理端全量列表入口，不给患者、医生或医技端复用；患者、医生、医技端必须走各自 `/api/quality/patient-feedbacks`、`/api/doctor/quality/*`、`/api/tech/quality/*` 授权入口。

`GET /api/admin/quality/statistics` 由管理员调用。请求字段包括 dateFrom、dateTo、departmentId、doctorId、aiScene 和 feedbackType。响应字段包括患者平均评分、反馈数量、AI 建议采纳率、修改率、拒绝率、高风险处理率和按场景分组统计。

`GET /api/admin/quality/ai-adoption-rate` 由管理员或教学答辩统计页面调用。请求字段包括 aiScene、departmentId、doctorId、dateFrom、dateTo。响应字段包括 scene、totalCount、acceptedCount、modifiedCount、rejectedCount、fallbackCount、adoptionRate 和趋势数据。

### 病历与病案归档接口

`POST /api/medical-record/generate` 由门诊医生调用。请求字段包括 visitCaseId、补充说明。响应字段包括 draftId、结构化病历字段、原始文本、parseStatus、draftEditStatus、confirmationStatus、aiRecordId、降级标志。该接口只创建或更新 `MedicalRecordDraft`，不创建正式 `MedicalRecord`。

`POST /api/medical-record/save` 由门诊医生调用。请求字段包括 visitCaseId、draftId 可选、结构化病历字段。响应字段包括 medicalRecordId、medicalRecordStatus、draftEditStatus 可选、confirmationStatus 可选、病案完整性变化和可执行动作。若传入 draftId，保存成功后把草稿置为 `CONFIRMED` 并关联 confirmedMedicalRecordId；若未传 draftId，则直接保存手工正式病历。正式 `MedicalRecord.status` 只能为 `SAVED`、`ARCHIVED`、`AMENDED` 或 `VOIDED`，不得返回草稿编辑态。

`GET /api/medical-record/drafts/{draftId}` 由接诊医生或授权管理员调用，患者不可访问未确认草稿。响应字段包括 draftId、visitCaseId、结构化草稿、原始文本、parseStatus、draftEditStatus、confirmationStatus、aiRecordId、createdAt、updatedAt、lockedBy、lockExpiresAt、confirmedMedicalRecordId、是否可编辑和不可编辑原因。草稿已确认时返回只读详情和正式病历引用；草稿过期时返回只读详情或可复制为新草稿动作；草稿不属于当前医生可访问范围返回 403。

`GET /api/medical-record/drafts?visitCaseId=...` 由接诊医生调用，用于刷新后恢复长流程。响应字段包括当前可恢复草稿摘要、历史草稿列表、每个草稿的状态、更新时间、AI 来源、编辑锁状态和恢复动作。若存在已确认正式病历，则可恢复草稿列表只读展示，不允许覆盖正式病历；若存在其他医生持有未过期编辑锁，返回锁持有人摘要和剩余时间。

`GET /api/medical-record/list` 支持医生、患者和管理员按授权查询正式病历列表。请求字段包括 patientId、patientKeyword、visitCaseId、doctorId、departmentId、recordStatus、archiveStatus、dateFrom、dateTo、hasAiDraft、page、size 和排序。医生默认只能查询本人接诊或授权科室范围内的就诊，患者只能查询本人且已保存的正式病历，管理员可按授权范围查询全量；未确认草稿不进入该列表。响应字段包括 medicalRecordId、visitCaseId、visitNo、患者摘要、医生科室摘要、就诊时间、诊断摘要、正式病历状态、归档状态、来源草稿摘要、AI 生成标志、最后更新时间、补充标记和可执行动作。分页规则与统一分页模型一致，默认按就诊时间倒序；患者越权返回 403，指定筛选对象不存在返回 404 或空列表需在接口规范中固定。

`GET /api/medical-record/detail` 支持医生、患者和管理员按授权查看正式病历详情。请求字段包括 medicalRecordId 或 visitCaseId，二者至少传一个；同时传入时必须一致。响应字段包括 medicalRecordId、visitCaseId、visitNo、患者摘要、医生科室摘要、正式结构化病历字段、诊断记录引用、检查检验结果摘要、处置摘要、处方和发药摘要、来源 draftId、来源 AI 记录摘要、AI 原稿与人工修改摘要按角色可见、medicalRecordStatus、archiveStatus、archiveId 可选、归档后补充摘要、版本或修订摘要、可执行动作和不可执行原因。医生侧可看到来源草稿、修改痕迹和归档动作；患者侧只看到正式病历、诊疗摘要和归档状态，不返回未确认草稿、内部备注或质量反馈；管理员侧可查看审计摘要。无正式病历返回 404 或业务空态，病案已归档但需修订时只返回追加修订动作，不允许静默覆盖。

`GET /api/case-archive/{visitCaseId}` 由接诊医生、管理员或患者本人按授权调用。响应字段包括归档状态、归档摘要、资料完整性标记、缺失项列表、各子流程摘要、归档后补充列表、归档时间、归档人和可执行动作。患者侧只读。若 `VisitCase.archiveStatus=CANCELLED` 或 `NOT_REQUIRED`，响应返回只读取消或无需归档摘要、canArchive=false、可执行动作为空，并说明该就诊不进入病案待归档队列；若实现未创建 `CaseArchive` 行，也必须从 `VisitCase.archiveStatus` 构造一致响应。

`POST /api/case-archive/check` 由接诊医生或管理员调用。请求字段包括 visitCaseId。响应字段包括 canArchive、archiveStatus、completenessFlag、missingItems、blockingItems、warningItems、子流程状态摘要和建议动作。缺失正式病历、未完成订单、待退款、未发药处方等返回 canArchive=false。

`POST /api/case-archive/archive` 由接诊医生或管理员调用。请求字段包括 visitCaseId、确认说明和幂等号。响应字段包括 archiveId、archiveStatus、archivedAt、archivedBy 和归档摘要。状态校验为完整性检查通过且版本未变化；若检查后状态变化返回 409 并要求重新检查。

`POST /api/case-archive/supplement` 由接诊医生、医技人员或管理员按补充来源调用。请求字段包括 visitCaseId、关联对象类型、关联对象 id、补充原因和补充摘要。响应字段包括 supplementId、archiveStatus、supplementFlag 和病案详情刷新标记。未归档病案不需要补充记录，返回 409 或引导直接更新子流程。

## AI 请求响应模型

`TriageRequest` 包含 patientId、主诉、症状、病史、就诊诉求、年龄性别摘要和可选 RAG 上下文。`TriageResult` 包含推荐科室、推荐医生候选、紧急程度、推荐理由、建议就诊方式、置信度、原始文本、解析状态、降级原因、患者确认状态和 `ragTrace` 裁剪摘要。`ragTrace` 对患者默认只展示可读依据摘要，不暴露内部检索参数。

`DiagnosticAssistRequest` 包含 visitCaseId、预问诊摘要、初诊记录、患者过敏史、既往史和历史病历摘要。`DiagnosticAssistResult` 包含可能诊断列表、依据、风险提示、红旗症状说明、需排除情况、建议检查、建议检验、建议处置、低价值或不推荐项目提示、置信度、原始文本、解析状态和医生确认状态。每条建议明细必须带有稳定 suggestionItemId、建议类型、目录项目候选、推荐原因、临床目的、优先级、项目适应场景摘要、演示合理性 warning 和可编辑标记，供后续确认接口引用。

`OrderSuggestionRequest` 包含 visitCaseId、初诊记录、诊断假设和项目目录约束。`OrderSuggestionResult` 包含 aiRecordId、检查建议、检验建议、处置建议、推荐原因、优先级、不建议项目说明、项目适应场景摘要、AI 置信度、红旗症状说明、解析状态和医生采纳状态。`OrderSuggestionConfirmation` 表达医生对单条建议的 `ACCEPTED`、`MODIFIED` 或 `REJECTED` 决策，以及修改原因、拒绝原因、最终项目、临床目的、优先级、费用生成方式、overrideReason 和幂等号；该确认结果写回 AI 记录和质量反馈，但正式医疗对象仍由订单创建接口生成。

`TechReportGenerateRequest` 包含 taskId、orderType、visitCaseId、项目目录约束、检查观察文本、检验指标草稿、附件引用、患者摘要、申请目的和可选 RAG 上下文。`orderType` 区分 examination 与 lab-test；检查场景重点使用观察文本和附件引用，检验场景重点使用指标草稿和参考范围。

`TechReportGenerateResult` 包含 aiRecordId、scene、初步报告文本、结构化观察或指标解释、异常提示、风险提示、建议复核点、原始文本、解析状态、置信度、降级原因和医技人员确认状态。解析失败但原始文本可读时，前端展示原始文本并提示医技人员手动整理；外部服务不可用时返回空结构化字段和可手动继续提示。

`PrescriptionReviewRequest` 包含 visitCaseId、诊断、患者年龄性别、过敏史、检查检验结果摘要、处方药品明细。`PrescriptionReviewResult` 包含 aiRecordId、aiReviewStatus、风险等级、药物相互作用、禁忌提示、剂量频次建议、替代建议、必须人工说明项、原始文本、解析状态、失败原因可选和医生处理状态。失败、超时或解析失败只影响该结果和 `AiInteractionRecord`，不产生新的 `PrescriptionStatus`。

`MedicationSuggestionRequest` 包含 visitCaseId、诊断或诊断假设、主诉和初诊摘要、患者年龄性别、过敏史、既往史、检查检验结果摘要、当前医嘱、可选候选药品目录、禁用药品目录和 RAG 上下文。该模型用于处方创建前的辅助用药，不等同于处方审核。

`MedicationSuggestionResult` 包含 aiRecordId、候选药品列表、每个候选药品的稳定 `suggestionItemId`、推荐剂量、频次、疗程、用法说明、适用依据、禁忌和相互作用提示、风险等级、目录内外标记、替代药建议、需医生确认项、原始文本、解析状态、降级原因和医生采纳状态。若 AI 服务失败，返回空候选列表、degraded=true 和可手动开方提示；若候选药品不在目录中，只能作为文本建议展示，不能直接生成处方明细。

`MedicationSuggestionConfirmation` 表达医生对单条用药候选的 `ACCEPTED`、`MODIFIED`、`REJECTED` 或 `IGNORED` 决策，以及最终药品目录项、剂量频次疗程、修改原因、拒绝原因、风险处理说明和幂等号。该确认结果写回 `MedicationSuggestionDecision`、`AiInteractionRecord.confirmationStatus` 和 `QualityFeedbackRecord`；只有确认或修改确认才生成处方明细，且处方明细必须保留来源建议项、采纳状态和原因摘要。拒绝建议但不开方时只形成 AI 采纳反馈和质量反馈，不创建空处方。

`MedicalRecordGenerateRequest` 包含 visitCaseId、预问诊、最新有效初诊记录、检查检验结果、处置记录、当前有效诊断、处方、发药和医生补充说明。`MedicalRecordDraft` 包含主诉、现病史、既往史、体格检查、辅助检查、处置摘要、诊断、处理意见、处方摘要、随访建议、原始文本、解析状态、医生编辑状态、确认状态、编辑锁和过期时间。

AI 降级结果统一包含 `degraded=true`、可展示提示、可手动继续标志、失败原因分类和 aiRecordId。所有 AI 请求都写入 `AiInteractionRecord`，并通过 `scene` 与业务对象关联。启用 RAG 时，AI 记录必须同时写入 knowledgeVersion、retrievedEntryRefsJson、ragContextSummary 和 retrievalTraceRef；前端响应可按角色裁剪展示。患者端只展示医生确认后的依据摘要或通俗提示；医生和医技端可查看 ragContextSummary、知识条目标题和版本；管理员可查看 retrievedEntryRefsJson 与 retrievalTraceRef 用于追溯和质量排查。人工确认角色由场景决定：分诊为患者，诊断和处方为门诊医生，医技报告为检查医生或检验医生，病历为门诊医生。

## 前端结构设计

路由树建议以角色工作台组织：`/login`、`/workspace-select`、`/patient/register`、`/patient/home`、`/patient/triage`、`/patient/doctors`、`/patient/registrations`、`/patient/payments`、`/patient/refunds`、`/patient/treatments`、`/patient/prescriptions`、`/patient/dispenses`、`/patient/invoices`、`/patient/records`、`/patient/quality`；`/doctor/queue`、`/doctor/visit/:visitCaseId`、`/doctor/prescription/:visitCaseId`、`/doctor/medical-record/:visitCaseId`、`/doctor/cases`、`/doctor/templates`、`/doctor/quality`；`/tech/tasks`、`/tech/result/:taskId`、`/tech/quality`；`/treatment/tasks`；`/pharmacy/dispense`；`/cashier/payments`、`/cashier/refunds`、`/cashier/settlement`；`/admin/departments`、`/admin/staff`、`/admin/catalogs`、`/admin/schedules`、`/admin/accounts`、`/admin/templates`、`/admin/knowledge`、`/admin/payments`、`/admin/settlement`、`/admin/quality`。

Pinia store 包括 `authStore`、`patientStore`、`registrationStore`、`visitStore`、`orderStore`、`treatmentStore`、`paymentStore`、`refundStore`、`prescriptionStore`、`medicalRecordStore`、`caseArchiveStore`、`invoiceStore`、`aiStore`、`catalogStore`、`qualityStore` 和 `notificationStore`。Store 不作为业务真相，只缓存当前页面数据、loading、错误、分页和最近一次 AI 调用状态；刷新后通过 API 恢复。

API client 模块按后端分组：`authApi`、`patientApi`、`doctorApi`、`registrationApi`、`triageApi`、`consultationApi`、`visitApi`、`orderApi`、`treatmentApi`、`paymentApi`、`refundApi`、`invoiceApi`、`cashierApi`、`medicalTechApi`、`prescriptionApi`、`pharmacyApi`、`medicalRecordApi`、`caseArchiveApi`、`adminCatalogApi`、`aiApi`、`qualityApi`。Axios 拦截器自动携带 JWT，401 清理登录并跳转，403 展示无权限，409 展示状态已变化并触发刷新。

`authStore` 保存 token、accountId、profileId、roles、activeRole、patientId、staffId、departmentId、activeStaffRole、activeRoleScopeVersion、expiresAt 和 workspaceEntry。应用启动时先调用 `/api/auth/me`；多角色账号跳转 `/workspace-select` 并调用 `/api/auth/switch-role`；账号停用、token 过期、角色失效或员工资质范围变化时清空状态并重新获取工作台入口。

`registrationStore` 只缓存当前挂号列表分页、挂号详情、待支付 paymentRecordId 和 loading 状态。患者进入 `/patient/registrations` 时调用 `/api/registration/list`，进入详情或从支付页返回时调用 `/api/registration/{registrationId}`；若列表项 `paymentRequired=true` 且 `paymentStatus=UNPAID`，前端展示继续支付动作并跳转到 `paymentRecordId`；若支付成功响应已返回 visitCaseId 和 queueTicketNo，前端仍应刷新挂号详情确认 `QueueTicket` 已补偿完成，再进入候诊页或就诊概览。刷新或切换设备时不得依赖本地保存的 queueTicketNo。

角色守卫规则为患者只能访问 `/patient`，门诊医生访问 `/doctor`，检查医生和检验医生访问 `/tech`，处置执行人员访问 `/treatment` 或授权的医生端处置页，药房人员访问 `/pharmacy`，收费员访问 `/cashier`，管理员访问 `/admin`。多角色账号可在登录后选择工作台。后端仍必须二次校验角色。

关键页面到接口映射如下：患者 AI 分诊页调用 `/api/triage/consult` 和医生列表；挂号页调用医生列表、详情和挂号创建；患者挂号记录页调用 `/api/registration/list` 和 `/api/registration/{registrationId}` 恢复待支付、已支付候诊、已取消、退款中和已完成状态，若返回 `REGISTERED`/`QUEUE_TICKET_CREATE` 补偿中则只展示刷新、查看费用和联系客服；患者费用页调用 `/api/payment/list`、`/api/payment/{paymentRecordId}` 和支付，按业务对象跳转信息进入挂号、处置、处方、取药、发票或退款详情；患者退款页调用 `/api/refunds` 和退款详情；患者质量反馈页调用 `/api/quality/patient-feedback`、`/api/quality/patient-feedbacks` 和 `/api/quality/{feedbackId}`；患者处置记录页调用 `/api/patient/treatments`；患者处方页调用 `/api/patient/prescriptions` 和 `/api/patient/prescriptions/{prescriptionId}`；患者取药页调用 `/api/patient/dispenses` 和 `/api/patient/dispenses/{dispenseRecordId}`，按发药、退药和退款摘要展示状态，未支付处方不展示；患者发票页调用 `/api/invoices`、详情和补打；患者就诊记录页调用 `/api/patient/visit-records` 和 `/api/visit/{visitCaseId}/overview`；患者电子病历页调用 `/api/patient/medical-records` 和病历详情患者视图；医生队列页调用队列、叫号、过号、重叫、接诊和完成接诊，队列按钮完全依据后端 `availableActions`，不展示 `REGISTERED` 补偿中就诊；医生就诊工作台调用就诊概览、可执行动作、初诊保存、AI 辅助、医嘱创建、统一医嘱撤回、结果列表和诊断确认，医嘱创建 warning 由后端 appropriatenessWarnings 驱动覆盖原因弹窗；医生处方页调用模板、个人模板新增/编辑/停用/从处方保存、处方列表、详情、创建、草稿更新、草稿删除、撤回、AI 审核、用药建议独立确认和确认，AI 审核失败时按 `aiReviewStatus` 禁用确认并展示重试、编辑处方或降级确认动作；医生病历页调用病历生成、草稿列表、草稿详情、草稿恢复、病历保存、病历列表和病历详情；医生质量页调用 `/api/doctor/quality/ai-adoptions`、`/api/doctor/quality/feedbacks` 和 `/api/quality/{feedbackId}` 补充说明；医技任务页调用任务列表、接收、AI 初步报告和结果保存；医技质量页调用 `/api/tech/quality/ai-adoptions`、`/api/tech/quality/feedbacks` 和 `/api/quality/{feedbackId}`；处置任务页调用处置任务、接收、执行保存和统一医嘱撤回/退款申请，按钮依据角色矩阵和 `availableActions`；药房页调用待发药记录、发药和退药，发药确认以 dispenseRecordId 为主；收费员费用页调用 `/api/cashier/payments`、费用详情和 `/api/cashier/payments/{paymentRecordId}/confirm`，支持跳转退款、发票和日结；收费员退款页调用退款查询、确认、处理和人工关闭；收费员日结页调用 `/api/cashier/settlement` 或具备 `CASHIER` 授权的 `/api/admin/payments/settlement`；管理端费用页调用 `/api/admin/payments` 和详情，补偿异常页或挂号详情可调用 `/api/registrations/{registrationId}/queue-ticket/rebuild`；病案归档页调用就诊概览、病案详情、完整性检查、归档和补充，并过滤 `archiveStatus=CANCELLED/NOT_REQUIRED` 的就诊；管理员质量页只调用 `/api/admin/quality/*` 全量统计与列表，并可通过 `/api/quality/{feedbackId}` 追加处理说明；AI 调用页面统一展示 loading、失败降级、空状态、人工确认和重试。

管理端页面与基础资料接口映射为：`/admin/departments` 使用科室列表、详情、新增、编辑、启停接口，表单字段包含编码、名称、类型、位置、排序和启停，停用提示展示未来排班、未完成挂号或未完成医嘱阻断原因；`/admin/staff` 使用员工接口和账号角色接口，表单字段包含工号、姓名、手机号、角色集合、资质集合、默认科室、每角色科室范围、职称、擅长、可挂号、可执行处置、授权执行科室、跨科室授权、医生代执行配置引用、关联账号角色同步策略和启停，停用医生时提示未来排班和待接诊挂号，停用处置执行人员时提示已接收未完成任务；`/admin/catalogs` 拆为 drugs、examinations、lab-tests、treatments 四个 tab，分别调用药品、检查项目、检验项目、处置项目接口，表单字段覆盖编码、名称、规格/标本类型/执行科室、价格、库存或可执行标记、适用场景摘要、低价值或不推荐场景摘要、禁忌摘要和启停，启停校验提示“停用后不可新业务选择，历史记录仍可查看”；`/admin/schedules` 使用排班接口，表单字段为医生、科室、日期、时段、总号源、挂号费和启停，冲突提示同医生同日期时段唯一；`/admin/accounts` 使用账号、账号状态和角色接口，表单字段为用户名、手机号、accountStatus、默认角色、角色集合、角色启停、关联档案、员工角色一致性提示和状态变更原因，账号启停/锁定调用 `/api/admin/accounts/{id}/status`，兼容布尔启停才调用 `/enabled`，角色启停调用角色接口并处理默认角色不可用或员工资质缺失提示；`/admin/templates` 使用公共/科室处方模板接口；`/admin/knowledge` 使用知识库条目接口；`/admin/payments` 使用管理员费用查询接口；`/admin/settlement` 使用管理员全量日结接口。`adminCatalogApi` 按这些页面拆分方法，`cashierApi` 单独封装收费员费用、退款和日结方法，避免前端在实现阶段重新设计基础资料信息架构。

长流程恢复规则为：页面进入时以 `visitCaseId` 拉取就诊概览、子流程状态和可执行动作；挂号待支付阶段没有 `visitCaseId`，患者挂号记录页和支付页以 `/api/registration/list`、`/api/registration/{registrationId}`、registrationId 和 paymentRecordId 恢复待支付状态。支付成功后，支付接口和挂号详情都必须能返回或查询到最终 visitCaseId、queueTicketId 和 queueTicketNo；若支付事件补偿尚未生成候诊票，详情返回补偿中状态和建议刷新，不让前端自行构造候诊号。医生病历页额外调用草稿列表接口恢复未确认 `MedicalRecordDraft`，并根据草稿锁、过期时间和确认状态决定继续编辑、只读查看或复制新草稿。若用户刷新、切换设备或 AI 调用失败，页面根据后端状态恢复按钮可用性。空状态只显示当前无任务或无记录。AI loading 超时后允许取消等待并手动继续。

支付成功后的长流程恢复优先读取 `PaymentPayResult.refreshTargets`。当 `compensationPending=true` 时，前端展示支付已成功和补偿中状态，禁用再次支付、撤回业务对象和发药/执行等依赖下游对象的动作，只保留刷新、查看费用、查看业务详情和联系客服或收费员处理入口。挂号补偿刷新挂号详情和医生队列；检查/检验补偿刷新医技任务和就诊概览；处置补偿刷新患者处置记录和处置任务；处方补偿刷新患者处方、患者取药和药房待发药。所有页面的按钮状态以最新 `availableActions` 和 `disabledReasons` 为准。

## 管理端和数据治理规则

所有基础资料必须有编码、名称、启停状态、创建更新时间和操作者。编码用于接口和导入导出，名称用于展示。编码创建后不建议修改；若必须修改，需要保留历史业务快照。

药品、检查项目、检验项目、处置项目都有价格，费用生成时写入价格快照。基础资料价格变更不影响已生成费用和历史处方。停用对象不允许新业务选择，但历史挂号、医嘱、处方、病历和病案仍可查看。

医生归属科室决定挂号、队列和医生端数据范围。处方模板范围分为公共、科室和个人；公共模板可由管理端维护，个人模板由医生维护。模板停用后不可新套用，历史处方保留来源模板引用和药品快照。

药品库存可采用模拟库存。若启用库存校验，发药时扣减，退药时按配置回补；若关闭库存校验，药房端仍展示模拟库存状态和可发药标志。不可发药药品不允许进入新处方。

知识库条目启停影响新 AI RAG 检索，不影响历史 AI 调用记录。Prompt 版本、知识库版本、检索条目引用、RAG 上下文摘要和检索链路引用应记录到 `AiInteractionRecord`，便于答辩说明和管理员追溯；面向患者的响应只展示经医生确认或系统裁剪后的依据摘要。

## 核心表字段与关系设计

字段表用于指导 Spring Data JPA 与 MySQL ER 设计；审查、答辩和后续编码可在此基础上扩展审计字段。未列出的通用审计字段按“核心抽象与持久化边界”统一补齐。

| 表 | 关键字段 | Java 类型 | MySQL 建议 | 必填 | 枚举/约束 | 关系、快照和索引 |
|---|---|---|---|---|---|---|
| departments | id, code, name, type, location, enabled, sortOrder | Long, String, Boolean, Integer | bigint, varchar, tinyint, int | code/name/type 必填 | code 唯一；type 为 OUTPATIENT/TECH/PHARMACY/ADMIN | 被 staff、schedule、visit、项目执行科室引用；历史业务保存 departmentNameSnapshot；索引 enabled,type |
| user_accounts | id, username, passwordHash, phone, accountStatus, defaultRole, statusReason, statusChangedBy, statusChangedAt, tokenVersion | Long, String, Integer, LocalDateTime | bigint, varchar, int, datetime | username/passwordHash/status 必填 | username 唯一；phone 唯一可空；status 为 ENABLED/DISABLED/LOCKED；恢复 ENABLED 时必须存在启用角色 | 一对多 role_assignments；一对一可关联 patient 或 staff；tokenVersion 用于让停用、锁定或角色失效后的既有 token 失效；索引 status |
| role_assignments | id, accountId, role, enabled, defaultFlag, disabledReason, changedBy, changedAt | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, datetime | accountId/role/enabled 必填 | accountId+role 唯一；同一 accountId 最多一个 defaultFlag=1 且角色启用 | 多对一 user_accounts 持有外键；角色停用不删除历史业务记录；默认角色停用时需重选；索引 role,enabled,defaultFlag |
| patient_profiles | id, patientNo, accountId, name, gender, birthday, phone, idCardNo, allergyHistory, pastHistory | Long, String, LocalDate | bigint, varchar, date, text | patientNo/name 必填 | patientNo 唯一；idCardNo 唯一可空 | 被 registration、visit、payment、medical_record 引用；历史业务保存 patientNameSnapshot；索引 phone,name |
| staff_profiles | id, staffNo, accountId, departmentId, name, staffRoleSetJson, qualificationSetJson, roleDepartmentScopesJson, title, specialty, registrable, treatmentExecutable, executeDepartmentIdsJson, crossDepartmentAuthorized, doctorExecutionAllowed, enabled, roleScopeVersion | Long, String, Boolean, Integer | bigint, varchar, text, json, tinyint, int | staffNo/name/staffRoleSetJson 必填；TREATMENT_OPERATOR 资质必须有默认科室或执行科室范围 | staffNo 唯一；staffRoleSetJson 覆盖医生/医技/药师/管理员/收费员/处置执行人员，可包含多个角色；roleScopeVersion 在资质或授权范围变化时递增；treatmentExecutable=true 时至少有一个执行科室或允许跨科室 | 多对一 department；账号角色由 role_assignments 表达，必须与员工角色集合可校验一致；历史业务保存 staffNameSnapshot/titleSnapshot/activeRoleSnapshot/departmentScopeSnapshot；处置任务授权读取 executeDepartmentIdsJson/crossDepartmentAuthorized/doctorExecutionAllowed；索引 departmentId,enabled,treatmentExecutable，角色筛选可用生成列或普通 JSON 查询 |
| doctor_schedules | id, doctorId, departmentId, scheduleDate, timeSlot, totalQuota, remainingQuota, fee, enabled | Long, LocalDate, BigDecimal | bigint, date, varchar, int, decimal | doctor/date/timeSlot/quota/fee 必填 | doctorId+scheduleDate+timeSlot 唯一；remainingQuota >= 0 | 多对一 staff、department；挂号创建条件更新 remainingQuota；索引 date,departmentId,doctorId,enabled |
| pre_consultation_sessions | id, patientId, pendingRegistrationId, visitCaseId, chiefComplaint, symptomText, historyText, summary, status, reusable, frozenAt | Long, String, Boolean, LocalDateTime | bigint, text, varchar, tinyint, datetime | patientId/status 必填 | status 为 DRAFT/TRIAGED/PRE_BOUND/BOUND/FROZEN/ABANDONED；pendingRegistrationId 和 visitCaseId 均可空 | patient 一对多持有外键；待支付挂号阶段只写 pendingRegistrationId；支付成功后写 visitCaseId 并冻结；visitCaseId 可空且唯一绑定当前有效会话；索引 patientId,status,pendingRegistrationId,visitCaseId |
| triage_result_records | id, sessionId, patientId, aiRecordId, recommendedDepartmentId, recommendedDoctorId, urgencyLevel, confidence, patientConfirmStatus | Long, String, BigDecimal | bigint, varchar, decimal | sessionId/patientId 必填 | confirmStatus 为 ACCEPTED/DECLINED/MANUAL_SELECTED/PENDING | 多对一 session；保存推荐科室医生名称快照；索引 patientId,sessionId |
| registrations | id, registrationNo, patientId, doctorId, departmentId, scheduleId, visitCaseId, status, feeSnapshot, paymentRecordId, paymentStatus, preConsultationSessionId, triageResultId, cancelledReason, finishedAt | Long, String, BigDecimal, LocalDateTime | bigint, varchar, decimal, datetime | registrationNo/patient/doctor/department/status/feeSnapshot 必填 | registrationNo 唯一；status 为 CREATED/PAYMENT_PENDING/WAITING/CALLED/CONSULTING/FINISHED/CANCELLED/REFUND_PENDING/REFUND_FAILED；paymentRecordId 可空唯一；visitCaseId 默认待支付阶段为空且支付成功后唯一；status=FINISHED 时 finishedAt 必填 | 多对一 patient、staff、department、schedule；支付成功后才一对一 visitCase；一对一 payment；保存医生科室患者快照；支付成功后进入候诊；完成接诊后进入患者挂号历史完成态；索引 patientId,doctorId,status,paymentStatus,visitCaseId,finishedAt |
| queue_tickets | id, registrationId, visitCaseId, patientId, doctorId, departmentId, queueDate, queueNo, status, activeCalledFlag, calledAt, passedAt, passCount, startedAt, finishedAt, cancelledAt, lastActionIdempotencyKey | Long, LocalDate, Integer, Boolean, LocalDateTime | bigint, date, int, tinyint, varchar, datetime | registrationId/visitCaseId/doctorId/departmentId/queueDate/queueNo/status 必填 | queueDate+doctorId+queueNo 唯一；registrationId 唯一；queueDate+doctorId+activeCalledFlag 唯一，其中 status=CALLED 写 activeCalledFlag=1，其他状态写 NULL；status 为 WAITING/CALLED/PASSED/CONSULTING/FINISHED/CANCELLED；passCount >= 0 | 多对一 registration/visit/doctor/department；doctorId 和 departmentId 是挂号时队列快照；叫号/过号/重叫/接诊/完成以状态条件更新和 version 防并发；同医生同日最多一个未处理 CALLED 由可落库唯一索引兜底；索引 queueDate,doctorId,status,visitCaseId,finishedAt |
| visit_cases | id, visitNo, registrationId, patientId, doctorId, departmentId, stage, archiveStatus, queueCompensationStatus, queueCompensationAttemptCount, queueCompensationLastError, currentInitialRecordId, currentDiagnosisRecordId, lastActivityAt | Long, String, Integer, LocalDateTime | bigint, varchar, int, datetime | visitNo/patient/doctor/stage/archiveStatus 必填 | visitNo 唯一；stage 使用 VisitCaseStage；`REGISTERED` 只作为候诊票补偿临时态；archiveStatus 使用 CaseArchiveStatus，已支付后退号落 `CANCELLED`，无需归档场景落 `NOT_REQUIRED` | 一对一 registration；一对多初诊、诊断、订单、处方、病历、AI 记录；当前初诊和当前诊断通过 id 指针引用；queueCompensationStatus 记录 QUEUE_TICKET_CREATE 的 PENDING/RETRYING/FAILED/COMPLETED/MANUAL_CLOSED；患者历史可展示 `CLOSED_CANCELLED`，医生待办和病案待办过滤 `archiveStatus=CANCELLED/NOT_REQUIRED`；索引 patientId,doctorId,stage,archiveStatus,lastActivityAt |
| initial_consultation_records | id, recordNo, visitCaseId, patientId, doctorId, chiefComplaint, presentIllness, pastHistorySupplement, allergySupplement, physicalExam, preliminaryAssessment, doctorNote, status, versionNo, revisedFromId, savedAt, idempotencyKey | Long, String, Integer, LocalDateTime | bigint, varchar, text, int, datetime | recordNo/visitCaseId/patientId/doctorId/status/versionNo 必填 | recordNo 唯一；visitCaseId+versionNo 唯一；idempotencyKey 唯一可空；status 为 DRAFT/SAVED/REVISED/LOCKED | 多对一 visit/patient/doctor；VisitCase.currentInitialRecordId 指向最新有效记录；AI 辅助诊断和病历生成读取该表；索引 visitCaseId,doctorId,status |
| diagnosis_records | id, diagnosisNo, visitCaseId, patientId, doctorId, initialRecordId, sourceAiRecordId, diagnosisText, diagnosisType, diagnosisBasis, status, versionNo, revisedFromId, confirmedAt, idempotencyKey | Long, String, Integer, LocalDateTime | bigint, varchar, text, int, datetime | diagnosisNo/visitCaseId/patientId/doctorId/diagnosisText/status/versionNo 必填 | diagnosisNo 唯一；visitCaseId+versionNo 唯一；idempotencyKey 唯一可空；status 为 CONFIRMED/REVISED/CANCELLED；diagnosisType 为 PRELIMINARY/CONFIRMED | 多对一 visit/patient/doctor/initialRecord/aiRecord；VisitCase.currentDiagnosisRecordId 指向当前有效诊断；处方、病历和归档读取该表；索引 visitCaseId,doctorId,status,confirmedAt |
| examination_items | id, code, name, executeDepartmentId, price, description, indicationSummary, lowValueWarningSummary, appropriatenessTagsJson, enabled | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, text, json, tinyint | code/name/price 必填 | code 唯一 | 被 examination_orders 引用；订单保存 itemNameSnapshot/priceSnapshot；合理性策略读取 indicationSummary/lowValueWarningSummary；索引 enabled,executeDepartmentId |
| lab_test_items | id, code, name, specimenType, executeDepartmentId, price, referenceRangeText, indicationSummary, lowValueWarningSummary, appropriatenessTagsJson, enabled | Long, String, BigDecimal | bigint, varchar, text, decimal, json | code/name/price 必填 | code 唯一 | 被 lab_test_orders 引用；订单保存快照；合理性策略读取适用场景和不推荐场景；索引 enabled,specimenType |
| treatment_items | id, code, name, executeDepartmentId, price, requiresExecution, indicationSummary, lowValueWarningSummary, appropriatenessTagsJson, enabled | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, text, json, tinyint | code/name/price/requiresExecution 必填 | code 唯一；requiresExecution 决定支付后是否生成任务 | 被 treatment_orders 引用；订单保存快照；执行科室快照决定任务归属；合理性策略读取适用场景；索引 enabled,requiresExecution,executeDepartmentId |
| examination_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, purpose, priority, sourceAiRecordId, suggestionDecisionId, chargeMode, status, paymentRecordId | Long, String, BigDecimal | bigint, varchar, decimal, text | orderNo/visit/item/status/purpose 必填 | orderNo 唯一；status 使用 ClinicalOrderStatus；检查支付成功后持久状态为 TASK_CREATED，不以 PAID 作为长期状态；chargeMode 为 IMMEDIATE/DEFERRED/MANUAL | 多对一 visit/patient/doctor/item；多对一 payment/aiRecord/suggestionDecision；支付事实读取 payment_records；索引 visitCaseId,status,paymentRecordId,sourceAiRecordId |
| lab_test_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, specimenTypeSnapshot, purpose, priority, sourceAiRecordId, suggestionDecisionId, chargeMode, status, paymentRecordId | Long, String, BigDecimal | bigint, varchar, decimal, text | orderNo/visit/item/status/purpose 必填 | orderNo 唯一；检验支付成功后持久状态为 TASK_CREATED，不以 PAID 作为长期状态 | 与 examination_orders 同规则；支付事实读取 payment_records；索引 visitCaseId,status,sourceAiRecordId |
| treatment_orders | id, orderNo, visitCaseId, patientId, doctorId, itemId, itemNameSnapshot, priceSnapshot, purpose, priority, sourceAiRecordId, suggestionDecisionId, chargeMode, status, paymentRecordId, executionRequired | Long, String, BigDecimal, Boolean | bigint, varchar, decimal, tinyint | orderNo/visit/item/status/purpose/executionRequired 必填 | orderNo 唯一；executionRequired 来自 treatment_items.requiresExecution 快照；status 使用 ClinicalOrderStatus；executionRequired=true 支付成功后持久状态为 TASK_CREATED，executionRequired=false 支付成功后为 COMPLETED | executionRequired=true 时一对一当前 execution task，executionRequired=false 时无 task 但支付成功生成系统 execution record；支付事实读取 payment_records；保留 AI 建议确认来源；索引 visitCaseId,status,sourceAiRecordId,executionRequired |
| ai_order_suggestion_decisions | id, decisionNo, aiRecordId, suggestionItemId, visitCaseId, orderType, orderId, doctorId, decisionStatus, modifyReason, rejectReason, clinicalPurpose, priority, chargeMode, appropriatenessWarningJson, overrideReason, idempotencyKey | Long, String | bigint, varchar, text, json | decisionNo/aiRecordId/visitCaseId/orderType/decisionStatus/idempotencyKey 必填；命中 requiresOverride 时 overrideReason 必填 | decisionNo 唯一；idempotencyKey 唯一；decisionStatus 为 ACCEPTED/MODIFIED/REJECTED；aiRecordId+suggestionItemId 唯一 | 多对一 aiRecord/visit/doctor；orderId 在生成正式订单后回写；同步更新质量反馈；记录演示合理性 warning、AI 置信度和医生覆盖原因；索引 visitCaseId,orderType,decisionStatus |
| medication_suggestion_decisions | id, decisionNo, aiRecordId, suggestionItemId, suggestionVersion, visitCaseId, prescriptionId, prescriptionItemId, doctorId, decisionStatus, finalDrugId, finalDrugText, modifyReason, rejectReason, riskHandlingNote, idempotencyKey | Long, String, Integer | bigint, varchar, int, text | decisionNo/aiRecordId/visitCaseId/doctorId/decisionStatus/idempotencyKey 必填；ACCEPTED/MODIFIED 且目录内药品时 finalDrugId 必填；REJECTED 时 rejectReason 必填 | decisionNo 唯一；idempotencyKey 唯一；aiRecordId+suggestionItemId 唯一或按允许覆盖策略增加 activeFlag；decisionStatus 为 ACCEPTED/MODIFIED/REJECTED/IGNORED | 多对一 aiRecord/visit/doctor/prescription/prescriptionItem；拒绝或忽略不开方时 prescriptionId 可空；独立确认接口和处方创建接口都写入该表；自动同步质量反馈并更新 AiInteractionRecord.confirmationStatus；索引 visitCaseId,decisionStatus,prescriptionId,finalDrugId |
| treatment_execution_tasks | id, taskNo, treatmentOrderId, visitCaseId, patientId, executeDepartmentId, executorId, executorRole, status, activeFlag, acceptedAt, completedAt, idempotencyKey | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, datetime | taskNo/treatmentOrderId/visitCaseId/status/executeDepartmentId 必填 | taskNo 唯一；treatmentOrderId+activeFlag 唯一，其中有效任务 activeFlag=1、取消或历史任务 activeFlag=NULL；status 为 PENDING/ACCEPTED/IN_PROGRESS/COMPLETED/CANCELLED | 仅由 executionRequired=true 的处置订单支付后创建；多对一 treatment_order/patient/department/executor；executorRole 记录 TREATMENT_OPERATOR 或 DOCTOR_PROXY；MySQL 用可空 activeFlag 组合唯一索引实现“当前有效唯一”；索引 status,executeDepartmentId,executorId |
| treatment_execution_records | id, recordNo, treatmentOrderId, taskId, visitCaseId, patientId, executorId, executorRole, executedAt, executionNote, materialSummary, attachmentRef, status, systemGenerated, supplementReason | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, datetime, text | recordNo/treatmentOrderId/visitCaseId/status/systemGenerated 必填；人工补录时 supplementReason 必填 | recordNo 唯一；treatmentOrderId 可按核心范围唯一；status 为 SAVED/SYSTEM_COMPLETED/AMENDED/CANCELLED；executionRequired=false 时 taskId/executorId 可空且 systemGenerated=true | 多对一 treatment_order/task；完成后回写订单状态；记录实际执行人和角色，区分处置执行人员、医生代执行和系统闭合；归档后补充通过 case_archive_supplements；索引 visitCaseId,executorId,status,systemGenerated |
| medical_tech_tasks | id, taskNo, orderType, orderId, visitCaseId, patientId, executeDepartmentId, executorId, status, orderVersion, acceptedAt, completedAt, idempotencyKey | Long, String, Integer, LocalDateTime | bigint, varchar, int, datetime | taskNo/orderType/orderId/status/orderVersion 必填 | taskNo 唯一；orderType+orderId 唯一；status 为 PENDING/ACCEPTED/IN_PROGRESS/COMPLETED/CANCELLED | 由检查/检验订单支付后创建；结果保存必须引用 taskId 并校验 orderVersion；索引 orderType,status,executeDepartmentId |
| examination_results | id, resultNo, taskId, orderId, visitCaseId, aiRecordId, reportText, attachmentRef, conclusion, status, versionNo, correctedFromId, reporterId, idempotencyKey | Long, String, Integer | bigint, text, varchar, int | resultNo/taskId/orderId/reportText/status/versionNo/idempotencyKey 必填 | resultNo 唯一；orderId+versionNo 唯一；idempotencyKey 唯一 | 多对一 medical_tech_task/examination_order；更正通过 correctedFromId 链接；保存时联动 task/order 完成；索引 visitCaseId,status |
| lab_test_results | id, resultNo, taskId, orderId, visitCaseId, aiRecordId, reportText, indicatorJson, conclusion, status, versionNo, correctedFromId, reporterId, idempotencyKey | Long, String, Integer | bigint, text, json, varchar, int | resultNo/taskId/orderId/status/versionNo/idempotencyKey 必填 | resultNo 唯一；orderId+versionNo 唯一；idempotencyKey 唯一 | 与 examination_results 同规则 |
| drug_items | id, code, name, specification, dosageForm, unit, unitPrice, stockQty, dispensable, contraindicationSummary, enabled | Long, String, BigDecimal, Integer, Boolean | bigint, varchar, decimal, int, tinyint, text | code/name/spec/unitPrice 必填 | code 唯一；stockQty >= 0 | 被 prescription_items 引用；处方明细保存完整药品快照；索引 enabled,dispensable,stockQty |
| prescription_templates | id, templateNo, name, scope, departmentId, ownerDoctorId, enabled, diagnosisKeywords, sourcePrescriptionId | Long, String, Boolean | bigint, varchar, tinyint, text | templateNo/name/scope 必填 | templateNo 唯一；scope 为 PUBLIC/DEPARTMENT/PERSONAL；PERSONAL 必须有 ownerDoctorId；PUBLIC 不允许 ownerDoctorId | 一对多 template_items；公共/科室模板由管理端维护，个人模板由本人医生端维护；同 ownerDoctorId+name 可唯一；索引 scope,departmentId,ownerDoctorId,enabled |
| prescription_template_items | id, templateId, drugId, drugCodeSnapshot, drugNameSnapshot, specificationSnapshot, dosage, frequency, duration, quantity, usageText | Long, String, BigDecimal | bigint, varchar, decimal, text | templateId/drugId/quantity 必填 | templateId+drugId+usageText 可建普通索引 | 多对一 template、drug；保存药品展示快照但不保存价格结算真相；套用时重新读取当前目录和价格 |
| prescriptions | id, prescriptionNo, visitCaseId, patientId, doctorId, diagnosisRecordId, diagnosisTextSnapshot, sourceTemplateId, sourceAiRecordId, aiReviewRecordId, aiReviewCheckedAt, aiReviewBaselineVersion, aiReviewDetailHash, aiReviewBypassed, bypassReason, degradedAiRecordId, riskHandlingNote, detailVersion, status, paymentRecordId, confirmedAt, confirmedBy, confirmNote, withdrawnAt, withdrawnBy, withdrawReason | Long, String, Boolean, Integer, LocalDateTime | bigint, varchar, tinyint, int, text, datetime | prescriptionNo/visit/patient/doctor/status/aiReviewBypassed/detailVersion 必填；status=PAYMENT_PENDING 及之后 confirmedAt/confirmedBy 必填；status=WITHDRAWN 时 withdrawReason 必填 | prescriptionNo 唯一；status 使用 PrescriptionStatus，不包含 DOCTOR_CONFIRMED、AI 审核失败、药房待处理或核心范围未启用的部分退药派生状态；确认时要求有效 aiReviewRecordId 且基线版本或明细哈希匹配，或 aiReviewBypassed=true 且原因完整 | 一对多 prescription_items；多对一 diagnosisRecord；一对一当前 dispense_record；草稿更新递增 detailVersion 并清空或失效当前 AI 审核；AI 审核状态由关联 AiInteractionRecord 和处方版本计算；确认成功直接进入 PAYMENT_PENDING 并生成 paymentRecordId；未支付撤回取消费用并进入 WITHDRAWN，已支付撤回转退款/退药；部分退药扩展未启用时处方列表不返回 PARTIALLY_RETURNED；索引 visitCaseId,status,paymentRecordId,aiReviewRecordId,diagnosisRecordId |
| prescription_items | id, prescriptionId, drugId, drugCodeSnapshot, drugNameSnapshot, specificationSnapshot, unitSnapshot, unitPriceSnapshot, quantity, dosage, frequency, duration, usageText, sourceAiRecordId, sourceSuggestionItemId, medicationDecisionId, adoptionStatus, modifyReason, rejectReason, riskHandlingNote | Long, String, BigDecimal | bigint, varchar, decimal, text | prescriptionId/drugName/quantity/price 必填 | 无唯一约束，允许同药不同用法；有 AI 来源时 sourceAiRecordId+sourceSuggestionItemId 可建普通索引 | 多对一 prescription；保存历史快照；保留用药建议来源、采纳状态和原因摘要，支撑处方详情审计和质量反馈；索引 prescriptionId,drugId,sourceAiRecordId,sourceSuggestionItemId |
| payment_records | id, paymentNo, patientId, visitCaseId, businessType, businessId, amount, paidAmount, refundedAmount, status, activeFlag, payMethod, paidAt, invoiceId, idempotencyKey, cashierId, offlineTradeNo, auditRemark | Long, String, BigDecimal, Boolean, LocalDateTime | bigint, varchar, decimal, tinyint, datetime, text | paymentNo/patient/business/amount/status 必填；线下确认时 cashierId/offlineTradeNo/idempotencyKey 必填 | paymentNo 唯一；businessType+businessId+activeFlag 唯一，其中有效费用 activeFlag=1、CANCELLED 或作废记录 activeFlag=NULL；idempotencyKey 唯一可空；offlineTradeNo 可按 payMethod 唯一；refundedAmount <= paidAmount；挂号费待支付阶段 visitCaseId 可空 | 被挂号、订单、处方、发票和退款引用；业务类型覆盖 REGISTRATION/EXAMINATION/LAB_TEST/TREATMENT/PRESCRIPTION；挂号费支付成功后可回写 visitCaseId；收费员确认写 cashierId、模拟流水号和审计备注；MySQL 用可空 activeFlag 组合唯一索引实现“非取消状态唯一”；索引 patientId,visitCaseId,status,businessType,paidAt,cashierId |
| refund_records | id, refundNo, paymentRecordId, patientId, visitCaseId, businessType, businessId, relatedReturnRecordId, refundAmount, reason, status, partialRefund, applicantId, confirmerId, cashierId, failedReason, manualClosed, closedBy, closedReason, closedAt, idempotencyKey, appliedAt, processedAt | Long, String, BigDecimal, Boolean, LocalDateTime | bigint, varchar, decimal, tinyint, text, datetime | refundNo/paymentRecordId/business/refundAmount/status/idempotencyKey 必填；status=CLOSED_MANUALLY 时 manualClosed/closedBy/closedReason/closedAt 必填 | refundNo 唯一；idempotencyKey 唯一；status 使用 RefundStatus；refundAmount > 0；FAILED_FINAL 时 manualClosed 必须为 false 或空；CLOSED_MANUALLY 是唯一人工关闭终态 | 多对一 payment/patient/visit；可关联 pharmacy_return_records；覆盖挂号、检查、检验、处置、处方和退药；FAILED_FINAL 不可归档，人工关闭必须推进到 CLOSED_MANUALLY；索引 paymentRecordId,status,businessType,visitCaseId,manualClosed |
| invoice_records | id, invoiceNo, patientId, paymentRecordId, amount, status, reprintCount, issuedAt | Long, String, BigDecimal, Integer | bigint, varchar, decimal, int, datetime | invoiceNo/payment/amount/status 必填 | invoiceNo 唯一；paymentRecordId 唯一 | 一对一 payment；补打历史在 invoice_reprint_records；索引 patientId,status |
| invoice_reprint_records | id, invoiceId, reprintNo, reason, operatorId, reprintedAt, simulatedPrintNo | Long, String, LocalDateTime | bigint, varchar, text, datetime | invoiceId/reprintNo/operatorId 必填 | invoiceId+reprintNo 唯一；simulatedPrintNo 唯一可空 | 多对一 invoice；创建时递增 invoice_records.reprintCount；索引 operatorId,reprintedAt |
| settlement_records | id, settlementNo, settlementDate, operatorId, totalAmount, refundAmount, paymentCount, refundCount, status, generatedAt | Long, LocalDate, BigDecimal, Integer, LocalDateTime | bigint, date, decimal, int, varchar, datetime | settlementNo/date/operator/status 必填 | settlementNo 唯一；settlementDate+operatorId 唯一；status 为 GENERATED/CONFIRMED/CANCELLED | 汇总 payment_records 和 refund_records；不驱动医疗状态；索引 settlementDate,status |
| dispense_records | id, dispenseNo, prescriptionId, visitCaseId, patientId, pharmacistId, status, activeFlag, dispensedAt, pharmacyNote, stockResultJson, idempotencyKey | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, datetime, text, json | dispenseNo/prescription/visitCaseId/patientId/status 必填 | dispenseNo 唯一；prescriptionId+activeFlag 唯一，其中当前有效发药 activeFlag=1、取消记录 activeFlag=NULL；idempotencyKey 唯一可空；status 为 PENDING/PREPARING/DISPENSED/RETURN_REQUESTED/PARTIALLY_RETURNED/RETURNED/CANCELLED；核心范围默认不产生 PARTIALLY_RETURNED；RETURNED 只能在退药事实和退款闭合后写入 | 处方支付成功后幂等创建 PENDING 记录；多对一 prescription/patient/pharmacist；退药事实在 pharmacy_return_records；MySQL 用可空 activeFlag 组合唯一索引实现当前有效唯一；患者取药列表、患者处方摘要和药房列表都以该表为主；索引 status,pharmacistId,visitCaseId,patientId |
| pharmacy_return_records | id, returnNo, dispenseRecordId, prescriptionId, visitCaseId, patientId, returnType, returnReason, returnItemsJson, stockRestoreJson, refundRecordId, status, refundClosureStatus, activeFlag, idempotencyKey, returnedAt, closedAt | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, json, datetime | returnNo/dispenseRecordId/prescriptionId/status/returnType/refundClosureStatus 必填 | returnNo 唯一；idempotencyKey 唯一可空；returnType 为 FULL_RETURN/PARTIAL_RETURN；未启用部分退药时只允许 FULL_RETURN 且 returnItemsJson 可为空或等于全量明细；status 为 REQUESTED/STOCK_RESTORED/REFUND_PENDING/COMPLETED/CANCELLED；refundClosureStatus 为 NOT_REQUIRED/PENDING/CLOSED/BLOCKED；整张退药使用 prescriptionId+activeFlag 唯一 | 多对一 dispense/prescription/refund；整张退药 activeFlag=1，取消或作废退药 activeFlag=NULL；退款未闭合时保持 refundClosureStatus=PENDING 或 BLOCKED，不得推进 dispense RETURNED；部分退药扩展启用时需增加明细级唯一和退款金额依据；索引 visitCaseId,status,refundRecordId,refundClosureStatus |
| medical_record_drafts | id, draftNo, visitCaseId, patientId, doctorId, aiRecordId, structuredDraftJson, rawText, parseStatus, draftEditStatus, confirmationStatus, lockedBy, lockExpiresAt, expiresAt, confirmedMedicalRecordId, createdAt, updatedAt | Long, String, LocalDateTime | bigint, varchar, json, text, datetime | draftNo/visitCaseId/patientId/doctorId/parseStatus/draftEditStatus/confirmationStatus 必填 | draftNo 唯一；parseStatus 为 PARSING/PARSED/PARSE_FAILED；draftEditStatus 为 AI_GENERATED/DOCTOR_EDITING/LOCKED/EXPIRED/CONFIRMED/DISCARDED；confirmationStatus 使用 AiConfirmationStatus 或草稿确认枚举；确认后不可编辑；过期草稿不可直接保存为正式病历 | 多对一 visit/patient/doctor/aiRecord；一对一可关联 medical_records；草稿恢复按 visitCaseId+doctorId+confirmationStatus 查询；索引 visitCaseId,doctorId,confirmationStatus,lockExpiresAt,expiresAt |
| medical_records | id, visitCaseId, patientId, doctorId, draftId, chiefComplaint, presentIllness, pastHistory, examSummary, treatmentSummary, diagnosis, treatmentAdvice, status, confirmedAt | Long, String, LocalDateTime | bigint, text, varchar, datetime | visitCaseId/patient/doctor/status 必填 | visitCaseId 唯一；status 使用正式 MedicalRecordStatus，仅允许 SAVED/ARCHIVED/AMENDED/VOIDED | 一对一 visit；保存 AI 草稿引用；不承载草稿编辑态；归档后修改用修订记录扩展 |
| case_archives | id, visitCaseId, status, completenessFlag, missingItemsJson, summaryJson, archivedBy, archivedAt, supplementFlag | Long, String, Boolean, LocalDateTime | bigint, varchar, tinyint, json, datetime | visitCaseId/status 必填 | visitCaseId 唯一；status 使用 CaseArchiveStatus，允许 NOT_READY/READY/ARCHIVED/SUPPLEMENT_REQUIRED/SUPPLEMENTED/NOT_REQUIRED/CANCELLED | 一对一 visit；已退号且不创建归档快照时以 VisitCase.archiveStatus 为准，若创建快照则 status=CANCELLED；索引 status,supplementFlag |
| case_archive_supplements | id, supplementNo, archiveId, visitCaseId, sourceType, relatedType, relatedId, reason, summary, operatorId, supplementedAt | Long, String, LocalDateTime | bigint, varchar, text, datetime | supplementNo/visitCaseId/sourceType/relatedType/relatedId 必填 | supplementNo 唯一；sourceType 为 RESULT_CORRECTION/REFUND/RETURN/MEDICAL_RECORD_AMENDMENT/INVOICE_NOTE/OTHER | 多对一 case_archive/visit；关联对象通过 relatedType+relatedId；索引 visitCaseId,sourceType,supplementedAt |
| ai_interaction_records | id, aiNo, scene, visitCaseId, patientId, businessType, businessId, requestSummary, responseSummary, rawResponseRef, promptVersion, modelName, knowledgeVersion, retrievedEntryRefsJson, ragContextSummary, retrievalTraceRef, callStatus, parseStatus, riskLevel, confidence, failureReason, confirmationStatus | Long, String, BigDecimal | bigint, varchar, text, json, decimal | aiNo/scene/callStatus 必填；启用 RAG 时 knowledgeVersion/retrievedEntryRefsJson/ragContextSummary 必填 | aiNo 唯一；scene/risk/confirmation 使用枚举；callStatus 至少覆盖 SUCCESS/FAILED/TIMEOUT，parseStatus 至少覆盖 PARSED/PARSE_FAILED/NOT_PARSED | 多对一 visit/patient 可空；关联业务对象使用 businessType+businessId；RAG 条目引用保存 entryNo/version/title/category 快照 JSON；retrievalTraceRef 指向检索日志或外部 trace；处方 AI 审核失败由该表状态和 failureReason 表达，不写入 PrescriptionStatus；索引 scene,visitCaseId,patientId,confirmationStatus,callStatus,parseStatus,knowledgeVersion |
| knowledge_entries | id, entryNo, title, category, content, tagsJson, source, versionNo, enabled, reviewStatus, effectiveAt | Long, String, Integer, Boolean, LocalDateTime | bigint, varchar, text, json, int, tinyint, datetime | entryNo/title/category/content/versionNo 必填 | entryNo+versionNo 唯一；reviewStatus 为 DRAFT/REVIEWED/RETIRED | 被 RAG 检索读取；历史 AI 调用保存知识库版本或引用快照；索引 category,enabled,reviewStatus |
| quality_feedback_records | id, feedbackNo, visitCaseId, patientId, staffId, feedbackType, relatedType, relatedId, aiScene, aiRecordId, score, feedbackText, adoptionStatus, modifyReason, riskHandlingResult, appropriatenessWarningJson, autoGenerated, supplemented, editableUntil, lockedAt | Long, String, Integer, Boolean, LocalDateTime | bigint, varchar, int, tinyint, datetime, text, json | feedbackNo/feedbackType 必填；患者评价 feedbackText 可空但前端有文本时必须保存；AI 修改或风险处理场景 modifyReason/riskHandlingResult 按状态必填 | feedbackNo 唯一；feedbackType/adoptionStatus 使用枚举；同一就诊同一患者反馈类型可按配置唯一；editableUntil 之后普通角色不可改 | 多对一 visit/patient/staff/aiRecord 可空；患者评价使用 score+feedbackText；AI 采纳反馈使用 adoptionStatus+modifyReason+riskHandlingResult，可选 feedbackText 作为补充说明；自动生成记录可由 PATCH 补充为 supplemented；索引 feedbackType,aiScene,adoptionStatus,autoGenerated,supplemented |

关系持有方规则为：一对多关系由多的一侧持有外键，例如 `PrescriptionItem.prescriptionId`、`RoleAssignment.accountId`、`MedicalTechTask.orderId`；一对一业务关系也由后创建或更具体的一侧持有外键，例如 `VisitCase.registrationId`、`QueueTicket.registrationId`、`MedicalRecord.visitCaseId`、`CaseArchive.visitCaseId`。`registrations` 不保存 `queueTicketId`，避免与 `queue_tickets.registrationId` 双向持有造成口径冲突；所有挂号列表、详情、支付成功响应和医生队列中的候诊票信息都通过 `QueueTicket.registrationId` 唯一反查获得。基础资料不做物理删除，只启停；业务表原则上不物理删除，取消、撤回、退费、退药和更正都以状态或版本记录表达。保存历史快照的对象包括挂号中的医生科室患者摘要、医嘱项目名称和价格、处方药品名称规格单位单价、支付业务摘要、病案归档摘要、AI 请求响应摘要和 RAG 检索条目引用摘要。

MySQL 条件唯一约束统一采用“可空有效标记”或生成列方案落库。`payment_records` 使用 `activeFlag` 或生成列 `activeBusinessKey = CASE WHEN status <> 'CANCELLED' THEN businessId ELSE NULL END`，并建立 `businessType + activeBusinessKey` 唯一索引；`queue_tickets` 使用 `activeCalledFlag` 或生成列 `activeCalledDoctorKey = CASE WHEN status = 'CALLED' THEN doctorId ELSE NULL END`，并建立 `queueDate + doctorId + activeCalledFlag` 或 `queueDate + activeCalledDoctorKey` 唯一索引，保证同医生同日最多一个未接诊叫号；`treatment_execution_tasks` 使用 `treatmentOrderId + activeFlag` 唯一索引，当前有效任务写 1，取消或历史任务写 NULL；`dispense_records` 使用 `prescriptionId + activeFlag` 唯一索引；`pharmacy_return_records` 在整张退药模式下使用 `prescriptionId + activeFlag` 唯一索引。应用服务仍必须做状态条件更新和幂等号校验，数据库唯一约束作为并发兜底；唯一冲突统一转换为 409 状态冲突。

## 边界与异常流程矩阵

挂号取消：未支付挂号允许直接取消，取消挂号费支付记录、恢复号源，预问诊会话解除 pendingRegistrationId 后恢复为已分诊可再次使用或标记放弃；由于默认支付门禁下未创建 `VisitCase`，取消响应必须返回 visitCaseCreated=false，患者就诊历史、医生工作台和病案列表都不展示空就诊。已支付未接诊挂号必须走统一退款，退款处理中锁定取消动作，退款成功后取消候诊票、恢复号源并将已创建的 `VisitCase` 置为 `CLOSED_CANCELLED`，患者侧可在挂号历史或就诊历史中查看“已退号”摘要，医生工作台和病案待办默认过滤；退款失败保留失败原因并由收费员重试或人工关闭。已接诊禁止患者自助取消。已接诊挂号取消返回 409。

挂号候诊票补偿失败：支付事实已成功但候诊票未创建时，`VisitCase` 可短暂停留 `REGISTERED`，挂号详情和就诊概览展示补偿中，不进入医生队列。补偿任务按幂等号重试创建 `QueueTicket`，成功后推进到 `WAITING`；超过重试阈值后，收费员或管理员通过补建接口人工恢复候诊票，或按已支付未接诊规则发起退号退款。患者端在该阶段不能重复支付、不能自助构造队列号、不能直接进入候诊页，只能刷新、查看费用或联系处理。医生端查询队列时过滤该记录；若医生直接用 visitCaseId 接诊返回 409 和 `QUEUE_TICKET_PENDING`。

医生叫号患者未到：允许将候诊票从 `CALLED` 转为 `PASSED`，`activeCalledFlag` 置空，`RegistrationStatus` 回到 `WAITING`，`VisitCaseStage` 保持 `WAITING`，医生可继续叫下一位；过号票可通过重叫接口再次进入 `CALLED`。同医生同日同一时刻只能存在一个未处理 `CALLED` 票，并发叫号通过状态条件更新、队列版本、应用层当前叫号检查和 `queueDate + doctorId + activeCalledFlag` 唯一索引兜底；两个并发请求叫不同 `WAITING` 行时，最多一个能写入 `activeCalledFlag=1`，另一个捕获唯一冲突并返回 409，携带当前叫号票摘要。已支付退号、退款中、未支付、已取消和 `CLOSED_CANCELLED` 的记录必须从队列过滤。禁止将未到记录直接归档为完成。

结束接诊：医生完成当前坐诊动作时调用完成接口或由病历保存后自动完成策略触发。该动作同步写入 `QueueTicket.FINISHED`、`RegistrationStatus.FINISHED`、`finishedAt`，释放医生队列中的当前接诊占用，但 `VisitCaseStage` 仍按检查、检验、处置、处方、药房、退款和病历子流程重算。存在未完成子流程时患者就诊历史展示“接诊已结束，后续事项处理中”，医生队列默认不再展示该票；只有显式查询完成历史才返回。若病案已归档后需要补充，只能走更正或归档后补充，不得重新打开候诊票。

初诊与诊断修订：初诊记录在诊断确认前允许接诊医生多次保存，采用版本号和修订来源保留历史；诊断确认必须引用有效初诊记录。诊断确认后修改初诊或诊断需要创建新版本，并刷新就诊概览、AI 病历输入和病案完整性。已归档病案不允许静默覆盖初诊或诊断，只能通过修订记录和病案补充说明追溯。

医嘱撤回：未支付检查、检验、处置允许医生撤回并取消费用；已支付未执行创建统一 `RefundRecord`，订单进入退款中；退款成功后订单取消或标记已退费，退款失败时保留订单锁定状态并提示收费员重试或人工关闭。执行中或已完成禁止普通撤回，只允许结果更正、补充或按配置申请退款审核。前端根据订单状态显示撤回或申请退款。

统一医嘱撤回接口冲突：检查、检验和处置撤回都必须走同一状态判断和响应结构。未支付订单撤回后同步刷新患者费用、医生就诊概览和任务列表；已支付未接收任务撤回时先锁定订单和任务，创建退款并取消任务，退款失败前不得把订单恢复为可执行；任务已接收、执行中、已完成、结果已保存、`executionRequired=false` 已系统完成、病案已归档或存在待处理退款时返回 409，响应携带 orderStatus、paymentStatus、taskStatus、refundStatus、visitStage 和 refreshTargets。不得让检查/检验只能从医技任务侧取消而处置从单独接口取消。

演示合理性冲突：AI 建议或医生人工选择项目与轻量演示规则明显不匹配时，订单创建先返回 warning 或 409 校验结果，前端展示规则摘要、项目适应场景、低价值提示、AI 置信度和红旗症状说明；缺少必填 overrideReason 时不生成费用。医生填写覆盖原因后可继续创建，但覆盖原因、warning 和质量反馈必须落库。规则只用于可信教学演示，不替代真实医学审核，不对所有疾病和项目做完整诊疗规则覆盖。

处置执行冲突：已取消、退费中、已退费或已完成处置不能被接收或再次执行；无 `TREATMENT_OPERATOR` 角色、员工停用、执行科室不匹配、跨科室授权不足或医生代执行配置未开启时返回 403；任务已被他人接收、订单版本变化、任务状态变化或退款状态变化返回 409 并要求刷新 `VisitOverview`。`executionRequired=false` 的处置不会出现在任务列表，调用执行保存返回 409 并提示查看系统完成记录；保存执行记录时订单版本变化返回 409 并要求刷新 `VisitOverview`。

已支付未执行退款：`RefundApplicationService` 校验原支付已成功、退款金额不超过可退余额、业务对象允许退款，写入 `RefundRecord` 并把支付汇总状态转为退款中或部分退款。退款完成后订单取消或退款完成；医技任务或 `executionRequired=true` 处置任务如已创建但未接收则取消。`executionRequired=false` 处置支付即系统完成，默认按已完成处置退费规则处理，需要人工审核或管理员配置允许后才可退款。重复提交同一退款幂等号返回原退款结果，换新幂等号但业务对象已有待处理退款时返回 409。

结果更正：最终结果已提交后允许有权限医技人员创建更正版本，医生端展示最新结果并保留更正标记；已归档病案增加补充标记。禁止直接覆盖原结果。

医技结果保存绕过任务：检查和检验结果保存必须引用有效 `taskId` 并校验任务、订单和结果三者状态；支付成功后的持久订单状态应为 `TASK_CREATED`，任务接收后进入 `IN_PROGRESS`，支付事实由 `PaymentStatus.PAID` 判断；只传 orderId、任务已取消、订单退款中、订单版本变化或任务已完成但幂等号不同，均返回 409。最终结果保存成功后同步完成任务和订单，避免结果已保存但任务仍待执行。

处方 AI 审核失败：默认不允许医生直接确认处方，应先重新审核或走明确降级路径；降级路径必须记录 `aiReviewBypassed`、`bypassReason`、`degradedAiRecordId` 和人工风险处理说明。高风险结果若存在则必须填写处理说明；处方明细在 AI 审核后发生变化时递增 detailVersion，并清空当前有效审核或将旧 `AiInteractionRecord` 标记为基线失效，确认接口返回 409。

处方草稿编辑和撤回：处方草稿每次明细变化都递增 detailVersion 并使旧 AI 审核失效，前端必须重新审核后才能确认。确认前草稿可删除或撤回，不产生费用；已确认未支付处方撤回时取消处方费用、处方进入 `WITHDRAWN`，并按剩余子流程重算 `VisitCaseStage`；已支付未发药处方只能创建退款并锁定待发药记录，已发药处方必须走退药，不允许普通撤回。处方已支付、退款中、发药中、已发药、已撤回、病案已归档或明细版本冲突时返回 409，并携带 prescriptionStatus、paymentStatus、dispenseStatus、refundStatus、visitStage 和 availableActions。

AI 用药建议拒绝不开方：医生可对用药建议独立提交 `REJECTED` 或 `IGNORED` 决策。全部拒绝或忽略时不得创建空处方，也不得生成 0 金额处方费用；系统只写入 `MedicationSuggestionDecision`、更新 `AiInteractionRecord.confirmationStatus`、自动生成 `QualityFeedbackRecord`，并返回 prescriptionId=null。若随后医生重新开方，可在新草稿中引用同一 AI 记录的未消费建议或创建新的建议记录；重复确认、建议版本变化、suggestionItemId 不存在或目标处方不可编辑时返回 409。

退药：已发药处方允许药房发起退药，先写入 `PharmacyReturnRecord`，记录原因、退药类型、退药明细和库存回补结果，再按配置自动创建 `RefundRecord` 或返回收费员处理建议；未发药但已有 `DispenseRecord(PENDING)` 的处方不能退药，只能撤回处方、取消发药或按处方退款流程处理。核心范围默认只允许整张退药，部分退药请求返回 409 或 501；因此 `PrescriptionStatus` 不返回 `PARTIALLY_RETURNED`。`DispenseRecord.RETURN_REQUESTED` 表示退药业务正在闭合，只有退药审核、库存回补和退款闭合均满足时才推进到 `RETURNED`；退款未闭合时患者处方、患者取药、病案完整性检查都展示阻断摘要，不得提前视为已退药闭合。未发药退药、重复退药、退款处理中再次退药返回 409。部分退药只在启用部分退药配置时允许，并必须生成明细级退款金额依据，同时扩展处方状态、患者取药展示、归档和退款联动。

退款失败：可重试失败保留 `FAILED_RETRYABLE` 和失败原因，收费员可再次处理；最终失败进入 `FAILED_FINAL` 后必须由收费员或管理员选择关闭、重新申请或转线下处理。`FAILED_FINAL` 阻断病案归档；人工关闭成功后状态必须变为 `CLOSED_MANUALLY`，并记录 closedBy、closedReason 和 closedAt，在退款详情、就诊概览和病案归档摘要中可见。人工关闭不增加已退款金额，不表示资金已退回，只表示异常退款事项已由人工解释闭合。

病历草稿恢复冲突：医生刷新病历页时先查询当前就诊草稿列表。未确认且未过期、无他人有效锁的草稿可继续编辑；已确认草稿只读并跳转正式病历；过期草稿可只读或复制为新草稿；其他医生持有有效锁时返回锁信息并禁止覆盖保存。草稿恢复只改变 `MedicalRecordDraft` 的草稿状态，不改变正式 `MedicalRecord.status` 和病案状态。

病案归档冲突：完整性检查通过后若任何子流程状态变化，归档接口返回 409 并要求重新检查。缺少正式病历、需要执行但未完成的处置、无需执行但缺少系统闭合记录的处置、缺少待发药记录或未发药处方、待确认结果、待处理退款、`DispenseStatus.RETURN_REQUESTED` 或 `PharmacyReturnRecord.refundClosureStatus != CLOSED` 的未闭合退药、未登记的归档后补充时不能归档。

归档后追加结果：不回退 `VisitCase` 主阶段，创建结果更正或补充记录，`CaseArchive` 标记有归档后补充。前端病案详情展示补充提示。

多角色越权：当前激活角色不匹配接口要求返回 403；账号具备角色但未切换到该角色时也返回 403 或引导切换。token 过期返回 401。

AI 调用超时：写入失败或超时的 `AiInteractionRecord`，返回降级结构，前端停止 loading 并允许手动继续。AI 失败不阻断挂号、开单、开方、医技结果保存或病历手动保存。

基础资料停用：停用药品、项目、科室、医生不可用于新业务；历史记录仍可查看。使用停用项目创建订单返回 409。

## 错误处理与并发设计

错误分类包括参数校验错误、认证授权错误、资源不存在、业务状态冲突、并发冲突、AI 服务错误、持久化错误和系统未知错误。参数错误返回 400，认证 401，授权 403，不存在 404，状态冲突 409，外部不可用可 503 或业务降级 200。全局异常处理器统一包装错误码、消息、traceId 和可重试标志。

并发控制重点在号源扣减、队列叫号、同医生队列序号生成、重复支付、重复退款、医技结果提交、处置执行保存、处方确认、发药、退药和归档。建议使用乐观锁 `version`、唯一约束、状态条件更新和幂等业务编号。候诊票通过 `queueDate + doctorId + queueNo` 唯一约束兜底队列号，通过 `queueDate + doctorId + activeCalledFlag` 或生成列唯一约束兜底当前叫号唯一性；退款通过 `idempotencyKey` 唯一和同业务对象待处理退款冲突校验兜底；应用服务在事务内检查当前状态并更新，更新行数为 0 时返回 409。

挂号费支付成功的就诊落地必须幂等。`PaymentApplicationService` 或支付成功事件处理器以 `PaymentRecord(REGISTRATION, registrationId)` 的幂等号和 `Registration.visitCaseId` 空值条件作为门禁：首次成功创建 `VisitCase`、候诊票和预问诊冻结；重复支付或重复事件返回既有 visitCaseId 和 queueTicketNo。若创建 `VisitCase` 后候诊票生成失败，事件处理器必须可重试，不得让已支付挂号长期停留在无队列状态。

处方支付成功的待发药记录创建也必须幂等。以 prescriptionId 和 `dispense_records.prescriptionId + activeFlag` 唯一约束兜底，重复支付事件返回既有 `DispenseRecord(PENDING)` 或当前有效发药记录；药房列表发现异常缺失记录时可触发只创建 PENDING 记录的补偿，不改变支付事实。

对“当前有效唯一”类规则，不依赖应用层口头约定。费用、处置任务、发药和整张退药优先用 `activeFlag` 可空列或 MySQL 生成列建立组合唯一索引；状态变为取消、作废或历史版本时同步把有效标记置为 NULL。若课程数据库版本不启用生成列，则使用普通可空 `activeFlag` 字段；若连该方案也无法使用，才退化为事务内 `SELECT ... FOR UPDATE`、状态条件更新、幂等号和唯一业务编号组合兜底，并把残余并发冲突转换为 409。

当前叫号唯一性同样不得只依赖应用层检查。推荐在 `queue_tickets` 增加普通可空 `activeCalledFlag`，状态写入 `CALLED` 时同事务置 1，过号、接诊、取消、完成或退款取消时置 NULL，并在 MySQL 建立 `UNIQUE(queue_date, doctor_id, active_called_flag)`；由于 MySQL 唯一索引允许多个 NULL，同一医生同日只能有一行 `activeCalledFlag=1`。若使用生成列，生成列只在 status=CALLED 时返回 doctorId 或固定标记，并与 queueDate 建唯一索引。唯一冲突转换为 409，并重新查询当前 `CALLED` 票返回给前端。

AI 调用可先同步实现，前端展示 loading 和超时提示；增强实现可将 AI 调用变为异步任务。无论同步或异步，`AiInteractionRecord` 都是调用状态真相，前端可轮询恢复结果。启用 RAG 的 AI 调用还必须把 knowledgeVersion、retrievedEntryRefsJson、ragContextSummary 和 retrievalTraceRef 与调用记录同事务或同补偿链路写入；若检索成功但模型调用失败，也保留检索追溯字段和失败原因，便于管理员判断失败发生在检索、模型还是解析阶段。

## 设计决策

采用模块化单体是为了符合教学项目周期，同时用模块边界保留未来拆分 AI、医技、药房、收费和管理能力的可能。

采用 `VisitCase + 子流程状态集合 + VisitOverview 读模型` 是为了表达门诊流程的真实并行性，并让前端刷新恢复、病案管理和可执行动作不依赖本地推断。

默认挂号费支付门禁下选择“支付成功后创建 `VisitCase`”，是为了避免未支付取消产生空就诊、悬挂病案或医生工作台噪音。待支付阶段以 `Registration` 和 `PaymentRecord` 为业务真相；支付成功后再把挂号、候诊、预问诊和就诊主线连成完整 `VisitCase`。

处置申请创建放入 `OrderApplicationService`，执行任务和执行记录放入 `TreatmentApplicationService`，是为了让检查、检验、处置三类医生开单入口共享 AI 建议确认、费用生成和撤回规则，同时让处置支付后的执行流程保持独立边界，避免应用服务职责在接口和事务上分裂。

处置按 `executionRequired` 分支，是为了同时支撑需要人工执行的护理/治疗项目和支付即完成的材料或简化处置。两类处置都必须产生可归档的闭合事实：前者由任务和执行记录闭合，后者由系统完成记录闭合。

处方列表和详情作为统一查询能力，是为了同时支撑医生历史处方、患者处方查看、药房发药、病案汇总和管理端查询。患者侧接口只是授权过滤视图。

病案归档使用完整性检查、归档快照和补充记录，是为了让归档成为可解释的业务节点，而不是简单把 `VisitCase` 标记结束。

统一认证入口和当前用户接口是为了支撑医生端、医技端、药房端和管理端入口，避免患者登录接口被扩展后语义混乱。JWT 中保留 activeRole，使前端路由守卫和后端授权口径一致。

AI 能力通过请求响应模型、`AiApplicationService` 和 `AiInteractionRecord` 隔离，是为了支持真实大模型、课程接口、模拟服务和 RAG 的替换，同时保留失败降级、RAG 依据追溯和人工确认解释。RAG 追溯字段进入 AI 调用记录而不是只保存在知识库模块，是为了在知识条目后续停用、改版或替换检索实现后，仍能说明当时使用的知识版本和检索依据。

基础资料使用启停和历史快照，是为了让管理端可维护新业务选择规则，同时不破坏历史病历、处方、费用和病案可追溯性。

质量反馈采用轻量记录表，而非完整质控系统，是为了满足“诊疗质量反馈”闭环和答辩统计，不扩大为真实医疗质量管理平台。患者文本说明统一落到 `feedbackText`，AI 采纳或修改原因统一落到 `modifyReason` 和 `riskHandlingResult`，可以避免患者评价、医生 AI 反馈和管理端列表在字段命名上各自发散。

统一退款模型独立于支付模型，是为了让挂号、检查、检验、处置、处方和退药共享一套可审计状态机，并支持部分退款、失败重试、收费员处理和病案归档阻断判断。`PaymentRecord` 保持原支付和汇总状态，`RefundRecord` 表达每次退款事实，避免多个业务模块各自实现不一致的退费字段。

初诊记录和诊断记录独立于 `VisitCase`，是为了让坐诊核心链路具备可修订、可审计、可被 AI 和病历生成稳定引用的数据来源。`VisitCase` 只保存当前指针和主阶段，避免把临床文本、诊断历史和流程状态混在一个实体中。

处方 AI 审核使用明细版本或明细哈希作为确认基线，是为了防止医生审核后修改处方明细再沿用旧审核结果。该约束可通过处方 `detailVersion`、审核记录业务对象关联和确认接口校验实现，不依赖前端自觉刷新。

病历草稿采用可读取、可恢复、带编辑锁的持久化实体，是为了支撑 AI 病历生成这种长流程页面在刷新、切换设备或 AI 超时后的恢复能力，同时保证已确认正式病历不会被旧草稿覆盖。

正式病历和病历草稿拆分状态枚举，是为了让 `medical_record_drafts` 承担 AI 生成、医生编辑、锁定、过期和确认生命周期，而 `medical_records` 只承担保存、归档、修订和作废等正式病历生命周期，避免正式病历表出现未确认草稿态。

处方支付成功后立即创建 `DispenseRecord(PENDING)`，是为了让药房待发药列表、患者取药状态和病案归档都读取同一个发药状态真相。`Prescription(PAID)` 只表示费用已支付，不再兼任待发药状态来源。

检查、检验和需要执行的处置支付后统一持久到 `TASK_CREATED`，是为了把“支付事实”和“任务可执行事实”拆开：`PaymentRecord(PAID)` 表示已收费，订单状态表示下游任务已经具备持久入口。这样医技任务列表、处置任务列表、患者处置记录和病案归档可以直接按任务或执行记录判断，不需要猜测短暂的 `PAID` 状态是否已经补偿完成。

退药闭合采用 `DispenseStatus + PharmacyReturnRecord.refundClosureStatus + RefundRecord` 组合判断，是为了避免库存回补完成但退款仍悬挂时被误认为流程闭合。`RETURN_REQUESTED` 是退药处理中状态，`RETURNED` 是退药事实和退款闭合都满足后的业务终态。

患者处方使用 `/api/patient/prescriptions` 专用契约，是为了把患者本人过滤、AI 审核摘要裁剪、支付摘要、发药摘要、退药退款摘要和不可见原因固定下来，避免前端直接复用通用处方列表时泄露医生端字段或遗漏患者页面所需状态。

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

## 修订说明（v6）

| 审查意见 | 修改措施 |
|---------|---------|
| AI 医嘱建议到检查、检验、处置创建之间缺少可实现的医生确认契约。 | 新增 `AiOrderSuggestionDecision`、`OrderSuggestionConfirmation` 和三个医嘱创建 DTO 的确认字段，要求 visitCaseId、sourceAiRecordId、suggestionItemId、项目明细、医生确认/修改/拒绝状态、修改或拒绝原因、临床目的、优先级、费用生成方式和幂等号；明确采纳、修改和拒绝写回 `AiInteractionRecord` 与 `QualityFeedbackRecord`，只有确认或修改确认才生成正式订单和费用。 |
| 挂号费支付闭环没有落到实体、状态和接口，取消退费规则不一致。 | 默认启用挂号费支付门禁，在 `Registration` 和 `registrations` 表加入 paymentRecordId、paymentStatus、feeSnapshot 和取消原因；新增 `RegistrationStatus` 的 PAYMENT_PENDING、REFUND_PENDING、REFUND_FAILED 等状态，定义 CREATED -> PAYMENT_PENDING -> WAITING 流转；细化挂号创建响应、取消接口和未支付、已支付未接诊、退款中、退款失败、已接诊场景规则。 |
| 检查 / 检验任务状态与医嘱状态映射不完整，结果保存接口可能绕过任务生命周期。 | 将 `MedicalTechTask` 明确为实体和结果保存门禁，新增 `MedicalTechTaskStatus`，定义支付成功创建任务、接收任务、保存结果时任务、订单和结果三者同步完成；结果保存接口改为必须传 taskId、orderId、orderVersion 和幂等号，并对重复提交、任务取消、订单版本变化和已完成冲突返回 409。 |
| 多个“当前有效唯一 / 非取消状态唯一”约束无法按当前 MySQL 字段表直接落库。 | 为 `payment_records`、`treatment_execution_tasks`、`dispense_records`、`pharmacy_return_records` 补充 `activeFlag` 或生成列方案，使用可空有效标记组合唯一索引实现 MySQL 可落库约束，并在并发设计中说明状态变更时置 NULL、唯一冲突转 409、应用层状态条件更新和幂等号兜底。 |
| 处方“医生确认前必须 AI 审核”的要求在状态机和接口中存在可绕过路径。 | 在 `Prescription` 和 `prescriptions` 表补充 aiReviewBypassed、bypassReason、degradedAiRecordId 和 riskHandlingNote；细化 `/api/prescription/create`、`/api/prescription/check`、`/api/prescription/confirm`，默认要求有效 aiReviewRecordId，只有 AI 服务失败、紧急手动或教学降级配置才允许带完整绕过原因确认，并写入审计和质量反馈。 |
| 管理端页面路由与基础资料接口分组不完全对应，前端可直接编码性仍有缺口。 | 补充管理端页面到接口映射，明确 `/admin/departments`、`/admin/staff`、`/admin/catalogs` 四个 tab、`/admin/schedules`、`/admin/accounts`、`/admin/templates`、`/admin/knowledge` 的接口、表单字段和启停校验提示，使前端可按页面直接组织 `adminCatalogApi`。 |

## 修订说明（v7）

| 审查意见 | 修改措施 |
|---------|---------|
| 门诊初诊记录和诊断确认缺少独立领域对象与落表设计，坐诊核心链路无法直接编码。 | 新增 `InitialConsultationRecord` 和 `DiagnosisRecord`，明确与 `VisitCase` 的当前指针关系、保存/修订规则、医生归属、接口请求响应字段、AI 辅助诊断和病历生成读取规则，并在字段表中加入 `initial_consultation_records`、`diagnosis_records` 及对应索引和版本约束。 |
| AI 病历草稿已要求落表，但缺少草稿读取和恢复接口。 | 为 `MedicalRecordDraft` 增加编辑锁、过期时间和确认后只读规则；新增 `GET /api/medical-record/drafts/{draftId}` 与 `GET /api/medical-record/drafts?visitCaseId=...`，并在就诊概览、前端病历页和长流程恢复规则中返回可恢复草稿摘要和跳转动作。 |
| 退款终态与病案归档判定存在字段缺口。 | 为 `RefundRecord` 和 `refund_records` 增加 `manualClosed`、`closedBy`、`closedReason`、`closedAt`，新增 `CLOSED_MANUALLY` 状态和人工关闭接口；明确 `FAILED_FINAL` 不等价于已关闭，病案归档必须读取人工关闭依据并在退款详情、就诊概览和归档摘要展示。 |
| 处方手动 AI 审核与处方确认之间的关联规则不够闭合。 | 细化 `/api/prescription/check` 在传入 prescriptionId 时必须持久化 AI 审核记录并回写 `aiReviewRecordId`、审核时间、基线版本或明细哈希；为处方表增加 `detailVersion`、`aiReviewCheckedAt`、`aiReviewBaselineVersion`、`aiReviewDetailHash`，确认接口校验审核记录归属和最新明细基线。 |
| 处置创建服务边界在接口和应用服务描述中不一致。 | 统一由 `OrderApplicationService` 创建检查、检验和处置订单及费用，`TreatmentApplicationService` 只负责处置支付后的任务、执行记录、更正和退款联动；同步更新医嘱创建接口、服务职责和设计决策。 |
| 前端路由树与后续页面映射存在不一致，管理端和收费员端实现入口不完整。 | 在路由树补齐 `/admin/schedules`、`/admin/accounts`，增加 `cashierApi` 和收费员日结映射；明确 `/api/admin/payments/settlement` 可授权 `CASHIER` 访问，并提供 `/api/cashier/settlement` 作为收费员端语义化别名。 |

## 修订说明（v8）

| 审查意见 | 修改措施 |
|---------|---------|
| 默认挂号费门禁下，`VisitCase` 创建与未支付取消后的处置规则不闭合。 | 明确默认策略为挂号费支付成功后才创建 `VisitCase`、冻结预问诊并生成候诊票；挂号创建响应在支付门禁下返回 `visitCaseId=null`，未支付取消只关闭 `Registration` 和 `PaymentRecord` 并恢复预问诊预绑定，不进入患者就诊历史、医生工作台和病案。已支付未接诊退号时已有 `VisitCase` 进入 `CLOSED_CANCELLED`，并定义过滤和响应字段。 |
| 收费员/管理端费用记录查询入口不足，未完整支撑“收费信息查询与管理”。 | 新增 `GET /api/cashier/payments`、`GET /api/cashier/payments/{paymentRecordId}`、`GET /api/admin/payments` 和详情入口，明确筛选字段、响应字段、角色权限、隐私脱敏、可执行动作，以及与退款、发票、日结的跳转关系；同步补充 `/cashier/payments`、`/admin/payments`、`cashierApi` 和管理端页面映射。 |
| 处置项目 `requiresExecution=false` 的状态流转没有定义。 | 明确 `executionRequired=true` 支付后创建处置任务并通过接收、执行、记录闭合；`executionRequired=false` 支付成功后不创建任务，由系统生成 `TreatmentExecutionRecord(SYSTEM_COMPLETED)` 并直接推进 `TreatmentOrder.COMPLETED`。同步更新患者处置展示、归档条件、退费边界、接口冲突和字段表。 |
| 正式病历与病历草稿的状态模型混用。 | 拆分草稿解析/编辑状态与正式病历状态：`MedicalRecordDraftParseStatus`、`MedicalRecordDraftEditStatus` 只用于草稿生命周期，正式 `MedicalRecordStatus` 仅保留 `SAVED`、`ARCHIVED`、`AMENDED`、`VOIDED`。同步更新生成接口、保存接口、草稿详情、字段表、归档规则和前端恢复规则。 |
| 药房待发药记录的创建时机不明确，`DispenseRecord` 状态真相与可选记录冲突。 | 明确处方支付成功后由支付成功回调或药房服务幂等创建 `DispenseRecord(PENDING)`，药房待发药列表以该记录为主查询，发药确认以 `dispenseRecordId` 为主入口；补充重复支付、缺失记录补偿、患者取药状态、退药前置校验、病案归档和字段唯一约束。 |

## 修订说明（v9）

| 审查意见 | 修改措施 |
|---------|---------|
| 处方支付成功响应引用了不存在的处方状态。 | 统一处方状态、就诊阶段和发药状态：处方支付成功后 `prescriptionStatus=PAID`，`visitStage=PHARMACY_PENDING`，`dispenseStatus=PENDING`；药房开始配药才进入 `DISPENSING`。同步更新状态机、支付接口、药房接口、字段表、前端页面映射和设计决策。 |
| 已支付退号时的病案归档状态使用了未定义取值。 | 为 `CaseArchiveStatus` 增加 `NOT_REQUIRED` 和 `CANCELLED`，规定已支付未接诊退号成功后 `VisitCase.stage=CLOSED_CANCELLED`、`VisitCase.archiveStatus=CANCELLED`；若不创建 `CaseArchive` 行，也必须以 `VisitCase.archiveStatus` 构造只读归档响应，并在医生待办和病案待办中过滤。 |
| 处方 AI 审核失败路径引用了未定义状态。 | 新增 `PrescriptionAiReviewStatus` 作为审核视图状态，AI 审核失败由 `aiReviewStatus=FAILED`、`AiInteractionRecord.callStatus/parseStatus/failureReason` 表达，处方保持 `DRAFT` 或原可编辑状态；补充重试、确认阻断、降级确认、前端按钮状态和审计规则。 |
| 收费员费用详情声明支持支付确认，但缺少对应写接口。 | 新增 `POST /api/cashier/payments/{paymentRecordId}/confirm`，明确收款方式、当前收费员、模拟流水号、幂等号、状态校验、发票生成、业务事件、审计字段、`PaymentApplicationService` 复用支付成功用例和 `cashierApi.confirmPayment` 前端映射。 |
| 部分核心查询接口过于概略，不能直接指导前端页面和后端 DTO 实现。 | 细化 `GET /api/doctor/list`、`GET /api/doctor/detail`、`GET /api/medical-record/list`、`GET /api/medical-record/detail`、`GET /api/patient/medical-records` 的请求字段、响应字段、分页规则、角色过滤、状态可见性、错误场景和可执行动作；医生详情补充排班号源摘要，病历详情补充正式病历结构、归档状态、来源草稿和动作。 |

## 修订说明（v10）

| 审查意见 | 修改措施 |
|---------|---------|
| 医生队列、叫号和接诊接口仍停留在接口名罗列，坐诊主入口无法直接编码。 | 细化 `QueueTicketStatus`、医生队列过滤规则和 `GET /api/doctor/queue`、`POST /api/doctor/queue/call`、`POST /api/doctor/queue/pass`、`POST /api/doctor/queue/recall`、`POST /api/consultation/start`，补充请求字段、队列项响应字段、叫号/过号/重叫/接诊状态转移、并发叫号 409、幂等规则、已支付退号或退款中记录过滤，以及 `RegistrationStatus`、`QueueTicket.status`、`VisitCaseStage` 的同步关系。 |
| 患者取药状态接口缺少可实现契约，与患者端取药查看不匹配。 | 新增患者取药列表和详情契约 `GET /api/patient/dispenses`、`GET /api/patient/dispenses/{dispenseRecordId}`，明确 visitCaseId、prescriptionId、dispenseStatus、日期范围和分页筛选，响应包含发药记录、处方摘要、药品明细摘要、支付状态、发药状态、发药时间、药房备注、退药状态、退款摘要、可查看详情动作和不可见原因；规定只能查询本人数据，未支付处方不进入列表。 |
| 部分退药场景下处方状态枚举与流程描述不一致。 | 收敛核心教学范围为整张退药，明确 `DispenseStatus.PARTIALLY_RETURNED` 和退药明细只作为扩展保留；未启用部分退药配置时部分退药请求返回 409 或 501，`PrescriptionStatus` 不返回部分退药状态；如启用扩展，必须同步扩展处方状态、患者视图、病案归档和退款联动。 |
| `VisitCaseStage` 只有枚举和零散引用，缺少可执行的阶段推进规则。 | 新增 `VisitLifecyclePolicy` 阶段推进表，按挂号支付、叫号、接诊、初诊、医嘱确认、医嘱支付、结果完成、诊断确认、处方确认、处方支付、发药退药闭合、病历保存、完整性检查、归档和已支付退号列出当前条件、目标阶段、回退规则、并行子流程优先级和读模型刷新规则。 |
| 账号启停接口与账号状态字段不匹配，管理端账号维护存在实现歧义。 | 将账号状态更新明确为 `PATCH /api/admin/accounts/{id}/status`，兼容 `/enabled` 但只允许 ENABLED/DISABLED 切换；补充 `AccountStatus`、锁定/解锁规则、角色启停边界、默认角色停用处理、既有 token 在账号或角色停用后的 403 返回、账号字段表和管理端账号页面表单字段及错误提示。 |

## 修订说明（v11）

| 审查意见 | 修改措施 |
|---------|---------|
| 医生叫号“同医生同日最多一个未接诊 CALLED 票”的并发兜底不可落库实现。 | 在 `QueueTicket`、字段表、叫号接口、异常流程和并发设计中增加 `activeCalledFlag` 或 MySQL 生成列方案，建立 `queueDate + doctorId + activeCalledFlag` 唯一索引；叫号写入 `CALLED` 时置 1，过号、接诊、完成、取消时置空；唯一冲突统一转换为 409 并返回当前叫号票摘要。 |
| 检查、检验、处置支付成功后的订单状态口径不一致。 | 将检查、检验和需执行处置的支付后持久订单状态统一为 `TASK_CREATED`，支付事实由 `PaymentStatus.PAID` 表达；补充支付成功响应、医技任务保存门禁、处置任务创建、字段表、患者处置记录和归档判定中的状态口径。 |
| 挂号和候诊票的 `FINISHED` 终态没有触发事件和落库规则。 | 新增结束接诊/完成就诊事件与 `POST /api/consultation/finish` 契约，定义 `RegistrationStatus.FINISHED`、`QueueTicketStatus.FINISHED`、`finishedAt`、医生队列默认过滤、患者挂号历史展示和 `VisitCaseStage` 按子流程重算规则。 |
| 退药状态与退款闭合的边界不清。 | 明确 `RETURN_REQUESTED` 保持到退药审核、库存回补和退款闭合均满足，`RETURNED` 才表示整张退药业务闭合；在 `PharmacyReturnRecord` 增加 `refundClosureStatus`，并同步患者处方、取药视图、归档检查和异常流程。 |
| 患者处方查询视图缺少独立契约。 | 新增 `GET /api/patient/prescriptions` 和 `GET /api/patient/prescriptions/{prescriptionId}` 专用契约，明确本人过滤、筛选字段、响应字段、AI 审核摘要裁剪、支付/发药/退药/退款摘要、状态可见性、错误码和前端页面映射。 |

## 修订说明（v12）

| 审查意见 | 修改措施 |
|---------|---------|
| 挂号列表 / 待支付挂号恢复契约不足，患者端长流程恢复仍有实现缺口。 | 细化 `GET /api/registration/list`，新增 `GET /api/registration/{registrationId}`，明确筛选字段、本人过滤、分页、待支付/已支付/已取消/退款中/已完成响应字段、可执行动作、不可执行原因和 403/404/409 行为；同时补充支付成功后通过支付响应和挂号详情查询 visitCaseId、queueTicketId、queueTicketNo 的规则，以及前端 `registrationStore` 和长流程恢复策略。 |
| 质量反馈接口要求保存患者文本说明，但字段表缺少对应持久化字段。 | 将质量反馈文本统一命名为 `feedbackText`，在 `QualityFeedbackRecord` 描述、患者反馈接口、AI 采纳反馈接口、管理端反馈列表和 `quality_feedback_records` 字段表中同步补充；区分患者评价使用 score+feedbackText，AI 采纳反馈使用 adoptionStatus、modifyReason、riskHandlingResult 和可选 feedbackText。 |
| RAG / 知识库追溯要求与 AI 调用记录字段表不一致。 | 在 `AiInteractionRecord` 和 `ai_interaction_records` 字段表中补充 `knowledgeVersion`、`retrievedEntryRefsJson`、`ragContextSummary`、`retrievalTraceRef`，并在 AI 请求响应模型、知识库治理、异常流程和设计决策中明确患者、医生/医技、管理员侧的展示裁剪和追溯规则。 |
| `Registration.queueTicketId` 的文字描述与落表设计不一致。 | 统一为由 `queue_tickets.registrationId` 持有一对一候诊票关系，删除 `Registration` 持有 `queueTicketId` 的表述；明确挂号详情、列表、支付成功响应和医生队列中的 `queueTicketId` / `queueTicketNo` 均通过 `QueueTicket.registrationId` 唯一反查。 |

## 修订说明（v13）

| 审查意见 | 修改措施 |
|---------|---------|
| 缺少“演示合理性 / 过度医疗”约束落点，未充分响应可信演示要求。 | 新增 `OrderAppropriatenessPolicy` 和 `AppropriatenessWarning` 设计，补充项目适应场景、低价值提示、AI 置信度、红旗症状说明、overrideReason、质量反馈记录、前端 warning 和“普通感冒直接 CT”联调测试要求；同步更新 AI 辅助、医嘱创建、AI 请求响应模型、目录字段、决策记录字段和异常矩阵。 |
| 患者费用查询接口过粗，难以支撑患者端支付、费用查询、发票和退款跳转。 | 扩展 `GET /api/payment/list` 的分页、日期、支付方式、发票、退款、关键字等筛选和响应字段，新增患者授权详情 `GET /api/payment/{paymentRecordId}`，统一 paymentRecordId、paymentNo、businessType、businessId、业务对象跳转、createdAt、paidAt、payableUntil、invoiceSummary、refundSummary、availableActions 和 disabledReasons；同步前端患者费用页映射。 |
| 处置执行人员的角色、人员归属和授权规则仍不够闭合。 | 明确 `TREATMENT_OPERATOR` 为独立员工角色，补充员工档案字段、管理端筛选与表单、执行科室归属、跨科室授权、医生代执行配置、任务接收和执行保存角色矩阵、403/409 行为、执行人审计字段和处置任务/记录表结构。 |
| 患者、医生、医技侧质量反馈查询入口已有引用，但接口粒度不完整。 | 细化患者反馈查询分页字段和响应字段，扩展医生与医技质量查询字段，新增统一补充维护接口 `PATCH /api/quality/{feedbackId}`，明确可编辑期限、自动生成记录补充规则、覆盖/追加策略、权限过滤、字段必填规则和 409 冲突行为；同步前端质量页映射和 `quality_feedback_records` 字段。 |

## 修订说明（v14）

| 审查意见 | 修改措施 |
|---------|---------|
| 患者支付接口缺少统一的补偿、幂等和刷新恢复语义。 | 新增 `PaymentPayResult` 公共响应外壳，固定 paymentRecordId、paymentStatus、businessType、businessId、paidAt、stateVersion、idempotentReplay、compensationPending、compensationType、retryAfter、refreshTargets、availableActions、disabledReasons 和 traceId；细化挂号、检查/检验、处置、处方支付成功及补偿中响应，统一重复支付、幂等重放、业务撤回、并发支付和下游补偿失败的 200/409 规则。 |
| 退款 `FAILED_FINAL` 与人工关闭归档判定存在逻辑矛盾。 | 收敛为单一状态机规则：`FAILED_FINAL` 永远不是可归档终态，人工关闭成功必须推进为 `CLOSED_MANUALLY`；`manualClosed`、`closedBy`、`closedReason`、`closedAt` 只作为 `CLOSED_MANUALLY` 的必填审计字段；同步更新归档条件、人工关闭接口、退款详情、异常流程和字段约束。 |
| AI 用药建议到处方草稿的采纳闭环弱于检查、检验、处置建议。 | 新增 `MedicationSuggestionDecision`、`MedicationSuggestionConfirmation` 和 `medication_suggestion_decisions` 表；要求每条候选药品有稳定 `suggestionItemId`，处方创建接收 `medicationSuggestionConfirmations`，处方明细保存来源建议项、采纳状态、修改/拒绝原因和风险处理说明，并自动写入 `QualityFeedbackRecord`。 |
| 处方确认后的处方状态推进口径不够明确。 | 移除对外持久 `DOCTOR_CONFIRMED` 状态，医生确认事实改由 `confirmedAt`、`confirmedBy` 和确认摘要表达；确认处方同步生成费用后状态固定为 `PAYMENT_PENDING`，响应返回 paymentRecordId 和 paymentStatus，支付成功后再进入 `PAID` 并由发药记录表达药房待办。 |
| 多角色账号模型与员工档案 `roleType` 单值设计存在实现歧义。 | 将员工档案改为 `staffRoleSetJson`、`qualificationSetJson`、`roleDepartmentScopesJson` 和 `roleScopeVersion` 的多角色/多资质模型；明确 `RoleAssignment` 控制工作台入口、`StaffProfile` 控制业务授权范围，JWT 增加 activeStaffRole 和 activeRoleScopeVersion，管理端员工和账号表单增加角色一致性校验及同步规则。 |

## 修订说明（v15）

| 审查意见 | 修改措施 |
|---------|---------|
| 处方草稿编辑、明细增删改、确认前删除和未支付撤回缺少可编码接口。 | 新增 `PUT /api/prescription/{prescriptionId}`、`DELETE /api/prescription/{prescriptionId}` / discard、`POST /api/prescription/{prescriptionId}/withdraw`，明确请求字段、状态校验、detailVersion/detailHash 更新、旧 AI 审核失效、未支付费用取消、已支付转退款/退药、响应字段和 409 场景；同步补充服务职责、字段表、前端映射和异常矩阵。 |
| AI 用药建议“拒绝但不开方”缺少独立确认入口。 | 新增 `POST /api/ai/medication-suggest/{aiRecordId}/decisions`，支持 `ACCEPTED`、`MODIFIED`、`REJECTED`、`IGNORED`；全部拒绝或忽略时不创建空处方，只写 `MedicationSuggestionDecision`、更新 `AiInteractionRecord.confirmationStatus` 并生成质量反馈；接受或修改时可创建/更新处方草稿。 |
| `VisitCaseStage.REGISTERED` 临时态缺少补偿失败和队列缺失时的可见规则。 | 明确 `REGISTERED` 仅用于挂号费已支付但候诊票未落地的临时恢复阶段；补充挂号详情、就诊概览、actions、支付响应、医生队列过滤、患者提示、补偿阈值、人工补建候诊票接口 `/api/registrations/{registrationId}/queue-ticket/rebuild`、退号退款分支和字段表补偿状态。 |
| 检查、检验、处置医嘱撤回缺少统一写接口。 | 新增 `POST /api/orders/{orderType}/{orderId}/cancel-or-refund` 统一撤回/退费契约，覆盖未支付取消费用、已支付未接收任务取消并创建退款、已接收/已完成禁止或人工审核、退款失败锁定、幂等、状态版本、任务联动和统一响应刷新字段；处置旧接口改为委托该统一用例。 |
