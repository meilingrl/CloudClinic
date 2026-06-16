# 东软智慧云脑诊疗平台架构级 OOD 设计方案（v4）

## 概述

本方案面向 Spring Boot 3、Spring MVC、Spring Data JPA、Spring AI、MySQL、JWT、Knife4j，以及 Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia 的前后端分离教学项目。系统以微服务作为实际落地形态，而不是模块化单体或未来拆分说明。每个服务独立部署、独立持有数据、独立暴露 Knife4j 文档，通过 API 网关向前端提供统一入口，并通过同步 REST/OpenFeign 与异步领域事件完成协作。

平台围绕一次门诊 `VisitCase` 串联患者预问诊、智能分诊、挂号候诊、医生坐诊、检查检验、处置、处方、收费支付、发票日结、药房发药、病历病案归档、WebSocket 通知、Spring AI 辅助和 RAG 检索。AI 输出只作为建议、草稿、初步报告、风险提示或排班草案，必须由医生、医技人员、药师或管理员确认后才进入正式业务状态。

核心设计目标如下：

- 微服务是实际运行架构。服务边界、数据归属、对外 API、事件、服务间依赖、部署拓扑、配置和文档入口均按独立服务设计。
- AI 能力统一由 `ai-service` 通过 Spring AI 封装。业务服务不能直接裸 HTTP 调用模型，也不能在本地拼接模型调用细节。
- 同步 REST/OpenFeign 只用于用户即时交互、短链路校验和跨服务查询；跨服务状态推进通过事件、Outbox/Inbox、幂等键、Saga 和补偿完成。
- 前端只访问 `api-gateway`。REST、SSE、WebSocket、Knife4j 聚合入口、JWT 登录和角色路由都经网关统一暴露。
- WebSocket 实时通知、AI 流式响应、RAG、Prompt 模板工程、影像 AI 分析、AI 医生排班、前后端分离部署、微服务部署和服务间协作均是必做能力。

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

`api-gateway` 依赖所有后端服务的路由与文档元数据，但不被业务服务反向调用。`auth-service` 不依赖业务服务，其他服务依赖它校验用户 token 或 service token。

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

病案归档 Saga：`medical-record-service` 读取各服务状态或消费读模型，存在未支付、未执行、退款处理中、结果未完成、药房未发药或病历未确认时阻止归档；只存在通知失败、非阻塞 AI 降级或 RAG 未命中时允许带 warning 归档。

### 幂等与事件可靠性

所有创建、支付、退款、叫号、接诊、保存结果、确认发药、AI 调用、AI 流式会话、通知投递和排班应用接口都要求 `Idempotency-Key`。服务端以业务对象、动作类型和幂等号建立唯一约束。重复请求返回原结果，不重复创建费用、订单、任务、通知或 AI 调用记录。

每个服务维护 Outbox 和 Inbox。Outbox 与业务状态同事务提交，后台发布器按状态投递；Inbox 记录 `eventId`、handler、处理状态、重试次数和失败原因。若事件版本落后于本地版本，消费者记录跳过；若依赖对象缺失，事件进入可重试或死信列表，由管理端查看和重放。

## 认证授权与文档

前端登录只访问 `api-gateway`，网关转发到 `auth-service`。`auth-service` 签发 JWT，claims 至少包含 accountId、activeRole、roles、patientId、staffId、departmentId、profileId、tenant 或教学班级标识、expiresAt。多角色账号通过切换角色获得新 token。

网关做 token 解析、过期检查和基础角色路由控制。各业务服务仍必须进行方法级授权，不能信任前端路由。患者只能访问本人数据；医生只能访问本人接诊、授权科室或被转诊授权的数据；检查医生、检验医生、药房人员、收费员和管理员按角色访问对应工作台。

服务间调用使用内部 JWT、mTLS 或网关签发的 service token。service token claims 包含 callerService、allowedScopes、traceId 和过期时间。业务服务对服务间请求校验 scope，例如 `billing.charge.create`、`billing.payment.read`、`ai.scene.invoke`、`ai.stream.manage`、`notification.publish`、`catalog.schedule.apply`。

角色授权基础配置由 `auth-service` 拥有，`catalog-service` 可维护员工业务档案和岗位归属。权限点分为页面菜单权限、业务操作权限和服务间 scope。管理端角色/权限基础配置通过 `auth-service` API 完成，员工与角色绑定通过 `auth-service` 和 `catalog-service` 协作完成。

Knife4j 文档按服务分别暴露，例如 `/auth/doc.html`、`/catalog/doc.html`、`/outpatient/doc.html`、`/billing/doc.html`、`/ai/doc.html`，也可由网关聚合成 `/doc.html` 统一入口。每个服务的 API 文档必须标注调用方角色、幂等头、核心 DTO、错误码、事件副作用、服务间依赖和是否支持 SSE/WebSocket。

## 核心抽象

### 身份与基础资料

`UserAccount` 是认证聚合根，承担登录凭据、账号状态和默认角色。它属于 `auth-service`，只表达认证语义。

`RoleDefinition` 是角色定义实体，承担角色编码、角色名称、启停和角色类型。它用实体而非枚举，是因为教学项目需要在管理端展示和调整角色能力。

`PermissionDefinition` 是权限点实体，承担菜单、操作和服务 scope 的权限语义。它与 `RolePermissionBinding` 协作支撑前端路由守卫、后端方法级授权和服务间鉴权。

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

