# OOD 设计质量审查报告（第 13 轮，v2）

## 问题 1：患者支付接口已有分业务成功响应，但缺少统一的补偿、幂等和刷新恢复语义

- 问题描述：设计已在患者支付接口后按挂号费、检查/检验费、两类处置费和处方费分别规定成功响应字段，能够覆盖主要成功路径的对象标识和后续跳转。因此上一版将其描述为“仅有极简响应”不准确。剩余问题在于：接口只对重复支付写了“409 或幂等返回已支付结果”，没有固定统一的幂等返回结构、状态版本、补偿中标识和冲突错误体；而同一设计又允许支付成功后通过可恢复事件链路创建 `VisitCase`、候诊票、医技任务、处置任务或待发药记录。这会导致支付事实已成功但下游对象尚未补偿完成时，患者端无法稳定判断应继续轮询支付详情、刷新挂号详情/就诊概览，还是展示人工处理提示。挂号详情单独提到候诊票缺失时返回补偿中提示，但支付成功响应本身没有把这类补偿和恢复语义抽成通用契约，检查/检验、处置和处方支付成功后的任务或发药记录缺失也缺少同等规则。
- 所在位置：`a_v13_design_v1.md` 的 `PaymentApplicationService` 支付成功副作用说明、`POST /api/payment/pay`、支付成功分业务响应规则、挂号详情的候诊票补偿提示、并发设计中挂号费支付成功和处方支付成功补偿说明。
- 严重程度：一般
- 改进建议：保留现有分业务成功字段，在此基础上补充统一 `PaymentPayResult` 或公共响应外壳，固定 `paymentRecordId`、`paymentStatus`、`businessType`、`businessId`、`paidAt`、`stateVersion`、`idempotentReplay`、`compensationPending`、`compensationType`、`retryAfter`、`refreshTargets`、`availableActions`、`disabledReasons` 和 `traceId`。对挂号、医技任务、处置任务/系统闭合记录、待发药记录分别定义“支付已成功但下游对象补偿未完成”的响应形态和前端刷新入口。同步定义重复支付、幂等号重复、支付记录已取消、业务对象已撤回、并发支付、支付成功但事件补偿失败等 409/200 幂等返回规则，避免各前端页面自行猜测。

## 问题 2：退款 `FAILED_FINAL` 与人工关闭的归档判定存在逻辑矛盾

- 问题描述：设计一方面规定病案归档只允许退款处于成功、拒绝、取消或已人工关闭的终态，并在归档条件中列出 `CLOSED_MANUALLY` 等终态；另一方面又写明“若退款为 `FAILED_FINAL`，还必须具备人工关闭字段和可展示关闭依据”。退款状态机同时说明 `FAILED_FINAL` 必须继续进入重新申请、转线下或人工关闭分支，人工关闭接口又写为成功后“可把状态推进为 `CLOSED_MANUALLY`”。这使实现者无法判断人工关闭后的退款到底应保持 `FAILED_FINAL + manualClosed=true`，还是必须改为 `CLOSED_MANUALLY`。若保持 `FAILED_FINAL`，会与“病案归档只允许成功、拒绝、取消或已人工关闭终态”的口径冲突；若改为 `CLOSED_MANUALLY`，“FAILED_FINAL 具备人工关闭字段可归档”的表述又会让状态机出现两个可归档编码路径。
- 所在位置：`a_v13_design_v1.md` 的 `RefundRecord` 描述、归档条件、`RefundStatus` 状态机、退款人工关闭接口、退款失败异常流程、`refund_records` 字段表。
- 严重程度：严重
- 改进建议：收敛为一个可编码规则。建议规定人工关闭成功后状态必须推进为 `CLOSED_MANUALLY`，`FAILED_FINAL` 永远不是可归档终态；`manualClosed/closedBy/closedReason/closedAt` 作为 `CLOSED_MANUALLY` 的必填审计字段。同步修改归档条件、人工关闭接口响应、退款详情、就诊概览和字段约束。若确实要保留 `FAILED_FINAL + manualClosed=true`，则需把它明确加入归档终态集合，并说明其与 `CLOSED_MANUALLY` 的差异和迁移条件。

## 问题 3：AI 用药建议到处方草稿的采纳闭环弱于检查/检验/处置建议，质量反馈和处方来源难以准确落表

- 问题描述：检查、检验、处置的 AI 建议有单条建议标识、确认/修改/拒绝决策、修改或拒绝原因、正式订单关联和质量反馈写入规则。用药建议虽然新增了独立接口和请求响应模型，但只要求处方创建时传入 `sourceAiRecordId`，并笼统说明“处方记录保存 AI 建议采纳状态”“医生修改建议药品或剂量时应在后续质量反馈中记录修改原因”。当前没有定义候选药品级 `suggestionItemId`、药品建议明细与处方明细的映射、采纳/修改/拒绝 DTO、修改原因必填规则、拒绝建议但不开方时是否只写反馈、以及自动生成质量反馈的触发点。后续实现无法可靠统计 AI 用药建议采纳率，也难以解释处方明细来自哪个 AI 候选项。
- 所在位置：`a_v13_design_v1.md` 的 `POST /api/ai/medication-suggest`、`POST /api/prescription/create`、`MedicationSuggestionRequest/Result`、`prescriptions` 字段表；对比 `AiOrderSuggestionDecision`、`OrderSuggestionConfirmation` 和医嘱创建接口的确认契约。
- 严重程度：一般
- 改进建议：为用药建议补充与医嘱建议同等级的确认契约，例如 `MedicationSuggestionDecision` 或处方创建 DTO 中的 `medicationSuggestionConfirmations`。每条候选药品建议应有稳定 `suggestionItemId`，处方明细应能记录来源建议项、采纳状态、修改原因、拒绝原因和风险处理说明；拒绝建议但不开方时应只写 AI 采纳反馈；从建议生成处方草稿或正式处方时应自动写入 `QualityFeedbackRecord`，并在处方详情中保留可审计来源。

