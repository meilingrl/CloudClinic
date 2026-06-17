#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DIR="${OUT_DIR:-$ROOT_DIR/deliverables/exceptions}"
GATEWAY_URL="${GATEWAY_URL:-http://127.0.0.1:8080}"
TS="$(date +%Y%m%d%H%M%S)"
FILE="$OUT_DIR/exception_scenarios_$TS.md"

mkdir -p "$OUT_DIR"

unauth_status="$(curl -sS -o /dev/null -w "%{http_code}" "$GATEWAY_URL/api/auth/me" || true)"
bad_stream_status="$(curl -sS -o /dev/null -w "%{http_code}" "$GATEWAY_URL/api/ai/stream-sessions/not-exist/events" || true)"
missing_health_status="$(curl -sS -o /dev/null -w "%{http_code}" "$GATEWAY_URL/actuator/health" || true)"

cat > "$FILE" <<EOF_LOG
# Exception Scenario Evidence

- generatedAt: $TS
- gateway: $GATEWAY_URL

| Scenario | Reproduce | Observed |
|----------|-----------|----------|
| Unauthorized API access | GET /api/auth/me without Bearer token | HTTP_$unauth_status |
| Missing AI stream session | GET /api/ai/stream-sessions/not-exist/events | HTTP_$bad_stream_status |
| Gateway health unavailable | GET /actuator/health | HTTP_$missing_health_status |
| Payment idempotency | repeat POST with same Idempotency-Key | expected one payment fact and replay-safe response |
| Archive blocking | archive before payment/task/dispense/record completion | expected blocking list in completeness check |
| Notification disconnect | close WebSocket then call /api/notifications/pull | expected cursor-based catch-up |
| AI degraded/RAG miss | invoke scene with mock/degraded provider | expected warning metadata, no business state mutation |
EOF_LOG

echo "EXCEPTION_EVIDENCE=$FILE"