`CaseArchiveMaterial` 是归档资料项值对象，表达资料项类型、来源服务、来源对象、完成状态、blocking/warning 级别、快照摘要和归档后补充规则。它使归档检查接口能够返回前端可展示的缺项列表。

`CaseArchiveSupplement` 是归档后补充记录，避免归档后直接覆盖历史资料。

### AI 能力与 Spring AI

`AiInteractionRecord` 是 AI 调用记录，承担场景、业务对象、请求摘要、响应摘要、原始响应引用、Prompt 版本、模型配置、RAG 命中、流式状态、解析状态、风险等级、降级状态和人工确认状态。所有 AI 场景必须落表。

`AiScene` 至少包括 `TRIAGE`、`PRE_CONSULTATION_CHAT`、`DIAGNOSTIC_ASSIST`、`ORDER_SUGGESTION`、`MEDICATION_SUGGESTION`、`PRESCRIPTION_REVIEW`、`MEDICAL_RECORD_DRAFT`、`EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST`、`IMAGE_ANALYSIS`、`SCHEDULE_SUGGESTION`。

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

## 最小可编码 API 契约

### 通用契约

所有前端接口经网关使用 `/api/{domain}/...`。统一响应结构包含 `code`、`message`、`data`、`traceId`。分页请求使用 `page`、`size`、`sort`，筛选参数按业务字段命名。创建、确认、支付、退款、发药、归档、AI 调用和排班应用接口必须携带 `Idempotency-Key`。常见错误码包括 `AUTH_REQUIRED`、`FORBIDDEN`、`VALIDATION_FAILED`、`NOT_FOUND`、`STATE_CONFLICT`、`IDEMPOTENCY_REPLAY`、`DOWNSTREAM_UNAVAILABLE`、`AI_DEGRADED`、`EVENT_PENDING`。

### 核心 DTO 表

| 接口 | 调用角色 | 请求体最小字段 | 响应 data 最小结构 | 幂等/事件副作用 | 关键错误 |
|---|---|---|---|---|---|
| `POST /api/registrations` | 患者、收费员 | `patientId`、`scheduleId`、`departmentId`、`doctorId`、`timeSlot`、`preConsultationSessionId`、`payMode` | `registrationId`、`status`、`chargeBillId`、`amount`、`queuePreview`、`createdAt` | 需要幂等；发布 `RegistrationCreatedEvent`，同步或异步创建挂号收费单 | `SCHEDULE_FULL`、`SCHEDULE_DISABLED`、`DUPLICATE_ACTIVE_REGISTRATION` |
| `POST /api/outpatient/doctor/queue/call` | 门诊医生 | `queueTicketId`、`doctorId`、`departmentId`、`callAction` | `queueTicketId`、`status`、`calledAt`、`visitCaseId`、`nextAction` | 需要幂等；发布 `QueueChangedEvent` 和通知 | `QUEUE_NOT_FOUND`、`NOT_CURRENT_DOCTOR`、`QUEUE_STATE_CONFLICT` |
| `POST /api/outpatient/consultations/start` | 门诊医生 | `queueTicketId`、`registrationId`、`visitCaseId` | `visitCaseId`、`queueTicketStatus`、`visitStage`、`patientSnapshot`、`preConsultationSummary` | 需要幂等；更新候诊票为接诊中 | `VISIT_NOT_READY`、`QUEUE_NOT_CALLED` |
| `POST /api/outpatient/orders/{id}/confirm` | 门诊医生 | `orderId`、`orderType`、`doctorId`、`confirmNote`、`aiSuggestionRef` | `orderId`、`orderType`、`status`、`chargeBillPending`、`itemSnapshots`、`amount` | 需要幂等；发布 `MedicalOrderConfirmedEvent` | `ORDER_DRAFT_REQUIRED`、`ITEM_DISABLED`、`VISIT_CLOSED` |
| `POST /api/billing/charge-bills/{id}/pay` | 患者、收费员 | `chargeBillId`、`payMethod`、`amount`、`operatorRole`、`clientPayNo` | `paymentRecordId`、`chargeBillId`、`businessType`、`businessId`、`status`、`paidAt`、`invoiceId` | 需要幂等；发布 `PaymentSucceededEvent` | `AMOUNT_MISMATCH`、`BILL_PAID`、`BILL_CANCELLED` |
| `POST /api/billing/refunds/apply` | 患者、收费员、药房人员 | `businessType`、`businessId`、`chargeBillId`、`reason`、`amount`、`requesterRole` | `refundRecordId`、`status`、`refundableAmount`、`requiresManualReview` | 需要幂等；发布 `RefundAppliedEvent` | `NOT_REFUNDABLE`、`EXECUTION_STARTED`、`REFUND_DUPLICATED` |
| `POST /api/billing/invoices/{id}/reprint` | 收费员 | `invoiceId`、`reason`、`printerId` | `invoiceId`、`printRecordId`、`printCount`、`status` | 需要幂等；不改变支付事实 | `INVOICE_VOIDED`、`PRINT_LIMIT_EXCEEDED` |
| `POST /api/billing/invoices/{id}/void` | 收费员、管理员 | `invoiceId`、`reason`、`operatorId` | `invoiceId`、`status`、`voidedAt`、`voidReason` | 需要幂等；发布发票状态事件供日结读模型刷新 | `SETTLEMENT_LOCKED`、`INVOICE_ALREADY_VOIDED` |
| `POST /api/billing/settlements/generate` | 收费员、管理员 | `cashierId`、`dateRange`、`payMethods`、`includeRefunds` | `settlementId`、`status`、`paymentSummary`、`refundSummary`、`invoiceSummary`、`differenceItems` | 需要幂等；生成日结快照 | `EMPTY_SETTLEMENT`、`PERIOD_LOCKED` |
| `POST /api/prescriptions/{id}/confirm` | 门诊医生 | `prescriptionId`、`doctorId`、`aiReviewRecordId`、`manualOverrideReason`、`version` | `prescriptionId`、`status`、`chargeBillPending`、`riskLevel`、`confirmedAt` | 需要幂等；发布 `PrescriptionConfirmedEvent` | `AI_REVIEW_REQUIRED`、`HIGH_RISK_OVERRIDE_REQUIRED`、`VERSION_CONFLICT` |
| `POST /api/pharmacy/dispenses/{id}/confirm` | 药房人员 | `dispenseRecordId`、`pharmacistId`、`items`、`remark` | `dispenseRecordId`、`prescriptionId`、`status`、`dispensedAt` | 需要幂等；发布 `DispenseCompletedEvent` | `PRESCRIPTION_NOT_PAID`、`DISPENSE_ALREADY_DONE` |
| `POST /api/case-archives/check` | 门诊医生、管理员 | `visitCaseId`、`checkMode` | `visitCaseId`、`canArchive`、`blockingItems`、`warningItems`、`materials`、`checkedAt` | 不要求幂等；更新检查读模型 | `VISIT_NOT_FOUND` |
| `POST /api/case-archives/archive` | 门诊医生、管理员 | `visitCaseId`、`archiveNote`、`confirmWarnings` | `caseArchiveId`、`status`、`archivedAt`、`materialSnapshots` | 需要幂等；发布 `CaseArchivedEvent` | `ARCHIVE_BLOCKED`、`ALREADY_ARCHIVED` |
| `POST /api/ai/stream-sessions` | 患者、医生、医技、管理员、服务间 | `scene`、`businessObjectType`、`businessObjectId`、`inputRef` 或 `inlineInput`、`streamMode`、`ragEnabled`、`promptVersion` | `sessionId`、`aiRecordId`、`sseUrl`、`status`、`expiresAt`、`supportedEvents` | 需要幂等；创建 `AiInteractionRecord` 和 `AiStreamSession` | `SCENE_NOT_ALLOWED`、`PROMPT_DISABLED`、`AI_CONFIG_INVALID` |

