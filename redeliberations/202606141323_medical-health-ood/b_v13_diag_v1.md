# OOD 设计质量审查报告（第 13 轮）

## 问题 1：患者模拟支付接口契约仍过粗，不能直接支撑支付后长流程跳转和补偿状态恢复

- 问题描述：设计已把挂号费、检查/检验/处置费、处方费支付作为多个子流程的门禁，并要求支付成功后触发创建 `VisitCase`、候诊票、医技任务、处置任务、系统闭合记录或发药记录。但患者支付写接口只定义了 `POST /api/payment/pay` 的极简请求/响应，响应仅包含“支付状态、业务对象新状态、发票信息和后续动作”，没有固定返回不同业务类型支付成功后的关键对象标识、补偿中状态、幂等返回结构、状态冲突响应和前端刷新依据。相比之下，收费员确认接口给出了更完整的状态校验、事件触发和审计字段。患者端是需求中的核心线上/模拟支付入口，当前契约不足以让前端在挂号支付后可靠进入候诊、在医嘱支付后刷新任务进度、在处方支付后进入取药状态。
- 所在位置：`a_v13_design_v1.md` 第 239 行 `PaymentApplicationService` 支付成功副作用说明；第 299-303 行患者费用列表、详情和 `POST /api/payment/pay`；第 311 行收费员确认接口；第 545 行患者费用页映射。
- 严重程度：严重
- 改进建议：补充 `POST /api/payment/pay` 的完整分业务响应契约，至少包括 `paymentRecordId`、`paymentStatus`、`businessType`、`businessId`、`paidAt`、`invoiceSummary`、`triggeredEvents`、`visitCaseId`、`queueTicketId/queueTicketNo`、`medicalTechTaskIds`、`treatmentTaskIds` 或系统闭合记录、`dispenseRecordId`、`visitStage`、`availableActions`、`compensationPending`、`disabledReasons` 和最新状态版本。同步定义重复支付、支付记录已取消、业务对象已撤回、支付成功但下游对象补偿未完成、幂等号重复和并发支付的 409/幂等返回规则。

## 问题 2：退款 `FAILED_FINAL` 与人工关闭的归档判定存在逻辑矛盾

- 问题描述：归档条件先要求所有 `RefundRecord` 均处于 `SUCCEEDED`、`REJECTED`、`CANCELLED` 或 `CLOSED_MANUALLY` 等终态，随后又说明“若退款为 `FAILED_FINAL`，还必须具备人工关闭字段和可展示关闭依据”。退款状态机中也说明 `FAILED_FINAL` 必须继续进入重新申请、转线下或人工关闭分支；人工关闭接口则写为“可把状态推进为 `CLOSED_MANUALLY`”。这导致实现者无法判断人工关闭后的退款到底应保持 `FAILED_FINAL + manualClosed=true`，还是必须改为 `CLOSED_MANUALLY`。若保持 `FAILED_FINAL`，会被前一个归档条件排除；若改为 `CLOSED_MANUALLY`，“FAILED_FINAL 具备人工关闭字段可归档”的表述又不成立。
- 所在位置：`a_v13_design_v1.md` 第 185 行归档条件；第 207 行 `RefundStatus`；第 323 行退款人工关闭接口；第 644 行退款失败异常流程；第 600 行 `refund_records` 字段表。
- 严重程度：严重
- 改进建议：收敛为一个可编码规则。建议规定人工关闭成功后状态必须推进为 `CLOSED_MANUALLY`，`FAILED_FINAL` 永远不是可归档终态；`manualClosed/closedBy/closedReason/closedAt` 作为 `CLOSED_MANUALLY` 的必填审计字段。同步修改归档条件、人工关闭接口响应、退款详情、就诊概览和字段约束。若确实要保留 `FAILED_FINAL + manualClosed=true`，则需把它明确加入归档终态集合，并说明与 `CLOSED_MANUALLY` 的差异。

## 问题 3：AI 用药建议到处方草稿的采纳闭环弱于检查/检验/处置建议，质量反馈和处方来源难以准确落表

