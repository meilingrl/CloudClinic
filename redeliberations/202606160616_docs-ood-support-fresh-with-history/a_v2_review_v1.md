# OOD 设计方案审查报告（v2）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案中的聚合根、实体、值对象、状态枚举、策略接口、服务接口、DTO、事件负载和前端 Store 均可用 Java / Spring Boot 3 与 TypeScript 的常规类型形态表达。`Policy`、`AiScenarioService`、`MedicalOrderStatusPolicy` 等抽象采用 interface 合理，未要求 Java 不支持的多继承模型；各业务实体和读模型可通过 JPA Entity、Embeddable、enum、record/DTO 或普通 class 落地。

**[通过]** 泛型统一响应、分页 DTO、事件信封、幂等记录、Outbox/Inbox 记录和流式片段均属于常见可编码结构，不依赖超出 Java 泛型、集合和序列化能力的类型特性。Vue 3 + TypeScript 侧的 Pinia Store、API client、流式会话状态和权限路由也可用结构化类型表达。

**[通过]** 本轮新增的 `DiagnosisSuggestion`、`OrderSuggestion`、`PrescriptionAiReviewRecord.medicationSuggestions`、`PreConsultationAiChatPolicy` 和 `AiStreamSession` 重新授权契约均有明确状态字段、业务 id、版本或幂等键，类型边界清晰。

### 2. 标准库与生态覆盖

**[通过]** 方案依赖的 REST Controller、全局异常处理、JPA 持久化、MySQL schema、JWT、服务间 Feign/REST 调用、SSE、WebSocket、Actuator、Knife4j、Docker Compose、Vite、Axios、Vue Router、Pinia 和 Element Plus 均属于 Spring Boot 3 / Vue 3 生态常规覆盖范围。

**[通过]** Spring AI 被限定在 `ai-service` 适配边界内，用于 ChatClient/ChatModel、Prompt 模板、Embedding、VectorStore、结构化输出、流式输出和 mock 适配，假设合理。业务服务只依赖场景 API 和 AI 记录引用，避免直接依赖模型供应商或裸 HTTP 调用。

**[通过]** Outbox/Inbox、RabbitMQ topic 或 HTTP poller、短期 service token、SSE 片段补拉、WebSocket 通知、Knife4j 聚合和网关路由均有成熟实现路径；教学环境允许 mock AI、HTTP poller 和静态路由，降低了生态落地风险。

### 3. 语言特性可行性

**[通过]** 错误处理通过统一错误码、全局异常响应、幂等重放、状态冲突和可重试错误表达，符合 Spring MVC / Java 服务端常规实现方式。

**[通过]** 并发和一致性设计采用本地事务、Outbox/Inbox、幂等键、乐观锁、事件重放和死信治理，避免跨库分布式事务，符合微服务和 Spring 事务模型。流式 final 写回通过业务键和 `finalVersion` 幂等处理，具备可编码闭环。

**[通过]** 资源管理方面，SSE 读取 token、短期 service token、文件/影像引用、下载 token、WebSocket session registry、AI 流式会话过期和取消均有明确生命周期约束，可通过 Spring 安全过滤器、拦截器、定时任务和数据库状态管理实现。

**[通过]** 模块/包结构以服务为边界，每个服务内部采用 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层，符合 Spring Boot 项目组织方式；前端只经网关访问 `/api` 和 `/ws`，与微服务部署形态一致。

### 4. 设计一致性

**[通过]** 设计明确微服务为实际落地形态，服务边界、数据所有权、同步/异步协作、网关、认证授权、服务间 token、事件目录、P0 验收脚本和部署拓扑保持一致，没有保留以模块化单体作为主架构的冲突表述。

**[通过]** 上一轮指出的五个问题均已闭合：正式 `GET /api/registrations` 与兼容 `GET /api/registration/list` 映射明确；预问诊 AI 多轮对话有 `ai-chat` 入口、消息落库、状态流转、final 写回和降级手工挂号规则；门诊 AI 诊断和医嘱建议有独立建议资源、详情/列表、状态机、确认绑定和流式 final 幂等写回；流式读取 token 有 `read-token` 续签接口和前端恢复流程；用药建议已收敛为 `PRESCRIPTION_REVIEW.medicationSuggestions`，不再作为孤立场景。

**[通过]** API 表、状态机、关键事件表、AI 场景入口矩阵、病案归档资料清单、通知 producer 矩阵和 P0 验收脚本之间的名称与职责总体一致。正式业务状态推进均由对应业务确认接口完成，AI final 只写入草稿、建议、审核或分析记录。

**[通过]** 依赖方向合理：目录、认证、AI、收费、门诊、执行侧、通知和病案归档各有事实源；支付事实由 `billing-service` 唯一产生，处方发药以 `PrescriptionPaidEvent` 派生路径避免双源触发；业务服务不直接写其他服务数据。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则。`ai-service` 封装模型和 RAG，`billing-service` 封装收费退款事实，`outpatient-service` 封装医生医嘱事实，`medical-tech-service`、`treatment-service`、`pharmacy-service` 分别封装执行事实，`medical-record-service` 封装病历病案，边界清晰。

**[通过]** 抽象层次适合架构级 OOD。方案没有落入字段级实现细节，但对关键业务闭环、状态机、API 最小契约、事件副作用、幂等键、授权和降级策略给出了足以指导详细设计和编码的约束。

**[通过]** 可测试性良好。各服务可通过 Controller/API 契约、Application Service、策略接口、事件 handler、Outbox/Inbox、mock AI、mock 流式会话和 P0/P1 验收脚本独立验证；前端 `aiStore`、业务详情恢复和兼容 API client 也具备可隔离测试边界。

**[轻微]** 方案覆盖范围很大，后续详细设计阶段应按 P0/P1/P2 验收矩阵控制实现顺序，避免一次性展开所有服务和异常分支导致教学团队实现成本过高。该问题属于实施计划层面的复杂度管理，不影响当前 OOD 可行性。
