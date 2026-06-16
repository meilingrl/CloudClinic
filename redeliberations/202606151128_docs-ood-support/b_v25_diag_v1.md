# OOD 设计质量审查报告（第 25 轮）

## 问题 1：P0、阶段里程碑与完整交付验收口径存在互相拉扯，容易误导实现优先级

- 问题描述：文档在“微服务最小独立部署清单”中要求 P0 档位所有核心服务均独立运行，并在同一行把 WebSocket、AI 流式、Prompt/RAG、影像 AI、AI 排班、发票、日结、退款、病案归档、运维死信等列为“完整交付必过能力”。但后文“验收口径分为三层”和“工程实施里程碑”又允许影像 AI、退款、发票日结、AI 排班、运维死信等在 P0 只做接口可用性断言或后续阶段完善。两组表述都合理，但放在当前结构中缺少明确的“P0 必须完整实现哪些能力、哪些只需入口可运行、完整交付何时验收”的一一映射，实施团队可能把完整交付能力误解为 P0 全量业务闭环，也可能反过来把必做拓展能力降级为接口占位。
- 所在位置：`微服务最小独立部署清单` 的 P0 档位；`验收口径分为三层`；`工程实施里程碑` 第一至第三阶段。
- 严重程度：严重
- 改进建议：把验收口径拆成两张互不冲突的矩阵：一张定义 P0 必须完成的业务闭环、接口可用性和事件断言；另一张定义最终完整交付必过能力。P0 行不要再用“完整交付必过能力”作为列名，改为“P0 接口可用性要求”或“P0 非主链能力入口要求”，并逐项标明 `FULL_FLOW_REQUIRED`、`API_AVAILABLE_ONLY`、`NOT_IN_P0_BUT_REQUIRED_IN_FINAL`，避免执行和验收口径混用。

## 问题 2：退药退款建单同时保留同步调用和事件消费两条路径，存在重复退款申请风险

- 问题描述：文档此前已多次收敛支付/退款事实源和双路径问题，但退药流程仍写成 `pharmacy-service` 创建退药记录后“发布 `PharmacyReturnRequestedEvent`，并以 service token 调用 `billing-service` 退款申请或等待 `billing-service` 消费事件创建 `RefundRecord`”。这使同一退药动作既可能通过同步命令创建退款，又可能通过事件消费创建退款。即使有幂等键，设计仍没有指定默认路径、禁止路径、失败补偿和双方如何共享同一个退款申请结果，编码时容易出现两个 `RefundRecord`、事件重放重复申请或同步成功但事件消费再次推进的歧义。
- 所在位置：`处方、收费、发票、日结与药房` 中退药流程；`事件契约` 中 `PharmacyReturnRequestedEvent` consumer 包含 `billing-service`；`收费、发票和日结闭环` 退款事实源说明。
- 严重程度：严重
- 改进建议：固定退药退款建单唯一默认路径。建议二选一：要么 `pharmacy-service` 只发布 `PharmacyReturnRequestedEvent`，由 `billing-service` 消费并创建 `RefundRecord`；要么 `pharmacy-service` 只同步调用退款申请 API，事件只用于处方/病案/通知读模型。若保留同步优先，必须明确 `billing-service` 不消费该事件创建退款，只消费作读模型；若保留事件优先，必须删除同步调用表述，并补充创建失败、死信、重放和药房状态恢复规则。

## 问题 3：检查/检验 AI 初步报告声明支持流式，但业务 API 契约只给出非流式返回

