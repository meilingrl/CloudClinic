# 东软智慧云脑诊疗平台架构级 OOD 设计方案（v2）

## 概述

本方案面向 Spring Boot 3、Spring MVC、Spring Data JPA、Spring AI、MySQL、JWT、Knife4j，以及 Vue 3、TypeScript、Element Plus、Axios、Vue Router、Pinia 的前后端分离教学项目。系统以微服务作为实际落地架构，而不是模块化单体或未来拆分说明。各服务独立运行、独立持有数据、通过 API 网关向前端暴露统一入口，并通过同步 REST/OpenFeign 与异步领域事件完成协作。

平台围绕一次门诊 `VisitCase` 串联患者预问诊、智能分诊、挂号候诊、医生坐诊、检查检验、处置、处方、收费支付、发票日结、药房发药、病历病案归档、WebSocket 通知、Spring AI 辅助和 RAG 检索。AI 输出只作为建议、草稿、初步报告、风险提示或排班草案，必须由对应岗位人员确认后才进入正式业务状态。

核心设计目标如下：

- 以微服务边界表达职责、数据所有权、API 文档、部署单元和故障隔离。
- 业务服务不直接裸 HTTP 调用模型，所有 AI 能力由 `ai-service` 通过 Spring AI 统一封装。
- 同步调用只用于查询、权限校验、短事务编排和用户即时交互；跨服务状态推进优先通过事件、幂等消费、补偿和读模型完成。
- 前端只访问 `api-gateway`，通过 JWT 和当前激活角色进入不同工作台；WebSocket、SSE 和 REST 也统一经网关暴露。
- 拓展能力全部作为必做能力纳入设计，包括 WebSocket 实时通知、AI 流式响应、RAG、Prompt 模板工程、影像 AI 分析、AI 医生排班、前后端分离部署、微服务部署和服务间协作。

## 微服务划分

### 服务总览

`api-gateway` 是统一入口服务，负责路由、CORS、JWT 初步校验、限流、请求追踪、WebSocket/SSE 透传和前端 API base URL 汇聚。它不持有业务数据，不做医疗状态决策。

`auth-service` 负责账号、角色、登录、JWT 签发、角色切换和服务间令牌校验。它拥有账号、角色、员工登录身份和患者登录身份的认证数据，不拥有患者病历或员工业务档案。

`patient-service` 负责患者档案、预问诊会话、患者侧就诊历史读模型和患者授权视图。它拥有 `PatientProfile`、`PreConsultationSession` 和患者侧缓存读模型。

`registration-service` 负责医生可挂号号源查询、挂号、候诊、叫号、过号、重叫和候诊队列。它拥有 `Registration`、`QueueTicket` 和挂号候诊状态。

`outpatient-service` 负责门诊坐诊、初诊、诊断、医嘱建议确认、处置申请、处方入口协作、就诊概览和病案主索引。它拥有 `VisitCase`、`InitialConsultationRecord`、`DiagnosisRecord`、医嘱确认映射和 `VisitOverview` 读模型。

`medical-tech-service` 负责检查、检验、医技任务、最终结果、结果更正、影像附件元数据和影像 AI 分析复核。它拥有检查检验订单、任务、结果和 `ImageAiAnalysisRecord`。

`treatment-service` 负责门诊非药品处置项目的执行任务、执行记录和结果回流。它拥有处置执行任务与执行事实；处置项目基础资料归属 `catalog-service`。

`prescription-service` 负责处方草稿、处方模板套用、AI 用药建议采纳映射、AI 处方审核结果绑定、处方确认和处方状态。它拥有 `Prescription`、`PrescriptionItem` 和处方审核业务状态。

`billing-service` 负责费用、模拟支付、退款、发票、发票补打和门诊收费日结。它拥有 `PaymentRecord`、`RefundRecord`、`InvoiceRecord` 和 `SettlementRecord`，是支付事实和收费日结的唯一来源。

`pharmacy-service` 负责待发药队列、发药、退药和模拟库存变动。它拥有 `DispenseRecord`、`PharmacyReturnRecord` 和药房执行状态；药品目录归属 `catalog-service`。

`medical-record-service` 负责正式病历、AI 病历草稿、病案资料归集、完整性检查、归档和归档后补充。它拥有 `MedicalRecord`、`CaseArchive` 和病案补充记录。

