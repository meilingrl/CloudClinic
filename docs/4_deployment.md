# Deployment Guide

## Scope

This guide covers local acceptance deployment for the Spring Boot microservices, API gateway, Vue frontend, MySQL schemas, and Redis boundary. The compose file is optimized for project delivery verification, not production hardening.

## Prerequisites

- Docker with Compose v2.
- At least 8 CPU cores and 12 GB available memory are recommended when starting all services from source.
- Ports 8080, 3306, 6379, 8101-8114, and 5173 must be free.

## Start

```bash
docker compose up -d mysql redis
docker compose up -d auth-service catalog-service patient-service registration-service billing-service
docker compose up -d outpatient-service medical-tech-service treatment-service prescription-service
docker compose up -d pharmacy-service medical-record-service ai-service notification-service ops-service api-gateway frontend
```

For a lighter review, start dependencies plus the services under test, then run the acceptance scripts in mock mode:

```bash
MODE=mock ./scripts/p0_acceptance.sh
MODE=mock ./scripts/full_flow_acceptance.sh
```

Mock mode only generates deterministic demonstration material. It is not a live E2E business pass. To perform strict live acceptance, start the gateway and required services, then run:

```bash
MODE=live ./scripts/p0_acceptance.sh
MODE=live ./scripts/full_flow_acceptance.sh
```

Live mode captures tokens and business IDs, calls the implemented APIs in sequence, and exits non-zero when a required assertion fails or when generated downstream tasks are missing because seed data, payment events, or outbox consumption are not ready.

## URLs

| Component | URL |
|-----------|-----|
| Frontend | http://localhost:5173 |
| Gateway | http://localhost:8080 |
| Gateway health | http://localhost:8080/actuator/health |
| OpenAPI aggregation | http://localhost:8080/doc.html |
| MySQL | localhost:3306, user root, password root |
| Redis | localhost:6379 |

## Configuration Boundary

- Services use one MySQL instance with separate schemas named `his_auth`, `his_catalog`, `his_patient`, `his_registration`, `his_outpatient`, `his_medical_tech`, `his_treatment`, `his_prescription`, `his_billing`, `his_pharmacy`, `his_medical_record`, `his_ai`, and `his_notification`.
- JWT and service-token secrets are supplied through Compose environment variables so auth, gateway, and business services share the same signing material.
- Redis is included as the vector-store and cache boundary. Current RAG acceptance uses a mock vector index persisted in MySQL metadata; Redis can be wired later without changing the service contract.
- The compose services run from source with Maven/Node images. This avoids adding Dockerfiles for every service in this delivery round and keeps the deployment boundary explicit.

## Degraded Operation

If the host cannot start every service, use:

```bash
MODE=mock ./scripts/p0_acceptance.sh
MODE=mock ./scripts/full_flow_acceptance.sh
./scripts/demo_story.sh
./scripts/exception_scenarios.sh
```

Mock mode generates deterministic acceptance transcripts under `deliverables/` and documents the same business path used by the frontend fallback. It should be reported as `MOCK_MATERIAL_GENERATED`; only `LIVE_E2E_ASSERTION_PASS` from the scripts represents business automation acceptance.
