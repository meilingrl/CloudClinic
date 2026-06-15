# OOD 设计质量审查报告（第 2 轮）

## 审查结论

未发现会推翻整体方案的严重缺陷。上一轮要求优先闭合的处方确认状态、过号状态同步、退款最终失败人工关闭、AI 医嘱建议拒绝后的唯一约束、更正规则，以及管理端 DTO 范围控制，均已有明确修订痕迹，且没有扩展为生产级 HIS 能力。

但从“可直接指导编码实现、接口定义足以支持下游消费者”的角度看，当前产出仍存在若干一般质量问题。这些问题不是技术可行性问题，而是接口契约、DTO 完整性和规则口径之间的落地缺口。

## 问题 1：AI 医嘱建议“撤销拒绝并重新采纳”有状态规则，但缺少可调用接口契约

- 所在位置：`医生端与就诊概览接口` 中 `POST /api/orders/examination/create`、`POST /api/orders/lab-test/create`、`POST /api/orders/treatment/create` 的说明；`边界与异常流程矩阵` 中“AI 医嘱建议确认冲突”；`ai_order_suggestion_confirmations` 字段表。
- 严重程度：一般。
- 问题描述：文档已说明拒绝记录默认作为最终处理结果，并给出允许撤销拒绝时的更正规则：作废原确认记录、置 `activeFlag=0`、记录 `voidReason` 和 `voidedAt`，再用新幂等号生成新的采纳或修改确认记录。但接口层只描述“必须调用更正动作”，没有定义这个更正动作的 API 路径、请求字段、响应字段、权限、状态冲突返回和幂等规则。下游前端无法知道撤销按钮应调用哪个接口，后端也无法从接口契约直接生成 Controller/DTO。
- 改进建议：补充最小接口即可，不需要扩展复杂审批。例如增加 `POST /api/orders/suggestion-confirmations/{confirmationId}/void`，请求包含 `voidReason`、幂等号和可选 `expectedVersion`，响应返回原确认记录的新状态、`activeFlag=false`、`voidedAt`、`voidedBy` 和可重新采纳动作。并明确只有原处理医生或授权管理员可操作，且只能作用于未生成有效订单的 `REJECTED` 记录；已有关联订单或已归档场景返回 409 或走病案补充规则。

## 问题 2：退款最终失败人工关闭的角色口径在状态规则和处理接口之间不一致

- 所在位置：`处方、支付、发药和发票状态` 中 `RefundStatus` 说明；`边界与异常流程矩阵` 中“退款失败”；`患者端接口` 中 `POST /api/refunds/{refundId}/process`。
- 严重程度：一般。
- 问题描述：状态机和异常矩阵明确“收费员或管理员”可以对 `FAILED_FINAL` 执行人工关闭，并写入 `closedFlag`、`closedAt`、`closeReason`、`closedBy`。但退款处理接口只声明由收费员调用，没有说明管理员是否也可调用同一接口，或是否存在管理端关闭接口。这会导致权限实现出现两种互斥理解：一种是管理员可关闭，另一种是管理员只能确认不能处理。
- 改进建议：统一角色口径。若管理员也允许人工关闭，应将 `POST /api/refunds/{refundId}/process` 的调用角色改为“收费员或管理员”，并说明普通模拟退款处理可限定收费员、关闭最终失败可允许管理员。若不允许管理员关闭，则需要同步删除状态机和异常矩阵中的管理员关闭表述。

## 问题 3：AI 处方审核降级/跳过确认时必填字段口径不一致

- 所在位置：`处方、支付、发药和发票状态` 中处方确认规则；`处方接口` 中 `POST /api/prescription/confirm`；`边界与异常流程矩阵` 中“处方 AI 审核失败”。
- 严重程度：一般。
- 问题描述：状态机和异常矩阵使用的是“`aiBypassReason`、`degradedAiRecordId` 或 `riskHandlingResult`”这类择一或至少提供依据的口径；但确认接口又要求 AI 失败或允许跳过时必须传入 `aiBypassReason` 和 `riskHandlingResult`。这会影响 DTO 校验、前端表单必填项、Knife4j 文档和测试用例设计：调用方无法判断到底是三选一、二选一，还是两个字段都必填。
- 改进建议：明确降级/跳过确认的最小必填规则。例如规定 `aiBypassReason` 必填，`riskHandlingResult` 在高风险或已有可解析风险项时必填，`degradedAiRecordId` 在 AI 调用已落失败记录时必填；或者直接规定三者中至少一个业务解释字段必填。随后同步状态机、接口说明、字段表和异常矩阵。

## 问题 4：管理端 DTO 附录遗漏科室新增/编辑 DTO

- 所在位置：`管理端基础资料接口` 中科室维护接口；`管理端 DTO 附录`。
- 严重程度：一般。
- 问题描述：管理端接口覆盖科室列表、详情、新增、编辑和启停，需求中也明确管理员需要维护科室。但 DTO 附录只覆盖员工/账号、排班、药品、检查项目、检验项目、处置项目、处方模板和知识库条目，没有给出 `DepartmentCreateRequest` 和 `DepartmentUpdateRequest` 的最小字段、不可修改字段和响应口径。科室是医生、排班、挂号、医嘱执行科室和历史快照的基础依赖，缺少 DTO 会让管理端科室页面和后端 Controller 仍需自行补契约。
- 改进建议：在 DTO 附录中补充科室 DTO。最小可包括 `DepartmentCreateRequest(code, name, type, location, sortOrder, enabled)`，`DepartmentUpdateRequest(name, type, location, sortOrder, enabled)`，并明确 `code` 创建后不可修改，`type` 若已有员工、排班或历史业务引用时是否允许修改，以及响应至少返回 id、code、name、type、enabled、updatedAt 和启停影响说明。

## 其他复核说明

- 处方确认后的状态口径已基本闭合：确认成功同事务创建处方费用并进入 `PAYMENT_PENDING`，`DOCTOR_CONFIRMED` 已收敛为确认字段或审计事件。
- 过号后的挂号状态同步已基本闭合：过号后 `RegistrationStatus=WAITING`，展示和重叫优先级由 `QueueTicketStatus=PASSED`、`passedCount`、`passedAt` 承担。
- 退款 `FAILED_FINAL` 的归档口径已基本闭合：字段表、状态机和归档条件都使用 `FAILED_FINAL && closedFlag=true`。
- 管理端 DTO 附录整体保持在教学演示范围内，未引入复杂审批、导入导出或生产级权限矩阵。