列表接口的响应 data 统一为 `items`、`page`、`size`、`total`、`sort`、`filtersApplied`。筛选枚举至少包括业务类型、状态、角色、科室、医生、日期范围、风险等级、是否已读、是否已归档。

### API 契约类别

身份与权限接口包括登录、当前用户、切换角色、权限列表、角色管理、权限点管理、账号角色绑定。它们归属 `auth-service`，对外只暴露认证与授权语义。

基础资料接口包括科室、员工/医生、排班、药品、检查项目、检验项目、处置项目、处方模板、AI 排班草案。它们归属 `catalog-service`，所有写操作只有管理员或具备目录维护权限的角色可调用。

患者与预问诊接口包括患者档案、预问诊会话、预问诊消息、分诊、会话绑定挂号/就诊、患者侧就诊历史。预问诊 BFF 属于 `patient-service`，底层 AI 场景属于 `ai-service`。

门诊接口包括队列、叫号、接诊、初诊记录、诊断确认、医嘱草稿、医嘱确认、医嘱取消、就诊概览。门诊事实源属于 `outpatient-service`。

医技与处置接口包括检查/检验任务、结果录入、结果更正、AI 初步报告、影像附件、影像 AI 分析复核、处置执行任务和处置完成。医技任务属于 `medical-tech-service`，处置执行属于 `treatment-service`。

处方、收费、药房接口分别归属 `prescription-service`、`billing-service` 和 `pharmacy-service`。三者通过处方确认、支付成功、发药完成、退药退款事件协作，不共享数据库。

病历病案接口包括 AI 病历草稿、正式病历保存、病案完整性检查、归档、补充。它们归属 `medical-record-service`，跨服务资料通过读模型和受控查询获得。

AI、Prompt、RAG 和流式接口归属 `ai-service`。所有场景接口都必须记录 promptVersion、modelConfig、ragRefs、degraded 和 aiRecordId。

通知接口归属 `notification-service`。WebSocket 握手走 `/ws/notifications`，通知列表和已读接口走 REST。

## 核心状态机

### 跨服务事实源状态表

