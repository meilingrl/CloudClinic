# 再审议判定报告（v12）

## 判定结果

RETRY

## 判定理由

组件B诊断报告列出了多个明确质量问题，其中包含一般等级问题和严重等级问题。组件B质询报告的质询结果为 LOCATED，且组件B内部循环实际轮次为 1，小于最大轮次 12，说明审查结论已被确认并提前终止，而不是因达到最大轮次仍未定位到明确问题而通过。

根据判定标准，审查报告包含严重或一般等级问题时应重新运行组件A，因此本轮判定为 RETRY。

## 需要解决的问题（仅 RETRY 时存在）

- **问题描述**：AI 排班流式生成的行为契约与 API 响应字段不一致，流式订阅、断线恢复和生成进度展示所需字段未在创建接口响应中明确返回。
- **所在位置**：`a_v12_copy_from_v11.md` 的“AI 医生排班”行为契约；“AI 排班 API”中 `POST /api/catalog/schedule-suggestions`。
- **严重程度**：一般
- **改进建议**：同步修正 `POST /api/catalog/schedule-suggestions` 的响应 DTO，补齐流式会话、SSE、访问令牌、草案版本、只读状态和可用动作等字段，并明确非流式模式及详情恢复规则。

- **问题描述**：患者预问诊分诊流式接口复用了 `sessionId` 字段，AI 流式会话与预问诊会话标识容易混淆。
- **所在位置**：`a_v12_copy_from_v11.md` 的“患者资料与预问诊 API”中 `POST /api/patient/pre-consultations/{sessionId}/triage`；“AI 流式、Prompt 与 RAG API”中 `/api/ai/stream-sessions` 与 SSE 规则。
- **严重程度**：一般
- **改进建议**：将响应字段拆分为预问诊业务会话标识和 AI 流式会话标识，并明确 SSE 入口、访问令牌、最终结果或状态查询入口，以及默认代理或直连实现。

- **问题描述**：挂号退号从申请到最终取消的闭环仍不够可编码，缺少唯一写入点、事件副作用、幂等键、失败重试和冲突错误码。
- **所在位置**：`a_v12_copy_from_v11.md` 的“挂号、收费与候诊”；“挂号、门诊、医嘱与处置 API”中 `POST /api/registrations/{registrationId}/cancel-requests`；“核心状态机”中 `Registration`；“事件契约/关键事件表”中 `RegistrationCancelledEvent`、`RefundSucceededEvent`、`QueueChangedEvent`。
- **严重程度**：严重
- **改进建议**：补充退号 Saga 的默认路径和接口/事件副作用，明确未支付、已支付退款成功、退款驳回、退款失败、已接诊人工处理等分支的状态推进、事件发布、查询字段和错误码。

- **问题描述**：`ScheduleSuggestionAppliedEvent` 消费方包含 `medical-record-service`，但缺少业务理由和读模型用途。
- **所在位置**：`a_v12_copy_from_v11.md` 的“事件契约/关键事件表”中 `ScheduleSuggestionAppliedEvent`；“病案归档资料清单”；“病案归档资料来源策略”。
- **严重程度**：一般
- **改进建议**：若病案归档不依赖排班草案应用，应移除 `medical-record-service` 消费方；若确实需要消费，应补充消费目的、读模型字段、失败处理、重放规则和查询入口。
