# R21 Prompt/RAG 知识库完整交付执行结果

## 完成轮次

R21 已完成，`implements/202606161523_smart-medical-platform/plan.md` 已更新为 `R21 PASSED Prompt/RAG知识库完整交付`。下一轮入口为 `R22 NEW 完整前端页面`。

## 关键变更

- 在 `ai-service` 新增 `KnowledgeDocument`、`KnowledgeChunk`、`EmbeddingJob`、`VectorIndexMetadata` 领域模型、Repository、DTO、Flyway schema 和 demo seed。
- 新增知识导入、版本查询、文档启停、切片查询、embedding job 创建/执行、vector index 启停和 active index 切换、RAG 查询接口。
- P0 使用可测试 mock vector index，不依赖外部 Redis；通过 `VectorIndexMetadata.provider/indexVersion` 和 RAG metadata 保留 Redis VectorStore 扩展边界。
- `AiApplicationService.invoke` 已接入同一 RAG 查询逻辑，AI 调用记录写入真实 `ragHit`、`ragSummary`、warnings 和 metadata。
- 新增外部 `/api/ai/knowledge/**` 用户 JWT 边界与内部 `/api/internal/ai/knowledge/**` service-token scope 边界。
- 新增 R21 实现记录：`task_v21.md`、`detail_v21.md`、`code_v21.md`、`test_v21.md`、`verify_v21.md`。

## 验证结果

已运行：

```bash
cd /root/work/backend-services
mvn -pl ai-service -am test -DskipITs
```

结果：通过。

- common-lib-core：190 通过，0 失败，0 错误
- ai-service：15 通过，0 失败，0 错误

本轮未改动 `api-gateway`，未运行网关专项测试。

## 提交与推送

- 实现提交：`b161f4e feat: complete ai knowledge rag`
- 推送状态：已推送到远端分支 `202606161523_smart-medical-platform`

## 下一轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R22 NEW 完整前端页面` 继续。
