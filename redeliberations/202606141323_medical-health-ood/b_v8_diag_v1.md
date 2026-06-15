# OOD 设计质量审查报告（第 8 轮）

## 问题 1：处方支付成功响应引用了不存在的处方状态，接口契约与状态机不一致

- 问题描述：患者支付接口在处方费支付成功时要求返回 `prescriptionStatus=PAID 或 PHARMACY_PENDING`，但处方状态枚举中没有 `PHARMACY_PENDING`。该值更像是 `VisitCaseStage` 的阶段，而不是 `PrescriptionStatus`。后端实现时会出现 DTO 枚举无法映射、前端状态判断口径不一致、药房待发药状态与处方状态混用的问题。
- 所在位置：`a_v8_design_v1.md` 第 178 行 `PrescriptionStatus` 枚举；第 264 行 `/api/payment/pay` 处方费支付成功响应。
- 严重程度：一般
- 改进建议：将支付成功响应中的 `prescriptionStatus` 改为已有处方状态，例如 `PAID` 或 `DISPENSING`，并单独返回 `visitStage=PHARMACY_PENDING` 或 `dispenseStatus=PENDING`；如果确实需要处方级“待药房处理”状态，应在 `PrescriptionStatus`、字段表、状态流转和药房接口中统一新增并解释该状态。

## 问题 2：已支付退号时的病案归档状态使用了未定义取值

- 问题描述：挂号状态机描述已支付未接诊退号退款成功后，将 `VisitCase.archiveStatus` 置为“不需归档或取消归档态”，但 `CaseArchiveStatus` 只定义了 `NOT_READY`、`READY`、`ARCHIVED`、`SUPPLEMENT_REQUIRED`、`SUPPLEMENTED`。字段表也只说明 `visit_cases.archiveStatus` 使用枚举，未提供可表示取消就诊无需归档的状态。实现时无法确定取消就诊的归档状态取值、病案列表过滤条件和患者历史展示规则。
- 所在位置：`a_v8_design_v1.md` 第 164 行挂号支付和取消状态；第 192 行 `CaseArchiveStatus`；第 508 行 `visit_cases` 字段表。
- 严重程度：一般
- 改进建议：为取消就诊补充明确状态，例如 `NOT_REQUIRED`、`CANCELLED` 或 `CLOSED_CANCELLED`，并同步更新 `CaseArchiveStatus`、`visit_cases.archiveStatus` 字段约束、病案归档接口、患者就诊历史和医生/病案待办过滤规则；或改为不创建 `CaseArchive`，但需要明确 `VisitCase.archiveStatus` 如何落库。

## 问题 3：处方 AI 审核失败路径引用了未定义状态

- 问题描述：处方创建接口说明自动 AI 审核失败时，处方保留“草稿或审核失败状态”，但 `PrescriptionStatus` 未定义审核失败状态。后续确认接口又要求无审核记录、审核失败、审核结果过期等返回 409。当前设计无法直接表达“审核调用失败但处方草稿仍存在”“审核结果解析失败”“审核失败后允许重试”这些不同情况，导致后端状态字段和前端按钮状态难以实现。
- 所在位置：`a_v8_design_v1.md` 第 178 行 `PrescriptionStatus`；第 338 行 `/api/prescription/create`；第 342-344 行 `/api/prescription/check` 与 `/api/prescription/confirm`。
- 严重程度：一般
- 改进建议：明确 AI 审核失败不进入处方状态、只通过 `AiInteractionRecord.callStatus/parseStatus` 表达，还是在 `PrescriptionStatus` 中新增 `AI_REVIEW_FAILED`。若采用前者，接口响应应返回 `status=DRAFT` 加 `aiReviewStatus=FAILED`；若采用后者，需要补充状态流转、重试审核、确认阻断和前端可执行动作规则。

## 问题 4：收费员费用详情声明支持“支付确认”，但缺少对应写接口

- 问题描述：费用详情接口的可执行动作包括“支付确认”，并且需求中挂号收费员可支撑收费、费用查询和日结；但当前写接口只有患者侧 `/api/payment/pay`，没有定义收费员或管理员为线下/模拟收费场景确认支付的接口。前端收费员工作台拿到“支付确认”动作后无法知道应调用哪个 API，也无法区分患者自助支付、收费员收款、管理员补录支付的权限和审计字段。
- 所在位置：`a_v8_design_v1.md` 第 262 行 `/api/payment/pay` 仅由患者调用；第 266-268 行收费员费用列表/详情与可执行动作；第 380-382 行日结接口只覆盖统计，不覆盖收款确认。
- 严重程度：一般
- 改进建议：新增收费员支付确认接口，例如 `POST /api/cashier/payments/{paymentRecordId}/confirm`，明确收款方式、收款员、模拟流水号、幂等号、状态校验、发票生成和后续业务事件；或明确 `/api/payment/pay` 可由 `CASHIER`/`ADMIN` 调用，并补充角色权限、审计字段和前端 API client 映射。

## 问题 5：部分核心查询接口仍过于概略，不能直接指导前端页面和后端 DTO 实现

- 问题描述：若干核心查询接口仅列出接口名或一句职责说明，缺少请求参数、响应字段、分页/筛选、状态权限和错误返回。例如医生列表/详情接口需要支撑患者挂号选择医生和可挂号时段，但设计未明确筛选字段、排班摘要、号源余量、挂号费和不可挂号原因；病历列表/详情接口也未明确 path/query 参数、返回字段、AI 草稿关联、正式病历状态和患者侧电子病历视图字段。相比文档中其他模块的细粒度契约，这些接口仍需要实现者二次设计。
- 所在位置：`a_v8_design_v1.md` 第 251 行医生列表/详情接口；第 288 行患者处方/取药/电子病历授权过滤视图；第 430 行病历列表/详情接口；第 474 行前端页面到接口映射。
- 严重程度：一般
- 改进建议：补充接口契约表，至少覆盖 `GET /api/doctor/list`、`GET /api/doctor/detail`、`GET /api/medical-record/list`、`GET /api/medical-record/detail`、`GET /api/patient/medical-records` 的请求字段、响应字段、分页规则、角色过滤、状态可见性和 403/404/409 场景；医生详情应返回排班和号源摘要，病历详情应返回正式病历结构化字段、归档状态、来源草稿和可执行动作。

