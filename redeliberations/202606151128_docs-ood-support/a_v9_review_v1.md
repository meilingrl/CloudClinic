# OOD 设计方案审查报告（v9）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计以 Spring Boot 3 / Java 生态为默认实现语境，核心抽象按聚合根、实体、值对象、接口、适配器和配置对象划分，类型形态与 Java 类型系统、Spring 分层和 JPA 实体建模能力匹配。`AiScenarioService`、`SpringAiGateway`、`MockChatModelAdapter`、`ServiceTokenVerifier` 等接口/适配器边界可通过 Java interface、class、enum、record 或普通 DTO 实现，不存在要求多继承或语言不支持的类型关系。

**[通过]** 服务间共享对象仅通过 DTO、事件 payload、业务 id、快照和版本号表达，不共享 JPA 实体；这与微服务数据所有权和 Java/Spring 类型边界一致。状态机以枚举和条件更新表达，AI 场景、事件类型、业务类型、归档资料类型均可用 enum 或数据库字典承载。

**[通过]** 设计没有要求完整字段/方法签名，但对 `AiPreliminaryReport`、`TreatmentExecutionCorrection`、`SettlementRecord`、`CaseArchiveMaterial`、Outbox/Inbox 等关键对象给出了足够的职责和状态语义，后续可直接细化为 Java class、JPA entity、DTO 和 repository。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的能力均在 Spring Boot 3 常用生态内有合理覆盖：Spring MVC REST、Spring Data JPA/MySQL、Spring Cloud Gateway、OpenFeign 或 REST client、JWT、Knife4j、Actuator、WebSocket、SSE、RabbitMQ 或数据库 Outbox 轮询、Docker Compose、Redis、MinIO 或本地文件服务、Spring AI ChatClient/ChatModel/EmbeddingModel/VectorStore/streaming API。

**[通过]** AI 集成统一收敛到 `ai-service` 和 Spring AI 适配边界，业务服务不裸 HTTP 直连模型；Prompt 模板、RAG、Embedding、向量检索、模拟模型、流式输出和降级均在 Spring AI 或项目内适配层可实现范围内。

**[通过]** WebSocket 通知与 SSE 流式响应被区分建模，网关、Vite/Nginx 代理、EventSource token 限制、断线补拉和 REST 补拉均有可落地生态方案。影像 AI overlay JSON、RAG chunk 引用、Prompt 版本、AI 调用记录也可通过 MySQL JSON 字段或结构化表实现。

### 3. 语言特性可行性

**[通过]** 错误处理策略符合 Java/Spring 常规实现：参数错误、权限错误、状态冲突、下游不可用、AI 降级和事件死信分别映射到统一响应、异常处理器、错误码和重试/补偿流程。设计未假设 Java 不具备的异常或资源管理能力。

**[通过]** 并发与一致性策略可通过数据库唯一约束、乐观锁、状态条件更新、事务内 Outbox、Inbox 去重、幂等键、事件版本和后台重试实现。跨服务状态推进不依赖分布式事务，符合 Spring 微服务常见落地方式。

**[通过]** 服务间鉴权采用短期 service JWT、Feign 拦截器、scope、traceId 和目标服务校验，可通过 Java/Spring Security 或自定义过滤器实现。前端 JWT、网关校验、服务方法级授权和权限缓存失效的职责边界清晰。

**[通过]** 部署联调设计明确 Docker Compose 服务清单、端口、静态 routes、Feign/base-url、健康检查、迁移目录、种子数据、消息主题、Outbox/Inbox 默认实现和最小验收脚本，足以指导微服务实际落地，而非模块化单体或未来拆分说明。

### 4. 设计一致性

**[通过]** 当前方案明确以微服务作为实际运行架构，列出了 `api-gateway`、`auth-service`、`catalog-service`、`patient-service`、`registration-service`、`outpatient-service`、`medical-tech-service`、`treatment-service`、`prescription-service`、`billing-service`、`pharmacy-service`、`medical-record-service`、`ai-service`、`notification-service` 等服务及数据归属，满足用户新增硬约束。

**[通过]** REST/OpenFeign 与事件协作边界清楚：同步调用用于即时查询、短链路校验和 AI 会话创建；跨服务状态推进通过领域事件、Outbox/Inbox、幂等键、Saga 和补偿完成。支付与退款事实唯一归属 `billing-service`，检查/检验/处置执行侧和药房侧不制造支付事实，避免双源触发。

**[通过]** 上一轮要求重点修复项均已闭合：医技 AI 初步报告具备独立复核 API、状态和副作用；医技任务取消具备 `MedicalTechTaskCancelledEvent` 及消费者；处置执行记录更正具备接口、聚合和事件；Outbox/Inbox 死信具备运维 API；日结导出从主状态拆出；病案归档边界矩阵覆盖挂号/候诊、检查、检验、处方、发药、正式病历、CaseArchive、退款、处置、医技、Outbox/Inbox、AI 和通知异常态。

**[通过]** 必做扩展能力被纳入服务设计：WebSocket/SSE/AI 流式响应、RAG、Prompt 模板、影像 AI、AI 排班、费用/发票/日结、处置管理、处方模板、病案归档均有服务归属、核心抽象、API 或事件契约，并与前端工作台和验收脚本相连。

### 5. 设计质量

**[通过]** 职责划分整体符合单一职责和微服务边界：认证、目录、患者、挂号候诊、门诊医嘱、医技执行、处置执行、处方、收费、药房、病历病案、AI、通知均有清晰事实源，服务间依赖方向基本稳定。

**[通过]** 抽象层次符合架构级 OOD 要求。方案没有停留在功能清单，而是给出了聚合、状态机、API 类别、事件表、归档矩阵、部署蓝图和关键设计决策；同时未强行要求完整字段/方法签名，适合后续详细设计和编码分解。

**[通过]** 可测试性较好。服务边界、Feign/REST 客户端、AI 场景接口、MockChatModelAdapter、Outbox/Inbox、事件 handler、归档检查和状态机均可单独 mock 或隔离测试；最小验收脚本也能支撑跨服务联调验证。

**[轻微]** 设计规模较大，后续实现阶段建议把最小验收脚本拆成若干可执行测试切片，并为每个服务建立契约测试清单，以降低教学团队一次性实现和联调的复杂度。该建议不影响本轮架构级 OOD 可行性。
