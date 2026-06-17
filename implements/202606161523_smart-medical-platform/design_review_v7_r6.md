# 设计审查报告（v7 r6）

## 审查结果
REJECTED

## 发现

- **[一般]** — `POST /api/patient/login` 的 auth-service 调用边界与任务要求不一致。任务明确要求 patient-service 作为 BFF “以 service token 调用 `auth-service` 登录/患者账号认证能力”，但当前设计的 `AuthServiceClient.loginPatient(...)` 只调用公开 `POST /api/auth/login`，且 `AuthServiceClient` 构造、DTO、行为契约、配置与测试都没有 service token 生成、传递、audience/scope 或内部患者认证端点的设计。后续编码若按此实现，会把 patient-service 到 auth-service 的 BFF 登录降级为普通公网登录调用，缺失服务间认证边界。

## 修改要求

- 修正患者登录 BFF 的 auth-service 调用契约：明确 patient-service 调用 auth-service 时如何携带 service token、目标 audience、所需 scope、请求端点和失败映射。若沿用现有 `POST /api/auth/login`，则需要解释并设计 auth-service 如何在该入口校验 service token；若应新增/使用内部患者认证能力，则需要在设计中给出内部端点、scope、client 行为和测试覆盖。无论采用哪种方式，JWT、refresh token、activeRole、roles、permissionsVersion、tokenVersion 仍只能由 auth-service 生成，patient-service 只做包装透传。
