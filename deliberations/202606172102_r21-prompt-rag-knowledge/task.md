# 审议式实现任务：R21 Prompt/RAG知识库完整交付

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R20 已完成并推送，最近一轮 R20 提交：`1416843 feat: complete ai reports and scheduling`
- R20 审议记录已推送：`7c0b6a0 docs: record ai report scheduling deliberation`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R21 NEW Prompt/RAG知识库完整交付` 开始。

R21 计划摘要：

- 在 `ai-service` 补齐 `KnowledgeDocument` / `KnowledgeChunk` / `EmbeddingJob` / `VectorIndexMetadata` 管理
- 支持知识导入、查询、启停和版本
- P0 可用 mock 索引
- 最终交付使用 Redis VectorStore 的可扩展边界
- RAG 是完整交付必做

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- R17 ai-service：`task_v17.md`、`detail_v17.md`、`code_v17.md`
- R20 AI 报告/排班：`task_v20.md`、`detail_v20.md`、`code_v20.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v21.md`、`detail_v21.md`、`code_v21.md`、`test_v21.md`、`verify_v21.md`。
2. 在 `ai-service` 实现 R21 所需代码和测试，保持既有架构和接口风格。
3. 至少实现：
   - `KnowledgeDocument` 管理：导入、查询、启用、停用、版本字段
   - `KnowledgeChunk` 管理：切片保存、按文档查询、mock 检索
   - `EmbeddingJob` 管理：创建、执行 mock embedding、失败/完成状态
   - `VectorIndexMetadata` 管理：索引版本、启停、当前激活索引
   - RAG 查询接口：按场景/关键词返回 chunk 命中、未命中 warning、metadata
4. Redis VectorStore 可先以配置和接口边界预留；P0 必须有可测试 mock 索引，不依赖外部 Redis 才能通过测试。
5. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
6. 至少覆盖以下行为测试：
   - 知识文档导入和版本查询
   - 文档启停影响检索结果
   - embedding job mock 执行完成并写入 chunk/index metadata
   - RAG 查询命中和未命中 warning
   - active vector index 切换
   - service token guard / 用户权限边界（按服务既有模式）
7. 更新 `plan.md`，追加或修正 `R21 PASSED` 状态摘要，确保后续 agent 能从 R22 继续。
8. 运行必要验证，至少包括 `mvn -pl ai-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
9. 提交并推送，提交信息符合规范。
10. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含完成轮次、关键变更、验证结果、提交哈希与推送状态、下一轮入口。
