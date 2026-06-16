# 东软智慧云脑诊疗平台技术方案（v1）

## 1. 方案边界

本技术方案基于 `/root/work/docs/1_requirements.md` 和 `/root/work/docs/2_design.md`。需求文档是功能范围、角色、交付成果、答辩和非功能要求的规范来源；架构级 OOD 是服务边界、数据所有权、事件协作、核心抽象、接口与部署边界的规范来源。

本方案只确定编码实现前必须明确的技术选型和技术路径，不重复 OOD 中所有 DTO 字段、状态枚举和事件矩阵。编码时以本方案确定的工程技术路线为准，以 `docs/2_design.md` 的接口、状态机、事件 payload、归档资料映射和验收矩阵作为详细契约来源。

本轮实现必须采用实际微服务落地，不采用模块化单体作为主架构。已有 `/root/work/medicalhealth/backend` 单体骨架只作为基础配置和代码风格参考，最终交付应按本方案拆分为独立后端服务、独立 schema、独立进程、独立 Knife4j 分组和独立 Outbox/Inbox。

## 2. 技术事实与版本决策

已查阅并确认的技术事实：

- Spring AI 官方文档确认 `ChatClient` 支持同步和流式模型调用，适合作为 `ai-service` 内部模型调用入口。
- Spring AI Structured Output Converter 可把文本模型输出转换为 Java 类型，适合本项目将 AI 输出解析为分诊结果、医嘱建议、处方审核、病历草稿、影像分析和排班草案。
- Spring AI `EmbeddingModel` 和 `VectorStore` 提供可替换的 Embedding 和向量检索抽象，适合把 Redis 向量库、SimpleVectorStore 或 mock 检索封装到统一 RAG 服务下。
- Spring AI ETL pipeline 支持从文档读取、转换、切分到向量库写入的流程，适合知识库导入、chunk、EmbeddingJob 和索引启用链路。
- Spring Cloud Gateway 官方文档确认 Gateway 兼容 Spring Web MVC；本项目可使用 Gateway Server Web MVC 保持 Spring MVC 技术栈。

版本和依赖策略：

| 层 | 决策 |
|---|---|
| JDK | Java 17。现有工程已使用 Java 17，Spring Boot 3 也满足该基线。 |
| 后端框架 | Spring Boot 3.5.x，Spring MVC，Spring Data JPA，Bean Validation，Actuator。 |
| 服务调用 | Spring Cloud OpenFeign + 统一 service token 拦截器；网关使用 Spring Cloud Gateway Server Web MVC。 |
| API 文档 | Knife4j OpenAPI3 Jakarta starter，所有服务独立 `/v3/api-docs` 和 `/doc.html`，网关聚合 `/doc.html`。 |
| 数据库 | MySQL 8.x，每个服务独立 schema；测试可用 H2 但不能作为验收数据库。 |
| 数据迁移 | Flyway，所有服务独立 `db/migration`，禁止跨服务 migration 写其他 schema。 |
| 消息 | RabbitMQ topic exchange 为默认事件传输；保留 HTTP outbox-poller 作为开发 fallback，但验收路径优先 RabbitMQ。 |
| AI | Spring AI 1.1.x BOM 锁定版本；模型 starter 按课程环境选择 OpenAI 兼容、Mistral、Ollama 或课程代理；业务服务不得直接依赖模型 starter。 |
| 向量检索 | P0 可使用 mock 或 SimpleVectorStore；最终完整交付默认使用 Redis VectorStore，MySQL 保存知识库、chunk、EmbeddingJob 和索引元数据。 |
| JWT | `jjwt` 0.12.x 或等价库统一封装；用户 token 与 service token 分离。 |
| 前端 | Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia、`vue-tsc`。 |
| 部署 | Docker Compose 本地验收；Nginx 托管前端并代理 `/api` 和 `/ws` 到 `api-gateway`。 |

Spring AI 和 Spring Cloud 依赖版本必须由 Maven 父工程统一 BOM 管理。除 `ai-service` 外，任何业务服务的 `pom.xml` 不得引入 Spring AI model、Embedding 或 vector store starter。

## 3. 工程组织

后端建议使用 Maven 多模块仓库，根目录按以下结构组织：

```text
backend-services/
  pom.xml
  common-lib/
  api-gateway/
  auth-service/
  catalog-service/
  patient-service/
  registration-service/
  outpatient-service/
  medical-tech-service/
  treatment-service/
  prescription-service/
  billing-service/
  pharmacy-service/
  medical-record-service/
  ai-service/
  notification-service/
  ops-service/
```

`common-lib` 只放通用技术组件：统一响应、错误码、traceId、幂等、Outbox/Inbox 基础类型、service token、审计工具、OpenAPI 公共配置、分页 DTO。禁止把业务实体、Repository 或跨服务领域对象放入 `common-lib`。

每个业务服务内部固定分层：

