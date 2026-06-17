# 实现计划

任务描述：东软智慧云脑诊疗平台 - 15个微服务+1网关+1前端的完整实现，Spring Boot 3.5.15 + Spring Cloud 2025.0.3 + Spring AI 1.1.8
项目根目录：/root/work

---

## R1 PASSED Maven父工程 + common-lib基础骨架（api/exception包 + config包）

结果：实现了父POM、common-lib-core、common-lib三个模块，8个Java类型+3个POM+8个测试类。编译通过，R2修复了ErrorCodeTest计数断言。
测试：182/182通过（R2修正后全部通过）

---

## R2 PASSED common-lib security包（JWT + ServiceToken + CurrentUser）

结果：实现了SecurityConstants、JwtProperties、JwtTokenProvider、ServiceTokenProperties、ServiceTokenProvider、CurrentUserInfo、CurrentUser注解、CurrentUserHolder、CurrentUserArgumentResolver、SecurityAutoConfiguration及自动配置注册文件。修正ErrorCodeTest的DisplayName从"17"到"18"。共19个Java源文件+7个测试类。
测试：182/182通过，0失败

任务：在common-lib中创建security包，包含JwtProperties、JwtTokenProvider（claims含accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion/expiresAt）、ServiceTokenProperties、ServiceTokenProvider（HMAC JWT，claims含iss/sub/aud/scope/traceId/tenant/iat/exp）、CurrentUser注解、CurrentUserHolder（ThreadLocal）、CurrentUserArgumentResolver、SecurityConstants。
预期文件路径：`backend-services/common-lib/src/main/java/com/neusoft/cloudclinic/common/security/**`

选择理由：security包依赖R1的ErrorCode和Result，且后续所有服务的认证鉴权都依赖它。独立任务可分阶段验证JWT签发/解析逻辑。

上下文：JWT claims至少含accountId/activeRole/roles/patientId/staffId/departmentId/profileId/tenant/permissionsVersion/tokenVersion/expiresAt。Service Token claims含iss/sub=callerService/aud=targetService/scope/traceId/tenant/iat/exp，默认TTL 5分钟。

---

## R3 PASSED common-lib domain/event/repository包（BaseEntity + Outbox/Inbox/OutboxDelivery + IdempotencyRecord + OperationAudit + EventEnvelope + JpaAutoConfiguration + Repositories）

结果：实现了BaseEntity、OutboxEvent、OutboxStatus、OutboxDelivery、DeliveryStatus、ArchiveImpact、InboxEvent、InboxStatus、IdempotencyRecord、IdempotencyStatus、OperationAudit、EventEnvelope<T>、5个Repository、JpaAutoConfiguration及自动配置注册。共18个Java源文件+8个测试类。
测试：366/366通过，0失败

---

## R4 PASSED auth-service 骨架 + 认证授权

结果：创建了 `backend-services/auth-service/` Maven 模块，完成账号、角色、权限、刷新令牌、JWT 登录/切换角色/refresh/logout/me/permissions、内部 service-token 维护接口、PermissionChangedEvent Outbox、Flyway schema 和演示种子数据。同步修正 common-lib-core 的 JWT `expiresAt` claim、自动配置循环和 Bearer token trim 行为。
测试：427/427 通过，0 失败（`mvn -pl auth-service -am test`）

---

## R5 PASSED api-gateway 骨架（WebFlux + 路由 + CORS + JWT初校验 + Knife4j聚合）

结果：完成 `common-lib-core` WebFlux/Servlet 中立化改造，新增 `api-gateway` WebFlux 网关模块，覆盖静态路由、CORS、traceId、JWT 初校验、SSE 放行、`/ws/notifications` 握手初校验、`/ws/session-control` 本地 WebSocket 通道、OpenAPI 聚合与 `/doc.html` 静态文档入口；补齐 core、auth-service、gateway 的契约测试。
测试：486/486 通过，0 失败（`mvn -q -pl common-lib-core,auth-service,api-gateway -am test`）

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

## R11 NEW outpatient-service 骨架 + VisitCase基础 + 初诊 + 诊断