| 对象 | 状态 | 允许动作 | 前置条件 | 写入服务 | 发布事件 | 消费方反应 | 幂等键 | 补偿动作 | 终态 |
|---|---|---|---|---|---|---|---|---|---|
| `Registration` | `CREATED`、`WAIT_PAY`、`PAID`、`QUEUED`、`CANCEL_REQUESTED`、`CANCELLED`、`VISITING`、`COMPLETED` | 创建、支付确认、退号、接诊、完成 | 排班可用、患者有效、未重复活跃挂号 | `registration-service` | `RegistrationCreatedEvent`、`RegistrationPaidEvent`、`RegistrationCancelledEvent` | `billing-service` 建费用；`outpatient-service` 建 visit；`notification-service` 推送 | `registration:{scheduleId}:{patientId}:{slot}` | 支付后退号走退款；候诊创建失败重试 | `CANCELLED`、`COMPLETED` |
| `QueueTicket` | `WAITING`、`CALLED`、`PASSED`、`RECALLED`、`IN_VISIT`、`FINISHED`、`CANCELLED` | 叫号、过号、重叫、接诊、结束 | 挂号已支付、医生匹配 | `registration-service` | `QueueChangedEvent` | 前端刷新队列；通知服务推送 | `queue:{ticketId}:{action}` | 误叫号可重叫或过号；退号取消候诊 | `FINISHED`、`CANCELLED` |
| `ExaminationOrder` | `DRAFT`、`CONFIRMED`、`WAIT_PAY`、`PAID`、`TASK_CREATED`、`RESULT_COMPLETED`、`CANCELLED`、`REFUNDING`、`REFUNDED` | 草稿保存、确认、支付、任务创建、结果完成、取消、退款 | 诊断/初诊存在、项目启用 | `outpatient-service` | `MedicalOrderConfirmedEvent`、读模型更新事件 | `billing-service` 建费用；`medical-tech-service` 建任务；病案读模型刷新 | `order:{orderId}:{action}` | 未执行可退费取消；已完成只能更正或人工退款 | `RESULT_COMPLETED`、`CANCELLED`、`REFUNDED` |
| `LabTestOrder` | `DRAFT`、`CONFIRMED`、`WAIT_PAY`、`PAID`、`TASK_CREATED`、`RESULT_COMPLETED`、`CANCELLED`、`REFUNDING`、`REFUNDED` | 与检查订单一致 | 与检查订单一致 | `outpatient-service` | `MedicalOrderConfirmedEvent` | 与检查订单一致 | `order:{orderId}:{action}` | 与检查订单一致 | `RESULT_COMPLETED`、`CANCELLED`、`REFUNDED` |
| `MedicalTechTask` | `PENDING`、`ACCEPTED`、`IN_PROGRESS`、`RESULT_DRAFT`、`COMPLETED`、`CANCELLED` | 接收、开始、保存草稿、完成、退款取消 | 订单已支付，任务未重复创建 | `medical-tech-service` | `MedicalTechTaskCreatedEvent`、`MedicalTechTaskCompletedEvent` | `outpatient-service` 更新订单读模型；通知服务推送 | `medicalTechTask:{orderId}:{orderType}` | 未开始可取消；已完成只能结果更正 | `COMPLETED`、`CANCELLED` |
| `Prescription` | `DRAFT`、`AI_REVIEWED`、`CONFIRMED`、`WAIT_PAY`、`PAID`、`DISPENSING`、`DISPENSED`、`WITHDRAWN`、`REFUNDING`、`REFUNDED` | 保存、AI 审核、确认、支付、发药、撤回、退药退款 | 诊断存在，明细有效，高风险需人工说明 | `prescription-service` | `PrescriptionConfirmedEvent`、`PrescriptionPaidEvent` | `billing-service` 建费用；`pharmacy-service` 建发药记录；通知服务推送风险 | `prescription:{id}:{version}:{action}` | 未支付可撤回；已支付未发药可退款；已发药走退药 | `DISPENSED`、`WITHDRAWN`、`REFUNDED` |
| `ChargeBill` | `CREATED`、`WAIT_PAY`、`PAID`、`PARTIAL_REFUND`、`REFUNDING`、`REFUNDED`、`CANCELLED` | 创建、支付、退款申请、退款处理、取消 | 来源业务有效、金额匹配 | `billing-service` | `ChargeBillCreatedEvent`、`PaymentSucceededEvent`、`RefundSucceededEvent` | 执行侧创建任务；业务侧更新支付读模型；通知服务推送 | `charge:{businessType}:{businessId}`、`pay:{billId}:{clientPayNo}` | 支付失败保持待支付；退款失败人工重试 | `PAID`、`REFUNDED`、`CANCELLED` |
| `RefundRecord` | `APPLIED`、`CONFIRMED`、`PROCESSING`、`SUCCEEDED`、`FAILED`、`REJECTED` | 申请、确认、处理、失败重试、驳回 | 原费用可退、下游状态允许 | `billing-service` | `RefundAppliedEvent`、`RefundSucceededEvent` | 业务侧取消未执行任务或标记人工处理 | `refund:{businessType}:{businessId}:{reasonCode}` | 失败可重试；执行已完成转人工 | `SUCCEEDED`、`REJECTED` |
| `DispenseRecord` | `PENDING`、`PREPARING`、`READY`、`DISPENSED`、`RETURN_REQUESTED`、`RETURNED`、`CANCELLED` | 配药、发药、退药、取消 | 处方已支付、药品快照有效 | `pharmacy-service` | `DispenseCompletedEvent`、退药事件 | `medical-record-service` 归档读模型刷新；`billing-service` 退款 | `dispense:{prescriptionId}` | 未发药可取消；已发药走退药退款 | `DISPENSED`、`RETURNED`、`CANCELLED` |
| `CaseArchive` | `OPEN`、`CHECKING`、`BLOCKED`、`READY`、`ARCHIVED`、`SUPPLEMENTED` | 检查、归档、补充 | visit 存在、资料清单可读 | `medical-record-service` | `CaseArchivedEvent` | 患者端就诊历史刷新；通知服务推送 | `archive:{visitCaseId}` | 归档前 blocking 则不归档；归档后只补充不覆盖 | `ARCHIVED` |
| `AiStreamSession` | `CREATED`、`STREAMING`、`CANCEL_REQUESTED`、`COMPLETED`、`FAILED`、`CANCELLED`、`DEGRADED_COMPLETED`、`EXPIRED` | 开始、发送片段、取消、完成、失败、降级、过期 | 场景授权、Prompt 可用、模型配置有效 | `ai-service` | `AiStreamCompletedEvent`、`AiHighRiskDetectedEvent` | 业务服务绑定 final；通知服务推高风险 | `aiStream:{scene}:{businessObjectType}:{businessObjectId}:{clientRequestId}` | 模型失败可模拟流式降级；取消保留片段 | `COMPLETED`、`FAILED`、`CANCELLED`、`DEGRADED_COMPLETED`、`EXPIRED` |

