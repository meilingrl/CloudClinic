# 审议式实现任务：R23 自动化验收 + 演示脚本 + 部署文档 + 答辩材料

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R22 已完成并推送，最近一轮 R22 前端提交：`b5e2fbc feat: complete frontend workspaces`
- R22 审查记录已推送：`5753834 docs: record r22 frontend approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R23 NEW 自动化验收 + 演示脚本 + 部署文档 + 答辩材料` 开始。

R23 计划摘要：

- 补齐 P0 和完整验收 E2E 脚本
- Docker Compose 部署
- 数据库设计文档
- 答辩材料
- 异常场景截图/材料
- 预期路径：`docs/`、`docker-compose.yml`、`scripts/`

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- R8-R22 的 `verify_v*.md` 和关键 `code_v*.md`
- 当前 `backend-services/`、`frontend/`、`scripts/`、`docs/` 结构

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v23.md`、`detail_v23.md`、`code_v23.md`、`test_v23.md`、`verify_v23.md`。
2. 补齐最终交付物，至少包括：
   - P0 验收脚本
   - 完整流程验收脚本
   - 演示数据/演示脚本
   - `docker-compose.yml` 或等价部署编排
   - 部署说明
   - 数据库设计文档
   - API/服务清单
   - 答辩材料
   - 异常场景说明或可复现脚本
3. 验收脚本应覆盖最短闭环：
   - 患者注册/登录/预问诊/分诊
   - 挂号/缴费/候诊
   - 医生接诊/诊断/医嘱/处方/病历
   - 医技/处置/药房/收费/归档
   - 通知/WebSocket/AI mock 或流式展示边界
4. Docker Compose 应覆盖基础依赖与已实现服务的启动配置边界；如无法在当前环境完整启动所有外部依赖，必须在部署文档中说明前提与降级方式。
5. 答辩材料要面向项目验收：架构、模块、关键流程、AI 能力、数据一致性、演示路径、测试结果和风险说明。
6. 更新 `plan.md`，追加或修正 `R23 PASSED` 状态摘要，并标记项目已完整交付。
7. 运行必要验证：
   - 后端/前端已有可用构建或测试命令
   - 新增脚本的语法/可执行性检查
   - 文档路径和引用检查
8. 提交并推送，提交信息符合规范。
9. 不提交 `target/`、`node_modules/`、`dist/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含：

- 完成的最终交付物清单
- 验证命令与结果
- 提交哈希与推送状态
- 项目是否达到完整交付
- 若仍存在客观限制，准确列出限制和后续操作
