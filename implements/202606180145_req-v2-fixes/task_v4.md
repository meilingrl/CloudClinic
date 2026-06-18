# 任务指令（v4）

## 动作
RETRY

## 任务描述
修复 billing-service JWT 认证过滤器对空 Bearer 认证头的处理：`Authorization: Bearer`、`Authorization: Bearer ` 以及 Bearer 前缀后 trim 为空的请求，都必须直接返回 `AUTH_REQUIRED`，不继续 filter chain，不调用 `jwtTokenProvider.parseClaims(...)`。保持缺失 `Authorization` 或非 Bearer 认证头继续进入后续 Spring Security 流程，由 authentication entry point 返回 `AUTH_REQUIRED` 的既有契约不变。

预期修改：
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilter.java`
- 必要时调整或补充 `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java`

验收命令：

```bash
cd /root/work/backend-services
mvn -pl billing-service test
```

## 选择理由
v3 的收费账单患者读写入口 JWT 与本人校验实现已通过 40 个用例，仅 `BillingJwtAuthenticationFilterTest.bearerPrefixWithoutTokenReturnsAuthRequired` 失败。该失败点是认证边界的精确缺陷，不需要重新拆分更大的 billing 安全任务。修复后可完成当前安全前置任务，再继续推进退款审批、发票、日结等收费员/管理员角色授权。

## 任务上下文
本轮需求要求 billing-service 等资金和费用相关接口不能匿名访问，也不能由客户端参数决定患者数据范围。v3 已将患者账单列表、详情和支付改为基于当前 JWT 中的患者身份，并要求非法或空 Bearer 由服务端直接返回认证失败。认证失败边界必须可测试、可诊断，不能让格式错误的 Bearer 头穿透到后续业务或测试链路。

上一轮 Runner 报告：
- `cd /root/work/backend-services && mvn -pl billing-service test`
- 结果：40 通过，1 失败
- 失败用例：`BillingJwtAuthenticationFilterTest.bearerPrefixWithoutTokenReturnsAuthRequired`
- 失败现象：`AtomicBoolean called` 为 `true`，说明 `Authorization: Bearer` 请求继续调用了后续 filter chain

## 已有代码上下文
`BillingJwtAuthenticationFilter` 当前使用：

```java
private static final String BEARER_PREFIX = "Bearer ";
...
if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
    filterChain.doFilter(request, response);
    return;
}

String token = authorization.substring(BEARER_PREFIX.length()).trim();
if (token.isBlank()) {
    writeFailure(response, ErrorCode.AUTH_REQUIRED);
    return;
}
```

因此精确值 `Authorization: Bearer` 不满足 `startsWith("Bearer ")`，会被视为非 Bearer 认证头并继续链路。应将 Bearer 方案识别与 token 提取分开处理，确保 `Bearer` 本身、`Bearer `、大小写策略如需保持现状则至少覆盖现有大写 `Bearer`，都能进入空 token 失败分支；缺失头或不以 Bearer 方案表示的头仍继续交给 Spring Security。

相关测试文件 `BillingJwtAuthenticationFilterTest` 已包含：
- `missingAuthorizationContinuesToSpringSecurityEntryPoint`
- `blankBearerReturnsAuthRequired`
- `bearerPrefixWithoutTokenReturnsAuthRequired`
- `invalidUserJwtReturnsAuthRequired`
- `expiredUserJwtReturnsTokenExpired`
- `validUserJwtWritesCurrentUserAndSecurityContext`

## RETRY 说明
失败原因是过滤器使用带尾随空格的常量 `"Bearer "` 判断认证方案，导致精确 `Authorization: Bearer` 没有被识别为空 Bearer token。修正方向是在 `BillingJwtAuthenticationFilter` 中先识别 `Bearer` 认证方案，再提取其后的 token；当 token 缺失或 trim 后为空时立即写出 `AUTH_REQUIRED`。修复完成后至少复跑 `BillingJwtAuthenticationFilterTest`，最终复跑完整 `mvn -pl billing-service test`。
