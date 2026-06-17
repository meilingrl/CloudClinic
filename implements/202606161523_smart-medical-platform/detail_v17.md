# R17 设计细节

## 服务边界

`ai-service` 是项目中唯一承载 AI 能力封装的服务。业务服务通过场景 API 调用，不直接依赖 `ChatClient`、`ChatModel`、`EmbeddingModel` 或 `VectorStore`。R17 第一阶段先交付稳定 mock、降级、Prompt 模板选择、RAG 未命中 metadata 和基础流式会话；真实模型、向量索引管理和完整知识库在 R20/R21 继续补齐。

## 核心模型

- `PromptTemplateDefinition`：按 `scenario + templateVersion` 维护 Prompt 模板，active 版本用于调用记录。
- `AiInteractionRecord`：AI 调用记录，保存业务引用、场景、Prompt 版本、mock/degraded 模式、状态、输入快照、结构化结果、warning、metadata 和 RAG 命中信息。
- `AiStreamSession`：流式会话，绑定 AI 调用记录，保存 `streamAccessToken`、状态和 final 结果。
- `AiStreamFragment`：流式 chunk，按 session + sequence 追加，final chunk 到达时合并写回。

## API

- `POST /api/ai/scenes/invoke`
- `GET /api/ai/records/{recordId}`
- `GET /api/ai/prompt-templates`
- `POST /api/ai/stream-sessions`
- `GET /api/ai/stream-sessions/{sessionNo}`
- `POST /api/ai/stream-sessions/{sessionNo}/chunks`
- `GET /api/ai/stream-sessions/{sessionNo}/events`
- `POST /api/internal/ai/scenes/invoke`
- `POST /api/internal/ai/stream-sessions`
- `POST /api/internal/ai/stream-sessions/{sessionNo}/chunks`

## 安全

- 外部 `/api/ai/**` 解析用户 JWT 并写入 `CurrentUserHolder`。
- 内部 `/api/internal/ai/**` 跳过用户 JWT，但必须携带 audience=`ai-service` 的 service token。
- 内部场景调用 scope 为 `ai.scene.invoke`。
- 内部流式创建与 chunk 追加 scope 为 `ai.stream.manage`。
- health、Knife4j、OpenAPI 路径沿用既有 MVC 服务跳过规则。

## 网关

`api-gateway` 已在既有配置中预留 `/api/ai/**` route 和 AI OpenAPI 聚合，本轮未改动网关。
