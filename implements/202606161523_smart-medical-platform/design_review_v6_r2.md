# 设计审查报告（v6 r2）

## 审查结果
REJECTED

## 发现

- **[严重]** — `CatalogJwtAuthenticationFilter` 与内部 service-token 接口设计冲突，会导致 `/api/internal/catalog/schedules/{id}/reserve-preview` 无法被后续服务调用。设计虽然在 `CatalogSecurityConfig` 中将 `/api/internal/catalog/**` 标记为 `permitAll`，并要求由 `InternalScheduleController` 调用 `ServiceTokenGuard` 校验 service token，但自定义 JWT 过滤器的行为契约写成“从 `Authorization: Bearer ...` 读取 token；token 无效时返回 `AUTH_REQUIRED`”，未声明跳过 `/api/internal/catalog/**`。后续 `registration-service` 调用内部接口时必须携带 `Authorization: Bearer {serviceToken}`，该 token 不是用户 JWT，会被 `jwtTokenProvider.parseClaims` 判为无效并在进入 Controller 前返回 401，导致 `ServiceTokenGuard` 没有机会校验 audience/scope。

## 修改要求

- 修正 `CatalogJwtAuthenticationFilter` 的过滤范围：明确实现 `shouldNotFilter` 或等价逻辑，跳过 `/api/internal/catalog/**`、文档、health 等不需要用户 JWT 的路径；或至少在内部路径上不解析 `Authorization` 中的 service token。修改后需同步更新安全契约和 `InternalScheduleControllerTest`，覆盖携带 service token 调用 reserve-preview 时不会被用户 JWT 过滤器拦截、scope 不足时由 `ServiceTokenGuard` 返回 service token 错误。
