# 东软智慧云脑诊疗平台架构级 OOD 设计方案（v3）

## 概述

本方案面向 Spring Boot 3、Spring MVC、Spring Data JPA、Spring AI、MySQL、JWT、Knife4j，以及 Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia 的前后端分离教学项目。系统以微服务作为实际落地形态，而不是模块化单体或未来拆分说明。各服务独立部署、独立持有数据、独立发布 Knife4j 文档，通过 API 网关向前端暴露统一入口，并通过同步 REST/OpenFeign 与异步领域事件完成协作。

平台围绕一次门诊 `VisitCase` 串联患者预问诊、智能分诊、挂号候诊、医生坐诊、检查检验、处置、处方、收费支付、发票日结、药房发药、病历病案归档、WebSocket 通知、Spring AI 辅助和 RAG 检索。AI 输出只作为建议、草稿、初步报告、风险提示或排班草案，必须由医生、医技人员、药师或管理员确认后才进入正式业务状态。

核心设计目标如下：

- 微服务是实际运行架构。服务边界、数据归属、对外 API、事件、服务间依赖、部署拓扑和文档入口均按独立服务设计。
- AI 能力统一由 `ai-service` 通过 Spring AI 封装。业务服务不能直接裸 HTTP 调用模型，也不能在本地拼接模型调用细节。
- 同步 REST/OpenFeign 只用于用户即时交互、短链路校验和跨服务查询；跨服务状态推进通过事件、Outbox/Inbox、幂等键、Saga 和补偿完成。
- 前端只访问 `api-gateway`。REST、SSE、WebSocket、Knife4j 聚合入口、JWT 登录和角色路由都经网关统一暴露。
- 拓展能力全部作为必做能力纳入设计，包括 WebSocket 实时通知、AI 流式响应、RAG、Prompt 模板工程、影像 AI 分析、AI 医生排班、前后端分离部署、微服务部署和服务间协作。

## 微服务划分

### 服务总览

`api-gateway` 是统一入口服务，负责路由、CORS、JWT 初步校验、限流、请求追踪、WebSocket/SSE 透传、Knife4j 文档聚合和前端 API base URL 汇聚。它不持有业务数据，不做医疗状态决策。

`auth-service` 负责账号、登录、JWT 签发、角色切换、服务间 token、角色授权基础配置和权限缓存。它拥有账号、角色、权限点、角色权限绑定和登录身份数据，不拥有患者病历或员工业务档案。

`catalog-service` 负责科室、员工/医生业务档案、医生排班、药品、检查项目、检验项目、处置项目、处方模板公共目录、AI 排班草案保存和管理端基础资料。它拥有主数据、目录版本、启停状态和排班正式事实，是其他服务校验基础资料可用性的来源。

`patient-service` 负责患者档案、预问诊会话、患者侧就诊历史读模型、预问诊摘要和患者授权视图。它拥有 `PatientProfile`、`PreConsultationSession` 和患者侧缓存读模型。

`registration-service` 负责医生可挂号号源查询、挂号、退号、候诊、叫号、过号、重叫和候诊队列。它拥有 `Registration`、`QueueTicket` 和挂号候诊状态。

`outpatient-service` 负责门诊坐诊、初诊、诊断、医嘱确认、检查/检验/处置订单事实源、就诊概览和病案主索引。它拥有 `VisitCase`、`InitialConsultationRecord`、`DiagnosisRecord`、`ExaminationOrder`、`LabTestOrder`、`TreatmentOrder` 和 `VisitOverview` 读模型。

`medical-tech-service` 负责检查、检验、医技执行任务、最终结果、结果更正、影像附件元数据、检查 AI 初步报告复核、检验 AI 初步报告复核和影像 AI 分析复核。它拥有执行任务、最终结果、影像附件和医技复核记录；检查/检验订单事实源仍属于 `outpatient-service`。

`treatment-service` 负责门诊非药品处置项目的执行任务、执行记录、退费后取消执行和结果回流。它拥有处置执行任务与执行事实；处置订单事实源属于 `outpatient-service`，处置项目基础资料属于 `catalog-service`。

`prescription-service` 负责处方草稿、处方模板套用、AI 用药建议采纳映射、AI 处方审核结果绑定、处方确认、处方撤回和处方支付/发药状态读模型。它拥有 `Prescription`、`PrescriptionItem` 和处方审核业务状态。

`billing-service` 负责费用、费用明细、模拟支付、退款、发票、发票补打/重打、门诊收费日结和收费员工作台。它拥有 `ChargeBill`、`ChargeItem`、`PaymentRecord`、`RefundRecord`、`InvoiceRecord`、`InvoicePrintRecord` 和 `SettlementRecord`，是支付事实、退款事实、发票事实和日结事实的唯一来源。

`pharmacy-service` 负责待发药队列、配药、发药、退药和模拟库存变动。它拥有 `DispenseRecord`、`PharmacyReturnRecord` 和药房执行状态；药品目录归属 `catalog-service`。

`medical-record-service` 负责正式病历、AI 病历草稿、病案资料归集、完整性检查、归档和归档后补充。它拥有 `MedicalRecord`、`MedicalRecordDraft`、`CaseArchive` 和病案补充记录。

`ai-service` 负责所有 Spring AI 能力、Prompt 模板、模型配置、RAG、Embedding、向量检索、AI 调用记录、流式输出、AI 流式会话、模拟模型和降级实现。它拥有 `AiInteractionRecord`、`AiStreamSession`、`AiStreamFragment`、`PromptTemplateDefinition`、`PromptTemplateVersion`、`KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata` 和 AI 场景配置。

`notification-service` 负责 WebSocket 会话、通知落表、通知已读、重连补拉和跨角色 topic 分发。它拥有 `NotificationRecord`、`NotificationDelivery` 和 WebSocket 会话索引。

### 数据所有权

每个服务拥有独立 MySQL schema 或独立库，禁止跨服务直接 join 和跨服务直接写表。服务间共享对象只传递业务 id、快照和事件，不共享 JPA 实体。历史业务记录保留名称、价格、规格、医生、科室、项目和模板版本快照，避免目录变更污染历史记录。

跨服务读需求通过三种方式解决：用户即时查询使用同步 REST/OpenFeign；列表和工作台使用服务内读模型；跨流程状态刷新使用领域事件更新读模型。`outpatient-service` 的 `VisitOverview` 是门诊工作台读模型，不是所有数据的事实源。

### 服务间依赖方向

`api-gateway` 依赖所有后端服务的路由与文档元数据，但不被业务服务反向调用。

`auth-service` 不依赖业务服务。其他服务依赖它校验用户 token 或 service token。

`catalog-service` 是主数据上游，被挂号、门诊、处方、医技、处置、药房、收费和 AI 排班流程查询。它不调用下游业务服务推进业务状态，只订阅必要的排班应用和目录引用统计事件。

`patient-service` 可同步调用 `ai-service` 完成预问诊分诊编排，可查询 `registration-service` 和 `outpatient-service` 的患者授权读视图。挂号成功、就诊归档和病历发布由事件回写患者侧读模型。

`registration-service` 同步查询 `catalog-service` 排班号源，创建挂号费用时调用或发布给 `billing-service`。支付成功后它发布候诊事件，并触发 `outpatient-service` 创建就诊主索引。

`outpatient-service` 是门诊医嘱事实源。它同步查询目录、患者摘要、AI 建议和费用状态，发布订单确认事件、诊断事件和就诊状态事件。

`medical-tech-service`、`treatment-service`、`pharmacy-service` 都是执行侧服务，只在支付成功或处方支付成功后创建执行任务，不反向修改门诊订单事实，而是发布执行结果事件供 `outpatient-service` 更新读模型。

