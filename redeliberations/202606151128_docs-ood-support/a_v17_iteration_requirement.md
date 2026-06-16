根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告的质询结果为 LOCATED，本轮应将以下问题作为可信修订依据，优先修复会导致状态机、API、事件、归档和前端工作台无法编码闭合的问题。

1. 退款失败后的“人工关闭”在归档规则中被引用，但领域状态和 API 没有闭合。
   - 所在位置：上一轮产出的退款状态机、退款 API、病案归档边界状态映射。当前 `RefundRecord` 状态机只定义 `APPLIED/CONFIRMED/PROCESSING/SUCCEEDED/FAILED/REJECTED`，退款 API 只覆盖申请、确认、处理成功、驳回、失败重试；归档映射中又要求 `FAILED` 可通过“人工关闭”解除 blocking。
   - 严重程度：严重
   - 改进建议：补充退款失败闭合方案。可新增 `RefundRecord.status=MANUAL_CLOSED` 或 `CANCELLED_BY_MANUAL_REVIEW`，增加 `POST /api/billing/refunds/{id}/manual-close` 或扩展 `reject` 支持 `FAILED` 前置状态；明确请求字段、操作者、关闭原因、财务说明、是否允许归档、事件名称、消费者、病案映射和审计记录。若不允许人工关闭，则删除归档映射中的“人工关闭”口径，并规定 `FAILED` 只能通过 retry 进入 `SUCCEEDED` 或由收费员改为可驳回状态。

2. 处置人工处理闭合后，执行任务和门诊处置订单状态映射不完整。
   - 所在位置：上一轮产出的处置行为契约、`TreatmentExecutionTask` 状态机、`TreatmentOrder` 状态机、`TreatmentManualReviewResolvedEvent` 事件契约、病案归档边界状态映射。
   - 严重程度：严重
   - 改进建议：为处置订单补充人工处理闭合后的状态或子状态映射。至少应定义 `TreatmentOrder.manualReviewStatus` 或新增订单状态 `MANUAL_REVIEW_RESOLVED`，并按人工结论列出 `TreatmentExecutionTask.status`、`TreatmentOrder.status`、`RefundRecord.status`、`CaseArchiveMaterial.blockingLevel` 的映射表。同步更新 `TreatmentManualReviewResolvedEvent` 的 `outpatient-service` 消费规则和 `GET /api/outpatient/orders/{id}` 响应字段。

3. 通知事件命名存在双口径，可能导致业务服务与通知服务联调歧义。
   - 所在位置：上一轮产出的全系统跨服务事件目录、通知核心抽象、通知集成说明、关键事件表。文档同时出现 `NotificationRequestedEvent` 和 `NotificationEvent` 两种跨服务通知事件口径。
   - 严重程度：一般
   - 改进建议：统一通知事件命名。建议将跨服务事件固定为 `NotificationRequestedEvent`，把 `NotificationEvent` 改名为 `NotificationRequestedPayload` 或 `NotificationRequest` 值对象；或明确 `NotificationEvent` 是抽象基类、实际 eventType 必须为 `NotificationRequestedEvent`。同时同步通知服务、事件目录、关键事件表和前端通知触发说明中的名称。

4. `catalog-service` 管理端通用路径未给出固定资源名，降低前后端并行实现确定性。
   - 所在位置：上一轮产出的“基础资料、账号与权限 API”中 `catalog-service` 管理端与服务间查询矩阵，以及“管理端列表接口统一使用 `GET /api/catalog/{resource}`”的说明。
   - 严重程度：一般
   - 改进建议：补充基础资料固定 endpoint 表。逐项列出列表、详情、创建、编辑、启停、版本快照和服务间批量快照查询的实际路径，并统一复数、短横线、业务命名。尤其需要固定员工/医生、药品、检查项目、检验项目、处置项目和处方模板路径，避免前端 API client 与后端 Controller 各自命名。

5. `auth-service` 与 `catalog-service` 的员工账号绑定由前端顺序调用，失败恢复契约仍不足。
   - 所在位置：上一轮产出的认证授权与文档、基础资料 API、员工/账号协作说明。
   - 严重程度：一般
   - 改进建议：补充员工账号绑定恢复接口。例如 `POST /api/catalog/staff/{staffId}/account-binding/retry`、`POST /api/catalog/staff/{staffId}/account-binding/rebind`、`GET /api/catalog/staff/{staffId}/account-binding-status`，并明确调用 `auth-service` 的 service token scope、幂等键、失败原因、可重试状态、账号已占用处理、员工启用限制和 `PermissionChangedEvent` 触发条件。

## 历史迭代回顾

### 已解决的问题

- 早期反复出现的 Spring AI 替换裸 HTTP、AI 流式基础契约、WebSocket 通知基础能力、AI 排班、影像 AI、Prompt/RAG、微服务实际落地、部署联调蓝图等主约束，在第 16 轮审查中未再作为主要缺陷提出，可视为基本解决，但本轮修改不得破坏这些既有设计。
- 多数核心业务查询 API、病案归档资料来源、医技复核、发票/日结、认证基础接口、病历生成草稿等前几轮问题，在本轮未再被指出，应避免重新大幅改写相关结构，只在与当前问题相交处做一致性修补。

### 持续存在的问题

- 退款和异常闭合链路是持续风险。第 7 轮已经指出退款处理闭环不足，第 12、13 轮继续出现退号/人工处理闭合问题，第 15 轮出现退药退款事实源语义冲突，第 16 轮仍出现退款失败后人工关闭状态/API/归档不闭合。本轮必须把退款失败终态、人工处理入口、事件副作用、审计和归档 blocking 解除规则一次性对齐。
- 处置人工处理闭合是复发问题。第 7 轮指出处置人工处理缺少领域结果和操作契约，第 9 轮指出 `TreatmentManualReviewResolvedEvent` 发布规则不一致，第 16 轮仍指出执行任务与门诊处置订单状态映射不完整。本轮必须明确 `TreatmentExecutionTask` 与 `TreatmentOrder` 的唯一映射口径、人工结论枚举、退款引用和病案资料项结果。
- 事件命名和事件目录一致性是长期问题。第 3、5、6、9、11 轮都出现事件目录、状态机、关键事件表不一致，第 16 轮具体收敛为通知事件 `NotificationRequestedEvent` / `NotificationEvent` 双口径。本轮应做小范围但全局一致的命名统一，避免再引入新的事件别名。
- 管理端基础资料 API 从第 2、5、11 轮开始多次被指出仍偏通用或 DTO 不足，第 16 轮聚焦为 `{resource}` 未固定。本轮必须补固定 endpoint 表，并让网关、Knife4j、前端 client、服务间批量快照查询都引用同一套路径。
- 员工账号绑定失败恢复从第 4 轮的管理端基础资料与权限协作边界问题、第 14 轮认证接口问题延续到第 16 轮。本轮必须补重试、重新绑定、状态查询、失败原因、权限和幂等约束，而不只是描述前端顺序调用。

### 新发现的问题

- 通知事件双口径在本轮首次以独立问题出现，虽然属于历史事件一致性问题的具体化，但需要新增明确命名规则和类型边界。
- `catalog-service` 固定资源路径表是本轮新增的可编码确定性要求，历史中已有通用 API 不足问题，但本轮需要落到具体 endpoint 名称。
- 员工账号绑定恢复 API 的具体路径和失败恢复动作是本轮新增细化要求，需要补充到接口契约和协作说明中。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v16_copy_from_v15.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
