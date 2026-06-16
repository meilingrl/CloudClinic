# 设计审查报告（v2 r1）

## 审查结果
REJECTED

## 发现

- **[一般]** SecurityConstants.BEARER_PREFIX_LENGTH 类型为 String，值为 `"7"`。这是用于 `"Bearer ".length()` 的数值常量，应当声明为 `int` 类型。String 类型不仅语义错误，且使用时需要 `Integer.parseInt()`，徒增运行时风险。应改为 `public static final int BEARER_PREFIX_LENGTH = 7;`。

- **[一般]** JwtProperties 与 ServiceTokenProperties 的 TTL 时间单位不一致。JwtProperties 使用毫秒（`accessTokenTtl = 1800000L`，`refreshTokenTtl = 604800000L`），ServiceTokenProperties 使用秒（`ttlSeconds = 300L`）。技术方案文档 5.5/5.6 节对两种 token 的 TTL 描述均未指定必须用不同单位。同一安全包内两个配置类使用不同时间单位是典型的易错点，后续开发者极易混淆。应统一为同一单位（建议统一秒，与 jjwt 的 `setExpiration` 习惯一致，且 Service Token 的短 TTL 用秒更自然），或至少在字段命名中显式标注单位（如 `accessTokenTtlMs` / `ttlSeconds` 保持现状但类型注释强调单位）。

- **[一般]** 设计未指定 `@ConfigurationProperties` 的激活机制。JwtProperties 和 ServiceTokenProperties 均标注 `@ConfigurationProperties`，但 `@ConfigurationProperties` 本身不会将类注册为 Spring Bean。必须在某处通过 `@EnableConfigurationProperties(JwtProperties.class, ServiceTokenProperties.class)` 或 `@ConfigurationPropertiesScan` 激活。common-lib-core 作为库模块，不应依赖消费方自行发现和激活，否则 JwtTokenProvider（@Component）和 ServiceTokenProvider（@Component）的构造器注入将因找不到 Bean 而启动失败。应新增一个 `SecurityAutoConfiguration` 类（或类似命名），标注 `@Configuration` + `@EnableConfigurationProperties`，并通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册为自动配置，确保消费方引入 common-lib-core 后安全类型自动可用。

- **[轻微]** ErrorCodeTest 的 `@DisplayName("枚举包含全部 17 个常量")` 与实际断言 `hasSize(18)` 不一致。虽然设计声明"v1 遗留问题已在 R1 修复"，但当前 ErrorCodeTest 源码第 60 行的 display name 仍为"17"。任务描述中提到"修复 v1 遗留问题：ErrorCodeTest.allConstantsPresent 断言 hasSize(17) 改为 hasSize(18)"，但实际源码已修复为 hasSize(18)，仅 display name 未同步。如果本任务不再修改此文件，则应在设计中明确说明 display name 不在本任务范围内；如果修改，则应同步更新 display name 为"18"。

- **[轻微]** `expiresAt` claim 与标准 `exp` claim 重复。设计明确承认这一点并解释为"供业务读取"，但这意味着 JWT 体积增加且存在两个过期时间表达不一致的潜在风险。建议删除自定义 `expiresAt` claim，业务代码直接从 `Claims.getExpiration()` 获取，或至少在文档中明确 `expiresAt` 必须始终等于 `exp`，且 JwtTokenProvider 内部校验两者一致性。

## 修改要求（仅 REJECTED 时）

1. **BEARER_PREFIX_LENGTH 类型**：问题为 String 类型存数值常量，语义错误且使用不便。应改为 `int` 类型，字段名不变。

2. **TTL 时间单位不一致**：两个 Properties 类使用不同时间单位（毫秒 vs 秒），极易混淆。应统一时间单位或在字段命名中显式区分并补充类型文档注释。建议统一为秒，JwtProperties 的字段改为 `accessTokenTtlSeconds` / `refreshTokenTtlSeconds`，默认值分别为 1800 和 604800。

3. **ConfigurationProperties 激活机制缺失**：缺少激活机制将导致运行时 Bean 注入失败。应新增 SecurityAutoConfiguration 配置类，通过 `@EnableConfigurationProperties` 激活两个 Properties 类，并通过 Spring Boot 自动配置注册文件暴露给消费方。同时需将此配置类加入文件规划表。
