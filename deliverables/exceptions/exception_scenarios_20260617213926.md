# Exception Scenario Evidence

- generatedAt: 20260617213926
- gateway: http://127.0.0.1:8080

| Scenario | Reproduce | Observed |
|----------|-----------|----------|
| Unauthorized API access | GET /api/auth/me without Bearer token | HTTP_000 |
| Missing AI stream session | GET /api/ai/stream-sessions/not-exist/events | HTTP_000 |
| Gateway health unavailable | GET /actuator/health | HTTP_000 |
| Payment idempotency | repeat POST with same Idempotency-Key | expected one payment fact and replay-safe response |
| Archive blocking | archive before payment/task/dispense/record completion | expected blocking list in completeness check |
| Notification disconnect | close WebSocket then call /api/notifications/pull | expected cursor-based catch-up |
| AI degraded/RAG miss | invoke scene with mock/degraded provider | expected warning metadata, no business state mutation |
