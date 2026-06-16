# OOD 设计方案审查报告（v14）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的服务、聚合根、实体、值对象、事件、状态枚举、接口族和适配器形态与 Java / Spring Boot 3 的常规类型系统能力匹配。`AiScenarioService`、`SpringAiGateway`、`RagRetrievalService` 等抽象可用 interface、class、enum、record 或普通 DTO 落地；状态机可用 enum 与领域方法约束；事件 payload 可用不可变 DTO 表达。

**[通过]** 设计没有依赖 Java 不支持的多继承类关系。跨服务共享通过 id、快照和事件 DTO 完成，不要求共享 JPA 实体，符合微服务和 Java 类型边界。

**[通过]** `AiStreamSession`、`RegistrationCancelManualReview`、`SettlementAdjustment`、`ImageAiAnalysisRecord` 等新增抽象职责明确，字段和状态可通过普通实体、值对象与枚举建模。`streamAccessToken` 的 claims、事件幂等键和 API 响应字段均可编码为 DTO 或安全 token payload。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的能力均在 Spring Boot 3、Spring MVC、Spring Data JPA、Spring Security/JWT、Spring AI、MySQL、Knife4j、WebSocket/SSE、OpenFeign 或常见消息/Outbox 实现范围内。SSE 事件序列、Last-Event-ID、断线补拉、JWT/service token、Outbox/Inbox、幂等唯一键和死信重放均有成熟实现路径。

**[通过]** 日结调整、影像 overlay JSON、Prompt/RAG、流式片段、事件审计和归档资料项都可使用 MySQL JSON 字段、普通关系表、JPA converter 或独立明细表实现，不需要超出教学项目生态的特殊能力。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring MVC 全局异常处理、统一响应结构和业务错误码模型兼容。跨服务调用失败、事件待处理、可重试失败、死信和状态冲突均有明确返回码或运维闭合路径。

**[通过]** 并发与一致性策略可落地：本地事务、Outbox、Inbox、乐观锁、业务唯一键、`Idempotency-Key` 和幂等消费组合可避免重复建单、重复发药、重复写回 AI final、重复确认日结调整等问题。

**[通过]** 资源管理方案可行。SSE 会话、AI 片段、最终结果引用、过期时间、取消语义和补拉接口均有清晰生命周期；Spring AI 真实模型、课程代理、本地模型和 mock profile 均通过适配边界隔离。

### 4. 设计一致性

**[通过]** 本轮反馈中的未支付退号双路径已收敛为唯一默认路径：`registration-service` 同步调用 `billing-service` 取消未支付收费单，成功后才发布挂号取消事件，且明确 `billing-service` 不消费 `RegistrationCancelledEvent` 执行收费单取消写入。API 响应、失败补偿、事件 consumer、状态机和幂等键口径一致。

**[通过]** AI 流式直连授权已闭合。所有流式创建响应要求必返 `streamAccessToken`，并绑定 session、owner、scene、业务对象、过期时间和只读 scope；SSE、片段补拉、状态查询和 final 查询均要求校验所有权。

**[通过]** 退号人工处理分支已具备闭合接口、结论枚举、状态转移、财务引用、恢复候诊/就诊规则、事件副作用和病案归档 blocking/warning 规则。

**[通过]** `SettlementAdjustment` 的领域字段、创建/确认 API、事件 payload、日结详情和导出 DTO 字段口径已统一，锁定前、锁定后、仅审计和冲销规则形成闭环。

**[通过]** `AiStreamCompletedEvent` 已提供按场景消费者矩阵，`IMAGE_ANALYSIS` 固定由 `medical-tech-service` 消费，并明确 `analysisId` 绑定、幂等写回、重复 completion、记录缺失重试/死信、overlay 解析失败状态和通知副作用。

### 5. 设计质量

**[通过]** 服务边界与职责划分清晰：`billing-service` 保持支付、退款、发票、日结事实源；`registration-service` 保持挂号候诊事实源；`ai-service` 保持 AI 记录、Prompt、RAG 和流式能力边界；业务服务只绑定 AI 结果而不直接推进正式业务状态。

**[通过]** 抽象层次适合作为架构级 OOD。方案没有陷入具体实现签名细节，但关键流程的状态、事件、API 副作用、幂等键和失败处理足以指导后续详细设计与编码。

**[通过]** 可测试性良好。核心流程可按服务 mock、事件重放、幂等重复请求、状态冲突、AI 降级、SSE 断线补拉、退号人工闭合和日结调整确认等场景隔离测试。
