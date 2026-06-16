# OOD 设计文档质量审查报告（第 15 轮）

## 问题 1：AI 病历生成入口与草稿保存入口混在一起，流式/非流式触发契约不足

- 问题描述：文档说明医生调用 AI 病历生成获得草稿，且病历生成支持流式输出；但最小 API 中 `POST /api/medical-records/generate-draft` 的请求字段是 `visitCaseId`、`inputScope`、`streamSessionId`、`aiRecordId`，更像“把已有 AI final 保存为草稿”的接口，而不是“启动 AI 病历生成”的业务编排接口。AI 场景矩阵又写前端优先调用 `POST /api/medical-records/generate-draft` 或先建流式会话，导致实现者无法判断：非流式时该接口是否负责调用 `ai-service`，流式时是否先返回 `sseUrl/streamAccessToken`，医生补充输入如何传入，AI final 如何回写 `MedicalRecordDraft`，以及页面刷新后如何恢复病历草稿生成进度。
- 所在位置：`a_v15_copy_from_v14.md` 第 368 行；第 591 行；第 812 行；第 828 行。
- 严重程度：严重。
- 改进建议：将病历生成拆成清晰的两类契约：一类是业务编排启动接口，例如 `POST /api/medical-records/drafts/generate`，请求包含 `visitCaseId`、`inputScope`、医生补充输入、`ragEnabled`、`streamMode`、`clientRequestId`，非流式返回 `draftId/structuredContent/aiRecordId`，流式返回 `draftId/aiStreamSessionId/sseUrl/streamAccessToken/statusUrl/finalResultUrl`；另一类是 AI final 入草稿或草稿保存接口，明确只接受已完成的 `aiRecordId/streamSessionId/finalVersion` 并幂等写入 `MedicalRecordDraft`。同时补充草稿详情、流式恢复、取消/失败降级、医生编辑保存的状态流转。

## 问题 2：正式病历状态枚举混入 AI 草稿状态，和领域对象职责冲突

- 问题描述：文档已将 `MedicalRecordDraft` 定义为 AI 或医生生成的病历草稿，并说明它不是正式病历；但唯一状态枚举表又把 `MedicalRecord.status` 定义为 `DRAFT`、`AI_DRAFT`、`CONFIRMED`、`ARCHIVED_READONLY`、`SUPPLEMENTED`。这会使实现者无法判断 AI 草稿到底是独立 `MedicalRecordDraft` 聚合，还是正式 `MedicalRecord` 的未确认状态。归档映射也把 `MedicalRecord.status=MISSING/DRAFT/AI_DRAFT` 作为正式病历缺失状态来处理，进一步放大了实体边界歧义。
- 所在位置：`a_v15_copy_from_v14.md` 第 236 行；第 591-594 行；第 718 行；第 902-904 行。
- 严重程度：一般。
- 改进建议：保持 `MedicalRecordDraft` 与 `MedicalRecord` 两个对象的状态口径分离。建议 `MedicalRecordDraft.status` 使用 `AI_GENERATING/AI_DRAFT/EDITING/READY_FOR_CONFIRM/ABANDONED` 等草稿态；`MedicalRecord.status` 只保留正式病历生命周期，例如 `CONFIRMED/ARCHIVED_READONLY/SUPPLEMENTED/VOIDED`。归档检查应判断“是否存在 `MedicalRecord.status=CONFIRMED` 的正式病历”，而不是在正式病历状态中混入草稿态。

## 问题 3：退药退款链路中出现 `PHARMACY_RETURN_ADJUSTMENT` 支付成功类型，和退款事实源语义冲突

- 问题描述：文档多处明确退款成功事实只能由 `billing-service` 的 `RefundSucceededEvent` 表达，退药链路也是药房发起退药、`billing-service` 处理退款、药房消费 `RefundSucceededEvent(businessType=PHARMACY_RETURN)` 后完成退药。但收费章节又要求 `PaymentSucceededEvent` 的 `businessType` 区分 `PHARMACY_RETURN_ADJUSTMENT`。退药本质是退款或财务调整，不是支付成功；该类型没有在后续状态机、API 或事件消费者中形成闭环，容易误导实现者为退药补偿再创建支付成功事件，破坏“支付与退款事实只能由 billing-service 且语义唯一”的约束。
- 所在位置：`a_v15_copy_from_v14.md` 第 232 行；第 354 行；第 360 行；第 787-788 行。
- 严重程度：一般。
- 改进建议：删除 `PaymentSucceededEvent.businessType=PHARMACY_RETURN_ADJUSTMENT`，将退药相关财务事实统一归入 `RefundRecord`、`RefundSucceededEvent(businessType=PHARMACY_RETURN)` 和必要的 `SettlementAdjustment`。如果确实存在退药补收或差额支付场景，应单独定义业务对象、收费单创建入口、支付后的消费者和归档口径，不能只在支付事件枚举中孤立出现。

## 问题 4：发票“手动生成”被流程引用，但缺少创建/开票 API

- 问题描述：收费章节说明发票可在支付成功后自动生成或由收费员手动生成；需求也要求收费员支撑发票查看、重打补打等收费管理能力。当前 API 只覆盖发票补打、作废、列表、详情和打印历史，没有定义收费员手动开票/补开发票的接口，也没有说明支付成功不自动开票时 `ChargeBill.invoiceStatus` 如何从未开票推进到已开票。若教学实现选择“手动生成”配置，前端收费员工作台无法完成发票生成动作。
- 所在位置：`a_v15_copy_from_v14.md` 第 220 行；第 362 行；第 604-605 行；第 624-626 行。
- 严重程度：一般。
- 改进建议：补充发票创建接口，例如 `POST /api/billing/charge-bills/{id}/invoices` 或 `POST /api/billing/invoices`，明确请求字段 `chargeBillId`、发票类型、抬头/患者快照、operatorId、幂等键和开票原因；响应返回 `invoiceId/invoiceNo/status/printRecordId`。同时说明自动开票与手动开票的配置开关、重复开票限制、已锁定日结后的补开/补打规则，以及 `ChargeBill.invoiceStatus` 的状态流转。