```text
{service}
  controller
  application
  domain
  repository
  infrastructure
  event
  dto
  config
```

- `controller` 只处理 HTTP、参数校验、Knife4j 标注、当前用户解析和 DTO 边界适配。
- `application` 负责用例编排、事务边界、幂等记录、跨服务调用、Outbox 写入。
- `domain` 保存聚合、值对象、状态机 Policy 和业务规则。
- `repository` 只访问本服务 schema。
- `infrastructure` 放 Feign client、RabbitMQ publisher/consumer、文件存储、Redis、JWT、外部适配器。
- `event` 放事件发布、事件消费 handler、Outbox/Inbox 映射和 payload 类型。

前端保留单一 Vue 应用，按角色工作台拆路由和 store，不拆多个前端工程。所有前端请求只访问 `api-gateway`。

## 4. 微服务职责与数据所有权

服务划分沿用 OOD，不允许实现阶段重新合并事实源：

| 服务 | 实现重点 |
|---|---|
| `api-gateway` | 统一入口、CORS、JWT 初校验、路由、限流、traceId、SSE/WebSocket 透传、Knife4j 聚合、`/ws/session-control` 本地 handler。 |
| `auth-service` | 账号、JWT、refresh、角色切换、权限点、权限版本、员工绑定导致的 `PermissionChangedEvent`。 |
| `catalog-service` | 科室、员工/医生档案、排班、药品、检查/检验/处置项目、处方模板、AI 排班草案和正式排班事实。 |
| `patient-service` | 患者档案、预问诊会话、多轮 AI 追问、分诊结果、预问诊与挂号/就诊绑定、医生摘要授权。 |
| `registration-service` | 挂号、退号、候诊、叫号、过号、重叫、接诊、队列事件。 |
| `outpatient-service` | `VisitCase`、初诊、诊断、AI 诊断建议、AI 医嘱建议、检查/检验/处置订单事实源、`VisitOverview`。 |
| `medical-tech-service` | 检查/检验执行任务、最终结果、结果更正、附件、AI 初步报告复核、影像 AI 分析复核。 |
| `treatment-service` | 处置执行任务、执行记录、更正、退款后取消、执行中人工处理闭合。 |
| `prescription-service` | 处方草稿、模板套用记录、AI 审核记录、处方确认、撤回、支付读模型、发药/退药读模型。 |
| `billing-service` | 收费单、模拟支付、退款、发票、补打/重打、日结、差异调整、支付和退款事实唯一来源。 |
| `pharmacy-service` | 待发药、配药、发药、未发药取消、已发药退药、模拟库存变动。 |
| `medical-record-service` | AI 病历草稿、正式病历、病案完整性检查、归档、补充资料。 |
| `ai-service` | Spring AI、Prompt、RAG、Embedding、VectorStore、AI 记录、流式会话、mock 和降级。 |
| `notification-service` | `/ws/notifications`、通知落表、已读、游标补拉、topic 展开。 |
| `ops-service` | 聚合各服务 Outbox/Inbox/死信、重放、跳过、归档死信影响查询。 |

每个服务使用独立 MySQL schema，例如 `his_auth`、`his_catalog`、`his_patient`。服务间共享只传 id、快照和事件 payload，不共享 JPA 实体，不跨 schema join，不跨服务直接写表。

## 5. 网关、认证与授权

### 5.1 网关实现

`api-gateway` 使用 Spring Cloud Gateway Server Web MVC。路由固定按 OOD：

- `/api/auth/**` -> `auth-service`
- `/api/catalog/**`、`/api/doctor/**` -> `catalog-service`
- `/api/patient/**`、`/api/triage/**` -> `patient-service`
- `/api/registrations/**`、`/api/registration/**` -> `registration-service`
- `/api/outpatient/**` -> `outpatient-service`
- `/api/medical-tech/**` -> `medical-tech-service`
- `/api/treatment/**` -> `treatment-service`
- `/api/prescriptions/**`、`/api/prescription/**` -> `prescription-service`
- `/api/billing/**` -> `billing-service`
- `/api/pharmacy/**` -> `pharmacy-service`
- `/api/medical-records/**`、`/api/medical-record/**`、`/api/case-archives/**` -> `medical-record-service`
- `/api/ai/**` -> `ai-service`
- `/api/notifications/**`、`/ws/notifications` -> `notification-service`
- `/api/ops/**` -> `ops-service`
- `/ws/session-control` -> 网关本地 handler，不转发到通知服务

兼容入口必须保留整个教学项目周期，只在 Controller/BFF 层做字段别名和 DTO 同构适配，业务流程仍走正式服务和正式状态机。

### 5.2 用户 JWT

`auth-service` 是唯一用户 JWT 签发方。JWT claims 至少包含：

- `accountId`
- `activeRole`
- `roles`
- `patientId`
- `staffId`
- `departmentId`
- `profileId`
- `tenant`
- `permissionsVersion`
- `tokenVersion`
- `expiresAt`

