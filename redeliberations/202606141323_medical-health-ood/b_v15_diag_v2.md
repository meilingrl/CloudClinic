# 质量审查诊断报告（v15）

## 审查覆盖结论

本轮按需求响应、逻辑一致性、可编码深度、接口完备性和异常边界五个方面复核了当前 OOD 设计，并对照了历史迭代反馈与上一轮质询。经核对，当前设计已覆盖患者端、门诊医生端、医技端、处置执行端、药房端、收费员端、管理端、AI 能力、支付退款、病历病案、质量反馈、前端路由与长流程恢复等主要落点；多数历史反馈中关于接口契约、字段级 ER、状态机、角色授权、异常补偿和前端映射的缺口已经有明确设计。

当前未发现会导致整体门诊闭环无法落地的系统性缺失。剩余问题主要集中在少数新增状态口径与枚举、字段约束之间没有完全收敛。这类问题虽然范围局部，但会直接影响 DTO 枚举、数据库约束、前端状态标签和质量统计口径，修复前不宜直接进入编码冻结。

## 问题 1：用药建议“忽略”决策与 AI 通用确认状态枚举不一致，接口响应和落库会出现非法状态或映射歧义

- 问题描述：设计允许 AI 用药建议决策提交 `IGNORED`，并多次要求该决策更新 `AiInteractionRecord.confirmationStatus`；但通用 `AiConfirmationStatus` 只定义了 `NOT_REQUIRED`、`PENDING_HUMAN_REVIEW`、`ACCEPTED`、`MODIFIED`、`REJECTED`，没有 `IGNORED`。同时独立确认接口响应字段包含 `confirmationStatus`，字段表也要求 `ai_interaction_records.confirmationStatus` 使用该枚举。实现者无法判断“全部忽略”“部分接受、部分忽略”“忽略后再次开方”应写入哪个合法确认状态，容易导致 DTO 枚举、数据库枚举、前端标签和质量反馈统计口径不一致。
- 所在位置：`a_v15_design_v1.md` 第 225 行 `AiConfirmationStatus`；第 257 行用药建议独立确认说明；第 395 行 `POST /api/ai/medication-suggest/{aiRecordId}/decisions`；第 553 行 `MedicationSuggestionConfirmation`；第 619 行 `medication_suggestion_decisions` 字段表；第 641 行 `ai_interaction_records` 字段表；第 643 行 `quality_feedback_records` 字段表；第 679 行异常流程。
- 严重程度：一般
- 改进建议：收敛两层状态模型。建议保留 `MedicationSuggestionDecision.decisionStatus=IGNORED` 作为明细决策状态，同时明确 `AiInteractionRecord.confirmationStatus` 的聚合映射规则，例如全部忽略映射为新增的 `IGNORED` 或 `NOT_REQUIRED`，部分接受/修改/拒绝/忽略映射为新增的 `PARTIALLY_HANDLED` 或固定为 `MODIFIED` 并在决策摘要中表达明细。若决定新增 `IGNORED`，需同步更新 `AiConfirmationStatus`、接口响应、AI 记录字段约束、前端展示标签和质量统计枚举。

## 问题 2：挂号补偿中的 `PAYMENT_CONFIRMED_QUEUE_PENDING` 被作为可返回挂号状态，但未进入状态机和表字段约束

- 问题描述：挂号详情补偿视图允许返回 `registrationStatus=PAYMENT_CONFIRMED_QUEUE_PENDING`，但 `RegistrationStatus` 枚举和 `registrations.status` 字段约束均未包含该取值。其他位置又要求候诊票缺失时 `VisitCase.stage=REGISTERED`、挂号状态可保持 `WAITING`，这会导致后端实体枚举、接口 DTO、前端判断和数据库约束对同一补偿状态产生两套表达。
- 所在位置：`a_v15_design_v1.md` 第 191 行 `RegistrationStatus`；第 309 行挂号详情补偿视图；第 329 行人工补建候诊票接口；第 607 行 `registrations` 字段表。
- 严重程度：一般
- 改进建议：明确该值是否是正式业务枚举。若只是前端展示口径，应删除 `registrationStatus=PAYMENT_CONFIRMED_QUEUE_PENDING`，统一返回已有 `RegistrationStatus.WAITING` 或固定的合法状态，并通过 `visitCaseStage=REGISTERED`、`queueTicketMissing=true`、`compensationPending=true` 表达补偿中。若希望作为正式状态，则必须补充到 `RegistrationStatus`、`registrations.status` 约束、支付成功状态流转、医生队列过滤、取消/退款规则和前端路由判断中。

