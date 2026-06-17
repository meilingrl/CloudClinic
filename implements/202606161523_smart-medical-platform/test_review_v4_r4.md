# 测试审查报告（v4 r4）

## 审查结果
REJECTED

## 发现

- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/AuthApplicationServiceTest.java` — `PermissionChangedEvent` 的测试只验证写入发生或仅断言 `eventType`，未验证 `detail_v4.md` 明确要求的 Outbox 事件契约字段和 payload envelope。`topic`、`routingKey`、`eventVersion`、`aggregateType`、`aggregateId`、`aggregateVersion`、`status`、`retryCount`、`PermissionChangedEventPayload.accountId/affectedRoles/oldPermissionsVersion/newPermissionsVersion/reason` 任一回归时，当前测试仍可能通过，无法保护权限变更事件的跨服务契约。
- **[一般]** `backend-services/auth-service/src/test/java/**`、`backend-services/common-lib-core/src/test/java/**` — 本轮 v4 r4 详细设计新增了关键启动与配置契约，但测试没有覆盖：`AuthServiceApplication` 必须同时扫描 auth/common JPA entity 和 repository，`application.yml` 必须使用 `cloudclinic.jwt` 与 `cloudclinic.service-token` 前缀并能创建 `JwtTokenProvider` / `ServiceTokenProvider`，Flyway 首次启动契约必须包含 `createDatabaseIfNotExist=true`、`create-schemas=true`、`CREATE SCHEMA IF NOT EXISTS his_auth` 与 `USE his_auth`。这些是本轮修订的核心风险点，当前单元测试和 MVC slice 测试不会发现配置前缀、扫描边界或 migration 初始化契约回归。

## 修改要求（仅 REJECTED 时）

- 在 `AuthApplicationServiceTest` 中对 `bindAccountRoles` 角色变化、`disableAccount`、`replaceRolePermissions` 写事件路径捕获 `OutboxEvent`，断言完整 Outbox 字段：`eventType=PermissionChangedEvent`、`eventVersion=1`、`topic=cloudclinic.auth`、`routingKey=auth.permission.changed`、`aggregateType=UserAccount`、`aggregateId=String.valueOf(accountId)`、`aggregateVersion`、`status=NEW`、`retryCount=0`，并反序列化 `payloadJson` 断言 envelope 与 `PermissionChangedEventPayload` 中的 accountId、affectedRoles、old/new permissionsVersion、reason。
- 增加配置/启动边界测试。可用 `ApplicationContextRunner` 或轻量 Spring Boot 测试加载 auth-service 配置，断言 `cloudclinic.jwt` / `cloudclinic.service-token` 属性能绑定并创建对应 Provider；用反射或上下文测试断言 `AuthServiceApplication` 的 `@EntityScan` 与 `@EnableJpaRepositories` 包含 auth 和 common 两侧包；对 `application.yml` 和 `V1_0_0__auth_schema.sql` 增加资源级契约测试，确认首次建库/Flyway schema 初始化所需配置和 SQL 片段存在。