网关做签名、过期、tokenVersion、基础角色路由校验；下游服务必须再次做方法级授权和资源归属校验。患者只能访问本人数据；医生只能访问接诊或授权科室数据；医技、药房、收费、管理员按岗位权限访问对应工作台。

### 5.3 Service Token

服务间调用使用短期 HMAC JWT service token，默认由各服务共享 `SERVICE_TOKEN_SECRET` 生成和校验。claims 包含 `iss`、`sub=callerService`、`aud=targetService`、`scope`、`traceId`、`tenant`、`iat`、`exp`。默认 TTL 5 分钟。

Feign 拦截器统一附带：

- `Authorization: Bearer {serviceToken}`
- `X-Trace-Id`
- `X-Caller-Service`
- `X-Service-Scope`

目标服务校验 audience、scope、过期时间和 traceId。scope 采用 `服务.资源.动作`，例如 `billing.charge.create`、`ai.scene.invoke`、`medical-record.draft.ai-final.write`。

## 6. 通用 API 与错误模型

所有前端接口返回统一结构：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {},
  "traceId": "trace-id",
  "timestamp": "2026-06-16T00:00:00Z"
}
```

错误响应额外包含：

```json
{
  "code": "STATE_CONFLICT",
  "message": "当前状态不允许操作",
  "traceId": "trace-id",
  "timestamp": "2026-06-16T00:00:00Z",
  "error": {
    "service": "prescription-service",
    "stage": "confirm",
    "reason": "AI_REVIEW_REQUIRED",
    "retryable": false,
    "requiredAction": "RUN_AI_REVIEW"
  }
}
```

通用错误码固定使用 OOD 中定义的集合：`AUTH_REQUIRED`、`TOKEN_EXPIRED`、`TOKEN_REVOKED`、`PERMISSION_VERSION_EXPIRED`、`ROLE_SWITCH_REQUIRED`、`FORBIDDEN`、`SERVICE_AUTH_REQUIRED`、`SERVICE_SCOPE_DENIED`、`VALIDATION_FAILED`、`NOT_FOUND`、`STATE_CONFLICT`、`IDEMPOTENCY_REPLAY`、`DOWNSTREAM_UNAVAILABLE`、`AI_DEGRADED`、`EVENT_PENDING`。

创建、确认、支付、退款、发药、归档、AI 调用、AI 流式会话、通知请求和排班应用接口必须要求 `Idempotency-Key`。服务端使用 `idempotency_record` 保存业务键、请求 hash、响应快照和过期时间。

## 7. 持久化与迁移

每个服务使用独立 Flyway migration。命名：

```text
V1_0_0__{service}_schema.sql
V1_1_0__{service}_seed_demo.sql
```

每个服务都必须有以下公共表或等价表：

- `outbox_event`
- `outbox_delivery`，RabbitMQ 模式可只记录投递审计；HTTP poller 模式必须记录 handler 级投递状态
- `inbox_event`
- `idempotency_record`
- `operation_audit`

所有业务表统一包含 `id`、`created_at`、`updated_at`、`created_by`、`updated_by`、`version`。JPA 使用 `@Version` 做乐观锁，列表查询通过 DTO 投影或读模型查询，避免跨聚合深层级联。

历史业务记录保存名称、价格、医生、科室、项目、模板版本、药品规格等快照，不依赖当前目录表。JSON 字段只用于 AI raw 摘要、RAG 引用、overlay JSON、扩展快照，状态、金额、业务 id、时间、版本、当前有效标识必须拆列。

## 8. 事件可靠性与 Saga

### 8.1 事件传输

默认使用 RabbitMQ topic exchange。命名：

- exchange：`{domain}.events`
- routing key：`{domain}.{aggregate}.{action}.v{version}`
- dead-letter exchange：`{domain}.events.dlx`
- consumer queue：`{consumer-service}.{event-name}.q`

每个跨服务事件必须使用统一信封：

- `eventId`
- `eventType`
- `eventVersion`
- `producer`
- `occurredAt`
- `traceId`
- `tenant`
- `operatorId`
- `operatorRole`
- `businessType`
- `businessId`
- `aggregateVersion`
- `idempotencyKey`
- `payload`

业务事务内先写业务表和 `outbox_event`，由 publisher 异步发布。消费者先写 `inbox_event` 去重，再执行业务处理。重复事件按 `eventId` 和业务唯一键跳过；落后版本记录 `SKIPPED_OLD_VERSION`；依赖对象缺失进入重试，耗尽后死信。

### 8.2 必须保持的单源路径

以下路径不得在实现中另开旁路：

- 挂号费用创建：`registration-service` 同步调用 `billing-service` 创建挂号收费单；`RegistrationCreatedEvent` 不触发建单。
- 支付事实：只能由 `billing-service` 发布 `PaymentSucceededEvent`。
- 检查/检验任务创建：`medical-tech-service` 只消费对应 `PaymentSucceededEvent` 创建任务。
- 处置任务创建：`treatment-service` 只消费 `PaymentSucceededEvent(businessType=TREATMENT)` 创建任务。
- 处方发药：`billing-service -> PaymentSucceededEvent(PRESCRIPTION) -> prescription-service -> PrescriptionPaidEvent -> pharmacy-service`；药房不得直接消费处方支付的 `PaymentSucceededEvent` 建单。
- 退款成功事实：只能由 `billing-service` 发布 `RefundSucceededEvent`。
- 退药退款建单：`pharmacy-service` 同步调用 `billing-service` 退款申请 API 成功后，才发布 `PharmacyReturnRequestedEvent`；该事件不得触发退款建单。
- AI 高风险通知：只能由 `ai-service` 内部通知请求生成器从 `AiHighRiskDetectedEvent` 派生 `NotificationRequestedEvent(AI_HIGH_RISK)`。

### 8.3 P0 必测事件

P0 脚本必须至少断言以下事件：`RegistrationCreatedEvent`、`ChargeBillCreatedEvent`、`PaymentSucceededEvent`、`RegistrationPaidEvent`、`VisitCaseCreatedEvent`、`QueueChangedEvent`、`MedicalOrderConfirmedEvent`、`MedicalTechTaskCreatedEvent`、`MedicalTechTaskCompletedEvent`、`TreatmentTaskCreatedEvent`、`TreatmentCompletedEvent`、`PrescriptionConfirmedEvent`、`PrescriptionPaidEvent`、`DispenseCompletedEvent`、`AiStreamCompletedEvent`、`NotificationRequestedEvent`、`CaseArchivedEvent`、`PermissionChangedEvent`。

## 9. Spring AI 与 RAG 实现

### 9.1 ai-service 内部结构

`ai-service` 内部分为：

- `scenario`：场景 API 和 `AiScenarioService` 接口族。
- `prompt`：Prompt 模板、版本、发布校验、回滚。
- `rag`：知识检索、RAG 上下文组装、命中记录。
- `model`：Spring AI `ChatClient`、`ChatModel`、`EmbeddingModel`、mock adapter。
- `streaming`：`AiStreamSession`、SSE、片段、取消、final。
- `record`：`AiInteractionRecord`、raw 引用、耗时、错误、风险。
- `knowledge`：文档导入、chunk、EmbeddingJob、VectorIndexMetadata。

业务服务只能调用 `ai-service` 场景 API 或 Feign client，不得直接使用 Spring AI 类型。

### 9.2 场景

`AiScene` 固定包含：

- `PRE_CONSULTATION_CHAT`
- `TRIAGE`
- `DIAGNOSTIC_ASSIST`
- `ORDER_SUGGESTION`
- `PRESCRIPTION_REVIEW`
- `MEDICAL_RECORD_DRAFT`
- `EXAMINATION_REPORT_ASSIST`
- `LAB_REPORT_ASSIST`
- `IMAGE_ANALYSIS`
- `SCHEDULE_SUGGESTION`

`MEDICATION_SUGGESTION` 不作为独立场景。用药建议固定为 `PRESCRIPTION_REVIEW.medicationSuggestions` 子字段，随 `PrescriptionAiReviewRecord` 闭合。

### 9.3 非流式调用

非流式统一入口为 `POST /api/ai/scenes/{scene}/invoke`，默认仅服务间调用或管理端测试可经网关访问。流程：

1. 校验 scene、businessObjectType、调用 scope 和授权快照。
2. 读取已发布 PromptTemplateVersion。
3. 若场景启用 RAG，调用 `RagRetrievalService` 读取启用知识库 chunk。
4. 使用 Spring AI `ChatClient` 调用模型。
5. 使用 Structured Output Converter 或项目内 JSON schema 校验解析结果。
6. 写 `AiInteractionRecord`，包含 promptVersion、modelConfigSnapshot、ragRefs、parseStatus、riskLevel、degraded、durationMs。
7. 返回 `parsedResult` 和 `aiRecordId`。

解析失败时保存 raw final，`parseStatus=PARSE_FAILED_REVIEWABLE`；模型不可用时按场景策略返回 mock 或降级结果，并写 `degraded=true`。

### 9.4 流式调用

所有前端可见 AI 流式响应统一使用 SSE，URL 固定为：

```text
/api/ai/stream-sessions/{sessionId}/events
```

创建响应必须返回：

- `aiStreamSessionId`
- `aiRecordId`
- `sseUrl`
- `streamAccessToken`
- `streamStatusUrl`
- `finalResultUrl`

`streamAccessToken` 是短期只读 token，绑定 `sessionId`、owner、scene、businessObjectType、businessObjectId、scope 和过期时间。浏览器 EventSource 通过 query 参数携带；fetch streaming 可用 header。

SSE 事件类型固定为 `start`、`chunk`、`citation`、`partial-json`、`final`、`error`、`cancelled`、`done`。`sequence` 从 1 递增，SSE `id` 等于 sequence。断线后前端用 `Last-Event-ID` 或 `fromSequence` 补拉片段。

流式 final 不直接推进正式业务状态。`ai-service` 发布 `AiStreamCompletedEvent`，各业务服务按 scene 写回本地草稿、建议、审核或分析记录：

| scene | final 写回服务 | 写回对象 |
|---|---|---|
| `PRE_CONSULTATION_CHAT`、`TRIAGE` | `patient-service` | `PreConsultationMessage` 或 `PreConsultationSession` |
| `DIAGNOSTIC_ASSIST` | `outpatient-service` | `DiagnosisSuggestion` |
| `ORDER_SUGGESTION` | `outpatient-service` | `OrderSuggestion` |
| `PRESCRIPTION_REVIEW` | `prescription-service` | `PrescriptionAiReviewRecord` |
| `MEDICAL_RECORD_DRAFT` | `medical-record-service` | `MedicalRecordDraft` |
| `EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST` | `medical-tech-service` | `AiPreliminaryReport` |
| `IMAGE_ANALYSIS` | `medical-tech-service` | `ImageAiAnalysisRecord` |
| `SCHEDULE_SUGGESTION` | `catalog-service` | `ScheduleSuggestionDraft` 与明细 |

模型不支持真实流式时，`MockStreamingAdapter` 把完整结果拆为相同 SSE 事件模型，保证前后端协议一致。

### 9.5 RAG 与知识库

最终完整交付默认使用 Redis VectorStore，P0 可使用 SimpleVectorStore 或 mock。MySQL 保存知识库元数据：

- `KnowledgeDocument`
- `KnowledgeChunk`
- `EmbeddingJob`
- `VectorIndexMetadata`

导入流程：

1. 管理员导入文档，状态 `IMPORTED`。
2. 解析与切分，写 `KnowledgeChunk`。
3. `EmbeddingJob` 调用 Spring AI `EmbeddingModel` 生成向量。
4. 向 `VectorStore` 写入 `Document` 和 metadata。
5. 启用索引，发布 `KnowledgeIndexReadyEvent`。

RAG 检索只由 `ai-service` 执行。业务服务只看到 chunk 引用摘要、score 和 aiRecordId，不直接操作向量库。

## 10. 核心业务实现路径

### 10.1 患者预问诊、分诊、挂号

患者端先创建 `PreConsultationSession`，追加消息，再调用 AI 追问或分诊。`patient-service` 负责保存患者消息和 AI 占位消息。流式 final 由 `AiStreamCompletedEvent` 写回消息、刷新摘要和 `canEnterTriage`。

挂号请求携带 `preConsultationSessionId` 和可选 `triageResultId`。`registration-service` 校验排班快照后创建挂号，并同步调用 `billing-service` 创建挂号收费单。若建单失败，挂号进入 `WAIT_PAY_BILL_PENDING`，前端不可支付，后台按同一幂等键重试。

支付成功后：`billing-service` 发布 `PaymentSucceededEvent(REGISTRATION)`，`registration-service` 创建候诊票并发布 `RegistrationPaidEvent`，`outpatient-service` 消费后创建 `VisitCase` 并发布 `VisitCaseCreatedEvent`。

### 10.2 医生坐诊、AI 诊断与医嘱

叫号、过号、重叫、接诊的写入事实源是 `registration-service`。`outpatient-service` 可提供 BFF 入口，但只能转调队列接口，不写 `QueueTicket`。

医生保存初诊后可调用：

- `POST /api/outpatient/visits/{visitCaseId}/ai-diagnosis`
- `POST /api/outpatient/visits/{visitCaseId}/ai-order-suggestions`

AI 输出先保存为 `DiagnosisSuggestion` 或 `OrderSuggestion`。医生采纳、修改采纳或拒绝后，正式诊断由 `POST /api/outpatient/diagnoses/confirm` 创建，正式检查/检验/处置订单由 `POST /api/outpatient/orders` 和 `confirm` 创建。AI 建议不得直接发布 `MedicalOrderConfirmedEvent`。

### 10.3 检查、检验、处置

`outpatient-service` 确认检查、检验或处置订单后发布 `MedicalOrderConfirmedEvent`。`billing-service` 创建收费单。支付成功后：

- `medical-tech-service` 创建检查/检验任务并发布 `MedicalTechTaskCreatedEvent`。
- `treatment-service` 创建处置任务并发布 `TreatmentTaskCreatedEvent`。

医技任务状态固定为 `PENDING -> ACCEPTED -> IN_PROGRESS -> RESULT_DRAFT -> COMPLETED`。教学实现允许从 `IN_PROGRESS` 直接提交完成，但不允许从 `ACCEPTED` 直接完成。

处置任务状态固定为 `PENDING -> ACCEPTED -> IN_PROGRESS -> COMPLETED`。`complete` 必须从 `IN_PROGRESS` 进入，并创建 `TreatmentExecutionRecord(CONFIRMED)`，发布 `TreatmentCompletedEvent`。退款取消只允许未开始任务；执行中或已完成退款进入人工处理闭合。

AI 初步报告和影像分析必须经过复核接口闭合，不能直接写最终结果。

### 10.4 处方、处方模板、药房

处方模板归属 `catalog-service`，处方草稿和确认归属 `prescription-service`。套用模板时保存模板版本、药品快照和修改差异。

处方确认前必须有当前处方版本匹配的 `PrescriptionAiReviewRecord(reviewStatus=READY_FOR_CONFIRM)`。确认接口必须传入 `aiReviewRecordId`。P0 默认不启用人工 AI 旁路；高风险确认必须填写人工说明。

确认成功后 `prescription-service` 发布 `PrescriptionConfirmedEvent`，`billing-service` 创建处方收费单。支付成功后 `prescription-service` 消费 `PaymentSucceededEvent(PRESCRIPTION)`，更新处方支付读模型并发布 `PrescriptionPaidEvent`；`pharmacy-service` 只消费 `PrescriptionPaidEvent` 创建发药记录。

发药主状态和退药子状态分开：已发药后 `DispenseRecord.status` 保持 `DISPENSED`，退药通过 `dispenseReturnStatus` 表达，不回滚发药事实。

### 10.5 病历、病案与归档

AI 病历生成先创建或复用 `MedicalRecordDraft(AI_GENERATING)`。流式 final 由 `medical-record-service` 消费 `AiStreamCompletedEvent(MEDICAL_RECORD_DRAFT)` 写回草稿。前端和医生不可直接调用内部 final 写回接口。

医生编辑草稿后保存正式 `MedicalRecord(CONFIRMED)`。病案归档检查采用混合读取：

- 工作台预览使用本服务事件读模型。
- 正式归档对 blocking 资料实时调用事实源服务。
- AI 降级、RAG 未命中、通知失败为 warning。
- 未支付、退款处理中、检查/检验结果未完成、处置未闭合、处方未发药、正式病历缺失为 blocking。

归档成功发布 `CaseArchivedEvent`。归档后资料只读，后续变更通过 `CaseArchiveSupplement` 或来源服务更正事件追加。

### 10.6 收费、退款、发票、日结

`billing-service` 是收费、支付、退款、发票和日结唯一事实源。

收费单以 `businessType + businessId` 建唯一约束。支付成功发布 `PaymentSucceededEvent`，下游只能根据明确 `businessType` 创建任务或读模型。

退款状态为 `APPLIED`、`CONFIRMED`、`PROCESSING`、`SUCCEEDED`、`FAILED`、`REJECTED`、`MANUAL_CLOSED`。`MANUAL_CLOSED` 不是退款成功，不能发布 `RefundSucceededEvent`，只能按 `allowArchive` 和财务说明影响病案 blocking。

支付响应按 `invoiceIssueMode` 控制前端展示：`AUTO_ISSUED` 展示发票，`MANUAL_AVAILABLE` 展示手动开票入口，`NOT_AVAILABLE` 展示不可开票原因。日结锁定后不改写原支付事实，跨日退款或差异通过 `SettlementAdjustment` 表达。

## 11. 通知与 WebSocket

业务通知由 `notification-service` 统一落表和推送。业务服务不维护 WebSocket session。

`NotificationRequestedEvent` 必须满足来源 XOR：

- 事件来源：必须含 `sourceEventId`、`sourceEventType`、`sourceService`，且 `sourceActionId`、`sourceCommandId` 为空。
- 动作来源：必须含 `sourceService` 和 `sourceActionId` 或 `sourceCommandId`，且 `sourceEventId`、`sourceEventType` 为空。

`notification-service` 按 producer 矩阵校验 `producer/sourceService/notificationType`。缺来源、非法 producer、事件来源和动作来源同时出现都拒绝落表。

`/ws/notifications` 用于业务通知。前端断线后通过 `/api/notifications/pull` 按 cursor 补拉，已读只影响当前用户 delivery。

权限变化不进入普通通知。`PermissionChangedEvent` 由网关和业务服务消费，网关通过 `/ws/session-control` 推送 `AUTH_PERMISSION_REFRESH` 控制消息。该控制消息不落 `NotificationRecord`，不计未读。

## 12. 前端实现策略

前端使用 Vue 3 + TypeScript + Element Plus。Vite 开发代理 `/api` 和 `/ws` 到 `http://localhost:8080` 网关。生产演示由 Nginx 托管静态资源并代理 `/api`、`/ws`。

