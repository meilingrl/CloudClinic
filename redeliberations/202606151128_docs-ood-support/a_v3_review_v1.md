# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的核心抽象以实体、值对象、接口、适配器、策略和读模型区分职责，能够映射到 Spring Boot 3 / Java 生态中的 class、interface、enum、JPA entity、DTO、service 和 repository 等常见类型形态。

**[通过]** `MedicalOrderStatusPolicy`、`AiScenarioService`、`SpringAiGateway` 等抽象使用接口表达稳定契约和适配边界，符合 Java 单继承、多接口实现和依赖倒置能力。

**[通过]** 微服务间明确不共享 JPA 实体，只通过 id、快照、DTO、事件 payload 和读模型协作，避免跨服务类型耦合和实体生命周期冲突。

**[通过]** 状态机、AI 场景、业务类型、事件类型、通知类型、角色类型等均可用 enum 或实体配置表达；其中角色和权限被设计为实体而非硬编码枚举，能支撑管理端动态配置需求。

### 2. 标准库与生态覆盖

**[通过]** 设计使用的 Spring Boot 3、Spring MVC、Spring Data JPA、Spring AI、OpenFeign/REST、JWT、Knife4j、MySQL、Redis、消息队列或 Outbox 轮询、SSE、WebSocket、Vue 3、Pinia、Element Plus 等能力均属于常见生态覆盖范围。

**[通过]** AI 能力通过 `ai-service` 内部的 Spring AI 统一封装，覆盖 ChatClient、ChatModel、EmbeddingModel、VectorStore、结构化输出和 streaming API；业务服务避免裸 HTTP API 直连模型，满足需求范围变化。

**[通过]** RAG、Prompt 模板、Embedding 任务、向量索引、AI 流式片段持久化、影像 overlay JSON、WebSocket 通知补拉、Outbox/Inbox 幂等消费等设计均可由常用库和基础设施组合实现。

**[通过]** 发票、日结、模拟支付、退款、药房、医技、处置、病案归档等业务闭环没有依赖超出教学项目常规技术栈的不可得能力。

### 3. 语言特性可行性

**[通过]** 错误处理策略区分参数错误、权限错误、状态冲突、服务不可用、AI 降级、事件失败、收费失败等类型，可映射为 Spring MVC 全局异常处理、统一响应结构和业务异常层级。

**[通过]** 并发设计使用数据库唯一约束、乐观锁版本号、状态条件更新、幂等键、事件版本、Outbox/Inbox 和补拉游标，符合 Spring/JPA/MySQL 与微服务最终一致性实现方式。

**[通过]** SSE 用于 AI 流式响应、WebSocket 用于业务通知的职责拆分清晰；`AiStreamSession`、`AiStreamFragment`、sequence、Last-Event-ID、取消、状态查询和最终结果查询足以指导服务端实现。

**[通过]** 资源管理方案将模型连接、向量库、对象存储、WebSocket 会话、SSE 连接和消息事件放在基础设施边界内，业务真相通过持久化实体和事件记录表达，避免运行时资源成为唯一事实源。

**[通过]** 包/模块结构以 Controller、Application Service、Domain、Repository、Infrastructure、Event Adapter 分层组织，符合 Spring Boot 微服务项目组织方式。

### 4. 设计一致性

**[通过]** 设计明确整个项目以微服务作为实际落地架构，包含服务边界、数据归属、服务间依赖、REST/Feign、事件协作、跨服务一致性、幂等补偿、网关、JWT/服务间鉴权、Knife4j 文档和部署联调方式，不是模块化单体或未来拆分说明。

**[通过]** `catalog-service` 覆盖科室、员工/医生、排班、药品、检查项目、检验项目、处置项目、处方模板和角色权限协作；API 层补充了增删改查、启停、筛选、处方模板发布、套用和版本查询，能够支撑管理端必做能力。

**[通过]** `billing-service` 作为收费、费用明细、支付、退款、发票、发票打印记录和日结唯一事实源，并补充费用创建、明细查询、支付、退款申请/确认/处理、发票详情/补打/作废、日结生成/查询/明细/导出接口，形成费用闭环。

**[通过]** 处置订单事实源归属 `outpatient-service`，执行任务归属 `treatment-service`；状态机、统一医嘱确认事件、支付成功后执行任务创建和完成事件回写读模型形成闭环。

**[通过]** AI 排班草案由 `ai-service` 生成、`catalog-service` 保存和应用，`ScheduleSuggestionDraft`、`ScheduleSuggestionItem`、`ScheduleConflict` 支撑冲突校验、部分采纳、人工修改和正式排班落地。

**[通过]** 预问诊/分诊职责已区分：`patient-service` 负责会话创建、消息追加、调用分诊、摘要、绑定挂号/就诊和医生端授权读取；`ai-service` 仅提供受控 AI 场景接口。

**[通过]** 检查/检验 AI 初步报告、影像 AI、病历生成、处方审核、诊断辅助、医嘱建议、RAG、Prompt 模板、流式响应、通知、病案归档等必做与拓展能力均进入服务设计、核心抽象、行为契约和 API 契约。

### 5. 设计质量

**[通过]** 服务职责划分总体遵循单一职责：认证授权、目录主数据、患者预问诊、挂号候诊、门诊事实源、医技执行、处置执行、处方、收费、药房、病历病案、AI、通知均有清晰边界。

**[通过]** 抽象层次符合架构级 OOD 要求。设计没有陷入字段/方法签名细节，但已给出足以指导详细设计和实现的聚合归属、状态机、事件、API 分组、同步/异步边界和部署拓扑。

**[通过]** 跨服务一致性采用 Saga、Outbox/Inbox、幂等键、事件 payload 规范、失败重试和死信重放，能够指导微服务实现中的补偿与可靠性处理。

**[通过]** 可测试性较好。业务服务通过场景化 AI API、目录查询、费用服务、事件适配器和通知事件解耦，可在单元测试中 mock 外部服务，在集成测试中验证事件消费、幂等和状态推进。

**[轻微]** 后续详细设计阶段可进一步拆分各服务的 DTO、错误码枚举、事件 schema 版本和权限点清单，以便前后端并行开发和契约测试；该项属于实现细化，不影响当前架构级 OOD 通过。
