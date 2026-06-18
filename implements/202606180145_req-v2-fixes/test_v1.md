# 测试报告（v1）

## 概述

基于详细设计 v1 的行为契约，核对并确认 api-gateway 现有 `GatewayAuthenticationFilterTest` 已覆盖患者兼容登录、患者兼容注册匿名放行，以及患者资料接口仍需 JWT 的网关认证行为。本轮未新增独立测试文件，测试代码位于项目既有过滤器单元测试类中。

## 测试文件清单

| 测试文件 | 覆盖对象 | 本轮相关用例数 |
|---------|----------|----------------|
| `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java` | `GatewayAuthenticationFilter`、`GatewayAuthProperties` | 4 |

## 行为契约覆盖

| 行为契约 | 对应用例 |
|---------|----------|
| `/api/patient/login` 匿名请求命中 public path 并放行 | `patientLoginBypassesAuthentication` |
| `/api/patient/register` 匿名请求命中 public path 并放行 | `patientRegisterBypassesAuthentication` |
| `/api/patient/info` 未加入 public path，匿名访问返回 401 | `patientInfoStillRequiresAuthentication` |
| `GatewayAuthProperties` 默认 public paths 包含患者兼容登录和注册入口 | `defaultPublicPathsContainPatientCompatEntrypoints` |

## 覆盖维度说明

### 正常路径

- 患者兼容登录路径 `/api/patient/login` 无 token 请求放行，filter chain 被调用，响应状态未被错误写入器设置。
- 患者兼容注册路径 `/api/patient/register` 无 token 请求放行，filter chain 被调用，响应状态未被错误写入器设置。
- 默认属性对象 `new GatewayAuthProperties().getPublicPaths()` 包含两个患者兼容入口。

### 边界条件

- 本轮沿用既有路径匹配模型，不新增 HTTP method 维度；测试使用设计指定的 `POST` 登录和注册请求验证 public path 行为。

### 错误路径

- 患者资料接口 `/api/patient/info` 无 token 请求不放行，filter chain 未被调用，响应状态为 `HttpStatus.UNAUTHORIZED`。

### 状态交互

- public path 命中时不写入错误响应，响应状态保持 `null`。
- 非 public path 且缺少 token 时走认证失败分支，响应状态变为 401。

## 执行说明

按 Verifier 指令，本阶段只负责编写或核对单元测试，不负责运行测试。本轮未执行 Maven 测试命令。
