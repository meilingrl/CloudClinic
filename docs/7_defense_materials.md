# Defense Materials

## Project Positioning

The project implements a smart outpatient platform with 15 backend services, one API gateway, and one Vue frontend. It covers patient self-service, doctor workstation, medical-tech execution, treatment, pharmacy, cashier, administration, AI assistance, notifications, and operations.

## Architecture Highlights

- Gateway centralizes routing, JWT pre-check, CORS, OpenAPI aggregation, SSE, and WebSocket access.
- Each business service owns its schema and exposes explicit APIs.
- Outbox/Inbox records provide replayable integration boundaries for registration, payment, orders, prescription, pharmacy, archive, refund, schedule, and notification events.
- Frontend keeps real API paths and supplies mock fallback for demos when not all services are running.
- AI service centralizes prompts, scene invocation, streaming sessions, RAG metadata, and degraded mock behavior.

## Key Business Flow

1. Patient registers/logs in, completes pre-consultation, and receives triage recommendation.
2. Patient registers, pays, and enters the waiting queue.
3. Doctor accepts the visit, writes initial consultation and diagnosis, requests AI suggestions, and confirms orders.
4. Billing creates and pays exam/lab/treatment/prescription bills.
5. Medical-tech and treatment teams execute tasks and close final results.
6. Prescription passes AI review, is confirmed and paid, then pharmacy prepares and dispenses.
7. Medical record is generated with AI draft support, saved formally, checked, and archived.
8. Notification and AI stream boundaries demonstrate real-time feedback and fallback recovery.

## AI Capabilities

- Pre-consultation chat and triage.
- Diagnostic and order suggestions.
- Prescription review.
- Medical-record draft generation.
- Examination/lab preliminary report and image analysis.
- AI schedule draft.
- Prompt template management, knowledge documents, chunking, embedding jobs, vector-index metadata, and RAG query.

## Data Consistency

- Payment state is centralized in billing-service.
- Medical-order facts are centralized in outpatient-service.
- Prescription confirmation is guarded by AI review version binding.
- Pharmacy creates dispense work only from `PrescriptionPaidEvent`.
- Archive is blocked until payment, tasks, dispense, and formal record requirements are satisfied.
- Ops-service aggregates replay/skip operations without owning business facts.

## Acceptance Evidence

- Backend Maven tests for R8-R21 service increments.
- Frontend `npm run build` for R22.
- R23 scripts:
  - `scripts/p0_acceptance.sh`
  - `scripts/full_flow_acceptance.sh`
  - `scripts/demo_story.sh`
  - `scripts/exception_scenarios.sh`
- Deployment and design documents under `docs/`.

## Risks and Boundaries

- Full compose startup is resource-heavy because services run from source.
- RAG uses deterministic mock vector behavior in current acceptance; Redis is included as an extension boundary.
- Real third-party payment, SMS, and external model providers are intentionally mocked.
- Some acceptance steps require generated IDs from previous steps; scripts document these live boundaries and offer deterministic mock transcripts for offline defense.