`ai-service` 负责所有 Spring AI 能力、Prompt 模板、模型配置、RAG、Embedding、向量检索、AI 调用记录、流式输出和模拟模型。它拥有 `AiInteractionRecord`、`PromptTemplateDefinition`、`PromptTemplateVersion`、`KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata` 和 AI 场景配置。

`notification-service` 负责 WebSocket 会话、通知落表、通知已读、重连补拉和跨角色 topic 分发。它拥有 `NotificationRecord`、`NotificationDelivery` 和 WebSocket 会话索引。

`catalog-service` 负责科室、员工业务档案、医生排班、药品、检查项目、检验项目、处置项目、处方模板公共目录和管理端基础资料。它拥有主数据与目录版本，是其他业务服务校验基础资料可用性的来源。

### 数据所有权

每个服务拥有独立 MySQL schema 或独立库，禁止跨服务直接 join 和跨服务直接写表。服务间共享对象只传递业务 id、快照和事件，不共享 JPA 实体。历史业务记录保留名称、价格、规格、医生、科室等快照，避免目录变更污染历史记录。

跨服务读需求通过三种方式解决：用户即时查询使用同步 REST/OpenFeign；列表和工作台使用服务内读模型；跨流程状态刷新使用领域事件更新读模型。`outpatient-service` 的 `VisitOverview` 是门诊工作台读模型，不是所有数据的事实源。

### 服务内模块结构

每个业务服务内部采用 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 的分层。Controller 负责 HTTP 边界和 Knife4j 文档；Application Service 负责用例编排和事务边界；Domain 保存实体、值对象、策略和状态机；Repository 只访问本服务数据库；Event Adapter 负责发布与消费跨服务事件。

`ai-service` 内部进一步拆为 Scenario、Prompt、RAG、Model Adapter、Streaming、Record、Mock 六个子模块。业务服务只能依赖 `AiGatewayClient` 或场景化 API，不依赖 `ChatClient`、`ChatModel`、`EmbeddingModel` 或 `VectorStore`。

## 通信与一致性

### 同步通信边界

同步 REST/OpenFeign 用于需要立即返回结果的场景：登录验权、目录查询、医生排班查询、挂号前号源校验、AI 非流式调用、就诊概览拉取、费用列表、药房待办列表和病案详情查询。

同步调用不得在多个服务之间形成长链事务。若一个用例必须跨服务推进状态，发起服务只提交本地事务和 outbox 事件，其他服务幂等消费后更新本地状态。

### 异步事件边界

异步事件用于跨服务状态传播：`RegistrationPaidEvent`、`VisitCaseCreatedEvent`、`QueueChangedEvent`、`MedicalOrderConfirmedEvent`、`PaymentCreatedEvent`、`PaymentSucceededEvent`、`RefundSucceededEvent`、`MedicalTechTaskCompletedEvent`、`TreatmentCompletedEvent`、`PrescriptionConfirmedEvent`、`PrescriptionPaidEvent`、`DispenseCompletedEvent`、`CaseArchivedEvent`、`AiHighRiskDetectedEvent`、`AiStreamCompletedEvent`、`ScheduleSuggestionAppliedEvent`。

事件通过本地 outbox 表、消息队列或教学环境中的可靠轮询分发实现。消费者以 `eventId` 和业务幂等键去重，重复消费返回已处理结果。事件 payload 必须包含事件 id、发生服务、业务对象 id、版本号、操作者、发生时间和必要快照。

### 一致性策略

服务内使用本地事务保证聚合状态一致。跨服务采用最终一致性、可恢复事件、幂等接口和补偿动作。支付成功后检查检验任务、处置任务、药房待发药和通知可能短暂延迟，但前端通过 `VisitOverview`、费用状态和通知补拉恢复。

关键补偿包括：挂号支付成功但候诊票未创建时由 `registration-service` 重放 `PaymentSucceededEvent`；处方支付成功但药房列表未刷新时由 `pharmacy-service` 根据 `PrescriptionPaidEvent` 或同步查询处方状态重建待办；AI 高风险通知失败时由 `notification-service` 根据通知事件补发；医技结果完成通知失败时医生端可通过就诊概览查询到最终结果。

### 幂等设计

所有创建、支付、退款、叫号、接诊、保存结果、确认发药、AI 调用、AI 流式会话、通知投递和排班应用接口都要求 `Idempotency-Key`。服务端以业务对象、动作类型和幂等号建立唯一约束。重复请求返回原结果，不重复创建费用、订单、任务、通知或 AI 调用记录。

