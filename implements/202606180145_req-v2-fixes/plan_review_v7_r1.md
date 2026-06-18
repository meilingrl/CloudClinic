# 计划审查报告（v7 r1）

## 审查结果
REJECTED

## 发现

- **[一般]** — 任务要求“将开票操作人事实绑定到当前 JWT”，但任务拆分没有明确这个事实的持久化或审计落点。现有 `InvoiceRecord` 和 `InvoiceResponse` 没有发票操作人字段，`invoice_record` 表也只有 `BaseEntity` 的 `created_by`/`updated_by` 审计列；而 task_v7 只要求修改 Controller、Service 和两类测试，并写成“如本轮需要记录开票操作人，必须使用 `String.valueOf(currentUser.getAccountId())`”。这会让后续设计/编码可以只新增 `issueInvoiceForOperator(...)`、`reprintInvoiceForOperator(...)` 并做角色校验，但仍不证明开票或重打操作人事实已经由当前 JWT 写入任何可追踪位置，从而偏离需求中“服务端事实”和“避免客户端 `operatorId` 成为审计事实”的目标。

## 修改要求

- 针对“开票操作人事实绑定”补充明确计划：说明本轮是复用 `BaseEntity.createdBy/updatedBy` 与 `CurrentUserHolder`/JPA Auditing 作为发票开具和重打的审计事实，还是新增显式字段（例如 `issuedBy`、`lastPrintedBy`）及对应迁移、领域对象、响应和测试。
- 如果选择复用审计字段，任务文件应要求设计和测试验证外部路径在授权通过后能够把当前账号 ID 暴露给审计机制，且请求体 `IssueInvoiceRequest.operatorId` 不参与审计事实；重打操作也应说明是否依赖 `updated_by` 记录当前账号。
- 如果选择新增显式字段，任务文件应把 `InvoiceRecord`、Flyway 迁移、响应 DTO 和相关测试列入预期修改范围，并要求开票/重打均使用 `String.valueOf(currentUser.getAccountId())` 写入。
