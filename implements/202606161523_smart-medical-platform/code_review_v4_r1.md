# 代码审查报告（v4 r1）

## 审查结果
REJECTED

## 发现

- **[严重]** `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfiguration.java:17` — `SecurityAutoConfiguration` 通过构造函数依赖 `JwtTokenProvider`，但同一个 `@Configuration` 又用非静态 `@Bean jwtTokenProvider(...)` 创建该 bean。Spring 创建配置类实例时必须先解析构造参数，解析 `JwtTokenProvider` 又必须先创建该配置类实例，形成不可解析的循环依赖。由于 auth-service 依赖 `common-lib-core` 自动配置，该服务启动时无法稳定创建 JWT/service-token/current-user 相关 bean，受保护端点和内部端点均不可用。已用 `AnnotationConfigApplicationContext` 注册该配置类验证，`ctx.refresh()` 抛出 `BeanCurrentlyInCreationException: Requested bean is currently in creation`。
- **[轻微]** `backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilter.java:66` / `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolver.java:38` — JWT 过滤器会 trim Bearer token，参数解析器不会 trim。带额外空格的 `Authorization: Bearer   <token>` 会通过过滤器认证，但进入 Controller 后 `@CurrentUser` 解析为 `null`，最终返回 `AUTH_REQUIRED`。这属于边界一致性问题，不影响标准 `Bearer <token>` 请求。

## 修改要求（仅 REJECTED 时）

- 修正 `SecurityAutoConfiguration` 的 bean 创建循环。可选方向：移除构造函数中的 `JwtTokenProvider` 依赖，在 `addArgumentResolvers(...)` 中通过注入的 `CurrentUserArgumentResolver` 注册；或将配置拆分为不互相依赖的配置类；或改为不需要配置类实例即可创建的静态/独立 bean 定义。修正后必须补充一个真实 Spring `ApplicationContextRunner` 或 `@SpringBootTest` 级别测试，覆盖 `JwtTokenProvider`、`ServiceTokenProvider`、`CurrentUserArgumentResolver` 能在自动配置下创建成功。
