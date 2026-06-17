# R23 设计记录

## 交付策略

R23 不新增业务服务，而是补齐最终交付所需的自动化、部署和答辩材料。考虑到 15 个后端服务全量启动依赖较重，验收脚本采用两层能力：

- live 模式：探测网关并真实调用业务 API，捕获 token、sessionId、registrationId、chargeBillId、queueTicketId、visitCaseId、prescriptionId、recordId 等关键 ID；任一必要业务断言失败时退出非零并记录 `LIVE_E2E_ASSERTION_FAIL`。
- mock 模式：生成确定性的 P0/完整流程验收 transcript，用于后端未全量启动时的答辩演示，明确标记为 `MOCK_MATERIAL_GENERATED`，不等价于 live E2E 验收通过。

该策略与 R22 前端真实 API + mock fallback 的边界一致。

## 文件规划

- `scripts/p0_acceptance.sh`：P0 最短闭环验收 transcript。
- `scripts/full_flow_acceptance.sh`：全服务健康和完整业务链路验收 transcript。
- `scripts/demo_story.sh`：答辩演示故事线。
- `scripts/exception_scenarios.sh`：异常场景材料生成。
- `docker-compose.yml`：MySQL、Redis、15 个后端服务、网关、前端的源码启动编排。
- `docs/4_deployment.md`：部署说明与降级运行方式。
- `docs/5_database_design.md`：数据库 schema 和一致性边界。
- `docs/6_api_service_inventory.md`：服务端口、网关路径和验收 API 清单。
- `docs/7_defense_materials.md`：项目验收答辩材料。
- `docs/8_exception_scenarios.md`：异常场景说明与复现命令。

## 验收覆盖

P0 脚本覆盖：

1. 患者注册/登录/预问诊/分诊。
2. 挂号/缴费/候诊。
3. 医生接诊/诊断/医嘱/处方/病历。
4. 医技/处置/药房/收费/归档。
5. 通知 WebSocket、通知补拉、AI mock/SSE/RAG 边界。

完整流程脚本以 P0 严格 live 断言为基础，补充服务健康矩阵、通知/WebSocket 和 AI/SSE 边界说明；退款、发票、日结、退药、AI 排班、知识库、运维事件由异常场景与答辩材料提供可复现说明。

## 部署边界

Compose 使用 Maven/Node 官方镜像从源码启动，避免引入每个服务的 Dockerfile。MySQL 使用多 schema，Redis 作为向量库/缓存扩展边界。当前 RAG 验收仍使用可测试 mock index，Redis 是后续真实 VectorStore 的部署前提。
