# API and Service Inventory

## Service Ports

| Service | Port | Gateway path |
|---------|------|--------------|
| api-gateway | 8080 | entry point |
| auth-service | 8101 | `/api/auth/**` |
| catalog-service | 8102 | `/api/catalog/**`, `/api/doctor/**` |
| patient-service | 8103 | `/api/patient/**`, `/api/triage/**` |
| registration-service | 8104 | `/api/registrations/**`, `/api/registration/**` |
| outpatient-service | 8105 | `/api/outpatient/**` |
| medical-tech-service | 8106 | `/api/medical-tech/**` |
| treatment-service | 8107 | `/api/treatment/**` |
| prescription-service | 8108 | `/api/prescriptions/**`, `/api/prescription/**` |
| billing-service | 8109 | `/api/billing/**` |
| pharmacy-service | 8110 | `/api/pharmacy/**` |
| medical-record-service | 8111 | `/api/medical-records/**`, `/api/medical-record/**`, `/api/case-archives/**` |
| ai-service | 8112 | `/api/ai/**` |
| notification-service | 8113 | `/api/notifications/**`, `/ws/notifications` |
| ops-service | 8114 | `/api/ops/**` |

## Acceptance API Groups

| Flow | API group |
|------|-----------|
| Login and role switching | `POST /api/auth/login`, `POST /api/auth/switch-role`, `GET /api/auth/me`, `GET /api/auth/permissions`, `POST /api/patient/login` |
| Patient and triage | `POST /api/patient/register`, `GET /api/patient/info`, `POST /api/patient/pre-consultations`, `POST /api/patient/pre-consultations/{id}/messages`, `POST /api/patient/pre-consultations/{id}/triage`, `POST /api/triage/consult` |
| Catalog and scheduling | `GET /api/catalog/departments`, `GET /api/catalog/doctors`, `GET /api/catalog/schedules/available`, `POST /api/catalog/schedule-suggestions`, `POST /api/catalog/schedule-suggestions/{id}/apply` |
| Registration and queue | `POST /api/registration/create`, `GET /api/registration/list`, `GET /api/registrations/queue`, `POST /api/registrations/queue/call-next`, `POST /api/registrations/queue/{ticketId}/accept` |
| Billing | `GET /api/billing/charge-bills`, `POST /api/billing/charge-bills/{id}/pay`, refunds, invoices, settlements |
| Doctor outpatient | visit-case lookup, initial consultation, diagnosis, AI suggestions, medical-order confirmation |
| Medical tech | task list, sample collection, accept/start/complete, AI preliminary report, image analysis, final result |
| Treatment | task list, accept/start/complete, execution records, correction, manual review |
| Prescription and pharmacy | prescription draft, AI review, confirmation, paid dispense order, prepare, dispense, return |
| Medical record | AI draft generation, formal record save/list/detail, completeness check, archive |
| AI | scene invocation, stream sessions, SSE events, prompt templates, knowledge documents, embedding jobs, RAG query |
| Notification and ops | notification pull/read, WebSocket, ops outbox/inbox/dead-letter aggregation and replay/skip |
