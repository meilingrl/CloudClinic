# OOD 设计质量审查报告（第 16 轮）

## 问题 1：退款失败后的“人工关闭”在归档规则中被引用，但领域状态和 API 没有闭合

- **所在位置**：`a_v16_copy_from_v15.md` 的退款状态机、退款 API、病案归档边界状态映射。具体包括 `RefundRecord` 状态机只定义 `APPLIED/CONFIRMED/PROCESSING/SUCCEEDED/FAILED/REJECTED`，退款 API 只覆盖申请、确认、处理成功、驳回、失败重试；归档映射中又要求 `FAILED` 可通过“人工关闭”解除 blocking。
- **严重程度**：严重
- **问题描述**：文档把 `RefundRecord.status=FAILED` 作为 blocking，并说明需要达到 `SUCCEEDED`、`REJECTED` 或“人工关闭”后才能归档。但当前退款状态机没有 `CLOSED`、`MANUAL_CLOSED`、`CANCELLED` 等人工关闭终态，也没有对应的人工关闭 API、事件、副作用和审计字段。现有 `reject` API 的前置状态限定为 `APPLIED` 或 `CONFIRMED`，无法处理已经进入 `FAILED` 的退款记录。实现者会无法判断退款处理失败后如何合法解除病案归档阻塞，也无法为收费员工作台提供明确操作。
- **改进建议**：补充退款失败闭合方案。可选做法是新增 `RefundRecord.status=MANUAL_CLOSED` 或 `CANCELLED_BY_MANUAL_REVIEW`，增加 `POST /api/billing/refunds/{id}/manual-close` 或扩展 `reject` 支持 `FAILED` 前置状态；明确请求字段、操作者、关闭原因、财务说明、是否允许归档、事件名称、消费者、病案映射和审计记录。若不允许人工关闭，则删除归档映射中的“人工关闭”口径，并规定 `FAILED` 只能通过 retry 进入 `SUCCEEDED` 或由收费员改为可驳回状态。

## 问题 2：处置人工处理闭合后，执行任务和门诊处置订单状态映射不完整

- **所在位置**：`a_v16_copy_from_v15.md` 的处置行为契约、`TreatmentExecutionTask` 状态机、`TreatmentOrder` 状态机、`TreatmentManualReviewResolvedEvent` 事件契约、病案归档边界状态映射。
- **严重程度**：严重
- **问题描述**：文档定义了 `TreatmentExecutionTask` 可从 `MANUAL_REVIEW_REQUIRED` 进入 `MANUAL_REVIEW_RESOLVED`，并通过 `TreatmentManualReviewResolvedEvent` 决定病案 blocking 是否解除。但 `TreatmentOrder` 状态枚举只有 `MANUAL_REVIEW_REQUIRED`，没有对应的人工处理已闭合状态；事件消费者对 `outpatient-service` 的读模型更新也只笼统描述为“处置人工处理状态、归档 blocking 解除或保留”。因此下游无法稳定实现门诊订单详情、患者端处置状态、病案资料项和医生工作台中的处置订单最终口径：人工处理闭合后订单是 `REFUNDED`、`EXECUTED`、`MANUAL_REVIEW_RESOLVED`，还是保持原状态加子状态，文档没有给出唯一答案。
- **改进建议**：为处置订单补充人工处理闭合后的状态或子状态映射。至少应定义 `TreatmentOrder.manualReviewStatus` 或新增订单状态 `MANUAL_REVIEW_RESOLVED`，并按人工结论列出 `TreatmentExecutionTask.status`、`TreatmentOrder.status`、`RefundRecord.status`、`CaseArchiveMaterial.blockingLevel` 的映射表。同步更新 `TreatmentManualReviewResolvedEvent` 的 `outpatient-service` 消费规则和 `GET /api/outpatient/orders/{id}` 响应字段。

## 问题 3：通知事件命名存在双口径，可能导致业务服务与通知服务联调歧义