路由按角色工作台组织：

- 患者端：预问诊、挂号、候诊、缴费、处方、取药、电子病历、通知。
- 医生端：队列、就诊工作台、预问诊摘要、AI 辅助、医嘱、处方、病历、病案。
- 医技端：检查/检验任务、AI 初步报告、影像分析、结果录入。
- 处置端：处置待办、接收、开始、执行记录、人工处理提示。
- 药房端：待发药、配药、发药、退药。
- 收费员端：收费单、支付、退款、发票、日结。
- 管理端：基础资料、角色权限、Prompt、知识库、AI 排班、运维入口。

Pinia store 固定拆分：

`authStore`、`permissionStore`、`patientStore`、`preConsultationStore`、`registrationStore`、`visitStore`、`orderStore`、`medicalTechStore`、`treatmentStore`、`prescriptionStore`、`billingStore`、`pharmacyStore`、`medicalRecordStore`、`caseArchiveStore`、`aiStore`、`notificationStore`、`sessionControlStore`、`catalogStore`、`scheduleStore`。

Store 只缓存 UI 状态和读模型，不作为业务事实源。收到 WebSocket 通知后只触发相关详情刷新，不在前端自行推断跨服务状态。

Axios 拦截器实现状态机：

```text
READY -> REFRESHING -> RETRYING -> READY
READY -> LOGIN_REQUIRED
```

