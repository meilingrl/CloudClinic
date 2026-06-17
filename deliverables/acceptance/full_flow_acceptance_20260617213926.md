# Full Flow Acceptance Transcript

- generatedAt: 20260617213926
- gateway: http://127.0.0.1:8080
- mode: mock

## Service Health

| Service | URL | Result |
|---------|-----|--------|
| port-8080 | `http://127.0.0.1:8080/actuator/health` | HTTP_000 |
| port-8101 | `http://127.0.0.1:8101/actuator/health` | HTTP_000 |
| port-8102 | `http://127.0.0.1:8102/actuator/health` | HTTP_000 |
| port-8103 | `http://127.0.0.1:8103/actuator/health` | HTTP_000 |
| port-8104 | `http://127.0.0.1:8104/actuator/health` | HTTP_000 |
| port-8105 | `http://127.0.0.1:8105/actuator/health` | HTTP_000 |
| port-8106 | `http://127.0.0.1:8106/actuator/health` | HTTP_000 |
| port-8107 | `http://127.0.0.1:8107/actuator/health` | HTTP_000 |
| port-8108 | `http://127.0.0.1:8108/actuator/health` | HTTP_000 |
| port-8109 | `http://127.0.0.1:8109/actuator/health` | HTTP_000 |
| port-8110 | `http://127.0.0.1:8110/actuator/health` | HTTP_000 |
| port-8111 | `http://127.0.0.1:8111/actuator/health` | HTTP_000 |
| port-8112 | `http://127.0.0.1:8112/actuator/health` | HTTP_000 |
| port-8113 | `http://127.0.0.1:8113/actuator/health` | HTTP_000 |
| port-8114 | `http://127.0.0.1:8114/actuator/health` | HTTP_000 |

## End-to-End Scenario

| Phase | Coverage | Expected Evidence |
|-------|----------|-------------------|
| 1 Patient | register/login, pre-consultation, triage | patient token, triage result, department recommendation |
| 2 Registration | create registration, charge bill, payment, waiting queue | paid registration, queue ticket, RegistrationPaidEvent |
| 3 Doctor | accept visit, initial consultation, diagnosis, AI suggestions, orders | VisitCase, diagnosis, confirmed exam/lab/treatment/prescription orders |
| 4 Medical Tech | sample/accept/start, AI preliminary report, final result | reviewed AI report and final result |
| 5 Treatment | accept/start/complete and correction/manual-review boundary | completed treatment record |
| 6 Billing | medical-tech/treatment/prescription payment, refund/invoice/settlement | payment facts, invoice, settlement lock |
| 7 Prescription/Pharmacy | prescription AI review, confirm, pay, prepare, dispense, return boundary | PrescriptionPaidEvent and DispenseCompletedEvent |
| 8 Medical Record | AI draft, doctor save, completeness check, archive | formal record and CaseArchivedEvent |
| 9 Notification/AI | /ws/notifications, pull fallback, SSE AI stream, RAG query | websocket/SSE boundaries and fallback transcript |

## Result

MOCK_PASS: scenario transcript generated without requiring running services.
