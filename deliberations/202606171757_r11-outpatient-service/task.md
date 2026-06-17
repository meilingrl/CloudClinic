# 审议式实现任务：R11 outpatient-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。接着之前的第 8 轮之后实现。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8 `registration-service` 已完成并推送：`12326eb feat: add registration service`
- R9 `billing-service` 已完成并推送：`1680e75 feat: add billing service`
- R10 `notification-service` 已完成并推送：`4d9c27f feat: add notification service`
- R10 审查归档已推送：`75b070d docs: record notification delivery approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R11 NEW outpatient-service 骨架 + VisitCase基础 + 初诊 + 诊断` 开始。

R11 计划摘要：

- 创建 `outpatient-service`（8105）
- 优先实现第一阶段 `VisitCase` 基础能力：
  - 消费或应用 `RegistrationPaidEvent` 创建 `VisitCase`
  - 提供 `VisitCase` / `VisitOverview` 基础查询
  - 建立挂号支付后的就诊主索引
- 在同一服务内实现初诊记录、诊断记录、AI 诊断建议草稿、AI 医嘱建议草稿和 `MedicalOrderConfirmedEvent` 发布。
- `outpatient-service` 是门诊医嘱事实源，检查/检验/处置订单归属此服务。
- 依赖 R8 `registration-service`（`RegistrationPaidEvent`）和 R9 `billing-service`（收费查询）。
- AI 建议不直接发布 `MedicalOrderConfirmedEvent`，医生确认后才发布。

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- R8/R9/R10 相关记录：
  - `task_v8.md`、`detail_v8.md`、`code_v8.md`、`verify_v8.md`
  - `task_v9.md`、`detail_v9.md`、`code_v9.md`、`verify_v9.md`
  - `task_v10.md`、`detail_v10.md`、`code_v10.md`、`verify_v10.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v11.md`、`detail_v11.md`、`code_v11.md`、`test_v11.md`、`verify_v11.md`。
2. 实现 R11 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
4. 新服务必须具备独立 schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox 基础表。
5. 至少覆盖以下行为测试：
   - RegistrationPaidEvent/internal apply 创建 VisitCase 幂等
   - VisitCase/VisitOverview 查询
   - 初诊记录保存
   - 诊断记录保存
   - AI 诊断/医嘱建议草稿不直接确认医嘱
   - 医生确认医嘱后写入 Outbox `MedicalOrderConfirmedEvent`
   - service token guard 与安全跳过规则
6. 更新 `plan.md`，追加或修正 `R11 PASSED` 状态摘要，确保后续 agent 能从 R12 继续。
7. 运行必要验证，至少包括 `mvn -pl outpatient-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含：

- 完成的计划轮次
- 关键变更范围
- 验证命令与结果
- 提交哈希与推送状态
- 下一步应从哪个计划轮次继续