事件消费幂等由 `eventId` 和业务版本号共同保证。若事件版本落后于本地版本，消费者记录跳过；若依赖对象缺失，事件进入可重试或死信列表，由管理端查看和重放。

## 认证授权

前端登录只访问 `api-gateway`，网关转发到 `auth-service`。`auth-service` 签发 JWT，claims 至少包含 accountId、activeRole、roles、patientId、staffId、departmentId、profileId、tenant 或教学班级标识、expiresAt。多角色账号通过切换角色获得新 token。

网关做 token 解析、过期检查和基础角色路由控制。各业务服务仍必须进行方法级授权，不能信任前端路由。患者只能访问本人数据；医生只能访问本人接诊或授权科室数据；检查医生、检验医生、药房人员、收费员和管理员按角色访问对应工作台。

服务间调用使用内部 JWT、mTLS 或网关签发的 service token。service token claims 包含 callerService、allowedScopes、traceId 和过期时间。业务服务对服务间请求校验 scope，例如 `billing.payment.read`、`ai.scene.invoke`、`notification.publish`。

Knife4j 文档按服务分别暴露，例如 `/auth/doc.html`、`/outpatient/doc.html`、`/ai/doc.html`，也可由网关聚合成统一入口。每个服务的 API 文档必须标注角色、幂等头、错误码、事件副作用和跨服务依赖。

## 核心抽象

### 身份与基础资料

`UserAccount` 是认证聚合根，承担登录凭据、账号状态和默认角色。它属于 `auth-service`，只表达认证语义。

`RoleAssignment` 是账号角色子实体，表达账号具备的业务角色和启停状态。它用实体而非枚举字段，是因为一个账号可以同时是医生和管理员。

`PatientProfile` 是患者长期档案，承担身份、联系方式、过敏史和既往史。它属于 `patient-service`，一次就诊只引用患者 id 和快照。

`StaffProfile` 是员工业务档案，承担姓名、工号、科室、岗位、职称、可挂号标志和可执行能力。它属于 `catalog-service`，认证账号只引用员工 id。

`Department` 是科室基础资料，承担科室编码、类型、位置和启停。它为挂号、医技、药房和管理端提供目录约束。

`DoctorSchedule` 是正式排班实体，承担医生、科室、日期、时段、号源、挂号费和启停。挂号服务通过同步查询和事件快照校验号源。

### 挂号、候诊与门诊坐诊

`PreConsultationSession` 是患者预问诊会话，承担症状描述、病史、诉求、AI 分诊结果和绑定状态。挂号前只归属患者，挂号成功后绑定 `visitCaseId`。

`Registration` 是挂号聚合根，承担排班选择、挂号支付状态、取消和退费入口。它属于 `registration-service`，不会直接修改处方、病历或支付表。

`QueueTicket` 是候诊票实体，承担队列号、叫号、过号、重叫、接诊和结束状态。它通过 `QueueChangedEvent` 通知患者端和医生端刷新。

`VisitCase` 是一次门诊就诊主索引，承担患者、接诊医生、科室、挂号引用、主阶段和归档线索。它属于 `outpatient-service`，只保存跨流程索引和总体阶段，不吞并各子流程状态。

`InitialConsultationRecord` 是初诊记录实体，承载医生首轮接诊事实，是 AI 辅助诊断、检查检验建议、处置建议、病历生成和病案归档的输入真相。

`DiagnosisRecord` 是诊断确认实体，承担诊断文本、编码、依据、版本和更正关系。处方、病历和病案均读取最新有效诊断记录。

`VisitOverview` 是读模型，聚合挂号、候诊、医嘱、支付、医技、处置、处方、药房、病历、病案和通知摘要。它不是聚合根，前端用它恢复长流程页面。

### 检查、检验、处置与影像分析

`ExaminationOrder`、`LabTestOrder` 和 `TreatmentOrder` 是医嘱实体，分别表达检查、检验和处置申请。它们保留项目快照、临床目的、支付引用和状态。

`MedicalTechTask` 是医技执行任务，关联检查或检验订单，承担接收、开始执行、完成和取消状态。AI 初步报告不改变任务执行状态。

`ExaminationResult` 和 `LabTestResult` 是最终结果实体，承担报告文本、结构化指标、附件引用、录入人、审核人和更正版本。最终结果由医技人员确认保存。

`ImageAttachment` 是影像或附件元数据，承担样例图片、检查任务、存储引用、缩略图、采集部位和展示参数。教学环境可以使用示例图片或对象存储引用。

