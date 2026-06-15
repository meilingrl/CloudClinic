根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断报告与质询报告结论为 LOCATED，本轮需要重点修复以下质量问题：

1. **处方支付成功响应引用了不存在的处方状态**
   - 严重程度：一般
   - 所在位置：上一轮产出中 `PrescriptionStatus` 枚举，以及 `/api/payment/pay` 处方费支付成功响应。
   - 改进要求：统一处方状态、就诊阶段和发药状态的表达。不得在 `prescriptionStatus` 中返回未定义状态。建议将处方支付成功后的处方状态限定为已定义枚举，例如 `PAID` 或 `DISPENSING`，并另行返回 `visitStage=PHARMACY_PENDING` 或 `dispenseStatus=PENDING`。若确需新增处方级待药房处理状态，必须同步更新枚举、字段表、状态流转、药房接口和前端动作规则。

2. **已支付退号时的病案归档状态使用了未定义取值**
   - 严重程度：一般
   - 所在位置：上一轮产出中挂号支付和取消状态、`CaseArchiveStatus`、`visit_cases.archiveStatus` 字段表。
   - 改进要求：为取消就诊或无需归档场景补充明确、可落库的归档状态，例如 `NOT_REQUIRED`、`CANCELLED` 或等价状态，并同步更新 `CaseArchiveStatus`、字段约束、病案归档接口、患者就诊历史展示和医生/病案待办过滤规则。若选择不创建 `CaseArchive`，仍必须明确 `VisitCase.archiveStatus` 的落库策略。

3. **处方 AI 审核失败路径引用了未定义状态**
   - 严重程度：一般
   - 所在位置：上一轮产出中 `PrescriptionStatus`、`/api/prescription/create`、`/api/prescription/check` 与 `/api/prescription/confirm`。
   - 改进要求：明确 AI 审核失败由独立 AI 交互记录状态表达，还是进入处方状态机。若使用独立状态，应保持 `PrescriptionStatus=DRAFT` 并通过 `aiReviewStatus=FAILED`、`AiInteractionRecord.callStatus/parseStatus` 等字段表达失败；同时补充重试审核、确认阻断、错误返回、前端按钮状态和审计规则。若新增处方状态，必须同步补齐状态流转和接口契约。

4. **收费员费用详情声明支持“支付确认”，但缺少对应写接口**
   - 严重程度：一般
   - 所在位置：上一轮产出中 `/api/payment/pay`、收费员费用列表/详情、日结接口。
   - 改进要求：新增收费员或管理员线下/模拟收款确认接口，例如 `POST /api/cashier/payments/{paymentRecordId}/confirm`，明确收款方式、收款员、模拟流水号、幂等号、状态校验、发票生成、业务事件和审计字段；或明确现有支付接口可由 `CASHIER`/`ADMIN` 调用，并补充角色权限、审计字段和前端 API client 映射。

5. **部分核心查询接口仍过于概略，不能直接指导前端页面和后端 DTO 实现**
   - 严重程度：一般
   - 所在位置：上一轮产出中医生列表/详情接口、患者处方/取药/电子病历视图、病历列表/详情接口、前端页面到接口映射。
   - 改进要求：补充接口契约表，至少覆盖 `GET /api/doctor/list`、`GET /api/doctor/detail`、`GET /api/medical-record/list`、`GET /api/medical-record/detail`、`GET /api/patient/medical-records` 的请求字段、响应字段、分页规则、角色过滤、状态可见性、错误场景和可执行动作。医生详情应返回排班和号源摘要；病历详情应返回正式病历结构化字段、归档状态、来源草稿和可执行动作。

## 历史迭代回顾

- 已解决的问题：早期反馈中关于接口契约整体缺失、核心实体字段不足、主流程状态过粗、预问诊绑定、应用服务边界、AI 能力契约、前端结构设计、管理端基础资料、退款模型、挂号费门禁、正式病历与草稿拆分、药房待发药生命周期等问题，在后续版本中已大幅补充，本轮组件 B 未继续作为主要问题提出。
- 持续存在的问题：接口契约细度不足仍以局部形式存在，尤其集中在医生查询、病历查询和患者电子病历视图；状态枚举与接口响应、流程描述之间的一致性也仍需重点校准。
- 新发现的问题：本轮新增或明确指出三个状态/枚举不一致问题，包括处方支付成功响应的未定义处方状态、退号归档未定义状态、处方 AI 审核失败未定义状态；同时指出收费员支付确认写接口缺失。

## 上一轮产出路径

/root/work/redeliberations/202606141323_medical-health-ood/a_v8_design_v1.md

## 用户需求

/root/work/redeliberations/202606141323_medical-health-ood/requirement.md
