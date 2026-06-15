# 再审议判定报告（v5）

## 判定结果

RETRY

## 判定理由

组件B诊断报告提出 2 个一般等级问题，且组件B质询报告的质询结果为 LOCATED，确认这些问题证据充分、逻辑完整、改进建议可行。组件B内部循环实际轮次为 1，小于最大轮次 12，属于提前定位到明确问题而终止，不是循环耗尽后仍未定位问题。因此按判定标准需要重新运行组件A。

## 需要解决的问题

- **问题描述**：处方支付成功后的处方状态与药房待发药入口缺少明确联动规则。
- **所在位置**：`处方、支付、发药和发票状态` 中 `PrescriptionStatus`；`应用服务与行为契约` 中 `PaymentApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`；`患者端接口` 中 `POST /api/payment/pay`；`药房、收费和发票接口` 中 `GET /api/pharmacy/dispense/list`。
- **严重程度**：一般
- **改进建议**：补充处方支付成功的唯一推进规则，明确 `PaymentApplicationService` 在 `businessType=PRESCRIPTION` 支付成功后的状态推进、发药记录创建或查询口径、读模型刷新、后续动作响应以及失败重试和幂等规则。

- **问题描述**：退药退款的业务类型口径不足，`RefundRecord` 与 `PaymentRecord` 字段表无法直接指导实现。
- **所在位置**：`药房模块`、`RefundRecord` 核心抽象、`POST /api/refunds/apply`、`POST /api/pharmacy/return`、`核心表字段与关系设计` 中 `payment_records`、`refund_records`、`pharmacy_return_records`，以及 `边界与异常流程矩阵` 中“退药”“已支付未执行退款”。
- **严重程度**：一般
- **改进建议**：明确退款业务类型与原支付业务类型的枚举关系，补充退药场景下 `RefundRecord.businessType/businessId`、`paymentRecordId`、`relatedReturnRecordId`、冲突校验、业务摘要和状态回写规则。
