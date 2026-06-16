根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告指出 4 个质量问题，且上一轮质询报告结论为 LOCATED，表示这些问题均有原文证据支撑，需在本轮定向修正。

1. **AI 排班流式生成的行为契约与 API 响应字段不一致**
   - 所在位置：上一轮产出的“AI 医生排班”行为契约；“AI 排班 API”中 `POST /api/catalog/schedule-suggestions`。
   - 严重程度：一般
   - 改进建议：同步修正 `POST /api/catalog/schedule-suggestions` 的响应 DTO。流式模式至少返回 `draftId`、`status/generationStatus`、`aiRecordId`、`streamSessionId`、`sseUrl`、`streamAccessToken` 可选、`draftVersion`、`readonly`、`availableActions`；非流式模式也应明确 `streamSessionId` 为空、明细生成完成或失败状态。并说明前端何时直接连接 SSE、何时通过详情接口恢复。

2. **患者预问诊分诊流式接口复用了 `sessionId` 字段，AI 流式会话与预问诊会话标识容易混淆**
   - 所在位置：上一轮产出的“患者资料与预问诊 API”中 `POST /api/patient/pre-consultations/{sessionId}/triage`；“AI 流式、Prompt 与 RAG API”中 `/api/ai/stream-sessions` 与 SSE 规则。
   - 严重程度：一般
   - 改进建议：将分诊流式响应字段拆清楚，例如 `preConsultationSessionId`、`aiStreamSessionId`、`aiRecordId`、`sseUrl`、`streamAccessToken` 可选、`finalResultUrl` 或 `streamStatusUrl`。同时明确 patient-service 是返回 ai-service 创建的流式会话信息，还是由 patient-service 提供代理 SSE 入口；两种方案只能固定一种默认实现。

3. **挂号退号从申请到最终取消的闭环仍不够可编码**
   - 所在位置：上一轮产出的“挂号、收费与候诊”；“挂号、门诊、医嘱与处置 API”中 `POST /api/registrations/{registrationId}/cancel-requests`；“核心状态机”中 `Registration`；“事件契约/关键事件表”中 `RegistrationCancelledEvent`、`RefundSucceededEvent`、`QueueChangedEvent`。
   - 严重程度：严重
   - 改进建议：补充退号 Saga 的默认路径和接口/事件副作用。建议明确：未支付退号由 `registration-service` 本地事务写 `Registration=CANCELLED` 并发布 `RegistrationCancelledEvent`，若已创建未支付收费单则通过命令或事件取消收费单；已支付退号由 `billing-service` 发布 `RefundSucceededEvent(REGISTRATION)` 后，`registration-service` 幂等推进 `Registration=CANCELLED`、`QueueTicket=CANCELLED`，再发布 `RegistrationCancelledEvent` 和 `QueueChangedEvent`。同时补充退款驳回、退款失败、已接诊人工处理的状态、查询字段和错误码。

4. **`ScheduleSuggestionAppliedEvent` 消费方包含 `medical-record-service`，但缺少业务理由和读模型用途**
   - 所在位置：上一轮产出的“事件契约/关键事件表”中 `ScheduleSuggestionAppliedEvent`；“病案归档资料清单”；“病案归档资料来源策略”。
   - 严重程度：一般
   - 改进建议：若病案归档不依赖排班草案应用，应从 `ScheduleSuggestionAppliedEvent` consumers 中移除 `medical-record-service`，只保留 `registration-service` 和 `notification-service` 等实际消费者。若确实需要病案或质量统计消费，应补充消费目的、读模型字段、失败是否 blocking/warning、重放规则和对应查询入口。

## 历史迭代回顾

- 已解决的问题：历史中多轮反复出现的微服务拆分、Spring AI/RAG/Prompt、WebSocket 通知、影像 AI、AI 排班模型、收费/发票/日结、处置、处方模板、病案归档资料来源、API 查询矩阵、事件契约大表、统一错误结构等主干缺口，在当前审查中未再作为主问题提出，说明整体架构覆盖面已基本达标。本轮不要大范围重写这些已通过部分，只需在相关局部保持一致性。
- 持续存在的问题：AI 流式响应契约从第 1、2、3、4、5、6、10、11、12 轮持续出现，当前集中体现为具体业务接口返回字段与通用流式会话模型不一致；AI 排班从第 1、2、10、11、12 轮持续出现，当前主要剩余点是创建响应与恢复订阅字段不闭合；退费/退款/取消闭环从第 6、7、11、12 轮持续出现，当前聚焦到挂号退号 Saga；事件消费者与事件目录一致性从第 5、6、9、11、12 轮持续出现，当前具体落点为 `ScheduleSuggestionAppliedEvent` 的无依据消费者。
- 新发现的问题：本轮没有引入全新架构方向问题，而是发现上一轮局部修订后的字段命名、响应 DTO、Saga 分支和事件消费者仍存在可编码性缺口。修订时应优先做精确补丁，避免产生新的接口命名冲突、状态枚举不一致或无业务用途的跨服务订阅。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v12_copy_from_v11.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
