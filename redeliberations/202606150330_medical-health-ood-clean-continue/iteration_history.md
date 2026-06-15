## 迭代第 1 轮

1. **问题描述**：处方状态机与处方确认接口返回状态存在口径不一致。文档定义了 `DOCTOR_CONFIRMED`、`PAYMENT_PENDING`、`PAID` 等状态，并强调禁止未确认处方支付；但 `POST /api/prescription/confirm` 同时返回处方状态和支付记录，未明确医生确认后处方最终停在 `DOCTOR_CONFIRMED`，还是同事务创建费用并进入 `PAYMENT_PENDING`。`prescriptions.paymentRecordId` 又暗示确认处方会生成费用记录，导致状态同步口径不闭合。
   - 所在位置：`处方、支付、发药和发票状态`、`处方接口` 中 `POST /api/prescription/confirm`、`核心表字段与关系设计` 中 `prescriptions` 表。
   - 严重程度：一般
   - 改进建议：明确处方确认后的最小状态口径。建议医生确认成功后在同一事务内创建 `PaymentRecord(PRESCRIPTION, prescriptionId)`，处方持久状态进入 `PAYMENT_PENDING`；若保留 `DOCTOR_CONFIRMED`，应说明其是领域事件、审计时间点、确认字段或短暂内部状态，并同步更新处方列表、详情、药房待发药和字段表说明。
2. **问题描述**：挂号过号后的候诊票状态与挂号状态同步规则不够可实现。文档定义 `QueueTicketStatus=PASSED`，过号接口要求仅 `CALLED` 状态可过号并释放当前叫号占用；但同步规则又说挂号状态回到可重叫的等待语义，而 `RegistrationStatus` 没有 `PASSED` 或“等待重叫”状态，也未明确过号后应保持 `CALLED`、回到 `WAITING`，还是新增状态承载该语义。
   - 所在位置：`主流程与子流程状态机` 中医生队列状态同步规则、`医生端与就诊概览接口` 中叫号/过号/重叫接口、`核心表字段与关系设计` 中 `registrations` 和 `queue_tickets`。
   - 严重程度：一般
   - 改进建议：统一过号后的状态规则。可明确过号后 `QueueTicketStatus=PASSED`，`RegistrationStatus` 固定回到 `WAITING` 或新增 `PASSED`，二选一并全文统一。若保持现有枚举，应说明 `RegistrationStatus=WAITING` 仅表示仍在候诊池，重叫优先级、过号次数和展示标签以 `QueueTicketStatus=PASSED` 与 `passedCount` 为准，并明确医生队列排序及普通叫号是否跳过或包含过号票。
3. **问题描述**：退款终态“FAILED_FINAL 且已人工关闭”缺少字段或状态承载。文档说明病案归档允许退款处于最终失败且已人工关闭的终态，且退款失败后收费员或管理员可选择关闭、重新申请或转线下处理；但 `RefundStatus` 只包含 `FAILED_FINAL`，字段表也没有关闭标记、关闭时间、关闭原因、关闭人、线下处理标记或单独 `CLOSED` 状态。
   - 所在位置：`退款 / 退费` 状态说明、`边界与异常流程矩阵` 中退款失败和病案归档规则、`核心表字段与关系设计` 中 `refund_records` 表。
   - 严重程度：一般
   - 改进建议：补充最小闭环承载方式。可在 `RefundStatus` 增加 `CLOSED`，表示最终失败后已人工关闭；或在 `refund_records` 增加 `closedFlag`、`closedAt`、`closeReason`、`closedBy`，并规定病案归档只接受 `FAILED_FINAL && closedFlag=true`。同时同步退款处理接口或补充关闭动作，说明由收费员或管理员执行。

## 迭代第 2 轮

1. **问题描述**：AI 医嘱建议“撤销拒绝并重新采纳”已有状态更正规则，但缺少可调用接口契约，前后端无法据此实现撤销按钮、Controller 和 DTO。
   - 所在位置：`医生端与就诊概览接口` 中 `POST /api/orders/examination/create`、`POST /api/orders/lab-test/create`、`POST /api/orders/treatment/create` 的说明；`边界与异常流程矩阵` 中“AI 医嘱建议确认冲突”；`ai_order_suggestion_confirmations` 字段表。
   - 严重程度：一般
   - 改进建议：补充最小撤销接口契约，例如 `POST /api/orders/suggestion-confirmations/{confirmationId}/void`，明确请求字段、响应字段、权限、状态冲突返回和幂等规则，并限制可撤销记录范围。
