# 实现报告（v8）

## 概述

已完成 `registration-service` Maven 子模块，覆盖挂号、退号、候诊队列、叫号/过号/重叫/接诊/完成、billing 建单边界、patient 预问诊绑定边界、内部支付成功应用入口、Outbox 事件占位、Flyway schema/seed、Knife4j、JWT 和 service-token 安全基础能力。

## 文件变更清单

| 操作 | 文件路径 | 说明 |
|------|---------|------|
| 修改 | `backend-services/pom.xml` | 增加 `registration-service` Maven 子模块 |
| 新建 | `backend-services/registration-service/pom.xml` | 新服务依赖与构建插件 |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/RegistrationServiceApplication.java` | 服务启动类 |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/config/*` | RestClient、Knife4j、安全配置和下游地址配置 |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/security/*` | JWT filter、认证 token、service token guard、上下文清理和认证入口 |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/domain/*` | `Registration`、`QueueTicket` 和状态枚举 |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/repository/*` | 挂号与候诊 JPA Repository |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/dto/*` | 请求/响应 DTO、内部支付 DTO、billing command/result |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/application/*` | 应用服务和 Outbox 事件发布器 |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/infrastructure/billing/BillingServiceClient.java` | billing-service 内部建单 client，支持降级 |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/infrastructure/patient/PatientServiceClient.java` | patient-service 预问诊绑定 client |
| 新建 | `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/controller/*` | 正式、兼容、队列和内部接口 |
| 新建 | `backend-services/registration-service/src/main/resources/application.yml` | 服务运行配置 |
| 新建 | `backend-services/registration-service/src/main/resources/db/migration/V1_0_0__registration_schema.sql` | 业务表和公共表 |
| 新建 | `backend-services/registration-service/src/main/resources/db/migration/V1_1_0__registration_seed_demo.sql` | 演示挂号与候诊票 |
| 新建 | `backend-services/registration-service/src/test/java/com/neusoft/cloudclinic/registration/**` | 应用服务、billing client、service token guard 测试 |

## 关键接口

- `POST /api/registrations`
- `GET /api/registrations`
- `POST /api/registrations/{registrationId}/cancel`
- `POST /api/registration/create`
- `GET /api/registration/list`
- `POST /api/registration/cancel`
- `GET /api/registrations/queue`
- `POST /api/registrations/queue/call-next`
- `POST /api/registrations/queue/{ticketId}/call`
- `POST /api/registrations/queue/{ticketId}/skip`
- `POST /api/registrations/queue/{ticketId}/recall`
- `POST /api/registrations/queue/{ticketId}/accept`
- `POST /api/registrations/queue/{ticketId}/complete`
- `POST /api/internal/registration/payments/succeeded`

## 事件

已通过 `OutboxEvent` 记录以下事件占位：

- `RegistrationCreatedEvent`
- `RegistrationPaidEvent`
- `RegistrationCancelledEvent`
- `QueueChangedEvent`

## 设计偏差说明

`billing-service` 尚未进入计划实现轮次，因此 `BillingServiceClient` 在下游不可用时返回 `BILL_PENDING`，挂号保持 `WAIT_PAY_BILL_PENDING`。后续 R9 接入 billing-service 后可直接复用当前内部建单路径与幂等键。
