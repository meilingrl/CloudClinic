# OOD 设计质量审查报告（第 9 轮）

## 结论

待审查 OOD 设计已经明确采用微服务作为实际落地架构，并覆盖了 Spring AI、RAG、流式响应、WebSocket、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板和病案归档等本轮新增必做范围。相比前序反馈，文档的服务边界、数据归属、API 网关、服务间鉴权、事件协作、部署联调和多个异常分支均有明显补强。

但从“可直接指导编码实现”的角度看，仍存在若干会影响下游实现一致性的质量问题，主要集中在事件契约自洽性、关键状态口径、查询类 API 覆盖、服务职责与接口归属，以及部分异常闭环的精度不足。

## 发现的问题

### 1. 事件契约约束与关键事件表不一致，容易误导跨服务联调

- 问题描述：文档在事件目录和关键事件表中纳入了大量跨服务事件，例如 `ChargeBillCreatedEvent`、`RefundAppliedEvent`、`TreatmentCancelledEvent`、`TreatmentManualReviewResolvedEvent`、`PrescriptionPaidEvent`、`DispenseCompletedEvent`、`PharmacyReturnRequestedEvent`、`PharmacyReturnCompletedEvent`、`CaseArchivedEvent`、`AiStreamCompletedEvent`、`AiHighRiskDetectedEvent`、`PromptTemplatePublishedEvent`、`KnowledgeIndexReadyEvent`、`ScheduleSuggestionAppliedEvent`、`SettlementGeneratedEvent`、`SettlementLockedEvent`、`SettlementAdjustmentConfirmedEvent`、`SettlementExportedEvent`、`PermissionChangedEvent`、`NotificationRequestedEvent` 等。但文档随后又声明“跨服务只依赖 `MedicalOrderConfirmedEvent`、`MedicalTechTaskCreatedEvent`、`MedicalTechTaskCompletedEvent`、`TreatmentTaskCreatedEvent`、`TreatmentCompletedEvent` 和退款/支付事实”。这一声明与前文的事件目录、状态机发布事件和关键事件表明显冲突。
- 所在位置：`a_v9_design_v1.md` 第 94 行事件目录；第 625-663 行关键事件表；第 665 行事件约束说明。
- 严重程度：严重。
- 改进建议：将第 665 行改为更精确的边界说明。应区分“医嘱链路跨服务最小依赖事件”和“全系统跨服务事件”。若仅想约束检查/检验/处置订单事实源，可限定为“订单状态推进只依赖……”。同时逐项核对状态机发布事件、事件目录和关键事件表，确保每个跨服务事件都有 producer、consumer、topic、payload、幂等键、失败处理和读模型副作用；本地事件统一用 `Local...Event` 标识并从跨服务目录移除。

### 2. `TreatmentManualReviewResolvedEvent` 在 API 中被设计为可选发布，和关键事件表/状态机不一致

- 问题描述：处置人工处理闭合接口说明“发布 `TreatmentManualReviewResolvedEvent` 或带人工结论的读模型更新事件”，但事件目录、状态机和关键事件表均把 `TreatmentManualReviewResolvedEvent` 作为跨服务事件。这个“或”的表述会导致实现者不确定 `medical-record-service`、`outpatient-service` 和 `billing-service` 应订阅哪个事件来解除归档 blocking、刷新处置读模型或处理财务调整提示。
- 所在位置：`a_v9_design_v1.md` 第 194 行领域对象说明；第 454 行接口副作用；第 600 行状态机；第 645 行关键事件表。
- 严重程度：一般。
- 改进建议：固定唯一推荐事件。建议规定人工处理闭合必须发布 `TreatmentManualReviewResolvedEvent`，如需服务内读模型更新可额外发布本地 `LocalTreatmentManualReviewReadModelUpdatedEvent`，但不能作为跨服务替代路径。补充该事件在 `allowArchive=false`、`financialAdjustmentRef` 缺失、处理结论变更时的消费规则。

