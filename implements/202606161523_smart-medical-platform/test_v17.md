# R17 测试记录

## 单元与上下文测试

新增 `ai-service` 测试：

- `AiApplicationServiceTest`
  - 六个 AI 场景均创建调用记录并返回稳定 mock DTO
  - RAG 未命中返回 `RAG_MISSED` warning/metadata，不阻断 mock result
  - 降级调用记录 `DEGRADED` mode/status 且保留结构化结果
  - 缺少 active Prompt 模板时失败
  - 流式会话创建、chunk 追加、final chunk 合并写回调用记录
- `ServiceTokenGuardTest`
  - service token guard 校验 audience/scope
  - 内部路径、health 路径跳过 JWT，外部路径不跳过
- `AiServiceApplicationTest`
  - Spring Boot context、Flyway、JPA repository、common Outbox repository 可加载
  - Prompt seed 可按场景选中 active 版本

## 覆盖说明

R17 第一阶段聚焦统一 AI 服务边界、mock/degraded 可用性、流式基础形态和安全边界；真实 Spring AI provider、Embedding、VectorStore 和知识库管理按计划在 R20/R21 继续补齐。
