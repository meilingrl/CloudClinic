# 设计审查报告（v6 r5）

## 审查结果
REJECTED

## 发现
- **[一般]** `staff_profile.auth_account_id` 只打算靠应用层校验唯一，数据库层没有明确唯一约束或等价防重方案。这个字段是账号绑定事实源，单靠查询前校验会在并发绑定或重试场景下产生重复绑定，后续 `auth-service` 同步也会失真。
- **[一般]** `CatalogJwtAuthenticationFilter` 对 `/api/internal/catalog/**`、文档和 health 直接 `shouldNotFilter`，但设计没有提供一个始终执行的清理点来保证 `CurrentUserHolder` 线程变量回收。这样会把上一请求的用户上下文带到内部 service-token 请求里，污染 JPA 审计字段和任何读取当前用户的逻辑。

## 修改要求
- 为 `auth_account_id` 增加数据库级唯一防重方案，或改成可原子约束的绑定模型，不能只依赖应用层检查。
- 补一个对所有请求都生效的上下文清理机制，确保跳过 JWT 解析的路径也不会继承旧的 `CurrentUserHolder`。
