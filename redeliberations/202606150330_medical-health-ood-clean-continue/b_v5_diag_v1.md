# 质量审查报告

## 历史迭代反馈闭合确认

已优先核对历史迭代反馈中的持续问题。第 4 轮提出的检查/检验/处置支付后状态口径、退药/部分退药状态闭合、字段名与必填约束一致性、发票补打状态口径，当前版本均已有对应修订并在状态机、接口、字段表和异常矩阵中形成闭合。本轮不重新打开这些已解决问题。

## 问题 1：处方支付成功后的处方状态与药房待发药入口缺少明确联动规则

**问题描述**：文档已明确医生确认处方后进入 `PAYMENT_PENDING`，药房待发药列表只读取 `PAID`、`DISPENSING` 或已生成待发药记录的处方，但没有明确患者完成处方支付后应由哪个应用服务将 `PrescriptionStatus` 从 `PAYMENT_PENDING` 推进到 `PAID`，是否同步创建 `DispenseRecord(PENDING)`，以及是否刷新 `VisitOverview` / `AvailableAction` / `VisitCaseStage=PHARMACY_PENDING`。`PaymentApplicationService` 只明确检查、检验、处置支付后创建任务的规则，对处方支付后进入药房待办的事务边界和失败补偿没有同等契约；`POST /api/payment/pay` 也只对挂号支付返回字段作了特殊说明。下游实现时可能出现三种不一致做法：支付服务直接改处方状态、处方服务监听支付事件、药房列表临时按支付记录推导待发药，导致 Controller、Service、前端刷新和测试用例无法统一。

**所在位置**：`处方、支付、发药和发票状态` 中 `PrescriptionStatus`；`应用服务与行为契约` 中 `PaymentApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`；`患者端接口` 中 `POST /api/payment/pay`；`药房、收费和发票接口` 中 `GET /api/pharmacy/dispense/list`。

**严重程度**：一般

**改进建议**：补充处方支付成功的唯一推进规则。建议规定 `PaymentApplicationService` 在 `businessType=PRESCRIPTION` 支付成功后，在同一事务或可恢复事件链路中调用 `PrescriptionApplicationService.markPaid`，将处方推进为 `PAID`，并明确药房待办采用以下二选一口径：支付成功时创建 `DispenseRecord(PENDING)`；或不预创建发药记录，由药房列表按 `PrescriptionStatus=PAID` 查询并在确认发药时创建。无论采用哪种方式，都应同步说明 `VisitOverview`、`AvailableAction`、患者支付响应中的后续动作、药房列表刷新标记以及失败重试/幂等规则。

## 问题 2：退药退款的业务类型口径不足，`RefundRecord` 与 `PaymentRecord` 字段表无法直接指导实现

**问题描述**：文档多处说明退药通过统一退款模型闭合，并在退款申请接口中把“退药”列为可传入的业务类型；但 `payment_records.businessType` 字段表只覆盖 `REGISTRATION/EXAMINATION/LAB_TEST/TREATMENT/PRESCRIPTION`，没有退药、发药或药房退药类型。`refund_records` 虽然有 `relatedReturnRecordId`，但没有明确 `RefundRecord.businessType/businessId` 在退药场景下应指向处方、发药记录还是药房退药记录。若使用 `PRESCRIPTION + prescriptionId`，则部分退药或多次退药历史与 `PharmacyReturnRecord` 的关系、待处理退款冲突校验、业务对象状态联动都需要额外约定；若使用退药记录作为业务对象，则当前枚举和字段表不支持。该缺口会直接影响退款 Controller DTO、枚举定义、索引设计、退款列表业务摘要和药房退药后的状态联动实现。

**所在位置**：`药房模块`、`RefundRecord` 核心抽象、`POST /api/refunds/apply`、`POST /api/pharmacy/return`、`核心表字段与关系设计` 中 `payment_records`、`refund_records`、`pharmacy_return_records`，以及 `边界与异常流程矩阵` 中“退药”“已支付未执行退款”。

**严重程度**：一般

**改进建议**：明确退款业务类型与原支付业务类型是同一枚举还是两个枚举。若复用同一枚举，应补充 `PHARMACY_RETURN` 或 `DISPENSE_RETURN` 等取值，并规定 `RefundRecord.businessId` 指向 `PharmacyReturnRecord.id`，`paymentRecordId` 仍指向原处方支付记录；同时同步字段表、退款申请 DTO、冲突校验和业务摘要。若坚持退药退款使用 `businessType=PRESCRIPTION`，则应明确 `businessId=prescriptionId`、`relatedReturnRecordId` 必填，并补充多次退药/部分退药时如何判断已有待处理退款、如何回写 `PharmacyReturnRecord.status` 与处方/发药状态。
