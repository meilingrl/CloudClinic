# 测试报告（v2）

## 概述

基于详细设计 v2 的 Maven 依赖解析行为契约，扩展 api-gateway 既有依赖隔离测试，覆盖 `common-lib-core` 消费侧传递依赖排除、Swagger UI WebJar 唯一来源与版本、以及 Springdoc WebMVC UI 不进入网关 classpath 的约束。本轮未修改编码 Agent 的生产源码。

本轮根据 `test_review_v2_r1.md` 修正 `directDependency` 中 `Optional<String>` 的比较方式，将不可编译的 `Optional.contains(...)` 调用改为 `childText(...).filter(expected::equals).isPresent()`。

本轮继续根据 `test_review_v2_r2.md` 修正 `effectiveClasspathArtifacts()` 的 classpath 采集策略：优先使用 Surefire 提供的 `surefire.test.class.path` 作为 Maven 测试期间的权威 classpath，缺失时再回退到 `java.class.path`；采集后按绝对规范化路径去重，再按文件名做 artifact/version 断言。该修正避免同一个 `swagger-ui-5.32.2.jar` 同时出现在 Surefire classpath 与 JVM classpath 时被重复计数，同时保留不同路径、不同版本 Swagger UI JAR 的检出能力。

## 测试文件清单

| 测试文件 | 覆盖对象 | 本轮相关用例数 |
|---------|----------|----------------|
| `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java` | `api-gateway/pom.xml` 依赖声明、Surefire test/runtime classpath | 4 |

## 行为契约覆盖

| 行为契约 | 对应用例 |
|---------|----------|
| `common-lib-core` 仍为 api-gateway 直接依赖，且不直接声明 Servlet MVC、Tomcat、JPA、DB、Knife4j、Springdoc WebMVC UI | `pomDoesNotDeclareBannedDependencies` |
| `common-lib-core` 子树排除 Servlet MVC、Tomcat、Knife4j、Springdoc WebMVC UI 和重复 Swagger UI | `commonLibCoreDependencyExcludesBannedTransitiveDependencies` |
| `org.webjars:swagger-ui` 只由 api-gateway 直接依赖提供，版本来自 `${swagger-ui.version}`，当前为 `5.32.2` | `swaggerUiComesOnlyFromDirectDependencyWithParentManagedVersion` |
| api-gateway test/runtime classpath 不包含 Servlet MVC、Tomcat、JPA、Flyway、DB、Knife4j、Springdoc WebMVC UI | `testRuntimeClasspathDoesNotContainBannedDependencies` |

## 覆盖维度说明

### 正常路径

- 结构化解析 `api-gateway/pom.xml`，确认 `common-lib-core` dependency 存在且 exclusions 精确包含设计列出的 9 个禁止传递依赖坐标。
- 结构化解析 `api-gateway/pom.xml` 和父级 `backend-services/pom.xml`，确认直接 `swagger-ui` 依赖使用 `${swagger-ui.version}`，父 POM 当前属性值为 `5.32.2`。
- 检查 Surefire classpath 中 `swagger-ui-5.32.2.jar` 为唯一 Swagger UI artifact。
- Maven Surefire 执行环境下以 `surefire.test.class.path` 为单一权威 classpath 来源，避免测试运行器重复暴露同一 JAR 时产生误报。

### 边界条件

- 使用 `containsExactlyInAnyOrder` 校验 exclusions 集合，防止遗漏设计要求的任一排除项，也防止额外无依据的 exclusions 混入该契约。
- 保留对 `tomcat-embed-*` 前缀的 classpath 扫描，覆盖 `tomcat-embed-core`、`tomcat-embed-websocket`、`tomcat-embed-el` 及同族 Tomcat runtime。

### 错误路径

- 若 stale `common-lib-core` POM 再次传递 Knife4j、Springdoc WebMVC UI、Servlet MVC、Tomcat 或重复 Swagger UI，新增 exclusions 用例会在源码层面失败。
- 若最终 test/runtime classpath 中出现被禁止 artifact 或相关 Servlet/JPA/DB/Knife4j 类，classpath 隔离用例会失败。
- 若 `swagger-ui.version` 被降级或 classpath 出现多个 Swagger UI 版本，Swagger UI 唯一来源用例会失败；同一路径的同一个 JAR 被运行器重复暴露时不会误判为多版本依赖。

### 状态交互

- 测试覆盖 Maven POM 声明与测试运行时 classpath 的联动：POM exclusions 负责裁剪 `common-lib-core` 子树，直接 Swagger UI 依赖负责保留 WebFlux 静态文档页资源来源。
- 本轮不触碰 v1 已完成的患者兼容登录、注册 public path 逻辑和对应测试。

## 执行说明

按 Verifier 指令，本阶段只负责编写单元测试，不负责运行测试。本轮未执行 Maven 测试命令。

审查意见中要求修正后重新执行新增测试命令；该要求与 Verifier 指令“只负责编写，不负责运行”冲突。本轮采纳 r2 对 classpath 去重与唯一性判断的修正要求，不执行 Maven 测试，留待 Runner 阶段验证。

建议后续 Runner 使用详细设计指定的正式命令验证：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```

如需执行本轮新增依赖隔离测试，可额外运行：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=ApiGatewayDependencyIsolationTest test
```
