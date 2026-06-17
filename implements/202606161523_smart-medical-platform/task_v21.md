# R21 任务说明：Prompt/RAG 知识库完整交付

## 目标

在 `ai-service` 补齐知识库、切片、Embedding Job、向量索引元数据和 RAG 查询能力，使 Prompt/RAG 从 R17/R20 的固定 mock metadata 升级为可导入、可查询、可启停、可版本化、可测试的 P0 mock 索引实现。

## 范围

- 新增 `KnowledgeDocument` 管理：导入、按场景/来源查询、启用、停用、版本字段。
- 新增 `KnowledgeChunk` 管理：导入时切片保存、按文档查询、与 mock embedding/index version 关联。
- 新增 `EmbeddingJob` 管理：创建、执行 mock embedding、完成/失败状态、写入 chunk embedding 和 index metadata。
- 新增 `VectorIndexMetadata` 管理：indexVersion、provider、READY/DISABLED、启停、active index 切换。
- 新增 RAG 查询接口：按场景和关键词返回 chunk 命中、未命中 warning、metadata。
- `AiApplicationService.invoke` 接入同一 RAG 查询逻辑，AI 调用记录写入真实 ragHit、ragSummary、warnings 和 metadata。
- 保留 Redis VectorStore 扩展边界：通过 `VectorIndexMetadata.provider/indexVersion` 和 RAG metadata 标识 provider 边界，P0 默认 `MOCK`。
- 外部 `/api/ai/knowledge/**` 继续走用户 JWT；内部 `/api/internal/ai/knowledge/**` 使用 service token scope。

## 非目标

- 不接入真实 Redis VectorStore 服务。
- 不改动 api-gateway；既有 `/api/ai/**` route 覆盖新增外部路径，内部路径仅服务间调用。
