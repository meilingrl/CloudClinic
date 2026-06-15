# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计采用 Java / Spring Boot 3 生态中常规且可实现的类型形态：实体使用 JPA Entity，跨模块协作用 ApplicationService、Policy、Repository、DTO、枚举和值对象表达，符合 Java 单继承、多接口实现和注解式持久化模型。

**[通过]** `VisitCase`、`Registration`、`PaymentRecord`、`RefundRecord`、`Prescription`、`MedicalTechTask` 等聚合和实体边界清晰；`VisitOverview`、`AvailableAction` 等读模型不承担状态真相，避免了领域实体与页面 DTO 混用。

**[通过]** 状态机通过 `RegistrationStatus`、`ClinicalOrderStatus`、`MedicalTechTaskStatus`、`PrescriptionStatus`、`RefundStatus` 等枚举表达，可直接落为 Java enum 与数据库 varchar / enum-like 字段。状态转移由 Policy / ApplicationService 控制，类型交互模式可实现。

**[通过]** AI 医嘱建议确认链路新增 `AiOrderSuggestionDecision`、`OrderSuggestionConfirmation`，并让正式检查、检验、处置订单只引用确认后的决策记录；这种设计可通过独立实体或嵌入式值对象集合实现，不依赖 Java 类型系统不支持的能力。

**[通过]** 设计中没有要求 Java 多继承、运行期结构类型、协变集合写入等不可行特性。对于检查、检验、处置共用医嘱语义但独立落表的方案，也可通过接口、抽象基类、组合工具类或领域服务复用规则。

### 2. 标准库与生态覆盖

**[通过]** 后端所需能力均在 Spring Boot 3 常用生态范围内：Spring MVC 提供 REST API，Spring Data JPA 支持实体持久化、乐观锁和 Repository，MySQL 支持事务、索引、唯一约束、JSON 字段和生成列，Validation 支持 DTO 参数校验，Knife4j / Swagger3 支持接口文档。

**[通过]** JWT 鉴权、Axios 拦截器、Vue Router、Pinia、Element Plus、分页列表、表单校验、loading / error 状态等前端能力均属于 Vue 3 + TypeScript 常规实现范围。

**[通过]** AI 能力通过 HTTP Client、模拟 AI Client、RAG 适配和 `AiInteractionRecord` 封装，不绑定具体模型 SDK；真实大模型、课程接口和模拟服务均可通过接口适配实现。

**[通过]** 条件唯一约束采用 MySQL 可执行方案：`activeFlag` 可空列或生成列配合组合唯一索引，能覆盖 `payment_records`、`treatment_execution_tasks`、`dispense_records`、`pharmacy_return_records` 的“当前有效唯一”需求。设计同时保留应用层状态条件更新、幂等号和 409 冲突转换，生态假设合理。

**[轻微]** 字段表中部分 JSON 字段，如退药明细、库存结果、病案摘要、知识库标签，可在详细设计阶段进一步决定使用 MySQL JSON 类型、文本字段或明细表。当前作为架构级设计不阻塞实现。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring Boot 可行实践匹配：全局异常处理器统一处理 400、401、403、404、409、503，业务状态冲突、并发冲突和 AI 降级均有明确返回语义。

**[通过]** 并发设计使用数据库事务、乐观锁 `version`、唯一约束、状态条件更新和幂等号，能覆盖号源扣减、支付、退款、医技结果提交、发药、退药和归档等高并发敏感点。

**[通过]** 资源管理和外部调用策略可实现：AI 调用可同步实现，失败写入 `AiInteractionRecord` 并返回降级结构；后续也可升级为异步任务或轮询，不改变领域模型。

**[通过]** 医技结果保存强制引用 `taskId`、`orderId`、`orderVersion` 和幂等号，并在同一事务推进结果、任务、订单三者状态，可在 Spring `@Transactional` 事务边界内实现，避免绕过任务生命周期。

**[通过]** 处方确认前强制 AI 审核或受控降级绕过的策略可实现：确认接口校验 `aiReviewRecordId`、审核状态、处方明细版本和绕过字段，冲突返回 409；这与 Java / Spring 的 DTO 校验和业务校验模型匹配。

**[通过]** 模块 / 包结构以模块化单体组织，Controller、ApplicationService、Domain Policy、Repository、Infrastructure Client 分层清晰，符合 Spring Boot 项目组织方式。

### 4. 设计一致性

**[通过]** 设计围绕 `VisitCase` 主线和各子流程状态机展开，挂号、候诊、医嘱、医技、处置、处方、支付、退款、发药、病历、病案和 AI 记录之间的协作关系形成闭环。

**[通过]** 本轮重点反馈均已落到可实现契约：AI 医嘱建议通过医生决策转换为正式订单；挂号费进入支付门禁并覆盖取消退费；检查 / 检验任务与医嘱状态同步；条件唯一约束有 MySQL 落库方案；处方 AI 审核不可被无记录路径绕过；管理端页面与基础资料接口完成映射。

**[通过]** 依赖方向合理。基础资料被业务模块读取，支付和退款作为通用能力为挂号、医嘱、处方、退药服务，AI 能力只产出建议和记录，不直接创建正式医疗对象，前端通过 `VisitOverview` 和 `AvailableAction` 恢复长流程，不自行推断后端状态。

**[通过]** 行为契约足以指导后续详细设计：主要 API 已给出角色、请求字段、响应字段、状态校验、幂等行为、409 冲突和降级路径。架构级设计没有必要继续要求完整 Java 方法签名。

**[轻微]** `ClinicalOrderStatus` 同时服务检查、检验和处置，实际编码时可根据团队复杂度选择共用枚举或拆分为更窄枚举。当前设计已说明三类订单独立落表和共享语义，不构成一致性问题。

### 5. 设计质量

**[通过]** 职责划分符合单一职责原则。挂号、坐诊、医技、处置、处方、支付、退款、药房、病历病案、AI、质量反馈和管理端基础资料都有独立服务边界和持久化边界。

**[通过]** 抽象层次与教学项目定位匹配。设计没有强制微服务、真实支付、真实 HIS/LIS/PACS 或复杂医疗合规体系，但保留了模块边界、状态机、AI 降级、历史快照和归档追溯能力，便于演示和扩展。

**[通过]** 设计便于测试。应用服务可围绕状态转移、权限、幂等、并发冲突、AI 降级和退款联动编写单元测试或集成测试；AI Client、Repository、支付和退款服务都具备可 mock 的接口边界。

**[通过]** 前端可编码性较好。路由、Pinia store、API client、角色守卫、关键页面到接口映射和管理端页面到基础资料接口映射均已明确，前端无需重新设计主要信息架构。

**[轻微]** 设计规模较大，详细设计和编码阶段应优先切分 MVP 主流程测试用例，例如“挂号支付门禁”“AI 建议确认开单”“医技结果回流”“处方 AI 审核确认”“支付发药归档”，避免一次性实现全部扩展能力导致交付风险。该建议不影响 OOD 方案通过。
