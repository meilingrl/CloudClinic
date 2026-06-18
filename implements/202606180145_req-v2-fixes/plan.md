# 实现计划

任务描述：基于全项目并行代码审查结果，补齐智慧云脑诊疗平台在网关认证、安全边界、真实事件链路、服务事实源、前端真实失败处理、验收可信度、部署和仓库治理方面的关键交付缺口。
项目根目录：/root/work

---

## R1 NEW 网关放行患者兼容登录与注册入口
任务：修复 api-gateway 对患者兼容登录和注册入口的匿名访问配置，并补充网关认证过滤测试；预期修改 `backend-services/api-gateway/src/main/resources/application.yml`、`backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java`、`backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java`，必要时补充配置绑定测试。
选择理由：这是 R1 审查中阻断真实患者入口的严重问题，且属于后续患者注册/登录、患者资料读取、挂号与收费主链路的入口前置条件。先修复网关 public-path 边界，可以让患者兼容登录按设计经网关进入 patient-service，再由 patient-service 通过 service token 调 auth-service，而不是被网关误判为缺失 JWT。
上下文：`cloudclinic.gateway.auth.public-paths` 当前只包含 `/api/auth/login` 与 `/api/auth/refresh` 等路径；`GatewayAuthenticationFilter` 对所有 `/api/**` 默认要求 JWT；`PatientCompatController` 已提供 `POST /api/patient/register`、`POST /api/patient/login` 和受保护的 `GET /api/patient/info`；审查报告 `reviews/202606180112_full_project_parallel_review/review_v1.md` 明确指出 `/api/patient/login` 和 `/api/patient/register` 需作为匿名患者兼容入口经网关访问。

---

## R2 FAILED 网关放行患者兼容登录与注册入口
结果：v1 已修改 api-gateway public paths 默认值、正式配置和过滤器测试，但 Runner 使用正式命令 `mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test` 验证失败。
原因：Maven Enforcer 的 `DependencyConvergence` 在 `api-gateway` 模块失败，`common-lib-core` 经 Knife4j/Springdoc 链路传递引入 `org.webjars:swagger-ui:5.10.3`，而 `api-gateway` 直接依赖 `org.webjars:swagger-ui:${swagger-ui.version}` 即 `5.32.2`，导致未跳过 Enforcer 的正式验证无法进入测试执行。

## R2 RETRY 修复 api-gateway swagger-ui 依赖收敛
任务：修复 `api-gateway` 的 `org.webjars:swagger-ui` 依赖收敛冲突，使 `cd /root/work/backend-services && mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test` 不跳过 Enforcer 即可执行并通过；预期修改 `backend-services/pom.xml` 和/或 `backend-services/api-gateway/pom.xml`，必要时补充 Maven 依赖树验证说明。
选择理由：该构建门禁阻断 v1 网关患者兼容入口修复的正式验收；在继续推进更大的认证、事件链路和验收整改前，应先恢复目标模块的可验证性，避免后续所有 api-gateway 任务都只能依赖绕过 Enforcer 的结果。
上下文：根 POM 定义 `swagger-ui.version=5.32.2`，但 `knife4j-openapi3-jakarta-spring-boot-starter:4.5.0` 通过 `springdoc-openapi-starter-webmvc-ui:2.3.0` 传递 `org.webjars:swagger-ui:5.10.3`；`api-gateway/pom.xml` 又直接声明 `org.webjars:swagger-ui:${swagger-ui.version}`。`api-gateway` 的本地 Enforcer 已禁止传递 Knife4j 进入 WebFlux 网关，但依赖收敛规则仍会检查反应堆内 `common-lib-core` 的传递链路。
