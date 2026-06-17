# Exception Scenarios

## Reproducible Scenarios

| Scenario | Expected behavior | Evidence command |
|----------|-------------------|------------------|
| Missing token | Gateway/service rejects protected API | `curl -i http://localhost:8080/api/auth/me` |
| Duplicate payment request | Idempotency prevents duplicate payment facts | repeat payment with same `Idempotency-Key` |
| Registration refund | Billing writes refund event and registration queue is not silently mutated | refund API plus ops outbox query |
| Prescription without AI review | Confirmation is rejected until matching ready review exists | confirm prescription before `/ai-review` |
| Archive before closure | Completeness check returns blocking items | `POST /api/case-archives/check` |
| Medical-tech AI degraded | AI warning metadata is saved but final task state remains human controlled | generate AI preliminary report, then final result |
| WebSocket disconnect | Client reconnects and pulls missed notifications by cursor | close `/ws/notifications`, call `/api/notifications/pull` |
| RAG miss | AI response includes RAG warning metadata without failing the business action | `/api/ai/knowledge/rag/query` with no matching knowledge |

## Artifact Generation

Run:

```bash
./scripts/exception_scenarios.sh
```

The script writes a timestamped markdown evidence file under `deliverables/exceptions/`.
