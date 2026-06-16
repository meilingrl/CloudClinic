# 实现报告（v2）

## 概述
在 common-lib-core 的 `com.neusoft.cloudclinic.common.security` 包中实现了安全基础设施类型：SecurityConstants、JwtProperties、JwtTokenProvider、ServiceTokenProperties、ServiceTokenProvider、CurrentUserInfo、CurrentUser 注解、CurrentUserHolder、CurrentUserArgumentResolver、SecurityAutoConfiguration，以及自动配置注册文件。同时修正了 ErrorCodeTest 的 @DisplayName 文本疏漏。新建 3 个单元测试类。

## 文件变更清单
| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | backend-services/common-lib-core/pom.xml | 添加 jjwt-api、jjwt-impl、jjwt-jackson 依赖 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityConstants.java | 安全常量（header name、Bearer prefix 等） |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/JwtProperties.java | 用户 JWT 配置属性绑定 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/JwtTokenProvider.java | 用户 JWT 签发与解析 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/ServiceTokenProperties.java | Service Token 配置属性绑定 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/ServiceTokenProvider.java | HMAC-SHA256 Service Token 签发与解析 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserInfo.java | 当前用户信息数据载体 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUser.java | 注解，标注 Controller 方法参数 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserHolder.java | ThreadLocal 持有当前请求用户信息 |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolver.java | 从 JWT claims 解析用户信息填充 CurrentUserHolder |
| 新建 | backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfiguration.java | 安全包自动配置 |
| 新建 | backend-services/common-lib-core/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports | 注册 SecurityAutoConfiguration 为自动配置 |
| 新建 | backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java | JWT 签发/解析单元测试（14 cases） |
| 新建 | backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/ServiceTokenProviderTest.java | Service Token 签发/解析单元测试（9 cases） |
| 新建 | backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolverTest.java | CurrentUserArgumentResolver 单元测试（5 cases） |
| 修改 | backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/api/ErrorCodeTest.java | 修正 @DisplayName 从"17"到"18" |

## 编译验证
编译成功（`mvn compile -pl common-lib-core -am -Denforcer.skip=true`）。enforcer 插件的 snakeyaml 版本冲突为既有问题，与本任务无关。

单元测试全部通过（28 cases，0 failures，0 errors）：
- JwtTokenProviderTest: 14 passed
- ServiceTokenProviderTest: 9 passed
- CurrentUserArgumentResolverTest: 5 passed

## 设计偏差说明
1. **JwtTokenProvider.getRoles() 实现**：设计规格中签名为 `Set<String> getRoles(Claims claims)`，但 jjwt 0.12.x 将 JSON array 反序列化为 `ArrayList` 而非 `Set`，无法直接通过 `claims.get("roles", Set.class)` 获取。实际处理：先以 `Object` 取出，判断 `instanceof Collection` 后转为 `HashSet<String>`。返回类型和语义与设计一致。
2. **JwtTokenProvider getAccountId/getPatientId/getStaffId/getDepartmentId/getProfileId 实现**：jjwt 0.12.x 将小数值反序列化为 `Integer` 而非 `Long`（当值在 Integer 范围内时），直接调用 `claims.get("accountId", Long.class)` 会抛出 `RequiredTypeException`。实际处理：改为通过 `claims.get(name)` 获取 `Object`，判断 `instanceof Number` 后调用 `.longValue()`。返回类型和语义与设计一致。

## 修订说明（v2 r1）
| 审查意见 | 修改措施 |
|---------|---------|
| SecurityAutoConfiguration 构造函数注入 CurrentUserArgumentResolver 与同类 @Bean 方法形成循环依赖 | 移除构造函数中的 CurrentUserArgumentResolver 参数和字段，改为注入 JwtTokenProvider；addArgumentResolvers 中调用自身的 @Bean 方法 currentUserArgumentResolver(jwtTokenProvider)，利用 Spring @Configuration 代理机制拦截方法调用获取正确 Bean |
| JwtTokenProviderTest 第 43、52 行直接调用 claims.get("accountId", Long.class) 绕过了生产代码的 instanceof Number 兜底逻辑 | 将 jws.getPayload().get("accountId", Long.class) 改为 provider.getAccountId(jws.getPayload())，将 claims.get("accountId", Long.class) 改为 provider.getAccountId(claims)，确保测试走生产代码路径 |
