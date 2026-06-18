# R2: 患者、目录、挂号、收费、门诊主链路，以及患者登录兼容入口

审查时间：2026-06-18 01:14 UTC

### 审查范围

- `backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/**`
- `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/**`
- `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/**`
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/**`
- `backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/**`
- `backend-services/*-service/src/main/resources/db/migration/**`
- `backend-services/*-service/src/test/java/**`
- `scripts/p0_acceptance.sh`
- 设计依据：`docs/2_design.md`

### 发现

#### [严重] 支付成功后的挂号到就诊主索引事件链路未实际接通

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java:82`、`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/controller/InternalRegistrationController.java:28`、`backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/controller/InternalOutpatientController.java:28`
- **描述**：`pay` 只把 `PaymentSucceededEvent` 写入 billing outbox，`registration-service` 和 `outpatient-service` 虽然有内部 apply 端点，但本轮范围内未看到 outbox publisher、HTTP poller、RabbitMQ consumer 或任何调用方把 `PaymentSucceededEvent(REGISTRATION)` 投递到 `/api/internal/registration/payments/succeeded`，也未看到把 `RegistrationPaidEvent` 投递到 `/api/internal/outpatient/registration-paid-events`。因此设计要求的 `PaymentSucceededEvent -> RegistrationPaidEvent -> VisitCaseCreatedEvent` 唯一路径在实际运行中会停在收费服务，P0 脚本支付后读取 `queueTicketId` 和 `visitCaseId` 依赖的状态不会自然产生。
- **建议**：补齐事件投递/消费闭环：billing outbox 发布 `PaymentSucceededEvent(REGISTRATION)`，registration 以 Inbox 幂等消费并创建候诊票、发布 `RegistrationPaidEvent`，outpatient 以 Inbox 幂等消费并创建 `VisitCase`。消费者应以 `eventId + handler` 去重，并以业务键兜底防重复。

#### [严重] `VisitCaseCreatedEvent` 缺失，患者授权和通知读模型无法按设计推进

- **位置**：`backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/application/OutpatientApplicationService.java:152`
- **描述**：`createVisitCase` 保存 `VisitCase` 后直接返回，未发布 `VisitCaseCreatedEvent`。设计要求 outpatient 只消费 `RegistrationPaidEvent` 创建 `VisitCase`，创建成功后发布 `VisitCaseCreatedEvent`，供 patient-service 绑定 `visitCaseId`、开放医生摘要授权并驱动通知/病案读模型。当前实现会导致就诊主索引虽可能存在，但下游授权和事件断言全部缺失。
- **建议**：在 `createVisitCase` 的同一事务内写 `VisitCaseCreatedEvent` outbox，payload 至少包含 `visitCaseId`、`registrationId`、`patientId`、医生/科室快照、`chargeBillId` 和来源 `RegistrationPaidEvent.eventId`；补充重复事件和已存在 `VisitCase` 的测试。

#### [严重] 收费服务公开业务接口完全未鉴权，且按客户端传入 `patientId` 查询

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java:20`、`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java:39`
- **描述**：billing 安全配置对 `/api/billing/**` 使用 `anyRequest().permitAll()`，controller 又暴露 `GET /charge-bills?patientId=...`、`GET /charge-bills/{id}`、`POST /charge-bills/{id}/pay`、退款、开票、日结等接口而不读取当前 JWT。任何未登录请求都可以枚举患者账单、支付或发起退款/发票动作，违反“患者只能访问本人数据，收费员按角色访问工作台”的设计要求。
- **建议**：为 billing 加入 JWT filter 和方法级授权。患者端列表必须从 JWT patientId 派生，支付前校验账单归属；收费员/管理员接口按角色和权限点授权；内部接口继续只接受 service token。

#### [严重] 挂号创建信任前端传入排班、医生和金额，未校验 catalog 号源

- **位置**：`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/application/RegistrationApplicationService.java:51`
- **描述**：创建挂号时直接把请求中的 `departmentId`、`doctorProfileId`、`doctorStaffId`、`doctorName`、`appointmentDate`、`timeSlot` 和 `registrationFee` 写入挂号并用于创建收费单，没有同步查询 `catalog-service` 的正式排班、剩余号源、医生可挂号状态和挂号费快照。患者可伪造医生、日期或 0 元挂号，且不会扣减/锁定号源，破坏目录事实源和收费金额一致性。
- **建议**：registration-service 应以 `scheduleId` 调用 catalog 内部排班快照/预占接口，服务端生成医生、科室、日期、时段和费用快照；失败时拒绝创建或进入明确补偿状态。DTO 里的兼容字段只能做旧字段映射，不能作为领域事实。

#### [严重] 门诊详情和医嘱写接口缺少患者/医生归属校验

- **位置**：`backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/controller/OutpatientController.java:38`、`backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/application/OutpatientApplicationService.java:93`
- **描述**：`getVisitCase`、`getByRegistration` 不接收 `CurrentUser`，`saveInitial`、`createAiSuggestionDraft` 也不校验操作者；`saveDiagnosis` 和 `confirmMedicalOrder` 只记录 staffId，不验证该医生是否为本次接诊医生、授权科室或被转诊授权。任意已登录用户只要猜到 `visitCaseId`/`registrationId` 就能读取或修改门诊资料、确认医嘱并触发收费事件。
- **建议**：所有门诊读写入口都传入 `CurrentUserInfo` 并在 application service 校验：患者只能读本人概要，医生只能操作本人接诊或授权范围内的 `VisitCase`，医嘱确认还应要求当前 `VisitCase` 已由该医生接诊且状态允许。

#### [严重] 候诊队列操作缺少医生角色和归属校验

- **位置**：`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/controller/QueueController.java:33`、`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/application/RegistrationApplicationService.java:145`
- **描述**：叫号、过号、重叫、接诊、完成队列接口均不接收 `CurrentUser`，service 只按 `doctorProfileId` 或 `ticketId` 改状态。任意已认证用户，包括普通患者，可调用医生队列接口推进他人候诊状态并发布 `QueueChangedEvent`。
- **建议**：队列操作必须要求医生/护士/管理员角色，并校验 JWT 中 `profileId` 或授权科室与队列医生/科室匹配；患者端只能查询本人票据状态。状态推进接口同时应要求 `Idempotency-Key` 并返回重复请求的原结果。

#### [一般] `WAIT_PAY_BILL_PENDING` 只设置状态，没有补偿任务和重试入口

- **位置**：`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/application/RegistrationApplicationService.java:66`、`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/infrastructure/billing/BillingServiceClient.java:43`
- **描述**：billing 同步建单失败时 client 返回 `BILL_PENDING`，挂号保留 `WAIT_PAY_BILL_PENDING`，但 registration-service 中没有后台任务、补偿 API 或按 `registrationId` 重放同一建单命令的实现。该状态会永久阻塞支付入口，也无法满足设计要求的“后台补偿任务按同一同步命令和同一幂等键重试”。
- **建议**：持久化挂号建单补偿上下文和同一幂等键，增加定时补偿或运维重试接口；成功后回填 `chargeBillId`、推进 `WAITING_PAYMENT`，并保证重复补偿不会重复建单。

#### [一般] 主链路创建/支付/队列/医嘱接口没有实现请求幂等

- **位置**：`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/controller/RegistrationController.java:30`、`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java:82`、`backend-services/registration-service/src/main/resources/db/migration/V1_0_0__registration_schema.sql:111`
- **描述**：controller 未读取 `Idempotency-Key`，service 也没有使用 `idempotency_record` 保存请求哈希和响应快照。重复 `POST /api/registrations` 会创建多个挂号；重复支付不是返回原结果，而是在账单已支付后抛状态冲突；队列和医嘱确认也会重复推进或重复建单。registration 的 `idempotency_record` 表甚至没有唯一约束。
- **建议**：按业务对象、动作类型和幂等号建立唯一约束并保存响应快照；重复请求返回原结果。为 `registration:create`、`billing:pay`、`queue:*`、`medical-order:confirm` 增加单元测试和并发/重复请求测试。

#### [一般] 退号未按未支付收费单唯一取消路径处理

- **位置**：`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/application/RegistrationApplicationService.java:89`
- **描述**：`cancel` 无论是否已有未支付 `ChargeBill`，都会直接把挂号置为 `CANCELLED` 并发布 `RegistrationCancelledEvent`，没有先以 service token 调用 billing 取消未支付收费单，也没有在失败时保持原状态并返回可重试动作。这会留下孤立未支付账单，并违反设计中“同步取消收费单成功后再发布挂号取消事实”的唯一默认路径。
- **建议**：按 `chargeBillId` 和支付状态分支：无账单走本地取消；有未支付账单先调用 billing 取消命令并等待成功；失败时记录 `BILL_CANCEL_FAILED_RETRYABLE`，不发布取消事件；已支付挂号走退款/人工处理流程。

#### [一般] P0 验收脚本没有断言 R2 关键事件和 Outbox/Inbox 消费结果

- **位置**：`scripts/p0_acceptance.sh:105`、`scripts/p0_acceptance.sh:240`
- **描述**：脚本主要校验 HTTP 2xx 和 `code=SUCCESS`，从支付到接诊/医嘱确认只捕获业务 id，没有查询或断言 `RegistrationCreatedEvent`、`ChargeBillCreatedEvent`、`PaymentSucceededEvent`、`RegistrationPaidEvent`、`VisitCaseCreatedEvent`、`QueueChangedEvent`、`MedicalOrderConfirmedEvent` 的 outbox/inbox 状态、消费者处理结果和幂等重放行为。设计明确要求 P0 事件必须被脚本断言；当前脚本即使事件仅停留在 NEW outbox 或完全缺失，也无法给出精确失败原因。
- **建议**：在每个关键动作后通过 ops 或服务内部运维接口断言事件存在、payload 业务键正确、状态已投递/消费成功；增加支付重复请求、越权账单访问、队列越权、缺少 `Idempotency-Key` 等负例。

### 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 6 |
| 一般 | 4 |
| 轻微 | 0 |

### 总评

患者兼容登录和 `/api/patient/info` 的基础路径基本按设计落在 patient BFF 并调用 auth-service，但 R2 主链路还没有达到可验收状态。核心风险集中在三个方面：事件链路只写 outbox 未实际投递消费，导致支付后候诊和就诊主索引不能自然生成；收费、队列、门诊存在明显越权面；挂号与支付等关键写接口缺少幂等和补偿。建议优先修复上述严重问题，再补齐 P0 脚本对事件、幂等和越权负例的真实断言。
