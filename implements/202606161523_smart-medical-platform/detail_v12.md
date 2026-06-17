# R12 设计细节

## 服务边界

`medical-tech-service` 是检查/检验执行与结果事实源。本轮通过内部 `PaymentSucceededEvent` apply 入口承接 billing-service 的支付事实，形成医技执行任务。

## 核心模型

- `MedicalTechTask`：医技执行任务，区分 `EXAMINATION` 与 `LAB_TEST`，保存医嘱、就诊、患者、收费、支付、项目和执行节点快照。
- `AiPreliminaryReport`：AI 初步报告，状态为 `PENDING_REVIEW`、`APPROVED`、`REJECTED`；仅作为草稿/建议，不推进任务状态。
- `FinalResult`：人工确认的最终结果，每个任务唯一，创建后任务进入 `FINAL_RESULT_CONFIRMED`。

## 状态机

- 检查不取样：`CREATED -> ACCEPTED -> IN_PROGRESS -> COMPLETED -> FINAL_RESULT_CONFIRMED`。
- 检验需取样：`CREATED -> SAMPLE_COLLECTED -> ACCEPTED -> IN_PROGRESS -> COMPLETED -> FINAL_RESULT_CONFIRMED`。
- AI 初步报告保存与复核不改变 `MedicalTechTask.status`。

## API

- `POST /api/internal/medical-tech/payment-succeeded-events`
- `GET /api/medical-tech/tasks/{taskId}`
- `GET /api/medical-tech/tasks/mine`
- `GET /api/medical-tech/tasks?taskType=EXAMINATION|LAB_TEST`
- `POST /api/medical-tech/tasks/{taskId}/sample-collect`
- `POST /api/medical-tech/tasks/{taskId}/accept`
- `POST /api/medical-tech/tasks/{taskId}/start`
- `POST /api/medical-tech/tasks/{taskId}/complete`
- `POST /api/medical-tech/tasks/{taskId}/ai-preliminary-reports`
- `POST /api/medical-tech/ai-preliminary-reports/{reportId}/review`
- `POST /api/medical-tech/tasks/{taskId}/final-result`

## 安全

- 外部 `/api/medical-tech/**` 需要 JWT，解析后写入 `CurrentUserHolder`。
- 内部 `/api/internal/medical-tech/**` 跳过 JWT，但必须通过 `ServiceTokenGuard`，scope 为 `medical-tech.task.apply-payment-succeeded`。
- 文档、health 与内部入口沿用现有 Spring MVC 服务跳过规则。

## 事件

- `PaymentSucceededEvent`：本轮通过内部 apply API 等价消费，支付业务类型仅接受 `EXAMINATION` 与 `LAB_TEST`。
- `MedicalTechTaskCompletedEvent`：仅最终结果人工确认后写入 Outbox。