`TOKEN_EXPIRED` 只允许单飞刷新；`PERMISSION_VERSION_EXPIRED` 先刷新权限或 `auth/me`，必要时刷新 token；`ROLE_SWITCH_REQUIRED` 跳转角色选择；`EVENT_PENDING` 和 `DOWNSTREAM_UNAVAILABLE` 展示可重试状态并补拉详情。

`aiStore` 负责 SSE、片段、citation、partial-json、final、取消、重连、read-token 续签和片段补拉。页面刷新时先从业务详情拿 `aiStreamSessionId` 和恢复 URL，读取 token 过期则调用 `/api/ai/stream-sessions/{id}/read-token`。

影像分析页面使用 canvas 或 DOM overlay 渲染 `overlayJson`，按 `coordinateSystem=PIXEL/NORMALIZED` 还原 box、mask、heatmap。复核前 overlay 只展示，不写业务库。

## 13. 并发与一致性

服务内并发使用：

- 数据库唯一约束。
- 乐观锁 `version`。
- 状态条件更新。
- `Idempotency-Key`。

必须建立唯一业务键：

- 医技任务：`orderType + orderId`
- 处置任务：`treatmentOrderId + paidPaymentRecordId`
- 发药记录：`prescriptionId + paidPaymentRecordId`
- 收费单：`businessType + businessId`
- AI 流式 final：`业务对象 + sessionId + finalVersion`
- 通知投递：`dedupeKey + target`
- 排班：`doctorId + departmentId + date + slot`

