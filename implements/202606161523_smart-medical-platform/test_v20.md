# R20 测试记录

## 覆盖范围

- `ai-service`：
  - 三类新增场景随 `AiScenario.values()` 进入统一场景 mock 合约测试。
  - RAG 未命中 warning/metadata 不阻断 mock 结果。
  - degraded 调用保持结构化结果。
- `medical-tech-service`：
  - 检查/检验任务原有执行流继续通过。
  - AI 初步报告保存与人工复核不推进任务最终状态。
  - 通过 `AiSceneClient` 生成 AI 报告时保存 `aiRecordId`、`aiScenario` 和结构化结果快照。
- `catalog-service`：
  - AI 排班草案生成、列表查询、应用为正式排班。
  - 应用草案写操作审计和 `ScheduleSuggestionAppliedEvent` Outbox。
  - 医生 + 科室 + 日期 + 时段唯一约束冲突返回业务异常。
  - 既有 service token guard、JWT 过滤器、内部排班校验测试继续通过。

## 命令

```bash
mvn -pl ai-service,medical-tech-service,catalog-service -am test -DskipITs
```

## 结果

通过。目标服务测试统计：

- `catalog-service`：41 通过，0 失败。
- `medical-tech-service`：10 通过，0 失败。
- `ai-service`：9 通过，0 失败。
