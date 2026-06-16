# 测试报告（v2）

## 概述

基于详细设计 v2 的行为契约，为 `common-lib-core` 安全包编写单元测试。测试覆盖正常路径、边界条件、错误路径和状态交互，验证公开接口行为而非实现细节。

## 测试文件清单

| 测试文件 | 用例数 | 覆盖类型 |
|---------|--------|---------|
| JwtTokenProviderTest.java | 39 | JwtTokenProvider、JwtProperties |
| ServiceTokenProviderTest.java | 26 | ServiceTokenProvider、ServiceTokenProperties |
| CurrentUserArgumentResolverTest.java | 10 | CurrentUserArgumentResolver |
| CurrentUserHolderTest.java | 8 | CurrentUserHolder |
| CurrentUserInfoTest.java | 4 | CurrentUserInfo |
| SecurityConstantsTest.java | 13 | SecurityConstants |
| SecurityAutoConfigurationTest.java | 4 | SecurityAutoConfiguration |
| **合计** | **104** | |

## 测试设计与行为契约映射

### JwtTokenProvider（39 cases）

**generateAccessToken 行为契约（8 cases）**
- 正常路径：签发 token 返回非空字符串
- 正常路径：签发的 token 可被同一实例 parseToken 完整解析
- 正常路径：claims 中 iss 为 jwtProperties.issuer
- 正常路径：claims 中 iat 和 exp 时间差等于 accessTokenTtlSeconds
- 正常路径：nullable 字段为 null 时不放入 claims
- 正常路径：nullable 字段非 null 时存在于 claims
- 正常路径：roles 存为 JSON array
- 边界条件：空 roles 集合

**parseToken 行为契约（4 cases）**
- 正常路径：返回包含正确 claims 的 Jws
- 错误路径：签名无效抛 JwtException
- 错误路径：格式错误抛 JwtException
- 错误路径：过期 token 抛 JwtException

**parseClaims 行为契约（1 case）**
- 正常路径：返回 claims body

**validateToken 行为契约（6 cases）**
- 正常路径：合法 token 返回 true
- 错误路径：无效 token 返回 false
- 错误路径：null token 返回 false
- 错误路径：空字符串返回 false
- 错误路径：错误签名的 token 返回 false
- 错误路径：过期 token 返回 false

**claims 字段提取行为契约（10 cases）**
- getAccountId/getActiveRole/getRoles/getPatientId/getStaffId/getDepartmentId/getProfileId/getTenant/getPermissionsVersion/getTokenVersion

**nullable claims 字段边界条件（4 cases）**
- getPatientId/getStaffId/getDepartmentId/getProfileId 在 claims 无对应字段时返回 null

**构造前置条件行为契约（3 cases）**
- 密钥不满足 HMAC-SHA256 长度要求时抛 IllegalStateException
- null 密钥时抛 IllegalStateException
- 合法密钥构造成功

**JwtProperties 默认值行为契约（3 cases）**
- accessTokenTtlSeconds 默认值为 1800
- refreshTokenTtlSeconds 默认值为 604800
- issuer 默认值为 cloudclinic

### ServiceTokenProvider（26 cases）

**generateToken 行为契约（7 cases）**
- 正常路径：签发 token 返回非空字符串
- 正常路径：签发的 token 可被同一实例 parseAndValidate 解析
- 正常路径：iss 为 serviceTokenProperties.issuer
- 正常路径：sub 为 callerService
- 正常路径：aud 为 targetService
- 正常路径：scope、traceId、tenant 存入 claims
- 正常路径：iat 和 exp 时间差等于 ttlSeconds

**parseAndValidate 行为契约（5 cases）**
- 正常路径：audience 匹配时返回 Jws
- 错误路径：audience 不匹配抛 BusinessException(SERVICE_AUTH_REQUIRED)
- 错误路径：无效 token 抛 BusinessException(SERVICE_AUTH_REQUIRED)
- 错误路径：签名错误抛 BusinessException(SERVICE_AUTH_REQUIRED)
- 错误路径：过期 token 抛 BusinessException(SERVICE_TOKEN_EXPIRED)

**validateScope 行为契约（7 cases）**
- 正常路径：scope 精确匹配通过
- 正常路径：scope 通配前缀匹配通过
- 正常路径：通配匹配多级 scope
- 错误路径：scope 不匹配抛 BusinessException(SERVICE_SCOPE_DENIED)
- 错误路径：通配前缀不匹配抛 BusinessException(SERVICE_SCOPE_DENIED)
- 边界条件：scope 为 null 时抛 BusinessException(SERVICE_SCOPE_DENIED)
- 边界条件：requiredScope 为空字符串且 scope 不匹配时抛 BusinessException(SERVICE_SCOPE_DENIED)

**parseClaims 行为契约（1 case）**
- 正常路径：返回 claims body

**构造前置条件行为契约（3 cases）**
- 密钥不满足 HMAC-SHA256 长度要求时抛 IllegalStateException
- null 密钥时抛 IllegalStateException
- 合法密钥构造成功

**ServiceTokenProperties 默认值行为契约（3 cases）**
- ttlSeconds 默认值为 300
- allowedClockSkewSeconds 默认值为 30
- issuer 默认值为 cloudclinic