前端收到 409 必须重新拉取对应详情或 `VisitOverview`，不得自行合并状态。

## 14. 安全、隐私与审计

本项目是教学系统，不实现真实医院合规全量体系，但必须具备基础安全：

- 密钥、模型 API key、service token secret 只通过环境变量或配置注入，禁止入库和入仓。
- 日志脱敏，禁止输出 JWT、API key、身份证号、完整病历、完整处方、模型 raw prompt。
- 患者、医生、管理员访问敏感资料写 `operation_audit`。
- AI raw 响应默认只管理员或服务间可查看，患者端只展示脱敏摘要。
- 文件和影像附件使用受控下载 URL 或网关代理，不暴露本地文件路径。

## 15. 部署方案

Docker Compose 服务清单：

- `mysql`
- `redis`
- `rabbitmq`
- `minio` 或本地文件服务
- `auth-service`
- `catalog-service`
- `patient-service`
- `registration-service`
- `outpatient-service`
- `medical-tech-service`
- `treatment-service`
- `prescription-service`
- `billing-service`
- `pharmacy-service`
- `medical-record-service`
- `ai-service`
- `notification-service`
- `ops-service`
- `api-gateway`
- `frontend-nginx`

默认端口：

| 服务 | 端口 |
|---|---:|
| gateway | 8080 |
| auth | 8101 |
| catalog | 8102 |
| patient | 8103 |
| registration | 8104 |
| outpatient | 8105 |
| medical-tech | 8106 |
| treatment | 8107 |
| prescription | 8108 |
| billing | 8109 |
| pharmacy | 8110 |
| medical-record | 8111 |
| ai | 8112 |
| notification | 8113 |
| ops | 8114 |
| frontend dev | 5173 |

