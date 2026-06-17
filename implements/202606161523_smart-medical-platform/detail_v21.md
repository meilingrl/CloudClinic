# R21 设计细节

## 数据模型

- `KnowledgeDocument`：知识文档事实，包含 `documentNo/title/scenario/sourceType/sourceKey/versionLabel/knowledgeVersion/keywordText/content/enabled`。同一 `sourceKey` 导入时自动递增 `knowledgeVersion`。
- `KnowledgeChunk`：知识切片，包含 `documentId/sequenceNo/scenario/content/keywordText/embeddingJson/indexVersion/enabled`。文档启停会同步影响切片启停。
- `EmbeddingJob`：embedding 执行任务，包含 `jobNo/documentId/status/chunkCount/indexVersion/failureReason/startedAt/completedAt`。
- `VectorIndexMetadata`：向量索引元数据，包含 `indexNo/indexVersion/provider/status/chunkCount/active/enabled/description`。P0 provider 为 `MOCK`，Redis VectorStore 通过 provider 边界后续替换。

## API

外部用户 JWT 路径：

- `POST /api/ai/knowledge/documents`
- `GET /api/ai/knowledge/documents`
- `GET /api/ai/knowledge/documents/{documentId}`
- `PUT /api/ai/knowledge/documents/{documentId}/enabled?enabled=...`
- `GET /api/ai/knowledge/documents/{documentId}/chunks`
- `POST /api/ai/knowledge/documents/{documentId}/embedding-jobs`
- `POST /api/ai/knowledge/embedding-jobs/{jobNo}/execute`
- `GET /api/ai/knowledge/embedding-jobs/{jobNo}`
- `GET /api/ai/knowledge/vector-indexes`
- `POST /api/ai/knowledge/vector-indexes/{indexVersion}/activate`
- `PUT /api/ai/knowledge/vector-indexes/{indexVersion}/enabled?enabled=...`
- `POST /api/ai/knowledge/rag/query`

内部 service token 路径：

- `POST /api/internal/ai/knowledge/documents` scope `ai.knowledge.manage`
- `GET /api/internal/ai/knowledge/documents` scope `ai.knowledge.read`
- `GET /api/internal/ai/knowledge/documents/{documentId}/chunks` scope `ai.knowledge.read`
- `POST /api/internal/ai/knowledge/documents/{documentId}/embedding-jobs` scope `ai.knowledge.manage`
- `POST /api/internal/ai/knowledge/embedding-jobs/{jobNo}/execute` scope `ai.knowledge.manage`
- `PUT /api/internal/ai/knowledge/vector-indexes/{indexVersion}/enabled` scope `ai.knowledge.manage`
- `POST /api/internal/ai/knowledge/vector-indexes/{indexVersion}/activate` scope `ai.knowledge.manage`
- `POST /api/internal/ai/knowledge/rag/query` scope `ai.knowledge.read`

## 检索策略

P0 使用 mock index：只检索当前 active 且 enabled 的 `VectorIndexMetadata.indexVersion` 下的 enabled chunks；按场景过滤后，对 query keyword 做轻量 token/substring 评分，返回 topK。无 active index 时返回 `VECTOR_INDEX_MISSING` 与 `RAG_MISSED`；有 active index 但无匹配时返回 `RAG_MISSED`。

`AiApplicationService.invoke` 复用 `KnowledgeApplicationService.query`，写入：

- `AiInteractionRecord.ragHit`
- `AiInteractionRecord.ragSummary`
- warnings 中的 `RAG_MISSED` / `VECTOR_INDEX_MISSING`
- metadata 中的 `rag` 和 `ragHits`
