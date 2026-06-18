# 测试报告（v3）

## 概述
已根据 `detail_v3.md` 的行为契约和 `code_v3.md` 的实现说明，为 billing-service 公共账单患者入口认证与本人校验补充单元测试。测试聚焦公开行为，不依赖私有实现细节。

## 测试文件
| 文件路径 | 覆盖内容 |
|---------|----------|
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java` | 覆盖内部/文档/健康检查路径 bypass、缺失 Authorization 交给 Spring Security、`Authorization: Bearer`、空 Bearer、非法 JWT、过期 JWT、合法 JWT 写入 `CurrentUserHolder` 和 `SecurityContextHolder`；补强 JWT 到 `CurrentUserInfo` 的全字段映射与 `ROLE_` authority 断言。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfigTest.java` | 覆盖公共 billing API 未登录返回 `AUTH_REQUIRED`、合法 token 可到达端点、内部与健康检查放行、文档资源匿名放行且不解析 JWT、其他路径需要认证且无 Basic/form login；补强 filter chain 同时包含 `BillingJwtAuthenticationFilter` 与 `CurrentUserHolderCleanupFilter`，并断言 cleanup filter 位于 JWT filter 之前、合法 Bearer 请求结束后清理 `CurrentUserHolder` 与 `SecurityContextHolder`。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java` | 覆盖患者账单列表、详情、支付入口绑定 `@CurrentUser CurrentUserInfo` 并调用患者侧应用服务方法；列表不要求也不信任 query `patientId`。 |
| `backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java` | 覆盖患者本人列表/详情/支付、非患者角色且 patientId 非空、缺少 patientId、null currentUser、账单不存在、跨患者访问、跨患者支付无 payment/outbox/状态副作用、患者本人已支付账单 `STATE_CONFLICT`、内部 `pay(Long, PayChargeBillRequest)` 行为保持可用。 |

## 覆盖契约
1. `/api/billing/**` 公共业务入口默认需要认证，未登录返回 `AUTH_REQUIRED`。
2. `/api/internal/billing/**`、Swagger/Knife4j/WebJar 文档资源和 `/actuator/health` 不解析用户 JWT；文档资源在 Spring Security 配置层匿名可访问。
3. 合法用户 JWT 建立当前用户上下文和 Spring Security authentication。
4. `Authorization: Bearer`、空 Bearer、非法 JWT、过期 JWT 分别返回设计要求的错误码。
5. 患者账单列表只使用 JWT 中的 `patientId`，不使用客户端 query 参数。
6. 患者详情与支付先校验患者身份和 patientId，再校验账单归属。
7. 跨患者支付不得创建 `PaymentRecord`、不得发布 outbox、不得修改账单状态。
8. 患者本人支付沿用既有支付状态语义，非 `UNPAID` 账单返回 `STATE_CONFLICT`。
9. `CurrentUserHolderCleanupFilter` 包住 JWT filter 后续链路，合法 Bearer 请求处理中可读取当前用户上下文，请求结束后线程上下文被清理。

## 审查反馈处理
针对 `test_review_v3_r1.md` 已完成以下修订：

1. 在 `BillingSecurityConfigTest` 新增文档资源匿名访问用例，覆盖 `/swagger-ui.html`、`/v3/api-docs/billing-service`、`/doc.html`、`/webjars/swagger-ui/swagger-ui.css`、`/knife4j/doc.html`，并断言未调用 `jwtTokenProvider.parseClaims(...)`。
2. 在 `BillingSecurityConfigTest` 增强合法 Bearer 用例，请求处理中由测试端点确认 `CurrentUserHolder` 与 `SecurityContextHolder` 已建立，请求完成后断言二者已清空。
3. 在 `BillingSecurityConfigTest` 增强 filter chain 断言，确认 `CurrentUserHolderCleanupFilter` 位于 `BillingJwtAuthenticationFilter` 之前。

针对 `test_review_v3_r2.md` 已完成以下修订：

1. 在 `BillingJwtAuthenticationFilterTest` 新增 `bearerPrefixWithoutTokenReturnsAuthRequired`，覆盖 `Authorization` 精确等于 `"Bearer"` 的公共 billing 路径请求，断言不调用后续链路、返回 `AUTH_REQUIRED`，且不调用 `jwtTokenProvider.parseClaims(...)`。
2. 在 `BillingApplicationServiceTest` 新增 `getForCurrentPatientRejectsMissingPatientIdBeforeRepositoryLookup`，覆盖 `activeRole=PATIENT` 但 `patientId == null` 的详情入口，断言返回 `FORBIDDEN` 且不调用 `chargeBillRepository.findById(...)`。
3. 在 `BillingApplicationServiceTest` 新增 `payForCurrentPatientRejectsMissingPatientIdBeforeRepositoryLookup`，覆盖 `activeRole=PATIENT` 但 `patientId == null` 的支付入口，断言返回 `FORBIDDEN`、不查询账单、不保存 payment、不发布 outbox。

针对 `test_review_v3_r3.md` 已完成以下修订：

1. 在 `BillingApplicationServiceTest` 中将列表和支付的非患者角色用例改为使用 `activeRole=DOCTOR` 且 `patientId=7` 的测试用户，隔离验证 activeRole 校验，不再与缺少 patientId 场景重叠。
2. 在 `BillingApplicationServiceTest` 新增 `getForCurrentPatientRejectsNonPatientRoleBeforeRepositoryLookup`，覆盖详情入口的 `activeRole != PATIENT` 且 `patientId` 非空场景，断言返回 `FORBIDDEN` 且不调用 `chargeBillRepository.findById(...)`。
3. 补充断言列表入口在非患者角色但 patientId 非空时不调用 `findByPatientIdOrderByCreatedAtDesc(...)`，支付入口保持不查询账单、不保存 payment、不发布 outbox 的副作用断言。

## 执行说明
本角色按 `verifier.md` 只负责编写测试，不负责运行测试；未执行 Maven 测试命令。