profiles：

- `dev`：本地 MySQL/RabbitMQ/Redis，mock AI 可开。
- `mock-ai`：真实业务状态和事件，模型内容由 mock adapter 生成。
- `demo`：Docker Compose 完整演示。
- `prod-like`：关闭 ddl-auto，启用 Flyway，限制调试端点，使用真实模型或课程代理。

每个服务暴露 `/actuator/health`。网关和前端必须容忍服务启动期间的短暂不可用。

## 16. 测试与验收

测试分层：

- 单元测试：状态机 Policy、幂等、金额计算、权限判断、Notification XOR、AI 结构化解析。
- Repository 测试：唯一约束、乐观锁、分页和状态筛选。
- 服务集成测试：Feign service token、Outbox/Inbox、RabbitMQ 消费、Flyway migration。
- API 契约测试：Knife4j 分组、必填字段、错误码、幂等重放。
- 前端测试：Axios 刷新状态机、路由守卫、SSE 重连、WebSocket 补拉、按钮 availableActions。
- E2E 脚本：按 P0 和最终完整验收矩阵执行。

P0 必须完整跑通：

1. 患者登录、资料读取、预问诊和 AI 分诊。
2. 挂号、同步建挂号收费单、支付、候诊、叫号、接诊、VisitCase 创建。
3. 医生确认一个检查或检验医嘱并完成医技任务。
4. 医生确认一个处置医嘱，并按 `accept -> start -> complete` 完成处置任务。
5. 创建处方草稿，调用 AI 审核，确认处方时传入当前版本匹配的 `aiReviewRecordId`，并验证缺失或无效审核记录被拒绝。
6. 处方支付后经 `PrescriptionPaidEvent` 创建药房待发药并完成发药。
7. AI 病历流式 final 写回草稿，医生保存正式病历。
8. 病案检查达到 `READY`，确认 warning 后归档并断言 `CaseArchivedEvent`。
9. 通过 mock 高风险 AI 或病案可归档提醒触发 `NotificationRequestedEvent`，验证来源 XOR 和通知落表/补拉。
10. 执行真实权限变更或员工账号绑定/停用，断言 `PermissionChangedEvent`、`permissionsVersion` 递增和旧 token/权限刷新行为，不生成普通通知。