## 事件契约

### 通用事件信封

所有事件使用统一信封：`eventId`、`eventType`、`eventVersion`、`producer`、`occurredAt`、`traceId`、`tenant`、`operatorId`、`operatorRole`、`businessType`、`businessId`、`aggregateVersion`、`idempotencyKey`、`payload`。消费者以 `eventId` 去重，以 `businessId` 和 `aggregateVersion` 处理乱序。落后版本跳过并记录，缺依赖版本进入重试，超过重试阈值进入死信队列。

### 关键事件表

| 事件 | producer | topic | consumers | payload 最小字段 | 幂等键/版本 | 乱序与失败处理 | 读模型更新 |
|---|---|---|---|---|---|---|---|
| `PaymentSucceededEvent` | `billing-service` | `billing.payment.succeeded.v1` | `registration-service`、`medical-tech-service`、`treatment-service`、`pharmacy-service`、`outpatient-service`、`medical-record-service`、`notification-service` | `chargeBillId`、`paymentRecordId`、`businessType`、`businessId`、`patientId`、`visitCaseId`、`amount`、`paidAt`、`itemSnapshots` | `pay:{billId}:{clientPayNo}`，按收费单版本 | 下游按 businessType 分派；依赖对象缺失重试；重复支付事件忽略 | 支付状态、待执行任务、患者费用列表、通知 |
| `MedicalOrderConfirmedEvent` | `outpatient-service` | `outpatient.medical-order.confirmed.v1` | `billing-service`、`medical-record-service`、`notification-service` | `orderId`、`orderType`、`visitCaseId`、`patientId`、`doctorId`、`itemSnapshots`、`amount`、`clinicalPurpose`、`aiSuggestionRef` | `order:{orderId}:confirm`，按订单版本 | 旧版本跳过；费用创建失败进入死信可重放 | 费用待缴、病案资料清单、患者通知 |
| `MedicalTechTaskCompletedEvent` | `medical-tech-service` | `medical-tech.task.completed.v1` | `outpatient-service`、`medical-record-service`、`notification-service` | `taskId`、`orderId`、`orderType`、`visitCaseId`、`resultId`、`resultSummary`、`riskLevel`、`completedAt` | `task:{taskId}:complete`，按任务版本 | `outpatient-service` 若订单读模型缺失则重试 | 医生工作台结果、病案资料项、通知 |
| `TreatmentCompletedEvent` | `treatment-service` | `treatment.completed.v1` | `outpatient-service`、`medical-record-service`、`notification-service` | `taskId`、`treatmentOrderId`、`visitCaseId`、`recordId`、`summary`、`completedAt` | `treatment:{taskId}:complete` | 缺订单重试；重复完成忽略 | 处置状态、病案资料项、通知 |
| `PrescriptionConfirmedEvent` | `prescription-service` | `prescription.confirmed.v1` | `billing-service`、`medical-record-service`、`notification-service` | `prescriptionId`、`visitCaseId`、`patientId`、`doctorId`、`items`、`amount`、`aiReviewRecordId`、`riskLevel` | `prescription:{id}:confirm:{version}` | 高风险允许确认但必须带人工说明；费用失败可重放 | 处方待缴费、病案处方项、风险通知 |
| `PrescriptionPaidEvent` | `prescription-service` 或由支付事件映射 | `prescription.paid.v1` | `pharmacy-service`、`medical-record-service`、`notification-service` | `prescriptionId`、`chargeBillId`、`paymentRecordId`、`patientId`、`visitCaseId`、`paidAt` | `prescription:{id}:paid` | 可由 `PaymentSucceededEvent` 派生，避免重复建发药单 | 药房待发药、患者取药状态 |
| `DispenseCompletedEvent` | `pharmacy-service` | `pharmacy.dispense.completed.v1` | `prescription-service`、`medical-record-service`、`notification-service` | `dispenseRecordId`、`prescriptionId`、`visitCaseId`、`patientId`、`pharmacistId`、`dispensedAt`、`itemSnapshots` | `dispense:{recordId}:complete` | 处方读模型缺失重试 | 处方发药状态、病案发药项、通知 |
| `CaseArchivedEvent` | `medical-record-service` | `medical-record.case.archived.v1` | `patient-service`、`outpatient-service`、`notification-service` | `caseArchiveId`、`visitCaseId`、`patientId`、`archivedAt`、`materialSummary`、`warnings` | `archive:{visitCaseId}` | 已归档重复事件忽略 | 患者电子病历列表、就诊闭环状态 |
| `AiHighRiskDetectedEvent` | `ai-service` | `ai.high-risk.detected.v1` | `notification-service`、相关业务服务 | `aiRecordId`、`scene`、`businessObjectType`、`businessObjectId`、`riskLevel`、`riskSummary`、`targetRoles` | `aiRisk:{aiRecordId}` | 通知失败不回滚 AI 记录，进入通知重试 | 风险提示、通知列表 |
| `NotificationRequestedEvent` | 任意业务服务 | `notification.requested.v1` | `notification-service` | `targetUsers`、`targetRoles`、`departmentId`、`visitCaseId`、`type`、`title`、`content`、`jumpRef`、`riskLevel` | `notify:{sourceEventId}:{target}` | 同源同目标只生成一条通知；投递失败可补拉 | 通知记录、未读数 |

