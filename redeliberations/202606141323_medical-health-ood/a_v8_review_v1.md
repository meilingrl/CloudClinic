# OOD 设计方案审查报告（v8）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 方案采用实体、值对象、枚举、应用服务、领域服务和读模型的分层抽象，能够在 Java 17 / Spring Boot 3 / Spring Data JPA 中直接映射。`UserAccount`、`Registration`、`VisitCase`、`TreatmentOrder`、`PaymentRecord`、`RefundRecord`、`DispenseRecord`、`MedicalRecordDraft`、`MedicalRecord` 等核心对象均可作为 JPA Entity 或 Embeddable/DTO 实现。

**[通过]** 各状态模型以枚举表达，且已经拆分正式病历状态与病历草稿状态；`MedicalRecordDraftParseStatus`、`MedicalRecordDraftEditStatus` 和 `MedicalRecordStatus` 的职责边界清晰，不存在需要语言层面无法表达的联合类型或动态继承结构。

**[通过]** 设计中的继承与实现关系主要体现在接口型服务、策略类和 DTO 组合上，没有要求 Java 多继承或违反 JPA 聚合边界的模型。检查、检验、处置共享语义但独立落表的设计可通过枚举、接口、抽象基类或组合复用实现。

**[轻微]** `AiOrderSuggestionDecision` 被描述为“确认记录或值对象集合”，后续详细设计时建议明确其最终落表方式，避免实现阶段在 Entity 与 Embeddable 之间反复调整。该点不影响架构级可行性。

### 2. 标准库与生态覆盖

**[通过]** 方案所需能力均在 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Validation、JWT、Axios、Vue Router、Pinia 和 Element Plus 的常规生态覆盖范围内，包括 REST API、事务、Repository、乐观锁、分页筛选、统一异常处理、前端路由守卫和状态恢复。

**[通过]** MySQL 条件唯一约束采用可空 `activeFlag` 或生成列方案，符合 MySQL 可实现路径；并发兜底通过唯一索引、乐观锁、状态条件更新和幂等键组合实现，生态上可行。

**[通过]** AI HTTP Client、模拟 AI Client、RAG 适配和降级记录可由 Spring WebClient/RestClient、普通 Service 封装和 JSON 字段承载，不依赖特殊运行时能力。

**[轻微]** 若课程环境使用较旧 MySQL 版本，生成列方案可能受限。设计已经提供普通可空 `activeFlag` 字段和事务锁兜底，后续实现只需在数据库设计文档中固定一种方案。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring 全局异常处理模型匹配，401/403/404/409/503 等状态码和统一错误响应可通过 `@ControllerAdvice`、自定义异常和 `Result<T>` 实现。

**[通过]** 并发与幂等设计符合 Java/Spring 事务模型。挂号支付成功创建 `VisitCase`、处方支付成功创建 `DispenseRecord(PENDING)`、医技任务保存结果、处置执行记录保存、退款处理和病案归档均可通过事务边界、状态条件更新、唯一约束和幂等键实现。

**[通过]** 资源管理和模块组织适合模块化单体。Controller、ApplicationService、Domain Policy、Repository、Infrastructure Client 的依赖方向清晰，符合 Spring 项目常规组织方式。

**[通过]** 前端长流程恢复依赖后端 `VisitOverview`、`AvailableAction` 和草稿读取接口，而不是依赖本地 Pinia 状态，适合 Vue 3 前后端分离实现。

### 4. 设计一致性

**[通过]** 默认挂号费支付门禁下的 `VisitCase` 创建策略已经闭合：挂号创建仅生成 `Registration` 和挂号费 `PaymentRecord`，支付成功后才创建 `VisitCase`、候诊票并冻结预问诊；未支付取消不进入就诊历史、医生工作台和病案。

**[通过]** 收费员和管理员费用查询能力已经补齐，包含列表、详情、筛选字段、响应字段、角色权限、隐私过滤、退款、发票和日结跳转关系，并同步前端路由和 API client 映射。

**[通过]** 处置 `executionRequired=true/false` 分支已经闭合。需要执行的处置在支付后生成任务并由执行记录闭合；无需执行的处置支付后生成系统闭合记录并直接完成，患者展示、归档条件和退费边界均有对应规则。

**[通过]** `DispenseRecord` 的创建时机和状态真相明确为处方支付成功后幂等创建，药房待发药列表、患者取药状态、退药前置校验和病案归档均读取该记录，不再从 `Prescription(PAID)` 临时推导。

**[通过]** 正式病历和 AI 病历草稿的生命周期已经拆分，生成接口只创建或更新草稿，医生确认保存后才形成正式病历，归档规则也区分草稿恢复与正式病历状态。

### 5. 设计质量

**[通过]** 职责划分总体遵循单一职责：支付、退款、药房、处置执行、医技、病历、病案归档和 AI 能力均有独立服务边界，`VisitCase` 只承担主线索引和阶段，不吞并子流程状态。

**[通过]** 抽象层次适合架构级 OOD。方案没有陷入完整方法签名级实现规格，但已经给出足够的实体、状态、接口、字段表、异常矩阵和前端映射，能够指导后续详细设计与编码。

**[通过]** 可测试性较好。状态机、策略类、应用服务事务、权限过滤、幂等处理、AI 降级和读模型计算均可独立做单元测试或集成测试，前端也可围绕接口 mock 验证路由和页面状态。

**[轻微]** 设计规模较大，实施时建议先固定核心演示路径的最小状态集合和测试优先级，再逐步加入退款人工关闭、发票补打、质量反馈统计等增强能力，避免教学项目一次性实现面过宽。该建议不阻塞当前 OOD 方案通过。
