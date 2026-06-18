# 实现报告（v1）

## 概述
完成 api-gateway 患者兼容登录和注册入口的匿名访问配置修复：正式配置和默认属性均加入 `/api/patient/login`、`/api/patient/register`，并补充网关认证过滤器单元测试覆盖患者兼容入口放行和患者资料接口仍需认证的行为。

## 文件变更清单
| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | backend-services/api-gateway/src/main/resources/application.yml | 在 `cloudclinic.gateway.auth.public-paths` 中加入患者兼容登录和注册路径。 |
| 修改 | backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/auth/GatewayAuthProperties.java | 在默认 `publicPaths` 中加入患者兼容登录和注册路径。 |
| 修改 | backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/filter/GatewayAuthenticationFilterTest.java | 新增患者登录放行、患者注册放行、患者资料接口匿名 401、默认 public paths 包含患者兼容入口的测试。 |

## 编译验证
设计指定命令已执行：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```

结果：失败于 Maven Enforcer，尚未进入编译/测试。失败原因为 `org.webjars:swagger-ui` 依赖收敛冲突：`common-lib-core` 经 Knife4j/Springdoc 引入 `5.10.3`，`api-gateway` 直接引入 `5.32.2`。

随后执行用于验证本轮代码的命令：

```bash
cd /root/work/backend-services
mvn -Denforcer.skip=true -Dsurefire.failIfNoSpecifiedTests=false -pl api-gateway -am -Dtest=GatewayAuthenticationFilterTest test
```

结果：通过。`GatewayAuthenticationFilterTest` 运行 9 个测试，Failures 0，Errors 0，Skipped 0。

## 设计偏差说明
无代码实现偏差。验证命令为绕过既有 Maven Enforcer 依赖收敛问题并带上反应堆依赖模块后的补充验证；生产代码和测试范围仍严格限定在设计文件列出的 api-gateway 配置、默认属性和过滤器单元测试。
