# 实现报告（v3）

## 概述
实现了 billing-service 公共账单患者入口的本地 JWT 认证、JSON 认证失败响应、Spring Security 认证上下文注入，以及患者账单列表、详情、支付的当前患者身份绑定和账单归属校验。患者支付复用既有内部支付领域逻辑，保持 payment 创建、账单 paid 字段更新和 outbox 发布行为一致。

## 文件变更清单
| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfig.java | 接入 billing JWT filter、JSON authentication entry point，将非放行路径改为 authenticated。 |
| 新建 | backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilter.java | 解析公共接口 Bearer JWT，写入 CurrentUserHolder 与 SecurityContextHolder，并输出 AUTH_REQUIRED/TOKEN_EXPIRED JSON 失败响应。 |
| 新建 | backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/BillingAuthenticationToken.java | 将 CurrentUserInfo 包装为 Spring Security authenticated principal。 |
| 新建 | backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/security/JsonAuthenticationEntryPoint.java | 未认证受保护请求返回 Result.failure(AUTH_REQUIRED)。 |
| 修改 | backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/controller/BillingController.java | 患者账单列表、详情、支付入口改为接收 @CurrentUser CurrentUserInfo，不再使用 query patientId。 |
| 修改 | backend-services/billing-service/src/main/java/com/neusoft/cloudclinic/billing/application/BillingApplicationService.java | 新增 list/get/payForCurrentPatient，新增患者身份和账单归属校验，并抽取 payBill 复用支付逻辑。 |
| 新建 | backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/security/BillingJwtAuthenticationFilterTest.java | 覆盖 bypass、缺失 Authorization、空 Bearer、非法 JWT、过期 JWT 和合法 JWT 上下文写入。 |
| 新建 | backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/config/BillingSecurityConfigTest.java | 覆盖公共接口未登录、合法 token、内部/健康检查放行、其他路径认证和 filter chain。 |
| 新建 | backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/controller/BillingControllerTest.java | 覆盖患者入口 @CurrentUser 绑定、列表不依赖 query patientId、详情和支付服务调用。 |
| 修改 | backend-services/billing-service/src/test/java/com/neusoft/cloudclinic/billing/application/BillingApplicationServiceTest.java | 补充患者本人列表/详情/支付、非患者、缺少 patientId、跨患者访问、账单不存在和无副作用断言。 |

## 编译验证
已执行并通过：

```bash
cd /root/work/backend-services
mvn -pl billing-service -Dtest=BillingJwtAuthenticationFilterTest,BillingSecurityConfigTest,BillingControllerTest,BillingApplicationServiceTest test
```

结果：30 tests，0 failures，0 errors，BUILD SUCCESS。

已执行并通过：

```bash
cd /root/work/backend-services
mvn -pl billing-service test
```

结果：34 tests，0 failures，0 errors，BUILD SUCCESS。

## 设计偏差说明
无偏差。
