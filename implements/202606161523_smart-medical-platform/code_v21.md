# R21 编码记录

## 关键变更

- 新增知识库领域模型：
  - `KnowledgeDocument`
  - `KnowledgeChunk`
  - `EmbeddingJob`
  - `EmbeddingJobStatus`
  - `VectorIndexMetadata`
- 新增 repository：
  - `KnowledgeDocumentRepository`
  - `KnowledgeChunkRepository`
  - `EmbeddingJobRepository`
  - `VectorIndexMetadataRepository`
- 新增 DTO：
  - `KnowledgeDocumentImportRequest/Response`
  - `KnowledgeChunkResponse`
  - `EmbeddingJobResponse`
  - `VectorIndexMetadataResponse`
  - `RagQueryRequest/Response`
  - `RagChunkHitResponse`
- 新增 `KnowledgeApplicationService`：
  - 文档导入与自动版本递增
  - 内容切片保存
  - 文档启停同步切片启停
  - embedding job 创建与 mock 执行
  - mock embedding 写入 chunk
  - vector index metadata 写入、启停和 active 切换
  - active mock index RAG 查询与 warning/metadata 返回
- 新增外部 `KnowledgeController` 和内部 `InternalKnowledgeController`。
- `AiApplicationService` 从固定 RAG missed 改为调用 `KnowledgeApplicationService.query`，AI 调用记录保留真实命中状态、命中 chunk metadata 和 warnings。
- 新增 Flyway：
  - `V1_2_0__knowledge_rag_schema.sql`
  - `V1_3_0__knowledge_rag_seed.sql`
- 新增测试：
  - `KnowledgeApplicationServiceTest`
  - 扩展 `AiApplicationServiceTest`
  - 扩展 `ServiceTokenGuardTest`

## 网关

本轮未改动 `api-gateway`。既有 `/api/ai/**` 路由覆盖新增外部知识库接口；内部 `/api/internal/ai/**` 由服务间调用使用。