## AI 流式场景绑定

### 场景矩阵

| 场景 | 支持流式 | businessObjectType | inputRef/inlineInput | final 转换结果 | 业务确认接口 |
|---|---|---|---|---|---|
| 预问诊/分诊 | 是 | `PRE_CONSULTATION_SESSION` | 预问诊消息、患者主诉、病史 | 分诊摘要、推荐科室和医生、紧急程度，写回 `PreConsultationSession` | 患者挂号接口引用 `preConsultationSessionId` |
| 辅助诊断 | 是 | `VISIT_CASE` | 初诊记录、预问诊摘要、历史摘要 | 诊断建议记录和风险提示，不直接成为诊断 | `POST /api/outpatient/diagnoses/confirm` |
| 医嘱建议 | 是 | `VISIT_CASE` | 初诊、诊断草稿、目录上下文 | 检查/检验/处置建议草稿 | `POST /api/outpatient/orders/...` 与 `confirm` |
| 处方审核 | 是 | `PRESCRIPTION` | 处方明细、诊断、过敏史、检查检验结果 | AI 审核记录、风险等级、高风险事件 | `POST /api/prescriptions/{id}/confirm` |
| 病历生成 | 是 | `VISIT_CASE` | 预问诊、初诊、结果、处置、处方、诊断 | `MedicalRecordDraft` 草稿 | `POST /api/medical-records` 保存正式病历 |
| 检查初步报告 | 是 | `MEDICAL_TECH_TASK` | 检查订单、影像摘要、附件元数据 | `AiPreliminaryReport` | 医技结果保存或 AI 初步报告复核接口 |
| 检验初步报告 | 是 | `MEDICAL_TECH_TASK` | 检验指标、项目参考值、患者上下文 | `AiPreliminaryReport` | 医技结果保存或 AI 初步报告复核接口 |
| 影像 AI 分析 | 可流式文本，叠加层一次性返回 | `IMAGE_ATTACHMENT` | 影像元数据、示例图引用、检查任务 | `ImageAiAnalysisRecord`，含 overlay JSON | `POST /api/medical-tech/images/{imageId}/analysis/review` |
| AI 医生排班 | 可流式 | `SCHEDULE_SUGGESTION_DRAFT` | 科室、日期范围、医生可用性、历史量 | `ScheduleSuggestionDraft` 和明细 | 排班草案校验与应用接口 |

`POST /api/ai/stream-sessions` 必须校验 scene 与调用角色、业务对象类型是否匹配。`final` 事件只生成草稿、建议或审核记录；业务状态推进必须由对应业务确认接口完成，并引用 `aiRecordId` 或 `sessionId`。

## 病案归档资料清单

| 资料项 | 来源服务 | 来源对象 | 读取方式 | 完成判定 | blocking/warning | 归档快照 | 归档后补充规则 |
|---|---|---|---|---|---|---|---|
| 挂号与候诊 | `registration-service` | `Registration`、`QueueTicket` | 服务查询或事件读模型 | 挂号未取消且接诊完成 | blocking | 挂号号源、医生、科室、时间、候诊状态 | 只能补充说明，不改原始挂号事实 |
| 预问诊摘要 | `patient-service` | `PreConsultationSession` | 授权查询 | 已绑定 visit 或明确无预问诊 | warning | 主诉、症状、AI 分诊摘要、aiRecordId | 可补充人工摘要 |
| 初诊记录 | `outpatient-service` | `InitialConsultationRecord` | 本地/服务查询 | 医生已保存 | blocking | 首诊文本、体征、医生、时间 | 更正生成补充记录 |
| 检查订单与结果 | `outpatient-service`、`medical-tech-service` | `ExaminationOrder`、`ExaminationResult` | 事件读模型加详情查询 | 有检查订单则必须结果完成或已退款取消 | blocking | 订单快照、支付状态、报告摘要、附件引用 | 结果更正作为补充版本 |
| 检验订单与结果 | `outpatient-service`、`medical-tech-service` | `LabTestOrder`、`LabTestResult` | 事件读模型加详情查询 | 有检验订单则必须结果完成或已退款取消 | blocking | 订单快照、指标摘要、报告摘要 | 结果更正作为补充版本 |
| 处置记录 | `outpatient-service`、`treatment-service` | `TreatmentOrder`、`TreatmentExecutionRecord` | 事件读模型加详情查询 | 有处置订单则必须完成或退款取消 | blocking | 处置项目、执行人、执行时间、摘要 | 可追加执行补充说明 |
| 诊断记录 | `outpatient-service` | `DiagnosisRecord` | 本地/服务查询 | 至少一个有效确诊或初步诊断 | blocking | 诊断文本、编码、依据、医生 | 更正为新版本 |
| 处方与 AI 审核 | `prescription-service` | `Prescription`、AI 审核引用 | 服务查询 | 有处方则必须确认；高风险需人工说明 | blocking | 处方明细、模板来源、aiReviewRecordId、风险级别 | 退药后补充退药事实 |
| 收费支付与退款 | `billing-service` | `ChargeBill`、`PaymentRecord`、`RefundRecord` | 服务查询或事件读模型 | 应缴费用已支付、取消或退款完成 | blocking | 收费单、支付、退款、发票摘要 | 日结不改变病案，仅补充财务说明 |
| 发药 | `pharmacy-service` | `DispenseRecord` | 事件读模型加详情查询 | 已支付处方必须发药、退药或取消 | blocking | 发药人、时间、药品快照、退药状态 | 退药作为补充资料 |
| 正式病历 | `medical-record-service` | `MedicalRecord` | 本地查询 | 医生已确认保存 | blocking | 病历结构化内容、医生、确认时间 | 补充记录，不覆盖已归档文本 |
| AI 相关记录 | `ai-service` | `AiInteractionRecord` | 服务查询 | AI 调用失败不阻止主流程，需记录降级 | warning | 场景、promptVersion、modelConfig、ragRefs、degraded | 可补充 AI 调用说明 |
| 通知投递 | `notification-service` | `NotificationRecord` | 服务查询 | 通知失败不影响医疗事实 | warning | 关键通知摘要、投递状态 | 可重放通知，不改病案状态 |

