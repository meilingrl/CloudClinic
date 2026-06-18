# R5: 前端工作台、API client、验收脚本、Docker/部署文档、数据库迁移、测试策略、仓库结构与生成物治理

审查时间：2026-06-18 01:17:21 UTC

### 审查范围

- `frontend/**`
- `scripts/**`
- `docker-compose.yml`
- `docs/4_deployment.md`
- `docs/5_database_design.md`
- `docs/6_api_service_inventory.md`
- `docs/7_defense_materials.md`
- `docs/8_exception_scenarios.md`
- `backend-services/**/src/main/resources/db/migration/**`
- `backend-services/**/src/test/**`
- `backend-services/pom.xml`
- `.gitignore`
- 已跟踪的 `backend-services/**/target/**` 产物

### 发现

#### [严重] 前端 API 层在后端 5xx 或网络失败时静默返回本地 mock，真实接口失败会被工作台当作成功

- **位置**：`frontend/src/api/client.ts:20`
- **描述**：`request` 要求每个调用传入 `fallback`，并在无响应或 HTTP 5xx 时直接 `return fallback()`；`workspace.run` 又在调用后无条件把本地行状态改为动作名。结果是支付、医嘱确认、AI 流式创建、通知补拉等真实接口失败时，前端仍可展示成功路径或 mock 数据。这与 `docs/2_design.md` 中“前端只访问 api-gateway”、验收需真实断言状态/事件的要求冲突，也会掩盖后端 5xx、网关不可用、Outbox 消费缺失等关键故障。
- **建议**：将 mock fallback 改为显式 demo/mock 模式开关，默认 live/build 环境必须抛出错误并由 UI 展示失败；工作台动作状态应以后端响应中的业务状态为准，不能在请求返回后自行推进。

#### [严重] 验收脚本默认 `auto` 在网关不可用时生成 mock 材料并以 0 退出，CI/交付可能误判为通过

- **位置**：`scripts/p0_acceptance.sh:382`，`scripts/full_flow_acceptance.sh:70`
- **描述**：`p0_acceptance.sh` 默认 `MODE=auto`，当 `/actuator/health` 返回 `000` 时执行 `run_mock` 后 `exit 0`；`full_flow_acceptance.sh` 同样在默认 `auto` 下切到 `MODE=mock` 并 `exit 0`。这会让没有启动网关或后端服务的环境也产出成功退出码。虽然日志写了 `MOCK_MATERIAL_GENERATED`，但自动化只看退出码时会把离线材料误认为真实 P0/full-flow 通过。
- **建议**：默认模式改为 strict live，或在 `auto` 降级 mock 时返回非 0/专用退出码；CI、验收命令和文档应固定使用 `MODE=live STRICT_LIVE=1`，mock 只允许作为演示材料生成。

#### [一般] authStore 从 localStorage 和硬编码列表推断全部角色，未按 auth/me 与 permissions 恢复认证事实

- **位置**：`frontend/src/stores/auth.ts:13`
- **描述**：`restore` 只要本地存在 token/role 就构造 profile，并把 `roles` 设为全角色列表；getter 在无 profile 时也默认返回全角色。设计要求 `authStore` 只能依据 `login/refresh/me/permissions/switch-role` 恢复登录态、权限和角色，不能从本地缓存推断权限事实。当前实现会让前端角色切换 UI 展示所有角色，且不会校验 `permissionsVersion`、`tokenVersion` 或 token 是否过期。
- **建议**：恢复时调用 `GET /api/auth/me` 和 `GET /api/auth/permissions`，失败则清理会话；角色列表、activeRole、权限版本必须来自 auth-service 响应；切换角色前校验目标角色属于服务端返回的 roles。

#### [一般] API client 未按 auth/patient/compat 分层，患者兼容入口和正式认证状态混在同一个 authApi 中

