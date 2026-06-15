根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. **处方支付成功后的处方状态与药房待发药入口缺少明确联动规则**
   - 严重程度：一般
   - 所在位置：`处方、支付、发药和发票状态` 中 `PrescriptionStatus`；`应用服务与行为契约` 中 `PaymentApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`；`患者端接口` 中 `POST /api/payment/pay`；`药房、收费和发票接口` 中 `GET /api/pharmacy/dispense/list`。
   - 改进建议：补充处方支付成功的唯一推进规则。明确 `PaymentApplicationService` 在 `businessType=PRESCRIPTION` 支付成功后，如何推进 `PrescriptionStatus` 从 `PAYMENT_PENDING` 到 `PAID`；明确是否同步创建 `DispenseRecord(PENDING)`，或由药房待发药列表按 `PrescriptionStatus=PAID` 查询并在确认发药时创建记录。同步说明 `VisitOverview`、`AvailableAction`、`VisitCaseStage=PHARMACY_PENDING`、支付响应后续动作、药房列表刷新标记，以及失败重试和幂等规则。

2. **退药退款的业务类型口径不足，`RefundRecord` 与 `PaymentRecord` 字段表无法直接指导实现**
   - 严重程度：一般
   - 所在位置：`药房模块`、`RefundRecord` 核心抽象、`POST /api/refunds/apply`、`POST /api/pharmacy/return`、`核心表字段与关系设计` 中 `payment_records`、`refund_records`、`pharmacy_return_records`，以及 `边界与异常流程矩阵` 中“退药”“已支付未执行退款”。
   - 改进建议：明确退款业务类型与原支付业务类型是同一枚举还是两个枚举。若复用同一枚举，应补充退药相关取值，并规定 `RefundRecord.businessId`、`paymentRecordId`、`relatedReturnRecordId` 的指向和必填规则；若退药退款继续使用 `businessType=PRESCRIPTION`，则应明确 `businessId=prescriptionId`、`relatedReturnRecordId` 必填，并补充多次退药/部分退药时的待处理退款冲突校验、`PharmacyReturnRecord.status` 回写，以及处方/发药状态联动规则。

上一轮质询报告已确认上述两个问题均为 LOCATED，可作为本轮迭代的可信修订依据。

## 历史迭代回顾

- 已解决的问题：第 1 轮的处方确认后状态口径、挂号过号状态同步、退款最终失败人工关闭承载；第 2 轮的 AI 医嘱建议撤销接口、退款关闭角色口径、AI 处方审核降级必填口径、管理端科室 DTO；第 3 轮的 `activeFlag` 条件唯一索引方案；第 4 轮的检查/检验/处置支付后状态、退药/部分退药状态闭合、字段名与必填约束一致性、发票补打状态口径，均已在后续版本中得到闭合或本轮审查未再指出。
- 持续存在的问题：第 5 轮新增的两个问题仍需本轮重点解决，分别是处方支付成功后进入药房待办的正向联动规则，以及退药退款业务对象和枚举口径。
- 新发现的问题：本轮没有新增超出第 5 轮审查范围的问题。

## 上一轮产出路径

/root/work/redeliberations/202606150330_medical-health-ood-clean-continue/a_v5_design_v1.md

## 用户需求

/root/work/redeliberations/202606150330_medical-health-ood-clean-continue/requirement.md