`billing-service` 接收各业务服务的费用创建请求或费用创建事件，发布支付、退款、发票和日结事件。它不直接创建医技、处置或药房任务。

`ai-service` 被业务服务调用，不主动写业务服务状态。AI 结果通过 aiRecordId、结构化响应和事件被业务服务绑定、审核或采纳。

`notification-service` 只消费通知事件和业务事件，不参与业务状态决策。

### 服务内模块结构

每个业务服务内部采用 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 的分层。Controller 负责 HTTP 边界和 Knife4j 文档；Application Service 负责用例编排和事务边界；Domain 保存实体、值对象、策略和状态机；Repository 只访问本服务数据库；Event Adapter 负责发布与消费跨服务事件。

`ai-service` 内部拆为 Scenario、Prompt、RAG、Model Adapter、Streaming、Record、Mock 七个子模块。业务服务只能依赖 `AiScenarioClient` 或场景化 API，不依赖 `ChatClient`、`ChatModel`、`EmbeddingModel` 或 `VectorStore`。

## 通信、一致性与可靠性

### 同步 REST/OpenFeign 边界

同步 REST/OpenFeign 用于需要立即返回结果的场景：登录验权、目录查询、角色权限查询、医生排班查询、挂号前号源校验、预问诊 BFF 编排、AI 非流式调用、AI 流式会话创建、就诊概览拉取、费用列表、药房待办列表、病案详情查询和 Knife4j 文档查看。

同步调用不得在多个服务之间形成长链事务。若一个用例必须跨服务推进状态，发起服务只提交本地事务和 Outbox 事件，其他服务幂等消费后更新本地状态。

### 异步事件边界

异步事件用于跨服务状态传播：`RegistrationCreatedEvent`、`RegistrationCancelledEvent`、`RegistrationPaidEvent`、`VisitCaseCreatedEvent`、`QueueChangedEvent`、`MedicalOrderConfirmedEvent`、`TreatmentOrderConfirmedEvent`、`ChargeBillCreatedEvent`、`PaymentSucceededEvent`、`RefundAppliedEvent`、`RefundSucceededEvent`、`MedicalTechTaskCreatedEvent`、`MedicalTechTaskCompletedEvent`、`TreatmentTaskCreatedEvent`、`TreatmentCompletedEvent`、`PrescriptionConfirmedEvent`、`PrescriptionPaidEvent`、`DispenseCompletedEvent`、`CaseArchivedEvent`、`AiHighRiskDetectedEvent`、`AiStreamCompletedEvent`、`ScheduleSuggestionAppliedEvent`、`NotificationRequestedEvent`。

事件通过本地 Outbox 表、消息队列或教学环境中的可靠轮询分发实现。消费者以 `eventId` 和业务幂等键写入 Inbox 去重，重复消费返回已处理结果。事件 payload 必须包含事件 id、发生服务、业务对象 id、业务类型、版本号、操作者、发生时间、traceId 和必要快照。

### Saga 与补偿

挂号 Saga：`registration-service` 创建挂号和待缴费引用，`billing-service` 创建挂号费用，支付成功后 `registration-service` 创建候诊票并发布 `RegistrationPaidEvent`，`outpatient-service` 创建 `VisitCase`。若候诊票创建失败，Inbox 重试；若排班已失效，进入人工处理并允许退费。

医嘱 Saga：`outpatient-service` 确认检查、检验或处置订单并发布 `MedicalOrderConfirmedEvent`，`billing-service` 创建费用。支付成功后，检查/检验由 `medical-tech-service` 创建执行任务，处置由 `treatment-service` 创建执行任务。退款成功后，执行侧根据任务状态取消未执行任务或标记需人工退费处理。

处方 Saga：`prescription-service` 确认处方并发布 `PrescriptionConfirmedEvent`，`billing-service` 创建处方费用，支付成功后 `pharmacy-service` 创建待发药记录。退药由 `pharmacy-service` 发起退药事实，再由 `billing-service` 处理退款。

病案归档 Saga：`medical-record-service` 读取各服务状态或消费读模型，存在未支付、未执行、退款处理中、结果未完成、药房未发药或病历未确认时阻止归档；只存在通知失败或非阻塞 AI 降级时允许带 warning 归档。

### 幂等与事件可靠性

所有创建、支付、退款、叫号、接诊、保存结果、确认发药、AI 调用、AI 流式会话、通知投递和排班应用接口都要求 `Idempotency-Key`。服务端以业务对象、动作类型和幂等号建立唯一约束。重复请求返回原结果，不重复创建费用、订单、任务、通知或 AI 调用记录。

每个服务维护 Outbox 和 Inbox。Outbox 与业务状态同事务提交，后台发布器按状态投递；Inbox 记录 `eventId`、handler、处理状态、重试次数和失败原因。若事件版本落后于本地版本，消费者记录跳过；若依赖对象缺失，事件进入可重试或死信列表，由管理端查看和重放。

## 认证授权与文档

前端登录只访问 `api-gateway`，网关转发到 `auth-service`。`auth-service` 签发 JWT，claims 至少包含 accountId、activeRole、roles、patientId、staffId、departmentId、profileId、tenant 或教学班级标识、expiresAt。多角色账号通过切换角色获得新 token。

网关做 token 解析、过期检查和基础角色路由控制。各业务服务仍必须进行方法级授权，不能信任前端路由。患者只能访问本人数据；医生只能访问本人接诊、授权科室或被转诊授权的数据；检查医生、检验医生、药房人员、收费员和管理员按角色访问对应工作台。

服务间调用使用内部 JWT、mTLS 或网关签发的 service token。service token claims 包含 callerService、allowedScopes、traceId 和过期时间。业务服务对服务间请求校验 scope，例如 `billing.charge.create`、`billing.payment.read`、`ai.scene.invoke`、`ai.stream.manage`、`notification.publish`、`catalog.schedule.apply`。

角色授权基础配置由 `auth-service` 拥有，`catalog-service` 可维护员工业务档案和岗位归属。权限点分为页面菜单权限、业务操作权限和服务间 scope。管理端角色/权限基础配置通过 `auth-service` API 完成，员工与角色绑定通过 `auth-service` 和 `catalog-service` 协作完成。

Knife4j 文档按服务分别暴露，例如 `/auth/doc.html`、`/catalog/doc.html`、`/outpatient/doc.html`、`/billing/doc.html`、`/ai/doc.html`，也可由网关聚合成统一入口。每个服务的 API 文档必须标注角色、幂等头、错误码、事件副作用、服务间依赖和是否支持 SSE/WebSocket。

## 核心抽象

### 身份与基础资料

`UserAccount` 是认证聚合根，承担登录凭据、账号状态和默认角色。它属于 `auth-service`，只表达认证语义。

`RoleDefinition` 是角色定义实体，承担角色编码、角色名称、启停和角色类型。它用实体而非枚举，是因为教学项目需要在管理端展示和调整角色能力。

`PermissionDefinition` 是权限点实体，承担菜单、操作和服务 scope 的权限语义。它与 `RolePermissionBinding` 协作支撑前端路由守卫、后端方法级授权和服务间鉴权。

`RoleAssignment` 是账号角色子实体，表达账号具备的业务角色和启停状态。一个账号可以同时是医生、管理员或收费员，因此不能用单个枚举字段替代。

`PatientProfile` 是患者长期档案，承担身份、联系方式、过敏史和既往史。它属于 `patient-service`，一次就诊只引用患者 id 和快照。

