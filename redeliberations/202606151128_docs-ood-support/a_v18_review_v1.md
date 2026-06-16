# OOD 设计方案审查报告（v18）

## 审查结果

REJECTED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案中的核心类型形态与 Java/Spring Boot 3 的类型系统能力匹配。聚合根、实体、值对象、状态枚举、策略接口、适配器、读模型、事件 payload 和 DTO 均可用 Java class、record、enum、interface、Spring component 和 JPA entity 组合实现。

**[通过]** 多服务边界下未要求跨服务共享 JPA 实体，事件与快照通过 id、payload 和 DTO 传递，符合 Java 单继承、多接口实现和 Spring 分层工程的可实现方式。

**[轻微]** `ScheduleSuggestionDraft` 同时拆分 `generationStatus`、`draftStatus`、`applyStatus`，实现上需要避免把三个状态枚举混成一个实体生命周期判断。建议后续详细设计中为状态转换提供专门策略或领域方法，避免 Controller 直接组合条件。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 REST、JWT、Spring MVC、Spring Data JPA、MySQL、Knife4j、Spring AI、WebSocket、SSE、Outbox/Inbox、Feign 或 HTTP client、Docker Compose、Flyway/Liquibase 等能力均在 Spring Boot 3 生态或常见 Java 生态中具备可落地实现。

**[通过]** P0 教学档位允许用 HTTP outbox-poller 或内存 broker 替代完整消息中间件，同时保留 Outbox/Inbox 和事件名，生态假设合理。

### 3. 语言特性可行性

**[通过]** 错误处理采用统一响应、全局异常、错误码、状态冲突 409、下游不可用 503、幂等记录和业务状态条件更新，符合 Java/Spring 常规实现方式。

**[通过]** 并发控制依赖数据库唯一约束、乐观锁、幂等键、Outbox/Inbox 和事件版本，可在 MySQL、JPA 和 Spring 事务模型中实现。

**[一般]** AI 病历 final 回写入口仍存在可见契约冲突。正文明确 `POST /api/medical-records/drafts/{draftId}/ai-final` 只作为 `ai-service` 内部补偿命令、运维重放命令或非流式同步回写命令，不作为前端可直接调用的第二条业务入口；但 API 表仍把调用角色列为“门诊医生、`ai-service` 服务间”，且 `drafts/generate` 的副作用仍写成“流式 final 由 completion 消费或 final 回写接口入草稿”。这会使实现者保留医生端直接调用 `/ai-final` 的路径，与本轮要求的唯一主路径和双入口收敛目标冲突。

### 4. 设计一致性

**[通过]** 患者兼容入口已补齐，`POST /api/patient/login`、`GET /api/patient/info` 与统一认证、患者资料、前端 API client、Knife4j 分组和验收口径之间的关系清晰。

**[通过]** 事件目录覆盖矩阵已经补充 P0、关键事件表、医嘱链路最小依赖、Outbox/Inbox、通知投递、教学裁剪和状态机/API 副作用位置，比上一版更容易核对。

**[一般]** 通知触发矩阵与关键事件表/消费者表对 `AiHighRiskDetectedEvent` 的消费口径不一致。通知矩阵规定 AI 高风险提醒由 `ai-service` 显式发布 `NotificationRequestedEvent`，且 `notification-service` 不从普通 AI completion 重复生成；但关键事件表仍将 `AiHighRiskDetectedEvent` 的消费者列为 `notification-service`，失败处理也写成“通知失败不回滚 AI 记录，进入通知重试”，状态机表也写 `AiStreamSession` 发布 `AiHighRiskDetectedEvent` 后“通知服务推高风险”。这使高风险通知到底由通知服务直接消费高风险事件生成，还是由 `ai-service` 生产 `NotificationRequestedEvent` 生成，出现双路径歧义，可能导致重复通知或漏通知。

**[轻微]** 事件目录覆盖矩阵把 `NotificationRequestedEvent` 标为 P0，但最小端到端演示路径写“通知可 WebSocket 或 REST 补拉”。该表述可以成立，但建议进一步说明 P0 至少必须落 `NotificationRequestedEvent` 和 `NotificationRecord`，WebSocket 在线推送可被 REST 补拉替代，以免验收口径被理解为通知事件也可裁剪。

### 5. 设计质量

**[通过]** 服务边界、数据所有权、同步/异步通信、Saga、状态表、API 矩阵、前端 store、部署档位和 P0 最短路径整体职责清晰，抽象层次适合架构级 OOD。

**[通过]** 教学最小微服务落地档位保留服务级 schema/API/包/Knife4j/Outbox 边界，同时允许合并部署单元，较好平衡了微服务约束与教学可运行性。

**[轻微]** 当前设计体量非常大，后续详细设计应优先抽取 P0 验收脚本、P0 API 清单和 P0 事件清单作为实现起点，否则学生团队容易被 P1/P2 能力干扰。

## 修改要求（REJECTED 时存在）

- **问题**：AI 病历 final 回写 API 表仍允许门诊医生调用 `/api/medical-records/drafts/{draftId}/ai-final`，与正文“仅内部补偿/运维重放/非流式同步回写，不作为前端直接调用入口”的设计决策冲突。
- **原因**：本轮重点要求消除 AI 流式 completion final 双入口。若 API 契约仍把门诊医生列为调用角色，前端、Controller 和验收脚本可能继续实现医生端直接回写 final，导致事件消费主路径与 REST 回写路径并存，仲裁规则虽有描述但入口边界仍不闭合。
- **建议方向**：将该 API 的调用角色收敛为 `ai-service` 服务间、`ops-service` 运维重放或 `medical-record-service` 内部命令；从公开前端 API 表中移除门诊医生角色，或明确标记为 `/internal/...` 且必须 service token scope。`POST /api/medical-records/drafts/generate` 的副作用说明也应改为“流式 final 主路径由 `AiStreamCompletedEvent` 消费写回；内部补偿命令仅用于重放和非流式同步回写”，避免“或 final 回写接口”被前端实现为第二入口。

- **问题**：AI 高风险通知的生产路径在通知矩阵和事件契约中存在双口径。
- **原因**：通知触发矩阵规定由 `ai-service` 显式发布 `NotificationRequestedEvent`，但关键事件表和状态机仍暗示 `notification-service` 直接消费 `AiHighRiskDetectedEvent` 生成通知。该冲突会破坏“同一业务事件唯一通知生成路径”的新增规则，导致重复通知、漏通知或实现团队选择不同路径。
- **建议方向**：二选一固定唯一口径。若采用矩阵中的显式请求路径，则 `AiHighRiskDetectedEvent` 的消费者不应包含 `notification-service`，或只能写为相关业务服务/`ai-service` 内部处理后发布 `NotificationRequestedEvent`；关键事件表的副作用应改为“触发 `ai-service` 或业务服务发布 `NotificationRequestedEvent`”，通知服务只消费请求事件。若改为通知服务直接消费高风险事件，则通知矩阵中 AI 高风险提醒应改为 direct consume，并禁止 `ai-service` 再发布同类 `NotificationRequestedEvent`。
