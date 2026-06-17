# R17 ai-service 执行结果

## 完成轮次

R17 PASSED：`ai-service` 骨架 + Prompt 模板 + RAG mock metadata + AI 调用记录 + 基础流式会话 + mock/degraded。

## 关键变更

- 新增 `backend-services/ai-service/` Maven 子模块并接入父工程。
- 实现统一 AI 场景 API，覆盖：
  - `TRIAGE`
  - `PRE_CONSULTATION_CHAT`
  - `DIAGNOSTIC_ASSIST`
  - `ORDER_SUGGESTION`
  - `PRESCRIPTION_REVIEW`
  - `MEDICAL_RECORD_DRAFT`
- 实现 `PromptTemplateDefinition` active 版本选择和 seed 数据。
- 实现 `AiInteractionRecord`，记录场景、业务引用、Prompt 版本、mode/status、输入、结构化结果、warning、metadata 和 RAG 状态。
- 实现 RAG 第一阶段 mock 未命中，返回 `RAG_MISSED` warning/metadata，不阻断稳定 mock 结果。
- 实现 `AiStreamSession` / `AiStreamFragment`，支持流式会话创建、chunk 追加和 final 合并写回。
- 实现 JWT 当前用户解析、内部 `/api/internal/ai/**` service-token guard、Knife4j、health、Flyway schema/seed 和 Outbox/Inbox 基础表。
- 更新 `implements/202606161523_smart-medical-platform/plan.md` 为 `R17 PASSED`，并新增 `task_v17.md`、`detail_v17.md`、`code_v17.md`、`test_v17.md`、`verify_v17.md`。

## 验证结果

命令：

```bash
mvn -pl ai-service -am test -DskipITs
```

结果：通过。

- `common-lib-core`：190 tests，0 failures，0 errors
- `common-lib`：184 tests，0 failures，0 errors
- `ai-service`：9 tests，0 failures，0 errors

## 提交与推送

- 提交哈希：`ac9aef6`
- 提交信息：`feat: add ai service`
- 推送状态：已推送到 `202606161523_smart-medical-platform`

## 下一轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R18 NEW ops-service 骨架` 继续。
