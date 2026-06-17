# 设计审查报告（v4 r3）

## 审查结果
REJECTED

## 发现

- **[严重]** `application.yml` 的 JWT 和 service token 配置前缀与已有 `common-lib-core` 类型不匹配。现有 `JwtProperties` 使用 `@ConfigurationProperties(prefix = "cloudclinic.jwt")`，`ServiceTokenProperties` 使用 `@ConfigurationProperties(prefix = "cloudclinic.service-token")`；设计却写成 `cloudclinic.security.jwt` 和 `cloudclinic.security.service-token`。按该设计实现后，`signingSecret` 和 `secret` 不会绑定，`JwtTokenProvider` / `ServiceTokenProvider` 创建时会因空密钥失败，auth-service 无法启动，登录、refresh、service-token 校验全部不可用。

- **[严重]** auth-service 没有设计 common-lib JPA 实体和 Repository 的扫描边界。`AuthServiceApplication` 位于 `com.neusoft.cloudclinic.auth`，默认只扫描 auth 包；而 `OutboxEvent`、`OutboxEventRepository` 等公共 JPA 类型在 `com.neusoft.cloudclinic.common.domain` / `com.neusoft.cloudclinic.common.repository`。当前设计要求 `AuthApplicationService` 注入 `OutboxEventRepository` 并写 `OutboxEvent`，但没有 `@EntityScan`、`@EnableJpaRepositories` 或把启动类提升到 `com.neusoft.cloudclinic` 的方案，服务启动时会缺少公共 Repository bean 或无法管理公共实体，`PermissionChangedEvent` Outbox 写入路径不可实现。

- **[一般]** Flyway schema 创建与 datasource URL 存在干净环境启动矛盾。设计要求 `V1_0_0__auth_schema.sql` 创建 `his_auth` schema，但 `spring.datasource.url` 直接连接 `jdbc:mysql://localhost:3306/his_auth`，且没有 `createDatabaseIfNotExist=true` 或连接到 server-level URL 的说明。MySQL 中目标库不存在时应用无法建立连接，Flyway 迁移还没机会执行，无法满足“独立 schema 完整 DDL”的首次启动契约。

## 修改要求

1. 按已有 `JwtProperties` / `ServiceTokenProperties` 的真实前缀修正配置，或同步设计修改 common-lib-core 配置前缀并覆盖回归测试；两者必须保持一致，并明确密钥环境变量能成功绑定。

2. 明确 auth-service 对 common-lib 公共 JPA 类型的扫描策略。可选方案包括将启动类放在 `com.neusoft.cloudclinic`，或在 auth-service 增加 `@EntityScan({"com.neusoft.cloudclinic.auth.domain", "com.neusoft.cloudclinic.common.domain"})` 与 `@EnableJpaRepositories({"com.neusoft.cloudclinic.auth.repository", "com.neusoft.cloudclinic.common.repository"})`，确保 `OutboxEventRepository` 和公共实体可用。

3. 修正数据库首次启动方案：要么 datasource URL 增加 `createDatabaseIfNotExist=true` 并保留 schema migration，要么要求部署脚本预创建 schema，要么调整 Flyway datasource 连接方式；设计中必须说明干净 MySQL 环境下 auth-service 如何完成 schema 初始化。
