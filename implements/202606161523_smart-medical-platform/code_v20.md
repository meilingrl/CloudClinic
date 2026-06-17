# R20 代码记录

## ai-service

- 修改 `AiScenario`，新增检查报告、检验报告、影像分析三类场景。
- 扩展 `AiApplicationService.mockResult(...)`，为三类场景返回稳定结构化 mock/degraded 结果。
- 更新 `V1_1_0__ai_seed_demo.sql`，新增三类 Prompt 模板 active seed。

## medical-tech-service

- 扩展 `AiPreliminaryReport` 与响应 DTO，保存 AI 记录号、场景和结构化结果快照。
- 新增 `RequestAiReportRequest`、`AiSceneClient`、`RestAiSceneClient` 和 AI 调用 DTO。
- 扩展 `MedicalTechApplicationService`，支持请求 AI 初步检查/检验报告和影像分析。
- 扩展 `MedicalTechController`，新增报告生成和影像分析入口。
- 更新医技 schema，补齐 AI 快照字段。

## catalog-service

- 新增 `ScheduleSuggestionDraft`、`ScheduleSuggestionItem`、`ScheduleSuggestionStatus` 及 Repository。
- 新增 `ScheduleSuggestionResponse`、`ScheduleSuggestionItemResponse`、`ScheduleSuggestionApplyRequest`。
- 实现 `ScheduleSuggestionApplicationService` 的生成、查询、应用、唯一约束冲突检查、审计与 Outbox。
- 扩展 `ScheduleSuggestionController`，开放草案查询和应用接口。
- 更新 catalog schema，新增 `schedule_suggestion_draft`、`schedule_suggestion_item`。

## 测试

- `AiApplicationServiceTest` 通过枚举全覆盖验证新增场景稳定 mock/degraded 结果。
- `MedicalTechApplicationServiceTest` 覆盖 AI 报告生成快照保存和复核不改变任务状态。
- `ScheduleSuggestionApplicationServiceTest` 覆盖 AI 排班草案生成、查询、应用、Outbox/审计和唯一约束冲突。
