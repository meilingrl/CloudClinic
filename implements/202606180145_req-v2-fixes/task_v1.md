# 任务指令（v1）

## 动作
NEW

## 任务描述
修复 api-gateway 的患者兼容登录/注册匿名入口配置，并补充对应测试。

预期实现范围：

- 在 `backend-services/api-gateway/src/main/resources/application.yml` 的 `cloudclinic.gateway.auth.public-paths` 中加入 `/api/patient/login` 和 `/api/patient/register`。
- 在 `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java` 的默认 `publicPaths` 中同步加入 `/api/patient/login` 和 `/api/patient/register`，保证未显式配置时行为一致。
- 在 `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java` 中补充覆盖：匿名 `POST /api/patient/login` 放行、匿名 `POST /api/patient/register` 放行、匿名 `GET /api/patient/info` 仍返回认证错误。
- 如现有配置绑定测试适合承载 public-path 断言，可补充断言确保配置中包含患者兼容入口。

## 选择理由
该问题是全项目审查 R1 中的严重认证入口缺陷。当前网关对 `/api/**` 默认要求 JWT，但患者兼容登录和注册本身必须匿名可达，否则真实患者无法从网关进入 patient BFF，后续挂号、支付和通知链路都无法以真实账号上下文展开。本任务粒度小、风险集中，并且可通过网关单元测试快速验证。

## 任务上下文
需求要求：

- 所有正式业务访问经过 api-gateway 和统一认证授权边界。
- 患者兼容登录、正式认证、角色切换、权限恢复、患者资料读取等入口要有清晰外部访问权限。
- 网关应允许匿名访问患者兼容登录和注册入口，包括 `POST /api/patient/login` 与 `POST /api/patient/register`。
- 患者兼容登录应进入 patient BFF，再由 patient-service 通过 service token 调用 auth-service，不应在网关层被误拦截。
- 登录后的 `/api/patient/info` 仍应由当前 JWT 账号决定归属，不能作为匿名 public path 放行。

## 已有代码上下文
相关文件与现状：

- `backend-services/api-gateway/src/main/resources/application.yml`：`cloudclinic.gateway.auth.public-paths` 当前包含 `/api/auth/login`、`/api/auth/refresh`，但没有 `/api/patient/login` 和 `/api/patient/register`。
- `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java`：默认 public path 列表同样缺少患者兼容登录/注册路径。
- `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilter.java`：`requiresAuthentication` 对 `/api/` 开头路径要求认证，`isPublicPath` 命中配置后才会放行。
- `backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/controller/PatientCompatController.java`：已有 `POST /api/patient/register`、`POST /api/patient/login` 和 `GET /api/patient/info`。
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java`：已有“公开路径放行”“/api/** 无 token 返回 401”等测试，可在同一测试类中补充患者兼容入口断言。

建议验证命令：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```
