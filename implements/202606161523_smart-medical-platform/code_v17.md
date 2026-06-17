# R17 编码记录

## 关键变更

- 新增 `backend-services/ai-service/` Maven 子模块，并接入父工程 modules。
- 新增 AI 领域模型：
  - `AiInteractionRecord`
  - `PromptTemplateDefinition`
  - `AiStreamSession`
  - `AiStreamFragment`
  - AI 场景、调用状态、调用模式、流式状态枚举
- 新增 `AiApplicationService`：
  - 六个场景统一 mock/degraded 调用
  - active Prompt 模板版本选择与调用记录
  - RAG 未命中 warning/metadata
  - 流式会话创建、chunk 追加、final 合并写回
- 新增外部与内部 Controller：
  - `/api/ai/**`
  - `/api/internal/ai/**`
- 新增 Flyway `V1_0_0__ai_schema.sql` 与 `V1_1_0__ai_seed_demo.sql`，包含 AI 业务表、Prompt seed 和 Outbox/Inbox/Idempotency/Audit 基础表。
- 新增 JWT 当前用户解析、内部 service-token guard、Knife4j、health 配置。

## 网关

`api-gateway` 已在既有配置中预留 `ai-service` route 和 OpenAPI 聚合，本轮未改动网关代码。
