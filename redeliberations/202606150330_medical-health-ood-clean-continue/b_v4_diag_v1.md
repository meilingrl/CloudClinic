# OOD 设计质量审查报告（第 4 轮）

## 历史迭代问题闭合确认

本轮优先核对了历史迭代反馈中的持续问题。第 1 轮关于处方确认状态、过号状态、退款最终失败人工关闭；第 2 轮关于 AI 医嘱建议撤销接口、退款关闭角色、处方 AI 降级必填口径、科室 DTO；第 3 轮关于 `activeFlag` 历史无效记录唯一约束的问题，均已在当前设计中找到对应修订和正文承载。以下问题不重新打开上述已闭合事项，主要聚焦当前产出中仍会影响编码落地的新不一致。

## 问题 1：检查/检验/处置订单支付成功后的订单状态口径不统一

- 问题描述：文档先定义 `ClinicalOrderStatus` 并说明“支付成功后进入已支付并生成任务”，但医技状态规则又规定检查/检验支付成功后创建 `MedicalTechTask.PENDING` 并将订单推进为 `TASK_CREATED`；处置规则则写为从 `PAYMENT_PENDING` 推进到 `PAID` 或 `TASK_CREATED`。这会导致后端实现无法统一判断支付后订单到底停留在 `PAID` 还是 `TASK_CREATED`，前端也无法稳定用订单状态筛选“待医技/待处置任务”。尤其是检查、检验和处置共用 `ClinicalOrderStatus` 时，`PAID` 与 `TASK_CREATED` 的边界必须明确，否则支付回调、任务列表、撤回/退费和归档完整性检查都会出现分歧。
- 所在位置：`主流程与子流程状态机` 中“检查、检验和处置状态”；`应用服务与行为契约` 中 `PaymentApplicationService`；`核心表字段与关系设计` 中 `examination_orders`、`lab_test_orders`、`treatment_orders`、`medical_tech_tasks`、`treatment_execution_tasks`。
- 严重程度：一般
- 改进建议：明确支付成功后的唯一状态推进规则。建议检查/检验统一为支付成功后订单直接进入 `TASK_CREATED`，并创建 `MedicalTechTask.PENDING`；处置若 `requiresExecution=true` 则进入 `TASK_CREATED` 并创建 `TreatmentExecutionTask.PENDING`，若 `requiresExecution=false` 才允许停留在 `PAID` 或直接进入 `COMPLETED`。同时同步任务列表、撤回/退款规则和病案归档规则中对 `PAID`、`TASK_CREATED` 的解释。

## 问题 2：退药/部分退药状态在处方、发药和退药记录之间不闭合

- 问题描述：设计允许可选部分退药，并在 `DispenseStatus` 中定义了 `PARTIALLY_RETURNED`，药房退药接口也说明部分退药可选；但 `PrescriptionStatus` 只包含 `RETURNED`，没有部分退药状态，而正文又说退药后“处方状态转为已退药或部分退药”。同时 `pharmacy_return_records.status` 只有 `REQUESTED/COMPLETED/CANCELLED`，不能表达部分退药完成、整张退药完成与退款处理中等差异。下游药房列表、患者取药状态、处方详情和病案归档无法据此判断“部分退药但处方仍部分有效”的展示与归档口径。
- 所在位置：`处方、支付、发药和发票状态` 中 `PrescriptionStatus`、`DispenseStatus`；`药房、收费和发票接口` 中 `POST /api/pharmacy/return`；`核心表字段与关系设计` 中 `prescriptions`、`dispense_records`、`pharmacy_return_records`。
- 严重程度：一般
- 改进建议：若教学核心范围坚持只支持整张退药，应删除或标注 `PARTIALLY_RETURNED`、部分退药请求字段和“部分退药”处方状态表述，避免前端误实现。若保留可选部分退药，应补充 `PrescriptionStatus.PARTIALLY_RETURNED` 或明确处方不随部分退药变更、只由 `PharmacyReturnRecord.returnType + returnItemsJson + RefundRecord` 表达；并扩展退药记录状态或结果字段，区分整退/部分退、退款待处理/已完成。

## 问题 3：核心字段表存在字段名与必填约束不一致，影响直接生成 JPA/DDL

- 问题描述：字段表中 `medical_record_drafts` 的关键字段列出 `parseStatus`、`editStatus`、`confirmationStatus`，但必填列写的是 `status`，该字段并不存在；`prescription_items` 的关键字段是 `drugNameSnapshot`、`unitPriceSnapshot`，但必填列写成 `drugName/price`。这些不是单纯文字问题，因为本文档明确将字段表作为 Spring Data JPA 与 MySQL ER 设计依据，字段名不一致会直接影响实体字段、数据库列、校验注解和迁移脚本。
- 所在位置：`核心表字段与关系设计` 中 `medical_record_drafts`、`prescription_items`。
- 严重程度：一般
- 改进建议：将 `medical_record_drafts` 必填列改为 `parseStatus/editStatus/confirmationStatus` 中实际需要持久化和校验的字段；将 `prescription_items` 必填列统一为 `drugNameSnapshot`、`unitPriceSnapshot` 或其他表中真实字段名。建议对字段表做一次“关键字段、必填列、枚举/约束”三列一致性核对。

## 问题 4：发票补打状态与“只增加补打次数”的行为描述存在轻微冲突

- 问题描述：`InvoiceStatus` 定义了 `REPRINTED`，但同一段又说明补打只增加补打次数、记录操作者和补打时间；字段表也通过 `InvoiceRecord.reprintCount` 和 `InvoiceReprintRecord` 承载补打历史。若补打后将发票主状态从 `ISSUED` 改为 `REPRINTED`，则后续发票查询、作废判断和再次补打会混淆“发票有效状态”和“曾经补打过”两个维度。
- 所在位置：`处方、支付、发药和发票状态` 中 `InvoiceStatus`；`药房、收费和发票接口` 中发票补打接口；`核心表字段与关系设计` 中 `invoice_records`、`invoice_reprint_records`。
- 严重程度：轻微
- 改进建议：建议将 `InvoiceStatus` 收敛为 `ISSUED/VOIDED` 等主状态，把是否补打完全交给 `reprintCount` 和 `InvoiceReprintRecord` 表达；或明确 `REPRINTED` 只是列表展示派生状态，不落入发票主状态枚举。