`StaffProfile` 是员工业务档案，承担姓名、工号、科室、岗位、职称、可挂号标志、可执行项目能力和启停状态。它属于 `catalog-service`，认证账号只引用员工 id。

`Department` 是科室基础资料，承担科室编码、类型、位置、启停和可挂号属性。它为挂号、医技、处方、药房和管理端提供目录约束。

`DoctorSchedule` 是正式排班实体，承担医生、科室、日期、时段、号源、挂号费、剩余号源、启停和来源。挂号服务通过同步查询和事件快照校验号源。

`DrugCatalogItem`、`ExaminationCatalogItem`、`LabTestCatalogItem` 和 `TreatmentCatalogItem` 是目录项目实体，分别承担药品、检查、检验和处置项目的名称、规格、价格、适用范围、启停和版本。业务订单保存这些项目的快照而非直接依赖当前目录。

`PrescriptionTemplate` 是处方模板实体，归属 `catalog-service`。它可见范围包括公共、科室、个人和管理员维护范围；模板发布后形成历史快照，处方套用时保存模板版本与药品快照。模板只提高录入效率，不替代医生确认、处方审核或人工责任。

### 患者、挂号与门诊坐诊

`PreConsultationSession` 是患者预问诊会话，承担多轮消息、症状描述、病史、诉求、AI 分诊结果、摘要、绑定状态和授权范围。挂号前只归属患者，挂号成功后绑定 `registrationId` 和 `visitCaseId`。

`PreConsultationMessage` 是会话消息实体，表达患者输入、系统追问、AI 分诊片段和人工补充。它与 `AiInteractionRecord` 通过 aiRecordId 关联，便于医生读取摘要而不暴露模型原始细节。

`Registration` 是挂号聚合根，承担排班选择、挂号费用引用、支付状态、取消、退号和退费入口。它属于 `registration-service`，不会直接修改处方、病历或支付表。

`QueueTicket` 是候诊票实体，承担队列号、叫号、过号、重叫、接诊和结束状态。它通过 `QueueChangedEvent` 通知患者端和医生端刷新。

`VisitCase` 是一次门诊就诊主索引，承担患者、接诊医生、科室、挂号引用、主阶段和归档线索。它属于 `outpatient-service`，只保存跨流程索引和总体阶段，不吞并各子流程状态。

`InitialConsultationRecord` 是初诊记录实体，承载医生首轮接诊事实，是 AI 辅助诊断、检查检验建议、处置建议、病历生成和病案归档的输入真相。

`DiagnosisRecord` 是诊断确认实体，承担诊断文本、编码、依据、版本和更正关系。处方、病历和病案均读取最新有效诊断记录。

`VisitOverview` 是读模型，聚合挂号、候诊、医嘱、支付、医技、处置、处方、药房、病历、病案和通知摘要。它不是聚合根，前端用它恢复长流程页面。

### 检查、检验、处置与影像分析

`ExaminationOrder`、`LabTestOrder` 和 `TreatmentOrder` 都归属 `outpatient-service`，是医生确认后的医嘱事实源。它们保留项目快照、临床目的、AI 建议来源、支付引用、执行服务引用和状态。

`TreatmentOrder` 的状态机为草稿、医生确认、待缴费、已缴费、待执行、执行中、已完成、取消、退费中、已退费。草稿和医生确认发生在门诊侧；待执行之后的执行事实由 `treatment-service` 维护，并通过事件回写门诊读模型。

`MedicalOrderStatusPolicy` 是医嘱状态策略接口，封装检查、检验、处置订单从草稿到确认、缴费、执行和取消的合法流转。它采用 interface，是因为三类医嘱共享状态语义但补偿和执行服务不同。

`MedicalTechTask` 是医技执行任务，关联检查或检验订单，承担接收、开始执行、完成和取消状态。它属于 `medical-tech-service`，AI 初步报告不改变任务执行状态。

`ExaminationResult` 和 `LabTestResult` 是最终结果实体，承担报告文本、结构化指标、附件引用、录入人、审核人和更正版本。最终结果由医技人员确认保存。

`AiPreliminaryReport` 是检查或检验 AI 初步报告复核对象，属于 `medical-tech-service`。它保存 aiRecordId、报告草稿、风险等级、RAG 引用、人工复核状态和被采纳到最终报告的映射，不是正式检查/检验结果。

`ImageAttachment` 是影像或附件元数据，承担样例图片、检查任务、存储引用、缩略图、采集部位和展示参数。教学环境可以使用示例图片或对象存储引用。

`ImageAiAnalysisRecord` 是影像 AI 分析记录，承担分析类型、模型或模拟来源、发现文本、风险等级、置信度、mask/box/heatmap overlay JSON、人工复核状态和报告引用。它独立建模，是为了让影像分析既可展示叠加层，也可被医技人员复核后写入最终报告。

`TreatmentExecutionTask` 和 `TreatmentExecutionRecord` 分别表达处置执行待办和执行事实。`TreatmentExecutionTask` 由 `treatment-service` 在收到处置订单已支付事件后创建；处置完成后发布事件刷新医生端、患者端和病案读模型。

### 处方、收费、发票、日结与药房

`Prescription` 是处方聚合根，承担草稿、模板来源、AI 审核绑定、医生确认、支付状态、发药状态和撤回。确认前必须有当前明细对应的 AI 审核记录，除非配置允许降级并填写人工旁路原因。

`PrescriptionItem` 是处方明细实体，保存药品快照、剂量、用法、数量和 AI 建议采纳信息。它不直接引用药品当前价格作为历史费用依据。

`PrescriptionTemplateApplication` 是模板套用记录，表达模板版本、套用人、套用时间、修改差异和处方引用。它让模板历史快照与处方审核衔接，避免模板变更后无法解释处方来源。

`ChargeBill` 是收费单聚合根，承担业务类型、业务对象、患者、费用状态、应收金额、实收金额、退款金额、支付记录和发票引用。业务类型明确区分挂号、检查、检验、处置、处方、退药补偿等来源。

`ChargeItem` 是费用明细实体，保存目录快照、单价、数量、金额、优惠或减免、业务来源和是否可退。检查、检验、处置和处方均以费用明细驱动患者缴费展示。

`PaymentRecord` 是模拟支付事实，承担支付方式、支付金额、支付状态、支付时间、支付流水和收费员/患者操作来源。它属于 `billing-service`，其他服务只保存 paymentRecordId 或 chargeBillId。

`RefundRecord` 是统一退款事实，覆盖挂号、检查、检验、处置、处方和退药退款。它与 `RefundOperationLog` 协作支撑退款申请、确认、处理、失败重试和幂等。

`InvoiceRecord` 是模拟发票实体，承担发票号、收费单、开票状态、作废状态和打印次数。`InvoicePrintRecord` 是补打/重打历史，单独保存打印人、打印时间和原因，不改变原支付事实。

`SettlementRecord` 是门诊收费日结聚合根，承担收费员、日期范围、收款汇总、退款汇总、发票汇总、差异说明、生成状态和导出记录。它只汇总已完成支付和已处理退款，不直接改变支付事实。

`DispenseRecord` 是发药事实，承担配药、发药、发药人、时间和处方引用。`PharmacyReturnRecord` 表达退药事实，并通过退款事件与 `billing-service` 协作。

### 病历病案

`MedicalRecordDraft` 是 AI 或医生生成的病历草稿，允许医生编辑，不是正式病历。AI 草稿绑定 aiRecordId 和流式会话最终结果。

`MedicalRecord` 是正式病历实体，承担主诉、现病史、既往史、体格检查、辅助检查、诊断、处置、处方和随访建议等结构化内容。它必须由医生确认保存。

