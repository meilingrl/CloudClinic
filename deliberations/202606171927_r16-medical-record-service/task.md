# 审议式实现任务：R16 medical-record-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R15 已完成并推送，最近一轮 R15 `pharmacy-service` 提交：`9864c6f feat: add pharmacy service`
- R15 审议记录已推送：`ec17d73 docs: record pharmacy delivery deliberation`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R16 NEW medical-record-service 骨架 + 病历 + 病案归档` 开始。

R16 计划摘要：

- 创建 `medical-record-service`（8111）
- 实现 AI 病历草稿、正式病历、病案完整性检查、归档
- 兼容入口：
  - `POST /api/medical-record/generate`
  - `POST /api/medical-record/save`
  - `GET /api/medical-record/list`
  - `GET /api/medical-record/detail`
- AI 流式 final 写回草稿，医生确认后保存正式病历
- 归档完成后写入 Outbox `CaseArchivedEvent`
- 依赖 R11 `outpatient-service`、R14 `prescription-service`、R15 `pharmacy-service`
- 病案归档 blocking 条件至少覆盖：未支付/退款中/结果未完成/未发药/病历未确认
- warning 条件至少预留：通知失败/AI 降级/RAG 未命中

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- `implements/202606161523_smart-medical-platform/task_v11.md`
- `implements/202606161523_smart-medical-platform/detail_v11.md`
- `implements/202606161523_smart-medical-platform/task_v14.md`
- `implements/202606161523_smart-medical-platform/detail_v14.md`
- `implements/202606161523_smart-medical-platform/task_v15.md`
- `implements/202606161523_smart-medical-platform/detail_v15.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v16.md`、`detail_v16.md`、`code_v16.md`、`test_v16.md`、`verify_v16.md`。
2. 实现 R16 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
4. 新服务必须具备独立 schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox 基础表。
5. 至少覆盖以下行为测试：
   - 创建/更新 AI 病历草稿
   - AI final 写回草稿但不直接形成正式病历
   - 医生确认保存正式病历
   - 兼容 generate/save/list/detail 入口
   - 病案完整性检查返回 blocking/warning
   - blocking 存在时拒绝归档
   - 病历确认且无 blocking 时归档，并写入 Outbox `CaseArchivedEvent`
   - service token guard 与安全跳过规则
6. 更新 `plan.md`，追加或修正 `R16 PASSED` 状态摘要，确保后续 agent 能从 R17 继续。
7. 运行必要验证，至少包括 `mvn -pl medical-record-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含完成轮次、关键变更、验证结果、提交哈希与推送状态、下一轮入口。
