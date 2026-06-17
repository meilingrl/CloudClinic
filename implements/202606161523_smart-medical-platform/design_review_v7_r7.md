# 设计审查报告（v7 r7）

## 审查结果
REJECTED

## 发现

- **[严重]** — `POST /api/patient/login` 设计依赖当前代码库不存在的 auth-service 内部端点。设计要求 `AuthServiceClient.loginPatient(...)` 通过 service token 调用 `POST /api/auth/internal/patient/login`，scope 为 `auth.patient.login`，但现有 `/root/work/backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/controller/InternalAuthController.java` 只提供账号角色绑定、账号禁用、角色权限替换接口；公开登录端点仍是 `/api/auth/login`。同时本轮任务动作是创建 `patient-service` 子模块，设计的文件规划也没有纳入 auth-service Controller/Application/Security/DTO/Flyway/Test 的变更。因此后续编码若按此设计实现 patient-service，会调用不存在的端点，患者登录兼容入口无法工作。

## 修改要求

- 修正 patient-service 到 auth-service 的登录边界，使其落在本轮可实现范围内。可选方向之一是回到现有 `POST /api/auth/login`，并明确 patient-service 仅用档案中的 `authUsername` 和用户输入密码调用现有登录接口，仍不签发或改写 token；若坚持使用内部 service-token 患者登录端点，则必须把 auth-service 的新增端点、scope、Controller/Application/DTO/Security 放行和测试作为本轮设计文件规划与行为契约的一部分，并说明这不违反“本轮创建 patient-service 子模块”的任务边界。