- **位置**：`frontend/src/api/modules.ts:5`
- **描述**：`authApi.login` 根据 role 在 `/api/patient/login` 和 `/api/auth/login` 之间切换，缺少设计要求的 `patientApi.loginCompat/info/profile`、`authApi.refresh/me/permissions` 分层；`authApi.me` 还使用 `LoginResponse` 并 fallback 到医生 mock。这样会把“当前账号权限”和“当前患者业务资料”混在同一 store mutation 中，也无法验证 `/api/patient/info` 与 `/api/auth/me` 的同构关系和权限版本。
- **建议**：拆分 `authApi.login/refresh/me/permissions/switchRole` 与 `patientApi.loginCompat/info/profile/preConsultation...`；患者兼容登录响应只进入认证会话，患者资料摘要通过 `patientApi.info/profile` 单独写入患者 store。

#### [一般] 前端 WebSocket/SSE 契约未完整使用网关 base URL，也没有实现状态/最终结果补拉

- **位置**：`frontend/src/stores/notifications.ts:29`，`frontend/src/composables/useAiStream.ts:20`
- **描述**：通知 WebSocket 用 `window.location.host` 拼 `/ws/notifications`，AI SSE 直接使用后端返回的相对 `sseUrl` 创建 `EventSource`，均未统一经过 `VITE_API_BASE_URL` 解析；当前 Vite dev proxy 可掩盖该问题，但前后端分离部署到不同源时会连到前端静态站点而非 api-gateway。AI 流式只处理 `message/error`，未按设计消费 `streamStatusUrl/finalResultUrl`、完成状态、取消后补拉或最终结果写回契约。
- **建议**：封装 gateway URL 解析器，REST/SSE/WebSocket 都基于同一 `VITE_API_BASE_URL` 或明确的网关 origin；AI stream DTO 补齐 `streamStatusUrl/finalResultUrl`，实现 completed/error/cancelled 状态处理和最终结果补拉。

#### [一般] live P0 脚本没有真实绑定验证事件、权限、通知、归档状态，部分步骤只取列表第一条或仅做探测

- **位置**：`scripts/p0_acceptance.sh:279`，`scripts/p0_acceptance.sh:334`，`scripts/p0_acceptance.sh:359`，`scripts/p0_acceptance.sh:363`
- **描述**：医技、处置、药房步骤从任务列表取第一条 ID，没有校验它们由本轮 `PaymentSucceededEvent`、`MedicalOrderConfirmedEvent` 或 `PrescriptionPaidEvent` 生成；归档请求直接提交客户端 checklist 布尔值，未先断言服务端 completeness check 的 blocking 项；通知只调用 pull，WebSocket 仅在 mock 文本中记录；SSE 只记录 HTTP 探测，不断言事件片段、完成状态或最终结果。脚本也长期使用 `doctor_token` 执行医技/处置/药房步骤，未覆盖角色权限隔离。
- **建议**：每步保存并断言本轮业务 ID、事件名、状态机状态和角色权限；任务查询按 `visitCaseId/orderId/prescriptionId/paymentRecordId` 过滤；归档前调用服务端 completeness check 并校验 blocking 清空；WebSocket/SSE 应消费实际消息或至少断言通知记录、游标推进、stream final 状态。

#### [一般] exception 脚本只写“expected”文本，没有执行关键异常断言

- **位置**：`scripts/exception_scenarios.sh:27`
- **描述**：脚本实际只 curl 了未授权、缺失 AI stream session 和健康检查三个状态，其余幂等支付、归档 blocking、通知断线补拉、AI 降级/RAG miss 都只是写入 expected 文案，没有重复请求、状态读取或失败条件判断。`docs/8_exception_scenarios.md` 将该脚本作为异常场景证据生成命令，会导致异常治理材料缺少可复现断言。
- **建议**：为每个异常场景执行真实 API 序列并断言 HTTP 状态、错误码、业务状态、事件/通知记录和幂等结果；未能执行的场景应标记为 `NOT_EXECUTED` 并返回非 0 或单独的材料状态。