`ImageAiAnalysisRecord` 是影像 AI 分析记录，承担分析类型、模型或模拟来源、发现文本、风险等级、置信度、mask/box/heatmap overlay JSON、人工复核状态和报告引用。它独立建模，是为了让影像分析既可展示叠加层，也可被医技人员复核后写入最终报告。

`TreatmentExecutionTask` 和 `TreatmentExecutionRecord` 分别表达处置执行待办和执行事实。处置完成后发布事件刷新医生端和患者端。

### 处方、收费与药房

`Prescription` 是处方聚合根，承担草稿、AI 审核绑定、医生确认、支付状态、发药状态和撤回。确认前必须有当前明细对应的 AI 审核记录，除非配置允许降级并填写人工旁路原因。

`PrescriptionItem` 是处方明细实体，保存药品快照、剂量、用法、数量和 AI 建议采纳信息。它不直接引用药品当前价格作为历史费用依据。

`PrescriptionTemplate` 是处方模板实体，可归属公共、科室或个人范围。模板只提高录入效率，不替代医生确认和 AI 审核。

`PaymentRecord` 是费用和模拟支付事实，承担业务类型、业务对象、金额、状态、支付方式和发票引用。它属于 `billing-service`，其他服务只保存 paymentRecordId。

`RefundRecord` 是统一退款事实，覆盖挂号、检查、检验、处置、处方和退药退款。它与 `RefundOperationLog` 协作支撑多阶段幂等和失败重试。

`InvoiceRecord` 和 `SettlementRecord` 分别表达模拟发票和收费日结。发票补打产生独立历史，不改变原支付事实。

`DispenseRecord` 是发药事实，承担配药、发药、发药人、时间和处方引用。`PharmacyReturnRecord` 表达退药事实，并通过退款事件与 `billing-service` 协作。

### 病历病案

`MedicalRecordDraft` 是 AI 或医生生成的病历草稿，允许医生编辑，不是正式病历。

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

`AiStreamSession` 是流式会话实体，承担 aiRecordId、scene、sequence、状态、取消标记、降级标志和最终结果引用。它支撑前端取消、重连和追踪。

`MockChatModelAdapter` 和 `MockStreamingAdapter` 是模拟实现，必须位于 `ai-service` 的 Spring AI 适配边界内。模型不支持真实流式时，模拟适配器把完整结果拆分为一致的流式事件。

### 通知

`NotificationEvent` 是跨服务通知事件，表达触发来源、eventId、目标用户、目标角色、科室、visitCase、通知类型、风险等级和 payload。它是事件而非实体，用于连接业务服务和通知服务。

`NotificationRecord` 是通知落表实体，承担标题、内容、类型、目标、业务引用、已读状态和过期时间。需要可追溯或需补拉的通知必须落表。

`NotificationDelivery` 是投递记录，表达某个用户或 topic 的投递状态、最后尝试时间、失败原因和已读时间。

`WebSocketSessionRegistry` 是运行时会话注册组件，维护用户、角色、科室、visitCase topic 到 WebSocket session 的映射。它是基础设施组件，不作为业务真相。

## 关键行为契约

患者预问诊时，前端通过网关调用 `patient-service` 创建或更新预问诊会话，再调用 `ai-service` 的分诊场景。`ai-service` 使用 Prompt 模板和 RAG 检索生成推荐科室、医生候选、理由和紧急程度，保存 AI 调用记录。患者确认后，挂号请求携带会话或分诊结果 id，挂号成功后由事件绑定到 `VisitCase`。

挂号与候诊流程中，`registration-service` 校验排班快照并创建挂号，`billing-service` 创建费用。模拟支付成功后发布 `PaymentSucceededEvent`，`registration-service` 幂等创建候诊票，`outpatient-service` 创建 `VisitCase`，`notification-service` 推送候诊变化。

医生坐诊时，医生通过队列叫号和接诊。保存初诊后，医生可调用 AI 辅助诊断与医嘱建议。`ai-service` 返回可审核建议，医生选择采纳、修改、拒绝或手工覆盖。正式检查、检验和处置订单由业务服务创建，并触发费用生成。

医技流程中，检查或检验支付成功后创建 `MedicalTechTask`。医技人员接收、开始执行、查看 AI 初步报告或影像 AI 分析，人工复核后保存最终结果。结果完成事件刷新医生端、患者端和病案读模型，并触发 WebSocket 通知。

