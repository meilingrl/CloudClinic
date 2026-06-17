# R11 设计细节

## 服务边界

`outpatient-service` 是门诊就诊与门诊医嘱事实源。本轮将 `VisitCase` 作为挂号支付后的主索引，由内部 `RegistrationPaidEvent` apply 入口创建。

## 核心模型

- `VisitCase`：就诊主索引，唯一绑定 `registrationId`，保存患者、科室、医生、预约日期、收费单和状态。
- `InitialConsultationRecord`：每个就诊一份初诊记录，可覆盖保存。
- `DiagnosisRecord`：就诊诊断记录，支持多条诊断。
- `AiSuggestionDraft`：AI 诊断建议或医嘱建议草稿，状态初始为 `DRAFT`。
- `MedicalOrder`：医生确认后的门诊医嘱，确认时发布 `MedicalOrderConfirmedEvent`。

## API

- `POST /api/internal/outpatient/registration-paid-events`
- `GET /api/outpatient/visit-cases/{visitCaseId}`
- `GET /api/outpatient/visit-cases/by-registration?registrationId=`
- `GET /api/outpatient/visit-overviews/mine`
- `GET /api/outpatient/doctor/visit-overviews`
- `PUT /api/outpatient/visit-cases/{visitCaseId}/initial-consultation`
- `POST /api/outpatient/visit-cases/{visitCaseId}/diagnoses`
- `POST /api/outpatient/visit-cases/{visitCaseId}/ai-suggestions`
- `POST /api/outpatient/visit-cases/{visitCaseId}/medical-orders/confirm`

## 安全

- 外部 `/api/outpatient/**` 需要 JWT，解析后写入 `CurrentUserHolder`。
- 内部 `/api/internal/outpatient/**` 跳过 JWT，但必须通过 `ServiceTokenGuard`，scope 为 `outpatient.visit.apply-registration-paid`。
- 文档、health 与内部入口遵循既有服务的跳过规则。

## 事件

- `RegistrationPaidEvent`：本轮通过内部 apply API 等价消费，按 `registrationId` 幂等。
- `MedicalOrderConfirmedEvent`：仅医生确认医嘱时写入 Outbox，AI 草稿不会发布该事件。
