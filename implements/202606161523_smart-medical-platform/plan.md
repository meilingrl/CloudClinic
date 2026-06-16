# 实现计划

任务描述：东软智慧云脑诊疗平台 - 15个微服务+1网关+1前端的完整实现，Spring Boot 3.5.15 + Spring Cloud 2025.0.3 + Spring AI 1.1.8
项目根目录：/root/work

---

## R1 NEW Maven父工程 + common-lib基础骨架（api/exception包 + config包）

任务：创建Maven多模块父工程 `backend-services/` 及 `common-lib` 模块（第一批：api包、exception包、config包）。父POM统一管理Spring Boot 3.5.15、Spring Cloud 2025.0.3 BOM、Spring AI 1.1.8 BOM、Knife4j 4.5.0、jjwt 0.12.x等版本；配置Maven Enforcer规则；common-lib第一批包含：Result<T>（含error嵌套对象）、ErrorCode（含完整错误码含CAPABILITY_NOT_READY）、PageResult<T>、PageRequest、BusinessException（含errorDetail）、GlobalExceptionHandler、OpenApiConfig、JacksonConfig。
预期文件路径：`backend-services/pom.xml`、`backend-services/common-lib/pom.xml`、`backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/api/**`、`exception/**`、`config/**`

选择理由：api/exception/config 是所有微服务最基础的公共组件，无内部依赖，可独立编译验证。security和domain/event包依赖它们，必须先完成。

上下文：技术方案要求统一响应含code/message/data/traceId/timestamp/error嵌套对象；ErrorCode需含CAPABILITY_NOT_READY（HttpStatus 503）；CORS由api-gateway统一处理，common-lib不包含CorsConfig；JacksonConfig需明确JavaTimeModule注册、LocalDateTime/LocalDate序列化格式、空值序列化策略NON_NULL。

---

## R2 NEW common-lib security包（JWT + ServiceToken + CurrentUser）

任务：在common-lib中创建security包，包含JwtProperties、JwtTokenProvider（claims含accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion/expiresAt）、ServiceTokenProperties、ServiceTokenProvider（HMAC JWT，claims含iss/sub/aud/scope/traceId/tenant/iat/exp）、CurrentUser注解、CurrentUserHolder（ThreadLocal）、CurrentUserArgumentResolver、SecurityConstants。
预期文件路径：`backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/security/**`

选择理由：security包依赖R1的ErrorCode和Result，且后续所有服务的认证鉴权都依赖它。独立任务可分阶段验证JWT签发/解析逻辑。

上下文：JWT claims至少含accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion/expiresAt。Service Token claims含iss/sub=callerService/aud=targetService/scope/traceId/tenant/iat/exp，默认TTL 5分钟。

---

## R3 NEW common-lib domain/event包（BaseEntity + Outbox/Inbox + EventEnvelope）

任务：在common-lib中创建domain包和event包。domain包：BaseEntity（id/createdAt/updatedAt/createdBy/updatedBy/version，@MappedSuperclass + @Version）、OutboxEvent、InboxEvent、IdempotencyRecord、OperationAudit。event包：EventEnvelope（eventId/eventType/eventVersion/producer/occurredAt/traceId/tenant/operatorId/operatorRole/businessType/businessId/aggregateVersion/idempotencyKey/payload）。注意：JPA相关类放入common-lib-jpa可选子模块，api-gateway依赖common-lib-core（不含JPA），业务服务依赖common-lib（含JPA）。
预期文件路径：`backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/domain/**`、`event/**`；拆分common-lib为common-lib-core（无JPA）和common-lib（含JPA）两个模块

选择理由：domain/event包依赖R1的基础类型，且后续所有服务的数据库schema和事件机制都依赖它。JPA依赖隔离方案：api-gateway依赖common-lib-core，业务服务依赖common-lib（含JPA）。

上下文：公共表outbox_event/outbox_delivery/inbox_event/idempotency_record/operation_audit；所有业务表统一含id/created_at/updated_at/created_by/updated_by/version；事件信封含完整字段；api-gateway使用WebFlux不依赖JPA。

---

## R4 NEW auth-service 骨架 + 认证授权

任务：创建auth-service（8101），实现账号、登录、JWT签发、角色切换、权限点、权限版本、员工绑定、PermissionChangedEvent、Outbox/Inbox基础表、health、Knife4j。含POST /api/auth/login、switch-role、refresh、logout、GET /me、/permissions。
预期文件路径：`backend-services/auth-service/`

