# R14 设计细节

## 服务边界

`prescription-service` 是处方事实源，负责医生处方草稿、处方明细、AI 审核绑定、处方确认、撤回和处方支付读模型。处方模板归属 `catalog-service`，诊断和就诊上下文来自 `outpatient-service`，支付事实来自 `billing-service`。

## 核心模型

- `Prescription`：处方主表，状态为 `DRAFT`、`CONFIRMED`、`WITHDRAWN`、`PAID`。
- `PrescriptionItem`：处方药品明细，保存药品快照、用法用量、数量、单价和金额。
- `PrescriptionAiReviewRecord`：AI 审核记录，保存 `prescriptionVersion`、风险等级、用药建议、相互作用提示和绑定状态。
- `PrescriptionPaymentReadModel`：处方支付读模型，确认后为 `UNPAID`，内部支付成功 apply 后为 `PAID`。

## 关键规则

- 处方确认只允许从 `DRAFT` 进入 `CONFIRMED`。
- 确认请求必须传入 `aiReviewRecordId`。
- 审核记录必须属于当前处方，`prescriptionVersion` 必须等于当前处方版本，且 `reviewStatus=READY_FOR_CONFIRM`。
- 确认成功后审核记录进入 `CONFIRMED_BOUND`，处方保存 `confirmedAiReviewId`，并创建 `UNPAID` 支付读模型。
- 缺少、版本不匹配或状态不匹配的审核记录均以 `STATE_CONFLICT` 返回，错误消息包含 `AI_REVIEW_REQUIRED`。
- 撤回仅允许 `DRAFT`，撤回时将未绑定 READY 审核记录标记为 `SUPERSEDED`。
- 内部支付成功 apply 仅接受 `businessType=PRESCRIPTION`，更新支付读模型并发布 `PrescriptionPaidEvent`。

## API

- `POST /api/prescriptions`
- `POST /api/prescription/create`
- `GET /api/prescriptions/{prescriptionId}`
- `GET /api/prescriptions/mine`
- `GET /api/prescription/list`
- `POST /api/prescriptions/{prescriptionId}/ai-review`
- `POST /api/prescription/check`
- `POST /api/prescriptions/{prescriptionId}/confirm`
- `POST /api/prescriptions/{prescriptionId}/withdraw`
- `POST /api/internal/prescription/payment-succeeded-events`

## 安全

- 外部 `/api/prescriptions/**` 与 `/api/prescription/**` 走 JWT 解析和 `CurrentUserHolder`。
- 内部 `/api/internal/prescription/**` 跳过 JWT，但必须携带 audience=`prescription-service` 且 scope=`prescription.payment.apply-succeeded` 的 service token。
- health、Knife4j、OpenAPI 路径沿用现有 MVC 服务跳过规则。
