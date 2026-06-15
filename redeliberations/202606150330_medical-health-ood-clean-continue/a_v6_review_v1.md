# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 当前方案采用 Spring Boot 3 + Java 生态下常规的实体、值对象、枚举、应用服务、领域策略和 Repository 分层形态，`PrescriptionStatus`、`PaymentStatus`、`RefundStatus`、`DispenseStatus`、`VisitCaseStage` 等状态枚举边界清晰，可通过 Java enum、JPA Entity、Service 和 Policy 组合实现。

**[通过]** 处方支付成功后的状态推进规则已收敛为 `PaymentApplicationService` 对 `PaymentRecord(PRESCRIPTION,prescriptionId)` 的状态条件更新，避免了处方、支付、药房三方各自推进造成的类型和职责歧义。

**[通过]** 退药退款复用统一 `PaymentBusinessType`，并通过 `relatedReturnRecordId` 关联 `PharmacyReturnRecord`，字段口径与对象关系可由 JPA 外键 id、唯一约束和服务层校验实现。

### 2. 标准库与生态覆盖

**[通过]** 方案所需的 REST API、JWT、Validation、JPA 持久化、MySQL 事务、分页查询、状态条件更新、幂等号唯一约束、Knife4j 文档和前端 Vue 3 工作台能力均属于 Spring Boot 3、Spring Data JPA、MySQL、Vue 3、Pinia、Axios、Element Plus 的常规覆盖范围。

**[通过]** 药房待发药列表按 `PrescriptionStatus=PAID` 派生待办、左关联当前有效 `DispenseRecord`、按 `prescriptionId` 去重，属于标准 SQL/JPA 查询和读模型聚合能力范围。

**[通过]** 退款、发票、日结和库存均保持模拟教学边界，没有引入真实医保、真实支付、税控、HIS/LIS/PACS 或医疗设备对接依赖。

### 3. 语言特性可行性

**[通过]** 错误处理策略可通过统一异常、HTTP 409 状态冲突、400 参数错误、403 权限不足和幂等返回实现，符合 Spring MVC 应用常规模式。

**[通过]** 支付成功后的处方状态推进包含重复支付、回调重试、处方仍停留 `PAYMENT_PENDING` 时的补偿推进等规则，可通过事务状态条件更新和幂等键实现。

**[通过]** 退药退款明确了同一处方待处理退药或待处理退款冲突校验、部分退药多次申请约束、`PharmacyReturnRecord.status` 回写和 `RefundRecord` 终态关闭规则，能够以事务或可恢复事件链路实现。

### 4. 设计一致性

**[通过]** 第 6 轮要求关注的处方支付成功到药房待发药入口已经闭合：处方确认后进入 `PAYMENT_PENDING`，支付成功唯一推进到 `PAID`，刷新 `VisitCaseStage=PHARMACY_PENDING`、`VisitOverview`、患者视图和药房列表刷新标记；支付时不预创建 `DispenseRecord`，药房列表按已支付处方派生待发药入口，确认发药时才创建发药记录。

**[通过]** 第 6 轮要求关注的退药退款业务类型已经闭合：支付和退款业务类型统一为 `PaymentBusinessType`，退药退款固定使用 `PRESCRIPTION/prescriptionId` 和原处方支付记录，通过 `relatedReturnRecordId` 指向本次退药事实，并补充了退款申请接口、药房退药接口、字段表、冲突校验、状态回写和归档口径。

**[通过]** 模块依赖方向保持为应用服务编排、领域策略校验、Repository 持久化、读模型聚合，没有出现必须由前端自行推断关键业务状态或跨模块循环持有状态真相的问题。

### 5. 设计质量

**[通过]** 方案仍保持教学演示平台定位，核心链路围绕模拟支付、状态流转、人工确认、AI 辅助和可演示闭环展开，没有扩展为生产级 HIS 合规、安全、医保、设备、税控或外部系统对接设计。

**[通过]** 职责划分符合单一职责：`PaymentRecord` 表达原支付事实和汇总，`RefundRecord` 表达退款事实，`PharmacyReturnRecord` 表达退药事实，`DispenseRecord` 表达发药事实，`VisitOverview` 仅作为前端恢复用读模型。

**[通过]** 关键协作均具备可测试边界，可分别针对支付幂等、处方状态推进、药房列表派生、发药确认、退药申请、退款冲突、部分退药和归档阻断做服务层或集成测试。
