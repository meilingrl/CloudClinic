# 实现计划

任务描述：基于全项目并行代码审查结果，补齐智慧云脑诊疗平台在网关认证、安全边界、真实事件链路、服务事实源、前端真实失败处理、验收可信度、部署和仓库治理方面的关键交付缺口。
项目根目录：/root/work

---

## R1 NEW 网关放行患者兼容登录与注册入口
任务：修复 api-gateway 对患者兼容登录和注册入口的匿名访问配置，并补充网关认证过滤测试；预期修改 `backend-services/api-gateway/src/main/resources/application.yml`、`backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java`、`backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java`，必要时补充配置绑定测试。
选择理由：这是 R1 审查中阻断真实患者入口的严重问题，且属于后续患者注册/登录、患者资料读取、挂号与收费主链路的入口前置条件。先修复网关 public-path 边界，可以让患者兼容登录按设计经网关进入 patient-service，再由 patient-service 通过 service token 调 auth-service，而不是被网关误判为缺失 JWT。
上下文：`cloudclinic.gateway.auth.public-paths` 当前只包含 `/api/auth/login` 与 `/api/auth/refresh` 等路径；`GatewayAuthenticationFilter` 对所有 `/api/**` 默认要求 JWT；`PatientCompatController` 已提供 `POST /api/patient/register`、`POST /api/patient/login` 和受保护的 `GET /api/patient/info`；审查报告 `reviews/202606180112_full_project_parallel_review/review_v1.md` 明确指出 `/api/patient/login` 和 `/api/patient/register` 需作为匿名患者兼容入口经网关访问。
