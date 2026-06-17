# 详细设计（v8）

## 概述

本轮创建 `backend-services/registration-service/`。服务作为挂号候诊事实源，负责患者创建挂号、挂号退号、支付成功后创建候诊票、医生叫号/过号/重叫/接诊/完成队列流转，并通过 Outbox 记录后续跨服务事件。

服务端口为 `8104`，schema 为 `his_registration`。服务使用 Spring MVC、Spring Data JPA、Flyway、Validation、Actuator、Knife4j、MySQL，依赖 `common-lib-core` 与 `common-lib`。公共 Outbox/Inbox/Idempotency/Audit 表与挂号业务表位于同一 schema。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/pom.xml` | 修改 | 增加 `registration-service` 子模块 |
| `backend-services/registration-service/pom.xml` | 新建 | 声明业务服务依赖和 Spring Boot 插件 |
| `backend-services/registration-service/src/main/java/com/neusoft/cloudclinic/registration/RegistrationServiceApplication.java` | 新建 | 启动类，扫描本服务与 common-lib 实体和 Repository |
| `backend-services/registration-service/src/main/resources/application.yml` | 新建 | 端口、数据源、Flyway、JPA、JWT、service token、billing/patient base-url |
| `backend-services/registration-service/src/main/resources/db/migration/*.sql` | 新建 | 业务表、公共表和演示 seed |
| `config/*` | 新建 | RestClient、Knife4j、安全链配置 |
| `security/*` | 新建 | JWT filter、认证 token、service token guard、清理 filter、JSON entry point |
| `domain/*` | 新建 | `Registration`、`QueueTicket` 及状态枚举 |
| `repository/*` | 新建 | JPA Repository 查询 |
| `dto/*` | 新建 | 挂号、队列、内部支付和 billing command DTO |
| `application/*` | 新建 | 挂号候诊用例编排、Outbox 事件写入 |
| `infrastructure/billing/*` | 新建 | billing-service 收费单创建边界，支持未实现时降级 |
| `infrastructure/patient/*` | 新建 | patient-service 预问诊绑定边界 |
| `controller/*` | 新建 | 正式接口、兼容接口、队列接口和内部接口 |
| `src/test/java/**` | 新建 | 应用服务、billing client 和 service token guard 测试 |

## 领域模型

### Registration

挂号聚合根，字段包括：

- `registrationNo`
- `patientId`
- `preConsultationSessionId`
- `scheduleId`
- `departmentId`、`departmentName`
- `doctorProfileId`、`doctorStaffId`、`doctorName`、`doctorTitle`
- `appointmentDate`
- `timeSlot`
- `registrationFee`
- `status`
- `paymentStatus`
- `chargeBillId`
- `queueTicketId`
- `cancelReason`
- `cancelledAt`

状态枚举 `RegistrationStatus`：

- `WAIT_PAY_BILL_PENDING`
- `WAITING_PAYMENT`
- `WAITING`
- `CALLED`
- `SKIPPED`
- `IN_CONSULTATION`
- `COMPLETED`
- `CANCELLED`

支付状态枚举 `RegistrationPaymentStatus`：

- `UNPAID`
- `PAID`
- `CANCELLED`
- `REFUNDING`
- `REFUNDED`

### QueueTicket

候诊票实体，字段包括：

- `registrationId`
- `patientId`
- `departmentId`
- `doctorProfileId`
- `appointmentDate`
- `queueNo`
- `status`
- `calledAt`
- `acceptedAt`
- `finishedAt`

状态枚举 `QueueTicketStatus`：

- `WAITING`
- `CALLED`
- `SKIPPED`
- `IN_CONSULTATION`
- `DONE`
- `CANCELLED`

## 用例设计

### 创建挂号

1. 从 JWT 当前用户读取 `patientId`。
2. 创建 `Registration`，初始状态为 `WAIT_PAY_BILL_PENDING`、支付状态为 `UNPAID`。
3. 写入 `RegistrationCreatedEvent` Outbox。
4. 以 service token 调用 billing-service 内部收费单创建入口。
5. 若 billing 返回 `chargeBillId`，挂号状态推进为 `WAITING_PAYMENT`。
6. 若请求包含 `preConsultationSessionId`，调用 patient-service 绑定预问诊到挂号；失败不回滚挂号。

### 支付成功应用

1. 内部接口校验 service token audience=`registration-service`，scope=`registration.payment.apply`。
2. 根据 `registrationId` 查找挂号。
3. 若尚未创建候诊票，按同医生同日期已有票据数生成 `queueNo` 并创建 `QueueTicket(WAITING)`。
4. 挂号支付状态设为 `PAID`，状态设为 `WAITING`。
5. 写入 `QueueChangedEvent` 与 `RegistrationPaidEvent`。

### 退号

患者只能取消本人挂号。取消后：

- 未支付挂号进入 `CANCELLED/CANCELLED`。
- 已支付挂号进入 `CANCELLED/REFUNDING`，后续退款由 billing-service 补齐。
- 已有关联候诊票则同步置为 `CANCELLED`。
- 写入 `RegistrationCancelledEvent` 和必要的 `QueueChangedEvent`。

### 候诊流转

队列支持：

- `WAITING -> CALLED`
- `CALLED -> SKIPPED`
- `SKIPPED -> CALLED`
- `CALLED -> IN_CONSULTATION`
- `IN_CONSULTATION -> DONE`

每次状态变化同步更新挂号读状态，并写入 `QueueChangedEvent`。

## 安全设计

- `/api/internal/registration/**` 不走用户 JWT，必须由 `ServiceTokenGuard` 校验。
- 其他接口需要用户 JWT，JWT filter 解析 claims 后写入 `CurrentUserHolder` 和 `SecurityContextHolder`。
- 请求结束统一清理上下文，避免线程复用污染。

## 设计偏差

R8 时 `billing-service` 尚未实现，因此收费单创建 client 已保留真实 REST/service-token 边界，并在不可用时降级为 `WAIT_PAY_BILL_PENDING`。这保持了“同步建单为默认路径”的服务契约，同时保证 R8 可独立验证。
