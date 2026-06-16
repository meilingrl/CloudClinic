# 计划审查报告（v1 r1）

## 审查结果
REJECTED

## 发现

- **[严重]** 计划仅包含 R1 一个任务（Maven父工程 + common-lib），但需求要求实现 15个微服务 + 1网关 + 1前端 的完整平台。plan.md 只列出了 R1 一条任务拆分，缺少后续 R2~RN 的任务规划。任务文件 task_v1.md 虽然对 R1 的细节描述充分，但整个计划文件 plan.md 没有展示完整的任务序列和阶段里程碑映射。对于如此大规模项目，Planner 至少应在首轮计划中给出覆盖全部4个实施阶段的任务序列骨架（即使后续任务细节可逐轮细化），否则执行方无法判断整体路线是否合理、依赖关系是否正确、阶段交付是否可达。当前计划等同于"只规划了第一步"，无法支撑审议框架对"计划是否合理覆盖需求"的判断。

- **[严重]** R1 任务粒度过大。task_v1.md 要求在单次任务中同时完成 Maven 父工程 POM 配置、common-lib 模块全部公共组件（涵盖 api/exception/security/event/domain/config 共 6 个包、20+ 个 Java 类），且多个组件之间存在依赖关系（如 GlobalExceptionHandler 依赖 BusinessException 和 ErrorCode，CurrentUserArgumentResolver 依赖 CurrentUserHolder 和 JwtTokenProvider）。一次性产出 20+ 个相互关联的 Java 类，出错率和返工风险极高，且无法分阶段验证。建议将 R1 拆分为至少 2-3 个子任务：(a) 父 POM + common-lib 骨架 + api/exception 包；(b) security 包（JwtTokenProvider、ServiceTokenProvider 等）；(c) event/domain/config 包（EventEnvelope、BaseEntity、Outbox/Inbox 等）。

- **[一般]** task_v1.md 的 ErrorCode 枚举缺少 `CAPABILITY_NOT_READY` 错误码。技术方案 `3_technical_design.md` 第 17 节明确要求"未进入当前阶段的业务接口可返回 CAPABILITY_NOT_READY"，但 task_v1.md 列出的 ErrorCode 中没有此项。R1 作为公共组件基础任务，错误码遗漏会导致后续服务实现时无法使用统一错误码返回该状态。

- **[一般]** task_v1.md 的 common-lib 依赖列表中包含了 `spring-boot-starter-data-jpa`，但 common-lib 的 domain 包中 `BaseEntity`、`OutboxEvent`、`InboxEvent` 等实体确实需要 JPA 注解。然而技术方案明确要求 api-gateway 使用 WebFlux 而非 Spring MVC，且 api-gateway 不应依赖 JPA。如果 api-gateway 也依赖 common-lib，则引入 JPA starter 会导致不必要的依赖冲突。计划未说明 common-lib 是否被 api-gateway 引用，以及如何处理 api-gateway 不需要 JPA 的问题。建议：(1) 明确 common-lib 中 JPA 相关类放入可选子模块或通过 provided scope 处理；(2) 或在任务中明确 api-gateway 不依赖 common-lib 的 JPA 部分。

- **[一般]** task_v1.md 列出的 common-lib 组件中包含 `CorsConfig`，但技术方案要求 CORS 配置统一由 api-gateway WebFlux 处理（`3_technical_design.md` 第 5.1 节）。业务服务不需要单独配置 CORS。将 CorsConfig 放入 common-lib 会导致所有业务服务默认启用 CORS，与网关统一 CORS 策略冲突。CorsConfig 应仅存在于 api-gateway，或 common-lib 中的 CorsConfig 应标记为可选/条件装配。

- **[轻微]** task_v1.md 列出 `JacksonConfig` 但未说明具体配置项。技术方案要求"Java 时间格式、空值处理等"，建议明确至少包含：`LocalDateTime`/`LocalDate` 序列化格式、空值序列化策略（如 `NON_NULL` 或 `ALWAYS`）、以及 `JavaTimeModule` 注册，避免后续各服务 Jackson 行为不一致。

## 修改要求（REJECTED 时）

1. **计划完整性**：plan.md 必须补充覆盖全部 4 个实施阶段的任务序列骨架（至少到 R-N 级别），明确每个任务的依赖关系和阶段归属。R1 可以详细，后续任务可以只列出主题和预期产出，但必须能看出整体路线是否覆盖需求文档中的 11 个核心任务、7 种业务角色和全部 AI 场景。

2. **R1 粒度拆分**：将当前 R1 拆分为至少 2-3 个子任务，按组件依赖关系分批交付，每批可独立编译验证。

3. **补充 CAPABILITY_NOT_READY 错误码**：在 ErrorCode 枚举中添加 `CAPABILITY_NOT_READY`，对应 HttpStatus 503 或 501。

4. **处理 common-lib JPA 依赖与 api-gateway 冲突**：明确 api-gateway 是否依赖 common-lib；若依赖，说明如何隔离 JPA 依赖；若不依赖，说明 api-gateway 复用哪些公共组件的方式。

5. **移除或条件化 CorsConfig**：CorsConfig 不应默认放入 common-lib，应移至 api-gateway 或改为条件装配（如 `@ConditionalOnProperty`）。
