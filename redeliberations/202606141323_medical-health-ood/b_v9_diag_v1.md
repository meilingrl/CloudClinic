# OOD 设计质量审查报告（第 9 轮）

## 问题 1：医生队列、叫号和接诊接口仍停留在接口名罗列，坐诊主入口无法直接编码

- 问题描述：设计只把 `GET /api/doctor/queue`、`POST /api/doctor/queue/call`、`POST /api/consultation/start` 与初诊、诊断接口并列说明，但没有定义队列查询的筛选参数、队列项响应字段、叫号请求字段、过号 / 重叫 / 跳过规则、接诊状态校验、候诊票与挂号状态的同步返回、并发叫号冲突和幂等规则。坐诊链路是需求中的核心主流程入口；如果这些接口不明确，前端医生队列页、后端 `ConsultationApplicationService`、`QueueTicket` 状态机和 `VisitCaseStage` 推进都需要实现者重新设计。
- 所在位置：`a_v9_design_v1.md` 第 38-40 行“挂号候诊模块 / 门诊坐诊模块”，第 164 行 `RegistrationStatus`，第 302 行医生端接口， 第 559-561 行边界矩阵。
- 严重程度：严重
- 改进建议：为医生队列补充独立接口契约。至少应定义队列列表请求参数（日期、科室、医生、状态、是否含过号）、队列项字段（queueTicketId、registrationId、visitCaseId、queueNo、患者摘要、预问诊摘要、状态、可执行动作）、叫号接口请求和响应、过号 / 重叫 / 接诊接口状态转移、并发叫号 409 规则、已支付退号或退款中记录的过滤规则，以及 `RegistrationStatus`、`QueueTicket.status`、`VisitCaseStage` 的同步更新关系。

## 问题 2：患者取药状态接口缺少可实现契约，与需求中的患者端取药查看不匹配

- 问题描述：设计提到 `GET /api/patient/dispenses` 是患者取药查询的授权过滤视图，但正文没有定义该接口的请求字段、响应字段、详情入口、可见状态、退药状态展示和异常返回。已定义的 `GET /api/pharmacy/dispense/list` 是药房人员工作台接口，包含患者检索、库存校验、药房可执行动作等字段，不能直接作为患者端“取药状态查看”的契约。下游前端无法据此实现患者端取药状态、药房发药进度、退药后状态和处方关联展示。
- 所在位置：`a_v9_design_v1.md` 第 132 行 `DispenseRecord`，第 294 行患者授权过滤视图，第 376-380 行药房接口，第 484 行前端页面映射。
- 严重程度：一般
- 改进建议：补充 `GET /api/patient/dispenses` 和必要的详情接口契约。请求字段应包括 visitCaseId、prescriptionId、dispenseStatus、dateFrom、dateTo、分页；响应字段应包括 dispenseRecordId、prescriptionId、处方摘要、药品明细摘要、支付状态、发药状态、发药时间、药房备注、退药状态、退款摘要、可查看详情动作和不可见原因。明确患者只能查询本人数据，未支付处方不进入取药列表，已退药 / 部分退药 / 待退款状态如何展示。

## 问题 3：部分退药场景下处方状态枚举与流程描述不一致

- 问题描述：设计允许 `DispenseStatus.PARTIALLY_RETURNED`，并说明如果启用部分退药，需要生成明细级退款依据；同时又说退药后处方状态转为已退药或部分退药。但 `PrescriptionStatus` 只定义了 `RETURNED`，没有定义部分退药对应状态。药房退药接口响应还要求返回 `prescriptionStatus`，在部分退药启用时无法返回合法处方状态，导致处方列表、患者处方视图、药房视图和病案归档对部分退药的解释不一致。
- 所在位置：`a_v9_design_v1.md` 第 178 行 `PrescriptionStatus`，第 186 行 `DispenseStatus` 与退药描述，第 380 行药房退药接口，第 544 行 `pharmacy_return_records`。
- 严重程度：一般
- 改进建议：统一部分退药的状态表达。若核心范围不支持部分退药，应明确 `DispenseStatus.PARTIALLY_RETURNED` 和退药明细仅为扩展，不在当前 `prescriptionStatus` 中返回部分退药，接口对部分退药请求返回 409 或 501。若支持部分退药，应在 `PrescriptionStatus` 中增加 `PARTIALLY_RETURNED`，并同步处方列表 / 详情、患者处方视图、病案归档条件和退款联动规则。

## 问题 4：`VisitCaseStage` 只有枚举和零散引用，缺少可执行的阶段推进规则

- 问题描述：设计定义了 `VisitCaseStage` 枚举，并在支付、退号、处方支付等位置零散引用具体阶段，但没有给出从挂号支付成功、叫号、接诊、初诊保存、医嘱待支付、医技执行、结果回流、诊断确认、处方确认、处方支付、发药、病历保存、病案归档之间的完整阶段推进表。文档又要求前端以 `VisitCaseStage` 展示主进度，如果后端没有统一推进规则，不同应用服务可能各自设置阶段，导致前端进度、可执行动作、病案待办过滤和患者就诊历史展示不一致。
- 所在位置：`a_v9_design_v1.md` 第 86 行 `VisitCase`，第 154-160 行 `VisitCaseStage` 与归档条件，第 204-214 行应用服务职责，第 268 行支付成功响应，第 308-310 行就诊概览和可执行动作。
- 严重程度：一般
- 改进建议：补充 `VisitLifecyclePolicy` 的阶段推进表。按触发事件列出当前条件、目标 `VisitCaseStage`、是否允许回退、并行子流程优先级和刷新读模型规则。例如挂号支付成功进入 WAITING 或 REGISTERED 的取舍、叫号进入 WAITING / CONSULTING 的具体转换、存在未支付医嘱时进入 ORDERS_PENDING_PAYMENT、全部结果完成后进入 RESULTS_PENDING_REVIEW、诊断确认后进入 DIAGNOSIS_CONFIRMED、处方支付后进入 PHARMACY_PENDING、病历保存后进入 ARCHIVE_READY、归档后进入 ARCHIVED。

## 问题 5：账号启停接口与账号状态字段不匹配，管理端账号维护存在实现歧义

- 问题描述：管理端账号接口使用 `PATCH /api/admin/accounts/{id}/enabled` 表达启停，但账号表字段是 `accountStatus`，枚举包含 `ENABLED`、`DISABLED`、`LOCKED`；角色子表又有独立 `enabled`。当前设计没有说明该接口是修改账号整体状态、角色启停，还是只在 `ENABLED/DISABLED` 之间切换，也没有说明锁定账号如何解锁、默认角色失效如何处理、既有 token 的处理范围。管理端账号页面和后端授权实现容易产生不一致。
- 所在位置：`a_v9_design_v1.md` 第 236-244 行身份接口与 JWT 行为，第 414 行管理端账号接口，第 509-510 行 `user_accounts` 与 `role_assignments` 字段表，第 480-482 行前端鉴权与角色守卫。
- 严重程度：轻微
- 改进建议：将账号状态接口改为语义明确的状态更新接口，或明确 `/enabled` 只在 `ENABLED` / `DISABLED` 间切换。补充锁定 / 解锁规则、角色启停接口与账号启停接口的边界、默认角色被停用时的处理、已有 token 在账号停用或角色停用后的校验返回，以及前端账号页面表单字段和错误提示。
