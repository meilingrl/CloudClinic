# OOD 设计方案审查报告（v5）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 当前设计以实体、值对象、枚举、应用服务、领域服务、Repository 和读模型划分核心抽象，符合 Spring Boot 3 + Spring Data JPA + Java 类型系统的常规表达方式。单体模块内的服务协作、枚举状态、乐观锁字段、幂等号和 currentUniqueKey 约束均可在 Java、JPA 与 MySQL 中实现。

**[通过]** 检查、检验、处置订单共享 `ClinicalOrderStatus` 语义但独立落表，避免强行继承导致 JPA 映射复杂化；任务、结果、处方、退药和发票对象也采用可直接建模的实体形态。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的 REST API、JWT、Bean Validation、事务、JPA Repository、MySQL 唯一索引、JSON 字段、Knife4j、Axios、Vue Router、Pinia 和 Element Plus 均属于指定技术栈或常用生态覆盖范围。

**[通过]** AI HTTP Client、模拟 AI Client、RAG 检索适配和统一降级记录均被放在基础设施或 AI 应用服务层，不假设超出教学项目可替换封装能力的外部生态。

### 3. 语言特性可行性

**[通过]** 错误处理以统一响应、全局异常、HTTP 400/401/403/404/409/503 和业务状态冲突表达，能够在 Spring MVC 中落地。

**[通过]** 并发控制采用事务、乐观锁、唯一约束、状态条件更新和幂等号组合；MySQL 当前有效唯一约束使用 `currentUniqueKey` 非空/NULL 方案，避免 `activeFlag=false` 多历史记录无法落库的问题。

**[通过]** 资源和模块组织保持模块化单体边界，未扩展为生产级 HIS、LIS、PACS、医保或真实设备对接。

### 4. 设计一致性

**[通过]** 第 5 轮要求的检查、检验、处置订单支付成功后状态口径已闭合：检查和检验支付成功后创建 `MedicalTechTask.PENDING` 并推进订单到 `TASK_CREATED`；需要执行的处置创建 `TreatmentExecutionTask.PENDING` 并进入 `TASK_CREATED`；无需执行的处置直接完成或按课程配置短暂停留 `PAID`。支付服务、任务列表、撤回/退款规则、病案归档条件和字段表口径一致。

**[通过]** 退药和部分退药闭环已收敛：核心教学范围默认整张退药，完成后处方和发药均为 `RETURNED`；可选部分退药不新增处方主状态，也不持久化 `PARTIALLY_RETURNED` 发药状态，而由 `PharmacyReturnRecord.returnType`、`returnItemsJson`、退药状态和关联 `RefundRecord` 表达。

**[通过]** 字段表中的 `medical_record_drafts` 与 `prescription_items` 已修正为真实字段名和必填约束：病历草稿使用 `parseStatus/editStatus/confirmationStatus`，处方明细使用 `drugNameSnapshot/unitPriceSnapshot` 等快照字段，关键字段、必填列、枚举/约束三列能够指导 JPA/DDL 设计。

**[通过]** 发票补打边界已明确：`InvoiceStatus` 收敛为 `ISSUED/VOIDED`，补打不改变主状态，只新增 `InvoiceReprintRecord` 并递增 `InvoiceRecord.reprintCount`；列表“已补打”为派生展示状态。

### 5. 设计质量

**[通过]** 设计保持教学演示平台范围，以可演示门诊闭环为目标，没有扩大到真实生产级 HIS。角色、状态机、AI 人工确认节点、支付退款、药房、病历病案归档和质量反馈边界清晰，职责划分可支持后续详细设计和单元测试。

**[轻微]** 当前设计内容较完整，后续编码时可按课程周期裁剪接口和页面优先级；该事项属于实施排期，不影响本轮 OOD 可行性。