选择理由：auth-service是所有服务鉴权依赖的上游，必须尽早完成。依赖R2的security包。

上下文：auth-service不依赖业务服务，其他服务依赖它校验token。多角色切换、PermissionChangedEvent发布、permissionsVersion递增。

---

## R5 NEW api-gateway 骨架（WebFlux + 路由 + CORS + JWT初校验 + Knife4j聚合）

任务：创建api-gateway（8080），使用Spring Cloud Gateway Server WebFlux。实现：CORS配置（唯一CORS入口）、JWT初校验filter、路由转发（auth/catalog/patient/registration等）、traceId注入、Knife4j文档聚合、/ws/notifications代理到notification-service、/ws/session-control本地WebSocketHandler。依赖common-lib-core（不含JPA）。
预期文件路径：`backend-services/api-gateway/`

选择理由：api-gateway是前端统一入口，路由和CORS配置必须在联调前完成。依赖R4 auth-service的JWT签发格式。

上下文：网关只做JWT签名/过期校验和角色路由，不做方法级授权。CORS统一由网关处理。WebFlux不引入spring-boot-starter-web。

---

## R6 NEW catalog-service 骨架 + 基础资料管理

任务：创建catalog-service（8102），实现科室、员工/医生档案、排班、药品、检查/检验/处置项目、处方模板公共目录。含Outbox/Inbox/Flyway migration、health、Knife4j。员工账号绑定协作（先catalog再auth）。
预期文件路径：`backend-services/catalog-service/`

选择理由：catalog-service是主数据上游，被挂号、门诊、处方、医技、处置、药房、收费和AI排班查询。依赖R4 auth-service。

上下文：药品/检查/检验/处置/处方模板数据可用seed SQL。

---

## R7 NEW patient-service 骨架 + 患者档案 + 预问诊

任务：创建patient-service（8103），实现患者档案、预问诊会话、多轮AI追问、分诊结果。含兼容入口POST /api/patient/login（BFF调auth-service）、GET /api/patient/info、POST /api/patient/register。Outbox/Inbox/Flyway/health/Knife4j。
预期文件路径：`backend-services/patient-service/`

选择理由：患者预问诊和分诊是门诊流程起点，挂号依赖分诊结果。依赖R4 auth-service和R6 catalog-service（科室/医生查询）。

上下文：预问诊状态CREATED/COLLECTING/AI_CHAT_RUNNING/TRIAGE_READY/TRIAGE_RUNNING/TRIAGE_COMPLETED/DEGRADED_COMPLETED/BOUND_REGISTRATION/BOUND_VISIT/CLOSED。兼容入口与正式接口DTO同构。

---

## R8 NEW registration-service 骨架 + 挂号 + 候诊

任务：创建registration-service（8104），实现挂号、退号、候诊、叫号、过号、重叫。挂号后同步调用billing-service创建收费单。支付成功后创建候诊票、发布RegistrationPaidEvent。含兼容入口POST /api/registration/create等。
预期文件路径：`backend-services/registration-service/`

选择理由：挂号是门诊主流程关键节点，连接预问诊、收费、候诊和VisitCase。依赖R5 api-gateway路由、R7 patient-service（预问诊绑定）。

上下文：挂号Saga：同步创建收费单为默认路径。RegistrationPaidEvent触发outpatient-service创建VisitCase。

---

## R9 NEW billing-service 骨架 + 收费支付

任务：创建billing-service（8109），实现收费单、模拟支付、退款、发票、日结。是支付/退款事实唯一来源。含ChargeBill/ChargeItem/PaymentRecord/RefundRecord/InvoiceRecord/SettlementRecord。第一阶段先完成收费单创建+模拟支付+PaymentSucceededEvent，退款/发票/日结第三阶段补齐。
预期文件路径：`backend-services/billing-service/`

选择理由：收费支付驱动后续医技/处置/处方任务创建，必须与挂号联调。依赖R4 auth-service（service token校验）。

上下文：billing-service接收各服务收费创建请求，发布PaymentSucceededEvent。支付事实区分REGISTRATION/EXAMINATION/LAB_TEST/TREATMENT/PRESCRIPTION。

---

## R10 NEW notification-service 骨架 + WebSocket通知基础