### 3. 处方退药后的处方状态口径不闭合

- 问题描述：药房退药流程设计了 `DispenseRecord.RETURNED` 和 `PharmacyReturnCompletedEvent`，并说明 `prescription-service` 会更新处方发药读模型；但 `Prescription` 状态机只有 `DISPENSED`、`REFUNDING`、`REFUNDED` 等状态，没有 `RETURN_REQUESTED`、`RETURNED` 或等价的处方级退药完成状态。病案归档映射又把“发药 RETURNED”作为 pass，而“处方”资料项只列 `DISPENSED`、`REFUNDED`、`WITHDRAWN` 为 pass。这样已发药后退药完成的处方在处方服务中应保持 `DISPENSED`、转 `REFUNDED`，还是增加退药完成状态并不明确。
- 所在位置：`a_v9_design_v1.md` 第 220-222 行发药与退药抽象；第 330 行退药流程；第 602 行 `Prescription` 状态机；第 605 行 `DispenseRecord` 状态机；第 737-745 行病案归档边界状态映射。
- 严重程度：一般。
- 改进建议：补齐处方服务对退药事件的状态模型。可以选择增加 `RETURN_REQUESTED`、`RETURNED` 或 `PARTIAL_RETURNED` 等处方级读模型状态；也可以明确 `Prescription` 主状态保持 `DISPENSED`，退药只作为 `dispenseReturnStatus` 子状态和病案补充资料。无论选哪种，都需要更新归档资料清单、归档边界映射、`PharmacyReturnCompletedEvent` 消费规则和处方详情 DTO。

### 4. 多个核心业务资源缺少详情/列表查询 API，前端工作台和病案资料归集仍需自行推断

- 问题描述：文档给了较多创建、确认和动作类接口，但对部分核心资源缺少可编码的查询契约。例如处方只有创建、AI 审核、确认、撤回、退款请求，没有处方列表/详情；药房只有配药、备药、确认、退药动作，没有待发药列表/发药详情/退药详情查询；正式病历只有生成草稿和保存，没有病历列表/详情；病案只有检查和归档，没有归档详情/资料项详情；医技任务有列表但缺任务详情、结果详情、影像附件详情；处置任务有列表和动作但缺任务详情、执行记录详情、人工处理详情。这会影响患者端、医生端、药房端、病案归档和答辩演示页面直接落地。
- 所在位置：`a_v9_design_v1.md` 第 420-499 行最小 API 契约；第 700-718 行病案归档资料清单要求跨服务读取资料；第 806-815 行前端结构设计列出多个工作台页面和 Store。
- 严重程度：严重。
- 改进建议：为核心资源补充最小查询矩阵，至少包括：
  - `GET /api/prescriptions`、`GET /api/prescriptions/{id}`、处方 AI 审核记录查询；
  - `GET /api/pharmacy/dispenses`、`GET /api/pharmacy/dispenses/{id}`、`GET /api/pharmacy/returns/{id}`；
  - `GET /api/medical-records`、`GET /api/medical-records/{id}`、`GET /api/case-archives/{id}`、`GET /api/case-archives/{id}/materials`；
  - `GET /api/medical-tech/tasks/{taskId}`、`GET /api/medical-tech/results/{resultId}`、影像附件详情；
  - `GET /api/treatment/tasks/{taskId}`、`GET /api/treatment/execution-records/{recordId}`、`GET /api/treatment/manual-reviews/{id}`。
  每个查询接口需给出调用角色、筛选字段、响应 DTO、权限范围、归档/已锁定后的只读规则。

### 5. 医嘱订单本身缺少列表/详情/取消/退款入口，和状态机动作不匹配

