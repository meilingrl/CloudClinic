# 设计审查报告（v7 r8）

## 审查结果
REJECTED

## 发现

- **[一般]** — `POST /api/triage/consult` 的认证处理契约自相矛盾。设计在 `PreConsultationApplicationService.compatConsult` 中要求“若有用户 JWT 使用 JWT patientId；无 JWT 时允许创建 `patientId=null` 的临时会话”，但 `PatientSecurityConfig` 和 `PatientJwtAuthenticationFilter.shouldNotFilter(...)` 又明确把兼容分诊 `POST /api/triage/consult` 放入 JWT filter 跳过列表。按该设计实现后，即使调用方携带有效用户 JWT，filter 也不会解析并写入 `CurrentUserHolder`/`SecurityContextHolder`，Controller 的 `@CurrentUser CurrentUserInfo currentUser` 将为空，最终所有兼容分诊请求都会走匿名临时会话路径，无法把分诊结果持久化到当前患者，也破坏“若有用户 JWT 使用 JWT patientId”的行为契约。

## 修改要求

- 修正兼容分诊的可选认证设计，使 `POST /api/triage/consult` 同时支持匿名访问和带 JWT 访问。期望方向是：安全链仍允许该路径匿名通过，但 JWT filter 不应无条件跳过该路径；应在存在 `Authorization: Bearer <user-jwt>` 时解析并写入 `CurrentUserHolder`/`SecurityContextHolder`，无 token 时放行给匿名分诊逻辑，内部 service token 路径仍继续跳过用户 JWT。同步更新 `shouldNotFilter` 契约、安全测试和 `compatConsult` 行为说明，确保带 JWT 的兼容分诊会使用 JWT 中的 `patientId`，无 JWT 时才创建 `patientId=null` 临时会话。