- **所在位置**：`a_v16_copy_from_v15.md` 的全系统跨服务事件目录、通知核心抽象、通知集成说明、关键事件表。文档同时出现 `NotificationRequestedEvent` 和 `NotificationEvent` 两种跨服务通知事件口径。
- **严重程度**：一般
- **问题描述**：事件目录和关键事件表使用 `NotificationRequestedEvent`，并给出了 topic、payload、幂等规则；但通知核心抽象定义的是 `NotificationEvent`，后续又写业务服务发布 `NotificationEvent` 或业务事件。两者看起来表达同一类“请求通知服务生成通知”的跨服务事件，但文档没有说明 `NotificationEvent` 是否只是代码内值对象、是否等同于 `NotificationRequestedEvent`、是否进入跨服务 topic。由于文档又强调跨服务事件名称必须出现在关键事件表，当前双口径会让实现者在事件类名、topic、Outbox 表 eventType 和消费者 handler 命名上产生分歧。
- **改进建议**：统一通知事件命名。建议将跨服务事件固定为 `NotificationRequestedEvent`，把 `NotificationEvent` 改名为 `NotificationRequestedPayload` 或 `NotificationRequest` 值对象；或明确 `NotificationEvent` 是抽象基类、实际 eventType 必须为 `NotificationRequestedEvent`。同时同步通知服务、事件目录、关键事件表和前端通知触发说明中的名称。

## 问题 4：`catalog-service` 管理端通用路径未给出固定资源名，降低前后端并行实现确定性

- **所在位置**：`a_v16_copy_from_v15.md` 的“基础资料、账号与权限 API”中 `catalog-service` 管理端与服务间查询矩阵，以及“管理端列表接口统一使用 `GET /api/catalog/{resource}`”的说明。
- **严重程度**：一般
- **问题描述**：文档为科室、员工、排班、药品、检查项目、检验项目、处置项目、处方模板列出了 DTO 字段和接口类别，但没有把 `{resource}` 固定为实际路径名称。前端、网关路由、Knife4j 分组和后端 Controller 在编码时仍需自行约定是使用 `/api/catalog/departments`、`/api/catalog/staff`、`/api/catalog/doctors`、`/api/catalog/drugs`、`/api/catalog/examination-items`、`/api/catalog/lab-test-items`、`/api/catalog/treatment-items` 还是其他命名。对于 OOD 设计文档而言，这会影响下游消费者直接按契约开发。
- **改进建议**：补充基础资料固定 endpoint 表。逐项列出列表、详情、创建、编辑、启停、版本快照和服务间批量快照查询的实际路径，并统一复数、短横线、业务命名。尤其需要固定员工/医生、药品、检查项目、检验项目、处置项目和处方模板路径，避免前端 API client 与后端 Controller 各自命名。

## 问题 5：`auth-service` 与 `catalog-service` 的员工账号绑定由前端顺序调用，失败恢复契约仍不足

- **所在位置**：`a_v16_copy_from_v15.md` 的认证授权与文档、基础资料 API、员工/账号协作说明。
- **严重程度**：一般
- **问题描述**：文档规定管理端前端先调用 `catalog-service` 创建或修改员工，再调用 `auth-service` 创建账号或绑定角色；若第二步失败，`catalog-service` 将员工标记为 `ACCOUNT_BIND_FAILED`。但 API 表只给出 `POST /api/catalog/staff` 和员工状态变更，没有给出账号绑定重试、重新选择账号、解除错误绑定、查询绑定失败原因、由管理员回滚员工启用状态等操作契约。由于微服务不跨库事务，员工档案与账号绑定是高频管理流程，缺少恢复 API 会让管理端只能展示失败状态，无法闭环处理。
- **改进建议**：补充员工账号绑定恢复接口。例如 `POST /api/catalog/staff/{staffId}/account-binding/retry`、`POST /api/catalog/staff/{staffId}/account-binding/rebind`、`GET /api/catalog/staff/{staffId}/account-binding-status`，并明确调用 `auth-service` 的 service token scope、幂等键、失败原因、可重试状态、账号已占用处理、员工启用限制和 `PermissionChangedEvent` 触发条件。
