# 实现报告（v4）

## 概述
按 `detail_v4.md` 实现了 `auth-service` Maven 模块骨架与核心认证授权能力：账号/角色/权限/刷新令牌领域模型、Repository、DTO、认证应用服务、内部 service-token 校验、用户侧与内部维护 HTTP API、JWT 认证过滤器、Spring Security 配置、Knife4j 配置、Flyway DDL 与演示种子数据。同时修改 `common-lib-core` 的 `JwtTokenProvider`，为 access token 增加 `expiresAt` claim 与兼容读取方法，并补充对应测试。

本轮根据 `code_review_v4_r1.md` 修正 `SecurityAutoConfiguration` 自动配置 bean 创建循环，并统一 `CurrentUserArgumentResolver` 对 Bearer token 的 trim 行为。

## 文件变更清单
| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | backend-services/pom.xml | 增加 `auth-service` 子模块 |
| 修改 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/JwtTokenProvider.java | access token 增加 `expiresAt` claim，新增 `getExpiresAt(Claims)` |
| 修改 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfiguration.java | 移除构造期 `JwtTokenProvider` 强依赖，通过 `ObjectProvider<CurrentUserArgumentResolver>` 注册 MVC 参数解析器，避免自动配置循环依赖 |
| 修改 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolver.java | 解析 Bearer token 前执行 trim，并拒绝空白 token |
| 修改 | backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java | 覆盖 `expiresAt` claim 与标准 `exp` 回退读取 |
| 修改 | backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfigurationTest.java | 改用 `ApplicationContextRunner` 覆盖自动配置下 `JwtTokenProvider`、`ServiceTokenProvider`、`CurrentUserArgumentResolver` 创建成功与参数解析器注册 |
| 修改 | backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolverTest.java | 补充 Bearer token 前后空格裁剪用例 |
| 新建 | backend-services/auth-service/pom.xml | auth-service Maven 模块定义与依赖 |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/AuthServiceApplication.java | Spring Boot 启动类，显式扫描 auth/common JPA 实体与 Repository |
| 新建 | backend-services/auth-service/src/main/resources/application.yml | 端口、MySQL、Flyway、JWT、service-token 配置 |
| 新建 | backend-services/auth-service/src/main/resources/db/migration/V1_0_0__auth_schema.sql | auth-service 与 common-lib 公共表 DDL |
| 新建 | backend-services/auth-service/src/main/resources/db/migration/V1_1_0__auth_seed_demo.sql | 角色、权限、演示账号与绑定种子数据 |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/*.java | 账号、角色、权限、刷新令牌领域模型和枚举 |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/repository/*.java | 账号、角色、权限、角色权限绑定、刷新令牌 Repository |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/dto/*.java | 用户侧与内部维护请求/响应 DTO |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/event/PermissionChangedEventPayload.java | 权限变更事件 payload |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/application/AuthApplicationService.java | 登录、切换角色、刷新、退出、权限查询、内部权限维护与 Outbox 写入 |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/application/ServiceTokenGuard.java | 内部端点 service token audience/scope 校验 |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/controller/AuthController.java | 用户侧 `/api/auth` HTTP API |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/controller/InternalAuthController.java | 内部 `/api/internal/auth` HTTP API |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/security/*.java | JWT 过滤器、Authentication 适配器、JSON 未认证响应 |
| 新建 | backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/config/*.java | SecurityFilterChain、PasswordEncoder、OpenAPI 配置 |
| 新建 | backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**/*.java | 领域、应用服务、控制器、JWT 过滤器核心单元测试 |

## 编译验证
已执行：

```bash
mvn -pl auth-service -am test
```

结果：BUILD SUCCESS。`common-lib-core` 183 个测试通过，`common-lib` 184 个测试通过，`auth-service` 14 个测试通过。

补充执行：

```bash
mvn -pl common-lib-core -Dtest=SecurityAutoConfigurationTest,CurrentUserArgumentResolverTest test
```

结果：BUILD SUCCESS。13 个测试通过。

## 设计偏差说明
无偏差。

## 修订说明（v4 r2）
| 审查意见 | 修改措施 |
|---------|---------|
| `SecurityAutoConfiguration` 构造函数依赖同配置类创建的 `JwtTokenProvider`，导致自动配置创建循环 | 将构造依赖改为 `ObjectProvider<CurrentUserArgumentResolver>`，`addArgumentResolvers(...)` 注册容器中已创建的解析器；补充 `ApplicationContextRunner` 测试，验证 `JwtTokenProvider`、`ServiceTokenProvider`、`CurrentUserArgumentResolver` 在自动配置下可成功创建 |
| JWT 过滤器会 trim Bearer token，但 `CurrentUserArgumentResolver` 不 trim，导致带额外空格的 header 认证和参数解析行为不一致 | `CurrentUserArgumentResolver` 提取 token 后执行 `trim()` 并拒绝空白 token；补充带前后空格的 Bearer token 解析测试 |
