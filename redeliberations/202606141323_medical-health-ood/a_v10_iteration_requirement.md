根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. **医生队列、叫号和接诊接口仍停留在接口名罗列，坐诊主入口无法直接编码**
   - 严重程度：严重
   - 所在位置：上一轮设计中“挂号候诊模块 / 门诊坐诊模块”、`RegistrationStatus`、医生端接口、边界矩阵相关位置。
   - 改进要求：为医生队列补充独立接口契约。至少定义队列列表请求参数（日期、科室、医生、状态、是否含过号）、队列项响应字段（queueTicketId、registrationId、visitCaseId、queueNo、患者摘要、预问诊摘要、状态、可执行动作）、叫号接口请求和响应、过号 / 重叫 / 接诊接口状态转移、并发叫号 409 规则、幂等规则、已支付退号或退款中记录的过滤规则，以及 `RegistrationStatus`、`QueueTicket.status`、`VisitCaseStage` 的同步更新关系。

2. **患者取药状态接口缺少可实现契约，与需求中的患者端取药查看不匹配**
   - 严重程度：一般
   - 所在位置：上一轮设计中 `DispenseRecord`、患者授权过滤视图、药房接口、前端页面映射相关位置。
   - 改进要求：补充 `GET /api/patient/dispenses` 和必要的详情接口契约。请求字段应包括 visitCaseId、prescriptionId、dispenseStatus、dateFrom、dateTo、分页；响应字段应包括 dispenseRecordId、prescriptionId、处方摘要、药品明细摘要、支付状态、发药状态、发药时间、药房备注、退药状态、退款摘要、可查看详情动作和不可见原因。明确患者只能查询本人数据，未支付处方不进入取药列表，已退药 / 部分退药 / 待退款状态如何展示。

3. **部分退药场景下处方状态枚举与流程描述不一致**
   - 严重程度：一般
   - 所在位置：上一轮设计中 `PrescriptionStatus`、`DispenseStatus`、药房退药接口、`pharmacy_return_records` 相关位置。
   - 改进要求：统一部分退药的状态表达。若核心范围不支持部分退药，应明确 `DispenseStatus.PARTIALLY_RETURNED` 和退药明细仅为扩展，不在当前 `prescriptionStatus` 中返回部分退药，接口对部分退药请求返回 409 或 501。若支持部分退药，应在 `PrescriptionStatus` 中增加 `PARTIALLY_RETURNED`，并同步处方列表 / 详情、患者处方视图、病案归档条件和退款联动规则。

4. **`VisitCaseStage` 只有枚举和零散引用，缺少可执行的阶段推进规则**
   - 严重程度：一般
   - 所在位置：上一轮设计中 `VisitCase`、`VisitCaseStage` 与归档条件、应用服务职责、支付成功响应、就诊概览和可执行动作相关位置。
   - 改进要求：补充 `VisitLifecyclePolicy` 的阶段推进表。按触发事件列出当前条件、目标 `VisitCaseStage`、是否允许回退、并行子流程优先级和刷新读模型规则。例如挂号支付成功进入 WAITING 或 REGISTERED 的取舍、叫号进入 WAITING / CONSULTING 的具体转换、存在未支付医嘱时进入 ORDERS_PENDING_PAYMENT、全部结果完成后进入 RESULTS_PENDING_REVIEW、诊断确认后进入 DIAGNOSIS_CONFIRMED、处方确认后进入 PRESCRIPTION_CONFIRMED、处方支付后进入 PHARMACY_PENDING、病历保存后进入 ARCHIVE_READY、归档后进入 ARCHIVED。

5. **账号启停接口与账号状态字段不匹配，管理端账号维护存在实现歧义**
   - 严重程度：轻微
   - 所在位置：上一轮设计中身份接口与 JWT 行为、管理端账号接口、`user_accounts` 与 `role_assignments` 字段表、前端鉴权与角色守卫相关位置。
   - 改进要求：将账号状态接口改为语义明确的状态更新接口，或明确 `/enabled` 只在 `ENABLED` / `DISABLED` 间切换。补充锁定 / 解锁规则、角色启停接口与账号启停接口的边界、默认角色被停用时的处理、已有 token 在账号停用或角色停用后的校验返回，以及前端账号页面表单字段和错误提示。

上一轮质询报告结论为 `LOCATED`，上述诊断问题均应视为可信并落实到新版 OOD 设计中。

## 历史迭代回顾

- 已解决的问题：早期关于核心实体字段、基础接口分组、身份认证入口、管理端基础资料维护、退款模型、挂号费支付门禁、病历草稿读取、费用查询、处置执行、药房记录生命周期、未定义处方状态、未定义归档状态、处方 AI 审核失败状态、收费员支付确认等问题在第 9 轮诊断中未继续出现，可认为已基本解决；本轮不要回退这些已形成的设计约束。
- 持续存在的问题：接口契约可直接编码性仍是反复问题，尤其是医生坐诊主入口、患者端查询视图和状态流转契约；状态枚举与流程描述一致性也多轮出现，需在本轮统一校验所有新增或调整的状态字段、接口响应和归档条件。
- 新发现的问题：第 9 轮新增聚焦医生队列/叫号/接诊的完整契约、患者取药状态查询契约、部分退药与处方状态一致性、`VisitCaseStage` 阶段推进表、账号状态更新语义。新版设计应优先补齐这些点，并确保前端页面映射、应用服务职责、字段表、接口响应和边界矩阵同步更新。

## 上一轮产出路径

/root/work/redeliberations/202606141323_medical-health-ood/a_v9_design_v1.md

## 用户需求

/root/work/redeliberations/202606141323_medical-health-ood/requirement.md
