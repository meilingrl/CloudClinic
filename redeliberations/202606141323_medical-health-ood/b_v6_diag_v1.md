# 质量审查报告（第 6 轮）

## 问题 1：门诊初诊记录和诊断确认缺少独立领域对象与落表设计，坐诊核心链路无法直接编码

- 问题描述：设计中存在 `/api/consultation/initial-save`、`/api/diagnosis/confirm`、AI 辅助诊断输入、就诊概览中的初诊和诊断摘要等契约，但核心抽象与字段表没有定义初诊记录、诊断记录或等价的持久化对象。当前仅在 `visit_cases` 中保留 `diagnosisText`，无法承载医生初诊记录所需的主诉、现病史、查体、初步判断、接诊时间、医生修改历史等信息，也无法稳定支撑 AI 辅助诊断、病历生成和病案归档读取。
- 所在位置：`应用服务与行为契约` 中 `ConsultationApplicationService`；`医生端与就诊概览接口` 中初诊保存和诊断确认接口；`核心表字段与关系设计` 中 `visit_cases` 表。
- 严重程度：严重
- 改进建议：补充 `ConsultationRecord` / `InitialConsultationRecord` 和 `DiagnosisRecord` 等对象，明确字段、状态、医生归属、与 `VisitCase` 的关系、保存/更新规则、历史修订策略和索引；同步细化初诊保存、诊断确认接口的请求响应字段，以及 AI 辅助诊断、病历生成、就诊概览从这些对象读取数据的规则。

## 问题 2：AI 病历草稿已要求落表，但缺少草稿读取和恢复接口

- 问题描述：文档要求 `MedicalRecordDraft` 必须落表，以支持医生刷新页面后继续编辑和比较 AI 原稿，但接口契约只定义了病历生成、正式保存、列表和详情，没有提供按 `draftId` 或 `visitCaseId` 读取未保存草稿的接口。前端长流程恢复规则也依赖后端状态恢复，缺少该接口会导致 AI 生成后未保存的草稿无法在刷新、切换设备或异常中断后恢复。
- 所在位置：`核心抽象与持久化边界` 中 `MedicalRecordDraft`；`病历与病案归档接口`；`前端结构设计` 的长流程恢复规则。
- 严重程度：一般
- 改进建议：补充 `GET /api/medical-record/drafts/{draftId}`、`GET /api/medical-record/drafts?visitCaseId=...` 或等价接口，明确草稿状态、编辑锁、医生权限、草稿过期或确认后的行为；在 `VisitOverview` 或 `AvailableAction` 中返回当前可恢复草稿摘要和跳转动作。

## 问题 3：退款终态与病案归档判定存在字段缺口

- 问题描述：设计规定病案归档允许退款处于成功、拒绝、取消或“最终失败且已人工关闭”的终态，但 `RefundRecord` 字段表没有人工关闭状态、关闭人、关闭原因、关闭时间等字段。仅凭 `FAILED_FINAL` 无法区分“仍需人工处理的最终失败”和“已人工关闭并可解释归档”的状态，`CaseArchivePolicy` 无法按文档规则实现可审计判断。
- 所在位置：`处方、支付、发药和发票状态` 中 `RefundStatus`；`VisitCase 总体阶段` 的归档条件；`核心表字段与关系设计` 中 `refund_records`；`边界与异常流程矩阵` 中退款失败。
- 严重程度：严重
- 改进建议：为 `RefundRecord` 增加 `manualClosed`、`closedBy`、`closedReason`、`closedAt` 或单独的 `CLOSED_MANUALLY` 状态；明确 `FAILED_FINAL` 是否一定等价于已关闭。同步更新归档条件、退款处理接口和退款详情响应，确保病案归档能判断并展示人工关闭依据。

## 问题 4：处方手动 AI 审核与处方确认之间的关联规则不够闭合

- 问题描述：处方创建支持不自动 AI 审核，后续可调用 `/api/prescription/check`，但接口契约没有明确当请求携带 `prescriptionId` 时是否必须把返回的 `aiRecordId` 写回 `Prescription.aiReviewRecordId`、如何更新处方状态、以及处方明细变更后如何使旧审核失效。确认接口又要求存在有效 `aiReviewRecordId`，但请求字段不包含审核记录 id，导致“创建草稿 -> 手动审核 -> 确认处方”的实现链路存在歧义。
- 所在位置：`处方接口` 中 `/api/prescription/create`、`/api/prescription/check`、`/api/prescription/confirm`；`PrescriptionApplicationService`；`prescriptions` 字段表。
- 严重程度：一般
- 改进建议：明确 `/api/prescription/check` 在传入 `prescriptionId` 时必须持久化 AI 审核记录并回写处方的 `aiReviewRecordId`、审核时间、审核基线版本或明细哈希；处方明细变更时清空或标记旧审核失效。确认接口应校验该基线版本，或允许显式传入 `aiReviewRecordId` 并校验其属于当前处方和最新明细。

## 问题 5：处置创建服务边界在接口和应用服务描述中不一致

- 问题描述：文档一方面定义 `TreatmentApplicationService` 负责处置申请、支付后任务生成、执行记录、撤回和退款；另一方面医生端接口把 `POST /api/orders/treatment/create` 与检查、检验一起归入 `OrderApplicationService` 的医嘱创建契约。字段表中处置订单又与执行任务、执行记录强绑定。该边界不一致会影响后端包结构、事务归属、事件触发和测试用例组织。
- 所在位置：`应用服务与行为契约` 中 `OrderApplicationService` 与 `TreatmentApplicationService`；`医生端与就诊概览接口` 中三个医嘱创建接口；`处置执行接口`；`核心表字段与关系设计` 中 `treatment_orders`、`treatment_execution_tasks`、`treatment_execution_records`。
- 严重程度：一般
- 改进建议：明确处置申请创建由哪个应用服务承载。可选方案是：`OrderApplicationService` 统一创建检查、检验、处置订单，`TreatmentApplicationService` 仅负责支付后的执行任务和执行记录；或者将处置创建接口迁移到 `TreatmentApplicationService`，并在医生端接口分组中单独说明。无论选择哪种，都应同步事务边界、费用生成、AI 建议确认写入和领域事件触发规则。

## 问题 6：前端路由树与后续页面映射存在不一致，管理端和收费员端实现入口不完整

- 问题描述：路由树列出了管理端部分入口，但后续“管理端页面与基础资料接口映射”又要求实现 `/admin/schedules`、`/admin/accounts` 等页面；收费员路由有 `/cashier/settlement`，接口契约却只给出 `/api/admin/payments/settlement`，未明确收费员是否可调用或是否应提供收费员路径。这会导致前端路由、菜单权限和 API client 分组在实现时需要重新决策。
- 所在位置：`前端结构设计` 的路由树；`管理端页面与基础资料接口映射`；`药房、收费和发票接口` 中日结接口。
- 严重程度：轻微
- 改进建议：补齐路由树中的 `/admin/schedules`、`/admin/accounts`，并明确 `/cashier/settlement` 对应的后端接口、授权角色和 API client 方法。若日结接口继续使用 `/api/admin/payments/settlement`，应说明收费员角色可访问该接口；否则补充 `/api/cashier/settlement` 等收费员端契约。
