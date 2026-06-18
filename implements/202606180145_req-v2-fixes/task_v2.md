# 任务指令（v2）

## 动作
RETRY

## 任务描述
修复 `api-gateway` 的 `org.webjars:swagger-ui` 依赖收敛冲突，使以下正式验证命令在不跳过 Maven Enforcer 的情况下执行并通过：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```

预期修改范围为 `backend-services/pom.xml` 和/或 `backend-services/api-gateway/pom.xml`。实现需保持 api-gateway 仍不引入 Knife4j、Servlet MVC、数据库或 JPA 运行时依赖。

## 选择理由
v1 已完成患者兼容登录和注册入口的网关放行修复，并在跳过 Enforcer 且带反应堆依赖模块时通过 `GatewayAuthenticationFilterTest`。但 Runner 的正式验证命令失败于 Maven Enforcer 依赖收敛，导致 v1 不能被正式判定通过。

在继续推进认证授权、服务事实源和事件链路等更大范围任务前，应先恢复 api-gateway 模块的正式构建可验证性，避免后续网关相关整改都被同一构建门禁阻断。

## 任务上下文
本轮需求要求所有正式业务访问经过 api-gateway 和统一认证授权边界。v1 修复了患者兼容入口被网关误拦截的问题，但正式验收仍要求默认命令不能依赖 `-Denforcer.skip=true`。

Runner v1 失败信息显示：

- `api-gateway` 经 `common-lib-core` -> `knife4j-openapi3-jakarta-spring-boot-starter:4.5.0` -> `springdoc-openapi-starter-webmvc-ui:2.3.0` -> `org.webjars:swagger-ui:5.10.3`
- `api-gateway` 又直接依赖 `org.webjars:swagger-ui:${swagger-ui.version}`，当前为 `5.32.2`
- Maven Enforcer `DependencyConvergence` 因同一 artifact 存在 `5.10.3` 与 `5.32.2` 两条路径失败

## 已有代码上下文
相关 Maven 配置：

- `backend-services/pom.xml` 定义 `knife4j.version=4.5.0`、`swagger-ui.version=5.32.2`，并在 dependencyManagement 中管理 Knife4j 版本。
- `backend-services/api-gateway/pom.xml` 直接依赖 `org.webjars:swagger-ui:${swagger-ui.version}`，并通过本模块 Enforcer 禁止 `com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter`、Servlet MVC、JPA、数据库等依赖进入网关。
- `backend-services/common-lib-core/pom.xml` 不直接依赖 Knife4j，但 `api-gateway` 依赖 `common-lib-core`；Runner 日志显示反应堆解析中存在来自 `common-lib-core` 的 Knife4j/Springdoc 传递链路。

设计和实现时需先用 Maven 依赖树确认实际路径，再选择最小修复：

- 可以通过统一 `org.webjars:swagger-ui` 管理版本消除收敛冲突；
- 或调整 `api-gateway` 直接依赖版本与传递链路一致；
- 或移除/排除不必要的 `api-gateway` 直接 `swagger-ui` 依赖；
- 不应通过跳过 Enforcer、放宽依赖收敛规则或删除网关禁止 Knife4j/Servlet/JPA 的规则来规避问题。

## RETRY 说明（仅 RETRY 时）
失败原因：v1 Runner 执行 `cd /root/work/backend-services && mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test` 时，Maven Enforcer 在测试前失败，错误为 `org.webjars:swagger-ui` 版本收敛冲突。

修正方向：消除 `api-gateway` 模块解析到的 `swagger-ui` 多版本路径，并复跑 Runner 使用的原始正式命令作为通过标准。
