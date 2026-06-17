# 计划审查报告（v7_fix r1）

## 审查结果
APPROVED

## 发现

### **[轻微]** task_v7_fix.md 中 `PatientLoginApplicationServiceTest` 测试描述提及"DISABLED 状态拒绝"，但 `PatientLoginApplicationService` 实际对非 ACTIVE 状态统一抛 `STATE_CONFLICT`

task_v7_fix.md 的 `PatientLoginApplicationServiceTest` 描述写道"DISABLED 状态拒绝"，而实际生产代码 `PatientLoginApplicationService.login()` 第38行是 `profile.getStatus() != PatientStatus.ACTIVE` 统一抛 `ErrorCode.STATE_CONFLICT`，并未区分 DISABLED 和其他非 ACTIVE 状态。这不影响正确性——测试只需验证非 ACTIVE 时拒绝即可，"DISABLED 状态拒绝"作为测试场景名是对非 ACTIVE 的一个具体实例，语义不冲突。

### **[轻微]** task_v7_fix.md 中 `AuthServiceClientTest` 描述提及"400/404→STATE_CONFLICT"映射，但生产代码实际优先按 `Result.code` 解析而非按 HTTP 状态码

`AuthServiceClient.mapAuthError()` 先解析响应体中的 `ErrorCode`，只有当解析不到已知 ErrorCode 且 HTTP 状态为 401/403 时才兜底映射为 `AUTH_REQUIRED`，其余兜底为 `DOWNSTREAM_UNAVAILABLE`。任务描述中的"400/404→STATE_CONFLICT"在下游返回的 Result.code 恰好为 `STATE_CONFLICT` 时成立，但若下游返回 400/404 且 body 不可解析或 code 不在映射表中，则实际会映射为 `DOWNSTREAM_UNAVAILABLE` 而非 `STATE_CONFLICT`。这不影响测试编写——测试应按实际生产代码的映射逻辑验证即可。

### **[轻微]** task_v7_fix.md 的 auth-service 测试描述提及"绑定审计冲突→STATE_CONFLICT"，但 `PatientInternalLoginService` 的 `ensurePatientIdentity()` 对 patientId 不一致实际抛 `STATE_CONFLICT`，对无 PATIENT 角色或 patientId 为空抛 `FORBIDDEN`

这个区分是正确的，测试只需覆盖两种场景即可。描述中"绑定审计冲突→STATE_CONFLICT"是对 patientId 不一致场景的合理概括，与生产代码一致。

### **[轻微]** task_v7_fix.md 未提及 `InternalPatientApplicationService` 的测试类名

任务只列出了 patient-service 的 Controller/Application service/Auth client/Catalog-AI/Security/Knife4j-health/Maven 接入 7 类测试，但 `InternalPatientApplicationService` 的绑定和摘要读取逻辑（含 registrationId/visitCaseId 非空校验、绑定读模型更新、outbox 事件发布）在任务描述的 Controller 测试 `InternalPatientControllerTest` 中作为端到端覆盖，未单独列出 Application service 层测试。建议 coder 在实现时对 `InternalPatientApplicationService` 的核心逻辑（非空校验、绑定更新、摘要读取 404）补充单元测试，但这不构成必须修正的缺陷——Controller 测试可以间接覆盖这些路径。
