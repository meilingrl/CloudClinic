# 实现报告（v2）

## 概述
按详细设计修改 `backend-services/api-gateway/pom.xml` 中 `common-lib-core` 依赖声明，在消费侧增加传递依赖排除，阻断 stale 本地 `common-lib-core` POM 可能带入的 Servlet MVC、Tomcat、Knife4j、Springdoc WebMVC UI 和重复 Swagger UI。保留 `api-gateway` 对 `org.webjars:swagger-ui:${swagger-ui.version}` 的直接依赖。

## 文件变更清单
| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | `backend-services/api-gateway/pom.xml` | 在 `com.neusoft:common-lib-core:${project.version}` 依赖下新增 exclusions：`spring-boot-starter-web`、`spring-webmvc`、`spring-boot-starter-tomcat`、`tomcat-embed-core`、`tomcat-embed-websocket`、`tomcat-embed-el`、`knife4j-openapi3-jakarta-spring-boot-starter`、`springdoc-openapi-starter-webmvc-ui`、`swagger-ui`。 |

## 编译验证
已执行正式验证命令，未跳过 Enforcer，最终通过：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```

结果：
- 父级 `dependencyConvergence` 通过。
- 父级 `requireUpperBoundDeps` 通过。
- `api-gateway` 模块 `bannedDependencies` 通过。
- `GatewayAuthenticationFilterTest` 运行 9 个用例，Failures 0，Errors 0，Skipped 0。

额外执行依赖树诊断命令：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Denforcer.skip=true -DskipTests dependency:tree -Dincludes=org.webjars:swagger-ui,com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter,org.springdoc:springdoc-openapi-starter-webmvc-ui,org.springframework.boot:spring-boot-starter-web,org.springframework:spring-webmvc,org.apache.tomcat.embed:tomcat-embed-core
```

结果只显示：

```text
com.neusoft:api-gateway:jar:0.0.1-SNAPSHOT
\- org.webjars:swagger-ui:jar:5.32.2:compile
```

验证过程中发现本地 Maven 仓库的 `common-lib-core` SNAPSHOT 初始状态不一致：
- 首次执行正式命令时 Enforcer 已通过，但测试运行期因本地 `common-lib-core` JAR 缺少源码中已有的 `JwtTokenProvider.getExpiresAt(Claims)` 而失败。
- 执行 `mvn -pl common-lib-core install -DskipTests` 后，本地仓库缺少父 POM 导致 `common-lib-core` POM 传递依赖不可解析。
- 执行 `mvn -N install` 安装父 POM 后，再次执行正式命令通过。

## 设计偏差说明
源码实现无偏差：未修改 `backend-services/pom.xml`，未修改 `backend-services/common-lib-core/pom.xml`，未移除 `api-gateway` 直接 `swagger-ui` 依赖，未放宽或跳过 Enforcer 规则。

验证环境偏差：详细设计只覆盖 stale `common-lib-core` POM 带来的依赖收敛问题；实际本地 Maven 仓库还存在 stale `common-lib-core` JAR 以及缺失父 POM 的状态。该问题未通过源码绕行处理，仅通过刷新本地 SNAPSHOT 与父 POM 完成验证。
