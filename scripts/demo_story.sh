#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DIR="${OUT_DIR:-$ROOT_DIR/deliverables/demo}"
TS="$(date +%Y%m%d%H%M%S)"
FILE="$OUT_DIR/demo_story_$TS.md"

mkdir -p "$OUT_DIR"

cat > "$FILE" <<'STORY'
# Demo Storyboard

## Roles

| Role | Account | Main workspace |
|------|---------|----------------|
| Patient | patient_demo | pre-consultation, registration, payment, notification |
| Doctor | doctor_demo | visit overview, diagnosis, order confirmation, AI suggestions |
| Medical tech | tech_demo | exam/lab execution and AI preliminary report |
| Treatment | treatment_demo | treatment execution and correction boundary |
| Pharmacy | pharmacy_demo | prepare, dispense, return boundary |
| Cashier | cashier_demo | charge bill, refund, invoice, settlement |
| Admin | admin_demo | catalog, AI schedule, RAG, ops events |

## Eight-Minute Acceptance Demo

1. Open frontend, log in as patient_demo, show pre-consultation and triage recommendation.
2. Create or show registration, pay the registration bill, and display queue notification.
3. Switch to doctor_demo, call/accept visit, save initial consultation and diagnosis.
4. Generate AI suggestions, confirm exam/lab, treatment, and prescription orders.
5. Switch to cashier_demo, show charge bills and simulated payment.
6. Switch to medical-tech and treatment workspaces, complete tasks and show AI preliminary report.
7. Switch to pharmacy, prepare and dispense the paid prescription.
8. Return to doctor workspace, generate AI medical-record draft, save formal record, archive the case.
9. Show notification center, AI streaming panel, RAG query/admin workspace, and ops event aggregation.

## Evidence To Capture

- Login and role switching.
- P0 flow status changes in each workspace.
- WebSocket connection state plus notification pull fallback.
- AI streaming panel final text or mock fallback.
- Archive result or completeness-check warnings.
STORY

echo "DEMO_STORY=$FILE"
