# R13 设计细节

## 服务边界

`treatment-service` 是门诊非药品处置执行侧服务。本轮通过内部 `PaymentSucceededEvent` apply 入口承接 `billing-service` 支付事实，创建处置执行任务。

处置订单事实源仍属于 `outpatient-service`，处置项目基础资料仍属于 `catalog-service`。本服务只保存支付后执行侧任务、执行节点和执行记录。

## 核心模型

- `TreatmentTask`：处置执行任务，保存处置医嘱、就诊、患者、收费、支付、项目和执行节点快照。
- `TreatmentExecutionRecord`：处置执行记录，保存执行内容、材料使用、执行人员和记录时间。

## 状态机

`CREATED -> ACCEPTED -> IN_PROGRESS -> COMPLETED`

非法流转统一抛出 `STATE_CONFLICT`。完成动作在同一事务内写入执行记录并发布 `TreatmentCompletedEvent` Outbox。

## API

- `POST /api/internal/treatment/payment-succeeded-events`
- `GET /api/treatment/tasks/{taskId}`
- `GET /api/treatment/tasks/mine`
- `GET /api/treatment/tasks?taskType=TREATMENT`
- `POST /api/treatment/tasks/{taskId}/accept`
- `POST /api/treatment/tasks/{taskId}/start`
- `POST /api/treatment/tasks/{taskId}/complete`
- `POST /api/treatment/tasks/{taskId}/execution-records`
- `GET /api/treatment/tasks/{taskId}/execution-records`

## 安全

- 外部 `/api/treatment/**` 需要 JWT，解析后写入 `CurrentUserHolder`。
- 内部 `/api/internal/treatment/**` 跳过 JWT，但必须通过 `ServiceTokenGuard`，scope 为 `treatment.task.apply-payment-succeeded`。
- 文档、health 与内部入口沿用现有 Spring MVC 服务跳过规则。

## 事件

- `PaymentSucceededEvent`：本轮通过内部 apply API 等价消费，支付业务类型仅接受 `TREATMENT`。
- `TreatmentCompletedEvent`：处置任务完成时写入 Outbox，payload 包含任务、医嘱、就诊、患者、执行记录和完成时间。
