# 再审议判定报告（v13）

## 判定结果

RETRY

## 判定理由

组件B诊断报告列出了 5 个明确质量问题，其中包含 2 个严重问题和 3 个一般问题。组件B质询报告结论为 LOCATED，确认诊断报告中的问题证据充分、逻辑一致且改进建议可执行。组件B内部循环最大轮次为 12，实际轮次为 1，属于提前定位并确认问题，而非达到最大轮次后仍未定位。

根据判定标准，审查报告包含严重或一般等级的问题时，应判定为 RETRY。

## 需要解决的问题（仅 RETRY 时存在）

- **问题描述**：未支付退号的收费单取消仍存在同步命令取消和异步事件消费取消两条默认路径，跨服务写入边界不唯一，可能导致并发取消、重复事件、死信或前端状态短暂不一致。
- **所在位置**：关键行为契约“挂号、收费与候诊”中退号说明；“挂号、门诊、医嘱与处置 API”中 `POST /api/registrations/{registrationId}/cancel-requests`；事件契约关键事件表中的 `RegistrationCancelledEvent` 与 `ChargeBillCancelledEvent`。
- **严重程度**：严重
- **改进建议**：固定未支付退号的唯一默认路径，并同步修改退号 API 响应语义、事件 consumer、幂等键、失败补偿和 `ChargeBillCancelledEvent` 触发点。

- **问题描述**：AI 流式会话由业务服务创建但前端直连 `ai-service`，当 `streamAccessToken` 可选时，缺少普通 JWT 场景下的会话所有权和授权校验契约，存在跨服务强耦合或越权读取风险。
- **所在位置**：“AI 能力与 Spring AI”中 `AiStreamSession`；“患者资料与预问诊 API”中分诊流式返回；“AI 排班 API”中 `POST /api/catalog/schedule-suggestions`；“AI 流式、Prompt 与 RAG API”中 `POST /api/ai/stream-sessions` 和 `GET /api/ai/stream-sessions/{id}/events`。
- **严重程度**：严重
- **改进建议**：将流式会话访问授权明确为可编码契约，固定专用 `streamAccessToken` 必返，或补齐 `AiStreamSession` owner 字段、授权快照和 `ai-service` 校验规则。

- **问题描述**：退号人工处理分支缺少处理详情、处理结论提交、恢复原状态或最终取消/不可取消的接口，也缺少人工闭合后的事件、队列、归档和最终状态规则。
- **所在位置**：“挂号、收费与候诊”退号说明；`POST /api/registrations/{registrationId}/cancel-requests` 和 `GET /api/registrations/{registrationId}`；“唯一状态枚举表”和 `Registration` 跨服务事实源状态表。
- **严重程度**：一般
- **改进建议**：补充挂号退号人工处理模型与闭合接口，定义结论枚举、操作者、原因、财务引用、状态转移、事件发布和归档 blocking/warning 规则。

- **问题描述**：日结调整领域字段与创建、确认 API 契约不一致，锁定后差异调整难以让调用方和事件消费者判断应计入哪个日结。
- **所在位置**：“处方、收费、发票、日结与药房”中 `SettlementAdjustment`；“发票与日结 API”中的 `POST /api/billing/settlements/{id}/adjustments` 与 `POST /api/billing/settlement-adjustments/{adjustmentId}/confirm`；事件契约中的 `SettlementAdjustmentConfirmedEvent`。
- **严重程度**：一般
- **改进建议**：补齐调整创建和确认 DTO，统一 `sourceSettlementId`、`effectiveSettlementId`、`businessDate`、`adjustmentApplyMode` 等字段在 API、事件、日结详情和导出明细中的口径。

- **问题描述**：影像 AI 分析的流式 completion 绑定方式依赖模糊的“场景归属业务服务”，缺少具体路由字段、订阅方、幂等写回键和失败重试策略。
- **所在位置**：“检查、检验、AI 初步报告与影像分析”中影像 AI 分析流式说明；“AI 流式场景绑定”；事件契约关键事件表中的 `AiStreamCompletedEvent`。
- **严重程度**：一般
- **改进建议**：为 `AiStreamCompletedEvent` 增加按场景的消费者矩阵，明确 `IMAGE_ANALYSIS` 由 `medical-tech-service` 消费，并定义 payload 绑定字段、幂等键、重复 completion 处理、记录缺失处理、overlay 解析失败状态和通知副作用。
