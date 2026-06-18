# R1: 全量树差异审查（9a5b927..65b8784）

审查时间：2026-06-18

### 审查范围

- `docs/2_design.md`
- `backend-services/**`
- `frontend/**`
- `scripts/p0_acceptance.sh`
- `docker-compose.yml`
- `medicalhealth/**` 删除

### 发现

#### [严重] 收费与通知服务外部接口未做认证授权，且用请求参数选择他人数据

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java:20`
- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java:39`
- **位置**：`backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/config/NotificationSecurityConfig.java:20`
- **位置**：`backend-services/notification-service/src/main/java/com/neusoft/cloudclinic/notification/controller/NotificationController.java:27`
- **描述**：`billing-service` 和 `notification-service` 的 `anyRequest().permitAll()` 使外部业务接口无需 JWT 即可访问；收费列表直接接受 `patientId`，通知列表/补拉/已读直接接受 `accountId`。这违反 `docs/2_design.md` 中“前端只访问 api-gateway、各业务服务仍必须方法级授权、患者只能访问本人数据”的约束。实际影响是任意调用者可查询或操作他人收费单、退款、发票、通知已读状态。
- **建议**：恢复 JWT 过滤器和 `anyRequest().authenticated()`；外部接口从 `CurrentUserInfo` 派生 `patientId/accountId/role`，禁止从请求参数决定数据主体；仅 `/api/internal/**` 保持 controller 内 service token scope 校验，且不要经公网网关暴露。

#### [严重] 前端在服务不可用时自动返回 mock 登录和全角色权限，绕过真实认证事实

- **位置**：`frontend/src/api/client.ts:20`
- **位置**：`frontend/src/api/modules.ts:5`
- **位置**：`frontend/src/stores/auth.ts:13`
- **描述**：`request()` 对 5xx 或网络错误直接调用 fallback；登录、`auth/me`、角色切换都会 fallback 到 `mockLogin()`，而 `authStore.restore()` 在本地 token 存在时恢复所有角色。`docs/2_design.md` 明确要求 `authStore` 只能根据 `login/refresh/me/permissions` 恢复登录态、刷新 token、切换角色和清理会话，不能从本地缓存推断权限事实。当前实现会在后端异常或网关不可达时让前端进入“已登录、全角色”的演示状态，掩盖真实鉴权失败。
- **建议**：把 mock fallback 限制在显式 `VITE_MOCK_MODE=true` 或独立 demo build；生产/验收模式下网络错误和 5xx 必须向上抛出；`restore()` 应调用 `GET /api/auth/me` 和权限接口重建状态，不能默认全角色。

#### [严重] 挂号收费单创建失败后没有设计要求的后台补偿重试路径

- **位置**：`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/application/RegistrationApplicationService.java:66`
- **位置**：`backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/infrastructure/billing/BillingServiceClient.java:31`
- **描述**：挂号创建先置为 `WAIT_PAY_BILL_PENDING`，同步调用 billing 失败时只返回 `CreateChargeBillResult(null, "BILL_PENDING", false)`；全仓检索未发现针对 `WAIT_PAY_BILL_PENDING/BILL_PENDING` 的补偿任务、重试 API 或运维闭合路径。设计文档要求 billing 创建失败时挂号保持待补偿状态、支付入口禁用，并由后台补偿任务按同一同步命令和同一幂等键重试。当前失败后用户挂号会长期卡住，无法进入支付和候诊。
- **建议**：增加 registration 侧补偿任务或运维重试接口，按 `registration:{id}` 幂等键重试 `billing-service` 创建收费单；成功后更新 `chargeBillId/status` 并保留可观测错误原因与重试次数。

#### [一般] 服务端没有按接口契约执行 Idempotency-Key

- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java:49`
- **位置**：`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java:82`
- **位置**：`backend-services/pharmacy-service/src/main/java/com/neusoft/cloudclinic/pharmacy/application/PharmacyApplicationService.java:83`
- **描述**：设计要求创建、支付、退款、确认发药、通知投递、AI 调用等接口都要求 `Idempotency-Key`，重复请求返回原结果。当前外部支付/退款/发药接口没有接收或查询幂等记录；重复支付已支付账单会走 `STATE_CONFLICT`，不是返回原支付结果。前端虽然会随机加 header，但服务端不使用它，无法防止客户端重试、网关重放或网络超时后的重复副作用。
- **建议**：在 controller 层强制读取 `Idempotency-Key`，在 application service 以业务对象、动作类型和幂等号写 `idempotency_record`；重复请求返回已持久化结果。

#### [一般] P0 验收脚本未断言设计要求的事件/Outbox/Inbox/权限变更，且网关不可达时自动生成 mock 材料并成功退出

- **位置**：`scripts/p0_acceptance.sh:142`
- **位置**：`scripts/p0_acceptance.sh:382`
- **描述**：`MODE=auto` 且网关不可达时会执行 `run_mock` 并 `exit 0`；live 流程主要断言 HTTP `SUCCESS` 和若干 id 是否存在，没有检查 `RegistrationCreatedEvent`、`PaymentSucceededEvent`、`PrescriptionPaidEvent`、`CaseArchivedEvent`、`PermissionChangedEvent`、Outbox/Inbox 状态、通知来源 XOR 等 `docs/2_design.md` P0 必测项。这会让脚本产物不能证明设计要求的 P0 链路真的通过。
- **建议**：区分 `mock material` 和 `acceptance pass` 的退出码；P0 live 模式必须查询 ops/outbox/inbox 或服务内事件表，断言必测事件、权限版本变化、通知来源契约和死信状态。

#### [一般] 编译产物和测试报告被纳入版本控制

- **位置**：`.gitignore:1`
- **位置**：`backend-services/api-gateway/target/classes/application.yml:1`
- **描述**：当前树中有 668 个 `backend-services/**/target/**` 文件被 git 跟踪，包括 `.class`、surefire 报告、maven-status 和 dump 文件；`.gitignore` 也没有忽略 `target/`。这会造成提交巨大、diff 噪声极高，并且把本地构建产物和环境相关测试输出混入源码审查。
- **建议**：从索引移除所有 `target/` 产物并在 `.gitignore` 增加 `target/`、`**/target/`、前端 `dist/` 等规则；保留源码、迁移脚本和必要的可复现配置。

### 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 3 |
| 一般 | 3 |
| 轻微 | 0 |

### 总评

删除旧 `medicalhealth/` 并恢复独立 `backend-services`、`api-gateway`、前端根目录的方向符合 `docs/2_design.md` 的微服务主架构要求。但当前实现仍有安全授权、真实认证恢复、挂号账单补偿、服务端幂等、P0 验收断言和仓库产物管理方面的阻断问题。建议先修复严重项，再进行 R2 针对性复审。