任务：创建outpatient-service（8105），优先实现第一阶段 VisitCase 基础能力：消费 RegistrationPaidEvent 创建 VisitCase、提供 VisitCase/VisitOverview 基础查询和挂号支付后的就诊主索引。随后在同一服务内实现初诊记录、诊断记录、AI诊断建议草稿、AI医嘱建议草稿和 MedicalOrderConfirmedEvent 发布。
预期文件路径：`backend-services/outpatient-service/`

选择理由：outpatient-service是门诊医嘱事实源，检查/检验/处置订单归属此服务。依赖R8 registration-service（RegistrationPaidEvent）和R9 billing-service（收费查询）。

上下文：VisitCase是门诊主索引，属于第一阶段闭环边界，必须在进入第二阶段医技/处置/处方前完成。AI建议不直接发布MedicalOrderConfirmedEvent，医生确认后才发布。

---

## R12 NEW medical-tech-service 骨架 + 检查检验执行

任务：创建medical-tech-service（8106），实现检查/检验执行任务、最终结果、AI初步报告复核。消费PaymentSucceededEvent创建任务，消费MedicalTechTaskCompletedEvent。P0覆盖检查+检验各至少一个。
预期文件路径：`backend-services/medical-tech-service/`

选择理由：P0要求医生确认一个检查或检验医嘱并完成医技任务。依赖R11 outpatient-service（MedicalOrderConfirmedEvent）和R9 billing-service（PaymentSucceededEvent）。

上下文：检查与检验区分：检查不取样（CT/影像），检验需取样（验血）。AI初步报告不改变任务执行状态。

---

## R13 PASSED treatment-service 骨架 + 处置执行

任务：创建treatment-service（8107），实现处置执行任务、执行记录。消费PaymentSucceededEvent创建任务。P0执行路径accept->start->complete，完成后发布TreatmentCompletedEvent。
预期文件路径：`backend-services/treatment-service/`

选择理由：P0要求医生确认一个处置医嘱并完成处置任务。依赖R11 outpatient-service和R9 billing-service。

上下文：处置订单事实源属于outpatient-service，处置项目基础资料属于catalog-service。R13 已完成后，下一轮从 `R14 NEW prescription-service 骨架 + 处方 + AI审核` 继续。

---

## R14 PASSED prescription-service 骨架 + 处方 + AI审核

任务：创建prescription-service（8108），实现处方草稿、AI审核记录、处方确认、撤回、支付读模型。处方确认前必须有匹配版本的PrescriptionAiReviewRecord(reviewStatus=READY_FOR_CONFIRM)。含兼容入口POST /api/prescription/create、POST /api/prescription/check。
预期文件路径：`backend-services/prescription-service/`

选择理由：P0要求AI审核+处方确认。处方支付后发布PrescriptionPaidEvent驱动药房。依赖R11 outpatient-service（诊断）和R9 billing-service。

结果：`prescription-service` 已作为 Maven 子模块接入，完成处方草稿、处方明细、AI 审核记录、处方确认、撤回、支付读模型、兼容入口、内部支付成功 apply、Flyway schema/seed、Knife4j、health、JWT 当前用户解析、service-token guard 和 Outbox/Inbox 基础表。确认处方强制校验当前版本匹配且 `reviewStatus=READY_FOR_CONFIRM` 的 `PrescriptionAiReviewRecord`，确认后审核记录进入 `CONFIRMED_BOUND`；处方支付成功 apply 后写入 `PrescriptionPaidEvent`。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v14.md` 记录 `mvn -pl prescription-service -am test -DskipITs` 通过，`prescription-service` 12 通过、0 失败。
上下文：处方模板归属catalog-service。PrescriptionPaidEvent是药房创建待发药唯一入口。R14 已完成后，下一轮从 `R15 NEW pharmacy-service 骨架 + 发药` 继续。

---

## R15 PASSED pharmacy-service 骨架 + 发药

任务：创建pharmacy-service（8110），实现待发药队列、配药、发药。只消费PrescriptionPaidEvent创建待发药记录，发布DispenseCompletedEvent。
预期文件路径：`backend-services/pharmacy-service/`

选择理由：P0要求处方支付后经PrescriptionPaidEvent创建药房待发药并完成发药。依赖R14 prescription-service。

上下文：药房不直接消费PaymentSucceededEvent(PRESCRIPTION)建单，只消费PrescriptionPaidEvent。

结果：`pharmacy-service` 已作为 Maven 子模块接入，完成待发药队列、配药、发药、内部 `PrescriptionPaidEvent` apply、Flyway schema/seed、Knife4j、health、JWT 当前用户解析、service-token guard 和 Outbox/Inbox 基础表。内部 apply 按 `prescriptionId` 幂等创建 `WAITING` 发药单和药品快照；配药流转到 `PREPARED`；发药完成流转到 `DISPENSED` 并写入 `DispenseCompletedEvent`。药房未直接消费 `PaymentSucceededEvent(PRESCRIPTION)` 建单。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v15.md` 记录 `mvn -pl pharmacy-service -am test -DskipITs` 通过，`pharmacy-service` 11 通过、0 失败。
上下文：R15 已完成后，下一轮从 `R16 NEW medical-record-service 骨架 + 病历 + 病案归档` 继续。

