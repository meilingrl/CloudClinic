# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计采用 Spring Boot 3、Spring MVC、Spring Data JPA 和 MySQL 的模块化单体结构，核心抽象以实体、应用服务、领域策略、枚举状态和读模型组织，符合 Java 类型系统与 Spring 分层实现方式。

**[通过]** 医技任务、处置执行任务、退款记录、退款操作日志等新增或调整对象均可映射为 JPA Entity；`PaymentBusinessType`、`RefundStatus`、`MedicalTechTaskStatus`、`ClinicalOrderStatus` 等可用 Java enum 表达；`VisitOverview`、`AvailableAction` 等读模型可用 DTO 或投影实现。

**[通过]** 执行类任务拆分接收、开始、完成阶段幂等号，不依赖多继承或无法表达的类型关系；退款主表与操作日志的一对多关系也符合 JPA 建模能力。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的集合、事务、REST、JWT、JPA Repository、MySQL 唯一约束、乐观锁、JSON 快照和统一异常处理均在 Spring Boot 3、Spring Data JPA、MySQL 与常用 Java 生态内可实现。

**[通过]** `refund_operation_logs` 的阶段幂等唯一约束、执行任务的 `currentUniqueKey` 当前有效唯一方案、`expectedVersion` 乐观并发控制，均可通过 MySQL 唯一索引、JPA `@Version` 或条件更新实现。

**[通过]** 设计未引入生产级 HIS、医保、真实支付、真实设备、PACS/LIS 对接等超出教学演示平台的外部生态依赖，范围保持在可联调、可演示的教学系统内。

### 3. 语言特性可行性

**[通过]** 错误处理以 400/401/403/404/409/503 与统一响应包装表达，符合 Spring MVC 全局异常处理模式。

**[通过]** 并发策略以事务、状态条件更新、乐观锁、唯一约束和幂等号组合实现，没有要求不可行的语言级并发能力。

**[通过]** 医技和处置任务的 `IN_PROGRESS` 进入路径已明确为显式 start 接口；`startedAt`、接收/开始/完成阶段幂等号、409 冲突规则和自动开始教学简化模式均可在 Java 应用服务事务中实现。

**[通过]** 退款多阶段幂等和失败重试通过 `RefundOperationLog` 持久化，申请、确认、处理、取消、关闭最终失败等阶段按 `refundId + operationType + idempotencyKey` 唯一，可行且与 Java/Spring 事务边界兼容。

### 4. 设计一致性

**[通过]** 第 7 轮要求的执行任务状态契约已在状态机、应用服务、医技接口、处置接口、字段表、异常矩阵和前端按钮语义中闭合。接收只进入 `ACCEPTED`，开始执行进入 `IN_PROGRESS`，AI 初步报告不触发执行中，最终结果或执行记录保存要求已开始。

**[通过]** 处置任务补充 `startedAt` 和开始执行接口，字段表中 `treatment_execution_tasks` 包含 `startedAt`、`startIdempotencyKey`、状态必填规则和当前有效唯一约束，消除了上一轮医技与处置口径不一致的问题。

**[通过]** 退款幂等和失败重试持久化已在退款状态机、申请/确认/处理/详情接口、`RefundApplicationService`、`refund_records`、`refund_operation_logs`、异常矩阵、归档条件和并发设计中闭合。详情接口的状态流转、失败记录和幂等号摘要明确来自操作日志。

**[通过]** 历史已闭合事项未被回退：处方支付成功后由支付服务推进 `PAID`，药房待发药列表按 `PrescriptionStatus=PAID` 派生；退药退款复用 `PRESCRIPTION` 类型并关联 `relatedReturnRecordId`；检查、检验、处置支付成功后的任务生成口径、部分退药边界、发票补打和条件唯一约束仍保持一致。

### 5. 设计质量

**[通过]** 设计维持模块化单体和教学演示平台边界，未扩大为生产级 HIS；新增内容集中在第 7 轮两个缺口，属于最小闭环修复。

**[通过]** 职责划分清晰：`MedicalTechApplicationService` 负责医技接收、开始、结果；`TreatmentApplicationService` 负责处置申请、任务、开始、执行记录；`RefundApplicationService` 负责退款主流程与操作日志；`PaymentRecord` 继续表达原支付事实而非承载多阶段退款历史。

**[通过]** 新增操作日志和阶段幂等使退款流程更可测试；执行任务的状态条件和 expectedVersion 使前端按钮、审计时间和并发冲突都能被单元测试或集成测试覆盖。