`CaseArchive` 是病案归档聚合根，承担一次就诊资料完整性检查、归档状态、归档人、归档时间和补充说明。它通过跨服务读模型和事件判断是否存在未完成支付、退款、检查、处置、处方、发药或病历。

`CaseArchiveSupplement` 是归档后补充记录，避免归档后直接覆盖历史资料。

### AI 能力与 Spring AI

`AiInteractionRecord` 是 AI 调用记录，承担场景、业务对象、请求摘要、响应摘要、原始响应引用、Prompt 版本、模型配置、RAG 命中、流式状态、解析状态、风险等级、降级状态和人工确认状态。所有 AI 场景必须落表。

`AiScene` 至少包括 `TRIAGE`、`DIAGNOSTIC_ASSIST`、`ORDER_SUGGESTION`、`MEDICATION_SUGGESTION`、`PRESCRIPTION_REVIEW`、`MEDICAL_RECORD_DRAFT`、`EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST`、`IMAGE_ANALYSIS`、`SCHEDULE_SUGGESTION`。

`AiScenarioService` 是场景接口族，定义各 AI 场景的业务级契约。它采用 interface，是为了让业务服务依赖稳定语义，而非依赖模型供应商。

`SpringAiGateway` 是 `ai-service` 内部适配器，封装 Spring AI 的 `ChatClient`、`ChatModel`、`EmbeddingModel`、`VectorStore`、结构化输出解析和 streaming API。业务服务不能直接访问该适配器。

`SpringAiConfig` 是模型配置对象，承载 provider、model、base URL、key、timeout、temperature、mock profile、stream enabled、RAG enabled、embedding model 和 vector store 配置。配置由 profile 区分真实模型、课程代理、本地模型和模拟实现。

`PromptTemplateDefinition` 表达 Prompt 场景、变量、安全约束、输出 JSON schema、启停状态和归属。`PromptTemplateVersion` 表达具体版本、发布时间、发布人和回滚关系。AI 调用记录必须写入模板版本。

`KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob` 和 `VectorIndexMetadata` 共同表达 RAG 工程链路。文档导入后切分为 chunk，EmbeddingJob 调用 Spring AI `EmbeddingModel` 写入 `VectorStore`，索引元数据记录模型、维度、版本和启停。

`RagRetrievalService` 负责按场景、患者上下文和知识库版本检索片段，并把命中片段、分数和引用写入 AI 调用记录。业务服务只看到引用摘要，不直接操作向量库。

`AiStreamSession` 是流式会话实体，承担 sessionId、aiRecordId、scene、owner、sequence 游标、状态、取消标记、降级标志、错误原因、最终结果引用和过期时间。它支撑前端创建、取消、重连、状态查询、最终结果查询和片段补拉。

`AiStreamFragment` 是流式片段实体，保存 sequence、eventType、contentDelta、ragRefs、partialJson、timestamp 和 checksum。它让 SSE 断线后可以按 lastEventId 或 sequence 补拉。

`MockChatModelAdapter` 和 `MockStreamingAdapter` 是模拟实现，必须位于 `ai-service` 的 Spring AI 适配边界内。模型不支持真实流式时，模拟适配器把完整结果拆分为一致的流式事件。

### AI 排班草案

`ScheduleSuggestionDraft` 属于 `catalog-service`，表达一次 AI 排班建议草案。它保存请求条件、目标科室、日期范围、生成状态、aiRecordId、草案版本、冲突汇总、采纳状态、应用结果和管理员备注。草案由 `ai-service` 生成建议内容，由 `catalog-service` 保存、校验和应用。

`ScheduleSuggestionItem` 是草案明细，表达建议日期、时段、医生、科室、号源、挂号费、建议依据、冲突列表、采纳状态、人工修改痕迹、应用结果和失败原因。它支持部分采纳、单条忽略和人工修改后应用。

`ScheduleConflict` 是排班冲突值对象，表达医生时间冲突、科室号源冲突、停诊冲突、员工不可用、重复排班和规则冲突。它使 AI 建议与正式排班唯一约束之间有可解释的衔接。

### 通知

`NotificationEvent` 是跨服务通知事件，表达触发来源、eventId、目标用户、目标角色、科室、visitCase、通知类型、风险等级和 payload。它是事件而非实体，用于连接业务服务和通知服务。

`NotificationRecord` 是通知落表实体，承担标题、内容、类型、目标、业务引用、已读状态和过期时间。需要可追溯或需补拉的通知必须落表。

`NotificationDelivery` 是投递记录，表达某个用户或 topic 的投递状态、最后尝试时间、失败原因和已读时间。

`WebSocketSessionRegistry` 是运行时会话注册组件，维护用户、角色、科室、visitCase topic 到 WebSocket session 的映射。它是基础设施组件，不作为业务真相。

## 关键行为契约

### 患者预问诊与分诊

患者预问诊由 `patient-service` 暴露 BFF/业务编排接口。前端先创建 `PreConsultationSession`，再追加患者消息；当患者请求分诊时，`patient-service` 调用 `ai-service` 的 `TRIAGE` 场景，并把 aiRecordId、推荐科室、推荐医生、推荐理由、紧急程度和摘要写回会话。`/api/ai/triage` 是服务间或网关受控 AI 场景接口，不作为患者端直接维护会话状态的入口。

患者确认挂号时，挂号请求携带 `preConsultationSessionId` 和可选 `triageResultId`。挂号成功后由事件把会话绑定到 `registrationId` 和 `visitCaseId`。医生端读取预问诊摘要时通过 `outpatient-service` 或 `patient-service` 授权接口获取，只允许当前接诊医生、授权科室医生和管理员查看。

### 挂号、收费与候诊

`registration-service` 校验排班快照并创建挂号，随后请求 `billing-service` 创建挂号收费单。患者或收费员完成模拟支付后，`billing-service` 发布 `PaymentSucceededEvent`，payload 中标明 businessType 为 `REGISTRATION`、businessId、chargeBillId、paymentRecordId、patientId、amount 和支付来源。`registration-service` 幂等创建候诊票，`outpatient-service` 创建 `VisitCase`，`notification-service` 推送候诊变化。

退号时，`registration-service` 判断候诊和接诊状态。可退号则发起退款申请或调用 `billing-service` 退款接口；退款成功后取消候诊票并发布队列变化事件。已接诊或已产生后续医嘱的挂号只能进入人工处理。

### 医生坐诊、医嘱与处置

医生通过队列叫号和接诊。保存初诊后，医生可调用 AI 辅助诊断与医嘱建议。`ai-service` 返回可审核建议，医生选择采纳、修改、拒绝或手工覆盖。正式检查、检验和处置订单由 `outpatient-service` 创建并成为事实源。

检查、检验和处置订单创建后进入医生确认和待缴费状态。`outpatient-service` 发布统一 `MedicalOrderConfirmedEvent`，payload 中用 orderType 区分 `EXAMINATION`、`LAB_TEST`、`TREATMENT`，并包含订单 id、项目快照、金额、visitCaseId、patientId 和医生信息。`billing-service` 据此创建费用。支付成功事件仍以 businessType 区分检查、检验和处置，执行侧服务据此创建任务。

处置订单的执行由 `treatment-service` 负责。它只在收到处置已支付事件后创建 `TreatmentExecutionTask`，执行人员接收、开始、完成后发布 `TreatmentCompletedEvent`。`outpatient-service` 消费事件更新处置订单读模型为已完成，并把处置记录纳入 `VisitOverview` 和病案归档资料。

### 检查、检验、AI 初步报告与影像分析