### CurrentUserArgumentResolver（10 cases）

**supportsParameter 行为契约（3 cases）**
- 正常路径：@CurrentUser CurrentUserInfo 参数返回 true
- 非标注参数返回 false
- 非 CurrentUserInfo 类型参数返回 false

**resolveArgument 行为契约（7 cases）**
- 正常路径：从 Bearer token 解析并返回 CurrentUserInfo
- 状态交互：resolveArgument 后 CurrentUserHolder.get() 返回同一用户信息
- 错误路径：无 Authorization header 返回 null
- 错误路径：Authorization header 非 Bearer 前缀返回 null
- 错误路径：无效 token 返回 null（不抛异常）
- 错误路径：null NativeRequest 底层 request 返回 null
- 错误路径：token 解析失败时不设置 CurrentUserHolder

### CurrentUserHolder（8 cases）

**set/get 行为契约（4 cases）**
- 正常路径：set 后 get 返回设置值
- 前置条件：未 set 时 get 返回 null
- 状态交互：多次 set 覆盖旧值
- 状态交互：set null 后 get 返回 null

**clear 行为契约（3 cases）**
- 后置条件：clear 后 get 返回 null
- 幂等性：未 set 时 clear 不抛异常
- 幂等性：多次 clear 不抛异常

**线程隔离（1 case — 已包含在 8 cases 总数内）**
- 不同线程间 CurrentUserHolder 互不影响

### CurrentUserInfo（4 cases）

**全参构造行为契约（4 cases）**
- 正常路径：所有字段通过构造赋值
- 边界条件：nullable 字段为 null
- 边界条件：空 roles 集合
- 边界条件：accountId 为 0

### SecurityConstants（13 cases）

**常量值行为契约（11 cases）**
- 每个常量字段值验证

**私有构造行为契约（2 cases）**
- 构造器访问修饰符为 private
- 不调用 setAccessible 时抛 IllegalAccessException

### SecurityAutoConfiguration（4 cases）

**Bean 创建行为契约（3 cases）**
- jwtTokenProvider 方法返回非空实例
- serviceTokenProvider 方法返回非空实例
- currentUserArgumentResolver 方法返回非空实例

**addArgumentResolvers 行为契约（1 case）**
- 注册 CurrentUserArgumentResolver 到 resolvers 列表

## 实现偏差处理

1. **validateToken(null) / validateToken("")**：设计规格明确"合法返回 true，否则 false"，null/空字符串属于无效 token 应返回 false。已修正生产代码 `JwtTokenProvider.validateToken` 的 catch 块同时捕获 `IllegalArgumentException`，使其对任何无效输入均返回 false，符合设计契约。测试同步适配。
2. **Claims 不可变**：jjwt 0.12.x 的 Claims 实例不可变，无法通过 `claims.remove()` 删除字段。`validateScope` 的 null scope 测试改用空 Claims 对象构造。

## 修订说明（v2 r1）

| 审查意见 | 修改措施 | 采纳判断 |
|---------|---------|---------|
| ServiceTokenProviderTest 过期 token 路径零覆盖 | 在 ParseAndValidate 嵌套类新增过期 token 测试，验证抛出 BusinessException(SERVICE_TOKEN_EXPIRED) | 采纳。独立代码路径需显式覆盖 |
| JwtTokenProviderTest validateToken null/空字符串期望 IllegalArgumentException 违反设计契约 | 将断言改为 assertThat(provider.validateToken(null)).isFalse() 和 assertThat(provider.validateToken("")).isFalse()；修正生产代码 catch 块同时捕获 IllegalArgumentException | 采纳。测试应基于行为契约而非实现细节。生产代码修改使 validateToken 符合设计规格"合法返回 true，否则 false" |
| ServiceTokenProviderTest throwsForEmptyRequiredScope 仅断言 isInstanceOf(BusinessException.class) | 改为完整验证 ErrorCode=SERVICE_SCOPE_DENIED，与同类其他测试一致 | 采纳。弱断言允许错误错误码通过 |
| JwtTokenProviderTest 过期 token 未显式测试 | 在 ParseToken 嵌套类新增过期 token 测试（验证抛 JwtException）；在 ValidateToken 嵌套类新增过期 token 测试（验证返回 false） | 采纳。token 过期是核心安全功能，应显式验证 |
| SecurityConstantsTest 私有构造测试名实不符 | 改为两个测试：验证构造器修饰符为 private、验证不调用 setAccessible 时抛 IllegalAccessException | 采纳。原测试实际验证反射可实例化，与名称意图相反 |
| JwtProperties/ServiceTokenProperties 默认值未测试 | 在 JwtTokenProviderTest 和 ServiceTokenProviderTest 中新增默认值嵌套类 | 采纳。默认值是设计契约的一部分 |
| SecurityAutoConfiguration 无单元测试 | 新建 SecurityAutoConfigurationTest，验证 Bean 创建和 ArgumentResolver 注册 | 采纳。关键装配逻辑需覆盖 |

## 运行结果

```
安全包测试：104 cases, Failures: 0, Errors: 0, Skipped: 0
全模块测试：182 cases, Failures: 1 (GlobalExceptionHandlerTest, 既有的验证消息顺序问题，与本任务无关), Errors: 0, Skipped: 0
```
