# 设计审查报告（v7 r9）

## 审查结果
REJECTED

## 发现

- **[一般]** — `POST /api/patient/login` 的下游调用设计未满足任务文件中的内部 service-token 边界。任务明确要求 patient-service 作为 BFF “以 service token 调用 `auth-service` 登录/患者账号认证能力”，而当前设计将登录链路定义为直接调用公开 `POST /api/auth/login`，并明确“不声明、调用或依赖内部 auth-service 端点、`auth.patient.login` scope”。这与任务强制约束相冲突。虽然当前代码库的公开登录 DTO 只有 `username/password`，没有现成 `loginType=PATIENT` 或内部患者登录端点，但设计不能通过取消 service-token 边界来满足任务；后续实现会在跨服务认证边界、安全审计和测试验收上偏离任务目标。

## 修改要求

- 修正患者登录 BFF 的 auth-service 调用边界：设计应明确 patient-service 到 auth-service 的患者登录/认证调用必须使用 service token，并定义 audience、scope、请求/响应 DTO、错误映射与测试覆盖。若当前 auth-service 不存在对应内部能力，应把必要的 auth-service 端点、Controller/Application/Security/DTO/Test 变更纳入本轮文件规划，或在任务范围层面明确调整，而不能在 detail 中直接退回公开登录端点并移除 service-token 约束。
