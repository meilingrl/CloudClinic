# 质量审查报告

## 历史迭代反馈闭合核对

第 5 轮反馈中的两项持续问题已闭合：

- 处方支付成功后的处方状态与药房待发药入口：文档已明确处方支付成功后由 `PaymentApplicationService` 将处方唯一推进到 `PAID`，不预创建 `DispenseRecord`，药房列表按 `PrescriptionStatus=PAID` 派生待发药入口，并同步到支付接口、药房列表、字段表和异常矩阵。
- 退药退款业务类型：文档已明确退药退款复用原处方支付类型 `PRESCRIPTION`，通过 `relatedReturnRecordId` 关联本次退药记录，并在退款申请接口、药房退药接口、字段表和归档规则中统一。

## 新增质量问题

### 1. 医技和处置任务的 `IN_PROGRESS` 状态缺少可调用进入路径

- 问题描述：文档为 `MedicalTechTaskStatus` 和处置执行链路都设计了 `IN_PROGRESS` 状态，并在服务职责中提到“开始执行”；但接口契约只提供任务列表、接收任务和结果/执行记录保存接口，没有定义“开始执行”接口，也没有明确是否由接收动作直接进入 `IN_PROGRESS`，或由 AI 初步报告/结果保存自动推进。字段表中 `medical_tech_tasks` 有 `startedAt`，但处置执行任务字段表没有 `startedAt`，进一步导致两类任务的状态推进和审计口径不一致。下游编码时无法稳定实现任务按钮、状态机、时间字段和并发校验。
- 所在位置：`检查、检验和处置状态` 中 `MedicalTechTaskStatus` 与处置状态说明；`应用服务与行为契约` 中 `MedicalTechApplicationService`；`医技端接口与 AI 初步报告`；`处置执行接口`；`核心表字段与关系设计` 中 `medical_tech_tasks`、`treatment_execution_tasks`。
- 严重程度：一般
- 改进建议：二选一收敛状态契约。若保留 `IN_PROGRESS`，补充 `POST /api/medical-tech/tasks/start` 和 `POST /api/treatment/tasks/start`，明确请求字段、响应字段、状态前置条件、幂等和并发冲突，并为处置任务补充 `startedAt`。若教学范围不需要开始执行动作，则删除或弱化 `IN_PROGRESS`，明确接收后保持 `ACCEPTED`，保存最终结果/执行记录时直接进入 `COMPLETED`，并同步状态枚举、字段表和前端可执行动作。

### 2. 退款多阶段幂等与失败重试记录缺少持久化承载

- 问题描述：退款流程包含申请、确认、处理、失败重试、最终失败关闭等多个动作，每个接口都要求幂等号；退款详情响应还承诺返回状态流转和失败记录。但 `refund_records` 只有一个 `idempotencyKey`、一个 `failedReason` 和一个 `processedAt`，无法同时承载申请幂等、确认幂等、处理幂等、关闭幂等，也无法保留多次可重试失败后的处理尝试历史。实现时要么覆盖历史失败原因，要么无法按“同一退款幂等号查询原结果 / 新幂等号重试”稳定判断。
- 所在位置：`退款 / 退费` 状态说明；`POST /api/refunds/apply`、`POST /api/refunds/{refundId}/confirm`、`POST /api/refunds/{refundId}/process`、`GET /api/refunds/{refundId}`；`RefundApplicationService`；`核心表字段与关系设计` 中 `refund_records`。
- 严重程度：一般
- 改进建议：补充最小可落库方案。可将 `refund_records.idempotencyKey` 明确限定为申请幂等号，并新增 `refund_operation_logs` 或 `refund_process_attempts` 表记录 operationType、idempotencyKey、operatorId、requestSnapshot、resultStatus、failedReason、createdAt；或在 `refund_records` 至少拆分 `applyIdempotencyKey`、`confirmIdempotencyKey`、`lastProcessIdempotencyKey`，并说明失败历史只保留最近一次。若要满足详情接口中的“失败记录”和失败重试，推荐使用独立操作日志表。
