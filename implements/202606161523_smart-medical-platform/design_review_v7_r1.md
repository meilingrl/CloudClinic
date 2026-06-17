# 设计审查报告（v7 r1）

## 审查结果
REJECTED

## 发现

- **[一般]** — `POST /api/patient/login` 的 BFF 设计无法稳定调用现有 `auth-service` 登录接口。设计要求 `PatientLoginApplicationService` 先按 `username` 匹配患者手机号，再调用 `AuthServiceClient.loginPatient(AuthLoginRequest(username, password))` 透传到 `POST /api/auth/login`。但当前 `auth-service` 登录接口按认证账号用户名登录，患者档案只保存 `authAccountId` 和绑定状态，不保存可用于登录的 auth 用户名；已有演示 PATIENT 账号用户名也是 `patient_demo`，不等同于患者手机号。结果是患者档案已绑定时，patient-service 仍可能拿手机号去调用 auth 登录并失败，设计没有定义如何从患者手机号/`authAccountId` 映射到 auth 登录凭证，也没有定义调用一个按 patientId/accountId 认证的内部能力。

- **[一般]** — `POST /api/patient/register` 的注册设计没有处理请求中的 `password` 与 auth 账号绑定闭环。DTO 明确定义了 `password`，任务要求患者注册/登录兼容入口和账号绑定状态，但 `PatientApplicationService.register` 只创建患者档案，`AuthServiceClient.bindPatientAccount` 又要求已有 `accountId`，设计中没有账号创建接口、没有从注册请求得到 `authAccountId` 的来源，也没有说明 `password` 被拒绝、忽略或暂存的规则。这会导致后续编码对“注册后是否可登录、密码是否生效、账号绑定状态如何从 UNBOUND 走到 BOUND”无法形成一致实现。

## 修改要求（仅 REJECTED 时）

- 对患者登录 BFF：明确 patient-service 与 auth-service 的可实现登录契约。可选方向包括：在患者档案中保存 auth 用户名并规定注册/绑定时写入；或使用/新增 auth-service 的内部患者账号认证能力，支持以 patientId/authAccountId + password 验证并由 auth-service 签发 token；或明确兼容登录 username 必须是 auth 用户名，并另行定义手机号到患者档案的绑定校验方式。修订后必须保证 JWT、refresh token、role、permissionsVersion、tokenVersion 仍只由 auth-service 生成。

- 对患者注册：明确 `password` 的处理和账号绑定状态流转。若本轮不创建 auth 账号，应从 DTO/行为契约中说明密码不参与注册或返回不可登录状态；若要支持注册即登录，应设计调用 auth-service 创建/绑定患者账号的边界、请求字段、失败降级状态和测试点。设计必须给出 `authAccountId` 的来源，以及 `UNBOUND`、`BOUND`、`AUTH_TIMEOUT_RETRYABLE`、`AUTH_REJECTED` 的产生条件。
