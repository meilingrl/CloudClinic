# 审议式实现任务：R18 ops-service

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R17 已完成并推送，最近一轮 R17 `ai-service` 提交：`ac9aef6 feat: add ai service`
- R17 审议记录已推送：`785c8e1 docs: record ai delivery deliberation`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R18 NEW ops-service 骨架` 开始。

R18 计划摘要：

- 创建 `ops-service`（8114）
- 聚合各服务 Outbox/Inbox、死信、重放和跳过运维入口
- 不拥有业务事实
- 通过 service token 和内网运维端点聚合访问
- 依赖所有业务服务的 Outbox/Inbox 运维端点

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- 已有 common-lib Outbox/Inbox 实体与各服务现有安全/service-token 模式

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v18.md`、`detail_v18.md`、`code_v18.md`、`test_v18.md`、`verify_v18.md`。
2. 实现 R18 所需代码和测试，遵循既有 Spring MVC + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
3. `ops-service` 不直接跨 schema 查询业务库，不拥有业务事实；通过配置的服务列表和 service token 调用各服务内部运维端点。
4. 如各服务尚无统一运维端点，可在本轮提供 ops-service 侧聚合客户端、DTO、降级/空结果策略和自身内部入口，预留各服务后续端点补齐；不得破坏已完成服务。
5. 如需要调整 `api-gateway` 路由或 OpenAPI 聚合，保持与现有网关模式一致并覆盖测试。
6. 新服务必须具备 health、Knife4j、JWT 当前用户解析、内部 service-token guard、基础聚合接口。
7. 至少覆盖以下行为测试：
   - 服务列表配置解析
   - 使用 service token 调用目标服务 outbox/inbox/dead-letter/replay/skip 端点
   - 下游不可用时返回 degraded 聚合结果
   - replay/skip 命令透传并保留 traceId/idempotency key
   - service token guard 与安全跳过规则
8. 更新 `plan.md`，追加或修正 `R18 PASSED` 状态摘要，确保后续 agent 能从 R19 继续。
9. 运行必要验证，至少包括 `mvn -pl ops-service -am test -DskipITs`；如改动网关，覆盖网关相关测试。
10. 提交并推送，提交信息符合规范。
11. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含完成轮次、关键变更、验证结果、提交哈希与推送状态、下一轮入口。
