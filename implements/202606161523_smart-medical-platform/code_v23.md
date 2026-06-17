# R23 代码记录

## 脚本

- 新增 `scripts/p0_acceptance.sh`：
  - 支持 `GATEWAY_URL`、`OUT_DIR`、`MODE` 参数。
  - 网关不可用或 `MODE=mock` 时生成确定性 P0 transcript。
  - live 模式真实调用患者注册、患者登录、预问诊/分诊、挂号、缴费、候诊、医生接诊、诊断、医嘱、处方、药房、病历归档、通知补拉和 AI SSE 边界，捕获关键 token/ID 并断言 `Result.code=SUCCESS`。
  - live 模式缺少 seed 绑定、事件消费、下游任务或业务状态时退出非零，避免把“步骤已定义”误报为 E2E 通过。
- 新增 `scripts/full_flow_acceptance.sh`：
  - 探测 8080、8101-8114 服务健康。
  - 调用 P0 脚本作为完整流程的严格业务断言基础。
  - mock 模式仅生成离线材料，live 模式不降级伪通过。
- 新增 `scripts/demo_story.sh`：
  - 输出答辩演示角色、路径和截图/证据清单。
- 新增 `scripts/exception_scenarios.sh`：
  - 生成未授权、AI stream 缺失、健康检查、幂等支付、归档 blocking、WebSocket 补拉、AI 降级等异常材料。

## 部署

- 新增 `docker-compose.yml`：
  - MySQL 8.4、Redis 7。
  - 15 个 Spring Boot 服务、1 个 API Gateway、1 个 Vue 前端。
  - 统一 JWT 和 service token secret。
  - 通过环境变量覆盖 datasource 到 compose 内 MySQL。

## 文档

- 新增 `docs/4_deployment.md`：启动步骤、URL、配置边界和降级验收。
- 新增 `docs/5_database_design.md`：schema owner、核心数据和一致性策略。
- 新增 `docs/6_api_service_inventory.md`：服务端口、网关路径和验收 API 分组。
- 新增 `docs/7_defense_materials.md`：架构、模块、关键流程、AI、测试结果和风险说明。
- 新增 `docs/8_exception_scenarios.md`：异常场景与复现命令。

## 计划

- 更新 `plan.md`，将 R23 标记为 PASSED，并标记项目完整交付。