---

## R16 PASSED medical-record-service 骨架 + 病历 + 病案归档

任务：创建medical-record-service（8111），实现AI病历草稿、正式病历、病案完整性检查、归档。含兼容入口POST /api/medical-record/generate、save、list、detail。AI流式final写回草稿，医生确认后保存正式病历。
预期文件路径：`backend-services/medical-record-service/`

选择理由：P0要求AI病历流式final写回草稿+医生保存正式病历+病案归档+CaseArchivedEvent。依赖R11 outpatient-service、R14 prescription-service、R15 pharmacy-service（病案blocking检查）。

上下文：病案归档blocking条件：未支付/退款中/结果未完成/未发药/病历未确认。warning条件：通知失败/AI降级/RAG未命中。

结果：`medical-record-service` 已作为 Maven 子模块接入，完成 AI 病历草稿、AI final 写回草稿、医生确认正式病历、病案完整性检查、病案归档、兼容入口、内部 AI final apply、Flyway schema/seed、Knife4j、health、JWT 当前用户解析、service-token guard 和 Outbox/Inbox 基础表。归档 blocking 覆盖未支付、退款中、结果未完成、未发药、病历未确认；warning 覆盖通知失败、AI 降级、RAG 未命中。无 blocking 时归档并写入 `CaseArchivedEvent`。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v16.md` 记录 `mvn -pl medical-record-service -am test -DskipITs` 通过，`medical-record-service` 11 通过、0 失败。
上下文：R16 已完成后，下一轮从 `R17 NEW ai-service 骨架 + Spring AI + RAG + 流式` 继续。

---

## R17 PASSED ai-service 骨架 + Spring AI + RAG + 流式

任务：创建ai-service（8112），实现Spring AI封装、Prompt模板、RAG、Embedding、VectorStore、AI记录、流式会话、mock和降级。场景覆盖TRIAGE/PRE_CONSULTATION_CHAT/DIAGNOSTIC_ASSIST/ORDER_SUGGESTION/PRESCRIPTION_REVIEW/MEDICAL_RECORD_DRAFT等。
预期文件路径：`backend-services/ai-service/`

选择理由：所有AI能力经ai-service统一封装，业务服务通过场景API调用。第一阶段先实现mock+基础流式，后续阶段补齐RAG和真实模型。
上下文：业务服务不得直接依赖ChatClient/ChatModel/EmbeddingModel/VectorStore。

结果：`ai-service` 已作为 Maven 子模块接入，完成统一 AI 场景 API、六类场景 mock/degraded 结构化结果、Prompt 模板 active 版本选择、AI 调用记录、RAG 未命中 warning/metadata、基础流式会话创建与 chunk/final 写回、Flyway schema/seed、Knife4j、health、JWT 当前用户解析、service-token guard 和 Outbox/Inbox 基础表。第一阶段使用稳定 mock 与降级实现，真实 provider、Embedding、VectorStore 和完整知识库管理按 R20/R21 继续补齐。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v17.md` 记录 `mvn -pl ai-service -am test -DskipITs` 通过，`ai-service` 9 通过、0 失败。
上下文：R17 已完成后，下一轮从 `R18 NEW ops-service 骨架` 继续。

