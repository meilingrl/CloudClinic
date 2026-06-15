# OOD 设计质量审查报告（第 7 轮）

## 问题 1：默认挂号费门禁下，`VisitCase` 创建与未支付取消后的处置规则不闭合

- 问题描述：设计多处说明“挂号成功时创建 `VisitCase`”或 `RegistrationApplicationService` 在挂号创建事务中创建 `VisitCase`，同时又规定默认启用挂号费支付门禁，挂号创建后先进入 `PAYMENT_PENDING`，支付成功后才生成或激活候诊票。这样会产生一个实现分歧：未支付挂号已经返回 `visitCaseId` 并落库了 `VisitCase`，但用户随后取消未支付挂号时，文档只说明取消支付记录、恢复号源、释放或废弃预问诊绑定并将挂号置为 `CANCELLED`，没有说明已创建的 `VisitCase` 应如何处理。后续病案、就诊概览、患者就诊记录、AI 记录绑定和归档条件都以 `VisitCase` 为主线，如果未支付取消留下一个无候诊、无接诊的 `VisitCase`，会导致患者历史、医生工作台或病案查询出现“空就诊”或悬挂数据；如果实现者选择支付成功后再创建 `VisitCase`，又会与创建挂号接口响应中的 `visitCaseId` 和服务事务边界冲突。
- 所在位置：`a_v7_design_v1.md` 第 38 行、第 82 行、第 164 行、第 202 行、第 256-258 行、第 500 行、第 541 行。
- 严重程度：严重
- 改进建议：明确二选一的落地策略并同步所有相关章节。若保持创建挂号时即创建 `VisitCase`，应定义未支付取消时 `VisitCase.stage=CLOSED_CANCELLED` 或软取消、`archiveStatus`、患者记录是否展示、预问诊绑定恢复规则、相关读模型过滤规则，以及取消接口响应中的 `visitCaseStatus`。若改为挂号费支付成功后才创建 `VisitCase`，则挂号创建响应不应返回最终 `visitCaseId`，应改为返回待支付挂号和支付记录；支付成功接口负责创建 `VisitCase`、绑定预问诊和生成候诊票。

## 问题 2：收费员/管理端费用记录查询入口不足，未完整支撑“收费信息查询与管理”

- 问题描述：需求明确提出挂号收费员可支撑检查/检验收费、处置收费、退费、费用记录查询和日结查询，也要求费用查询、发票查看、日结记录作为收费管理能力。设计中 `GET /api/payment/list` 被限定为患者调用，收费员端前端只映射了退款查询、退款处理和日结，管理端也只有日结与发票/退款相关接口，没有面向收费员或管理员的费用记录列表、费用详情、按患者/就诊/业务类型/支付状态/日期筛选的收费查询入口。下游实现收费员工作台时只能通过退款、发票或日结反推支付记录，无法覆盖待缴费、已支付、已取消、部分退款等费用全量查询，也无法支撑需求中的“收费信息查询与管理”。
- 所在位置：`a_v7_design_v1.md` 第 48 行、第 212 行、第 260 行、第 366-374 行、第 456 行、第 466-468 行；对应需求见 `requirement.md` 第 33 行、第 143-149 行。
- 严重程度：一般
- 改进建议：补充收费员/管理员费用查询接口，例如 `GET /api/cashier/payments`、`GET /api/cashier/payments/{paymentRecordId}` 或授权后的 `GET /api/admin/payments`，明确筛选字段、响应字段、角色权限、患者隐私过滤、可执行动作、与退款/发票/日结的跳转关系。同步补充 `cashierApi`、收费员费用页面或管理端收费页面映射；若决定不实现独立收费查询，应在范围裁剪中明确仅支持患者自查和日结统计，不支持收费员费用明细查询。

## 问题 3：处置项目 `requiresExecution=false` 的状态流转没有定义，处置闭环仍存在分支空洞

