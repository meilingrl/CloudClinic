# 任务指令（v6）

## 动作
NEW

## 任务描述
创建 `backend-services/catalog-service/` Maven 子模块（服务名 `catalog-service`，端口 8102），实现基础资料与排班第一阶段能力：

1. 父工程 `backend-services/pom.xml` 增加 `<module>catalog-service</module>`。
2. 服务依赖 `common-lib-core`、`common-lib`、Spring MVC、Spring Data JPA、Flyway、Validation、Actuator、Knife4j/OpenAPI、MySQL driver、测试依赖；不得使用 WebFlux Gateway 依赖。
3. 创建 `CatalogServiceApplication`、`application.yml`、Knife4j/OpenAPI 配置、基础安全配置或过滤器，支持 JWT 当前用户解析和 service token audience/scope 校验。
4. 使用独立 schema `his_catalog`，Flyway 文件：
   - `V1_0_0__catalog_schema.sql`
   - `V1_1_0__catalog_seed_demo.sql`
5. 业务表至少覆盖：
   - department：科室，支持启停、排序、描述、适用分诊关键字
   - staff_profile：员工档案，包含员工号、姓名、角色/岗位、科室、职称、手机号、状态、auth accountId 绑定字段
   - doctor_profile：医生扩展档案，包含擅长、简介、挂号费、接诊能力、是否可挂号
   - doctor_schedule：正式排班，包含医生、科室、日期、时段、号源总数、剩余号源、状态、版本；对医生+科室+日期+时段建立唯一约束
   - medicine_catalog：药品目录，包含通用名、商品名、规格、剂型、单位、价格、库存单位、状态
   - medical_item：检查/检验/处置项目统一目录或分表，必须能区分 `EXAMINATION`、`LAB_TEST`、`TREATMENT`，包含名称、编码、价格、执行科室、样本要求/检查部位/处置说明、状态
   - prescription_template 与 template_item：处方模板及药品明细，支持公共、科室、医生个人范围
   - 公共表：`outbox_event`、`outbox_delivery`、`inbox_event`、`idempotency_record`、`operation_audit`，结构与 common-lib 实体兼容
6. 对外 API 至少覆盖：
   - `GET /api/catalog/departments`
   - `POST /api/catalog/departments`
   - `PUT /api/catalog/departments/{id}`
   - `GET /api/catalog/doctors`
   - `GET /api/catalog/doctors/{id}`
   - 兼容入口 `GET /api/doctor/list`
   - 兼容入口 `GET /api/doctor/detail`
   - `GET /api/catalog/schedules/available`：按科室、医生、日期范围查询可挂号排班及剩余号源快照
   - `POST /api/catalog/schedules`
   - `PUT /api/catalog/schedules/{id}`
   - `POST /api/catalog/schedules/{id}/reserve-preview` 或等价内部校验接口：为后续 registration-service 提供排班快照和可用性校验，不在本轮直接扣减挂号事实
   - `GET /api/catalog/medicines`
   - `GET /api/catalog/medical-items`
   - `GET /api/catalog/prescription-templates`
   - `GET /api/catalog/prescription-templates/{id}`
   - 员工维护：创建/更新/停用 staff/doctor，并支持绑定 auth accountId
7. 内部协作：
   - 创建 auth-service 内部客户端，base-url 由 `services.auth.base-url` 配置，默认 `http://auth-service:8101`
   - 员工或医生绑定账号时，使用 `ServiceTokenProvider` 签发面向 `auth-service` 的 service token 调用 `PUT /api/internal/auth/accounts/{accountId}/roles`，scope 为 `auth.account.bind`
   - 员工停用时调用 `POST /api/internal/auth/accounts/{accountId}/disable`，scope 为 `auth.account.disable`
   - 请求体与已存在的 `BindAccountRolesRequest` / `DisableAccountRequest` 字段兼容：roles、defaultRole、staffId、departmentId、profileId、tenant、reason
8. 种子数据必须可支撑后续 P0 最短路径：
   - 至少 3 个科室
   - 至少 2 名可挂号医生，绑定演示 accountId 或预留 accountId 字段
   - 未来 7 天至少若干可挂号排班，含剩余号源
   - 至少 3 个药品、1 个检查项目、1 个检验项目、1 个处置项目、1 个公共处方模板
9. 未进入本轮的 AI 排班完整应用能力可返回统一错误 `CAPABILITY_NOT_READY` 或只提供空草案入口，但不得破坏最终 `/api/catalog/schedule-suggestions` 可扩展路径。
10. 补齐单元/集成测试：schema/seed 校验、Repository、Service、Controller、兼容 doctor API、auth-service client/service-token、Knife4j/OpenAPI、health、依赖隔离和 Maven 模块构建。