检查或检验支付成功后，`medical-tech-service` 创建 `MedicalTechTask`。医技人员接收、开始执行后，可调用检查 AI 初步报告、检验 AI 初步报告或影像 AI 分析。AI 初步报告输入为订单快照、任务信息、结构化指标、附件摘要、影像元数据或患者上下文；输出为初步报告、风险等级、引用知识片段、aiRecordId 和人工复核状态。

影像 AI 分析保存为 `ImageAiAnalysisRecord`，包括 findingText、riskLevel、confidence、overlayJson、source、reviewStatus 和 aiRecordId。医技人员可以采纳、修改或拒绝 AI 结果；只有最终保存的 `ExaminationResult` 或 `LabTestResult` 才作为正式报告进入门诊医生端。

结果完成事件刷新医生端、患者端和病案读模型，并触发 WebSocket 通知。若通知失败，医生端仍可通过 `VisitOverview` 看到最终结果。

### 处方、模板、AI 审核、收费与药房

医生可从公共、科室或个人处方模板生成处方草稿。套用模板时，`prescription-service` 通过 `catalog-service` 获取模板版本和药品快照，并保存 `PrescriptionTemplateApplication`。处方模板的维护、发布、停用和可见范围归属 `catalog-service`；处方草稿、审核和确认归属 `prescription-service`。

处方审核通过 `ai-service` 的 `PRESCRIPTION_REVIEW` 场景完成，高风险结果触发通知。医生确认处方后，`prescription-service` 发布 `PrescriptionConfirmedEvent`，`billing-service` 创建处方费用。患者支付成功后 `PaymentSucceededEvent` 的 businessType 为 `PRESCRIPTION`，`pharmacy-service` 创建待发药记录。药房确认发药后发布 `DispenseCompletedEvent`，患者端和医生端收到通知。

退药由药房发起，`pharmacy-service` 记录退药事实并请求 `billing-service` 处理退款。退款成功后处方和发药读模型更新，病案归档检查按退药后状态判断是否闭合。

### 收费、发票和日结闭环

收费单创建来源有两类：业务服务同步请求创建费用，或业务服务发布费用创建事件后由 `billing-service` 消费创建。挂号可使用同步创建以便立即返回支付入口；检查、检验、处置和处方优先使用事件创建以降低耦合。无论来源如何，`billing-service` 都以 businessType、businessId 和 Idempotency-Key 保证不重复创建。

支付成功事件 payload 必须区分 `REGISTRATION`、`EXAMINATION`、`LAB_TEST`、`TREATMENT`、`PRESCRIPTION` 和 `PHARMACY_RETURN_ADJUSTMENT`，并包含 chargeBillId、paymentRecordId、patientId、visitCaseId、amount、paidAt、operatorRole 和 itemSnapshots。下游执行服务只根据明确 businessType 创建对应任务。

发票由 `billing-service` 在支付成功后按配置自动生成或由收费员手动生成。发票详情、补打、重打、作废和打印历史均通过独立接口管理。日结由收费员或管理员按日期、收费员和收款方式生成，汇总支付、退款、发票和差异说明；日结生成后不修改支付事实，只保存汇总快照和导出记录。

### 病历病案

医生调用 AI 病历生成获得草稿。草稿支持流式输出，医生编辑确认后保存正式病历。`medical-record-service` 进行完整性检查，确认挂号、医技、处置、处方、支付、发药、退款和病历均闭合后归档。

归档时读取各服务状态或本地事件读模型。未完成支付、退款处理中、检查/检验结果未完成、处置未执行、处方未发药或正式病历缺失是 blocking item；通知失败、AI 降级、RAG 命中为空是 warning item。

### AI 流式响应

前端先调用 AI 流式会话创建接口，获得 sessionId、aiRecordId 和 SSE URL。随后通过 SSE 连接接收 `start`、`chunk`、`citation`、`partial-json`、`final`、`error`、`done` 事件。每个事件都有 sequence，前端按 sequence 缓存并展示。

用户取消时调用取消接口，`AiStreamSession` 从 `STREAMING` 转为 `CANCEL_REQUESTED`，模型适配器停止或忽略后续片段，最终转为 `CANCELLED`。SSE 断线后，前端以 lastEventId 或 last sequence 调用片段补拉接口，再重连或直接查询最终结果。模型完成、解析失败、降级完成和用户取消都必须写入 `AiInteractionRecord` 和 `AiStreamSession`。

### AI 医生排班

管理员在管理端选择科室、日期范围、医生可用时间、历史挂号量、历史接诊量和规则约束，调用 `catalog-service` 创建排班建议任务。`catalog-service` 组装目录上下文并调用 `ai-service` 的 `SCHEDULE_SUGGESTION` 场景。`ai-service` 生成结构化建议并返回 aiRecordId；`catalog-service` 保存 `ScheduleSuggestionDraft` 和 `ScheduleSuggestionItem`，执行冲突校验并标记每条建议的可采纳性。

管理员可编辑草案、部分采纳、忽略单条建议或重新校验冲突。应用时由 `catalog-service` 使用正式排班唯一约束和乐观锁写入 `DoctorSchedule`。成功和失败结果回写到草案，并发布 `ScheduleSuggestionAppliedEvent`。

## API 契约

所有前端接口经网关使用 `/api/{service}/...` 或网关聚合后的业务路径。统一响应结构包含 code、message、data、traceId。认证失败返回 401，角色不足返回 403，资源不存在返回 404，参数错误返回 400，状态冲突返回 409，服务暂不可用返回 503。创建、支付、确认、保存、发药、退款、AI 调用和排班应用接口都需要 `Idempotency-Key`。

### 身份与权限接口

身份接口包括 `POST /api/auth/login`、`GET /api/auth/me`、`POST /api/auth/switch-role`、`POST /api/auth/logout`、`GET /api/auth/permissions/me`。

角色权限管理接口包括 `GET /api/auth/admin/roles`、`POST /api/auth/admin/roles`、`PUT /api/auth/admin/roles/{id}`、`POST /api/auth/admin/roles/{id}/enable`、`POST /api/auth/admin/roles/{id}/disable`、`GET /api/auth/admin/permissions`、`PUT /api/auth/admin/roles/{id}/permissions`、`PUT /api/auth/admin/accounts/{id}/roles`。

### Catalog 管理端基础资料接口

科室管理接口包括 `GET /api/catalog/admin/departments`、`POST /api/catalog/admin/departments`、`PUT /api/catalog/admin/departments/{id}`、`POST /api/catalog/admin/departments/{id}/enable`、`POST /api/catalog/admin/departments/{id}/disable`。

员工/医生管理接口包括 `GET /api/catalog/admin/staff`、`POST /api/catalog/admin/staff`、`PUT /api/catalog/admin/staff/{id}`、`GET /api/catalog/admin/doctors`、`GET /api/catalog/doctors`、`GET /api/catalog/doctors/{id}`、`POST /api/catalog/admin/staff/{id}/enable`、`POST /api/catalog/admin/staff/{id}/disable`。

排班管理接口包括 `GET /api/catalog/admin/schedules`、`POST /api/catalog/admin/schedules`、`PUT /api/catalog/admin/schedules/{id}`、`POST /api/catalog/admin/schedules/{id}/enable`、`POST /api/catalog/admin/schedules/{id}/disable`、`GET /api/catalog/schedules/available`。

药品、检查、检验和处置项目管理接口包括 `GET/POST/PUT /api/catalog/admin/drugs`、`POST /api/catalog/admin/drugs/{id}/enable`、`POST /api/catalog/admin/drugs/{id}/disable`、`GET/POST/PUT /api/catalog/admin/examination-items`、`GET/POST/PUT /api/catalog/admin/lab-test-items`、`GET/POST/PUT /api/catalog/admin/treatment-items` 以及对应启停接口。列表接口支持编码、名称、科室、类别、启停和分页筛选。

