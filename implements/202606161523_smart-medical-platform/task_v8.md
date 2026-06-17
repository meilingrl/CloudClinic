# 任务指令（v8）

## 动作
NEW

## 任务描述
创建 `backend-services/registration-service/` Maven 子模块，端口 `8104`，独立 schema `his_registration`，实现挂号、退号、候诊、叫号、过号、重叫、接诊和完成就诊队列状态流转。

预期文件路径：`backend-services/registration-service/`

必须包含：

- Maven 模块接入父工程，业务服务使用 Spring MVC + Spring Data JPA + Flyway + Validation + Actuator + Knife4j/OpenAPI + MySQL，依赖 `common-lib-core` 与 `common-lib`，不得引入 WebFlux/Gateway 依赖。
- `RegistrationServiceApplication`、`application.yml`、Flyway schema 与演示 seed。
- 挂号实体 `Registration`，保存患者、预问诊会话、排班、科室、医生、挂号费、收费单、支付状态和队列票据引用。
- 候诊实体 `QueueTicket`，保存挂号、患者、医生、就诊日期、队列号、叫号/接诊/完成状态。
- 兼容入口：`POST /api/registration/create`、`GET /api/registration/list`、`POST /api/registration/cancel`。
- 正式入口：`POST /api/registrations`、`GET /api/registrations`、`POST /api/registrations/{registrationId}/cancel`。
- 队列入口：查询队列、叫下一个、按票据叫号、过号、重叫、接诊、完成。
- 挂号创建后按设计尝试以 service token 同步调用 `billing-service` 创建挂号收费单；billing-service 尚未实现时保持 `WAIT_PAY_BILL_PENDING`，不阻塞挂号事实保存。
- 支付成功事实只能由内部 service-token 入口应用：`POST /api/internal/registration/payments/succeeded`，scope 为 `registration.payment.apply`。该入口创建候诊票、推进挂号为候诊状态并发布 `RegistrationPaidEvent`。
- 若携带预问诊会话 ID，挂号后调用 patient-service 内部绑定入口，失败不回滚挂号主事实。
- 写入 Outbox 事件占位：`RegistrationCreatedEvent`、`RegistrationPaidEvent`、`RegistrationCancelledEvent`、`QueueChangedEvent`。
- 覆盖 security：用户 JWT 解析写入 `CurrentUserHolder`，内部 `/api/internal/registration/**` 跳过用户 JWT 并由 service token guard 校验，所有请求结束清理 `CurrentUserHolder` 与 `SecurityContextHolder`。
- 单元测试覆盖挂号创建、支付入队、叫号状态流转、billing 降级和 service token guard。

## 选择理由
`registration-service` 是患者预问诊之后、门诊医生接诊之前的关键服务，连接 patient-service、billing-service、候诊队列和后续 outpatient-service 的 VisitCase 创建。R7 已完成 patient-service，本轮必须从计划 R8 开始，不得误用 `v7_fix` 编号。

## 任务上下文
挂号 Saga 默认路径是 `registration-service` 同步调用 `billing-service` 创建收费单。支付事实仍由 `billing-service` 产生，本轮只提供内部支付成功应用入口，便于后续 R9 接入 billing-service 的 `PaymentSucceededEvent` 或内部命令。`RegistrationPaidEvent` 是后续 outpatient-service 创建 `VisitCase` 的输入。
