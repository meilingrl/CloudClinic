# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计采用 Spring Boot 3、Spring Data JPA、MySQL 与 Vue 3/TypeScript 的常规分层方式，实体、枚举、应用服务、领域策略、DTO、读模型和 Repository 边界清晰，可用 Java class、enum、service interface / implementation 与 JPA entity 落地。

**[通过]** 本轮重点修复涉及的状态口径均可由枚举和字段组合表达：处方确认后以 `PrescriptionStatus.PAYMENT_PENDING` 持久化，医生确认通过 `confirmedAt`、`confirmedBy` 或审计事件表达；过号由 `QueueTicketStatus.PASSED` 与 `RegistrationStatus.WAITING` 组合表达；退款最终失败人工关闭由 `FAILED_FINAL + closedFlag/closedAt/closeReason/closedBy` 表达；AI 医嘱建议拒绝与撤销通过 `activeFlag`、`voidReason`、`voidedAt` 和唯一约束表达。

### 2. 标准库与生态覆盖

**[通过]** 设计所需能力均在 Spring Boot、Spring MVC、Spring Data JPA、Bean Validation、JWT、Knife4j、MySQL、Vue 3、Pinia、Axios 与 Element Plus 的常见生态覆盖范围内。

**[通过]** MySQL 对组合唯一索引、乐观锁、状态条件更新、JSON 快照字段和常规 datetime / decimal 字段均可支持；文档同时给出 activeFlag 与生成列两种当前有效唯一约束方案，具备落库可行性。

### 3. 语言特性可行性

**[通过]** 错误处理以统一响应、HTTP 状态码、业务 409 冲突、幂等号和状态条件更新表达，符合 Spring MVC 应用服务编排方式。

**[通过]** 并发风险点集中在号源、叫号、支付、退款、处方确认、发药、退药和归档，设计使用乐观锁、唯一约束、状态条件更新和幂等号作为并发控制手段，可在 Java + JPA + MySQL 中实现。

### 4. 设计一致性

**[通过]** 处方确认后的状态口径已统一：确认事务写入确认审计、创建 `PaymentRecord(PRESCRIPTION, prescriptionId)`，处方直接进入 `PAYMENT_PENDING`，不暴露可停留的 `DOCTOR_CONFIRMED` 状态；接口、状态机、字段表和药房待发药规则一致。

**[通过]** 过号后的状态同步已统一：过号后 `QueueTicketStatus=PASSED`、`RegistrationStatus=WAITING`，过号展示和重叫优先级由候诊票状态、passedCount、passedAt 承载；默认普通叫号跳过过号票，医生显式重叫。

**[通过]** 退款 `FAILED_FINAL` 且人工关闭的承载方式已闭合：`FAILED_FINAL` 本身不等于关闭，必须写入 closedFlag、closedAt、closeReason、closedBy；退款处理接口和病案归档规则均以 `FAILED_FINAL && closedFlag=true` 作为可归档终态。

**[通过]** AI 医嘱建议拒绝后的唯一约束和更正规则已明确：拒绝记录默认 `activeFlag=1` 且不可再次消费；允许撤销时必须先作废原确认记录并置 `activeFlag=0`，再以新幂等号生成新的采纳或修改确认记录。

**[通过]** 管理端新增/编辑 DTO 已补充最小附录，覆盖员工/账号、排班、药品、检查项目、检验项目、处置项目、处方模板含明细、知识库条目的 create/update 字段、不可修改字段、启停影响和响应口径，符合本轮最小闭环要求。

### 5. 设计质量

**[通过]** 模块职责边界清晰，`VisitCase` 保持总体阶段和归档索引，各子流程保留独立状态机，避免把挂号、医嘱、处方、支付、退款、发药和病案状态压缩到单一对象。

**[通过]** 本轮修复保持最小范围，没有引入真实 HIS、医保、税控、设备、复杂审批、导入导出或生产级权限矩阵等超出教学项目的范围。

**[轻微]** 管理端 DTO 附录仍是架构级最小字段说明，后续编码前可按页面表单和 Bean Validation 进一步拆分具体字段类型、长度和错误码；该问题不影响当前 OOD 通过。