处方模板管理接口包括 `GET /api/catalog/prescription-templates`、`GET /api/catalog/prescription-templates/{id}`、`POST /api/catalog/admin/prescription-templates`、`PUT /api/catalog/admin/prescription-templates/{id}`、`POST /api/catalog/admin/prescription-templates/{id}/publish`、`POST /api/catalog/admin/prescription-templates/{id}/disable`、`POST /api/catalog/prescription-templates/{id}/apply`、`GET /api/catalog/prescription-templates/{id}/versions`。模板接口必须返回归属、可见范围、模板版本、历史快照、药品快照和是否可用于处方审核。

### 患者、预问诊与挂号接口

患者接口包括 `POST /api/patient/register`、`GET /api/patient/info`、`PUT /api/patient/info`、`GET /api/patient/visits`。

预问诊 BFF 接口包括 `POST /api/patient/pre-consultations`、`POST /api/patient/pre-consultations/{id}/messages`、`POST /api/patient/pre-consultations/{id}/triage`、`GET /api/patient/pre-consultations/{id}/summary`、`POST /api/patient/pre-consultations/{id}/bind-registration`、`POST /api/patient/pre-consultations/{id}/bind-visit`。

医生端预问诊读取接口包括 `GET /api/outpatient/visits/{visitCaseId}/pre-consultation-summary`。授权规则为当前接诊医生、同科授权医生、管理员和患者本人可读。

挂号接口包括 `GET /api/registrations/available-schedules`、`POST /api/registrations`、`GET /api/registrations`、`GET /api/registrations/{id}`、`POST /api/registrations/{id}/cancel`。

### 门诊、医嘱与处置接口

门诊接口包括 `GET /api/outpatient/doctor/queue`、`POST /api/outpatient/doctor/queue/call`、`POST /api/outpatient/doctor/queue/pass`、`POST /api/outpatient/doctor/queue/recall`、`POST /api/outpatient/consultations/start`、`POST /api/outpatient/consultations/initial-record`、`POST /api/outpatient/diagnoses/confirm`、`GET /api/outpatient/visits/{visitCaseId}/overview`、`GET /api/outpatient/visits/{visitCaseId}/actions`。

医嘱接口包括 `POST /api/outpatient/orders/examinations`、`POST /api/outpatient/orders/lab-tests`、`POST /api/outpatient/orders/treatments`、`POST /api/outpatient/orders/{id}/confirm`、`POST /api/outpatient/orders/{id}/cancel`、`GET /api/outpatient/visits/{visitCaseId}/orders`。

处置执行接口包括 `GET /api/treatment/tasks`、`GET /api/treatment/tasks/{id}`、`POST /api/treatment/tasks/{id}/accept`、`POST /api/treatment/tasks/{id}/start`、`POST /api/treatment/tasks/{id}/complete`、`POST /api/treatment/tasks/{id}/cancel-after-refund`。

### 医技、AI 初步报告与影像接口

医技接口包括 `GET /api/medical-tech/tasks`、`GET /api/medical-tech/tasks/{id}`、`POST /api/medical-tech/tasks/{id}/accept`、`POST /api/medical-tech/tasks/{id}/start`、`POST /api/medical-tech/tasks/{id}/results`、`POST /api/medical-tech/results/{id}/revise`。

检查/检验 AI 初步报告编排接口包括 `POST /api/medical-tech/tasks/{id}/ai-examination-report-assist`、`POST /api/medical-tech/tasks/{id}/ai-lab-report-assist`、`GET /api/medical-tech/tasks/{id}/ai-preliminary-reports`、`POST /api/medical-tech/ai-preliminary-reports/{id}/review`。响应包含 preliminaryReportId、aiRecordId、draftReport、riskLevel、ragRefs、reviewStatus 和 adoptedToResult 状态。

AI 场景底层接口包括 `POST /api/ai/examination-report-assist`、`POST /api/ai/lab-report-assist`、`POST /api/ai/image-analysis`，主要由医技服务或网关受控调用。

影像接口包括 `POST /api/medical-tech/tasks/{id}/images`、`GET /api/medical-tech/tasks/{id}/images`、`GET /api/medical-tech/images/{imageId}/analysis`、`POST /api/medical-tech/images/{imageId}/analysis/review`。影像分析响应包含 imageId、analysisRecordId、analysisType、findingText、riskLevel、confidence、overlayJson、source、reviewStatus、aiRecordId。

### 处方、收费、发票、日结和药房接口

处方接口包括 `POST /api/prescriptions`、`POST /api/prescriptions/from-template`、`POST /api/prescriptions/{id}/ai-review`、`POST /api/prescriptions/{id}/confirm`、`POST /api/prescriptions/{id}/withdraw`、`GET /api/prescriptions`、`GET /api/prescriptions/{id}`。

收费接口包括 `POST /api/billing/charge-bills`、`GET /api/billing/charge-bills`、`GET /api/billing/charge-bills/{id}`、`GET /api/billing/charge-bills/{id}/items`、`POST /api/billing/charge-bills/{id}/pay`、`GET /api/billing/payments`、`GET /api/billing/payments/{id}`。

退款接口包括 `GET /api/billing/refunds`、`POST /api/billing/refunds/apply`、`POST /api/billing/refunds/{id}/confirm`、`POST /api/billing/refunds/{id}/process`、`GET /api/billing/refunds/{id}`。

发票接口包括 `GET /api/billing/invoices`、`GET /api/billing/invoices/{id}`、`POST /api/billing/charge-bills/{id}/invoice`、`POST /api/billing/invoices/{id}/reprint`、`POST /api/billing/invoices/{id}/void`、`GET /api/billing/invoices/{id}/print-records`。

日结接口包括 `POST /api/billing/settlements/generate`、`GET /api/billing/settlements`、`GET /api/billing/settlements/{id}`、`GET /api/billing/settlements/{id}/details`、`GET /api/billing/settlements/{id}/export`。

药房接口包括 `GET /api/pharmacy/dispenses`、`GET /api/pharmacy/dispenses/{id}`、`POST /api/pharmacy/dispenses/{id}/prepare`、`POST /api/pharmacy/dispenses/{id}/confirm`、`POST /api/pharmacy/returns`、`GET /api/pharmacy/returns`。

### 病历病案接口

病历病案接口包括 `POST /api/medical-records/generate`、`POST /api/medical-records`、`GET /api/medical-records`、`GET /api/medical-records/{id}`、`GET /api/case-archives/{visitCaseId}`、`POST /api/case-archives/check`、`POST /api/case-archives/archive`、`POST /api/case-archives/supplement`。

### AI、Prompt、RAG、流式和排班接口

AI 场景接口包括 `POST /api/ai/triage`、`POST /api/ai/diagnostic-assist`、`POST /api/ai/order-suggestion`、`POST /api/ai/medication-suggest`、`POST /api/ai/prescription-review`、`POST /api/ai/medical-record-draft`、`POST /api/ai/examination-report-assist`、`POST /api/ai/lab-report-assist`、`POST /api/ai/image-analysis`、`POST /api/ai/schedule/suggest`。

AI 流式会话管理接口包括 `POST /api/ai/stream-sessions`、`GET /api/ai/stream-sessions/{sessionId}/events`、`POST /api/ai/stream-sessions/{sessionId}/cancel`、`GET /api/ai/stream-sessions/{sessionId}/status`、`GET /api/ai/stream-sessions/{sessionId}/result`、`GET /api/ai/stream-sessions/{sessionId}/fragments?afterSequence=...`。SSE 断线重连可使用 `Last-Event-ID` 或 afterSequence 补拉片段。

