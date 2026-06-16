# 代码审查报告（v2 r1）

## 审查结果
REJECTED

## 发现

- **[严重]** `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/SecurityAutoConfiguration.java` — 构造函数注入 `CurrentUserArgumentResolver` 与同类 `@Bean` 方法形成循环依赖，Spring 容器启动将失败。构造函数 `SecurityAutoConfiguration(CurrentUserArgumentResolver)` 要求在创建配置实例时已存在 `CurrentUserArgumentResolver` bean，但该 bean 由同类 `@Bean` 方法 `currentUserArgumentResolver(JwtTokenProvider)` 产出，而 `@Bean` 方法又需要配置实例已创建才能调用——这是鸡生蛋的循环依赖。修正方向：移除构造函数注入 `CurrentUserArgumentResolver`，改为在 `addArgumentResolvers` 中直接通过 `jwtTokenProvider` 构造或使用字段注入；或将 `addArgumentResolvers` 改为调用 `@Bean` 方法引用（依赖 Spring @Configuration 代理机制拦截方法调用），但这要求字段持有依赖而非构造函数持有。

- **[一般]** `backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java:43,52` — 测试直接调用 `claims.get("accountId", Long.class)`，与实际 `JwtTokenProvider.getAccountId()` 的 `instanceof Number` 实现路径不一致。若 jjwt 版本行为变化（将小数值反序列化为 Integer），此测试会因 `RequiredTypeException` 失败，而生产代码不会。测试应调用 `provider.getAccountId(claims)` 而非直接操作 claims，以验证实际使用的提取逻辑。修正方向：将 `jws.getPayload().get("accountId", Long.class)` 改为 `provider.getAccountId(jws.getPayload())`，第 52 行同理。

## 修改要求（仅 REJECTED 时）

### 问题 1：SecurityAutoConfiguration 循环依赖
- **文件**：`SecurityAutoConfiguration.java`
- **位置**：构造函数（第 17-19 行）及字段声明（第 15 行）
- **问题**：构造函数注入 `CurrentUserArgumentResolver`，但该 bean 由同类 `@Bean` 方法创建，形成循环依赖，导致 Spring 容器无法启动
- **为什么是问题**：应用引入 common-lib-core 后自动配置激活即崩溃，所有依赖此库的服务无法启动
- **期望修正方向**：移除构造函数中的 `CurrentUserArgumentResolver` 参数和字段。改为注入 `JwtTokenProvider`，在 `addArgumentResolvers` 中直接 `new CurrentUserArgumentResolver(jwtTokenProvider)`；或让 `addArgumentResolvers` 调用自身的 `@Bean` 方法（Spring @Configuration 代理会正确拦截）

### 问题 2：测试与实现路径不一致
- **文件**：`JwtTokenProviderTest.java`
- **位置**：第 43 行、第 52 行
- **问题**：测试使用 `claims.get("accountId", Long.class)` 直接从 claims 提取值，绕过了 `JwtTokenProvider.getAccountId()` 的 `instanceof Number` 兜底逻辑
- **为什么是问题**：测试未覆盖生产代码的实际提取路径，若 jjwt 将小数值反序列化为 Integer，生产代码正常但测试会爆 `RequiredTypeException`，产生假阴性
- **期望修正方向**：将 `jws.getPayload().get("accountId", Long.class)` 改为 `provider.getAccountId(jws.getPayload())`，确保测试走生产代码路径