处方流程中，医生可从处方模板或 AI 用药建议生成草稿。处方审核通过 `ai-service` 的 `PRESCRIPTION_REVIEW` 场景完成，高风险结果触发通知。医生确认处方后生成费用；患者支付成功后药房出现待发药。药房确认发药后发布发药完成事件，患者端和医生端收到通知。

病历病案流程中，医生调用 AI 病历生成获得草稿。草稿支持流式输出，医生编辑确认后保存正式病历。`medical-record-service` 进行完整性检查，确认挂号、医技、处置、处方、支付、发药、退款和病历均闭合后归档。

AI 医生排班流程中，管理员在管理端选择科室、日期范围、医生可用时间、历史挂号量、历史接诊量和规则约束，调用 `ai-service` 的 `SCHEDULE_SUGGESTION` 场景生成 `ScheduleSuggestionDraft`。管理员可编辑草案、部分采纳或忽略单条建议，应用时由 `catalog-service` 校验正式排班唯一约束和号源冲突，成功后写入 `DoctorSchedule`。

## API 契约

所有前端接口经网关使用 `/api/{service}/...` 或网关聚合后的业务路径。统一响应结构包含 code、message、data、traceId。认证失败返回 401，角色不足返回 403，资源不存在返回 404，参数错误返回 400，状态冲突返回 409，服务暂不可用返回 503。创建、支付、确认、保存、发药、退款、AI 调用和排班应用接口都需要 `Idempotency-Key`。

身份接口包括 `POST /api/auth/login`、`GET /api/auth/me`、`POST /api/auth/switch-role`、`POST /api/auth/logout`。

患者与挂号接口包括 `POST /api/patient/register`、`GET /api/patient/info`、`POST /api/triage/consult`、`GET /api/doctors`、`GET /api/doctors/{id}`、`POST /api/registrations`、`GET /api/registrations`、`POST /api/registrations/{id}/cancel`。

门诊接口包括 `GET /api/doctor/queue`、`POST /api/doctor/queue/call`、`POST /api/doctor/queue/pass`、`POST /api/doctor/queue/recall`、`POST /api/consultations/start`、`POST /api/consultations/initial-record`、`POST /api/diagnoses/confirm`、`GET /api/visits/{visitCaseId}/overview`、`GET /api/visits/{visitCaseId}/actions`。

医嘱和处置接口包括 `POST /api/orders/examinations`、`POST /api/orders/lab-tests`、`POST /api/orders/treatments`、`GET /api/treatment/tasks`、`POST /api/treatment/tasks/{id}/accept`、`POST /api/treatment/tasks/{id}/start`、`POST /api/treatment/tasks/{id}/complete`。

医技和影像接口包括 `GET /api/medical-tech/tasks`、`POST /api/medical-tech/tasks/{id}/accept`、`POST /api/medical-tech/tasks/{id}/start`、`POST /api/medical-tech/tasks/{id}/results`、`GET /api/medical-tech/tasks/{id}/image-analysis`、`POST /api/ai/image-analysis`。影像分析响应包含 imageId、analysisRecordId、analysisType、findingText、riskLevel、confidence、overlayJson、source、reviewStatus、aiRecordId。

处方、收费和药房接口包括 `POST /api/prescriptions`、`POST /api/prescriptions/{id}/ai-review`、`POST /api/prescriptions/{id}/confirm`、`GET /api/payments`、`POST /api/payments/{id}/pay`、`GET /api/refunds`、`POST /api/refunds/apply`、`POST /api/refunds/{id}/confirm`、`POST /api/refunds/{id}/process`、`GET /api/pharmacy/dispenses`、`POST /api/pharmacy/dispenses/{prescriptionId}/confirm`、`POST /api/pharmacy/returns`。

病历病案接口包括 `POST /api/medical-records/generate`、`POST /api/medical-records`、`GET /api/medical-records`、`GET /api/case-archives/{visitCaseId}`、`POST /api/case-archives/check`、`POST /api/case-archives/archive`、`POST /api/case-archives/supplement`。

AI 场景接口包括 `POST /api/ai/triage`、`POST /api/ai/diagnostic-assist`、`POST /api/ai/order-suggestion`、`POST /api/ai/medication-suggest`、`POST /api/ai/prescription-review`、`POST /api/ai/medical-record-draft`、`POST /api/ai/image-analysis`、`POST /api/ai/schedule/suggest`。高价值场景同时支持流式接口 `GET /api/ai/{scene}/stream?aiRecordId=...` 或 `POST /api/ai/{scene}/stream`，并通过 `Accept: text/event-stream` 区分 SSE 响应。