归档检查响应必须返回 `materials`、`blockingItems` 和 `warningItems`。每个缺项包含 `materialType`、`sourceService`、`sourceObjectId`、`currentStatus`、`requiredStatus`、`message`、`actionHint` 和 `jumpRef`，前端可直接展示并跳转处理。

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

## 微服务工程蓝图与部署设计

### Docker Compose 服务清单

本地联调最小服务包括：`mysql`、`redis`、`rabbitmq` 或教学版 outbox-poller、`minio` 或本地文件服务、可选向量库、`auth-service`、`catalog-service`、`patient-service`、`registration-service`、`outpatient-service`、`medical-tech-service`、`treatment-service`、`prescription-service`、`billing-service`、`pharmacy-service`、`medical-record-service`、`ai-service`、`notification-service`、`api-gateway`、`frontend-nginx`。

本地开发端口建议：前端 Vite `5173`，网关 `8080`，auth `8101`，catalog `8102`，patient `8103`，registration `8104`，outpatient `8105`，medical-tech `8106`，treatment `8107`，prescription `8108`，billing `8109`，pharmacy `8110`，medical-record `8111`，ai `8112`，notification `8113`。

### profile 与环境变量

每个服务至少支持 `dev`、`demo`、`mock-ai`、`prod-like` profile。通用环境变量包括 `SERVER_PORT`、`SPRING_DATASOURCE_URL`、`SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD`、`JWT_PUBLIC_KEY`、`JWT_PRIVATE_KEY` 或公钥地址、`SERVICE_TOKEN_SECRET`、`MESSAGE_MODE`、`RABBITMQ_HOST`、`REDIS_HOST`、`MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE`。

`ai-service` 额外配置 `SPRING_AI_PROVIDER`、`SPRING_AI_MODEL`、`SPRING_AI_BASE_URL`、`SPRING_AI_API_KEY`、`SPRING_AI_EMBEDDING_MODEL`、`AI_STREAM_ENABLED`、`AI_RAG_ENABLED`、`AI_MOCK_PROFILE`、`VECTOR_STORE_TYPE`。没有真实模型时使用 `mock-ai` profile，但业务服务调用边界仍然是 Spring AI 场景接口。

### 数据库与初始化

每个服务使用独立 schema，例如 `his_auth`、`his_catalog`、`his_patient`、`his_registration`、`his_outpatient`、`his_medical_tech`、`his_treatment`、`his_prescription`、`his_billing`、`his_pharmacy`、`his_medical_record`、`his_ai`、`his_notification`。初始化脚本按 `schema.sql`、`data.sql` 或 Flyway/Liquibase migration 管理，禁止一个服务初始化另一个服务的业务表。

种子数据包括角色权限、科室、医生、排班、药品、检查项目、检验项目、处置项目、处方模板、知识库文档、Prompt 模板版本、演示患者和员工账号。

### 网关 routes 与 Feign 配置

网关 routes 使用路径前缀路由：`/api/auth/**` 到 auth，`/api/catalog/**` 到 catalog，`/api/patient/**` 到 patient，`/api/registrations/**` 到 registration，`/api/outpatient/**` 到 outpatient，`/api/medical-tech/**` 到 medical-tech，`/api/treatment/**` 到 treatment，`/api/prescriptions/**` 到 prescription，`/api/billing/**` 到 billing，`/api/pharmacy/**` 到 pharmacy，`/api/medical-records/**` 和 `/api/case-archives/**` 到 medical-record，`/api/ai/**` 到 ai，`/api/notifications/**` 和 `/ws/notifications` 到 notification。

Feign 或 REST client base-url 由配置注入，例如 `services.catalog.base-url`、`services.billing.base-url`、`services.ai.base-url`，本地默认指向 Docker Compose 服务名，单服务调试可覆盖为 `localhost` 端口。服务间调用必须自动附带 service token、traceId 和调用 scope。

### Outbox 默认实现

教学环境默认可使用数据库 Outbox 轮询：业务事务写入 outbox 表，后台任务按 `NEW`、`PUBLISHING`、`PUBLISHED`、`FAILED` 状态投递到消息队列或 HTTP broker；消费者写 inbox 表并处理。若引入 RabbitMQ，Outbox 仍作为本地事务保障，RabbitMQ 只负责传输。

### Knife4j 与前端代理

