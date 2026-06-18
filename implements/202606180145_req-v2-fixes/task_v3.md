# 任务指令（v3）

## 动作
NEW

## 任务描述
修复 billing-service 公共收费账单患者入口的认证与本人校验边界，使账单列表、账单详情和支付操作不再依赖客户端传入的 `patientId` 或匿名访问。

预期实现范围：

- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java`
  - 接入 billing JWT 认证过滤器与 JSON authentication entry point。
  - 保持 `/api/internal/billing/**`、Swagger/Knife4j、WebJar 和 `/actuator/health` 为匿名或内部 token 路径。
  - 将其他 `/api/billing/**` 公共业务接口改为 authenticated。
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/`
  - 参考 registration/outpatient 等服务，新增 billing 专用 `BillingJwtAuthenticationFilter`、`BillingAuthenticationToken` 和 `JsonAuthenticationEntryPoint`（如已有等价类型则复用或补齐）。
  - filter 使用 `JwtTokenProvider` 解析 Bearer token，构造 `CurrentUserInfo`，写入 `CurrentUserHolder` 与 Spring Security `SecurityContextHolder`。
  - 空 token 交给 Spring Security entry point 返回 `AUTH_REQUIRED`；空 Bearer、非法 token 返回 `AUTH_REQUIRED`；过期 token 返回 `TOKEN_EXPIRED`。
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java`
  - `GET /api/billing/charge-bills` 改为只从 `@CurrentUser CurrentUserInfo` 派生患者身份，不再接受或信任 query `patientId` 作为患者数据范围。
  - `GET /api/billing/charge-bills/{chargeBillId}` 和 `POST /api/billing/charge-bills/{chargeBillId}/pay` 接收 `@CurrentUser`，并把当前用户传入应用服务做账单归属校验。
- `backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java`
  - 新增或调整患者侧方法：列表使用当前 JWT 的 `patientId` 查询；详情和支付必须校验账单 `patientId` 等于当前 JWT 的 `patientId`。
  - 缺少 `patientId`、activeRole 不是 `PATIENT`，或账单不属于当前患者时返回 `FORBIDDEN`；账单不存在仍返回 `NOT_FOUND`。
  - 保留内部 `createChargeBill` 和现有退款/发票/日结业务方法的领域行为，本轮不扩大到收费员/管理员授权。
- 测试
  - 补充 billing 安全配置或 MVC 测试：未登录访问公共账单接口返回 `AUTH_REQUIRED`；患者 A 查询/支付患者 B 账单返回 `FORBIDDEN`；患者本人列表/详情/支付可通过并调用应用服务正确方法。
  - 补充或调整 `BillingApplicationServiceTest`：当前患者只能读取/支付本人账单，跨患者支付被拒绝且不得创建 payment/outbox。

## 选择理由
R1 和 R2 审查均把 billing 公共 REST 接口未鉴权列为严重问题。该接口涉及收费单、支付、退款、发票和日结等资金事实源；当前 `.anyRequest().permitAll()` 与 `list(@RequestParam Long patientId)` 组合会让任意请求枚举患者账单，且详情/支付不校验账单归属。

前两轮已经修复患者兼容登录经网关可达，以及 api-gateway 正式验证被 Maven 依赖收敛阻断的问题。当前最合适的下一步是在收费服务建立真实 JWT 边界，并先收敛到账单列表、详情和支付三个患者核心入口。退款审批、发票、日结和收费员/管理员角色授权同属 billing 安全整改，但范围更大，应后续独立拆分。

## 任务上下文
需求要求 billing-service 外部 REST 接口必须从匿名或参数驱动访问改为已认证访问：患者只能查询或操作本人账单、费用和取药相关信息；收费员和管理员才能处理退款审批、发票、日结等工作台动作。前端请求参数只能表达用户动作，不能成为服务端状态事实。

本轮任务只处理患者侧账单读写最小闭环：

- 账单列表的数据范围来自 JWT `CurrentUserInfo.patientId`。
- 账单详情与支付在服务端读取 `ChargeBill.patientId` 后校验归属。
- 客户端传入的 `patientId` 不得决定患者数据范围。
- 未登录、非患者身份或跨患者账单访问必须明确失败，不得静默成功。

本轮不要求：

- 实现收费员/管理员退款审批、发票、日结的完整角色权限。
- 改造支付幂等、重复支付语义或支付事件投递闭环。
- 改造网关旧 token 版本校验。
- 改造前端 billing API 调用。

## 已有代码上下文
`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java` 当前只注册 `CurrentUserHolderCleanupFilter`，并对除文档、健康检查和 `/api/internal/billing/**` 外的所有请求继续 `.anyRequest().permitAll()`，没有 JWT filter 和 JSON authentication entry point。

`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java` 当前：

- `GET /api/billing/charge-bills` 使用 `@RequestParam Long patientId` 调用 `billingApplicationService.listByPatient(patientId)`。
- `GET /api/billing/charge-bills/{chargeBillId}` 直接调用 `billingApplicationService.get(chargeBillId)`。
- `POST /api/billing/charge-bills/{chargeBillId}/pay` 直接调用 `billingApplicationService.pay(chargeBillId, request)`。
- 以上入口均没有 `@CurrentUser CurrentUserInfo`。

`backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java` 当前：

- `listByPatient(Long patientId)` 直接按入参查询 `ChargeBillRepository.findByPatientIdOrderByCreatedAtDesc(patientId)`。
- `get(Long chargeBillId)` 只按 ID 查询账单并返回 DTO。
- `pay(Long chargeBillId, PayChargeBillRequest request)` 只校验账单状态，随后创建 `PaymentRecord`、更新 `ChargeBill` 为 `PAID` 并发布 `PaymentSucceededEvent` outbox，没有校验当前患者归属。

`backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserInfo.java` 已包含 `accountId`、`activeRole`、`roles`、`patientId`、`staffId`、`departmentId`、`profileId`、`tenant`、`permissionsVersion` 和 `tokenVersion`。`@CurrentUser` 与 `CurrentUserArgumentResolver` 已存在，但各业务服务通常通过各自 JWT filter 提前建立 Spring Security 上下文。

可参考实现：

- `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/config/RegistrationSecurityConfig.java`
- `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/security/RegistrationJwtAuthenticationFilter.java`
- `backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/config/OutpatientSecurityConfig.java`
- `backend-services/outpatient-service/src/main/java/com/neusoft/cloudclinic/outpatient/security/OutpatientJwtAuthenticationFilter.java`
- `backend-services/patient-service/src/main/java/com/neusoft/cloudclinic/patient/security/PatientAuthenticationToken.java`

相关错误码在 `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/api/ErrorCode.java` 中已有：`AUTH_REQUIRED`、`TOKEN_EXPIRED`、`FORBIDDEN`、`NOT_FOUND`、`STATE_CONFLICT`。