- 问题描述：AI 流式场景绑定和 AI 场景入口矩阵均声明“检查初步报告”“检验初步报告”支持流式，前端优先入口是 `POST /api/medical-tech/tasks/{id}/ai-preliminary-report`。但该接口的请求字段没有 `streamMode/clientRequestId` 等流式控制字段，响应也只有 `aiRecordId/reportId/draftText/riskLevel/ragRefs/reviewStatus`，没有 `aiStreamSessionId/sseUrl/streamAccessToken/statusUrl/finalResultUrl`，后续复核接口也没有说明流式 final 如何写回 `AiPreliminaryReport`。下游实现者无法按统一流式规范实现医技初步报告流式生成。
- 所在位置：`AI 流式场景绑定`；`AI 场景入口矩阵`；`医技、影像分析与结果 API` 中 `POST /api/medical-tech/tasks/{taskId}/ai-preliminary-report`；`AiStreamCompletedEvent` consumer 列表。
- 严重程度：严重
- 改进建议：为 `ai-preliminary-report` 补齐双模式契约。请求增加 `streamMode`、`clientRequestId`、`inputRef/inlineInput`、`promptVersion` 等字段；流式响应返回 `reportId`、`aiRecordId`、`aiStreamSessionId`、`sseUrl`、`streamAccessToken`、`streamStatusUrl`、`finalResultUrl` 和初始 `reviewStatus=GENERATING`；事件表补充 `AiStreamCompletedEvent(scene=EXAMINATION_REPORT_ASSIST/LAB_REPORT_ASSIST)` 写回 `AiPreliminaryReport` 的幂等键、解析失败状态、重复 final 处理和复核前置状态。

## 问题 4：支付接口响应与“自动开票可关闭”的发票规则不一致

- 问题描述：支付 API `POST /api/billing/charge-bills/{id}/pay` 的响应最小结构包含 `invoiceId`，但发票规则说明自动开票可关闭，关闭时支付成功只把 `ChargeBill.invoiceStatus` 推进为 `NOT_INVOICED` 或 `AVAILABLE_TO_ISSUE`，不会隐式创建 `InvoiceRecord`。这会导致前端和验收脚本不清楚 `invoiceId` 是否必返，也不清楚支付成功后应展示发票详情、手动开票入口还是未开票状态。
- 所在位置：`收费、发票和日结闭环` 的自动/手动开票规则；`处方、收费、药房、病历 API` 中 `POST /api/billing/charge-bills/{id}/pay`；`发票与日结 API` 的手动开票接口。
- 严重程度：一般
- 改进建议：调整支付响应 DTO，将 `invoiceId` 改为可选，并显式返回 `invoiceStatus`、`invoiceIssueMode=AUTO_ISSUED/MANUAL_AVAILABLE/NOT_AVAILABLE`、`availableActions`。若自动开票成功再返回 `invoiceId`；若未自动开票，前端根据 `invoiceStatus` 展示手动开票入口，并通过 `POST /api/billing/charge-bills/{id}/invoices` 创建发票。

## 问题 5：阶段实施表允许核心服务“未接入”，与 P0 全服务独立运行要求的工程边界不够一致

- 问题描述：文档明确 P0、最终交付和最终验收中所有核心业务服务都要独立运行，且不得以合并运行时或未来拆分替代。但“工程实施里程碑”第一阶段只列出部分服务骨架，并允许医技、处置、处方、药房、病历归档“先返回未接入状态”。如果该表用于指导编码任务分解，团队可能在早期没有为这些服务建立独立进程、schema、Knife4j、健康检查、service token audience 和基础 Outbox/Inbox，后续再补会影响微服务落地节奏，也会与 P0 最小独立部署要求产生理解偏差。
- 所在位置：`微服务最小独立部署清单`；`联调工程约定` 的工程实施里程碑第一阶段、第二阶段。
- 严重程度：一般
- 改进建议：把“未接入状态”限定为业务能力未接入，而不是服务不存在。第一阶段应要求所有最终核心服务至少具备独立可启动骨架、健康检查、Knife4j 分组、空 schema、service token 校验和标准错误响应；未进入阶段的业务接口可返回 `NOT_IMPLEMENTED_FOR_STAGE` 或 `CAPABILITY_NOT_READY`，但网关 route、服务 audience、基础运维端点和文档分组应提前存在。这样既保留渐进实现，又不削弱微服务实际落地约束。