AI 流式事件统一为 `start`、`chunk`、`citation`、`partial-json`、`final`、`error`、`done`。事件字段包含 aiRecordId、scene、sequence、contentDelta、ragRefs、parseStatus、degraded、timestamp 和 traceId。`citation` 用于 RAG 命中片段，`partial-json` 用于结构化结果逐步解析，`final` 给出最终可保存结果，`done` 标记连接正常结束。

Prompt 和 RAG 管理接口包括 `GET /api/ai/admin/prompt-templates`、`POST /api/ai/admin/prompt-templates`、`POST /api/ai/admin/prompt-templates/{id}/versions`、`POST /api/ai/admin/prompt-templates/{id}/publish`、`POST /api/ai/admin/knowledge-documents/import`、`GET /api/ai/admin/knowledge-documents`、`POST /api/ai/admin/embedding-jobs`、`POST /api/ai/admin/vector-indexes/{id}/rebuild`、`POST /api/ai/admin/rag-test`。

AI 排班接口包括 `POST /api/ai/schedule/suggest`、`GET /api/admin/schedule-suggestions/{id}`、`PUT /api/admin/schedule-suggestions/{id}`、`POST /api/admin/schedule-suggestions/{id}/apply`。应用接口支持部分采纳、人工修改、冲突列表和应用结果回写。

通知接口包括 `GET /api/notifications`、`POST /api/notifications/{id}/read`、`POST /api/notifications/read-all`、`GET /api/notifications/unread-count`、`GET /ws/notifications`。WebSocket 握手携带 JWT，服务端按用户、角色、科室和 visitCase 订阅 topic。

## Spring AI 集成设计

`ai-service` 使用 Spring AI 管理模型提供商、Prompt、Embedding、VectorStore 和流式输出。`SpringAiConfig` 从配置中心或 `application.yml` 读取 provider、model、base-url、api-key、timeout、temperature、stream-enabled、rag-enabled、mock-profile、embedding-model、vector-store。业务服务只调用 `ai-service` 的 REST 或 Feign API，不使用裸 HTTP Client 调模型。

分诊、辅助诊断、医嘱建议、处方审核、病历生成、影像分析和排班建议都通过场景化 `AiScenarioService` 组织。每个场景先加载已发布的 Prompt 模板版本，再按配置执行 RAG 检索，随后调用 Spring AI `ChatClient` 或 `ChatModel`，最后进行结构化输出解析和记录落库。

结构化输出优先使用 Spring AI 的结构化输出能力或项目内 JSON schema 校验。解析失败时保留原始文本、parseStatus 和 degraded 标记，前端展示可读文本并允许人工继续。模型超时、限流或不可用时，`MockChatModelAdapter` 生成可演示的降级结果，业务主流程不被 AI 故障阻断。

RAG 链路由知识文档导入、切分、Embedding、向量索引、检索测试和命中展示组成。`KnowledgeDocument` 保存原始文档，`KnowledgeChunk` 保存片段和元数据，`EmbeddingJob` 负责批处理状态，`VectorIndexMetadata` 记录向量库版本。AI 调用记录保存 knowledgeBaseVersion、chunkRefs、score、promptVersion 和 ragContextSnapshotRef。

流式调用时，`ai-service` 将 Spring AI streaming token 映射为 SSE 事件。模型不支持真实 streaming 时，模拟流式适配器按段拆分完整结果，仍输出相同事件模型。前端 `aiStore` 按 aiRecordId 和 sequence 缓存分段，支持取消、重连后补齐最终结果和手动降级继续。

## WebSocket 通知设计

通知统一落在 `notification-service`。业务服务不直接维护 WebSocket session，而是发布 `NotificationEvent`。通知服务根据目标用户、角色、科室或 visitCase 生成 `NotificationRecord`，再向在线会话推送。

通知类型包括候诊叫号、过号、队列变化、支付成功、退款状态变化、检查检验结果完成、处置完成、AI 高风险审核、处方待支付、发药完成、退药退款、病案可归档、AI 排班草案完成。payload 只包含跳转所需的业务 id 和摘要，不传递敏感完整病历。

