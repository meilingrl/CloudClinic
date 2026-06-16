# OOD 设计方案审查报告（v15）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、策略接口、运行时注册组件和事件对象均可用 Java 17/Spring Boot 3 常规类型形态表达。`interface` 用于 `VisitCaseCreationPolicy`、`MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`AiScenarioService` 等策略抽象，符合 Java 单继承、多接口实现的类型能力。

**[通过]** 状态集合如 `Prescription.status`、`ChargeBill.status`、`CaseArchive.status`、`AiPreliminaryReport.reviewStatus` 等适合用 enum 建模；角色、权限、目录项目等需要运行期维护的对象被设计为实体而非 enum，类型选择合理。

**[通过]** 设计未要求跨服务共享 JPA 实体，明确通过 DTO、事件 payload、业务 id 和快照协作，避免了 Java/JPA 实体跨 bounded context 复用导致的类型耦合问题。

**[通过]** Spring AI 相关 `ChatClient`、`ChatModel`、`EmbeddingModel`、`VectorStore` 被限制在 `ai-service` 内部适配器，业务服务依赖场景化接口或 API，抽象方向在 Java 类型系统内可实现。

**[轻微]** `AiScenarioService` 被描述为“接口族”，后续详细设计中建议明确采用多个场景接口还是单一泛型接口；但架构级设计已足以指导服务边界，不影响可行性。

### 2. 标准库与生态覆盖

**[通过]** Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Spring Cloud Gateway、OpenFeign、JWT、Knife4j、WebSocket/SSE、Vue 3、Axios、Vue Router、Pinia、Element Plus 均能覆盖方案所需的 Web、持久化、网关、文档、认证、前端状态和实时交互能力。

**[通过]** Outbox/Inbox、幂等键、可靠轮询或消息队列、死信重放、Docker Compose 服务名和静态 Feign/base-url 配置均属于常见 Spring 微服务教学项目可落地做法。默认不引入注册中心，降低了实现门槛，仍保留可扩展空间。

**[通过]** Spring AI 对 ChatClient、Prompt、Embedding、VectorStore、流式输出和模型适配的封装方向与需求匹配；在模型不支持真实流式时通过 `MockStreamingAdapter` 保持接口形态，也符合教学项目边界。

**[通过]** `/api/ops/**` 统一路由到 `ops-service`，业务服务通过内网 `/internal/ops/**` 暴露运维数据，网关、权限 scope、聚合超时、部分失败和归档降级规则已闭合。

### 3. 语言特性可行性

**[通过]** 错误处理采用统一错误码、全局异常、下游错误透传和状态机错误语义，可在 Spring MVC `@ControllerAdvice`、异常类型和统一响应结构中实现。

**[通过]** 并发与资源管理方案主要依赖事务边界、Outbox/Inbox、幂等键、版本号和后台发布器，符合 Spring `@Transactional`、JPA 乐观锁、任务调度和消息消费模型。

**[通过]** SSE 和 WebSocket 方案在 Spring Boot 3 中可通过 `SseEmitter`、WebFlux streaming 或 Servlet async，以及 Spring WebSocket/STOMP 或原生 WebSocket 实现。`streamAccessToken` 作为只读短期授权令牌用于 SSE、片段补拉、状态查询和 final 查询，契约完整且可编码。

**[通过]** 处方未支付撤回改为唯一默认同步路径：先由 `prescription-service` 同步调用 `billing-service` 取消未支付收费单，成功后再提交撤回并发布 `PrescriptionWithdrawnEvent`；失败时处方保持原状态并返回重试动作。该方案可用普通 REST/OpenFeign、事务和幂等键实现，避免了异步取消失败造成的跨服务状态不一致。

**[通过]** 认证接口契约已补齐 `login`、`refresh`、`switch-role`、`logout`、`me`、`permissions`，并同步定义 Axios 单飞刷新、权限版本过期、角色切换和旧 token 处理，符合 JWT + refresh token 的常规实现能力。

### 4. 设计一致性

**[通过]** 服务边界、数据所有权和依赖方向清晰。`billing-service` 是支付、退款、发票、日结事实唯一来源；`outpatient-service` 是医嘱事实源；执行侧服务不反向写门诊事实；`medical-record-service` 通过资料来源策略做归档校验。

**[通过]** 本轮重点反馈均已同步到多个相关章节：处方撤回覆盖 Saga、行为契约、API、状态机、事件表和归档口径；认证接口覆盖后端 API、`authStore`、Axios 拦截器和路由守卫；`ops-service` 覆盖服务清单、网关 route、API、归档死信检查和验收脚本；流式授权覆盖核心抽象、行为契约、API 和前端恢复规则。

**[通过]** 支付到处方发药的事件路径固定为 `PaymentSucceededEvent(PRESCRIPTION) -> PrescriptionPaidEvent -> pharmacy-service`，并禁止药房同时消费支付事实和派生事件建单，解决了双源触发风险。

**[通过]** 病案归档资料清单、读取策略和边界状态映射覆盖挂号、候诊、初诊、检查、检验、处置、诊断、处方、收费、发药、病历、AI、通知和 Outbox/Inbox，blocking/warning/pass 规则能指导后续实现。

**[轻微]** 设计文档规模较大，局部表格中存在同类接口在不同章节重复出现的情况。当前重复内容结论一致，未形成阻塞；后续实现规格可抽取 API 契约附录以降低维护成本。

### 5. 设计质量

**[通过]** 职责划分总体符合单一职责原则，各服务拥有明确事实源，跨服务协作用同步短链路、事件、读模型和 Saga 补偿组合完成，适合教学项目逐步实现和演示。

**[通过]** AI 能力集中在 `ai-service`，业务服务只保存 AI 记录引用、建议、草稿、复核结果和人工确认状态，避免模型供应商、Prompt、RAG 和业务流程混杂。

**[通过]** 关键长流程均给出幂等键、状态流转、事件副作用、失败重试和人工处理入口，便于后续详细设计、接口测试和联调验收。

**[通过]** 测试隔离性较好。服务间调用可 mock Feign client，事件消费者可按 Inbox/Outbox 和幂等键单独验证，AI 调用可用 mock profile 或模拟流式适配器替代真实模型。

**[轻微]** 设计为了覆盖完整演示范围引入较多服务与事件，对学生实现工作量较大。文档已通过默认 Docker Compose、静态 route、模拟模型和教学裁剪说明控制复杂度，因此不构成架构可行性问题。