- 问题描述：`ExaminationOrder`、`LabTestOrder`、`TreatmentOrder` 状态机包含取消、退款、任务创建、结果完成等动作，但 API 契约仅包含 `POST /api/outpatient/orders` 和 `POST /api/outpatient/orders/{id}/confirm`。缺少订单列表、详情、取消、申请退款或查看执行引用的接口。医生工作台、患者端费用状态、医技/处置执行侧以及病案归档都需要稳定读取订单当前状态和执行引用，否则只能依赖 `VisitOverview` 或事件读模型的隐含字段。
- 所在位置：`a_v9_design_v1.md` 第 439-440 行医嘱 API；第 595-597 行检查/检验/处置订单状态机；第 704-709 行病案归档资料项。
- 严重程度：一般。
- 改进建议：补充 `GET /api/outpatient/orders`、`GET /api/outpatient/orders/{id}`、`POST /api/outpatient/orders/{id}/cancel`、`POST /api/outpatient/orders/{id}/refund-requests` 或明确退款统一从 billing 发起但订单服务提供状态校验接口。响应中应包含 `orderType`、支付引用、任务引用、结果引用、退款引用、当前状态、版本和可执行动作。

### 6. 患者注册/登录职责仍有边界歧义，可能导致 auth-service 与 patient-service 双写账号

- 问题描述：服务划分明确 `auth-service` 负责账号、登录和 JWT 签发，`patient-service` 负责患者档案。但患者注册 API 放在 `patient-service`，响应还可直接返回 `accessToken`；同时患者注册可以同步创建患者档案和登录账号，也可以先建档案再调用 `auth-service` 绑定账号。该设计没有固定默认编排方、事务边界和失败补偿事件，容易出现患者档案已创建但账号未创建、账号已创建但患者档案失败、重复手机号/身份证幂等冲突等问题。
- 所在位置：`a_v9_design_v1.md` 第 28 行和第 50-56 行服务职责；第 290 行患者注册说明；第 378 行 `POST /api/patient/register`。
- 严重程度：一般。
- 改进建议：明确患者注册的默认用例编排：例如由 `patient-service` 作为 BFF 创建档案后用 service token 调用 `auth-service` 建账号，失败时写入 `ACCOUNT_BIND_FAILED` 并提供重试接口；或由 `auth-service` 先建账号再发布事件给 `patient-service` 建档案。补充幂等业务键、账号绑定失败重试 API、手机号/身份证冲突错误码、accessToken 由哪个服务签发及返回链路。

### 7. 日结差异调整参与“下一次未锁定日结汇总”的规则和调整所属日结存在语义冲突

- 问题描述：`SettlementAdjustment` 被描述为 `SettlementRecord` 的解释性调整项和审计事实，API 创建路径也是 `POST /api/billing/settlements/{id}/adjustments`，即调整项绑定某个日结。但日结规则又写“确认后的调整项参与下一次未锁定日结汇总”。这会导致调整项到底属于当前日结、原日结、下一次日结，还是作为跨日调整独立参与汇总不明确，进而影响日结详情、导出、作废和跨日退款展示。
- 所在位置：`a_v9_design_v1.md` 第 216 行 `SettlementAdjustment` 抽象；第 340 行日结锁定规则；第 510-511 行调整 API；第 606 行 `SettlementRecord` 状态机；第 660 行调整确认事件。
- 严重程度：一般。
- 改进建议：明确 `SettlementAdjustment` 的归属字段和汇总规则。建议区分 `sourceSettlementId`、`effectiveSettlementId`、`businessDate`、`adjustmentApplyMode`，并规定锁定前调整是否回写当前日结、锁定后调整是否进入下一发生日日结、作废时如何处理已确认调整。同步更新日结详情 DTO、导出 DTO 和 `SettlementAdjustmentConfirmedEvent` payload。

### 8. `medical-record-service` 对跨服务资料读取的接口依赖不够明确

