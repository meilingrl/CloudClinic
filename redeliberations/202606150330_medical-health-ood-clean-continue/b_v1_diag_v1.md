# OOD 设计质量审查报告（第 1 轮）

## 总体判断

待审查 OOD 设计总体上充分响应了需求中“教学演示平台、完整门诊闭环、Spring Boot 3 + Vue 3、AI 作为辅助且需人工确认、检查检验/处置/支付/发药/病历病案归档”等核心要求。文档已经从模块边界、核心实体、状态机、REST 接口、前端路由、异常流程和字段表多个层面展开，深度明显超过普通架构级 OOD 草案，基本可支撑后续详细设计和分模块编码。

本轮未发现会整体推翻方案的严重事实错误或主流程缺失。主要问题集中在少数接口、状态和字段表之间的契约不一致；这些问题不需要扩大范围，但若不收敛，会导致前后端 DTO、JPA 实体和状态机实现时出现口径分裂。

## 问题 1：患者质量反馈查询接口被前端映射引用，但接口契约未正式定义

**所在位置**：`质量反馈接口`、`前端结构设计` 中患者质量反馈页到接口映射、`修订说明（v5）` 关于质量反馈入口拆分的说明。

**严重程度**：一般。

**问题描述**：文档在管理端质量反馈接口说明中明确要求患者、医生、医技端分别走各自授权入口，并在前端页面映射中让患者质量反馈页调用 `/api/quality/patient-feedbacks`。但正式接口列表只定义了 `POST /api/quality/patient-feedback`，没有单独定义 `GET /api/quality/patient-feedbacks` 的请求字段、响应字段、权限过滤和状态规则。修订说明中也声称已经拆分患者入口，但正文契约没有闭合。

这会影响患者端质量反馈列表页和 `qualityApi` 的直接编码：后端开发者无法判断该 GET 接口是否应按 `visitCaseId`、`feedbackType`、日期范围和分页查询，返回是否包含处理状态、可编辑标志、评分、评价文本等字段。

**改进建议**：在 `质量反馈接口` 小节最小补充一个 `GET /api/quality/patient-feedbacks` 契约，明确：

- 调用角色为患者；
- 请求字段包括 `visitCaseId`、`feedbackType`、`dateFrom`、`dateTo`、分页；
- 响应字段包括 `feedbackId`、`visitCaseId`、`feedbackType`、`score`、`commentText`、`createdAt`、`editableUntil`、`可编辑标志`、`处理状态`；
- 权限规则为只能查询本人反馈。

## 问题 2：处方状态机与处方确认接口返回状态存在口径不一致

**所在位置**：`处方、支付、发药和发票状态`、`处方接口` 中 `POST /api/prescription/confirm`、`核心表字段与关系设计` 中 `prescriptions` 表。

**严重程度**：一般。

**问题描述**：状态机定义了 `PrescriptionStatus` 包括 `DOCTOR_CONFIRMED`、`PAYMENT_PENDING`、`PAID` 等状态，并说明“禁止未确认处方支付”。但 `POST /api/prescription/confirm` 的响应同时包含“处方状态、支付记录”，没有明确医生确认后处方最终停在 `DOCTOR_CONFIRMED` 还是立即进入 `PAYMENT_PENDING`。字段表中 `prescriptions.paymentRecordId` 又暗示确认处方会生成费用记录，但没有说明生成费用后处方状态是否同步变为 `PAYMENT_PENDING`。

该不一致会影响支付列表、药房待发药列表和处方详情页的判断逻辑。若有人按 `DOCTOR_CONFIRMED` 等待另一个“生成费用”动作，流程会断；若有人按 `PAYMENT_PENDING` 实现，则 `DOCTOR_CONFIRMED` 可能只成为瞬时状态或根本不会持久化。

**改进建议**：在处方确认规则中明确一个最小状态口径：医生确认成功后在同一事务内创建 `PaymentRecord(PRESCRIPTION, prescriptionId)`，处方持久状态进入 `PAYMENT_PENDING`；`DOCTOR_CONFIRMED` 可作为领域事件/审计时间点，或若必须落表，则说明它是确认成功、费用生成前的短暂内部状态，不作为前端可停留状态。同步更新处方列表、详情和字段表说明。

## 问题 3：挂号过号后的候诊票状态与挂号状态同步规则不够可实现

**所在位置**：`主流程与子流程状态机` 中医生队列状态同步规则、`医生端与就诊概览接口` 中叫号/过号/重叫接口、`核心表字段与关系设计` 中 `registrations` 和 `queue_tickets`。

**严重程度**：一般。

**问题描述**：文档给 `QueueTicketStatus` 定义了 `PASSED`，过号接口也要求仅 `CALLED` 状态可过号并释放当前叫号占用。但同步规则写到“过号将候诊票置为 `PASSED` 并增加过号次数，挂号状态回到可重叫的等待语义”。`RegistrationStatus` 没有 `PASSED` 状态，也没有明确过号后挂号状态应保持 `CALLED`、回到 `WAITING`，还是另设“等待重叫”的派生语义。

这会导致医生队列查询和重叫接口实现产生歧义：若挂号状态回到 `WAITING`，患者可能被普通叫号逻辑再次当作未叫过患者；若保持 `CALLED`，又与“释放当前叫号占用”冲突；若只看 `QueueTicketStatus=PASSED`，则 `RegistrationStatus` 的同步字段可能误导前端。

