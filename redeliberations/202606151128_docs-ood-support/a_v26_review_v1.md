# OOD 设计方案审查报告（v26）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案中的聚合根、实体、值对象、策略接口、读模型和事件 payload 均可用 Spring Boot 3、Spring MVC、Spring Data JPA、Java interface/class/enum/value object 等常规类型形态表达。服务间只共享 id、快照和事件，不共享 JPA 实体，符合微服务边界与 Java 类型系统约束。

**[通过]** 设计中使用的策略接口（如医嘱状态策略、处置订单状态策略、就诊主索引创建策略）均属于单接口抽象，不依赖多继承或不现实的泛型能力；状态枚举、DTO、事件信封和幂等记录可以通过普通 Java 类型、枚举、record/class 和 JPA 实体落地。

**[轻微]** 部分流式响应字段在不同场景中同时使用 `sessionId`、`streamSessionId`、`aiStreamSessionId` 等命名。当前上下文能判断含义，不影响类型可行性；后续详细设计可进一步统一前端 DTO 命名，减少 client 适配代码。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的 REST/OpenFeign、JWT、Spring Data JPA、MySQL、Knife4j、Spring AI、SSE/WebSocket、Outbox/Inbox、Flyway/Liquibase、RabbitMQ 或 HTTP poller、Nginx/Vite 等能力均属于 Spring Boot/Vue 生态常见能力，假设合理。

**[通过]** 流式 AI 会话、Prompt/RAG、Embedding、向量索引和模型 mock 均收敛到 `ai-service` 与 Spring AI 适配层，业务服务不直接依赖裸模型 HTTP API，生态覆盖和替换模型提供商的方向可行。

**[通过]** P0、P1/P2 和最终完整交付对 RabbitMQ、HTTP poller、MinIO/本地文件、向量库/mock 索引的取舍有明确边界，不要求教学环境一次性具备生产级基础设施。

### 3. 语言特性可行性

**[通过]** 错误处理使用统一错误码、HTTP 状态、幂等键、可重试状态、死信、人工处理闭合和统一响应结构，符合 Spring MVC 全局异常处理与 Java 服务端实现方式。

**[通过]** 并发和一致性设计通过本地事务、Outbox/Inbox、幂等消费、事件重放、版本号和 service token 控制跨服务协作，没有要求跨库分布式事务或不可落地的同步长链事务。

**[通过]** AI 流式 final 写回、医技 AI 初步报告双模式、病历草稿流式生成、影像 AI 分析和 AI 排班草案均给出了业务服务持久化锚点、`AiStreamCompletedEvent` 消费者、幂等键、重复 final、解析失败和恢复规则，符合 Spring Boot 事件消费和 SSE 实现能力。

**[通过]** 工程结构、迁移目录、schema 隔离、Knife4j 分组、service token audience、网关路由、健康检查和阶段里程碑均符合微服务项目组织方式。

### 4. 设计一致性

**[通过]** P0 验收矩阵与最终完整交付验收矩阵已拆分，`FULL_FLOW_REQUIRED`、`API_AVAILABLE_ONLY`、`NOT_IN_P0_BUT_REQUIRED_IN_FINAL` 的口径能够区分最短冒烟脚本、接口可用性和最终必做能力，避免把阶段优先级与最终交付范围混用。

**[通过]** 退药退款建单路径已固定为 `pharmacy-service` 同步调用 `billing-service` 退款申请 API 创建 `RefundRecord`，`PharmacyReturnRequestedEvent` 只用于投影、通知和读模型刷新，不再作为退款建单触发源；失败重试、取消、事件重放、幂等和退款结果回写规则闭合。

**[通过]** 检查/检验 AI 初步报告的业务 API 已补齐非流式和流式双模式字段，`AiPreliminaryReport`、`AiStreamCompletedEvent` 写回、解析失败、复核前置、采纳生成结果草稿和前端 store 字段形成闭环。

**[通过]** 支付响应已把 `invoiceId` 调整为可选，并通过 `invoiceStatus`、`invoiceIssueMode` 和 `availableActions` 区分自动开票、手动开票和不可开票场景，与自动开票可关闭规则一致。

**[通过]** 工程实施里程碑已明确第一阶段起所有核心服务都必须独立可启动，未进入阶段的只是业务能力可返回 `CAPABILITY_NOT_READY`，不是服务进程、schema、Knife4j、运维入口或鉴权缺失。

### 5. 设计质量

**[通过]** 服务职责划分清晰：认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI、通知和运维均有明确事实源、数据所有权和协作边界。

**[通过]** 抽象层次符合架构级 OOD 目标。方案没有陷入字段和方法签名级实现细节，但对关键决策给出了事实源、默认路径、禁止路径、幂等键、失败补偿、事件消费者、前端展示字段和验收断言，足以指导后续详细设计与编码。

**[通过]** 可测试性较好。P0 最小验收脚本、最终完整交付矩阵、事件覆盖矩阵、契约负例、权限刷新、通知来源 XOR、Outbox/Inbox 状态和病案 READY 数据条件都能转化为自动化或半自动化验收用例。

**[轻微]** 设计体量较大，后续编码任务拆分时建议把 P0、P1 和最终交付能力分别生成独立 backlog，并为每个服务维护最小 API/事件契约清单，避免实现阶段遗漏非 P0 但最终必做的能力。
