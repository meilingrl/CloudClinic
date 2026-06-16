# OOD 设计方案审查报告（v19）

## 审查结果

REJECTED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中的核心抽象以 Java / Spring Boot 3 可落地的 class、interface、enum、值对象、聚合根和服务组件表达，未发现违反 Java 单继承、多接口实现、泛型或 Spring 分层能力的设计决策。`MedicalOrderStatusPolicy`、`TreatmentOrderStatusPolicy`、`AiScenarioService` 等策略和场景接口可通过 Java interface 实现，状态枚举、DTO、事件 payload 和 JPA 实体边界也符合常规实现方式。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 Spring Boot 3、Spring MVC、Spring Data JPA、Spring AI、Spring Cloud Gateway、OpenFeign、Knife4j、MySQL、RabbitMQ 或 Outbox poller、Redis、MinIO / 本地文件服务、Vue 3、Pinia、Axios、Element Plus 等均属于可用或常见生态能力。SSE、WebSocket、Outbox / Inbox、幂等表、Actuator health、Docker Compose 服务名路由和 Feign base-url 配置均可在该技术栈中实现。

### 3. 语言特性可行性

**[通过]** 错误处理、幂等、乐观锁、事务边界、Outbox 事件、服务间 token、AI 流式 SSE、WebSocket 通知和资源访问授权的设计与 Java / Spring Boot 及 Vue 3 前端能力匹配。设计没有要求语言运行时不支持的协程、宏、动态类型注入或跨库事务能力；跨服务一致性也明确采用最终一致、Saga 和补偿，而非不可行的分布式本地事务。

### 4. 设计一致性

**[一般]** `RefundSucceededEvent` 的 P0 口径在事件覆盖矩阵、P0 事件清单和最小验收脚本之间不一致。事件覆盖矩阵将 `RefundSucceededEvent` 标为 `P0 最小联调=是`，并写明“P0 只覆盖未执行退款”；同一章节又规定 P0 事件必须同时出现在全系统目录、关键事件表、相关状态机和最小验收脚本。但后续 P0 最小验收事件清单没有列入 `RefundSucceededEvent`，微服务最小独立部署清单的最短端到端演示也没有包含退款操作，联调工程约定中的最小验收脚本同样没有断言任何退款成功事件。这会导致实现和验收无法判断 P0 是否必须执行退款链路，属于设计内部契约不一致。

### 5. 设计质量

**[通过]** 总体职责划分清晰，服务边界、数据所有权、网关、认证、AI 服务、通知、收费、医技、处置、处方、药房、病案和运维边界均有明确归属。设计相较上一轮已将微服务实际落地形态、双链路 P0 验收、Prompt / RAG / 排班等必做能力和版本标识统一到 v19，整体可指导后续详细设计和实现。当前主要质量风险来自 P0 退款事件口径不一致，而不是抽象层次或职责划分本身。

## 修改要求（REJECTED 时存在）

- **问题**：`RefundSucceededEvent` 在事件覆盖矩阵中被标为 P0 必须覆盖，但 P0 最小事件清单和最小验收脚本没有包含退款链路。
- **原因**：设计正文明确要求 P0 事件必须同时出现在事件目录、关键事件表、状态机和最小验收脚本。当前同一设计中既声明退款成功事件是 P0，又没有把它纳入 P0 清单和脚本，导致验收边界自相矛盾，后续实现者可能遗漏或误判退款能力是否属于 P0 必过。
- **建议方向**：统一 P0 退款口径。若 `RefundSucceededEvent` 确实是 P0，则应把它加入 P0 最小验收事件清单和最小验收脚本，明确至少执行一个未开始医技任务或未开始处置任务的退款成功路径，并断言 `RefundSucceededEvent` 及相应取消事件。若退款不属于 P0 冒烟脚本，则应将事件矩阵中的 `RefundSucceededEvent` 改为 `P0 最小联调=否`，并保留“完整交付必做”的说明，同时确保医嘱链路最小依赖与最终交付事件契约不被削弱。