每个服务暴露 `/v3/api-docs` 和 `/doc.html`，网关聚合为 `/doc.html` 或 `/docs/{service}`。Knife4j 分组名必须包含服务名和版本，接口文档标明角色、幂等头、状态机副作用和事件。

Vite 开发代理：`/api`、`/ws`、`/sse` 均代理到 `http://localhost:8080`。Nginx 演示部署把前端静态资源托管在根路径，并反向代理 `/api`、`/ws` 到网关。

### 启动与健康检查

启动顺序为基础设施、auth、catalog、ai、notification、核心业务服务、gateway、frontend。每个服务提供 `/actuator/health`，网关健康检查聚合下游状态。联调前检查 MySQL schema、消息队列、AI mock profile、Prompt 模板和知识库种子数据是否就绪。

## 设计决策

选择微服务作为实际架构，是因为需求明确要求服务边界、数据归属、服务间协作、JWT 传播、API 文档和微服务部署。若继续以模块化单体为主，会无法表达跨服务一致性、通知、AI 能力隔离和部署拓扑。

选择 `ai-service` 统一封装 Spring AI，是为了让业务服务依赖稳定场景契约，而不是依赖模型供应商、裸 HTTP、Prompt 拼接或向量库细节。Spring AI 负责模型、Embedding、VectorStore、Prompt 和 streaming 的技术边界，业务服务只处理 AI 结果是否被人工采纳。

选择 REST/OpenFeign 加事件协作，是为了在教学复杂度内平衡可理解性和微服务一致性。同步接口保证页面即时交互，事件保证支付、医技、药房、通知和病案读模型可以最终一致地推进。

选择 `outpatient-service` 作为检查、检验和处置订单事实源，是因为这些订单来自医生坐诊决策，必须与初诊、诊断、医嘱确认和就诊主索引保持一致。医技和处置服务只拥有执行事实，避免同一医嘱在多个服务中出现事实源竞争。

选择 `billing-service` 作为收费、支付、退款、发票和日结唯一事实源，是为了让检查、检验、处置、处方和药房流程都基于同一种支付事件推进，避免各业务服务各自维护收费状态导致不一致。

选择 SSE 承载 AI 流式输出、WebSocket 承载业务通知，是因为两者状态模型不同。AI 流式是一条请求的连续生成过程，适合 SSE、sequence 和片段补拉；通知是多业务事件主动推送，适合 WebSocket topic 和补拉。

选择独立影像 AI 分析模型，是因为影像展示需要 overlay、置信度、复核状态和报告引用，不能只作为一段医技报告文本保存。

选择 `catalog-service` 保存 AI 排班草案而不是由 `ai-service` 保存，是因为排班草案需要校验医生、科室、号源和正式排班唯一约束。`ai-service` 只负责生成建议，`catalog-service` 才是目录和排班事实源。

## 修订说明（v4）

| 审查意见 | 修改措施 |
|---------|---------|
| API 契约多数停留在端点清单，缺少下游实现所需的请求/响应模型。 | 新增“最小可编码 API 契约”，为挂号创建、叫号接诊、医嘱确认、支付、退款、发票补打/作废、日结生成、处方确认、发药确认、病案检查/归档、AI 流式会话创建等核心接口补充调用角色、请求体字段、响应 data、幂等头、事件副作用和关键错误码。 |
| 多个核心领域对象缺少完整状态机，难以支撑跨服务一致性和异常分支实现。 | 新增“核心状态机”，覆盖 `Registration`、`QueueTicket`、`ExaminationOrder`、`LabTestOrder`、`MedicalTechTask`、`Prescription`、`ChargeBill`、`RefundRecord`、`DispenseRecord`、`CaseArchive` 和 `AiStreamSession`，明确状态、动作、前置条件、写入服务、事件、消费方、幂等键、补偿和终态。 |
| 事件契约仍偏概念化，不能直接支撑微服务间异步联调。 | 新增“事件契约”，定义统一事件信封，并为 `PaymentSucceededEvent`、`MedicalOrderConfirmedEvent`、`MedicalTechTaskCompletedEvent`、`TreatmentCompletedEvent`、`PrescriptionConfirmedEvent`、`PrescriptionPaidEvent`、`DispenseCompletedEvent`、`CaseArchivedEvent`、`AiHighRiskDetectedEvent`、`NotificationRequestedEvent` 补充 producer、topic、consumer、payload、版本、乱序处理、失败重试和读模型更新规则。 |
| AI 流式会话与具体业务场景接口的绑定关系不清。 | 新增“AI 流式场景绑定”，按预问诊/分诊、辅助诊断、医嘱建议、处方审核、病历生成、检查/检验初步报告、影像 AI 分析、AI 排班说明是否支持流式、业务对象类型、输入引用、final 转换结果和业务确认接口。 |
| 微服务部署与本地联调设计仍缺少可执行的工程约束。 | 新增“微服务工程蓝图与部署设计”，补充 Docker Compose 服务清单、profile/env、数据库 schema 与初始化、网关 routes、Feign/base-url、Outbox 默认实现、Knife4j 聚合、Vite/Nginx 代理、启动顺序和健康检查。 |
| 病案归档聚合方式尚不足以指导跨服务资料归集实现。 | 新增 `CaseArchiveMaterial` 抽象和“病案归档资料清单”，按资料项列出来源服务、来源对象、读取方式、完成判定、blocking/warning、归档快照和归档后补充规则，并要求归档检查接口返回可展示缺项列表。 |
