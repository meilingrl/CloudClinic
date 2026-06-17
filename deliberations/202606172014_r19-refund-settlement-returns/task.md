# 审议式实现任务：R19 退款、退药、发票、日结补齐

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R18 已完成并推送，最近一轮 R18 `ops-service` 提交：`41605de feat: add ops service`
- R18 审查记录已推送：`5f7c983 docs: record ops delivery approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R19 NEW 退款、退药、发票、日结补齐` 开始。

R19 计划摘要：

- 在 `billing-service` 补齐退款、发票、日结
- 在 `pharmacy-service` 补齐退药
- 在 `treatment-service` 补齐执行记录更正和人工处理闭合
- 覆盖完整事件链：
  - `RefundSucceededEvent`
  - `RefundRejectedEvent`
  - `RefundManuallyClosedEvent`
  - `PharmacyReturnRequestedEvent`
  - `PharmacyReturnCompletedEvent`
- 第三阶段能力，退款和退药是完整交付必做

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- R9 billing-service：`task_v9.md`、`detail_v9.md`、`code_v9.md`
- R13 treatment-service：`task_v13.md`、`detail_v13.md`、`code_v13.md`
- R15 pharmacy-service：`task_v15.md`、`detail_v15.md`、`code_v15.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v19.md`、`detail_v19.md`、`code_v19.md`、`test_v19.md`、`verify_v19.md`。
2. 补齐 R19 所需代码和测试，保持既有各服务架构和接口风格。
3. `billing-service` 至少实现：
   - 退款申请/审核通过/驳回/人工关闭
   - 退款记录状态机
   - 发票开具/查询
   - 日结创建/确认/查询
   - 退款相关 Outbox 事件
4. `pharmacy-service` 至少实现：
   - 退药申请/确认完成
   - 只针对已发药记录退药
   - 退药完成写入 `PharmacyReturnCompletedEvent`
5. `treatment-service` 至少实现：
   - 执行记录更正
   - 人工处理闭合
   - 状态约束和审计记录
6. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
7. 至少覆盖以下行为测试：
   - billing 退款成功/驳回/人工关闭状态流转与事件
   - billing 发票和日结状态流转
   - pharmacy 已发药后退药申请与完成事件
   - treatment 执行记录更正与人工闭合状态约束
   - 相关 service token guard / 用户权限边界（按服务既有模式）
8. 更新 `plan.md`，追加或修正 `R19 PASSED` 状态摘要，确保后续 agent 能从 R20 继续。
9. 运行必要验证，至少包括：
   - `mvn -pl billing-service,pharmacy-service,treatment-service -am test -DskipITs`
   - 如改动网关，覆盖网关相关测试
10. 提交并推送，提交信息符合规范。
11. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含完成轮次、关键变更、验证结果、提交哈希与推送状态、下一轮入口。
