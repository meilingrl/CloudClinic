根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断报告已由质询报告确认，质询结论为 `LOCATED`。本轮请优先修复以下质量问题，并在修订时全局检查相关章节、表格、接口、事件、状态机、验收脚本和工程里程碑的一致性。

### 问题 1：P0、阶段里程碑与完整交付验收口径存在互相拉扯

- 问题描述：文档在“微服务最小独立部署清单”中要求 P0 档位所有核心服务均独立运行，并在同一行把 WebSocket、AI 流式、Prompt/RAG、影像 AI、AI 排班、发票、日结、退款、病案归档、运维死信等列为“完整交付必过能力”。但后文“验收口径分为三层”和“工程实施里程碑”又允许影像 AI、退款、发票日结、AI 排班、运维死信等在 P0 只做接口可用性断言或后续阶段完善。两组表述都合理，但当前结构缺少“P0 必须完整实现哪些能力、哪些只需入口可运行、完整交付何时验收”的一一映射。
- 所在位置：`微服务最小独立部署清单` 的 P0 档位；`验收口径分为三层`；`工程实施里程碑` 第一至第三阶段。
- 严重程度：严重
- 改进建议：拆分 P0 验收矩阵与最终完整交付验收矩阵。P0 矩阵只描述 P0 必须完成的业务闭环、接口可用性和事件断言；最终交付矩阵单独列出 WebSocket、AI 流式、Prompt/RAG、影像 AI、AI 排班、发票、日结、退款、病案归档、运维死信等完整交付必过能力。对每一项标明 `FULL_FLOW_REQUIRED`、`API_AVAILABLE_ONLY`、`NOT_IN_P0_BUT_REQUIRED_IN_FINAL` 或等价口径，避免把开发阶段优先级和最终验收范围混用。

### 问题 2：退药退款建单同时保留同步调用和事件消费两条路径

- 问题描述：退药流程仍写成 `pharmacy-service` 创建退药记录后发布 `PharmacyReturnRequestedEvent`，并以 service token 调用 `billing-service` 退款申请或等待 `billing-service` 消费事件创建 `RefundRecord`。同一退药动作同时存在同步命令和事件消费两条退款建单路径，即使存在幂等键，也会让默认路径、禁止路径、失败补偿、事件重放和双方共享退款申请结果的规则不清晰。
- 所在位置：`处方、收费、发票、日结与药房` 中退药流程；`事件契约` 中 `PharmacyReturnRequestedEvent` consumer 包含 `billing-service`；`收费、发票和日结闭环` 退款事实源说明。
- 严重程度：严重
- 改进建议：固定退药退款建单的唯一默认路径。建议选择同步命令优先：`pharmacy-service` 调用 `billing-service` 退款申请 API 创建 `RefundRecord`，成功后再发布退药相关事件供处方、病案、通知等读模型消费；`billing-service` 不再消费 `PharmacyReturnRequestedEvent` 创建退款，只可按需消费为只读投影或完全移除该 consumer。若改为事件优先，则删除同步调用表述。无论采用哪种路径，都要补充创建失败、补偿重试、死信、重放、幂等键、药房退药状态恢复和退款结果回写规则。

### 问题 3：检查/检验 AI 初步报告声明支持流式，但业务 API 契约只给出非流式返回

- 问题描述：AI 流式场景绑定和 AI 场景入口矩阵均声明“检查初步报告”“检验初步报告”支持流式，前端优先入口是 `POST /api/medical-tech/tasks/{id}/ai-preliminary-report`。但该接口请求字段没有 `streamMode`、`clientRequestId` 等流式控制字段，响应也没有 `aiStreamSessionId`、`sseUrl`、`streamAccessToken`、`statusUrl`、`finalResultUrl` 等字段，后续复核接口也没有说明流式 final 如何写回 `AiPreliminaryReport`。
- 所在位置：`AI 流式场景绑定`；`AI 场景入口矩阵`；`医技、影像分析与结果 API` 中 `POST /api/medical-tech/tasks/{taskId}/ai-preliminary-report`；`AiStreamCompletedEvent` consumer 列表。
- 严重程度：严重
- 改进建议：为 `ai-preliminary-report` 补齐双模式契约。请求增加 `streamMode`、`clientRequestId`、`inputRef` 或 `inlineInput`、`promptVersion` 等字段；非流式响应返回完整草稿；流式响应返回 `reportId`、`aiRecordId`、`aiStreamSessionId`、`sseUrl`、`streamAccessToken`、`streamStatusUrl`、`finalResultUrl` 和初始 `reviewStatus=GENERATING`。事件表补充 `AiStreamCompletedEvent(scene=EXAMINATION_REPORT_ASSIST/LAB_REPORT_ASSIST)` 写回 `AiPreliminaryReport` 的消费者、幂等键、解析失败状态、重复 final 处理和复核前置状态。

### 问题 4：支付接口响应与“自动开票可关闭”的发票规则不一致

- 问题描述：支付 API `POST /api/billing/charge-bills/{id}/pay` 的响应最小结构包含 `invoiceId`，但发票规则说明自动开票可关闭。关闭时支付成功只把 `ChargeBill.invoiceStatus` 推进为 `NOT_INVOICED` 或 `AVAILABLE_TO_ISSUE`，不会隐式创建 `InvoiceRecord`，导致前端和验收脚本无法判断 `invoiceId` 是否必返、支付成功后应展示发票详情还是手动开票入口。
- 所在位置：`收费、发票和日结闭环` 的自动/手动开票规则；`处方、收费、药房、病历 API` 中 `POST /api/billing/charge-bills/{id}/pay`；`发票与日结 API` 的手动开票接口。
- 严重程度：一般
- 改进建议：调整支付响应 DTO，将 `invoiceId` 改为可选字段，并显式返回 `invoiceStatus`、`invoiceIssueMode=AUTO_ISSUED/MANUAL_AVAILABLE/NOT_AVAILABLE`、`availableActions`。自动开票成功时才返回 `invoiceId`；未自动开票时前端根据 `invoiceStatus` 和 `availableActions` 展示手动开票入口，并通过 `POST /api/billing/charge-bills/{id}/invoices` 创建发票。

