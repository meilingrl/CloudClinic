# R16 任务：medical-record-service 骨架 + 病历 + 病案归档

## 目标

创建 `medical-record-service`（端口 `8111`，schema `his_medical_record`），实现 AI 病历草稿、正式病历、病案完整性检查与归档。

## 范围

- 新增 Maven 子模块 `backend-services/medical-record-service/`。
- 沿用 Spring MVC + Spring Data JPA + Flyway + Knife4j + common-lib 模式。
- 提供正式入口 `/api/medical-records/**`、`/api/case-archives/**` 与兼容入口：
  - `POST /api/medical-record/generate`
  - `POST /api/medical-record/save`
  - `GET /api/medical-record/list`
  - `GET /api/medical-record/detail`
- 内部入口 `POST /api/internal/medical-record/ai-final` 使用 service token guard。
- AI final 只写回草稿，不直接形成正式病历。
- 医生确认后保存正式病历。
- 病案完整性检查返回 blocking/warning。
- blocking 存在时拒绝归档；无 blocking 时归档并写入 Outbox `CaseArchivedEvent`。

## 非目标

- 本轮不实现真实跨服务 HTTP 聚合查询；完整性检查输入以归档 checklist 表达，后续可由 R17/R18 之后的聚合器或事件读模型填充。
- 本轮不接入真实消息队列 consumer。