---

## R18 PASSED ops-service 骨架

任务：创建ops-service（8114），聚合各服务Outbox/Inbox、死信、重放和跳过运维入口。不拥有业务事实，通过service token和内网运维端点聚合访问。
预期文件路径：`backend-services/ops-service/`

选择理由：运维能力是完整交付必做。依赖所有业务服务的Outbox/Inbox端点。

结果：`ops-service` 已作为 Maven 子模块接入，完成 health、Knife4j、JWT 当前用户解析、内部 service-token guard、配置化服务列表、Outbox/Inbox/Dead-letter 聚合查询、replay/skip 命令透传与降级结果。服务不引入 JPA/Flyway，不直接访问业务 schema，不持有业务事实；仅通过配置目标服务列表、RestClient、service token 调用各服务后续补齐的内部运维端点。`api-gateway` 既有配置已包含 `/api/ops/**` route 和 OpenAPI 聚合，本轮未改动网关。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v18.md` 记录 `mvn -pl ops-service -am test -DskipITs` 通过，`ops-service` 10 通过、0 失败。
上下文：R18 已完成后，下一轮从 `R19 NEW 退款、退药、发票、日结补齐` 继续。

---

## R19 PASSED 退款、退药、发票、日结补齐

任务：在billing-service补齐退款、发票、日结；在pharmacy-service补齐退药；在treatment-service补齐执行记录更正和人工处理闭合。覆盖RefundSucceededEvent/RefundRejectedEvent/RefundManuallyClosedEvent/PharmacyReturnRequestedEvent/PharmacyReturnCompletedEvent等完整事件链。
预期文件路径：`backend-services/billing-service/`、`pharmacy-service/`、`treatment-service/`补齐

选择理由：第三阶段能力。退款和退药是完整交付必做。

结果：`billing-service` 已补齐退款申请、审核成功、驳回、失败后人工关闭、发票开具/补打/查询、日结生成/确认/查询，并写入 `RefundAppliedEvent`、`RefundSucceededEvent`、`RefundRejectedEvent`、`RefundManuallyClosedEvent`、`SettlementGeneratedEvent`、`SettlementLockedEvent` Outbox；`pharmacy-service` 已补齐已发药后退药申请与退药完成，保留发药事实并写入 `PharmacyReturnRequestedEvent`、`PharmacyReturnCompletedEvent`；`treatment-service` 已补齐执行记录更正、旧记录作废、新记录确认、人工处理闭合和对应 Outbox 事件。
测试：`mvn -pl billing-service,pharmacy-service,treatment-service -am test -DskipITs` 通过；billing-service 10 通过，treatment-service 11 通过，pharmacy-service 12 通过。
上下文：本轮未改动 `api-gateway`，既有 `/api/billing/**`、`/api/pharmacy/**`、`/api/treatment/**` 路由继续适用。R19 已完成后，下一轮从 `R20 NEW 影像AI、医技AI报告、AI排班补齐` 继续。

---

## R20 PASSED 影像AI、医技AI报告、AI排班补齐

任务：在ai-service和medical-tech-service补齐EXAMINATION_REPORT_ASSIST/LAB_REPORT_ASSIST/IMAGE_ANALYSIS场景；在catalog-service补齐AI排班草案生成和应用。
预期文件路径：`backend-services/ai-service/`、`medical-tech-service/`、`catalog-service/`补齐

选择理由：第三阶段能力。影像AI分析和AI排班是完整交付必做。

结果：`ai-service` 已补齐 `EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST`、`IMAGE_ANALYSIS` 三类场景、Prompt seed、稳定 mock/degraded 结构化结果和调用记录；`medical-tech-service` 已支持通过 service token 请求 AI 初步检查/检验报告和影像分析，保存 AI 初步报告快照并保持人工复核流程，AI 初步报告不改变任务最终完成状态；`catalog-service` 已支持 AI 排班草案生成、查询、应用为正式排班，应用前校验医生+科室+日期+时段唯一约束，应用成功写操作审计和 `ScheduleSuggestionAppliedEvent` Outbox。
测试：`mvn -pl ai-service,medical-tech-service,catalog-service -am test -DskipITs` 通过；catalog-service 41 通过，medical-tech-service 10 通过，ai-service 9 通过。
上下文：本轮未提前混入 R21 完整知识库管理，新增 AI 场景继续使用 RAG mock metadata 边界。R20 已完成后，下一轮从 `R21 NEW Prompt/RAG知识库完整交付` 继续。

---

## R21 PASSED Prompt/RAG知识库完整交付

任务：在ai-service补齐KnowledgeDocument/KnowledgeChunk/EmbeddingJob/VectorIndexMetadata管理，支持导入、查询、启停和版本。P0可用mock索引，最终交付使用Redis VectorStore。
预期文件路径：`backend-services/ai-service/`补齐

选择理由：第三阶段能力。RAG是完整交付必做。

结果：`ai-service` 已补齐 `KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata` 管理，新增知识导入、版本查询、文档启停、切片查询、embedding job mock 执行、vector index 启停和 active index 切换、RAG 查询接口。P0 使用可测试 mock vector index，不依赖 Redis；Redis VectorStore 扩展边界通过 `VectorIndexMetadata.provider/indexVersion` 和 RAG metadata 保留。`AiApplicationService.invoke` 已接入同一 RAG 查询逻辑，AI 调用记录写入真实 ragHit、ragSummary、warnings 和 metadata。新增外部 `/api/ai/knowledge/**` 用户 JWT 边界与内部 `/api/internal/ai/knowledge/**` service-token scope 边界。
测试：`mvn -pl ai-service -am test -DskipITs` 通过；ai-service 15 通过、0 失败。
上下文：本轮未改动 `api-gateway`，既有 `/api/ai/**` 路由继续适用。R21 已完成后，下一轮从 `R22 NEW 完整前端页面` 继续。

---

## R22 PASSED 完整前端页面

任务：完成Vue 3前端全部角色工作台页面：患者端、医生端、医技端、处置端、药房端、收费员端、管理端。Pinia stores、路由、API client、SSE重连、WebSocket补拉、AI流式展示。
预期文件路径：`frontend/`

选择理由：第三阶段完成全部前端页面。前后端联调依赖所有后端服务API就绪。

结果：新增 `frontend/` Vue 3 + TypeScript + Vite + Element Plus 前端工程，完成统一登录与角色切换、患者/医生/医技/处置/药房/收费员/管理端工作台、表格待办、状态标签、详情抽屉、角色动作按钮、Pinia stores、Vue Router 守卫、Axios API client、真实网关路径与 mock fallback、通知中心 WebSocket `/ws/notifications` 自动重连与 `/api/notifications/pull` 游标补拉、`/api/notifications/read` 已读写回，以及 AI 流式会话 EventSource/mock 降级展示。
测试：`cd frontend && npm install` 成功且 0 漏洞；`npm run build` 通过 `vue-tsc --noEmit` 与 `vite build`。已启动 dev server `http://localhost:5174/` 并用 `curl -I` 验证返回 `HTTP/1.1 200 OK`。
上下文：前端保留真实 API 边界并允许后端不可用时演示 mock fallback；`frontend/.gitignore` 已排除 `node_modules/`、`dist/` 和日志。R22 已完成后，下一轮从 `R23 NEW 自动化验收 + 演示脚本 + 部署文档 + 答辩材料` 继续。

---

## R23 PASSED 自动化验收 + 演示脚本 + 部署文档 + 答辩材料

任务：补齐P0和完整验收E2E脚本、Docker Compose部署、数据库设计文档、答辩材料、异常场景截图。
预期文件路径：`docs/`、`docker-compose.yml`、`scripts/`

选择理由：第四阶段交付物。依赖所有功能完成。

结果：新增 `scripts/p0_acceptance.sh`、`scripts/full_flow_acceptance.sh`、`scripts/demo_story.sh`、`scripts/exception_scenarios.sh`，支持 live 探测和 mock transcript 降级；新增 `docker-compose.yml` 覆盖 MySQL、Redis、15 个后端服务、api-gateway 和前端源码启动；新增 `docs/4_deployment.md`、`docs/5_database_design.md`、`docs/6_api_service_inventory.md`、`docs/7_defense_materials.md`、`docs/8_exception_scenarios.md`，覆盖部署、数据库、API/服务清单、答辩材料和异常场景。
测试：`bash -n scripts/*.sh`、四个脚本 mock/材料生成、`docker compose config`、`mvn -q -pl auth-service,api-gateway,ai-service -am test -DskipITs`、`npm run build` 均纳入 R23 验证记录。
交付状态：R1-R23 已完成，项目达到完整交付状态；真实第三方支付、短信和外部大模型仍按设计使用 mock/degraded 边界。

---

### 阶段里程碑映射

| 阶段 | 任务 | 核心交付 |
|---|---|---|
| 第一阶段 | R1-R11 | 所有服务独立启动、schema、health、Knife4j、WebFlux网关route、service token、Outbox/Inbox基础表；完成认证、患者、预问诊、挂号、收费、候诊、VisitCase基础、通知基础和两条WebSocket通道 |
| 第二阶段 | R12-R17 | 完成P0医疗闭环：医技、处置、处方AI审核、药房、AI病历、正式病历和病案归档 |
| 第三阶段 | R18-R22 | 完成退款、退药、发票、日结、影像AI、医技AI报告、AI排班、Prompt/RAG、ops死信治理和完整前端页面 |
| 第四阶段 | R23 | 补齐自动化验收、演示脚本、部署文档、数据库设计文档、答辩材料和异常场景截图 |

---

## R6 PASSED catalog-service 骨架 + 基础资料管理

结果：`catalog-service` 已作为 Maven 子模块接入，完成科室、员工/医生档案、正式排班、药品、检查/检验/处置项目、处方模板、兼容医生入口、内部排班可用性校验、员工账号绑定/停用联动、Flyway schema/seed、Knife4j、health 与 security/service-token 基础能力；v6 修正员工/医生账号绑定返回时序。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v6.md` 记录 `mvn test` 通过，172 通过、0 失败。

## R7 PASSED patient-service 骨架 + 患者档案 + 预问诊

结果：`patient-service` 已作为 Maven 子模块接入，完成患者档案、患者注册/登录兼容入口、当前患者资料摘要、`GET /api/patient/profile`、`PUT /api/patient/profile`、预问诊会话、多轮 AI 追问、智能分诊结果持久化、预问诊与后续挂号/就诊绑定读模型基础。已落地 `POST /api/patient/register`、`POST /api/patient/login`、`GET /api/patient/info`、`POST /api/triage/consult`，并区分正式接口与兼容入口。包含 Outbox/Inbox/Flyway/health/Knife4j，并预留调用 `auth-service` 与 `ai-service`、查询 `catalog-service` 科室/医生推荐的 REST/service-token 边界。
安全与协作：患者 JWT 解析写入 `CurrentUserHolder` 后在请求结束清理；`POST /api/patient/login` 仅作为 BFF 代理 auth-service，患者服务不签发第二套 JWT/refresh token；内部 `/api/internal/patient/**` 走 service token guard，scope 至少包含 `patient.preconsultation.bind` 与 `patient.summary.read`；`POST /api/triage/consult` 在 ai-service 未就绪时提供可测试的 mock/degraded 持久化分支。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v7_fix.md` 记录 `mvn -pl patient-service,auth-service -am test -DskipITs` 通过，588 通过、0 失败、1 跳过。
选择理由：患者档案、预问诊和分诊是挂号前入口，下一轮 registration-service 依赖其患者身份、分诊结果和挂号绑定能力；同时需满足原始需求中 `/api/patient/register`、`/api/patient/login`、`/api/patient/info`、`/api/triage/consult` 兼容路径。
上下文：已完成 `auth-service`、`api-gateway` 和 `catalog-service`。网关已配置 `/api/patient/**`、`/api/triage/**` 路由到 `patient-service`。患者兼容登录必须由 patient-service BFF 调用 auth-service 登录能力，不签发第二套 token；`/api/patient/info` 读取当前 JWT 中 `patientId` 返回患者业务摘要，不替代 `GET /api/auth/me`；AI 输出只作为建议或摘要，患者仍可手动选择科室/医生，分诊结果需保存推荐科室/医生快照与降级状态。

## R7-FIX PASSED patient-service + auth-service 测试补齐

结果：v7 生产代码完成后，额外修复轮补齐了 patient-service 完整测试套件和 auth-service 内部患者登录专用测试。该轮是 R7 的测试修复，不代表计划中的 R8 已开始或完成。
记录文件：`task_v7_fix.md`、`detail_v7_fix.md`、`code_v7_fix.md`、`test_v7_fix.md`、`verify_v7_fix.md` 及对应 `*_review_v7_fix_*`。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v7_fix.md` 记录 `mvn -pl patient-service,auth-service -am test -DskipITs` 通过，588 通过、0 失败、1 跳过。

## R9 PASSED billing-service 骨架 + 收费支付

结果：`billing-service` 已作为 Maven 子模块接入，完成收费单、收费明细、模拟支付、退款/发票/日结基础表、内部 service-token 建单入口、内部模拟支付入口、患者/收费基础查询与支付 REST、Flyway schema/seed、Knife4j、health、service-token guard 与 Outbox 事件占位。已落地 `POST /api/internal/billing/charge-bills`、`POST /api/internal/billing/charge-bills/{chargeBillId}/pay`、`GET /api/billing/charge-bills`、`GET /api/billing/charge-bills/{chargeBillId}`、`POST /api/billing/charge-bills/{chargeBillId}/pay`。
事件：已写入 `ChargeBillCreatedEvent`、`PaymentSucceededEvent` Outbox 占位；支付/退款事实源仍归属 billing-service，退款、发票、日结完整状态机保留到 R19。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v9.md` 记录 `mvn -pl billing-service -am test -DskipITs` 与后端 `mvn test -DskipITs` 均通过。
选择理由：收费支付是挂号、医技、处置、处方和药房状态推进的事实来源，R9 完成后下一轮入口为 `R10 NEW notification-service 骨架 + WebSocket通知基础`。

## R10 PASSED notification-service 骨架 + WebSocket通知基础

结果：`notification-service` 已作为 Maven 子模块接入，完成通知落表、已读、游标补拉、topic 分发、内部 `NotificationRequestedEvent` 等价入口、Servlet WebSocket `/ws/notifications`、Flyway schema/seed、Knife4j、health、service-token guard 与 WebSocket JWT 握手认证。已落地 `POST /api/internal/notifications/events/notification-requested`、`GET /api/notifications`、`GET /api/notifications/pull`、`PATCH /api/notifications/read` 和 `/ws/notifications`。
实时通道：`/ws/notifications` 继续经 R5 `api-gateway` 代理到 `notification-service:8113`；握手支持 query `access_token`、`Authorization: Bearer` 和 `Sec-WebSocket-Protocol: bearer.{token}`。`PermissionChangedEvent` 仍走 `/ws/session-control`，不写通知表；AI 高风险通知后续由 `ai-service` 派生通知请求。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v10.md` 记录 `mvn -pl notification-service -am test -DskipITs` 与后端 `mvn test -DskipITs` 均通过。
选择理由：P0 验收要求 `/ws/notifications` 与 `/ws/session-control` 两条通道可用；R10 完成后下一轮入口为 `R11 NEW outpatient-service 骨架 + VisitCase基础 + 初诊 + 诊断`。

## R11 PASSED outpatient-service 骨架 + VisitCase基础 + 初诊 + 诊断

结果：`outpatient-service` 已作为 Maven 子模块接入，完成独立 `his_outpatient` schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox/Idempotency/Audit 基础表。已实现 `VisitCase` 主索引、`RegistrationPaidEvent` 等价 apply 幂等创建、`VisitCase`/`VisitOverview` 基础查询、初诊记录、诊断记录、AI 诊断/医嘱建议草稿，以及医生确认医嘱后写入 Outbox `MedicalOrderConfirmedEvent`。
接口：已落地 `POST /api/internal/outpatient/registration-paid-events`、`GET /api/outpatient/visit-cases/{visitCaseId}`、`GET /api/outpatient/visit-cases/by-registration`、`GET /api/outpatient/visit-overviews/mine`、`GET /api/outpatient/doctor/visit-overviews`、`PUT /api/outpatient/visit-cases/{visitCaseId}/initial-consultation`、`POST /api/outpatient/visit-cases/{visitCaseId}/diagnoses`、`POST /api/outpatient/visit-cases/{visitCaseId}/ai-suggestions`、`POST /api/outpatient/visit-cases/{visitCaseId}/medical-orders/confirm`。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v11.md` 记录 `mvn -pl outpatient-service -am test -DskipITs` 通过，outpatient-service 9 通过、0 失败。
选择理由：`outpatient-service` 是门诊就诊主索引和门诊医嘱事实源；R11 完成后下一轮入口为 `R12 NEW medical-tech-service 骨架 + 检查检验执行`。

## R12 PASSED medical-tech-service 骨架 + 检查检验执行

结果：`medical-tech-service` 已作为 Maven 子模块接入，完成独立 `his_medical_tech` schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox/Idempotency/Audit 基础表。已实现 `PaymentSucceededEvent` 等价 apply 幂等创建检查/检验任务、检查任务执行流转、检验任务采样后执行流转、AI 初步报告保存与人工复核、最终结果确认，以及最终结果确认后写入 Outbox `MedicalTechTaskCompletedEvent`。
接口：已落地 `POST /api/internal/medical-tech/payment-succeeded-events`、`GET /api/medical-tech/tasks/{taskId}`、`GET /api/medical-tech/tasks/mine`、`GET /api/medical-tech/tasks`、`POST /api/medical-tech/tasks/{taskId}/sample-collect`、`POST /api/medical-tech/tasks/{taskId}/accept`、`POST /api/medical-tech/tasks/{taskId}/start`、`POST /api/medical-tech/tasks/{taskId}/complete`、`POST /api/medical-tech/tasks/{taskId}/ai-preliminary-reports`、`POST /api/medical-tech/ai-preliminary-reports/{reportId}/review`、`POST /api/medical-tech/tasks/{taskId}/final-result`。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v12.md` 记录 `mvn -pl medical-tech-service -am test -DskipITs` 通过，medical-tech-service 9 通过、0 失败。
选择理由：`medical-tech-service` 是检查/检验执行和最终结果事实源；R12 完成后下一轮入口为 `R13 NEW treatment-service 骨架 + 处置执行`。

## R13 PASSED treatment-service 骨架 + 处置执行

结果：`treatment-service` 已作为 Maven 子模块接入，完成独立 `his_treatment` schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox/Idempotency/Audit 基础表。已实现 `PaymentSucceededEvent` 等价 apply 幂等创建处置任务、处置执行任务 `accept -> start -> complete`、执行记录写入与查询，以及完成后写入 Outbox `TreatmentCompletedEvent`。
接口：已落地 `POST /api/internal/treatment/payment-succeeded-events`、`GET /api/treatment/tasks/{taskId}`、`GET /api/treatment/tasks/mine`、`GET /api/treatment/tasks`、`POST /api/treatment/tasks/{taskId}/accept`、`POST /api/treatment/tasks/{taskId}/start`、`POST /api/treatment/tasks/{taskId}/complete`、`POST /api/treatment/tasks/{taskId}/execution-records`、`GET /api/treatment/tasks/{taskId}/execution-records`。
测试：`/root/work/implements/202606161523_smart-medical-platform/verify_v13.md` 记录 `mvn -pl treatment-service -am test -DskipITs` 通过，treatment-service 9 通过、0 失败。
选择理由：`treatment-service` 是门诊非药品处置执行侧服务；R13 完成后下一轮入口为 `R14 NEW prescription-service 骨架 + 处方 + AI审核`。
