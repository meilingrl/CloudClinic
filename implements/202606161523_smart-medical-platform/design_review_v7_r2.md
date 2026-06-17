# 设计审查报告（v7 r2）

## 审查结果
REJECTED

## 发现

- **[一般]** — 注册闭环仍依赖 `auth-service` 当前不存在的“创建并绑定患者账号”内部能力。设计在 `AuthServiceClient.createAndBindPatientAccount` 中规定调用 auth-service 内部患者账号创建/绑定接口，并使用 `auth.patient-account.write` scope；`PatientApplicationService.register` 也要求 `password` 非空时通过该能力创建 PATIENT 账号并返回 `accountId/username`。但现有 `auth-service` 只有 `POST /api/auth/login`、refresh/me/permissions/switch-role/logout，以及内部 `PUT /api/internal/auth/accounts/{accountId}/roles`、disable、role permission 等接口；没有创建账号接口，也没有 `auth.patient-account.write` scope 或可接收 password 的内部患者账号创建 DTO。后续实现如果严格按此设计，只能调用不存在的 HTTP 端点；如果绕过为直接写 auth 表，又违反任务要求和服务边界。因此修订虽解决了“需要保存 authUsername”的模型问题，但注册后可登录的关键路径仍不可实现。

## 修改要求（仅 REJECTED 时）

- 对注册与 auth 账号创建边界：必须将设计约束调整为当前代码库可实现的方案。可选方向包括：本轮 patient-service 只创建患者档案，`password` 明确不生效或从注册 DTO 移除/忽略并返回 `UNBOUND`；或把本轮任务范围显式扩展为同时修改 `auth-service`，补充账号创建/绑定接口、scope、DTO、密码策略、唯一性、测试与 seed；或改为只支持补绑已有 auth 账号，并在注册 DTO 中提供可验证的 `authAccountId/authUsername` 来源。无论选择哪种方案，都必须明确 patient-service 不直接写 auth schema、JWT 仍只由 auth-service 签发，并给出 `UNBOUND/BOUND/AUTH_TIMEOUT_RETRYABLE/AUTH_REJECTED` 在真实可调用接口下的状态流转。
