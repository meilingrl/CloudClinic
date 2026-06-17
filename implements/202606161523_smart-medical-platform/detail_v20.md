# R20 设计细节

## ai-service

`AiScenario` 增加：

- `EXAMINATION_REPORT_ASSIST`
- `LAB_REPORT_ASSIST`
- `IMAGE_ANALYSIS`

`AiApplicationService` 继续复用既有统一 `invoke` 流程：选择 active Prompt 模板、生成 mock/degraded 结构化结果、写入 `AiInteractionRecord`、返回 `AiSceneResponse`。三类新增场景仍保持 R17 的 RAG mock 边界，只返回 `RAG_MISSED` warning/metadata，不引入 R21 知识库管理。

## medical-tech-service

新增 `AiSceneClient` 边界，由 `RestAiSceneClient` 使用短期 service token 调用 `POST /api/internal/ai/scenes/invoke`，scope 固定为 `ai.scene.invoke`。

新增医技外部入口：

- `POST /api/medical-tech/tasks/{taskId}/ai-preliminary-reports/generate`
- `POST /api/medical-tech/tasks/{taskId}/image-analysis`

检查任务默认调用 `EXAMINATION_REPORT_ASSIST`，检验任务默认调用 `LAB_REPORT_ASSIST`，影像分析仅允许检查任务调用 `IMAGE_ANALYSIS`。返回结果保存到 `ai_preliminary_report`，字段包含 `aiRecordId`、`aiRecordNo`、`aiScenario` 和 `structuredResultJson`。AI 报告状态保持 `PENDING_REVIEW`，复核接口沿用 R12 设计，最终结果仍只能由 `final-result` 人工确认。

## catalog-service

新增排班草案聚合：

- `ScheduleSuggestionDraft`
- `ScheduleSuggestionItem`
- `ScheduleSuggestionStatus`

新增 API：

- `POST /api/catalog/schedule-suggestions`
- `GET /api/catalog/schedule-suggestions`
- `GET /api/catalog/schedule-suggestions/{draftId}`
- `POST /api/catalog/schedule-suggestions/{draftId}/apply`

草案生成按科室、日期范围和医生列表生成上午/下午建议项。应用草案前逐条检查 `doctor_schedule` 的医生 + 科室 + 日期 + 时段唯一约束，冲突时返回 `STATE_CONFLICT`。应用成功后写正式 `DoctorSchedule(source=AI_SUGGESTION)`，更新草案为 `APPLIED`，保存操作审计，并写入 `ScheduleSuggestionAppliedEvent` Outbox。