#### [一般] ops-service 没有独立持久化 schema/迁移，无法落地设计要求的运维查询、重放、跳过审计

- **位置**：`docs/5_database_design.md:5`，`backend-services/ops-service/src/main/resources/application.yml:4`，`docker-compose.yml:155`
- **描述**：数据库设计列出了 13 个业务/支撑 schema，但没有 `his_ops`；`ops-service` 配置没有 datasource/Flyway 迁移，Compose 也没有给它配置 `SPRING_DATASOURCE_URL`。而设计要求 ops-service 保存运维查询审计、重放审计和服务可用性快照。当前只能聚合访问目标服务，无法持久化 replay/skip 操作审计，验收也无法证明运维动作可追溯。
- **建议**：为 ops-service 增加独立 schema、Flyway 迁移和 datasource 配置，至少包含 ops 查询审计、重放/跳过审计、目标服务健康快照；Compose 和数据库设计文档同步补齐 `his_ops`。

#### [一般] Docker 部署仍依赖挂载源码和 Maven 在线运行，不是可独立发布的服务制品

- **位置**：`docker-compose.yml:27`
- **描述**：所有后端服务复用 `maven:3.9.9-eclipse-temurin-21`，挂载整个仓库到 `/workspace`，启动命令为 `mvn -pl <service> -am spring-boot:run -DskipTests`。这适合本地联调，但部署单元不是独立镜像/JAR 制品，启动依赖源码树、Maven 缓存和父工程构建，不能证明每个微服务可独立构建、发布、回滚。
- **建议**：为每个服务提供 Dockerfile 或统一多阶段构建模板，产出只包含对应服务 JAR 的运行镜像；Compose 使用服务镜像和版本标签启动，源码挂载仅保留在 dev override 文件中。

#### [一般] .gitignore 未覆盖常见生成物，且已有大量 target 产物被版本控制跟踪

- **位置**：`.gitignore:1`
- **描述**：`.gitignore` 只有 `opencode.json`、`opencode2.json`，未忽略 `target/`、`dist/`、`node_modules/`、`deliverables/`、日志和 IDE 文件。当前 `git ls-files` 仍显示 672 个 `backend-services/**/target/**` 文件被跟踪，测试运行后 surefire 报告和 class 文件会直接污染工作树，且生成物可能与源码不一致。
- **建议**：补齐生成物忽略规则，并从索引中移除已跟踪的 `target/` 产物；验收产物如需保留，应落到明确的 deliverables 目录并按交付策略单独管理。

#### [一般] 前端没有测试脚本或关键契约测试，无法覆盖 API client、鉴权恢复、SSE/WebSocket 退化路径

- **位置**：`frontend/package.json:6`
- **描述**：前端 package scripts 只有 `dev/build/preview`，没有单元测试、组件测试或契约测试。R5 重点的 API client 分层、mock fallback、auth restore、AI stream、notification reconnect 都缺少自动化保护，当前只能通过 `npm run build` 发现类型错误，无法防止业务契约回退。
- **建议**：增加 Vitest/组件测试或轻量 contract tests，覆盖 request 错误处理、auth restore/me/permissions、patient compat client、AI stream 状态机、WebSocket 断线补拉；CI 至少执行 `npm run build` 和新增测试脚本。

### 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 2 |
| 一般 | 8 |
| 轻微 | 0 |

### 总评

R5 切片已经具备前端工作台雏形、网关路径、部署说明和多数服务的独立 schema/Outbox/Inbox/幂等迁移，但当前最主要风险是“演示可用”与“验收可信”混在一起：前端和脚本都会默认降级到 mock，且 mock 路径可能以成功状态呈现。部署和仓库治理也偏本地联调形态，ops-service 持久化审计缺口、源码挂载式 Compose、已跟踪 target 产物都会影响独立部署和可复现验收。建议优先切断默认 mock 成功路径、补强 live 验收断言，再处理 API client 分层、ops schema 和生成物治理。