任务：创建notification-service（8113），实现通知落表、已读、游标补拉、topic分发。/ws/notifications经api-gateway代理。实现NotificationRequestedEvent消费、通知落表和WebSocket推送。第一阶段先完成基础通知+WebSocket通道。
预期文件路径：`backend-services/notification-service/`

选择理由：P0验收要求两条WebSocket通道（/ws/notifications和/ws/session-control）可用。依赖R5 api-gateway代理配置。

上下文：通知来源XOR校验。AI高风险通知只由ai-service派生。PermissionChangedEvent走/ws/session-control不走通知表。

---

## R11 NEW outpatient-service 骨架 + VisitCase + 初诊 + 诊断

任务：创建outpatient-service（8105），实现VisitCase创建（消费RegistrationPaidEvent）、初诊记录、诊断记录、AI诊断建议草稿、AI医嘱建议草稿。MedicalOrderConfirmedEvent发布。VisitOverview读模型。
预期文件路径：`backend-services/outpatient-service/`

选择理由：outpatient-service是门诊医嘱事实源，检查/检验/处置订单归属此服务。依赖R8 registration-service（RegistrationPaidEvent）和R9 billing-service（收费查询）。

上下文：VisitCase是门诊主索引。AI建议不直接发布MedicalOrderConfirmedEvent，医生确认后才发布。

---

## R12 NEW medical-tech-service 骨架 + 检查检验执行

任务：创建medical-tech-service（8106），实现检查/检验执行任务、最终结果、AI初步报告复核。消费PaymentSucceededEvent创建任务，消费MedicalTechTaskCompletedEvent。P0覆盖检查+检验各至少一个。
预期文件路径：`backend-services/medical-tech-service/`

选择理由：P0要求医生确认一个检查或检验医嘱并完成医技任务。依赖R11 outpatient-service（MedicalOrderConfirmedEvent）和R9 billing-service（PaymentSucceededEvent）。

上下文：检查与检验区分：检查不取样（CT/影像），检验需取样（验血）。AI初步报告不改变任务执行状态。

---

## R13 NEW treatment-service 骨架 + 处置执行

任务：创建treatment-service（8107），实现处置执行任务、执行记录。消费PaymentSucceededEvent创建任务。P0执行路径accept->start->complete，完成后发布TreatmentCompletedEvent。
预期文件路径：`backend-services/treatment-service/`

选择理由：P0要求医生确认一个处置医嘱并完成处置任务。依赖R11 outpatient-service和R9 billing-service。

上下文：处置订单事实源属于outpatient-service，处置项目基础资料属于catalog-service。

---

## R14 NEW prescription-service 骨架 + 处方 + AI审核

任务：创建prescription-service（8108），实现处方草稿、AI审核记录、处方确认、撤回、支付读模型。处方确认前必须有匹配版本的PrescriptionAiReviewRecord(reviewStatus=READY_FOR_CONFIRM)。含兼容入口POST /api/prescription/create、POST /api/prescription/check。
预期文件路径：`backend-services/prescription-service/`

选择理由：P0要求AI审核+处方确认。处方支付后发布PrescriptionPaidEvent驱动药房。依赖R11 outpatient-service（诊断）和R9 billing-service。

上下文：处方模板归属catalog-service。PrescriptionPaidEvent是药房创建待发药唯一入口。

---

## R15 NEW pharmacy-service 骨架 + 发药

任务：创建pharmacy-service（8110），实现待发药队列、配药、发药。只消费PrescriptionPaidEvent创建待发药记录，发布DispenseCompletedEvent。
预期文件路径：`backend-services/pharmacy-service/`

选择理由：P0要求处方支付后经PrescriptionPaidEvent创建药房待发药并完成发药。依赖R14 prescription-service。

上下文：药房不直接消费PaymentSucceededEvent(PRESCRIPTION)建单，只消费PrescriptionPaidEvent。

---

## R16 NEW medical-record-service 骨架 + 病历 + 病案归档

任务：创建medical-record-service（8111），实现AI病历草稿、正式病历、病案完整性检查、归档。含兼容入口POST /api/medical-record/generate、save、list、detail。AI流式final写回草稿，医生确认后保存正式病历。
预期文件路径：`backend-services/medical-record-service/`

选择理由：P0要求AI病历流式final写回草稿+医生保存正式病历+病案归档+CaseArchivedEvent。依赖R11 outpatient-service、R14 prescription-service、R15 pharmacy-service（病案blocking检查）。