2. **问题描述**：退款最终失败人工关闭的角色口径在状态规则和处理接口之间不一致，可能导致管理员是否可关闭 `FAILED_FINAL` 的权限实现出现分歧。
   - 所在位置：`处方、支付、发药和发票状态` 中 `RefundStatus` 说明；`边界与异常流程矩阵` 中“退款失败”；`患者端接口` 中 `POST /api/refunds/{refundId}/process`。
   - 严重程度：一般
   - 改进建议：统一角色口径。若管理员允许人工关闭，应在退款处理接口声明“收费员或管理员”并区分模拟退款处理与最终失败关闭权限；若不允许管理员关闭，则同步删除状态机和异常矩阵中的管理员关闭表述。
3. **问题描述**：AI 处方审核降级或跳过确认时，状态规则、异常矩阵和确认接口对 `aiBypassReason`、`degradedAiRecordId`、`riskHandlingResult` 的必填口径不一致，影响 DTO 校验、前端表单和测试设计。
   - 所在位置：`处方、支付、发药和发票状态` 中处方确认规则；`处方接口` 中 `POST /api/prescription/confirm`；`边界与异常流程矩阵` 中“处方 AI 审核失败”。
   - 严重程度：一般
   - 改进建议：明确降级或跳过确认的最小必填规则，并同步状态机、接口说明、字段表和异常矩阵。
4. **问题描述**：管理端 DTO 附录遗漏科室新增和编辑 DTO，导致管理端科室页面与后端 Controller 仍需自行补充契约。
   - 所在位置：`管理端基础资料接口` 中科室维护接口；`管理端 DTO 附录`。
   - 严重程度：一般
   - 改进建议：补充 `DepartmentCreateRequest` 和 `DepartmentUpdateRequest` 的最小字段、不可修改字段、引用限制和响应口径。

## 迭代第 3 轮

1. **问题描述**：`activeFlag` 组合唯一索引会同时约束历史无效记录，导致同一业务键下多条 `activeFlag=0` 历史记录无法落库，影响 AI 建议撤销/更正、多次取消以及支付、发药、退药等对象的历史保留规则。
   - 所在位置：`核心表字段与关系设计` 中 `ai_order_suggestion_confirmations`、`payment_records`、`dispense_records`、`pharmacy_return_records` 等字段表；`MySQL 条件唯一约束统一采用可落库的 activeFlag 或生成列方案` 段落；`边界与异常流程矩阵` 中“AI 医嘱建议确认冲突”。
   - 严重程度：一般
   - 改进建议：不要直接使用 `(businessKey..., activeFlag)` 的唯一索引表达当前有效唯一。改为可落库的条件唯一方案，例如使用生成列在有效记录写业务键、无效记录置 `NULL`，或引入 `activeUniqueKey` / `currentKey` 等字段，使有效记录保持唯一且允许多条历史无效记录；同步修正字段表索引示例和释放唯一约束时机。

## 迭代第 4 轮

1. **问题描述**：检查/检验/处置订单支付成功后的订单状态口径不统一，导致支付回调、任务列表、撤回/退费和归档完整性检查的实现判断不稳定。
   - 所在位置：`主流程与子流程状态机` 中“检查、检验和处置状态”；`应用服务与行为契约` 中 `PaymentApplicationService`；`核心表字段与关系设计` 中 `examination_orders`、`lab_test_orders`、`treatment_orders`、`medical_tech_tasks`、`treatment_execution_tasks`。
   - 严重程度：一般
   - 改进建议：明确支付成功后的唯一状态推进规则，并同步任务列表、撤回/退款规则和病案归档规则中对相关状态的解释。
2. **问题描述**：退药/部分退药状态在处方、发药和退药记录之间不闭合，无法稳定表达部分退药但处方仍部分有效的展示与归档口径。
   - 所在位置：`处方、支付、发药和发票状态` 中 `PrescriptionStatus`、`DispenseStatus`；`药房、收费和发票接口` 中 `POST /api/pharmacy/return`；`核心表字段与关系设计` 中 `prescriptions`、`dispense_records`、`pharmacy_return_records`。
   - 严重程度：一般
   - 改进建议：明确只支持整张退药或保留可选部分退药；若保留部分退药，补齐处方状态或明确由退药记录与退款记录表达，并区分整退/部分退及退款处理结果。
