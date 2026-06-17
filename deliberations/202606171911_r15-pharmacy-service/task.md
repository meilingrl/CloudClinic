# 审议式实现任务：R15 pharmacy-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。接着之前的第 8 轮之后实现。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8 `registration-service` 已完成并推送：`12326eb feat: add registration service`
- R9 `billing-service` 已完成并推送：`1680e75 feat: add billing service`
- R10 `notification-service` 已完成并推送：`4d9c27f feat: add notification service`
- R11 `outpatient-service` 已完成并推送：`7b58804 feat: add outpatient service`、`2aa1c62 fix: wire outpatient common jpa repositories`
- R12 `medical-tech-service` 已完成并推送：`f3a8245 feat: add medical tech service`
- R13 `treatment-service` 已完成并推送：`acfcd08 feat: add treatment service`
- R14 `prescription-service` 已完成并推送：`881b417 feat: add prescription service`
- R14 审查记录已推送：`b07fb94 docs: record prescription delivery approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R15 NEW pharmacy-service 骨架 + 发药` 开始。

R15 计划摘要：

- 创建 `pharmacy-service`（8110）
- 实现待发药队列、配药、发药
- 只消费或应用 `PrescriptionPaidEvent` 创建待发药记录
- 发布/写入 Outbox `DispenseCompletedEvent`
- P0 要求处方支付后经 `PrescriptionPaidEvent` 创建药房待发药并完成发药
- 依赖 R14 `prescription-service`
- 药房不直接消费 `PaymentSucceededEvent(PRESCRIPTION)` 建单，只消费 `PrescriptionPaidEvent`

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- `implements/202606161523_smart-medical-platform/task_v14.md`
- `implements/202606161523_smart-medical-platform/detail_v14.md`
- `implements/202606161523_smart-medical-platform/code_v14.md`
- `implements/202606161523_smart-medical-platform/verify_v14.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v15.md`、`detail_v15.md`、`code_v15.md`、`test_v15.md`、`verify_v15.md`。
2. 实现 R15 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
4. 新服务必须具备独立 schema、health、Knife4j、JWT 当前用户解析、内部 service-token guard、Outbox/Inbox 基础表。
5. 至少覆盖以下行为测试：
   - `PrescriptionPaidEvent` / internal apply 幂等创建待发药记录
   - 待发药队列查询
   - 配药状态流转
   - 发药完成状态流转
   - 发药完成后写入 Outbox `DispenseCompletedEvent`
   - 非法状态流转拒绝
   - service token guard 与安全跳过规则
6. 更新 `plan.md`，追加或修正 `R15 PASSED` 状态摘要，确保后续 agent 能从 R16 继续。
7. 运行必要验证，至少包括 `mvn -pl pharmacy-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含：

- 完成的计划轮次
- 关键变更范围
- 验证命令与结果
- 提交哈希与推送状态
- 下一步应从哪个计划轮次继续
