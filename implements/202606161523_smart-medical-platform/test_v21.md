# R21 测试记录

## 覆盖范围

- 知识文档导入和 `sourceKey` 维度版本递增查询。
- 文档启停同步影响 chunk，并影响 RAG 检索结果。
- embedding job 创建、mock 执行完成、写入 chunk `embeddingJson/indexVersion` 与 `VectorIndexMetadata`。
- RAG 查询命中和未命中 `RAG_MISSED` warning。
- active vector index 切换影响检索结果。
- `AiApplicationService.invoke` 复用 RAG 查询并写入 warnings/metadata。
- service token guard 覆盖 `ai.scene.invoke` 与 `ai.knowledge.manage` scope。

## 验证命令

```bash
mvn -pl ai-service -am test -DskipITs
```

## 结果

通过。Reactor 模块：

- `backend-services`
- `common-lib-core`
- `common-lib`
- `ai-service`

测试结果：

- common-lib-core：190 通过，0 失败，0 错误
- ai-service：15 通过，0 失败，0 错误
