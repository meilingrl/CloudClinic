# 测试审查报告（v2 r1）

## 审查结果
REJECTED

## 发现

- **[严重]** backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/ServiceTokenProviderTest.java — `parseAndValidate` 的过期 token 路径完全未测试。生产代码 `ServiceTokenProvider.java:56-57` 有独立的 `ExpiredJwtException` catch 分支，抛出 `BusinessException(ErrorCode.SERVICE_TOKEN_EXPIRED)`，这与通用 `JwtException` 分支（抛出 `SERVICE_AUTH_REQUIRED`）是不同的错误码和不同的代码路径。该分支零覆盖，若被删除或错误码变更，测试套件无法捕获回归。过期 token 是安全关键行为，设计规格明确要求"token 过期抛 BusinessException(ErrorCode.SERVICE_TOKEN_EXPIRED)"。

- **[一般]** backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java — `validateToken(null)` 和 `validateToken("")` 测试期望抛出 `IllegalArgumentException`，但详细设计行为契约明确为"校验签名和过期，合法返回 true，否则 false"。null/空字符串属于无效 token，应返回 `false`。测试主动固化了违反设计契约的行为，若有人修正生产代码以符合设计，这些测试会失败，反而阻碍了合规修正。

- **[一般]** backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/ServiceTokenProviderTest.java — `throwsForEmptyRequiredScope` 测试（第 229 行）仅断言 `isInstanceOf(BusinessException.class)` 而未验证 `ErrorCode`，与本类其余所有 `validateScope` 测试均验证具体 `ErrorCode` 的做法不一致。弱断言允许错误的错误码通过。

- **[一般]** backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java — 过期 token 场景未显式测试。设计规格要求 `parseToken` 在过期时抛 `JwtException`、`validateToken` 对过期 token 返回 `false`。虽然当前代码路径与其他 `JwtException` 子类相同，但 token 过期是核心安全功能，应显式验证而非隐含覆盖。

- **[轻微]** backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/SecurityConstantsTest.java — 私有构造测试名称为"私有构造禁止实例化"，但断言 `constructor.newInstance()` 结果 `isNotNull()`，实际验证的是反射可以成功实例化，与测试名称宣称的意图相反。应改为验证构造器访问修饰符为 private，或不调用 `setAccessible(true)` 时抛出 `IllegalAccessException`。

- **[轻微]** backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java — `JwtProperties` 和 `ServiceTokenProperties` 的默认配置值（如 `accessTokenTtlSeconds=1800`、`ttlSeconds=300`、`issuer="cloudclinic"` 等）未被测试覆盖。默认值是设计契约的一部分，若被意外修改无测试保护。

- **[轻微]** backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/ — `SecurityAutoConfiguration` 无单元测试。该类负责 Bean 创建、`@EnableConfigurationProperties` 激活、`WebMvcConfigurer.addArgumentResolvers` 注册等关键装配逻辑，零覆盖。

## 修改要求（仅 REJECTED 时）

1. **ServiceTokenProviderTest.java — 补充过期 token 测试**：在 `ParseAndValidate` 嵌套类中新增测试用例，验证过期 service token 抛出 `BusinessException(ErrorCode.SERVICE_TOKEN_EXPIRED)`。可通过设置 `ttlSeconds=0L` 并短暂等待（或使用极短 TTL 如 1 秒后 sleep）构造过期 token，断言异常类型和错误码。

2. **JwtTokenProviderTest.java — validateToken null/空字符串测试应匹配设计契约**：将 `throwsForNullToken` 和 `throwsForEmptyToken` 两个测试的期望从 `assertThatThrownBy(...).isInstanceOf(IllegalArgumentException.class)` 改为 `assertThat(provider.validateToken(null)).isFalse()` 和 `assertThat(provider.validateToken("")).isFalse()`。同时需修正生产代码 `JwtTokenProvider.validateToken` 方法，在 catch 块中同时捕获 `IllegalArgumentException`（或对 null/空做前置检查），使其对任何无效输入均返回 `false`，符合设计规格"合法返回 true，否则 false"。

3. **ServiceTokenProviderTest.java — throwsForEmptyRequiredScope 补充 ErrorCode 验证**：将第 229-231 行的断言从 `isInstanceOf(BusinessException.class)` 改为与同类其他测试一致的完整验证：`isInstanceOf(BusinessException.class).satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode()).isEqualTo(ErrorCode.SERVICE_SCOPE_DENIED))`。

4. **JwtTokenProviderTest.java — 补充过期 token 显式测试**：在 `ParseToken` 嵌套类中新增过期 token 测试（设置极短 TTL 构造过期 token，验证 `parseToken` 抛 `JwtException`）；在 `ValidateToken` 嵌套类中新增过期 token 测试（验证 `validateToken` 对过期 token 返回 `false`）。
