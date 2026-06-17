# 设计审查报告（v6 r1）

## 审查结果
REJECTED

## 发现
- **[严重]** 设计没有明确让 `catalog-service` 扫描 `common-lib` 的公共实体和 Repository。
  `outbox_event`、`outbox_delivery`、`inbox_event`、`idempotency_record`、`operation_audit` 都来自 `common-lib`，但当前设计只规划了 `CatalogServiceApplication` 和 catalog 自身包路径，没有给出 `@EntityScan` / `@EnableJpaRepositories` 覆盖 `com.neusoft.cloudclinic.common.domain` 与 `com.neusoft.cloudclinic.common.repository` 的方案。这样一来，公共表虽然会被建出来，但对应 JPA 实体和仓库在 catalog 服务里不可用，直接影响审计、幂等和 outbox/inbox 基础能力落地。
- **[严重]** `reserve-preview` 的对外形态与任务要求的内部服务协作不一致。
  任务要求该接口作为后续 `registration-service` 的排班快照和可用性校验入口，允许“等价内部校验接口”；但设计把它放在 `/api/catalog/schedules/{id}/reserve-preview`，并且 `CatalogSecurityConfig` 只把 `/api/internal/catalog/**` 设计成 service token 入口。按当前设计，registration-service 通过 service token 调用时会被 `/api/catalog/**` 的用户 JWT 规则拦住，无法满足后续服务间调用。

## 修改要求
- 补充 `catalog-service` 的实体与 Repository 扫描边界，明确如何加载 `common-lib` 的公共 JPA 实体和仓库，确保 outbox/inbox/idempotency/audit 在该服务内可用。
- 将 `reserve-preview` 改为明确的内部 service-token 入口，或补充等价的内部校验路径和安全规则，保证 registration-service 能按任务要求调用。
