根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断与质询结果为 LOCATED，确认以下问题需要在第 7 轮 OOD 设计中修复：

1. **医技和处置任务的 `IN_PROGRESS` 状态缺少可调用进入路径**
   - 严重程度：一般
   - 问题位置：`检查、检验和处置状态` 中 `MedicalTechTaskStatus` 与处置状态说明；`应用服务与行为契约` 中 `MedicalTechApplicationService`；`医技端接口与 AI 初步报告`；`处置执行接口`；`核心表字段与关系设计` 中 `medical_tech_tasks`、`treatment_execution_tasks`。
   - 诊断结论：当前设计同时为医技任务和处置执行链路保留 `IN_PROGRESS`，服务职责中也提到“开始执行”，但接口契约只覆盖任务列表、接收任务、AI 初步报告、结果保存或执行记录保存，没有定义独立“开始执行”接口，也没有明确接收、AI 初步报告、结果保存或执行记录保存是否触发进入 `IN_PROGRESS`。同时 `medical_tech_tasks` 有 `startedAt`，但 `treatment_execution_tasks` 缺少对应字段，导致两类执行任务的状态推进、前端按钮、审计时间和并发校验口径不一致。
   - 改进建议：二选一收敛状态契约。若保留 `IN_PROGRESS`，补充医技和处置的开始执行接口，例如 `POST /api/medical-tech/tasks/start` 和 `POST /api/treatment/tasks/start`，明确请求字段、响应字段、状态前置条件、幂等规则、并发冲突规则，并为处置任务补充 `startedAt`。若教学范围不需要开始执行动作，则删除或弱化 `IN_PROGRESS`，明确接收后保持 `ACCEPTED`，保存最终结果或执行记录时直接进入 `COMPLETED`，并同步状态枚举、字段表和前端可执行动作。

2. **退款多阶段幂等与失败重试记录缺少持久化承载**
   - 严重程度：一般
   - 问题位置：`退款 / 退费` 状态说明；`POST /api/refunds/apply`、`POST /api/refunds/{refundId}/confirm`、`POST /api/refunds/{refundId}/process`、`GET /api/refunds/{refundId}`；`RefundApplicationService`；`核心表字段与关系设计` 中 `refund_records`。
   - 诊断结论：当前退款流程包含申请、确认、处理、失败重试、最终失败关闭等多个动作，且多个接口要求幂等号，退款详情响应还承诺返回状态流转和失败记录。但 `refund_records` 只有单一 `idempotencyKey`、`failedReason` 和 `processedAt`，无法同时承载申请幂等、确认幂等、处理幂等、关闭幂等，也无法保存多次可重试失败后的处理尝试历史。实现时会出现覆盖历史失败原因、无法按原幂等号查询原结果、无法支持新幂等号重试等问题。
   - 改进建议：补充最小可落库方案。优先新增 `refund_operation_logs` 或 `refund_process_attempts` 表，记录 `operationType`、`idempotencyKey`、`operatorId`、`requestSnapshot`、`resultStatus`、`failedReason`、`createdAt` 等字段，用于承载申请、确认、处理、关闭和失败重试历史；或在简化模型中至少拆分 `applyIdempotencyKey`、`confirmIdempotencyKey`、`lastProcessIdempotencyKey`，并明确失败历史只保留最近一次。若详情接口继续承诺“失败记录”和失败重试，推荐采用独立操作日志表。

## 历史迭代回顾

### 已解决的问题

- 第 1 轮：处方确认后状态与支付记录创建口径不一致的问题已在后续设计中通过确认后进入待支付、支付成功后推进等规则闭合。
- 第 1 轮：挂号过号后的候诊票状态与挂号状态同步规则已在后续设计中闭合。
- 第 1 轮：退款终态 `FAILED_FINAL` 且人工关闭缺少承载的问题已通过退款关闭状态或关闭字段规则闭合。
- 第 2 轮：AI 医嘱建议“撤销拒绝并重新采纳”缺少接口契约的问题已通过建议确认撤销接口与冲突规则闭合。
- 第 2 轮：退款最终失败人工关闭的角色口径不一致问题已在后续退款处理接口和权限说明中闭合。
- 第 2 轮：AI 处方审核降级或跳过确认时必填字段口径不一致问题已在处方确认规则、接口和异常矩阵中闭合。
- 第 2 轮：管理端 DTO 附录遗漏科室新增和编辑 DTO 的问题已闭合。
- 第 3 轮：`activeFlag` 组合唯一索引约束历史无效记录的问题已通过可落库的条件唯一方案闭合。
- 第 4 轮：检查、检验、处置订单支付成功后的订单状态口径不统一问题已闭合。
- 第 4 轮：退药、部分退药状态在处方、发药和退药记录之间不闭合的问题已闭合。
- 第 4 轮：核心字段表字段名与必填约束不一致的问题已闭合。
- 第 4 轮：发票补打状态与只增加补打次数的行为描述冲突问题已闭合。
- 第 5 轮：处方支付成功后的处方状态与药房待发药入口缺少明确联动规则的问题已闭合。
- 第 5 轮：退药退款业务类型口径不足的问题已闭合。

### 持续存在的问题

- 第 6 轮的两个问题均为当前仍需解决的问题：
  - 执行类任务的 `IN_PROGRESS` 入口、时间字段和并发校验口径仍需在状态机、接口、应用服务、字段表和前端动作中统一。
  - 退款多阶段幂等、失败重试历史和详情查询承载仍需通过操作日志、处理尝试表或明确的简化字段方案落地。

### 新发现的问题

- 本轮没有在第 6 轮问题之外新增新的问题类型。第 7 轮应集中修复上述两个已被质询确认的问题，不要重新打开已经闭合的历史问题，也不要引入超出教学门诊 OOD 范围的新业务复杂度。

## 迭代要求

1. 在新版 OOD 中显式修复执行任务状态契约问题，并确保以下位置保持一致：
   - 状态枚举和状态流转说明。
   - 医技任务接口。
   - 处置执行接口。
   - 应用服务职责。
   - 核心表字段与关系设计。
   - 边界与异常流程矩阵。
   - 前端可执行动作和按钮语义。

2. 在新版 OOD 中显式修复退款幂等和失败重试持久化问题，并确保以下位置保持一致：
   - 退款状态机。
   - 退款申请、确认、处理、关闭和详情接口。
   - `RefundApplicationService` 行为契约。
   - `refund_records` 与新增操作日志或处理尝试表的关系。
   - 幂等号唯一约束、原结果查询、失败重试和最终失败关闭规则。
   - 边界与异常流程矩阵。

3. 维持上一轮已经闭合的设计结论，不要回退：
   - 处方支付成功后由 `PaymentApplicationService` 将处方推进到 `PAID`。
   - 药房待发药入口按 `PrescriptionStatus=PAID` 派生，不预创建 `DispenseRecord`。
   - 退药退款复用原处方支付类型 `PRESCRIPTION`，并通过 `relatedReturnRecordId` 关联本次退药记录。
   - 支付成功后的检查、检验和处置订单状态规则、部分退药规则、字段表一致性、发票补打规则、AI 建议撤销接口、AI 处方审核降级字段、科室 DTO、条件唯一索引等历史修复不得被破坏。

## 上一轮产出路径

/root/work/redeliberations/202606150330_medical-health-ood-clean-continue/a_v6_design_v1.md

## 用户需求

/root/work/redeliberations/202606150330_medical-health-ood-clean-continue/requirement.md
