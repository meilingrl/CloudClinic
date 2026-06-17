# R20 任务说明：影像 AI、医技 AI 报告、AI 排班补齐

## 目标

在第三阶段补齐影像 AI 分析、检查/检验 AI 初步报告和 AI 排班草案能力，使 `ai-service`、`medical-tech-service`、`catalog-service` 具备完整交付所需的业务闭环。

## 范围

- `ai-service` 新增 `EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST`、`IMAGE_ANALYSIS` 三类场景。
- 三类场景具备 active prompt seed、稳定 mock/degraded 结构化结果、AI 调用记录和 RAG metadata。
- `medical-tech-service` 通过 service token 调用 `ai-service` 内部场景接口，生成检查/检验 AI 初步报告和影像分析快照。
- AI 初步报告保存为 `PENDING_REVIEW`，人工复核后才进入 `APPROVED` 或 `REJECTED`，不改变医技任务最终完成状态。
- `catalog-service` 保存 AI 排班草案、查询草案、应用草案为正式排班。
- 草案应用遵守医生 + 科室 + 日期 + 时段唯一约束，应用后写入 `ScheduleSuggestionAppliedEvent` Outbox 和操作审计。

## 非目标

- 不提前实现 R21 的完整知识库管理、向量索引导入、Redis VectorStore。
- 不改动网关；既有 `/api/ai/**`、`/api/medical-tech/**`、`/api/catalog/**` 路由继续适用。