AI 流式事件统一为 `start`、`chunk`、`citation`、`partial-json`、`final`、`error`、`done`。事件字段包含 sessionId、aiRecordId、scene、sequence、contentDelta、ragRefs、parseStatus、degraded、timestamp 和 traceId。`citation` 用于 RAG 命中片段，`partial-json` 用于结构化结果逐步解析，`final` 给出最终可保存结果，`done` 标记连接正常结束。

Prompt 和 RAG 管理接口包括 `GET /api/ai/admin/prompt-templates`、`POST /api/ai/admin/prompt-templates`、`POST /api/ai/admin/prompt-templates/{id}/versions`、`POST /api/ai/admin/prompt-templates/{id}/publish`、`POST /api/ai/admin/knowledge-documents/import`、`GET /api/ai/admin/knowledge-documents`、`POST /api/ai/admin/embedding-jobs`、`POST /api/ai/admin/vector-indexes/{id}/rebuild`、`POST /api/ai/admin/rag-test`。

AI 排班接口包括 `POST /api/catalog/admin/schedule-suggestions`、`GET /api/catalog/admin/schedule-suggestions`、`GET /api/catalog/admin/schedule-suggestions/{id}`、`PUT /api/catalog/admin/schedule-suggestions/{id}`、`POST /api/catalog/admin/schedule-suggestions/{id}/items/{itemId}/accept`、`POST /api/catalog/admin/schedule-suggestions/{id}/items/{itemId}/reject`、`POST /api/catalog/admin/schedule-suggestions/{id}/validate`、`POST /api/catalog/admin/schedule-suggestions/{id}/apply`。底层 AI 生成仍由 `POST /api/ai/schedule/suggest` 完成。

### 通知接口

通知接口包括 `GET /api/notifications`、`POST /api/notifications/{id}/read`、`POST /api/notifications/read-all`、`GET /api/notifications/unread-count`、`GET /ws/notifications`。WebSocket 握手携带 JWT，服务端按用户、角色、科室和 visitCase 订阅 topic。

## Spring AI 集成设计

`ai-service` 使用 Spring AI 管理模型提供商、Prompt、Embedding、VectorStore 和流式输出。`SpringAiConfig` 从配置中心或 `application.yml` 读取 provider、model、base-url、api-key、timeout、temperature、stream-enabled、rag-enabled、mock-profile、embedding-model、vector-store。业务服务只调用 `ai-service` 的 REST 或 Feign API，不使用裸 HTTP Client 调模型。

分诊、辅助诊断、医嘱建议、处方审核、病历生成、检查初步报告、检验初步报告、影像分析和排班建议都通过场景化 `AiScenarioService` 组织。每个场景先加载已发布的 Prompt 模板版本，再按配置执行 RAG 检索，随后调用 Spring AI `ChatClient` 或 `ChatModel`，最后进行结构化输出解析和记录落库。

结构化输出优先使用 Spring AI 的结构化输出能力或项目内 JSON schema 校验。解析失败时保留原始文本、parseStatus 和 degraded 标记，前端展示可读文本并允许人工继续。模型超时、限流或不可用时，`MockChatModelAdapter` 生成可演示的降级结果，业务主流程不被 AI 故障阻断。

RAG 链路由知识文档导入、切分、Embedding、向量索引、检索测试和命中展示组成。`KnowledgeDocument` 保存原始文档，`KnowledgeChunk` 保存片段和元数据，`EmbeddingJob` 负责批处理状态，`VectorIndexMetadata` 记录向量库版本。AI 调用记录保存 knowledgeBaseVersion、chunkRefs、score、promptVersion 和 ragContextSnapshotRef。

流式调用时，`ai-service` 将 Spring AI streaming token 映射为 SSE 事件并持久化 `AiStreamFragment`。模型不支持真实 streaming 时，模拟流式适配器按段拆分完整结果，仍输出相同事件模型。前端 `aiStore` 按 sessionId、aiRecordId 和 sequence 缓存分段，支持取消、重连后补齐最终结果和手动降级继续。

## WebSocket 通知设计

通知统一落在 `notification-service`。业务服务不直接维护 WebSocket session，而是发布 `NotificationEvent` 或业务事件。通知服务根据目标用户、角色、科室或 visitCase 生成 `NotificationRecord`，再向在线会话推送。

通知类型包括候诊叫号、过号、队列变化、支付成功、退款状态变化、检查检验结果完成、处置完成、AI 高风险审核、处方待支付、发药完成、退药退款、病案可归档、AI 排班草案完成、日结生成完成。payload 只包含跳转所需的业务 id 和摘要，不传递敏感完整病历。

`/ws/notifications` 握手阶段校验 JWT。订阅 topic 包括 `user:{id}`、`role:{role}`、`department:{id}`、`visit:{visitCaseId}`。服务端维护心跳和断线清理。前端断线后用最后收到的 eventId 调用通知列表补拉，避免丢消息。

通知幂等以 eventId 为准。同一事件对同一用户只生成一条有效通知。已读状态按用户维度保存，角色广播通知按接收用户展开 `NotificationDelivery`。

## 前端结构设计

前端部署为独立 Vue 3 应用，开发环境通过 Vite proxy 指向网关，演示或生产环境由 Nginx 托管静态资源并把 `/api`、`/ws`、`/sse` 反向代理到 `api-gateway`。前端不直连任何内部微服务。

路由按角色工作台组织：患者端包含预问诊、挂号、候诊、缴费、处方、取药、电子病历和通知；医生端包含队列、就诊工作台、预问诊摘要、AI 辅助、医嘱确认、处方、病历和病案；医技端包含检查检验任务、AI 初步报告、影像分析叠加展示和结果录入；药房端包含待发药、发药和退药；收费员端包含费用、退款、发票和日结；管理端包含基础资料、角色权限、Prompt 模板、知识库、AI 排班和质量统计。

Pinia stores 包括 `authStore`、`patientStore`、`preConsultationStore`、`registrationStore`、`visitStore`、`orderStore`、`medicalTechStore`、`treatmentStore`、`prescriptionStore`、`billingStore`、`pharmacyStore`、`medicalRecordStore`、`caseArchiveStore`、`aiStore`、`notificationStore`、`catalogStore`、`scheduleStore`、`permissionStore`。Store 只缓存 UI 状态和读模型，不作为业务事实源。

`aiStore` 维护流式会话、分段内容、citation、partial-json、final、error、cancelled、degraded、lastSequence 和 lastEventId。用户切换页面后可按 sessionId 或 aiRecordId 恢复最终结果。取消操作调用 AI 流式取消接口，不只关闭浏览器连接。

影像分析页面读取图片和 overlay JSON，以 canvas 或前端组件叠加 box、mask、heatmap 和发现文本。医技人员复核后才能把结论写入最终检查报告。

`notificationStore` 维护 WebSocket 连接、心跳、未读数、最近通知、断线状态和补拉游标。收到通知后仅刷新相关读模型，不在前端推断跨服务状态。

收费员工作台使用 `billingStore` 管理收费单、费用明细、支付、退款、发票、补打历史和日结查询。管理端基础资料页面使用 `catalogStore` 管理科室、员工、排班、项目、药品和处方模板；排班建议页面使用 `scheduleStore` 管理 AI 草案、冲突、部分采纳和应用结果。

## 错误处理策略

参数错误和业务状态冲突分开处理。参数错误返回 400，权限错误返回 401 或 403，状态版本冲突、重复消费、已支付重复支付、已发药重复发药、排班冲突等返回 409。跨服务不可用返回 503，并在响应中给出可重试、可手动继续或等待事件恢复的建议。