## 选择理由
`catalog-service` 是后续 `patient-service` 分诊推荐、`registration-service` 挂号排班校验、`outpatient-service` 医嘱项目快照、`prescription-service` 药品与模板、`medical-tech-service`/`treatment-service` 执行目录、以及第三阶段 AI 排班的主数据事实源。上一轮已完成 `api-gateway` 到 `/api/catalog/**` 与 `/api/doctor/**` 的路由、统一 CORS、JWT 初校验和文档聚合；R4 已完成 `auth-service` 的内部账号绑定/停用入口。本轮实现 catalog 可以为后续主链路服务提供稳定数据边界。

## 任务上下文
- 完整需求要求 15 个后端服务独立启动、独立 schema、health、Knife4j、service token、Outbox/Inbox 基础表。
- `catalog-service` 数据所有权：科室、员工/医生档案、排班、药品、检查/检验/处置项目、处方模板、AI 排班草案和正式排班事实。
- 第一阶段必须可运行 API 包含目录医生和排班查询；最小验收要求 `catalog-service` 可查询可挂号排班、正式排班和基础资料快照。
- 种子数据加载顺序：auth-service 角色权限和演示账号基础之后，catalog-service 加载科室、员工、医生、药品、检查、检验、处置、处方模板、正式排班。
- 服务间禁止跨 schema join 或直接写其他服务表；跨服务只传 id、快照和事件 payload。
- 创建、确认、支付、退款、发药、归档、AI 调用、AI 流式会话、通知请求和排班应用接口必须要求 `Idempotency-Key`；本轮的创建/更新类管理接口应为后续幂等治理预留或直接落 `idempotency_record`。
- 排班应用以医生、科室、日期、时段建立唯一约束。号源扣减、排班应用等必须具备唯一约束或状态条件更新；本轮至少保证排班唯一性和可用性查询稳定。
- AI 排班完整能力属于第三阶段，但 `catalog-service` 是草案保存与应用事实源；本轮不要把 AI 排班事实放到 ai-service。

## 已有代码上下文
- 当前后端父工程已有模块：`common-lib-core`、`common-lib`、`auth-service`、`api-gateway`。
- `common-lib-core` 提供：
  - `Result`、`PageRequest`、`PageResult`、`ErrorCode`、`BusinessException`
  - `JwtTokenProvider`、`ServiceTokenProvider`、`SecurityConstants`
  - `CurrentUser`、`CurrentUserInfo`、`CurrentUserArgumentResolver`，在 MVC classpath 下通过条件自动配置生效
  - Jackson/OpenAPI 自动配置
- `common-lib` 提供：
  - JPA `BaseEntity`
  - Outbox/Inbox/OutboxDelivery/IdempotencyRecord/OperationAudit 实体与 Repository
  - `JpaAutoConfiguration`
  - `EventEnvelope<T>`
- `auth-service` 已实现内部接口：
  - `PUT /api/internal/auth/accounts/{accountId}/roles`
  - `POST /api/internal/auth/accounts/{accountId}/disable`
  - `PUT /api/internal/auth/roles/{roleCode}/permissions`
  - 内部接口通过 `ServiceTokenGuard.requireScope(...)` 校验 scope
- `BindAccountRolesRequest` 字段：`roles`、`defaultRole`、`patientId`、`staffId`、`departmentId`、`profileId`、`tenant`。
- `DisableAccountRequest` 字段：`reason`。
- `api-gateway` 已配置 `/api/catalog/**`、`/api/doctor/**` 路由到 `catalog-service:8102`，`/doc.html` 聚合文档分组也覆盖 catalog。
- 现有业务服务采用 Spring MVC + JPA + Flyway + MySQL + Knife4j 模式；网关是唯一 WebFlux 服务，catalog 不应引入 WebFlux。

## 修订说明（v6 r2）
| 审查意见 | 修改措施 |
|---------|---------|
| `plan.md` 中上一轮 `api-gateway` 的状态和轮次记录不一致，存在早期 `R5 NEW`、后续 `R6 PASSED` 与当前 `R6 NEW catalog-service` 重复混用。 | 已修正 `plan.md`：将 `api-gateway` 归属为 `R5 PASSED`，移除底部重复的 `R6 PASSED api-gateway` 与重复 `R6 NEW catalog-service` 记录，保留唯一当前 `R6 NEW catalog-service` 任务。 |
| 第一阶段里程碑声明包含 `VisitCase`，但原阶段映射写为 `R1-R10`，而 `VisitCase` 在 `R11 outpatient-service`，阶段边界不一致。 | 已调整 `plan.md`：将 `R11 outpatient-service` 明确为 `VisitCase基础 + 初诊 + 诊断`，其任务描述优先交付 `RegistrationPaidEvent -> VisitCase` 主索引与基础查询；阶段映射改为第一阶段 `R1-R11`、第二阶段 `R12-R17`，确保第一阶段覆盖 `VisitCase基础`。 |
