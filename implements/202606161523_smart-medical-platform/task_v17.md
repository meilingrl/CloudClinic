# 任务指令（v17）

## 动作
NEW

## 任务描述
创建 `backend-services/ai-service/` Maven 子模块，端口 `8112`，独立 schema `his_ai`，实现统一 AI 场景 API、Prompt 模板版本选择、RAG mock metadata、AI 调用记录、基础流式会话、稳定 mock 结果和降级结果。

## 必须包含

- Maven 模块接入父工程，使用 Spring MVC + Spring Data JPA + Flyway + Validation + Actuator + Knife4j/OpenAPI + MySQL，依赖 `common-lib-core` 与 `common-lib`，不得引入 WebFlux/Gateway。
- `AiServiceApplication`、`application.yml`、Flyway schema 与演示 seed。
- 场景覆盖：
  - `TRIAGE`
  - `PRE_CONSULTATION_CHAT`
  - `DIAGNOSTIC_ASSIST`
  - `ORDER_SUGGESTION`
  - `PRESCRIPTION_REVIEW`
  - `MEDICAL_RECORD_DRAFT`
- AI 调用记录保存 scenario、business 引用、patient/operator、promptVersion、mode、status、输入快照、结构化结果、warnings、metadata、RAG 命中状态。
- Prompt 模板按场景维护并选择 active 版本。
- RAG 第一阶段使用 mock 未命中，返回 `RAG_MISSED` warning/metadata，不阻断 mock 结果。
- 基础流式会话支持创建、chunk 追加、final chunk 合并写回 AI 调用记录。
- 外部 `/api/ai/**` 走用户 JWT；内部 `/api/internal/ai/**` 跳过用户 JWT 并校验 service token，scope 至少覆盖 `ai.scene.invoke` 和 `ai.stream.manage`。
- Outbox/Inbox/Idempotency/Audit 公共表与 AI 业务表在同一 schema。
- 更新 `plan.md`，追加 R17 PASSED 状态摘要，后续从 R18 继续。

## 验证要求

至少运行：

```bash
mvn -pl ai-service -am test -DskipITs
```
