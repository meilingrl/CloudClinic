# 测试审查报告（v3 r1）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfigTest.java` — 设计要求 Swagger/Knife4j/WebJar 文档资源继续由 Spring Security `permitAll()` 放行，但当前 security config 测试只验证了 `/api/internal/billing/ping` 与 `/actuator/health` 匿名可访问。`BillingJwtAuthenticationFilterTest` 覆盖的是这些文档路径不解析 JWT，不能证明 `BillingSecurityConfig` 对文档路径配置了 `permitAll()`；如果实现遗漏文档路径的 `requestMatchers(...).permitAll()`，现有测试仍可通过。
- **[一般]** `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfigTest.java` — 设计要求 `CurrentUserHolderCleanupFilter` 在请求结束后清理 `CurrentUserHolder` 和 `SecurityContextHolder`，但当前测试只在 `securityFilterChainContainsBillingJwtFilter` 中检查 filter chain 包含该 filter，没有验证它是否包住 JWT filter 后续链路，也没有验证带合法 Bearer 请求完成后线程上下文被清理。错误的 filter 顺序或清理失效会造成跨请求上下文残留，现有测试无法发现。

## 修改要求（仅 REJECTED 时）
1. 在 `BillingSecurityConfigTest` 中补充文档资源匿名访问用例，至少覆盖 `/swagger-ui.html`、`/v3/api-docs/billing-service`、`/doc.html`、`/webjars/...`、`/knife4j/...` 中的代表路径；断言无 token 返回 200，并可同时 verify `jwtTokenProvider.parseClaims(...)` 未被调用。这样才能覆盖设计中 Spring Security 层的 `permitAll()` 契约，而不是只覆盖 JWT filter 的 bypass。
2. 在 `BillingSecurityConfigTest` 或独立集成测试中补充合法 Bearer 经过真实 filter chain 后的清理断言：请求处理中可以让测试端点读取到 `CurrentUserHolder` / `SecurityContextHolder`，请求完成后在测试线程断言二者已清空；同时建议检查 `CurrentUserHolderCleanupFilter` 在链路中位于 `BillingJwtAuthenticationFilter` 之前，确保它的 `finally` 能覆盖 JWT filter 设置的上下文。

## 执行记录
已执行：

```bash
cd /root/work/backend-services
mvn -pl billing-service -Dtest=BillingJwtAuthenticationFilterTest,BillingSecurityConfigTest,BillingControllerTest,BillingApplicationServiceTest test
```

结果：32 tests，0 failures，0 errors，BUILD SUCCESS。