- 问题描述：病案归档资料清单要求从 registration、patient、outpatient、medical-tech、treatment、prescription、billing、pharmacy、ai、notification 等服务读取或消费资料，但没有给出 `medical-record-service` 使用同步查询、读模型订阅还是混合策略的优先级，也缺少服务间查询接口和超时/降级规则。当前只说明“服务查询或事件读模型”，会让归档检查实现者难以判断哪些资料必须实时读取、哪些可以使用本地读模型、读模型滞后时是否 blocking。
- 所在位置：`a_v9_design_v1.md` 第 44 行 `medical-record-service` 职责；第 105 行病案归档 Saga；第 700-718 行病案归档资料清单；第 720-762 行归档边界状态映射。
- 严重程度：一般。
- 改进建议：补充病案归档资料来源映射的实现策略列：事实源服务、推荐读取方式、服务间 API、读模型事件、允许最大滞后、读取失败时 blocking/warning 规则、重试策略。对正式归档动作建议要求关键 blocking 资料实时校验，非关键 warning 资料可读模型校验并记录滞后风险。

### 9. AI 场景接口仍引用 `/api/ai/scenes/*`，但没有给出场景 API 的最小契约

- 问题描述：AI 场景入口矩阵中多次引用 `/api/ai/scenes/triage/invoke` 或具体 `DIAGNOSTIC_ASSIST`、`ORDER_SUGGESTION`、`PRESCRIPTION_REVIEW` 等场景入口，但 API 契约只定义了流式会话、Prompt、RAG 管理接口，没有定义非流式 `scenes/*` 的请求字段、响应字段、错误码、权限和服务间 scope。业务服务若要通过非流式方式调用 `ai-service`，仍缺少可编码契约。
- 所在位置：`a_v9_design_v1.md` 第 683-698 行 AI 场景入口矩阵；第 545-562 行 AI 流式、Prompt 与 RAG API；第 764-774 行 Spring AI 集成设计。
- 严重程度：一般。
- 改进建议：补充统一非流式场景接口，例如 `POST /api/ai/scenes/{scene}/invoke`，定义 `scene`、`businessObjectType`、`businessObjectId`、`inputRef/inlineInput`、`ragEnabled`、`promptVersion`、`clientRequestId`、调用方 scope、返回 `aiRecordId`、`parsedResult`、`rawTextRef`、`ragRefs`、`degraded`、`riskLevel`、`parseStatus`。若不希望暴露通用 scenes API，则删除矩阵中的 URL 形态，改为各业务服务内部 Feign client 契约并列出接口。

### 10. 影像附件上传/读取缺少接口，影像 AI 分析展示仍缺一个实际输入闭环

- 问题描述：需求要求影像 AI 分析展示可落地，文档建模了 `ImageAttachment` 和 `ImageAiAnalysisRecord`，也定义了影像分析和复核接口。但没有定义影像或示例图片如何上传、选择、绑定到医技任务、获取缩略图/原图/overlay 渲染资源。前端影像分析页面需要读取图片和 overlay JSON，如果缺少附件接口，影像 AI 的演示链路仍需要实现者自行补齐。
- 所在位置：`a_v9_design_v1.md` 第 174-178 行影像附件和分析模型；第 469-470 行影像分析/复核 API；第 818 行前端影像分析页面说明。
- 严重程度：一般。
- 改进建议：补充 `POST /api/medical-tech/tasks/{taskId}/attachments`、`GET /api/medical-tech/images/{imageId}`、`GET /api/medical-tech/images/{imageId}/content` 或预签名 URL、`GET /api/medical-tech/tasks/{taskId}/images` 等最小接口。明确示例图片来源、存储引用、缩略图、访问权限、overlay 坐标系和归档快照引用。

## 总体建议

第 9 版已经基本响应“微服务实际落地”“扩展功能全部实现”“Spring AI 统一封装”的需求变化，不应再退回模块化单体或未来拆分表述。下一轮修订应优先解决上述契约自洽和查询闭环问题，尤其是事件契约第 665 行的全局性矛盾，以及处方/退药、病案资料读取、核心查询接口的可编码性缺口。修复后，文档会更接近可直接分派给前后端和各微服务小组并行实现的 OOD 设计。