### 问题 5：阶段实施表允许核心服务“未接入”，与 P0 全服务独立运行要求的工程边界不够一致

- 问题描述：文档明确 P0、最终交付和最终验收中所有核心业务服务都要独立运行，且不得以合并运行时或未来拆分替代。但“工程实施里程碑”第一阶段只列出部分服务骨架，并允许医技、处置、处方、药房、病历归档“先返回未接入状态”。如果该表用于指导编码任务分解，团队可能在早期没有为这些服务建立独立进程、schema、Knife4j、健康检查、service token audience 和基础 Outbox/Inbox。
- 所在位置：`微服务最小独立部署清单`；`联调工程约定` 的工程实施里程碑第一阶段、第二阶段。
- 严重程度：一般
- 改进建议：把“未接入状态”限定为业务能力未接入，而不是服务不存在。第一阶段要求所有最终核心服务至少具备独立可启动骨架、健康检查、Knife4j 分组、空 schema、service token 校验、标准错误响应、基础 Outbox/Inbox 或运维端点、网关 route 和服务 audience；未进入阶段的业务接口可返回 `NOT_IMPLEMENTED_FOR_STAGE` 或 `CAPABILITY_NOT_READY`，但服务进程、文档分组、基础运维和联调入口必须提前存在。

## 历史迭代回顾

### 已解决或基本收敛的问题

- Spring AI 替代裸 HTTP 调用、AI 服务抽象、Prompt/RAG 基础模型、AI 调用记录和流式基础会话已经多轮补齐。本轮不要回退为业务层直接调用模型 HTTP API。
- WebSocket 通知、REST 补拉、已读、权限即时刷新、`NotificationRequestedEvent` 来源字段、producer 约束和会话控制通道已逐步收敛。本轮修订验收矩阵或工程里程碑时，不要重新引入通知路径多生产者、普通通知与控制消息混淆、缺网关路由等历史问题。
- 管理端基础资料、患者/挂号/门诊/处方/收费/药房/病历/医技/处置核心 API、状态机、查询矩阵和病案归档资料来源策略已多轮扩展。本轮不要因压缩 P0 而删除最终交付必备接口和状态约束。
- 微服务实际落地口径已由“模块化单体可起步”收敛为核心服务独立运行。本轮必须维持这一前提，任何开发便利模式只能作为本地调试 profile 或测试替身，不能成为验收口径。

### 持续存在或反复出现的问题

- 验收口径和开发阶段口径反复混用。历史中 P0 最短脚本、P0 事件覆盖、完整交付必过能力、工程里程碑、可延期能力多次出现矛盾。本轮必须建立唯一的分层验收模型，并让 P0、P1/P2、最终完整交付、工程阶段表引用同一套术语和矩阵。
- 事件、同步命令和事实源路径反复出现双口径。挂号收费、未支付退号、处方撤回、处方支付、通知生产、AI final 回写、退药退款等都曾出现“同步调用或事件消费”并存。本轮修复退药退款时，要用同样标准全局检查是否还有类似“或等待消费事件”的默认建单/写入路径。
- AI 流式接口与业务接口绑定多次出现缺字段、双入口或 final 回写不清。本轮补齐医技 AI 初步报告时，要同时核对 AI 场景入口矩阵、流式场景绑定、`AiStreamCompletedEvent` 消费者矩阵、业务 API 响应 DTO、复核状态机和前端 Store 所需字段。
- 状态枚举、归档映射、运维 Outbox/Inbox、通知来源和发票/日结等细节多次出现前后不一致。本轮涉及支付响应和工程里程碑时，必须同步更新统一状态枚举、DTO、前端展示动作、验收脚本和错误码。

### 新发现的问题

- 第 25 轮确认的 5 个问题均为本轮必须修复的新焦点，尤其是 P0/最终验收矩阵拆分、退药退款唯一建单路径、医技 AI 初步报告流式双模式契约。

## 修订要求

1. 请基于上一轮产出进行定向修订，优先保证全局一致性，不要只在单个章节局部补丁式新增表述。
2. 修订后应全局搜索并清理与本轮决策冲突的旧表述，尤其是“完整交付必过能力”出现在 P0 行、“同步调用或等待事件消费创建退款”、“`invoiceId` 必返”、“核心服务未接入”可能被理解为服务不存在等表述。
3. 对涉及接口和事件的修改，必须同步更新 API 契约、DTO 字段、状态机、事件契约、前端 Store/API client 映射、验收脚本和工程联调约定。
4. 保持 OOD 文档面向后续编码的可执行性：每个关键决策应说明事实源服务、默认路径、禁止路径、幂等键、失败补偿、重试/死信、前端展示字段和验收断言。
5. 不要削弱用户需求中“微服务实际落地”和“拓展能力最终必须实现”的约束。可以区分 P0 冒烟、阶段里程碑和最终完整交付，但最终交付范围不能被降级为占位接口或未来计划。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v25_copy_from_v24.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
