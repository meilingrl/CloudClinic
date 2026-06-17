# 审议式实现任务：R12 medical-tech-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。接着之前的第 8 轮之后实现。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8 `registration-service` 已完成并推送：`12326eb feat: add registration service`
- R9 `billing-service` 已完成并推送：`1680e75 feat: add billing service`
- R10 `notification-service` 已完成并推送：`4d9c27f feat: add notification service`
- R11 `outpatient-service` 已完成并推送：`7b58804 feat: add outpatient service`、`2aa1c62 fix: wire outpatient common jpa repositories`
- R11 审议记录已推送：`2b80519 docs: record outpatient delivery deliberation`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R12 NEW medical-tech-service 骨架 + 检查检验执行` 开始。

R12 计划摘要：

- 创建 `medical-tech-service`（8106）
- 实现检查/检验执行任务、最终结果、AI 初步报告复核
- 消费或应用 `PaymentSucceededEvent` 创建任务
- 消费或发布 `MedicalTechTaskCompletedEvent`
- P0 覆盖检查 + 检验各至少一个
- 依赖 R11 `outpatient-service`（`MedicalOrderConfirmedEvent`）和 R9 `billing-service`（`PaymentSucceededEvent`）
- 检查与检验区分：
  - 检查不取样（CT/影像）
  - 检验需取样（验血）
- AI 初步报告不改变任务执行状态，必须由人工复核/确认形成最终结果

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- `implements/202606161523_smart-medical-platform/task_v11.md`
- `implements/202606161523_smart-medical-platform/detail_v11.md`
- `implements/202606161523_smart-medical-platform/code_v11.md`
- `implements/202606161523_smart-medical-platform/verify_v11.md`
- `implements/202606161523_smart-medical-platform/task_v9.md`
- `implements/202606161523_smart-medical-platform/detail_v9.md`
- `implements/202606161523_smart-medical-platform/code_v9.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v12.md`、`detail_v12.md`、`code_v12.md`、`test_v12.md`、`verify_v12.md`。
2. 实现 R12 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
4. 新服务必须具备独立 schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox 基础表。
5. 至少覆盖以下行为测试：
   - `PaymentSucceededEvent` / internal apply 幂等创建检查任务
   - `PaymentSucceededEvent` / internal apply 幂等创建检验任务
   - 检查任务 accept/start/complete/final-result 流转
   - 检验任务 sample collect/accept/start/complete/final-result 流转
   - AI 初步报告保存与复核，不直接完成任务
   - 完成最终结果后写入 Outbox `MedicalTechTaskCompletedEvent`
   - service token guard 与安全跳过规则
6. 更新 `plan.md`，追加或修正 `R12 PASSED` 状态摘要，确保后续 agent 能从 R13 继续。
7. 运行必要验证，至少包括 `mvn -pl medical-tech-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含：

- 完成的计划轮次
- 关键变更范围
- 验证命令与结果
- 提交哈希与推送状态
- 下一步应从哪个计划轮次继续
