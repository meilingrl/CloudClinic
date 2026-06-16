根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断报告提出 4 个质量问题，且上一轮质询报告结论为 LOCATED，说明这些问题均已被确认，需作为本轮可信反馈处理。

1. **AI 病历生成入口与草稿保存入口混在一起，流式/非流式触发契约不足**
   - 严重程度：严重
   - 所在位置：`a_v15_copy_from_v14.md` 第 368 行；第 591 行；第 812 行；第 828 行。
   - 改进建议：将病历生成拆成清晰的两类契约：一类是业务编排启动接口，例如 `POST /api/medical-records/drafts/generate`，请求包含 `visitCaseId`、`inputScope`、医生补充输入、`ragEnabled`、`streamMode`、`clientRequestId`，非流式返回 `draftId/structuredContent/aiRecordId`，流式返回 `draftId/aiStreamSessionId/sseUrl/streamAccessToken/statusUrl/finalResultUrl`；另一类是 AI final 入草稿或草稿保存接口，明确只接受已完成的 `aiRecordId/streamSessionId/finalVersion` 并幂等写入 `MedicalRecordDraft`。同时补充草稿详情、流式恢复、取消/失败降级、医生编辑保存的状态流转。

2. **正式病历状态枚举混入 AI 草稿状态，和领域对象职责冲突**
   - 严重程度：一般
   - 所在位置：`a_v15_copy_from_v14.md` 第 236 行；第 591-594 行；第 718 行；第 902-904 行。
   - 改进建议：保持 `MedicalRecordDraft` 与 `MedicalRecord` 两个对象的状态口径分离。建议 `MedicalRecordDraft.status` 使用 `AI_GENERATING/AI_DRAFT/EDITING/READY_FOR_CONFIRM/ABANDONED` 等草稿态；`MedicalRecord.status` 只保留正式病历生命周期，例如 `CONFIRMED/ARCHIVED_READONLY/SUPPLEMENTED/VOIDED`。归档检查应判断“是否存在 `MedicalRecord.status=CONFIRMED` 的正式病历”，而不是在正式病历状态中混入草稿态。

3. **退药退款链路中出现 `PHARMACY_RETURN_ADJUSTMENT` 支付成功类型，和退款事实源语义冲突**
   - 严重程度：一般
   - 所在位置：`a_v15_copy_from_v14.md` 第 232 行；第 354 行；第 360 行；第 787-788 行。
   - 改进建议：删除 `PaymentSucceededEvent.businessType=PHARMACY_RETURN_ADJUSTMENT`，将退药相关财务事实统一归入 `RefundRecord`、`RefundSucceededEvent(businessType=PHARMACY_RETURN)` 和必要的 `SettlementAdjustment`。如果确实存在退药补收或差额支付场景，应单独定义业务对象、收费单创建入口、支付后的消费者和归档口径，不能只在支付事件枚举中孤立出现。

4. **发票“手动生成”被流程引用，但缺少创建/开票 API**
   - 严重程度：一般
   - 所在位置：`a_v15_copy_from_v14.md` 第 220 行；第 362 行；第 604-605 行；第 624-626 行。
   - 改进建议：补充发票创建接口，例如 `POST /api/billing/charge-bills/{id}/invoices` 或 `POST /api/billing/invoices`，明确请求字段 `chargeBillId`、发票类型、抬头/患者快照、operatorId、幂等键和开票原因；响应返回 `invoiceId/invoiceNo/status/printRecordId`。同时说明自动开票与手动开票的配置开关、重复开票限制、已锁定日结后的补开/补打规则，以及 `ChargeBill.invoiceStatus` 的状态流转。

## 历史迭代回顾

- 已解决的问题：上一轮历史中反复出现的服务间事件目录一致性、挂号/退号路径、处方撤回、认证接口、运维事件网关路由、通用流式读取授权等问题，本轮诊断未再提及，可视为当前审查视角下已基本收敛；不要在本轮重新大范围改写这些已收敛区域，除非为修复当前 4 个问题所必需。
- 持续存在的问题：AI 流式场景绑定与业务最终结果回写是多轮持续问题。本轮具体落点收敛到“病历生成”场景，需重点补齐病历生成的流式/非流式启动、final 回写、恢复、取消、降级和草稿编辑保存闭环。状态枚举与归档映射不一致也是历史持续问题，本轮具体落点收敛到 `MedicalRecordDraft` 与 `MedicalRecord` 状态职责分离。收费/退款事实源语义与发票/日结闭环也在历史中多次出现，本轮需分别处理退药退款事件语义和手动开票 API 缺口。
- 新发现的问题：`PaymentSucceededEvent.businessType=PHARMACY_RETURN_ADJUSTMENT` 是本轮新指出的退药退款语义冲突，需要删除或完整建模差额补收链路；“发票手动生成”流程被引用但缺少创建/开票 API 是本轮新聚焦的收费员工作台闭环缺口，需要补齐接口、状态和配置说明。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v15_copy_from_v14.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
