# Database Design

## Schema Layout

| Schema | Owner service | Main data |
|--------|---------------|-----------|
| `his_auth` | auth-service | accounts, roles, permissions, refresh tokens |
| `his_catalog` | catalog-service | departments, staff, doctors, schedules, medicines, medical items, prescription templates, AI schedule drafts |
| `his_patient` | patient-service | patient profiles, pre-consultation sessions, messages, triage results |
| `his_registration` | registration-service | registrations, queue tickets, registration payment read state |
| `his_outpatient` | outpatient-service | visit cases, initial consultations, diagnoses, AI suggestion drafts, medical orders |
| `his_medical_tech` | medical-tech-service | exam/lab tasks, AI preliminary reports, final results |
| `his_treatment` | treatment-service | treatment tasks, execution records, corrections, manual reviews |
| `his_prescription` | prescription-service | prescription drafts, items, AI reviews, payment read state |
| `his_billing` | billing-service | charge bills, charge items, payments, refunds, invoices, settlements |
| `his_pharmacy` | pharmacy-service | dispense orders, return requests |
| `his_medical_record` | medical-record-service | AI drafts, formal records, completeness checks, case archives |
| `his_ai` | ai-service | prompt templates, AI invocation records, stream sessions, knowledge documents, chunks, embedding jobs, vector index metadata |
| `his_notification` | notification-service | notifications, topic cursors, WebSocket delivery state |

## Cross-Service Consistency

- Each service owns its schema and exposes business operations through HTTP APIs.
- Payment, registration, prescription, dispense, archive, refund, and scheduling facts are propagated through Outbox/Inbox style event records.
- Billing is the source of truth for payment, refund, invoice, and settlement facts.
- Outpatient is the source of truth for confirmed medical orders.
- Prescription confirmation requires a matching `READY_FOR_CONFIRM` AI review version.
- Medical-record archive performs blocking checks for unpaid bills, pending refunds, unfinished medical-tech/treatment tasks, undispensed prescriptions, and missing formal records.

## Migration Source

All schema changes are Flyway migrations under:

```text
backend-services/*/src/main/resources/db/migration/
```

Seed files provide demo accounts, departments, doctors, schedules, catalog items, AI prompts, and representative business records for acceptance demos.
