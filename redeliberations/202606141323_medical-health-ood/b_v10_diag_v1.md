# 质量审查诊断报告（v10）

## 问题 1：医生叫号“同医生同日最多一个未接诊 CALLED 票”的并发兜底不可落库实现

- 问题描述：设计要求同一医生同一队列日期最多存在一个未接诊的 `CALLED` 候诊票，并声称通过状态条件更新、队列版本、应用层检查和索引兜底处理并发。但字段表只定义了 `queueDate + doctorId + queueNo` 唯一约束，以及普通索引 `queueDate,doctorId,status,visitCaseId`，没有能约束“同医生同日当前 CALLED 票唯一”的有效标记、生成列或锁定资源。两个并发请求分别叫号不同 `WAITING` 行时，单行状态条件更新都可能成功，普通索引不能阻止同时出现两个 `CALLED` 票。该缺口会直接影响医生坐诊主入口的状态正确性。
- 所在位置：`a_v10_design_v1.md` 第 338 行叫号接口约束；第 559 行 `queue_tickets` 字段与索引；第 603 行叫号并发异常流程；第 639 行并发控制说明。
- 严重程度：严重
- 改进建议：为当前叫号唯一性补充可落库方案，例如在 `queue_tickets` 增加 `activeCalledFlag` 或 MySQL 生成列 `activeCalledDoctorDate = CASE WHEN status='CALLED' THEN doctorId/date ELSE NULL END` 并建立 `queueDate + doctorId + activeCalledFlag` 唯一索引；或引入 `doctor_queue_locks` / `doctor_work_sessions` 表按医生日期行级锁串行化叫号。同步更新字段表、并发设计和 409 错误返回。

## 问题 2：检查、检验、处置支付成功后的订单状态口径不一致

- 问题描述：`ClinicalOrderStatus` 同时包含 `PAID` 和 `TASK_CREATED`。状态说明中写“检查和检验支付成功后进入已支付并生成医技任务”，但后文又规定支付成功创建任务后将订单推进为 `TASK_CREATED`；处置支付成功也从 `PAYMENT_PENDING` 直接推进到 `TASK_CREATED` 或 `COMPLETED`。这会让后端 DTO、医技任务查询、患者处置记录和归档判断无法确定支付成功后的订单状态真相到底是 `PAID` 还是 `TASK_CREATED`。
- 所在位置：`a_v10_design_v1.md` 第 190 行 `ClinicalOrderStatus` 与支付后描述；第 192 行医技任务创建后订单推进规则；第 194 行处置支付成功后的订单推进规则；第 402 行医技任务列表要求返回支付状态、任务状态和订单状态。
- 严重程度：一般
- 改进建议：明确 `PAID` 是否只是瞬时状态。如果支付成功即同步创建任务，建议将检查/检验/需执行处置的持久订单状态统一为 `TASK_CREATED`，支付事实由 `PaymentStatus.PAID` 表达；若保留 `PAID`，则补充 `PAID -> TASK_CREATED` 的异步补偿状态、可见窗口、接口返回规则和任务列表过滤规则。

## 问题 3：挂号和候诊票的 `FINISHED` 终态没有触发事件和落库规则

- 问题描述：设计定义了 `RegistrationStatus.FINISHED` 和 `QueueTicketStatus.FINISHED`，医生队列接口也允许查询 `FINISHED`，字段表同样保留 `finishedAt`。但主流程阶段推进表、接诊接口、病历保存、病案归档和异常矩阵都没有说明何时把挂号和候诊票从 `CONSULTING` 推进到 `FINISHED`，也没有定义 `finishedAt` 的写入时机。实现者无法判断是诊断确认、处方结束、病历保存、归档还是医生手动结束就诊触发该终态。
- 所在位置：`a_v10_design_v1.md` 第 84 行 `QueueTicketStatus`；第 186 行 `RegistrationStatus`；第 344 行接诊接口只推进到 `CONSULTING`；第 336 行医生队列允许 `FINISHED` 查询；第 559 行候诊票字段包含 `finishedAt`；第 160-178 行阶段推进表未定义挂号/候诊结束事件。
- 严重程度：一般
- 改进建议：补充“结束接诊/完成就诊”事件或明确由病历保存、病案归档自动回写。需要定义触发条件、接口或应用服务职责、`RegistrationStatus.FINISHED`、`QueueTicketStatus.FINISHED`、`finishedAt`、医生队列过滤和患者挂号历史展示规则。

## 问题 4：退药状态与退款闭合的边界不清，可能导致发药流程提前被视为闭合

- 问题描述：设计要求退药事实写入后创建或建议退款，同时又规定 `DispenseRecord` 在库存回补和退款申请创建完成时进入 `RETURNED`。但主流程阶段和归档条件又要求“退药闭合”且退款未闭合时保持阻断。若 `RETURNED` 在退款仍处于 `APPLIED`、`PROCESSING` 或 `FAILED_RETRYABLE` 时已经落库，患者取药状态、病案完整性检查和 `VisitLifecyclePolicy` 很容易把发药/退药子流程误判为已闭合，只剩另一个退款阻断规则兜底，状态语义不够清晰。
- 所在位置：`a_v10_design_v1.md` 第 174 行发药或退药闭合阶段规则；第 182 行归档条件要求有效支付无待处理退款；第 208 行 `DispenseStatus` 退药流转；第 422 行药房退药接口；第 619 行退药异常流程。
- 严重程度：一般
- 改进建议：拆清退药事实状态和退款状态的组合语义。建议 `DispenseStatus.RETURN_REQUESTED` 保持到退药审核、库存回补和退款终态均满足，`RETURNED` 只表示整张退药业务闭合；或在 `DispenseRecord` / `PharmacyReturnRecord` 增加明确的 `refundClosureStatus`，并在 `VisitLifecyclePolicy`、患者取药视图和归档检查中统一使用该组合状态。

## 问题 5：患者处方查询视图仍缺少独立契约，页面映射依赖“复用”表述

- 问题描述：患者取药和患者电子病历接口已经给出了字段级契约，但患者处方接口只在一行中说明是授权过滤视图，并在前端映射中写调用 `/api/patient/prescriptions` 和处方详情。虽然通用 `/api/prescription/list`、`/api/prescription/detail` 支持患者角色，但没有明确 `/api/patient/prescriptions` 的请求字段、响应裁剪字段、未支付/已撤回/退药中处方可见性、患者侧风险提示可见范围和详情路径。下游前端仍需要自行推断患者处方页 DTO。
- 所在位置：`a_v10_design_v1.md` 第 322 行患者授权过滤视图概述；第 396-398 行通用处方列表/详情；第 526 行患者处方页页面映射。
- 严重程度：轻微
- 改进建议：仿照 `GET /api/patient/dispenses` 和 `GET /api/patient/medical-records` 补充 `GET /api/patient/prescriptions` 与患者处方详情的专用契约，明确筛选字段、响应字段、本人过滤、状态可见性、AI 审核摘要裁剪、支付与发药摘要、退药/退款摘要和错误码；或明确前端必须直接调用通用 `/api/prescription/list/detail`，取消 `/api/patient/prescriptions` 别名以减少歧义。