`/ws/notifications` 握手阶段校验 JWT。订阅 topic 包括 `user:{id}`、`role:{role}`、`department:{id}`、`visit:{visitCaseId}`。服务端维护心跳和断线清理。前端断线后用最后收到的 eventId 调用通知列表补拉，避免丢消息。

通知幂等以 eventId 为准。同一事件对同一用户只生成一条有效通知。已读状态按用户维度保存，角色广播通知按接收用户展开 `NotificationDelivery`。

## 前端结构设计

前端部署为独立 Vue 3 应用，开发环境通过 Vite proxy 指向网关，演示或生产环境由 Nginx 托管静态资源并把 `/api`、`/ws`、`/sse` 反向代理到 `api-gateway`。

路由按角色工作台组织：患者端包含预问诊、挂号、候诊、缴费、处方、取药、电子病历和通知；医生端包含队列、就诊工作台、AI 辅助、医嘱确认、处方、病历和病案；医技端包含检查检验任务、影像分析叠加展示和结果录入；药房端包含待发药、发药和退药；收费员端包含费用、退款、发票和日结；管理端包含基础资料、Prompt 模板、知识库、AI 排班和质量统计。

Pinia stores 包括 `authStore`、`patientStore`、`registrationStore`、`visitStore`、`orderStore`、`medicalTechStore`、`treatmentStore`、`prescriptionStore`、`billingStore`、`pharmacyStore`、`medicalRecordStore`、`caseArchiveStore`、`aiStore`、`notificationStore`、`catalogStore`、`scheduleStore`。Store 只缓存 UI 状态和读模型，不作为业务事实源。

`aiStore` 维护流式会话、分段内容、citation、partial-json、final、error、cancelled 和 degraded 状态。用户切换页面后可按 aiRecordId 恢复最终结果。取消操作调用 AI 流式取消接口或关闭 SSE，并把状态标记为用户取消。

影像分析页面读取图片和 overlay JSON，以 canvas 或前端组件叠加 box、mask、heatmap 和发现文本。医技人员复核后才能把结论写入最终检查报告。

`notificationStore` 维护 WebSocket 连接、心跳、未读数、最近通知、断线状态和补拉游标。收到通知后仅刷新相关读模型，不在前端推断跨服务状态。

## 错误处理策略

参数错误和业务状态冲突分开处理。参数错误返回 400，权限错误返回 401 或 403，状态版本冲突、重复消费、已支付重复支付、已发药重复发药等返回 409。跨服务不可用返回 503，并在响应中给出可重试、可手动继续或等待事件恢复的建议。

AI 错误分为配置错误、模板错误、RAG 错误、模型超时、模型限流、结构化解析失败和内容安全失败。可降级场景返回 degraded 结果并记录 `AiInteractionRecord`；不可降级场景返回可解释错误，不创建正式业务对象。

异步事件失败不直接回滚上游本地事务。消费者记录失败原因、重试次数和死信状态。管理端可以查看失败事件并重放。病案归档检查必须把未处理失败事件视为 warning 或 blocking item。

## 并发设计

服务内使用数据库唯一约束、乐观锁版本号和状态条件更新控制并发。号源扣减、叫号当前票、支付状态推进、医技任务接收、处方确认、发药确认和排班应用都必须具备唯一约束或状态条件更新。

跨服务并发通过事件版本和幂等键控制。相同业务对象的重复事件不会重复创建任务、通知、费用或读模型。前端收到 409 后重新拉取 `VisitOverview` 或对应详情，不自行合并状态。

WebSocket 会话是运行时状态，不作为业务事实。SSE 流式输出按 sequence 排序，前端发现缺号时请求最终结果或重新连接，不拼接未知片段。

## 部署设计

本地开发建议端口：前端 Vite `5173`，网关 `8080`，auth `8101`，catalog `8102`，patient `8103`，registration `8104`，outpatient `8105`，medical-tech `8106`，treatment `8107`，prescription `8108`，billing `8109`，pharmacy `8110`，medical-record `8111`，ai `8112`，notification `8113`。

基础设施包括 MySQL、Redis 或等价缓存、消息队列或 outbox 轮询、向量库、对象存储或本地文件存储、Nginx。教学环境可使用 Docker Compose 启动基础设施和服务，Spring profile 区分 `dev`、`demo`、`mock-ai` 和 `prod-like`。

启动顺序为基础设施、auth、catalog、ai、notification、核心业务服务、gateway、frontend。前端只配置 `VITE_API_BASE_URL=/api`、`VITE_WS_BASE_URL=/ws` 和 `VITE_SSE_BASE_URL=/api/ai`，不直连内部服务。