- 问题描述：检查、检验、处置的 AI 建议有 `OrderSuggestionConfirmation` 和 `AiOrderSuggestionDecision`，能够表达单条建议的采纳、修改、拒绝、修改原因、覆盖原因和正式订单关联。但用药建议只定义了 `POST /api/ai/medication-suggest`、请求响应模型，以及处方创建时传 `sourceAiRecordId`。处方创建接口只说“保存 AI 建议采纳状态”，医生修改建议药品或剂量时“应在后续质量反馈中记录修改原因”，没有定义候选药品级 `suggestionItemId`、采纳/修改/拒绝 DTO、处方明细与建议明细的映射、必填修改原因、拒绝建议时是否只写反馈不建处方、以及质量反馈自动生成规则。后续实现无法可靠统计 AI 用药建议采纳率，也难以解释处方明细来自哪个 AI 候选项。
- 所在位置：`a_v13_design_v1.md` 第 375 行用药建议接口；第 403 行处方创建接口；第 523-525 行 `MedicationSuggestionRequest/Result`；第 597 行 `prescriptions` 字段表；对比第 102 行、第 373 行、第 515 行、第 588 行的医嘱建议确认设计。
- 严重程度：一般
- 改进建议：为用药建议补充与医嘱建议同等级的确认契约，例如 `MedicationSuggestionDecision` 或处方创建 DTO 中的 `medicationSuggestionConfirmations`。每条候选药品建议应有稳定 `suggestionItemId`，处方明细应能记录来源建议项、采纳状态、修改原因、拒绝原因和风险处理说明；拒绝建议但不开方时应只写 AI 采纳反馈；从建议生成处方草稿或正式处方时应自动写入 `QualityFeedbackRecord`，并在处方详情中保留可审计来源。

## 问题 4：处方确认后的处方状态推进口径不够明确，`DOCTOR_CONFIRMED` 与 `PAYMENT_PENDING` 容易实现分歧

- 问题描述：处方状态枚举同时包含 `DOCTOR_CONFIRMED` 和 `PAYMENT_PENDING`，主流程阶段表写明“处方确认”会生成处方费并进入 `PRESCRIPTION_PENDING_PAYMENT`，处方确认接口也返回支付记录，但没有明确确认事务成功后 `Prescription.status` 应落为 `DOCTOR_CONFIRMED`、`PAYMENT_PENDING`，还是先后经历两个状态。若不同模块理解不同，患者处方列表、患者费用页、支付门禁和药房待发药判断会出现口径分裂，例如患者是否能支付应看处方 `DOCTOR_CONFIRMED` 还是 `PAYMENT_PENDING`，未支付撤回应从哪个状态发起。
- 所在位置：`a_v13_design_v1.md` 第 174 行主流程阶段“处方确认”；第 203 行 `PrescriptionStatus`；第 120 行 `Prescription` 描述；第 403-417 行处方创建、审核、确认接口；第 597 行 `prescriptions` 字段表。
- 严重程度：一般
- 改进建议：补充处方状态转移表，明确 `DRAFT -> AI_REVIEWED -> DOCTOR_CONFIRMED -> PAYMENT_PENDING -> PAID -> DISPENSING -> DISPENSED/RETURNED` 是否全部持久化。如果确认处方时同步生成费用，建议将确认后的可支付状态固定为 `PAYMENT_PENDING`，并将医生确认事实用 `confirmedAt/confirmedBy` 表达；或保留 `DOCTOR_CONFIRMED` 作为短暂事务内状态但不对外返回。同步更新处方确认响应、患者处方查询、费用生成、撤回/退款和可执行动作规则。

## 问题 5：多角色账号模型与员工档案 `roleType` 单值设计存在实现歧义

- 问题描述：身份权限模块支持一个账号具备多个角色、登录后选择当前激活角色；账号角色由 `RoleAssignment` 管理。但 `StaffProfile` 字段表只提供单值 `roleType`，管理端员工表单也把角色作为单字段表述。对于同时具备门诊医生、处置执行人员、收费员或管理权限的员工，究竟应建多个 `StaffProfile`、一个 `StaffProfile` 搭配多个 `RoleAssignment`，还是用单个 `roleType` 作为主角色并依赖账号角色授权，文档没有给出一致规则。该歧义会影响 JWT 中 `staffId/departmentId`、处置执行授权、医生代执行、管理端筛选和历史业务人员快照。
- 所在位置：`a_v13_design_v1.md` 第 64-70 行 `UserAccount`、`RoleAssignment`、`StaffProfile`；第 275-279 行账号和角色接口；第 459 行管理端员工接口；第 573 行 `staff_profiles` 字段表；第 533-545 行前端多角色工作台和页面映射。
- 严重程度：一般
- 改进建议：明确员工档案与账号角色的建模关系。若一个员工档案可承载多个业务角色，应把 `staff_profiles.roleType` 改为角色集合或资质集合，并定义与 `role_assignments` 的同步规则；若坚持单 `roleType`，应规定多岗位人员需要多个员工档案，并说明账号切换角色时如何选择对应 `staffId`、科室和授权范围。同步更新管理端员工表单、JWT claims、授权策略和历史快照规则。
