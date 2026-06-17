# 设计审查报告（v7 r3）

## 审查结果
REJECTED

## 发现

- **[一般]** — `PatientProfile` 的版本字段设计与现有 `BaseEntity` 冲突。设计要求 `PatientProfile extends BaseEntity`，同时声明 `@Version private Long profileVersion` 用于资料版本并发控制；但现有 `common-lib` 的 `BaseEntity` 已经定义了 `@Version @Column(name = "version") private Long version`。JPA 实体层级中不能有两个 version 属性，后续按该设计实现会在启动或实体元模型构建阶段失败，且 `profile_version` 业务字段与公共 `version` 乐观锁字段的职责也没有拆清。

- **[一般]** — 错误码契约引用了当前代码库不存在的枚举值。设计在错误处理和服务契约中多处要求抛 `ErrorCode.CONFLICT`、`ErrorCode.BAD_REQUEST`，但现有 `common-lib-core` 的 `ErrorCode` 只有 `STATE_CONFLICT`、`VALIDATION_FAILED` 等枚举，没有 `CONFLICT` 或 `BAD_REQUEST`。后续实现若严格按设计编码会编译失败；若临时替换错误码，则会偏离审查后的设计契约。

## 修改要求（仅 REJECTED 时）

- 对 `PatientProfile` 版本字段：明确只使用 `BaseEntity.version` 作为 JPA 乐观锁，还是将 `profileVersion` 改为普通业务字段且不加 `@Version`。若需要对外暴露资料版本，可规定 DTO 的 `profileVersion` 映射自 `BaseEntity.version`，或保留独立 `profile_version` 但用应用层规则维护，不能与继承来的 `@Version` 并存。

- 对错误码契约：将设计中的 `ErrorCode.CONFLICT`、`ErrorCode.BAD_REQUEST` 修正为当前代码库真实存在且语义匹配的枚举，例如重复/状态冲突使用 `STATE_CONFLICT`，参数校验或语义错误使用 `VALIDATION_FAILED`；或将本轮范围显式扩展为先在 `common-lib-core` 增加这些错误码并覆盖相应测试。
