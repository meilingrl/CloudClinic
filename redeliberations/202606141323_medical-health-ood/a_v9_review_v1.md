# OOD 设计方案审查报告（v9）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计采用 Java / Spring Boot 3 可直接承载的实体、DTO、Repository、ApplicationService、Policy、枚举和值对象划分。核心状态如 `VisitCaseStage`、`RegistrationStatus`、`PrescriptionStatus`、`DispenseStatus`、`CaseArchiveStatus`、`PrescriptionAiReviewStatus` 等均适合用 Java enum 表达；应用服务、策略对象、AI Client、Repository 等抽象适合用 class 或 interface 表达，未出现 Java 单继承、多接口实现、泛型或可见性规则无法支持的类型关系。

**[通过]** 当前版本已将处方级状态、就诊阶段和发药状态拆开表达：处方支付后 `PrescriptionStatus=PAID`，主流程由 `VisitCaseStage.PHARMACY_PENDING` 表达，药房待办由 `DispenseStatus.PENDING` 表达，避免把未定义的 `PHARMACY_PENDING` 写入处方状态机。该设计在 Java enum、JPA 字段映射和前端 TypeScript 联合枚举中均可实现。

**[通过]** 已支付退号后的归档状态使用 `CaseArchiveStatus.CANCELLED` 或 `NOT_REQUIRED`，并在 `VisitCase.archiveStatus` 与可选 `CaseArchive` 快照之间明确落库策略。该状态枚举和表字段约束可在 Java enum、MySQL varchar / enum-like 字段和 JPA `@Enumerated(EnumType.STRING)` 中直接实现。

**[通过]** AI 处方审核失败不再进入 `PrescriptionStatus`，而通过 `PrescriptionAiReviewStatus` 视图状态、`AiInteractionRecord.callStatus/parseStatus/failureReason` 和可执行动作表达。该拆分避免了处方实体状态机和 AI 调用状态的类型混杂，符合 Java 类型建模习惯。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 REST API、JWT 鉴权、Validation、全局异常处理、Knife4j 文档、Spring Data JPA Repository、MySQL 持久化、事务、乐观锁、幂等号、HTTP AI Client、Vue Router、Pinia、Axios 和 Element Plus 均在 Spring Boot 3 / Vue 3 生态中有成熟支撑。

**[通过]** 字段表使用 `Long`、`String`、`BigDecimal`、`LocalDate`、`LocalDateTime`、`Boolean`、`Integer`、JSON 文本等类型，均可由 Java 标准库、Jakarta Persistence、Hibernate 和 MySQL 常规能力覆盖。MySQL 对“当前有效唯一”的条件唯一需求通过可空 `activeFlag` 或生成列组合唯一索引表达，属于可落库方案。

**[通过]** 收费员确认支付接口新增后，线下或模拟支付、发票、日结和审计字段均可由现有支付服务、事务事件和 JPA Repository 实现，不依赖不可获得的外部支付或医院系统能力。

### 3. 语言特性可行性

**[通过]** 错误处理策略采用统一 `Result<T>`、HTTP 401/403/404/409/503 和全局异常处理，符合 Spring MVC 与 Java 异常机制。状态冲突、幂等重复、越权和 AI 降级均有明确返回语义。

**[通过]** 并发设计主要依赖数据库唯一约束、幂等号、状态条件更新、可选 `SELECT ... FOR UPDATE` 和 JPA 乐观锁版本字段，符合 Spring 事务与 MySQL InnoDB 的常规能力。挂号号源扣减、支付成功生成下游任务、发药记录幂等创建和退款处理均具备可实现的并发控制方向。

**[通过]** 资源管理和外部 AI 调用通过 `AiApplicationService`、AI HTTP Client、模拟 AI Client、调用记录和降级结果隔离，符合 Spring 组件化管理、超时配置和失败降级模式。前端通过 loading、错误提示、刷新恢复和可执行动作处理异步状态，符合 Vue 3 / Pinia 的实现方式。

**[通过]** 模块/包结构采用模块化单体，Controller、ApplicationService、Policy、Repository、Infrastructure 的依赖方向清晰，可按 Spring Boot 项目组织落地。前端路由、store 和 API client 也按角色和业务模块分组，符合 Vue 3 项目组织方式。

### 4. 设计一致性

**[通过]** 当前版本围绕 `VisitCase` 主线和独立子流程状态机组织挂号、医嘱、支付、退款、处方、发药、病历和归档，职责边界清晰。`VisitCase` 只保存总体阶段和当前指针，不吞并检查、检验、处置、处方、支付、发药等子流程状态，避免了状态职责混乱。

**[通过]** 上一轮指出的五个问题已形成闭环：处方支付响应不再返回未定义处方状态；已支付退号有可落库归档状态；AI 审核失败有独立视图状态和 AI 调用记录表达；收费员支付确认有写接口和前端 API 映射；医生列表/详情、病历列表/详情、患者电子病历视图已补充请求字段、响应字段、权限过滤、分页和错误场景。

**[通过]** 业务协作链路闭合。支付成功可触发挂号入队、医技任务、处置任务或系统闭合记录、处方待发药、发票和病案完整性刷新；退款、退药、发票补打、结果更正和病案补充均有对应记录或接口，不存在关键流程只读不可写或状态无来源的问题。

**[通过]** 模块依赖方向合理。AI 能力只生成建议、草稿、风险提示或初步报告，正式医疗对象必须由医生、医技人员或药房人员确认；前端 `AvailableAction` 来自后端读模型，避免前端自行推断业务状态。未发现循环依赖会导致实现不可行。

### 5. 设计质量

**[通过]** 职责划分整体符合单一职责原则。支付与退款分离、正式病历与 AI 草稿分离、处方状态与 AI 审核视图状态分离、发药状态与处方状态分离、病案归档与子流程状态分离，这些拆分降低了状态机耦合度，便于后续详细设计和编码实现。

**[通过]** 抽象层次符合架构级 OOD 交付物定位。方案没有陷入具体方法签名和代码级实现细节，但为核心实体、状态、接口契约、字段表、前端页面映射、并发和幂等策略提供了足够约束，可以指导后端 DTO、JPA 实体、Repository、Service 和前端 API client 编码。

**[通过]** 可测试性较好。应用服务和策略对象可通过 Repository、AI Client、支付/退款/药房/医技服务的 mock 隔离测试；状态机和接口契约可用单元测试及集成测试覆盖；前端页面依赖明确 API client 和可执行动作，便于 mock 接口进行组件和页面测试。

**[轻微]** 设计文档规模较大，后续实现阶段建议从当前架构级设计中提取独立 API 文档、状态机表和 ER 图，避免开发成员直接在长文档中查找接口和字段时发生遗漏。该问题不影响当前 OOD 设计可行性。
