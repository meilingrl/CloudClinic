# 审议式实现任务：R13 treatment-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。接着之前的第 8 轮之后实现。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8 `registration-service` 已完成并推送：`12326eb feat: add registration service`
- R9 `billing-service` 已完成并推送：`1680e75 feat: add billing service`
- R10 `notification-service` 已完成并推送：`4d9c27f feat: add notification service`
- R11 `outpatient-service` 已完成并推送：`7b58804 feat: add outpatient service`、`2aa1c62 fix: wire outpatient common jpa repositories`
- R12 `medical-tech-service` 已完成并推送：`f3a8245 feat: add medical tech service`
- R12 审议记录已推送：`b12ea04 docs: record medical tech delivery deliberation`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R13 NEW treatment-service 骨架 + 处置执行` 开始。

R13 计划摘要：

- 创建 `treatment-service`（8107）
- 实现处置执行任务、执行记录
- 消费或应用 `PaymentSucceededEvent` 创建任务
- P0 执行路径 `accept -> start -> complete`
- 完成后发布/写入 Outbox `TreatmentCompletedEvent`
- 依赖 R11 `outpatient-service` 和 R9 `billing-service`
- 处置订单事实源属于 `outpatient-service`，处置项目基础资料属于 `catalog-service`

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- `implements/202606161523_smart-medical-platform/task_v11.md`
- `implements/202606161523_smart-medical-platform/detail_v11.md`
- `implements/202606161523_smart-medical-platform/code_v11.md`
- `implements/202606161523_smart-medical-platform/task_v12.md`
- `implements/202606161523_smart-medical-platform/detail_v12.md`
- `implements/202606161523_smart-medical-platform/code_v12.md`
- `implements/202606161523_smart-medical-platform/task_v9.md`
- `implements/202606161523_smart-medical-platform/detail_v9.md`
- `implements/202606161523_smart-medical-platform/code_v9.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v13.md`、`detail_v13.md`、`code_v13.md`、`test_v13.md`、`verify_v13.md`。
2. 实现 R13 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
4. 新服务必须具备独立 schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox 基础表。
5. 至少覆盖以下行为测试：
   - `PaymentSucceededEvent` / internal apply 幂等创建处置执行任务
   - 处置任务 `accept -> start -> complete` 状态流转
   - 执行记录写入与查询
   - 完成后写入 Outbox `TreatmentCompletedEvent`
   - 非法状态流转拒绝
   - service token guard 与安全跳过规则
6. 更新 `plan.md`，追加或修正 `R13 PASSED` 状态摘要，确保后续 agent 能从 R14 继续。
7. 运行必要验证，至少包括 `mvn -pl treatment-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含：

- 完成的计划轮次
- 关键变更范围
- 验证命令与结果
- 提交哈希与推送状态
- 下一步应从哪个计划轮次继续