3. **问题描述**：核心字段表存在字段名与必填约束不一致，影响直接生成 JPA 实体、DDL、校验注解和迁移脚本。
   - 所在位置：`核心表字段与关系设计` 中 `medical_record_drafts`、`prescription_items`。
   - 严重程度：一般
   - 改进建议：统一关键字段、必填列、枚举/约束中的真实字段名，并对字段表做一致性核对。
4. **问题描述**：发票补打状态与“只增加补打次数”的行为描述存在轻微冲突，可能混淆发票有效状态和补打历史两个维度。
   - 所在位置：`处方、支付、发药和发票状态` 中 `InvoiceStatus`；`药房、收费和发票接口` 中发票补打接口；`核心表字段与关系设计` 中 `invoice_records`、`invoice_reprint_records`。
   - 严重程度：轻微
   - 改进建议：将补打作为计数和历史记录表达，或明确 `REPRINTED` 仅为派生展示状态而非主状态枚举。

## 迭代第 5 轮

1. **问题描述**：处方支付成功后的处方状态与药房待发药入口缺少明确联动规则。
   - 所在位置：`处方、支付、发药和发票状态` 中 `PrescriptionStatus`；`应用服务与行为契约` 中 `PaymentApplicationService`、`PrescriptionApplicationService`、`PharmacyApplicationService`；`患者端接口` 中 `POST /api/payment/pay`；`药房、收费和发票接口` 中 `GET /api/pharmacy/dispense/list`。
   - 严重程度：一般
   - 改进建议：补充处方支付成功的唯一推进规则，明确 `PaymentApplicationService` 在 `businessType=PRESCRIPTION` 支付成功后的状态推进、发药记录创建或查询口径、读模型刷新、后续动作响应以及失败重试和幂等规则。
2. **问题描述**：退药退款的业务类型口径不足，`RefundRecord` 与 `PaymentRecord` 字段表无法直接指导实现。
   - 所在位置：`药房模块`、`RefundRecord` 核心抽象、`POST /api/refunds/apply`、`POST /api/pharmacy/return`、`核心表字段与关系设计` 中 `payment_records`、`refund_records`、`pharmacy_return_records`，以及 `边界与异常流程矩阵` 中“退药”“已支付未执行退款”。
   - 严重程度：一般
   - 改进建议：明确退款业务类型与原支付业务类型的枚举关系，补充退药场景下 `RefundRecord.businessType/businessId`、`paymentRecordId`、`relatedReturnRecordId`、冲突校验、业务摘要和状态回写规则。

## 迭代第 6 轮

1. **问题描述**：医技任务和处置执行任务均设计了 `IN_PROGRESS` 状态，但接口契约缺少明确的开始执行入口，也未统一说明接收、AI 初步报告、结果保存或执行记录保存是否触发进入该状态；同时两类任务的 `startedAt` 字段设计不一致，影响状态机、前端动作、审计时间和并发校验实现。
   - 所在位置：`检查、检验和处置状态` 中 `MedicalTechTaskStatus` 与处置状态说明；`应用服务与行为契约` 中 `MedicalTechApplicationService`；`医技端接口与 AI 初步报告`；`处置执行接口`；`核心表字段与关系设计` 中 `medical_tech_tasks`、`treatment_execution_tasks`。
   - 严重程度：一般
   - 改进建议：收敛执行任务状态契约。若保留 `IN_PROGRESS`，补充医技和处置的开始执行接口、状态前置条件、幂等和并发冲突规则，并补齐处置任务 `startedAt`；若不需要开始执行动作，则删除或弱化 `IN_PROGRESS`，明确接收后到完成的简化状态路径，并同步枚举、字段和前端动作。
2. **问题描述**：退款流程包含申请、确认、处理、失败重试和关闭等多阶段操作，且接口要求多阶段幂等和详情返回失败记录；但 `refund_records` 仅有单一 `idempotencyKey`、`failedReason` 和 `processedAt`，无法稳定承载不同阶段幂等、失败重试历史和原结果查询。
   - 所在位置：`退款 / 退费` 状态说明；`POST /api/refunds/apply`、`POST /api/refunds/{refundId}/confirm`、`POST /api/refunds/{refundId}/process`、`GET /api/refunds/{refundId}`；`RefundApplicationService`；`核心表字段与关系设计` 中 `refund_records`。
   - 严重程度：一般
   - 改进建议：补充可落库的退款操作历史方案。优先新增 `refund_operation_logs` 或 `refund_process_attempts` 记录操作类型、阶段幂等号、操作者、请求快照、结果状态、失败原因和时间；若采用简化模型，至少拆分申请、确认、处理等阶段幂等字段，并明确失败历史保留策略。