## 问题 3：补偿状态 `queueCompensationStatus` 只有字段取值描述，缺少完整状态机和操作入口映射

- 问题描述：设计在 `visit_cases` 表中增加 `queueCompensationStatus`，并列出 `PENDING/RETRYING/FAILED/COMPLETED/MANUAL_CLOSED`，但正文对补偿重试、人工补建、人工退款取消之间如何更新该字段没有形成完整规则。尤其是人工补建成功、补建失败后转退号退款、退款成功进入 `CLOSED_CANCELLED`、无法补建但人工关闭补偿事项这几个路径，哪些写 `FAILED`、哪些写 `COMPLETED`、哪些写 `MANUAL_CLOSED` 不清楚。下游实现补偿异常列表、挂号详情补偿摘要和运维排查时会缺少一致依据。
- 所在位置：`a_v15_design_v1.md` 第 185 行 `REGISTERED` 补偿说明；第 309 行挂号详情补偿视图；第 329 行人工补建候诊票接口；第 609 行 `visit_cases` 字段表；第 653 行挂号候诊票补偿失败异常流程；第 703 行挂号费支付成功幂等说明。
- 严重程度：轻微
- 改进建议：补充 `QueueCompensationStatus` 状态机表，按触发事件列出状态转移和审计字段：支付成功开始补偿、自动重试、自动重试超过阈值、人工补建成功、人工补建失败、改走退号退款、退款成功取消就诊、人工关闭补偿事项。同步说明 `queueCompensationLastError`、重试次数、人工处理人、处理原因是否需要单独字段或补偿日志表，以及挂号详情和异常处理页如何读取这些字段。

## 问题 4：处方草稿删除允许进入 `DISCARDED` 内部终态，但处方状态枚举和表约束不包含该状态

- 问题描述：处方草稿删除接口说明“成功后处方进入 `WITHDRAWN` 或 `DISCARDED` 的内部草稿终态”，但 `PrescriptionStatus` 只包含 `DRAFT`、`AI_REVIEW_PENDING`、`AI_REVIEWED`、`PAYMENT_PENDING`、`PAID`、`DISPENSING`、`DISPENSED`、`WITHDRAWN`、`RETURNED`，`prescriptions.status` 字段也声明使用 `PrescriptionStatus` 且不包含其他派生状态。接口响应又固定返回 `prescriptionStatus=WITHDRAWN`。这会让实现者无法判断删除草稿时数据库是否允许保存 `DISCARDED`，还是只允许内部变量短暂使用，进而影响草稿列表过滤、幂等删除、质量反馈和前端状态展示。
- 所在位置：`a_v15_design_v1.md` 第 207 行 `PrescriptionStatus`；第 253 行处方草稿撤回说明；第 477 行 `DELETE /api/prescription/{prescriptionId}` / discard 接口；第 628 行 `prescriptions` 字段表；第 677 行处方草稿编辑和撤回异常流程。
- 严重程度：一般
- 改进建议：将删除草稿终态收敛为单一可落库状态。若设计意图是业务表只保存 `WITHDRAWN`，应删除 `DISCARDED` 表述，或明确 `DISCARDED` 仅是前端动作名/接口语义，不得写入 `prescriptions.status`。若确实需要区分“草稿丢弃”和“已确认处方撤回”，则补充 `PrescriptionStatus.DISCARDED`，并同步更新字段表、处方列表过滤、详情状态、幂等删除、撤回接口分支和前端标签。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一轮报告缺少对需求响应充分度、整体深度和完整性的显式覆盖，只列出局部状态问题。 | 已补充“审查覆盖结论”，按任务要求说明已核对患者端、医生端、医技端、药房端、收费/管理端、AI、病历病案、支付退款、异常补偿和前端长流程恢复等范围，并明确当前未发现整体闭环级严重缺口，剩余为局部状态口径问题。 |
| 上一轮报告遗漏了处方草稿删除状态与 `PrescriptionStatus`、`prescriptions.status` 不一致的问题。 | 质询成立。已新增“问题 4”，指出 `DISCARDED` 作为处方草稿终态被接口描述引用，但未进入处方状态枚举和表字段约束，并给出收敛为 `WITHDRAWN` 或补充正式枚举两种修复路径。 |
| 建议对全文中接口返回状态、流程临时状态、字段表枚举、实体状态机做一致性扫描。 | 已基于状态机、接口契约、字段表和异常流程重新扫描本轮新增及历史高风险状态口径。除本报告列出的 4 项外，未发现同等级的新增状态/枚举落库不一致问题；部分复杂状态如部分退药、AI 审核失败、退款人工关闭、正式病历草稿拆分等已在设计中通过独立视图状态或字段约束收敛。 |
