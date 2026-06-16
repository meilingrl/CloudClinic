# OOD 设计方案审查报告（v18）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的聚合根、实体、值对象、策略接口、适配器、状态枚举和读模型均可在 Java / Spring Boot 3 中以 class、interface、enum、record 或普通 DTO 方式落地；继承关系没有依赖 Java 不支持的多继承模型，策略抽象也可用接口与组合实现。

**[通过]** 微服务之间明确不共享 JPA 实体，只通过 DTO、事件 payload、id 与快照协作，避免了跨服务实体继承或泛型仓储复用造成的类型边界问题。

**[通过]** `ScheduleSuggestionDraft`、`MedicalRecordDraft`、`MedicalRecord`、`AiStreamSession` 等状态对象均有明确状态枚举和状态字段归属，能映射为 Java enum、状态条件更新和乐观锁版本字段。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 REST、JWT、Spring MVC、Spring Data JPA、MySQL、Spring Cloud Gateway、OpenFeign、WebSocket、SSE、Knife4j、Outbox/Inbox、RabbitMQ 或 HTTP poller、MinIO 或本地文件服务、Spring AI Chat/Embedding/VectorStore 等能力，均属于 Spring Boot 3 常规生态或可用教学替代方案覆盖范围。

**[通过]** AI 能力统一收敛在 `ai-service` 和 Spring AI 适配边界内，真实模型、课程代理、本地模型与 mock streaming 均通过配置和适配器切换，未要求业务服务直接依赖裸 HTTP 模型接口。

**[通过]** 教学最小微服务档位允许合并运行进程但保留 schema、API、包、Knife4j 和事件边界，降低落地复杂度的同时不破坏需求中微服务架构的核心约束。

### 3. 语言特性可行性

**[通过]** 错误处理策略可用 Spring 全局异常处理、统一响应 DTO、HTTP 状态码、业务错误码和可重试标志实现；服务间错误也定义了 409、503、权限错误和业务冲突的处理口径。

**[通过]** 并发设计使用数据库唯一约束、乐观锁版本号、状态条件更新、幂等键、Outbox/Inbox、事件版本和死信重放，符合 Spring Boot + MySQL + 消息或轮询模式的实现能力。

**[通过]** SSE、WebSocket、JWT、service token、Feign 拦截器、网关路由和内网 `/internal` 接口边界均能在 Spring Boot 3 和 Spring Cloud Gateway 中实现。

**[通过]** 资源管理方面，影像附件、AI raw final、导出文件和向量索引用引用或存储元数据表达，不要求把大对象直接塞入业务表，符合常规 Java 服务资源管理模式。

### 4. 设计一致性

**[通过]** 患者登录和患者资料兼容入口已明确映射到统一认证与患者资料边界，保留 `POST /api/patient/login`、`GET /api/patient/info` 的验收路径，并说明前端 API client、Knife4j 分组和废弃策略。

**[通过]** 全系统事件目录、关键事件表、P0 最小联调、医嘱链路最小依赖、通知投递、状态机/API 副作用和教学裁剪规则已形成可核对矩阵，降低后续事件漂移风险。

**[通过]** `NotificationRequestedEvent` 的生产规则已通过通知触发矩阵固定为直接消费业务事件或显式发布通知请求的唯一口径，避免同一业务动作重复通知或漏通知。

**[通过]** AI 病历流式 final 回写已固定主路径为消费 `AiStreamCompletedEvent(scene=MEDICAL_RECORD_DRAFT)`，`/internal/medical-records/drafts/{draftId}/ai-final` 被限定为内网补偿、运维重放或非流式同步回写命令，并补充了版本仲裁、冲突处理和医生编辑保护。

**[通过]** AI 排班草案已将 `generationStatus`、`draftStatus`、`applyStatus` 和 `ScheduleSuggestionItem.itemStatus` 纳入唯一状态枚举表及状态机表，状态含义、终态和只读规则闭合。

### 5. 设计质量

**[通过]** 服务职责划分清晰，认证、目录、患者、挂号、门诊、医技、处置、处方、收费、药房、病历、AI、通知和运维各自拥有明确数据边界，依赖方向基本围绕事实源、读模型和事件传播展开。

**[通过]** 设计抽象层次符合架构级 OOD 要求，重点覆盖职责、协作、状态、事件、API 口径和部署边界，没有退化为字段级实现规格，也没有缺失到无法指导详细设计。

**[通过]** 可测试性较好：业务服务依赖 AI 场景接口、service token、事件消费者、Outbox/Inbox 和读模型，均可通过 mock、契约测试、幂等测试和最小验收脚本隔离验证。

**[轻微]** 当前方案范围较大，完整 P1/P2 实现对教学团队工程管理要求较高。已有 P0 档位缓解该问题，后续详细设计阶段建议围绕 P0 API 清单和最短验收脚本优先切片，避免一次性铺开所有增强能力。