每个后端服务独立打包为 Jar，独立暴露 Knife4j 文档。网关可以聚合文档入口。AI provider、key、base URL、mock profile、RAG 开关和 streaming 开关通过环境变量或配置中心注入，避免写死在业务代码。

## 设计决策

选择微服务作为实际架构，是因为需求明确要求服务边界、数据归属、服务间协作、JWT 传播、API 文档和微服务部署。若继续以模块化单体为主，会无法表达跨服务一致性、通知、AI 能力隔离和部署拓扑。

选择 `ai-service` 统一封装 Spring AI，是为了让业务服务依赖稳定场景契约，而不是依赖模型供应商、裸 HTTP、Prompt 拼接或向量库细节。Spring AI 负责模型、Embedding、VectorStore、Prompt 和 streaming 的技术边界，业务服务只处理 AI 结果是否被人工采纳。

选择 REST/OpenFeign 加事件协作，是为了在教学复杂度内平衡可理解性和微服务一致性。同步接口保证页面即时交互，事件保证支付、医技、药房、通知和病案读模型可以最终一致地推进。

选择 SSE 承载 AI 流式输出、WebSocket 承载业务通知，是因为两者状态模型不同。AI 流式是一条请求的连续生成过程，适合 SSE；通知是多业务事件主动推送，适合 WebSocket topic 和补拉。

选择独立影像 AI 分析模型，是因为影像展示需要 overlay、置信度、复核状态和报告引用，不能只作为一段医技报告文本保存。

选择 AI 排班草案而非直接写正式排班，是因为排班涉及号源冲突、管理员责任和部分采纳。草案模型让 AI 建议、人工修改和正式应用之间的边界清晰。

## 修订说明（v2）

| 审查意见 | 修改措施 |
|---------|---------|
| 主架构不能再使用模块化单体，必须实际采用微服务。 | 将概述、服务划分、数据所有权、部署和设计决策全部改为微服务主架构，明确网关、认证、患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI、通知和基础资料服务。 |
| AI 集成仍保留旧 HTTP Client 抽象，未充分响应 Spring AI。 | 将 AI 能力集中到 `ai-service`，补充 `SpringAiConfig`、`SpringAiGateway`、`ChatClient`/`ChatModel`、`EmbeddingModel`、`VectorStore`、Prompt 模板、结构化解析、流式和模拟适配职责，并禁止业务服务直接裸 HTTP 调模型。 |
| AI 流式响应缺少接口契约和前端状态模型。 | 新增统一 SSE 流式接口和 `start/chunk/citation/partial-json/final/error/done` 事件模型，补充 `AiStreamSession`、Spring AI streaming 映射、模拟流式和前端 `aiStore` 缓存取消逻辑。 |
| WebSocket 实时通知能力缺失。 | 新增 `notification-service`、`NotificationEvent`、`NotificationRecord`、`NotificationDelivery`、`WebSocketSessionRegistry`、`/ws/notifications`、JWT 握手、topic、补拉、已读和业务触发规则。 |
| AI 医生排班未形成可实现功能。 | 新增 `ScheduleSuggestionDraft`、`ScheduleSuggestionItem`、`AiScene.SCHEDULE_SUGGESTION`、AI 排班流程和 `/api/ai/schedule/suggest`、草案查看编辑应用接口。 |
| 影像 AI 分析缺少独立领域模型和可视化接口。 | 新增 `ImageAttachment`、`ImageAiAnalysisRecord`、overlay JSON、风险等级、置信度、人工复核状态和影像分析接口，前端医技工作台支持叠加展示与复核写入报告。 |
| Prompt 模板工程和 RAG 缺少工程化设计。 | 新增 `PromptTemplateDefinition`、`PromptTemplateVersion`、`KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata`、RAG 管理接口、检索测试和 AI 调用记录追溯字段。 |
| 拓展功能必须全部实现。 | 将 WebSocket、AI 流式、RAG、Prompt 模板、影像 AI、AI 排班、前后端分离部署、微服务部署和服务协作全部纳入后端组件、接口契约、状态真相和前端 Store/页面设计。 |
| 前后端分离部署和可运行产物说明不足。 | 新增本地端口、启动顺序、Nginx/网关/服务/数据库/向量库/对象存储部署、Spring profile、前端 API base URL 和服务级 Knife4j 文档说明。 |
