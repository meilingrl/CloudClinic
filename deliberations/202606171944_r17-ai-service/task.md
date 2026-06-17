# 审议式实现任务：R17 ai-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R16 已完成并推送，最近一轮 R16 `medical-record-service` 提交：`f85e464 feat: add medical record service`
- R16 审查记录已推送：`a14da23 docs: record medical record delivery approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R17 NEW ai-service 骨架 + Spring AI + RAG + 流式` 开始。

R17 计划摘要：

- 创建 `ai-service`（8112）
- 实现 Spring AI 封装、Prompt 模板、RAG、Embedding、VectorStore、AI 记录、流式会话、mock 和降级
- 场景覆盖：
  - `TRIAGE`
  - `PRE_CONSULTATION_CHAT`
  - `DIAGNOSTIC_ASSIST`
  - `ORDER_SUGGESTION`
  - `PRESCRIPTION_REVIEW`
  - `MEDICAL_RECORD_DRAFT`
- 所有 AI 能力经 `ai-service` 统一封装，业务服务通过场景 API 调用
- 第一阶段先实现 mock + 基础流式，后续 R20/R21 补齐影像 AI、医技 AI 报告、AI 排班和完整 Prompt/RAG 知识库
- 业务服务不得直接依赖 `ChatClient` / `ChatModel` / `EmbeddingModel` / `VectorStore`

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- 与 AI 调用相关的已完成轮次记录：
  - `task_v7.md`、`detail_v7.md`（patient-service 预问诊/分诊）
  - `task_v11.md`、`detail_v11.md`（outpatient-service AI 诊断/医嘱建议）
  - `task_v14.md`、`detail_v14.md`（prescription-service AI 审核）
  - `task_v16.md`、`detail_v16.md`（medical-record-service AI 病历草稿）

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v17.md`、`detail_v17.md`、`code_v17.md`、`test_v17.md`、`verify_v17.md`。
2. 实现 R17 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
4. 新服务必须具备独立 schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox 基础表。
5. 至少覆盖以下行为测试：
   - 场景 API 创建 AI 调用记录并返回稳定 mock/degraded 结果
   - 预问诊追问/分诊、诊断辅助、医嘱建议、处方审核、病历草稿场景的 DTO 契约
   - Prompt 模板版本选择与记录
   - RAG 未命中时返回 warning/metadata，不阻断 mock 结果
   - 基础流式会话创建、chunk 追加、final 写回
   - service token guard 与安全跳过规则
6. 更新 `plan.md`，追加或修正 `R17 PASSED` 状态摘要，确保后续 agent 能从 R18 继续。
7. 运行必要验证，至少包括 `mvn -pl ai-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含完成轮次、关键变更、验证结果、提交哈希与推送状态、下一轮入口。
