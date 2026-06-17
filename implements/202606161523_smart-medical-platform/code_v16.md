# R16 编码记录

## 关键变更

- 新增 `backend-services/medical-record-service/` Maven 子模块，并接入父工程 modules。
- 新增 `MedicalRecordDraft`、`MedicalRecord`、`CaseArchive`、归档 issue 枚举与 repository。
- 新增 `MedicalRecordApplicationService`，实现草稿生成、AI final 写回、正式病历保存、列表/详情、归档检查、归档和 Outbox 发布。
- 新增正式与兼容 Controller：
  - `/api/medical-records/**`
  - `/api/medical-record/**`
  - `/api/case-archives/**`
  - `/api/internal/medical-record/ai-final`
- 新增 Flyway `V1_0_0__medical_record_schema.sql` 与 `V1_1_0__medical_record_seed_demo.sql`，包含业务表和 Outbox/Inbox/Idempotency/Audit 基础表。
- 新增 JWT 当前用户解析、内部 service-token guard、Knife4j、health 配置。

## 网关

`api-gateway` 已在既有配置中预留 `medical-record-service` route 和 OpenAPI 聚合，本轮未改动网关代码。