## 问题 4：处方确认后的处方状态推进口径不够明确，`DOCTOR_CONFIRMED` 与 `PAYMENT_PENDING` 容易实现分歧

- 问题描述：处方状态枚举同时包含 `DOCTOR_CONFIRMED` 和 `PAYMENT_PENDING`，主流程阶段表写明“处方确认”会生成处方费并进入 `PRESCRIPTION_PENDING_PAYMENT`，处方确认接口也返回支付记录，但没有明确确认事务成功后 `Prescription.status` 应落为 `DOCTOR_CONFIRMED`、`PAYMENT_PENDING`，还是先后经历两个状态。若不同模块理解不同，患者处方列表、患者费用页、支付门禁和药房待发药判断会出现口径分裂，例如患者是否能支付应看处方 `DOCTOR_CONFIRMED` 还是 `PAYMENT_PENDING`，未支付撤回应从哪个状态发起。
- 所在位置：`a_v13_design_v1.md` 的主流程阶段“处方确认”、`PrescriptionStatus`、`Prescription` 描述、`POST /api/prescription/confirm`、患者处方查询契约、`prescriptions` 字段表。
- 严重程度：一般
- 改进建议：补充处方状态转移表，明确 `DRAFT -> AI_REVIEWED -> DOCTOR_CONFIRMED -> PAYMENT_PENDING -> PAID -> DISPENSING -> DISPENSED/RETURNED` 是否全部持久化。如果确认处方时同步生成费用，建议将确认后的可支付状态固定为 `PAYMENT_PENDING`，并将医生确认事实用 `confirmedAt/confirmedBy` 表达；或保留 `DOCTOR_CONFIRMED` 作为短暂事务内状态但不对外返回。同步更新处方确认响应、患者处方查询、费用生成、撤回/退款和可执行动作规则。

## 问题 5：多角色账号模型与员工档案 `roleType` 单值设计存在实现歧义

- 问题描述：身份权限模块支持一个账号具备多个角色、登录后选择当前激活角色；账号角色由 `RoleAssignment` 管理。但 `StaffProfile` 字段表只提供单值 `roleType`，管理端员工表单也把角色作为单字段表述。对于同时具备门诊医生、处置执行人员、收费员或管理权限的员工，究竟应建多个 `StaffProfile`、一个 `StaffProfile` 搭配多个 `RoleAssignment`，还是用单个 `roleType` 作为主角色并依赖账号角色授权，文档没有给出一致规则。该歧义会影响 JWT 中 `staffId/departmentId`、处置执行授权、医生代执行、管理端筛选和历史业务人员快照。
- 所在位置：`a_v13_design_v1.md` 的身份权限模块、`UserAccount`、`RoleAssignment`、`StaffProfile`、JWT claims、管理端账号/员工接口、管理端员工页面映射、`staff_profiles` 字段表。
- 严重程度：一般
- 改进建议：明确员工档案与账号角色的建模关系。若一个员工档案可承载多个业务角色，应把 `staff_profiles.roleType` 改为角色集合或资质集合，并定义与 `role_assignments` 的同步规则；若坚持单 `roleType`，应规定多岗位人员需要多个员工档案，并说明账号切换角色时如何选择对应 `staffId`、科室和授权范围。同步更新管理端员工表单、JWT claims、授权策略和历史快照规则。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一版问题 1 漏读了支付接口后面按业务类型展开的成功响应契约，不能再称为“仅有极简响应”。 | 接受。已将问题 1 改写为“已有分业务成功响应，但缺少统一补偿、幂等和刷新恢复语义”，并明确当前设计已覆盖 `visitCaseId`、候诊票、医技任务、处置任务、系统闭合记录、待发药记录等主要成功路径字段。 |
| 问题 1 的改进建议混入了当前设计已经覆盖的字段，会误导作者重复补充已有内容。 | 接受。已删除把已覆盖对象标识作为主要缺失的表述，改为要求补充公共响应外壳、`stateVersion`、`idempotentReplay`、`compensationPending`、`refreshTargets`、统一 409/幂等返回等剩余缺口。 |
| 问题 1 的严重程度需要重新评估。 | 接受。由于成功路径关键字段已存在，严重程度从“严重”调整为“一般”。该问题仍影响支付成功后的异常恢复和前端一致性，但不再构成主流程完全无法编码的缺口。 |
| 其余问题 2-5 证据成立，可保留。 | 接受。已保留退款状态、AI 用药建议采纳闭环、处方确认状态推进、多角色账号与员工单角色字段四项问题，并微调措辞以突出可落地实现歧义。 |
