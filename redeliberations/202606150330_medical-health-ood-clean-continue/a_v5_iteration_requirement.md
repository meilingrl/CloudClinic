根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断结论已被质询报告确认，质询结果为 LOCATED。本轮应优先修复以下仍会影响后续编码落地的一致性问题：

1. 检查/检验/处置订单支付成功后的订单状态口径不统一。
   - 严重程度：一般
   - 所在位置：`主流程与子流程状态机` 中“检查、检验和处置状态”；`应用服务与行为契约` 中 `PaymentApplicationService`；`核心表字段与关系设计` 中 `examination_orders`、`lab_test_orders`、`treatment_orders`、`medical_tech_tasks`、`treatment_execution_tasks`。
   - 改进建议：明确支付成功后的唯一状态推进规则。建议检查/检验统一为支付成功后订单直接进入 `TASK_CREATED`，并创建 `MedicalTechTask.PENDING`；处置若 `requiresExecution=true` 则进入 `TASK_CREATED` 并创建 `TreatmentExecutionTask.PENDING`，若 `requiresExecution=false` 才允许停留在 `PAID` 或直接进入 `COMPLETED`。同步任务列表、撤回/退款规则和病案归档规则中对 `PAID`、`TASK_CREATED` 的解释。

2. 退药/部分退药状态在处方、发药和退药记录之间不闭合。
   - 严重程度：一般
   - 所在位置：`处方、支付、发药和发票状态` 中 `PrescriptionStatus`、`DispenseStatus`；`药房、收费和发票接口` 中 `POST /api/pharmacy/return`；`核心表字段与关系设计` 中 `prescriptions`、`dispense_records`、`pharmacy_return_records`。
   - 改进建议：明确教学核心范围内到底只支持整张退药，还是保留可选部分退药。若只支持整张退药，应删除或标注 `PARTIALLY_RETURNED`、部分退药请求字段和“部分退药”处方状态表述。若保留可选部分退药，应补充 `PrescriptionStatus.PARTIALLY_RETURNED`，或明确处方不随部分退药变更、只由 `PharmacyReturnRecord.returnType + returnItemsJson + RefundRecord` 表达；同时扩展退药记录状态或结果字段，区分整退/部分退、退款待处理/已完成。

3. 核心字段表存在字段名与必填约束不一致，影响直接生成 JPA/DDL。
   - 严重程度：一般
   - 所在位置：`核心表字段与关系设计` 中 `medical_record_drafts`、`prescription_items`。
   - 改进建议：将 `medical_record_drafts` 必填列改为 `parseStatus/editStatus/confirmationStatus` 中实际需要持久化和校验的字段；将 `prescription_items` 必填列统一为 `drugNameSnapshot`、`unitPriceSnapshot` 或其他表中真实字段名。对字段表做一次“关键字段、必填列、枚举/约束”三列一致性核对。

4. 发票补打状态与“只增加补打次数”的行为描述存在轻微冲突。
   - 严重程度：轻微
   - 所在位置：`处方、支付、发药和发票状态` 中 `InvoiceStatus`；`药房、收费和发票接口` 中发票补打接口；`核心表字段与关系设计` 中 `invoice_records`、`invoice_reprint_records`。
   - 改进建议：建议将 `InvoiceStatus` 收敛为 `ISSUED/VOIDED` 等主状态，把是否补打完全交给 `reprintCount` 和 `InvoiceReprintRecord` 表达；或明确 `REPRINTED` 只是列表展示派生状态，不落入发票主状态枚举。

## 历史迭代回顾

- 已解决的问题：第 1 轮的处方确认状态、挂号过号状态、退款最终失败人工关闭承载；第 2 轮的 AI 医嘱建议撤销接口、退款关闭角色、处方 AI 降级必填口径、管理端科室 DTO；第 3 轮的 `activeFlag` 历史无效记录唯一约束；上述问题在上一轮诊断中已确认闭合，本轮不要重复打开，除非修订当前问题时必须同步保持一致。
- 持续存在的问题：第 4 轮发现的订单支付后状态口径、退药/部分退药闭环、字段表字段名与必填约束一致性、发票补打主状态与派生展示状态边界，需要在本轮集中解决。
- 新发现的问题：本轮无新增历史外问题；以上四项均来自上一轮质量审查，并已被质询报告确认。

## 上一轮产出路径

/root/work/redeliberations/202606150330_medical-health-ood-clean-continue/a_v4_design_v1.md

## 用户需求

/root/work/redeliberations/202606150330_medical-health-ood-clean-continue/requirement.md