最终完整交付还必须覆盖 Prompt/RAG、医技 AI 初步报告、影像 AI overlay、AI 排班、退款、退药、发票、日结、运维死信、归档 blocking/warning/补充和通知矩阵负例。

## 17. 实施里程碑

| 阶段 | 技术目标 |
|---|---|
| 第一阶段 | 所有服务独立启动、schema、health、Knife4j、网关 route、service token、Outbox/Inbox 基础表；完成认证、患者、预问诊、挂号、收费、候诊、VisitCase、通知基础。 |
| 第二阶段 | 完成 P0 医疗闭环：医技、处置、处方 AI 审核、药房、AI 病历、正式病历和病案归档。 |
| 第三阶段 | 完成退款、退药、发票、日结、影像 AI、医技 AI 报告、AI 排班、Prompt/RAG、ops 死信治理和完整前端页面。 |
| 第四阶段 | 补齐自动化验收、演示脚本、部署文档、数据库设计文档、答辩材料和异常场景截图。 |

每一阶段都保持所有核心服务独立运行。未进入当前阶段的业务接口可返回 `CAPABILITY_NOT_READY`，但必须有统一错误结构、Knife4j 文档、网关入口和服务鉴权。

## 18. 关键技术决策汇总

| 决策点 | 最终决策 |
|---|---|
| 主架构 | 实际微服务，非模块化单体。 |
| 网关 | Spring Cloud Gateway Server Web MVC。 |
| 服务调用 | REST/OpenFeign + service token + traceId。 |
| 状态推进 | 本地事务 + Outbox + RabbitMQ + Inbox；禁止跨库事务。 |
| AI 集成 | 仅 `ai-service` 使用 Spring AI；业务服务通过场景 API 调用。 |
| 流式响应 | AI 用 SSE，业务通知用 WebSocket。 |
| RAG | Spring AI EmbeddingModel + VectorStore；最终默认 Redis VectorStore，MySQL 保存元数据。 |
| 支付事实 | `billing-service` 单源。 |
| 处方发药 | 必经 `PrescriptionPaidEvent`，药房不直接消费处方支付事件建单。 |
| 病案归档 | blocking 资料实时查事实源，warning 可确认归档。 |
| 权限变化 | `PermissionChangedEvent` + `/ws/session-control`，不进入普通通知。 |
| 前端事实源 | 后端详情和读模型，Pinia 只缓存 UI 状态。 |

## 19. 参考依据

- Spring AI ChatClient Reference: https://docs.spring.io/spring-ai/reference/api/chatclient.html
- Spring AI Structured Output Converter: https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html
- Spring AI VectorStore Reference: https://docs.spring.io/spring-ai/reference/api/vectordbs.html
- Spring AI Embedding Model API: https://docs.spring.io/spring-ai/reference/api/embeddings.html
- Spring AI ETL Pipeline: https://docs.spring.io/spring-ai/reference/api/etl-pipeline.html
- Spring Cloud Gateway Server Web MVC: https://docs.spring.io/spring-cloud-gateway/reference/spring-cloud-gateway-server-webmvc.html
- Spring Cloud Gateway project page: https://spring.io/projects/spring-cloud-gateway