**改进建议**：最小收敛为：过号后 `QueueTicketStatus=PASSED`，`RegistrationStatus` 固定也回到 `WAITING` 或新增 `PASSED`，二选一并全文统一。若保持现有枚举不新增状态，建议明确 `RegistrationStatus=WAITING` 仅表示仍在候诊池，真正的重叫优先级、过号次数和展示标签以 `QueueTicketStatus=PASSED` 与 `passedCount` 为准；医生队列排序也应说明 `PASSED` 票是否单独分组或可由重叫接口处理。

## 问题 4：退款终态“FAILED_FINAL 且已人工关闭”缺少字段或状态承载

**所在位置**：`退款 / 退费` 状态说明、`边界与异常流程矩阵` 中退款失败和病案归档规则、`核心表字段与关系设计` 中 `refund_records` 表。

**严重程度**：一般。

**问题描述**：文档多处说明病案归档允许退款处于“最终失败且已人工关闭”的终态，且退款失败后收费员或管理员可选择关闭、重新申请或转线下处理。但 `RefundStatus` 只包含 `FAILED_FINAL`，字段表也只有 `failedReason`、处理人和时间等字段，没有 `closedFlag`、`closedAt`、`closeReason`、`offlineHandledFlag` 或单独的 `CLOSED` 状态来表达“已人工关闭”。

这会阻塞病案归档完整性检查的可实现性：系统无法仅凭 `FAILED_FINAL` 区分“最终失败但仍待人工处理”和“最终失败且已被收费员关闭为可归档解释状态”。

**改进建议**：不要扩展真实支付或复杂财务范围，只需在退款模型中补充一个最小闭环字段或状态。可选方案：

- 在 `RefundStatus` 增加 `CLOSED`，表示失败后人工关闭；
- 或在 `refund_records` 增加 `closedFlag`、`closedAt`、`closeReason`、`closedBy`，并规定病案归档只接受 `FAILED_FINAL && closedFlag=true`。

同时同步 `POST /api/refunds/{refundId}/process` 或补充一个关闭接口/动作，说明由收费员或管理员执行。

## 问题 5：AI 医嘱建议确认唯一约束对“拒绝建议”场景可能误伤后续操作

**所在位置**：`AiOrderSuggestionConfirmation` 说明、`POST /api/orders/examination/create` / `lab-test` / `treatment`、`核心表字段与关系设计` 中 `ai_order_suggestion_confirmations`、`边界与异常流程矩阵` 中 AI 医嘱建议确认冲突。

**严重程度**：轻微。

**问题描述**：文档要求同一 `sourceAiRecordId + suggestionItemId + orderType + activeFlag=1` 只能被一个当前有效确认记录消费，并说明医生拒绝建议时只写确认记录和质量反馈，不创建订单。字段表又将 `activeFlag` 作为当前有效唯一约束的一部分。这里没有明确“拒绝记录”的 `activeFlag` 是否也为 1。

如果拒绝记录也保持 `activeFlag=1`，后续医生在同一就诊中想更正为采纳或修改该建议时，会被唯一约束阻挡；如果拒绝后 `activeFlag=0`，又可能允许重复拒绝或重复统计，影响采纳率口径。该问题不阻塞主流程首版编码，但会影响 AI 建议追溯和质量反馈统计的一致性。

**改进建议**：补充拒绝建议的最小规则：拒绝记录默认是该建议的最终处理结果，`activeFlag=1`；若允许医生撤销拒绝并重新采纳，必须走“作废原确认记录并生成新确认记录”的更正动作，原记录置 `activeFlag=0` 或 `status=VOIDED`，并保留质量反馈修订原因。若教学项目不实现撤销拒绝，则明确拒绝后不可再次消费该建议。

## 问题 6：管理端通用新增/编辑接口的请求响应字段仍偏粗，部分基础资料页面需要二次细化

**所在位置**：`管理端基础资料接口`、`核心表字段与关系设计` 中基础资料表、`前端结构设计` 中 `/admin/catalogs` 等页面。

**严重程度**：轻微。

**问题描述**：管理端接口已经列出科室、员工、排班、药品、检查项目、检验项目、处置项目、处方模板、知识库、账号角色的 CRUD 和启停入口，并给出了筛选字段和关键约束。但新增/编辑接口没有逐项给出请求 DTO 与响应 DTO。例如员工新增是否同时创建账号、账号角色如何绑定；排班编辑是否允许调整 `totalQuota` 和 `remainingQuota`；模板明细如何传递；知识库版本新增是覆盖还是新版本。这些问题一般不影响 OOD 主方案成立，但会使前端表单和后端 Controller 在进入编码时需要再补一轮详细接口设计。

**改进建议**：保持教学平台范围，只补充“管理端 DTO 附录”即可，不必扩成生产级后台。优先为以下对象补最小字段清单：员工/账号、排班、药品、检查项目、检验项目、处置项目、处方模板含明细、知识库条目。每类给出 create/update 的必填字段、不可修改字段、启停影响和响应 id/编码即可。

## 结论

该 OOD 文档已经具备较强的落地指导性，主流程、人工确认、AI 降级、支付/退款、处置、医技、处方、药房、病历病案和前端页面映射基本完整。建议下一轮优先修复上述一般问题，尤其是患者质量反馈查询接口、处方确认后状态口径、过号状态同步、退款人工关闭承载方式。其余轻微问题可作为后续详细接口设计补充，不应扩大为重新设计整体架构。
