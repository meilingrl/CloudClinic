# 审议式实现任务：R14 prescription-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。接着之前的第 8 轮之后实现。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8 `registration-service` 已完成并推送：`12326eb feat: add registration service`
- R9 `billing-service` 已完成并推送：`1680e75 feat: add billing service`
- R10 `notification-service` 已完成并推送：`4d9c27f feat: add notification service`
- R11 `outpatient-service` 已完成并推送：`7b58804 feat: add outpatient service`、`2aa1c62 fix: wire outpatient common jpa repositories`
- R12 `medical-tech-service` 已完成并推送：`f3a8245 feat: add medical tech service`
- R13 `treatment-service` 已完成并推送：`acfcd08 feat: add treatment service`
- R13 审查记录已推送：`ec06aa4 docs: record treatment delivery approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R14 NEW prescription-service 骨架 + 处方 + AI审核` 开始。

R14 计划摘要：

- 创建 `prescription-service`（8108）
- 实现处方草稿、AI 审核记录、处方确认、撤回、支付读模型
- 处方确认前必须有匹配版本的 `PrescriptionAiReviewRecord(reviewStatus=READY_FOR_CONFIRM)`
- 含兼容入口：
  - `POST /api/prescription/create`
  - `POST /api/prescription/check`
- P0 要求 AI 审核 + 处方确认
- 处方支付后发布/写入 Outbox `PrescriptionPaidEvent` 驱动药房
- 依赖 R11 `outpatient-service`（诊断）和 R9 `billing-service`
- 处方模板归属 `catalog-service`

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- `implements/202606161523_smart-medical-platform/task_v11.md`
- `implements/202606161523_smart-medical-platform/detail_v11.md`
- `implements/202606161523_smart-medical-platform/code_v11.md`
- `implements/202606161523_smart-medical-platform/task_v9.md`
- `implements/202606161523_smart-medical-platform/detail_v9.md`
- `implements/202606161523_smart-medical-platform/code_v9.md`
- `implements/202606161523_smart-medical-platform/task_v13.md`
- `implements/202606161523_smart-medical-platform/detail_v13.md`
- `implements/202606161523_smart-medical-platform/code_v13.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v14.md`、`detail_v14.md`、`code_v14.md`、`test_v14.md`、`verify_v14.md`。
2. 实现 R14 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
4. 新服务必须具备独立 schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox 基础表。
5. 至少覆盖以下行为测试：
   - 创建处方草稿与处方明细
   - 兼容 `POST /api/prescription/create`
   - AI 审核记录创建/更新，兼容 `POST /api/prescription/check`
   - 无 READY_FOR_CONFIRM 且版本匹配的 AI 审核记录时拒绝确认
   - 处方确认后调用/预留 billing 建单边界，生成支付读模型
   - 撤回处方的状态约束
   - 内部支付成功 apply 后写入 Outbox `PrescriptionPaidEvent`
   - service token guard 与安全跳过规则
6. 更新 `plan.md`，追加或修正 `R14 PASSED` 状态摘要，确保后续 agent 能从 R15 继续。
7. 运行必要验证，至少包括 `mvn -pl prescription-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含：

- 完成的计划轮次
- 关键变更范围
- 验证命令与结果
- 提交哈希与推送状态
- 下一步应从哪个计划轮次继续
