# 详细设计（v2）

## 概述
本轮设计修复 `api-gateway` 在正式验证命令下的 Maven Enforcer 依赖收敛失败。失败根因不是网关自身业务代码，而是 `mvn -pl api-gateway ...` 不带 `-am` 时会从本地 Maven 仓库解析已安装的 `common-lib-core:0.0.1-SNAPSHOT`，该已安装 POM 仍传递带入 `spring-boot-starter-web` 与 Knife4j；其中 Knife4j 再传递带入 `springdoc-openapi-starter-webmvc-ui` 和 `org.webjars:swagger-ui:5.10.3`，与 `api-gateway` 直接声明的 `org.webjars:swagger-ui:5.32.2` 发生 `DependencyConvergence` 冲突。

设计目标是在不跳过 Enforcer、不放宽依赖规则、不移除网关现有 Swagger UI 静态资源能力的前提下，阻断 `common-lib-core` 对 api-gateway 的不合法传递依赖。实现后 `api-gateway` 仍仅保留 WebFlux Gateway、Actuator、common-lib-core、直接 Swagger UI WebJar 与测试依赖，不引入 Knife4j、Servlet MVC、Tomcat、数据库或 JPA 运行时依赖。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/api-gateway/pom.xml` | 修改 | 在 `common-lib-core` 依赖声明中增加传递依赖排除，阻断 stale 本地 `common-lib-core` POM 可能带入的 Servlet MVC、Tomcat、Knife4j、Springdoc WebMVC UI 和重复 Swagger UI。保留 `api-gateway` 直接声明的 `org.webjars:swagger-ui:${swagger-ui.version}`。 |
| `backend-services/pom.xml` | 不修改 | 保持 `swagger-ui.version=5.32.2`、`knife4j.version=4.5.0` 和现有 Enforcer 规则不变；本轮不通过全局降级或放宽规则规避冲突。 |
| `backend-services/common-lib-core/pom.xml` | 不修改 | 源码中的 `common-lib-core` 当前已不直接声明 Knife4j 或 Servlet MVC starter；本轮只在 api-gateway 消费侧防御本地仓库 stale SNAPSHOT。 |

## 类型定义

### ApiGatewayPomCommonLibCoreDependency
**形态**：Maven dependency declaration
**包路径**：`backend-services/api-gateway/pom.xml`
**职责**：声明 api-gateway 对 `common-lib-core` 的编译期依赖，同时明确禁止从该依赖子树传递进入网关运行时的 Servlet MVC、Knife4j、Springdoc WebMVC UI 和重复 Swagger UI。

**依赖坐标**：
| 字段 | 值 |
|------|----|
| `groupId` | `com.neusoft` |
| `artifactId` | `common-lib-core` |
| `version` | `${project.version}` |
| `scope` | 默认 compile |

**新增排除项**：
| groupId | artifactId | 原因 |
|---------|------------|------|
| `org.springframework.boot` | `spring-boot-starter-web` | stale 本地 `common-lib-core` POM 可能传递 Servlet MVC starter；api-gateway 必须保持 WebFlux。 |
| `org.springframework` | `spring-webmvc` | 防止 Servlet MVC 直接或间接进入 api-gateway classpath。 |
| `org.springframework.boot` | `spring-boot-starter-tomcat` | 防止 Tomcat servlet runtime 进入 api-gateway。 |
| `org.apache.tomcat.embed` | `tomcat-embed-core` | 防御 stale starter 子树或直接传递 Tomcat core。 |
| `org.apache.tomcat.embed` | `tomcat-embed-websocket` | 防御 Tomcat WebSocket runtime。 |
| `org.apache.tomcat.embed` | `tomcat-embed-el` | 与现有 Gateway WebFlux 依赖排除策略保持一致。 |
| `com.github.xiaoymin` | `knife4j-openapi3-jakarta-spring-boot-starter` | api-gateway 明确禁止 Knife4j starter。 |
| `org.springdoc` | `springdoc-openapi-starter-webmvc-ui` | 防止 Knife4j 子树中的 WebMVC UI 进入网关。 |
| `org.webjars` | `swagger-ui` | 防止 common-lib-core 子树引入 `swagger-ui:5.10.3` 与网关直接 `5.32.2` 发生收敛冲突。 |

**公开接口**：无 Java 公开接口；这是 Maven 解析契约。对下游可观察契约为：
| 契约 | 期望 |
|------|------|
| `common-lib-core` 仍在 api-gateway compile classpath 中 | `GatewayAuthenticationFilterTest` 等网关测试可继续编译运行。 |
| `org.webjars:swagger-ui` 只由 api-gateway 直接依赖提供 | 版本为 `${swagger-ui.version}`，当前 `5.32.2`。 |
| Knife4j/Springdoc WebMVC UI 不在 api-gateway 依赖树中 | Enforcer bannedDependencies 继续有效且可通过。 |
| Servlet MVC/Tomcat 不在 api-gateway 依赖树中 | api-gateway 保持 WebFlux Gateway 运行时边界。 |

**构造方式**：Maven 在解析 `api-gateway` 模块时读取该 dependency declaration；`<exclusions>` 只作用于 `common-lib-core` 子树，不影响其他服务对 `common-lib-core` 的依赖。

**类型关系**：
- `ApiGatewayPomCommonLibCoreDependency` 组合 `CommonLibCoreArtifact`，但通过 exclusions 裁剪其传递依赖子树。
- `ApiGatewayPomSwaggerUiDependency` 继续作为 Swagger UI WebJar 的唯一来源。
- `maven-enforcer-plugin` 的父级 `DependencyConvergence` 和模块级 `bannedDependencies` 均保持现有关系，不新增例外。

### ApiGatewayPomSwaggerUiDependency
**形态**：Maven dependency declaration
**包路径**：`backend-services/api-gateway/pom.xml`
**职责**：为网关静态 `/webjars/swagger-ui/5.32.2/**` 资源提供 WebJar，支撑 `static/swagger-ui/doc.html` 和既有 `DocHtmlControllerTest`。

**依赖坐标**：
| 字段 | 值 |
|------|----|
| `groupId` | `org.webjars` |
| `artifactId` | `swagger-ui` |
| `version` | `${swagger-ui.version}` |
| `scope` | 默认 compile |

**公开接口**：无 Java 公开接口；对应用的资源契约为：
| 资源路径 | 来源 |
|----------|------|
| `/webjars/swagger-ui/5.32.2/swagger-ui.css` | `org.webjars:swagger-ui:${swagger-ui.version}` |
| `/webjars/swagger-ui/5.32.2/swagger-ui-bundle.js` | `org.webjars:swagger-ui:${swagger-ui.version}` |
| `/webjars/swagger-ui/5.32.2/swagger-ui-standalone-preset.js` | `org.webjars:swagger-ui:${swagger-ui.version}` |

**构造方式**：保持现有直接依赖声明，不从 Knife4j 或 Springdoc 传递获取 Swagger UI。

**类型关系**：被 `backend-services/api-gateway/src/main/resources/static/swagger-ui/doc.html` 的固定 `5.32.2` 资源路径依赖；本轮不修改该 HTML 和相关控制器。

### MavenEnforcerRules
**形态**：Maven plugin rules
**包路径**：`backend-services/pom.xml` 与 `backend-services/api-gateway/pom.xml`
**职责**：继续作为正式验证门禁，确保依赖收敛且 api-gateway 不含被禁止的运行时依赖。

**现有规则保持不变**：
| 文件 | 规则 | 本轮要求 |
|------|------|----------|
| `backend-services/pom.xml` | `dependencyConvergence` | 不增加 `org.webjars:swagger-ui` exclude，不跳过。 |
| `backend-services/pom.xml` | `requireUpperBoundDeps` | 不放宽。 |
| `backend-services/api-gateway/pom.xml` | `bannedDependencies` | 保持禁止 `spring-boot-starter-web`、`spring-webmvc`、Tomcat、JPA、DB、Knife4j。 |

**公开接口**：Maven 生命周期中的 `validate`/`test` 阶段门禁；失败时构建必须失败。

**构造方式**：沿用父 POM 和模块 POM 中现有 plugin declaration。

**类型关系**：验证 `ApiGatewayPomCommonLibCoreDependency` 的 exclusions 是否足以让 api-gateway 的最终依赖树满足收敛和隔离要求。

## 错误处理
本轮不新增 Java 错误类型和业务错误码。错误处理体现在 Maven 构建门禁：

| 场景 | 期望处理 |
|------|----------|
| `common-lib-core` 子树仍传递 `swagger-ui:5.10.3` | 父级 `dependencyConvergence` 失败，不能通过正式验证。 |
| `common-lib-core` 子树仍传递 Knife4j | api-gateway 模块 `bannedDependencies` 失败，不能通过正式验证。 |
| `common-lib-core` 子树仍传递 Servlet MVC 或 Tomcat | api-gateway 模块 `bannedDependencies` 失败，不能通过正式验证。 |
| `GatewayAuthenticationFilterTest` 编译或行为失败 | Surefire 测试失败，不能通过正式验证。 |

## 行为契约
1. 执行 `cd /root/work/backend-services && mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test` 时不得使用 `-Denforcer.skip=true`，不得要求 `-am`，构建应进入并通过 `GatewayAuthenticationFilterTest`。
2. `api-gateway` 的有效依赖树中不得出现：
   - `com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter`
   - `org.springdoc:springdoc-openapi-starter-webmvc-ui`
   - `org.springframework.boot:spring-boot-starter-web`
   - `org.springframework:spring-webmvc`
   - `org.springframework.boot:spring-boot-starter-tomcat`
   - `org.apache.tomcat.embed:tomcat-embed-*`
   - 数据库、JPA、Flyway 运行时依赖
3. `api-gateway` 的有效依赖树中 `org.webjars:swagger-ui` 只能出现一个版本，且版本为 `${swagger-ui.version}`，当前为 `5.32.2`。
4. 不通过把 `swagger-ui.version` 降级到 `5.10.3` 解决问题，因为这会与 `doc.html` 的固定 `5.32.2` WebJar 路径和既有文档页面测试契约冲突。
5. 不通过在父级 `dependencyConvergence` 增加 `org.webjars:swagger-ui` 例外解决问题，因为这会掩盖重复版本并保留 Knife4j/Springdoc WebMVC UI 传递链路。
6. 不移除 api-gateway 直接 `swagger-ui` 依赖；该依赖是 WebFlux 静态文档页资源来源，不等同于引入 Knife4j 或 Servlet MVC。
7. 不修改 v1 已完成的患者兼容登录、注册 public path 逻辑和对应测试。

## 依赖关系
- 依赖 Maven exclusions 机制在 `api-gateway` 消费 `common-lib-core` 时裁剪该依赖子树。
- 依赖 `backend-services/pom.xml` 中现有 `${swagger-ui.version}`，当前为 `5.32.2`。
- 依赖 `api-gateway` 现有 `maven-enforcer-plugin` bannedDependencies 继续阻止 Knife4j、Servlet MVC、Tomcat、JPA 和数据库依赖。
- 依赖 v1 已存在的 `GatewayAuthenticationFilterTest` 作为正式验证测试目标。
- 依赖 `DocHtmlControllerTest` 和 `static/swagger-ui/doc.html` 的现有契约说明保留直接 Swagger UI WebJar 的必要性；本轮不要求运行该测试，但不得破坏其前提。

## 验证要求
编码完成后至少执行以下正式命令，且不得跳过 Enforcer：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```

建议编码 Agent 在正式命令前后使用以下诊断命令确认依赖树，但诊断命令不能替代正式验证：

```bash
cd /root/work/backend-services
mvn -pl api-gateway -Denforcer.skip=true -DskipTests dependency:tree -Dincludes=org.webjars:swagger-ui,com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter,org.springdoc:springdoc-openapi-starter-webmvc-ui,org.springframework.boot:spring-boot-starter-web,org.springframework:spring-webmvc,org.apache.tomcat.embed:tomcat-embed-core
```
