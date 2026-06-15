根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断结论已被质询报告确认，质询结果为 LOCATED。本轮应重点修复以下已定位问题：

1. **门诊初诊记录和诊断确认缺少独立领域对象与落表设计，坐诊核心链路无法直接编码。**
   - 严重程度：严重
   - 所在位置：应用服务与行为契约中的 `ConsultationApplicationService`；医生端与就诊概览接口中的初诊保存和诊断确认接口；核心表字段与关系设计中的 `visit_cases` 表。
   - 改进建议：补充 `ConsultationRecord` / `InitialConsultationRecord` 和 `DiagnosisRecord` 等对象，明确字段、状态、医生归属、与 `VisitCase` 的关系、保存/更新规则、历史修订策略和索引；同步细化初诊保存、诊断确认接口的请求响应字段，以及 AI 辅助诊断、病历生成、就诊概览从这些对象读取数据的规则。

2. **AI 病历草稿已要求落表，但缺少草稿读取和恢复接口。**
   - 严重程度：一般
   - 所在位置：核心抽象与持久化边界中的 `MedicalRecordDraft`；病历与病案归档接口；前端结构设计的长流程恢复规则。
   - 改进建议：补充 `GET /api/medical-record/drafts/{draftId}`、`GET /api/medical-record/drafts?visitCaseId=...` 或等价接口，明确草稿状态、编辑锁、医生权限、草稿过期或确认后的行为；在 `VisitOverview` 或 `AvailableAction` 中返回当前可恢复草稿摘要和跳转动作。

3. **退款终态与病案归档判定存在字段缺口。**
   - 严重程度：严重
   - 所在位置：处方、支付、发药和发票状态中的 `RefundStatus`；`VisitCase` 总体阶段的归档条件；核心表字段与关系设计中的 `refund_records`；边界与异常流程矩阵中的退款失败。
   - 改进建议：为 `RefundRecord` 增加 `manualClosed`、`closedBy`、`closedReason`、`closedAt` 或单独的 `CLOSED_MANUALLY` 状态；明确 `FAILED_FINAL` 是否一定等价于已关闭。同步更新归档条件、退款处理接口和退款详情响应，确保病案归档能判断并展示人工关闭依据。

4. **处方手动 AI 审核与处方确认之间的关联规则不够闭合。**
   - 严重程度：一般
   - 所在位置：处方接口中的 `/api/prescription/create`、`/api/prescription/check`、`/api/prescription/confirm`；`PrescriptionApplicationService`；`prescriptions` 字段表。
   - 改进建议：明确 `/api/prescription/check` 在传入 `prescriptionId` 时必须持久化 AI 审核记录并回写处方的 `aiReviewRecordId`、审核时间、审核基线版本或明细哈希；处方明细变更时清空或标记旧审核失效。确认接口应校验该基线版本，或允许显式传入 `aiReviewRecordId` 并校验其属于当前处方和最新明细。

5. **处置创建服务边界在接口和应用服务描述中不一致。**
   - 严重程度：一般
   - 所在位置：应用服务与行为契约中的 `OrderApplicationService` 与 `TreatmentApplicationService`；医生端与就诊概览接口中的三个医嘱创建接口；处置执行接口；核心表字段与关系设计中的 `treatment_orders`、`treatment_execution_tasks`、`treatment_execution_records`。
   - 改进建议：明确处置申请创建由哪个应用服务承载。可选方案是：`OrderApplicationService` 统一创建检查、检验、处置订单，`TreatmentApplicationService` 仅负责支付后的执行任务和执行记录；或者将处置创建接口迁移到 `TreatmentApplicationService`，并在医生端接口分组中单独说明。无论选择哪种，都应同步事务边界、费用生成、AI 建议确认写入和领域事件触发规则。

6. **前端路由树与后续页面映射存在不一致，管理端和收费员端实现入口不完整。**
   - 严重程度：轻微
   - 所在位置：前端结构设计的路由树；管理端页面与基础资料接口映射；药房、收费和发票接口中的日结接口。
   - 改进建议：补齐路由树中的 `/admin/schedules`、`/admin/accounts`，并明确 `/cashier/settlement` 对应的后端接口、授权角色和 API client 方法。若日结接口继续使用 `/api/admin/payments/settlement`，应说明收费员角色可访问该接口；否则补充 `/api/cashier/settlement` 等收费员端契约。

## 历史迭代回顾

- 已解决的问题：早期关于接口契约整体缺失、核心实体只有概念描述、就诊主线状态过粗、预问诊与挂号绑定、应用服务边界不足、异常流程矩阵、AI 能力契约、前端 OOD 深度、基础资料治理、病案归档与就诊概览接口、处置执行入口、处方列表详情、医技 AI 报告、患者端处置/发票入口、多角色认证、管理端基础资料 CRUD、用药建议、药房接口、质量反馈入口、字段级 ER、统一退款模型、医生个人处方模板、候诊票约束、挂号费支付、医技任务状态、MySQL 唯一约束、处方确认前 AI 审核策略、管理端接口分组映射等问题，在当前第 6 轮反馈中未再作为主要缺陷出现，说明大部分已完成或至少不再是当前阻塞项。

- 持续存在的问题：字段级落表与状态判定仍是反复出现的高风险主题，本轮集中表现为初诊/诊断记录缺表、退款人工关闭字段缺口、处方 AI 审核回写缺少基线约束。应用服务边界也在多轮中反复出现，本轮表现为处置申请到底归属 `OrderApplicationService` 还是 `TreatmentApplicationService` 未闭合。前端路由与接口映射仍存在局部不一致，需要避免只补文字而未同步路由、权限和 API client。

- 新发现的问题：本轮新增聚焦于坐诊核心链路中的初诊记录与诊断记录持久化、AI 病历草稿恢复接口、退款失败人工关闭对归档的可审计依据、手动处方 AI 审核与确认的关联闭环、处置创建服务边界统一、管理端/收费员端路由入口补齐。

## 上一轮产出路径

/root/work/redeliberations/202606141323_medical-health-ood/a_v6_design_v1.md

## 用户需求

/root/work/redeliberations/202606141323_medical-health-ood/requirement.md