AI 错误分为配置错误、模板错误、RAG 错误、模型超时、模型限流、结构化解析失败、流式连接中断和内容安全失败。可降级场景返回 degraded 结果并记录 `AiInteractionRecord`；不可降级场景返回可解释错误，不创建正式业务对象。

异步事件失败不直接回滚上游本地事务。消费者记录失败原因、重试次数和死信状态。管理端可以查看失败事件并重放。病案归档检查必须把未处理失败事件视为 warning 或 blocking item。

收费错误按费用创建失败、支付失败、退款失败、发票失败和日结失败分类。支付失败不推进下游任务；退款失败不取消已执行状态；日结失败不影响原始支付和退款事实。

## 并发设计

服务内使用数据库唯一约束、乐观锁版本号和状态条件更新控制并发。号源扣减、叫号当前票、支付状态推进、医技任务接收、处方确认、发药确认、发票号生成、日结生成和排班应用都必须具备唯一约束或状态条件更新。

跨服务并发通过事件版本和幂等键控制。相同业务对象的重复事件不会重复创建任务、通知、费用或读模型。前端收到 409 后重新拉取 `VisitOverview` 或对应详情，不自行合并状态。

WebSocket 会话是运行时状态，不作为业务事实。SSE 流式输出按 sequence 排序，前端发现缺号时请求片段补拉、最终结果或重新连接，不拼接未知片段。

排班应用以医生、科室、日期、时段建立唯一约束。AI 草案应用前必须重新校验冲突，避免草案生成后人工新增排班导致重复号源。

## 部署设计

本地开发建议端口：前端 Vite `5173`，网关 `8080`，auth `8101`，catalog `8102`，patient `8103`，registration `8104`，outpatient `8105`，medical-tech `8106`，treatment `8107`，prescription `8108`，billing `8109`，pharmacy `8110`，medical-record `8111`，ai `8112`，notification `8113`。

基础设施包括 MySQL、Redis 或等价缓存、消息队列或 Outbox 轮询、向量库、对象存储或本地文件存储、Nginx。教学环境可使用 Docker Compose 启动基础设施和服务，Spring profile 区分 `dev`、`demo`、`mock-ai` 和 `prod-like`。

启动顺序为基础设施、auth、catalog、ai、notification、核心业务服务、gateway、frontend。前端只配置 `VITE_API_BASE_URL=/api`、`VITE_WS_BASE_URL=/ws` 和 `VITE_SSE_BASE_URL=/api/ai`，不直连内部服务。

每个后端服务独立打包为 Jar，独立暴露 Knife4j 文档。网关可以聚合文档入口。AI provider、key、base URL、mock profile、RAG 开关和 streaming 开关通过环境变量或配置中心注入，避免写死在业务代码。

## 设计决策

选择微服务作为实际架构，是因为需求明确要求服务边界、数据归属、服务间协作、JWT 传播、API 文档和微服务部署。若继续以模块化单体为主，会无法表达跨服务一致性、通知、AI 能力隔离和部署拓扑。

选择 `ai-service` 统一封装 Spring AI，是为了让业务服务依赖稳定场景契约，而不是依赖模型供应商、裸 HTTP、Prompt 拼接或向量库细节。Spring AI 负责模型、Embedding、VectorStore、Prompt 和 streaming 的技术边界，业务服务只处理 AI 结果是否被人工采纳。

选择 REST/OpenFeign 加事件协作，是为了在教学复杂度内平衡可理解性和微服务一致性。同步接口保证页面即时交互，事件保证支付、医技、药房、通知和病案读模型可以最终一致地推进。

选择 `outpatient-service` 作为检查、检验和处置订单事实源，是因为这些订单来自医生坐诊决策，必须与初诊、诊断、医嘱确认和就诊主索引保持一致。医技和处置服务只拥有执行事实，避免同一医嘱在多个服务中出现事实源竞争。

选择 `billing-service` 作为收费、支付、退款、发票和日结唯一事实源，是为了让检查、检验、处置、处方和药房流程都基于同一种支付事件推进，避免各业务服务各自维护收费状态导致不一致。

选择 SSE 承载 AI 流式输出、WebSocket 承载业务通知，是因为两者状态模型不同。AI 流式是一条请求的连续生成过程，适合 SSE、sequence 和片段补拉；通知是多业务事件主动推送，适合 WebSocket topic 和补拉。

选择独立影像 AI 分析模型，是因为影像展示需要 overlay、置信度、复核状态和报告引用，不能只作为一段医技报告文本保存。

选择 `catalog-service` 保存 AI 排班草案而不是由 `ai-service` 保存，是因为排班草案需要校验医生、科室、号源和正式排班唯一约束。`ai-service` 只负责生成建议，`catalog-service` 才是目录和排班事实源。

## 修订说明（v3）

| 审查意见 | 修改措施 |
|---------|---------|
| 目录/管理端基础资料接口缺失，无法支撑必做管理能力落地。 | 强化 `catalog-service` 职责，补充科室、员工/医生、排班、药品、检查项目、检验项目、处置项目、处方模板、角色权限协作的管理端 API；明确处方模板归属、可见范围、套用接口、历史快照和处方审核衔接。 |
| 收费、发票和日结设计没有形成完整接口闭环。 | 将 `billing-service` 扩展为费用、费用明细、支付、退款、发票、补打/重打和日结唯一事实源；补充收费 API、发票 API、日结 API、支付成功事件 payload 和各业务类型区分。 |
| 处置订单的数据归属和流程职责边界不清。 | 明确检查、检验、处置订单事实源均为 `outpatient-service`，`treatment-service` 只拥有处置执行任务和执行事实；补充 `TreatmentOrder` 状态机、统一医嘱确认事件和支付后创建执行任务流程。 |
| AI 排班草案模型被流程引用，但领域对象和返回契约不足。 | 新增 `ScheduleSuggestionDraft`、`ScheduleSuggestionItem`、`ScheduleConflict`，明确 `ai-service` 生成建议、`catalog-service` 保存草案、校验冲突、支持部分采纳并应用为正式 `DoctorSchedule`。 |
| AI 流式响应声明支持取消和重连，但缺少对应服务端接口。 | 补充 AI 流式会话管理 API，包括创建会话、SSE 事件、取消、状态查询、最终结果查询和按 sequence 补拉片段；明确 `AiStreamSession` 与 `AiInteractionRecord` 在完成、取消、断线、解析失败和降级完成时的状态转换。 |
| 预问诊/分诊接口职责重复，缺少会话创建和绑定契约。 | 区分 `patient-service` 的预问诊 BFF/业务编排接口与 `ai-service` 的底层分诊场景接口；补充会话创建、追加消息、调用分诊、查询摘要、绑定挂号/就诊和医生端授权读取摘要接口。 |
| 检查/检验 AI 初步报告接口没有覆盖，影响必做 AI 场景落地。 | 补充 `AiScene.EXAMINATION_REPORT_ASSIST`、`AiScene.LAB_REPORT_ASSIST`、`AiPreliminaryReport`、医技编排接口和底层 AI 场景接口，明确输入、输出、aiRecordId、RAG 引用和人工复核状态。 |
| 保持 Spring AI、通知、RAG、影像 AI、拓展功能必做和微服务实际落地架构不回退。 | 保留并强化 `ai-service` Spring AI 统一封装、Prompt/RAG 工程、WebSocket 通知、影像 AI 分析、前后端分离部署、服务级 Knife4j、服务间鉴权、Outbox/Inbox 和微服务部署拓扑。 |