- 问题描述：设计引入了 `TreatmentItem.requiresExecution` 和 `TreatmentOrder.executionRequired`，但主流程仍基本假定处置支付成功后都会创建 `TreatmentExecutionTask`，再接收任务并保存执行记录。处置任务列表又只返回“已支付且需要执行”的处置任务，执行保存接口在教学简化模式下可用 `treatmentOrderId` 直接保存，但没有定义 `requiresExecution=false` 的处置在支付成功后应进入 `COMPLETED`、`PAID`、`TASK_CREATED` 还是“无需执行”状态，也没有说明是否需要生成 `TreatmentExecutionRecord`、病案归档如何识别“无需执行但已闭合”、患者处置记录展示什么执行状态、退费窗口如何判定。需求允许处置管理简化，但仍要求项目申请、支付状态和执行状态可理解；当前分支会让实现者在“无需执行/医生端直接记录/必须任务化”之间自行补规则。
- 所在位置：`a_v7_design_v1.md` 第 104 行、第 168-172 行、第 300 行、第 310-316 行、第 392 行、第 505 行、第 508 行、第 510-511 行。
- 严重程度：一般
- 改进建议：为处置补充明确分支：`requiresExecution=true` 时支付成功生成 `TreatmentExecutionTask` 并按接收/执行/记录流转；`requiresExecution=false` 时支付成功后是否自动完成、是否生成一条系统执行记录、是否允许医生补充记录、是否进入病案资料完整性。建议新增或明确 `TreatmentOrderStatus.NO_EXECUTION_REQUIRED` / `COMPLETED_BY_PAYMENT` 等语义，或保留 `COMPLETED` 但要求生成系统记录和归档摘要。同步更新患者处置查询、归档条件、退费规则和边界矩阵。

## 问题 4：正式病历与病历草稿的状态模型混用，可能导致落表和接口实现不一致

- 问题描述：设计已经将 `MedicalRecordDraft` 作为独立落表实体，承担 AI 草稿、医生编辑、编辑锁、确认状态和过期时间；但 `MedicalRecordStatus` 又包含 `DRAFT_GENERATED`、`DOCTOR_EDITING`、`SAVED`、`ARCHIVED`、`AMENDED`，并在字段表中让正式 `medical_records.status` 使用该枚举。这样会把草稿生命周期状态带入正式病历表：正式病历按设计应由医生保存后才生成，而 `DRAFT_GENERATED`、`DOCTOR_EDITING` 实际属于 `medical_record_drafts`。如果实现者照表建模，可能出现正式病历表中存在未确认草稿状态，和“草稿不能直接归档为正式病历”“草稿确认后才生成正式病历”的设计约束冲突。
- 所在位置：`a_v7_design_v1.md` 第 138-140 行、第 190 行、第 414-420 行、第 527-528 行、第 563 行、第 611 行。
- 严重程度：一般
- 改进建议：拆分枚举：`MedicalRecordDraftStatus` 或 `DraftEditStatus` 承担 `DRAFT_GENERATED`、`DOCTOR_EDITING`、`CONFIRMED`、`EXPIRED`、`LOCKED` 等草稿状态；`MedicalRecordStatus` 仅保留正式病历的 `SAVED`、`ARCHIVED`、`AMENDED`、`VOIDED` 等状态。同步修改字段表、生成/保存接口响应、归档条件和前端恢复规则，确保正式病历不会承载草稿编辑态。

## 问题 5：药房待发药记录的创建时机不明确，`DispenseRecord` 作为状态真相与“可选记录”表述冲突

- 问题描述：设计将 `DispenseRecord` 定义为发药实体，承担发药状态并要求一张处方最多一个当前有效发药记录；但药房待发药列表响应中的 `dispenseRecordId` 是可选字段，发药确认接口也允许传 `prescriptionId` 或 `dispenseRecordId`。文档没有明确处方支付成功后是否立即创建 `DispenseRecord(PENDING)`，还是药房确认发药时才创建记录。如果确认时才创建，待发药阶段的“发药状态”实际上由处方支付状态推导而非 `DispenseRecord` 承载，和“系统记录发药状态”“发药记录归档”的需求存在偏差；如果支付成功时创建，则需要在 `PaymentApplicationService` 或 `PharmacyApplicationService` 中补充创建规则、幂等约束和重复支付/退款联动。当前表述会导致药房列表、归档完整性、退药前置校验和患者取药状态实现口径不一致。
- 所在位置：`a_v7_design_v1.md` 第 50 行、第 132 行、第 178-186 行、第 212 行、第 220 行、第 360-364 行、第 525 行、第 559 行；对应需求见 `requirement.md` 第 29 行、第 125 行、第 141 行。
- 严重程度：一般
- 改进建议：明确 `DispenseRecord` 的生命周期。建议在处方支付成功后由支付成功回调或药房服务幂等创建 `DispenseRecord(PENDING)`，药房列表以该记录为主查询；发药确认必须使用 `dispenseRecordId` 或先按处方幂等获取/创建待发药记录。若为了简化选择确认时才创建发药记录，则应说明待发药列表是 `Prescription(PAID)` 派生视图，患者取药状态和病案归档在未发药前读取处方状态，`DispenseRecord` 只表示已发药事实，并同步调整实体职责描述。
