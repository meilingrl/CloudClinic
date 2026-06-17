# 审议式实现任务：R10 notification-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。接着之前的第 8 轮之后实现。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8 `registration-service` 已完成并推送：`12326eb feat: add registration service`
- R9 `billing-service` 已完成并推送：`1680e75 feat: add billing service`
- R9 审议记录已推送：`35d4b66 docs: record billing delivery review`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R10 NEW notification-service 骨架 + WebSocket通知基础` 开始。

R10 计划摘要：

- 创建 `notification-service`（8113）
- 实现通知落表、已读、游标补拉、topic 分发
- `/ws/notifications` 经 `api-gateway` 代理
- 实现 `NotificationRequestedEvent` 消费、通知落表和 WebSocket 推送
- 第一阶段先完成基础通知 + WebSocket 通道
- 依赖 R5 `api-gateway` 代理配置
- 注意 `PermissionChangedEvent` 走 `/ws/session-control`，不走通知表；AI 高风险通知后续只由 `ai-service` 派生

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- `implements/202606161523_smart-medical-platform/task_v9.md`
- `implements/202606161523_smart-medical-platform/detail_v9.md`
- `implements/202606161523_smart-medical-platform/code_v9.md`
- `implements/202606161523_smart-medical-platform/verify_v9.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v10.md`、`detail_v10.md`、`code_v10.md`、`test_v10.md`、`verify_v10.md`。
2. 实现 R10 所需代码和测试，遵循既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. 如果需要调整 `api-gateway` 路由或文档聚合，保持与现有网关模式一致。
4. 更新 `plan.md`，追加或修正 `R10 PASSED` 状态摘要，确保后续 agent 能从 R11 继续。
5. 运行必要验证，至少包括新服务相关 Maven 测试；如改动网关，覆盖网关相关测试。
6. 提交并推送，提交信息符合规范。
7. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含：

- 完成的计划轮次
- 关键变更范围
- 验证命令与结果
- 提交哈希与推送状态
- 下一步应从哪个计划轮次继续
