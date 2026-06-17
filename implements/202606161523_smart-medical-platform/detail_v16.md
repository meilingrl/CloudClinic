# R16 设计细节

## 服务边界

`medical-record-service` 是正式病历、AI 病历草稿和病案归档事实源。AI 输出只能进入 `MedicalRecordDraft`，医生确认后才生成 `MedicalRecord`。病案归档以 `CaseArchive` 表达归档检查与最终归档事实。

## 核心模型

- `MedicalRecordDraft`：AI 病历草稿，保存 visit、患者、医生、AI record、流式 session、结构化病历字段、RAG 命中和 AI 降级标记。
- `MedicalRecord`：医生确认后的正式病历，状态为 `CONFIRMED` 或 `ARCHIVED`。
- `CaseArchive`：病案归档记录，保存 blocking/warning JSON、归档人和归档时间。
- `ArchiveIssue`：归档检查问题，分为 `BLOCKING` 与 `WARNING`。

## 关键规则

- `POST /api/medical-records/drafts/generate` 与兼容 `POST /api/medical-record/generate` 创建或更新当前 visit 最新草稿。
- `POST /api/internal/medical-record/ai-final` 校验 service token scope `medical-record.draft.ai-final.write`，只写回草稿并置为 `READY` 或 `AI_DEGRADED`。
- `POST /api/medical-records` 与兼容 `POST /api/medical-record/save` 创建正式病历；同一 visit 只能有一份正式病历。
- `POST /api/case-archives/check` 返回完整性检查结果。
- blocking 至少覆盖 `UNPAID`、`REFUND_IN_PROGRESS`、`RESULT_NOT_COMPLETED`、`DISPENSE_NOT_COMPLETED`、`MEDICAL_RECORD_NOT_CONFIRMED`。
- warning 覆盖 `NOTIFICATION_FAILED`、`AI_DEGRADED`、`RAG_MISSED`。
- `POST /api/case-archives/archive` 在 blocking 为空时归档并写入 `CaseArchivedEvent`，routing key 为 `medical-record.case.archived.v1`。

## API

- `POST /api/medical-records/drafts/generate`
- `POST /api/medical-record/generate`
- `POST /api/medical-records`
- `POST /api/medical-record/save`
- `GET /api/medical-records`
- `GET /api/medical-record/list`
- `GET /api/medical-records/{recordId}`
- `GET /api/medical-record/detail?recordId=`
- `POST /api/case-archives/check?visitCaseId=`
- `POST /api/case-archives/archive`
- `POST /api/internal/medical-record/ai-final`

## 安全

- 外部 `/api/medical-records/**`、`/api/medical-record/**`、`/api/case-archives/**` 走 JWT 解析和 `CurrentUserHolder`。
- 内部 `/api/internal/medical-record/**` 跳过 JWT，但必须携带 audience=`medical-record-service` 且具备所需 scope 的 service token。
- health、Knife4j、OpenAPI 路径沿用现有 MVC 服务跳过规则。