上下文：病案归档blocking条件：未支付/退款中/结果未完成/未发药/病历未确认。warning条件：通知失败/AI降级/RAG未命中。

---

## R17 NEW ai-service 骨架 + Spring AI + RAG + 流式

任务：创建ai-service（8112），实现Spring AI封装、Prompt模板、RAG、Embedding、VectorStore、AI记录、流式会话、mock和降级。场景覆盖TRIAGE/PRE_CONSULTATION_CHAT/DIAGNOSTIC_ASSIST/ORDER_SUGGESTION/PRESCRIPTION_REVIEW/MEDICAL_RECORD_DRAFT等。
预期文件路径：`backend-services/ai-service/`

选择理由：所有AI能力经ai-service统一封装，业务服务通过场景API调用。第一阶段先实现mock+基础流式，后续阶段补齐RAG和真实模型。
上下文：业务服务不得直接依赖ChatClient/ChatModel/EmbeddingModel/VectorStore。

---

## R18 NEW ops-service 骨架

任务：创建ops-service（8114），聚合各服务Outbox/Inbox、死信、重放和跳过运维入口。不拥有业务事实，通过service token和内网运维端点聚合访问。
预期文件路径：`backend-services/ops-service/`

选择理由：运维能力是完整交付必做。依赖所有业务服务的Outbox/Inbox端点。

---

## R19 NEW 退款、退药、发票、日结补齐

任务：在billing-service补齐退款、发票、日结；在pharmacy-service补齐退药；在treatment-service补齐执行记录更正和人工处理闭合。覆盖RefundSucceededEvent/RefundRejectedEvent/RefundManuallyClosedEvent/PharmacyReturnRequestedEvent/PharmacyReturnCompletedEvent等完整事件链。
预期文件路径：`backend-services/billing-service/`、`pharmacy-service/`、`treatment-service/`补齐

选择理由：第三阶段能力。退款和退药是完整交付必做。

---

## R20 NEW 影像AI、医技AI报告、AI排班补齐

任务：在ai-service和medical-tech-service补齐EXAMINATION_REPORT_ASSIST/LAB_REPORT_ASSIST/IMAGE_ANALYSIS场景；在catalog-service补齐AI排班草案生成和应用。
预期文件路径：`backend-services/ai-service/`、`medical-tech-service/`、`catalog-service/`补齐

选择理由：第三阶段能力。影像AI分析和AI排班是完整交付必做。

---

## R21 NEW Prompt/RAG知识库完整交付

任务：在ai-service补齐KnowledgeDocument/KnowledgeChunk/EmbeddingJob/VectorIndexMetadata管理，支持导入、查询、启停和版本。P0可用mock索引，最终交付使用Redis VectorStore。
预期文件路径：`backend-services/ai-service/`补齐

选择理由：第三阶段能力。RAG是完整交付必做。

---

## R22 NEW 完整前端页面

任务：完成Vue 3前端全部角色工作台页面：患者端、医生端、医技端、处置端、药房端、收费员端、管理端。Pinia stores、路由、API client、SSE重连、WebSocket补拉、AI流式展示。
预期文件路径：`frontend/`

选择理由：第三阶段完成全部前端页面。前后端联调依赖所有后端服务API就绪。

---

## R23 NEW 自动化验收 + 演示脚本 + 部署文档 + 答辩材料

任务：补齐P0和完整验收E2E脚本、Docker Compose部署、数据库设计文档、答辩材料、异常场景截图。
预期文件路径：`docs/`、`docker-compose.yml`、`scripts/`

选择理由：第四阶段交付物。依赖所有功能完成。

---

### 阶段里程碑映射

| 阶段 | 任务 | 核心交付 |
|---|---|---|
| 第一阶段 | R1-R10 | 所有服务独立启动、schema、health、Knife4j、WebFlux网关route、service token、Outbox/Inbox基础表；完成认证、患者、预问诊、挂号、收费、候诊、VisitCase、通知基础和两条WebSocket通道 |
| 第二阶段 | R11-R17 | 完成P0医疗闭环：医技、处置、处方AI审核、药房、AI病历、正式病历和病案归档 |
| 第三阶段 | R18-R22 | 完成退款、退药、发票、日结、影像AI、医技AI报告、AI排班、Prompt/RAG、ops死信治理和完整前端页面 |
| 第四阶段 | R23 | 补齐自动化验收、演示脚本、部署文档、数据库设计文档、答辩材料和异常场景截图 |
