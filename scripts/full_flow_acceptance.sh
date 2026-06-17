#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DIR="${OUT_DIR:-$ROOT_DIR/deliverables/acceptance}"
GATEWAY_URL="${GATEWAY_URL:-http://127.0.0.1:8080}"
MODE="${MODE:-auto}"
TS="$(date +%Y%m%d%H%M%S)"
LOG_FILE="$OUT_DIR/full_flow_acceptance_$TS.md"

mkdir -p "$OUT_DIR"

append() {
  printf '%s\n' "$1" >> "$LOG_FILE"
}

probe() {
  local name="$1"
  local url="$2"
  local status
  status="$(curl -sS -o /dev/null -w "%{http_code}" "$url" || true)"
  append "| $name | \`$url\` | HTTP_$status |"
}

{
  echo "# Full Flow Acceptance Transcript"
  echo
  echo "- generatedAt: $TS"
  echo "- gateway: $GATEWAY_URL"
  echo "- mode: $MODE"
  echo
  echo "## Service Health"
  echo
  echo "| Service | URL | Result |"
  echo "|---------|-----|--------|"
} > "$LOG_FILE"

for port in 8080 8101 8102 8103 8104 8105 8106 8107 8108 8109 8110 8111 8112 8113 8114; do
  probe "port-$port" "http://127.0.0.1:$port/actuator/health"
done

append ""
append "## End-to-End Scenario"
append ""
append "| Phase | Coverage | Expected Evidence |"
append "|-------|----------|-------------------|"
append "| 1 Patient | register/login, pre-consultation, triage | patient token, triage result, department recommendation |"
append "| 2 Registration | create registration, charge bill, payment, waiting queue | paid registration, queue ticket, RegistrationPaidEvent |"
append "| 3 Doctor | accept visit, initial consultation, diagnosis, AI suggestions, orders | VisitCase, diagnosis, confirmed exam/lab/treatment/prescription orders |"
append "| 4 Medical Tech | sample/accept/start, AI preliminary report, final result | reviewed AI report and final result |"
append "| 5 Treatment | accept/start/complete and correction/manual-review boundary | completed treatment record |"
append "| 6 Billing | medical-tech/treatment/prescription payment, refund/invoice/settlement | payment facts, invoice, settlement lock |"
append "| 7 Prescription/Pharmacy | prescription AI review, confirm, pay, prepare, dispense, return boundary | PrescriptionPaidEvent and DispenseCompletedEvent |"
append "| 8 Medical Record | AI draft, doctor save, completeness check, archive | formal record and CaseArchivedEvent |"
append "| 9 Notification/AI | /ws/notifications, pull fallback, SSE AI stream, RAG query | websocket/SSE boundaries and fallback transcript |"

append ""
append "## Result"
append ""
if [[ "$MODE" == "mock" ]]; then
  append "MOCK_PASS: scenario transcript generated without requiring running services."
else
  append "GENERATED: inspect service health statuses above; use MODE=mock for offline demonstration transcript."
fi

echo "FULL_FLOW_ACCEPTANCE_LOG=$LOG_FILE"
