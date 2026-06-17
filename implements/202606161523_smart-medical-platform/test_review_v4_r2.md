# 测试审查报告（v4 r2）

## 审查结果
REJECTED

## 发现

- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilterTest.java` — 未覆盖 `AuthJwtAuthenticationFilter.shouldNotFilter(...)` 的放行范围。详细设计明确 `/api/auth/login`、`/api/auth/refresh`、`/api/internal/auth/**`、Knife4j、health 等路径必须不经过用户 JWT 过滤器；当前测试只覆盖受保护 `/api/auth/**` 路径的认证失败/成功，无法防止内部 service-token 端点或公开端点被用户 JWT 过滤器误拦截的回归。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilterTest.java` — 未覆盖过滤器对账号不存在和账号非 ACTIVE 的错误映射。详细设计要求账号不存在返回 `AUTH_REQUIRED`，非 ACTIVE 返回 `STATE_CONFLICT`；当前测试只覆盖缺 token、无效/过期 token、版本失效和有效 token，关键账号状态分支缺少断言。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/AuthApplicationServiceTest.java` — 内部权限维护的拒绝路径覆盖不足。`bindAccountRoles` 需校验全部角色存在且启用、默认角色必须在绑定角色集合内；`replaceRolePermissions` 需校验角色存在且启用、全部权限存在且启用，并且相同权限集合可短路不写事件。当前测试只覆盖成功路径和身份字段/角色字段变化路径，无法防止非法角色、非法权限或幂等短路行为回归。

## 修改要求

- 在 `AuthJwtAuthenticationFilterTest` 中补充公开端点、内部端点、文档/health 路径的 `shouldNotFilter` 行为测试，至少验证这些路径不会因缺少用户 Bearer JWT 被拒绝。
- 在 `AuthJwtAuthenticationFilterTest` 中补充账号不存在、账号禁用或锁定分支，断言 HTTP 状态和 `Result` 错误码分别符合 `AUTH_REQUIRED`、`STATE_CONFLICT`。
- 在 `AuthApplicationServiceTest` 中补充 `bindAccountRoles` 默认角色不在集合、角色不存在/禁用，`replaceRolePermissions` 角色不存在/禁用、权限不存在/禁用，以及权限集合未变化时不删除、不保存、不写 Outbox 的测试。
